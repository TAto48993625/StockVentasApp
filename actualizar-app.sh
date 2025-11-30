#!/bin/bash

# Script para actualizar la app fácilmente
# Uso: ./actualizar-app.sh [opcion]
#   sin opción: actualiza via ADB
#   manual: genera APK para instalación manual
#   version: incrementa versión

# Colores
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║         📱 ACTUALIZAR APP - StockVentasApp                       ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Función para incrementar versión
increment_version() {
    echo -e "${YELLOW}📊 Incrementando versión...${NC}"
    
    # Leer versión actual
    CURRENT_VERSION=$(grep "versionCode" app/build.gradle | head -1 | grep -o '[0-9]*')
    CURRENT_NAME=$(grep "versionName" app/build.gradle | head -1 | grep -o '"[^"]*"' | tr -d '"')
    
    NEW_VERSION=$((CURRENT_VERSION + 1))
    
    # Incrementar versión minor (1.0 -> 1.1)
    IFS='.' read -ra VERSION_PARTS <<< "$CURRENT_NAME"
    MAJOR=${VERSION_PARTS[0]}
    MINOR=${VERSION_PARTS[1]:-0}
    NEW_MINOR=$((MINOR + 1))
    NEW_NAME="$MAJOR.$NEW_MINOR"
    
    echo "   Versión actual: $CURRENT_VERSION ($CURRENT_NAME)"
    echo "   Nueva versión: $NEW_VERSION ($NEW_NAME)"
    
    # Actualizar build.gradle
    sed -i "s/versionCode $CURRENT_VERSION/versionCode $NEW_VERSION/" app/build.gradle
    sed -i "s/versionName \"$CURRENT_NAME\"/versionName \"$NEW_NAME\"/" app/build.gradle
    
    echo -e "${GREEN}   ✅ Versión actualizada${NC}"
    echo ""
}

# Función para compilar
compile_app() {
    echo -e "${YELLOW}🔨 Compilando aplicación...${NC}"
    ./gradlew clean assembleDebug --quiet
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Compilación exitosa${NC}"
        
        # Mostrar info del APK
        APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
        if [ -f "$APK_PATH" ]; then
            SIZE=$(du -h "$APK_PATH" | cut -f1)
            echo "   📦 APK generado: $SIZE"
            echo "   📍 Ubicación: $APK_PATH"
        fi
        return 0
    else
        echo -e "${RED}❌ Error en compilación${NC}"
        echo "   Ejecuta: ./gradlew assembleDebug para ver detalles"
        return 1
    fi
}

# Función para instalar via ADB
install_adb() {
    echo ""
    echo -e "${YELLOW}📲 Instalando en dispositivo via ADB...${NC}"
    
    # Verificar dispositivo
    DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l)
    
    if [ $DEVICES -eq 0 ]; then
        echo -e "${RED}❌ No hay dispositivos conectados${NC}"
        echo ""
        echo "Opciones:"
        echo "  1. Conecta tu dispositivo y ejecuta de nuevo"
        echo "  2. Ejecuta: ./actualizar-app.sh manual"
        return 1
    fi
    
    echo -e "${GREEN}✅ $DEVICES dispositivo(s) encontrado(s)${NC}"
    adb devices | grep "device$" | sed 's/^/   /'
    
    echo ""
    echo "Instalando..."
    adb install -r app/build/outputs/apk/debug/app-debug.apk
    
    if [ $? -eq 0 ]; then
        echo ""
        echo -e "${GREEN}✅ App actualizada en el dispositivo${NC}"
        echo ""
        echo "🎯 Siguiente paso:"
        echo "   Abre la app en tu dispositivo"
        return 0
    else
        echo -e "${RED}❌ Error al instalar${NC}"
        return 1
    fi
}

# Función para instalación manual
manual_install() {
    echo ""
    echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${BLUE}║           📦 INSTALACIÓN MANUAL                                  ║${NC}"
    echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    
    APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
    DESKTOP_PATH="$HOME/Escritorio/app-debug.apk"
    
    # Copiar al escritorio para fácil acceso
    if [ -d "$HOME/Escritorio" ]; then
        cp "$APK_PATH" "$DESKTOP_PATH"
        echo -e "${GREEN}✅ APK copiado al Escritorio${NC}"
        echo "   📍 $DESKTOP_PATH"
    elif [ -d "$HOME/Desktop" ]; then
        DESKTOP_PATH="$HOME/Desktop/app-debug.apk"
        cp "$APK_PATH" "$DESKTOP_PATH"
        echo -e "${GREEN}✅ APK copiado al Desktop${NC}"
        echo "   📍 $DESKTOP_PATH"
    fi
    
    echo ""
    echo "📱 Pasos para instalar:"
    echo "   1. Copia el APK a tu dispositivo (USB, email, Bluetooth)"
    echo "   2. Abre el APK en el dispositivo"
    echo "   3. Toca 'Instalar' (acepta actualizar si ya está instalada)"
    echo "   4. ¡Listo! La app se actualizará sin perder datos"
    echo ""
    echo "📍 Ubicaciones del APK:"
    echo "   • Proyecto: $APK_PATH"
    if [ -f "$DESKTOP_PATH" ]; then
        echo "   • Escritorio: $DESKTOP_PATH"
    fi
    echo ""
}

# Función principal
main() {
    case "${1:-adb}" in
        "version"|"v")
            increment_version
            compile_app
            ;;
        "manual"|"m")
            compile_app
            if [ $? -eq 0 ]; then
                manual_install
            fi
            ;;
        "adb"|"a"|*)
            compile_app
            if [ $? -eq 0 ]; then
                install_adb
            fi
            ;;
    esac
}

# Ejecutar
main "$@"

echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
