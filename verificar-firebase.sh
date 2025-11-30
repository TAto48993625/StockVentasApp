#!/bin/bash

echo "╔═══════════════════════════════════════════════════════════╗"
echo "║  🔥 Verificación de Configuración Firebase               ║"
echo "╚═══════════════════════════════════════════════════════════╝"
echo ""

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 1. Verificar google-services.json
echo "1️⃣  Verificando google-services.json..."
if [ -f "app/google-services.json" ]; then
    echo -e "${GREEN}✅ google-services.json encontrado${NC}"
    PROJECT_ID=$(grep -o '"project_id": "[^"]*' app/google-services.json | cut -d'"' -f4)
    echo "   📦 Project ID: $PROJECT_ID"
else
    echo -e "${RED}❌ google-services.json NO encontrado${NC}"
    echo "   Por favor, descarga el archivo desde Firebase Console"
    exit 1
fi

echo ""

# 2. Verificar dependencias Firebase en build.gradle
echo "2️⃣  Verificando dependencias Firebase..."
if grep -q "firebase" app/build.gradle; then
    echo -e "${GREEN}✅ Dependencias Firebase encontradas:${NC}"
    grep "firebase" app/build.gradle | grep -v "//" | sed 's/^/   /'
else
    echo -e "${RED}❌ No se encontraron dependencias Firebase${NC}"
fi

echo ""

# 3. Verificar plugin de Google Services
echo "3️⃣  Verificando plugin google-services..."
if grep -q "com.google.gms.google-services" app/build.gradle; then
    echo -e "${GREEN}✅ Plugin google-services configurado${NC}"
else
    echo -e "${RED}❌ Plugin google-services NO configurado${NC}"
fi

echo ""

# 4. Verificar archivos de sincronización
echo "4️⃣  Verificando archivos de sincronización..."

if [ -f "app/src/main/java/com/stockventas/firebase/FirebaseManager.kt" ]; then
    echo -e "${GREEN}✅ FirebaseManager.kt encontrado${NC}"
    
    if grep -q "setPersistenceEnabled" app/src/main/java/com/stockventas/firebase/FirebaseManager.kt; then
        echo -e "${GREEN}   ✓ Persistencia offline habilitada${NC}"
    else
        echo -e "${YELLOW}   ⚠ Persistencia offline NO habilitada${NC}"
    fi
else
    echo -e "${RED}❌ FirebaseManager.kt NO encontrado${NC}"
fi

if [ -f "app/src/main/java/com/stockventas/firebase/SyncManager.kt" ]; then
    echo -e "${GREEN}✅ SyncManager.kt encontrado${NC}"
else
    echo -e "${RED}❌ SyncManager.kt NO encontrado${NC}"
fi

echo ""

# 5. Verificar compilación
echo "5️⃣  Compilando proyecto..."
./gradlew assembleDebug --quiet 2>&1 | tail -5
if [ ${PIPESTATUS[0]} -eq 0 ]; then
    echo -e "${GREEN}✅ Compilación exitosa${NC}"
else
    echo -e "${RED}❌ Error en compilación${NC}"
    echo "   Ejecuta: ./gradlew assembleDebug para ver detalles"
fi

echo ""

# 6. Verificar dispositivo/emulador
echo "6️⃣  Verificando dispositivos Android..."
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l)
if [ $DEVICES -gt 0 ]; then
    echo -e "${GREEN}✅ $DEVICES dispositivo(s) conectado(s)${NC}"
    adb devices | grep "device$" | sed 's/^/   /'
else
    echo -e "${YELLOW}⚠ No hay dispositivos conectados${NC}"
    echo "   Conecta un dispositivo o inicia un emulador"
fi

echo ""
echo "╔═══════════════════════════════════════════════════════════╗"
echo "║  📋 Resumen                                               ║"
echo "╚═══════════════════════════════════════════════════════════╝"
echo ""

# Instalar si hay dispositivo conectado
if [ $DEVICES -gt 0 ]; then
    echo "¿Deseas instalar la aplicación? (s/n)"
    read -r INSTALL
    if [ "$INSTALL" = "s" ] || [ "$INSTALL" = "S" ]; then
        echo ""
        echo "📲 Instalando aplicación..."
        ./gradlew installDebug
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✅ Aplicación instalada correctamente${NC}"
            echo ""
            echo "📱 Pasos siguientes:"
            echo "   1. Abre la aplicación en tu dispositivo"
            echo "   2. Inicia sesión (menú → Login)"
            echo "   3. Ve a menú → Sincronizar"
            echo ""
            echo "🔍 Para ver logs en tiempo real:"
            echo "   ./diagnostico-sync.sh"
        else
            echo -e "${RED}❌ Error al instalar aplicación${NC}"
        fi
    fi
else
    echo "ℹ️  Conecta un dispositivo para instalar la aplicación"
fi

echo ""
echo "✨ Verificación completada"
