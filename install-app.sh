#!/bin/bash

# Script de instalación rápida de StockVentasApp
# Autor: GitHub Copilot CLI
# Fecha: 18/11/2024

echo "================================================"
echo "   📱 Instalador de StockVentasApp"
echo "================================================"
echo ""

# Verificar si hay dispositivo conectado
if ! adb devices | grep -q "device$"; then
    echo "❌ Error: No hay dispositivo Android conectado"
    echo ""
    echo "Por favor:"
    echo "1. Conecta tu dispositivo Android por USB"
    echo "2. Activa la Depuración USB en el dispositivo"
    echo "3. Acepta la autorización de depuración"
    echo ""
    exit 1
fi

echo "✅ Dispositivo Android detectado"
echo ""

# Verificar si el APK existe
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"

if [ ! -f "$APK_PATH" ]; then
    echo "⚠️  APK no encontrado. Compilando..."
    echo ""
    ./gradlew assembleDebug
    
    if [ $? -ne 0 ]; then
        echo ""
        echo "❌ Error al compilar la aplicación"
        exit 1
    fi
fi

echo ""
echo "📦 Instalando aplicación..."
adb install -r "$APK_PATH"

if [ $? -eq 0 ]; then
    echo ""
    echo "================================================"
    echo "   ✅ Instalación completada con éxito"
    echo "================================================"
    echo ""
    echo "La app 'Stock y Ventas' está instalada en tu dispositivo"
    echo ""
    echo "🚀 Funcionalidades disponibles:"
    echo "   • Punto de Venta (POS) con carrito"
    echo "   • Gestión de productos e inventario"
    echo "   • Sistema de clientes con historial"
    echo "   • Descuentos rápidos y personalizados"
    echo "   • Analytics con gráficos avanzados"
    echo "   • Backup automático cifrado"
    echo "   • Notificaciones de stock bajo"
    echo "   • Caja chica con control de efectivo"
    echo "   • Escaneo de códigos de barras"
    echo ""
    echo "📖 Primeros pasos:"
    echo "   1. Abre 'Caja Chica' y crea una caja"
    echo "   2. Agrega productos desde 'Productos'"
    echo "   3. Agrega clientes desde 'Clientes'"
    echo "   4. Realiza tu primera venta en 'POS'"
    echo ""
else
    echo ""
    echo "❌ Error al instalar la aplicación"
    exit 1
fi
