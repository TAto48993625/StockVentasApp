#!/bin/bash

echo "=== Diagnóstico de Sincronización Firebase ==="
echo ""

# Verificar si la app está instalada
echo "1. Verificando si la app está instalada..."
adb shell pm list packages | grep com.stockventas
if [ $? -eq 0 ]; then
    echo "✅ App instalada"
else
    echo "❌ App NO instalada"
    exit 1
fi

echo ""
echo "2. Limpiando logs anteriores..."
adb logcat -c

echo ""
echo "3. Iniciando captura de logs de Firebase..."
echo "   Presiona Ctrl+C después de probar la sincronización"
echo ""

# Capturar logs específicos de Firebase y sincronización
adb logcat | grep -E "(SyncManager|FirebaseManager|FirebaseAuth|FirebaseFirestore|stockventas)"
