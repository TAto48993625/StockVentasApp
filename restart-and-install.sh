#!/bin/bash

# Script para reiniciar emulador e instalar la app
# Autor: GitHub Copilot CLI
# Fecha: 17/11/2024

echo "🔄 Script de Reinicio e Instalación Completo"
echo "=============================================="
echo ""

# Colores
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

PROJECT_DIR="/home/franco-marin/Documentos/StockVentasApp"
PACKAGE_NAME="com.stockventas"

cd "$PROJECT_DIR" || exit 1

# Verificar si adb está disponible
if ! command -v adb &> /dev/null; then
    echo -e "${RED}❌ ADB no encontrado${NC}"
    echo "Configura Android SDK en tu PATH"
    exit 1
fi

# Paso 1: Cerrar emuladores existentes
echo -e "${YELLOW}🛑 Cerrando emuladores existentes...${NC}"
adb devices | grep emulator | cut -f1 | while read line; do
    echo "   Cerrando $line..."
    adb -s "$line" emu kill
done
sleep 2
echo -e "${GREEN}✅ Emuladores cerrados${NC}"
echo ""

# Paso 2: Listar emuladores disponibles
echo -e "${BLUE}📱 Emuladores disponibles:${NC}"
if command -v emulator &> /dev/null; then
    emulator -list-avds
    
    # Obtener el primer emulador disponible
    FIRST_AVD=$(emulator -list-avds | head -1)
    
    if [ -z "$FIRST_AVD" ]; then
        echo -e "${RED}❌ No hay emuladores configurados${NC}"
        echo ""
        echo "Crea un emulador desde Android Studio:"
        echo "  Tools > Device Manager > Create Device"
        exit 1
    fi
    
    echo ""
    echo -e "${YELLOW}🚀 Iniciando emulador: $FIRST_AVD${NC}"
    echo ""
    
    # Iniciar emulador en segundo plano
    emulator -avd "$FIRST_AVD" -no-snapshot-load > /dev/null 2>&1 &
    EMULATOR_PID=$!
    
    echo "   PID del emulador: $EMULATOR_PID"
    echo ""
    echo -e "${YELLOW}⏳ Esperando que el emulador inicie (esto puede tomar 1-2 minutos)...${NC}"
    
    # Esperar a que el dispositivo esté disponible
    adb wait-for-device
    echo -e "${GREEN}✅ Dispositivo detectado${NC}"
    
    # Esperar a que el sistema esté completamente iniciado
    echo -e "${YELLOW}⏳ Esperando que el sistema arranque completamente...${NC}"
    
    BOOT_COMPLETE=""
    TIMEOUT=120
    ELAPSED=0
    
    while [ -z "$BOOT_COMPLETE" ] && [ $ELAPSED -lt $TIMEOUT ]; do
        BOOT_COMPLETE=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
        if [ "$BOOT_COMPLETE" != "1" ]; then
            echo -n "."
            sleep 3
            ELAPSED=$((ELAPSED + 3))
        fi
    done
    
    echo ""
    
    if [ "$BOOT_COMPLETE" = "1" ]; then
        echo -e "${GREEN}✅ Emulador completamente iniciado${NC}"
    else
        echo -e "${YELLOW}⚠️  El emulador está tardando más de lo esperado${NC}"
        echo "   Continuando de todas formas..."
    fi
    
    # Esperar unos segundos adicionales para asegurar estabilidad
    echo -e "${YELLOW}⏳ Esperando estabilización...${NC}"
    sleep 5
    
else
    echo -e "${RED}❌ Comando 'emulator' no encontrado${NC}"
    echo ""
    echo "Configura el SDK de Android en tu PATH:"
    echo "  export ANDROID_SDK_ROOT=\$HOME/Android/Sdk"
    echo "  export PATH=\$PATH:\$ANDROID_SDK_ROOT/emulator"
    echo "  export PATH=\$PATH:\$ANDROID_SDK_ROOT/platform-tools"
    echo ""
    echo "O inicia el emulador manualmente desde Android Studio"
    echo "y ejecuta: ./reinstall-app.sh"
    exit 1
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Paso 3: Instalar la app
echo -e "${BLUE}📦 Instalando aplicación...${NC}"
echo ""

./reinstall-app.sh

exit 0
