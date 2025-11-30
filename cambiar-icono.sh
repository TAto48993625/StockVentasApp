#!/bin/bash

# Script para cambiar el icono de la app StockVentas
# Autor: GitHub Copilot
# Fecha: 2025-11-21

echo "═══════════════════════════════════════════════════════════════════"
echo "        🎨 CAMBIAR ICONO DE LA APP"
echo "═══════════════════════════════════════════════════════════════════"
echo ""

# Verificar que existe el archivo de icono
ICON_FILE="Gemini_Generated_Image_ushascushascusha.png"

if [ ! -f "$ICON_FILE" ]; then
    echo "❌ No se encontró el archivo: $ICON_FILE"
    echo ""
    echo "Coloca tu icono en la raíz del proyecto y nómbralo:"
    echo "  $ICON_FILE"
    echo ""
    echo "O edita este script para usar otro nombre."
    exit 1
fi

echo "✅ Archivo de icono encontrado: $ICON_FILE"
echo ""

# Generar iconos con Python
python3 << 'PYTHONSCRIPT'
from PIL import Image, ImageDraw
import os

source_image = "Gemini_Generated_Image_ushascushascusha.png"

# Tamaños para Android (launcher icons)
launcher_sizes = {
    'mipmap-mdpi': 48,
    'mipmap-hdpi': 72,
    'mipmap-xhdpi': 96,
    'mipmap-xxhdpi': 144,
    'mipmap-xxxhdpi': 192
}

# Tamaños para foreground (108dp safe zone)
foreground_sizes = {
    'mipmap-mdpi': 108,
    'mipmap-hdpi': 162,
    'mipmap-xhdpi': 216,
    'mipmap-xxhdpi': 324,
    'mipmap-xxxhdpi': 432
}

print("📱 Generando iconos desde:", source_image)
original = Image.open(source_image)
print(f"   Tamaño original: {original.size}")
print()

# 1. Generar ic_launcher.png
print("1️⃣  Generando ic_launcher.png...")
for folder, size in launcher_sizes.items():
    output_path = f"app/src/main/res/{folder}/ic_launcher.png"
    resized = original.resize((size, size), Image.Resampling.LANCZOS)
    resized.save(output_path, "PNG", optimize=True)
    print(f"   ✅ {folder}/ic_launcher.png ({size}x{size})")

print()

# 2. Generar ic_launcher_round.png
print("2️⃣  Generando ic_launcher_round.png...")
for folder, size in launcher_sizes.items():
    output_path = f"app/src/main/res/{folder}/ic_launcher_round.png"
    
    resized = original.resize((size, size), Image.Resampling.LANCZOS)
    
    # Crear máscara circular
    mask = Image.new('L', (size, size), 0)
    draw = ImageDraw.Draw(mask)
    draw.ellipse((0, 0, size, size), fill=255)
    
    # Aplicar máscara
    output = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    output.paste(resized, (0, 0))
    output.putalpha(mask)
    
    output.save(output_path, "PNG", optimize=True)
    print(f"   ✅ {folder}/ic_launcher_round.png ({size}x{size})")

print()

# 3. Generar ic_launcher_foreground.png (Adaptive Icons)
print("3️⃣  Generando ic_launcher_foreground.png...")
for folder, size in foreground_sizes.items():
    output_path = f"app/src/main/res/{folder}/ic_launcher_foreground.png"
    resized = original.resize((size, size), Image.Resampling.LANCZOS)
    resized.save(output_path, "PNG", optimize=True)
    print(f"   ✅ {folder}/ic_launcher_foreground.png ({size}x{size})")

print()

# 4. Generar logo para pantalla de login
print("4️⃣  Generando app_logo.png (para login)...")
logo = original.resize((512, 512), Image.Resampling.LANCZOS)
logo.save("app/src/main/res/drawable/app_logo.png", "PNG", optimize=True)
print("   ✅ drawable/app_logo.png (512x512)")

print()
print("✨ ¡Todos los iconos generados exitosamente!")
PYTHONSCRIPT

if [ $? -eq 0 ]; then
    echo ""
    echo "═══════════════════════════════════════════════════════════════════"
    echo "✅ ICONOS ACTUALIZADOS"
    echo "═══════════════════════════════════════════════════════════════════"
    echo ""
    echo "Ahora necesitas compilar e instalar la app:"
    echo ""
    echo "  ./gradlew assembleDebug"
    echo "  adb install -r app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "O usa el script rápido:"
    echo "  ./reinstall-app.sh"
    echo ""
else
    echo ""
    echo "❌ Error al generar iconos"
    exit 1
fi
