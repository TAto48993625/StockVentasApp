#!/bin/bash

# Script para reinstalar la app en el emulador
# Autor: GitHub Copilot CLI
# Fecha: 17/11/2024

echo "🚀 Script de Reinstalación de StockVentasApp"
echo "============================================="
echo ""

# Colores
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Ruta del proyecto
PROJECT_DIR="/home/franco-marin/Documentos/StockVentasApp"
APK_PATH="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
PACKAGE_NAME="com.stockventas"

cd "$PROJECT_DIR" || exit 1

# Verificar si adb está disponible
if ! command -v adb &> /dev/null; then
    echo -e "${RED}❌ ADB no encontrado${NC}"
    echo "Instalando Android SDK Platform Tools..."
    exit 1
fi

echo -e "${YELLOW}📱 Verificando dispositivos conectados...${NC}"
adb devices

# Esperar a que el dispositivo esté listo
echo ""
echo -e "${YELLOW}⏳ Esperando dispositivo...${NC}"
adb wait-for-device

# Verificar si hay un emulador ejecutándose
DEVICE_COUNT=$(adb devices | grep -v "List" | grep "device" | wc -l)

if [ "$DEVICE_COUNT" -eq 0 ]; then
    echo -e "${RED}❌ No hay dispositivos conectados${NC}"
    echo ""
    echo "Opciones:"
    echo "1. Inicia el emulador manualmente desde Android Studio"
    echo "2. Conecta un dispositivo físico"
    echo ""
    echo "Para listar emuladores disponibles:"
    echo "  emulator -list-avds"
    echo ""
    echo "Para iniciar un emulador:"
    echo "  emulator -avd <nombre_avd> &"
    exit 1
fi

echo -e "${GREEN}✅ Dispositivo encontrado${NC}"
echo ""

# Desinstalar versión anterior
echo -e "${YELLOW}🗑️  Desinstalando versión anterior...${NC}"
adb uninstall "$PACKAGE_NAME" 2>/dev/null
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ App anterior desinstalada${NC}"
else
    echo -e "${YELLOW}ℹ️  No había versión anterior instalada${NC}"
fi
echo ""

# Verificar que el APK existe
if [ ! -f "$APK_PATH" ]; then
    echo -e "${RED}❌ APK no encontrado${NC}"
    echo "Ruta esperada: $APK_PATH"
    echo ""
    echo "Compilando proyecto..."
    ./gradlew assembleDebug --no-daemon
    
    if [ ! -f "$APK_PATH" ]; then
        echo -e "${RED}❌ Error al compilar${NC}"
        exit 1
    fi
fi

# Mostrar info del APK
APK_SIZE=$(ls -lh "$APK_PATH" | awk '{print $5}')
echo -e "${YELLOW}📦 APK encontrado: $APK_SIZE${NC}"
echo ""

# Instalar nueva versión
echo -e "${YELLOW}📲 Instalando nueva versión...${NC}"
adb install -r "$APK_PATH"

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✅ ¡Instalación exitosa!${NC}"
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo -e "${GREEN}🎉 App instalada correctamente${NC}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "📱 Abre la app en el emulador"
    echo ""
    echo "🧪 Para probar el sistema de vuelto:"
    echo "   1. Ve a 'Punto de Venta (POS)'"
    echo "   2. Agrega productos"
    echo "   3. Click 'Finalizar Venta'"
    echo "   4. Selecciona 'Efectivo'"
    echo "   5. Click 'Continuar'"
    echo "   6. ¡Verás el diálogo de vuelto!"
    echo ""
    
    # Intentar abrir la app automáticamente
    echo -e "${YELLOW}🚀 Abriendo la app...${NC}"
    adb shell am start -n "$PACKAGE_NAME/.ui.MainActivity"
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ App abierta${NC}"
    else
        echo -e "${YELLOW}ℹ️  Abre la app manualmente${NC}"
    fi
else
    echo ""
    echo -e "${RED}❌ Error en la instalación${NC}"
    echo ""
    echo "Posibles soluciones:"
    echo "1. Verifica que el emulador esté funcionando"
    echo "2. Intenta desinstalar la app manualmente"
    echo "3. Reinicia el emulador"
    exit 1
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo -e "${GREEN}✨ Proceso completado${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
