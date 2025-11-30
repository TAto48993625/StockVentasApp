#!/bin/bash

# Script para solucionar problemas de login en StockVentas
# Autor: GitHub Copilot
# Fecha: 2025-11-21

echo "═══════════════════════════════════════════════════════════════════"
echo "        🔧 SOLUCIONADOR DE PROBLEMAS DE LOGIN"
echo "═══════════════════════════════════════════════════════════════════"
echo ""

# Verificar que hay un dispositivo conectado
if ! adb devices | grep -q "device$"; then
    echo "❌ No hay ningún dispositivo conectado"
    echo ""
    echo "Por favor:"
    echo "1. Conecta un dispositivo físico, o"
    echo "2. Inicia el emulador con: ./iniciar_emulador.sh"
    exit 1
fi

echo "✅ Dispositivo detectado"
echo ""

# Mostrar menú
echo "Selecciona una opción:"
echo ""
echo "1) Limpiar datos de la app (Recomendado)"
echo "2) Reinstalar la app"
echo "3) Ver usuarios en la base de datos"
echo "4) Abrir diagnóstico en la app"
echo "5) Ver logs de la app"
echo "0) Salir"
echo ""
read -p "Opción: " opcion

case $opcion in
    1)
        echo ""
        echo "🧹 Limpiando datos de la app..."
        adb shell pm clear com.stockventas
        echo ""
        echo "✅ Datos limpiados exitosamente"
        echo ""
        echo "📱 Abriendo la app..."
        adb shell am start -n com.stockventas/.ui.auth.LoginActivity
        echo ""
        echo "✅ Ahora puedes iniciar sesión con:"
        echo "   Usuario: admin"
        echo "   Contraseña: admin123"
        ;;
    
    2)
        echo ""
        echo "🗑️  Desinstalando app..."
        adb uninstall com.stockventas
        echo ""
        echo "📦 Instalando app..."
        adb install -r app/build/outputs/apk/debug/app-debug.apk
        echo ""
        echo "✅ App reinstalada exitosamente"
        echo ""
        echo "📱 Abriendo la app..."
        adb shell am start -n com.stockventas/.ui.auth.LoginActivity
        echo ""
        echo "✅ Ahora puedes iniciar sesión con:"
        echo "   Usuario: admin"
        echo "   Contraseña: admin123"
        ;;
    
    3)
        echo ""
        echo "📊 Obteniendo base de datos..."
        adb pull /data/data/com.stockventas/databases/stock_ventas_database /tmp/
        echo ""
        echo "👥 Usuarios en la base de datos:"
        echo ""
        sqlite3 /tmp/stock_ventas_database << EOF
.mode column
.headers on
SELECT id, username, fullName, role, isActive FROM users;
EOF
        echo ""
        ;;
    
    4)
        echo ""
        echo "📱 Abriendo diagnóstico en la app..."
        adb shell am start -n com.stockventas/.ui.auth.DiagnosticActivity
        echo ""
        echo "✅ Revisa la pantalla del dispositivo para ver el diagnóstico"
        ;;
    
    5)
        echo ""
        echo "📋 Mostrando logs (Ctrl+C para detener)..."
        echo ""
        adb logcat | grep -i "stockventas\|login\|auth"
        ;;
    
    0)
        echo ""
        echo "👋 ¡Hasta luego!"
        exit 0
        ;;
    
    *)
        echo ""
        echo "❌ Opción inválida"
        exit 1
        ;;
esac

echo ""
echo "═══════════════════════════════════════════════════════════════════"
echo "✨ ¡Listo!"
echo "═══════════════════════════════════════════════════════════════════"
