#!/bin/bash

# Script para probar sincronización Firebase
# Autor: GitHub Copilot
# Fecha: 2025-11-21

echo "═══════════════════════════════════════════════════════════════════"
echo "   🧪 TEST DE SINCRONIZACIÓN FIREBASE"
echo "═══════════════════════════════════════════════════════════════════"
echo ""

# Verificar conexión
if ! adb devices | grep -q "device$"; then
    echo "❌ No hay dispositivo conectado"
    exit 1
fi

echo "✅ Dispositivo detectado"
echo ""

# Verificar que la app esté instalada
if ! adb shell pm list packages | grep -q "com.stockventas"; then
    echo "❌ La app no está instalada"
    echo "Ejecuta: adb install -r app/build/outputs/apk/debug/app-debug.apk"
    exit 1
fi

echo "✅ App instalada"
echo ""

# Menú
echo "Selecciona una prueba:"
echo ""
echo "1) Abrir app y ver estado de Firebase"
echo "2) Abrir pantalla de login Firebase"
echo "3) Forzar sincronización"
echo "4) Ver logs de sincronización"
echo "5) Limpiar datos y reiniciar"
echo "0) Salir"
echo ""
read -p "Opción: " opcion

case $opcion in
    1)
        echo ""
        echo "📱 Abriendo MainActivity..."
        adb shell am start -n com.stockventas/.ui.MainActivity
        echo ""
        echo "✅ App abierta"
        echo ""
        echo "Verifica en la pantalla:"
        echo "• Si aparece mensaje 'Inicia sesión en Firebase...'"
        echo "• Menu (⋮) → Sincronizar Ahora"
        ;;
    
    2)
        echo ""
        echo "🔐 Abriendo pantalla de login Firebase..."
        adb shell am start -n com.stockventas/.ui.firebase.FirebaseAuthActivity
        echo ""
        echo "✅ Pantalla de login abierta"
        echo ""
        echo "En el dispositivo:"
        echo "1. Crear cuenta (primera vez):"
        echo "   Email: tunegocio@gmail.com"
        echo "   Password: MiNegocio2024"
        echo ""
        echo "2. O iniciar sesión (segunda vez):"
        echo "   Usa las mismas credenciales"
        ;;
    
    3)
        echo ""
        echo "🔄 Forzando sincronización..."
        echo ""
        echo "Esto requiere que:"
        echo "1. La app esté abierta en MainActivity"
        echo "2. Hayas iniciado sesión en Firebase"
        echo ""
        read -p "¿Continuar? (s/n): " continuar
        
        if [ "$continuar" = "s" ]; then
            echo ""
            echo "Abriendo MainActivity..."
            adb shell am start -n com.stockventas/.ui.MainActivity
            sleep 2
            echo "Para sincronizar, en el dispositivo:"
            echo "• Menu (⋮) → Sincronizar Ahora"
        fi
        ;;
    
    4)
        echo ""
        echo "📋 Logs de sincronización (Ctrl+C para detener):"
        echo ""
        adb logcat | grep -i "sync\|firebase\|firestore" --line-buffered
        ;;
    
    5)
        echo ""
        echo "⚠️  ADVERTENCIA: Esto borrará todos los datos locales"
        read -p "¿Estás seguro? (s/n): " confirmar
        
        if [ "$confirmar" = "s" ]; then
            echo ""
            echo "🧹 Limpiando datos..."
            adb shell pm clear com.stockventas
            echo ""
            echo "✅ Datos limpiados"
            echo ""
            echo "📱 Abriendo app..."
            adb shell am start -n com.stockventas/.ui.auth.LoginActivity
            echo ""
            echo "Ahora:"
            echo "1. Login: admin/admin123"
            echo "2. Menu → Sincronizar Ahora"
            echo "3. Login Firebase con las mismas credenciales"
        fi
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
echo ""
echo "💡 TIPS:"
echo "• Las credenciales de Firebase son diferentes al login local"
echo "• Login local: admin/admin123"
echo "• Login Firebase: tunegocio@gmail.com / MiNegocio2024"
echo "• La sincronización requiere internet"
echo ""
