#!/bin/bash

echo "======================================"
echo "🔍 VERIFICADOR DE PRODUCTOS EN FIREBASE"
echo "======================================"
echo ""

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}📱 Verificando productos en dispositivos locales...${NC}"
echo ""

# Verificar si hay dispositivo conectado
if ! adb devices | grep -q "device$"; then
    echo -e "${RED}❌ No hay dispositivos conectados${NC}"
    echo "Conecta un dispositivo con ADB y vuelve a ejecutar"
    exit 1
fi

echo -e "${YELLOW}📊 Productos en la base de datos LOCAL del dispositivo:${NC}"
echo ""

# Comando SQL para obtener productos locales
adb shell "su -c 'sqlite3 /data/data/com.stockventas/databases/stock_ventas_db \"SELECT id, name, price, stock, createdAt FROM products ORDER BY id;\"'" 2>/dev/null || \
adb shell "run-as com.stockventas sqlite3 databases/stock_ventas_db \"SELECT id, name, price, stock, createdAt FROM products ORDER BY id;\"" 2>/dev/null || \
{
    echo -e "${YELLOW}⚠️  No se pudo acceder directamente a la base de datos${NC}"
    echo "Mostrando logs de la app en su lugar..."
    echo ""
}

# Contar productos locales
echo ""
PRODUCTOS_LOCALES=$(adb shell "su -c 'sqlite3 /data/data/com.stockventas/databases/stock_ventas_db \"SELECT COUNT(*) FROM products;\"'" 2>/dev/null || \
adb shell "run-as com.stockventas sqlite3 databases/stock_ventas_db \"SELECT COUNT(*) FROM products;\"" 2>/dev/null || echo "?")

echo -e "${GREEN}Total de productos LOCALES: ${PRODUCTOS_LOCALES}${NC}"
echo ""
echo "======================================"
echo ""

echo -e "${BLUE}🔥 Instrucciones para verificar en Firebase Console:${NC}"
echo ""
echo "1. Ve a: https://console.firebase.google.com"
echo "2. Selecciona tu proyecto: stockventasapp-cecf0"
echo "3. Ve a: Firestore Database"
echo "4. Busca la ruta: businesses/[tu-user-id]/products"
echo "5. Cuenta cuántos productos hay"
echo ""
echo -e "${YELLOW}📝 Comparación:${NC}"
echo "   - Si hay MENOS productos en Firebase que locales → Se perdieron datos"
echo "   - Si son IGUALES → Todo bien"
echo "   - Si hay MÁS en Firebase → Ya tienes datos de ambos dispositivos"
echo ""
echo "======================================"
echo ""

echo -e "${BLUE}🔄 Para recuperar productos de ambos dispositivos:${NC}"
echo ""
echo "1. Instala la app actualizada en AMBOS dispositivos:"
echo "   adb install -r app/build/outputs/apk/debug/app-debug.apk"
echo ""
echo "2. En cada dispositivo:"
echo "   - Abre la app"
echo "   - Ve al menú ⋮ (tres puntos)"
echo "   - Toca 'Sincronizar'"
echo "   - Espera a que termine"
echo ""
echo "3. Verifica los logs mientras sincroniza:"
echo "   ./diagnostico-sync.sh"
echo ""
echo "======================================"
echo ""

echo -e "${GREEN}✅ Verificación completa${NC}"
echo ""
echo "¿Quieres ver los logs de sincronización en tiempo real? (s/n)"
read -r respuesta

if [[ "$respuesta" == "s" || "$respuesta" == "S" ]]; then
    echo ""
    echo -e "${BLUE}📡 Mostrando logs de sincronización...${NC}"
    echo -e "${YELLOW}Presiona Ctrl+C para detener${NC}"
    echo ""
    adb logcat | grep -E "SyncManager|Firebase"
fi
