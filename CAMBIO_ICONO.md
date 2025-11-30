# 🎨 CAMBIO DE ICONO - STOCKVENTAS APP

## ✅ Estado: Completado

Se actualizó el icono de la app usando la imagen `Gemini_Generated_Image_ushascushascusha.png`

---

## 📱 Iconos Generados

Se generaron automáticamente todos los tamaños necesarios para Android:

### 1. **ic_launcher.png** (Icono cuadrado)
- mipmap-mdpi: 48x48px
- mipmap-hdpi: 72x72px
- mipmap-xhdpi: 96x96px
- mipmap-xxhdpi: 144x144px
- mipmap-xxxhdpi: 192x192px

### 2. **ic_launcher_round.png** (Icono redondo)
- mipmap-mdpi: 48x48px
- mipmap-hdpi: 72x72px
- mipmap-xhdpi: 96x96px
- mipmap-xxhdpi: 144x144px
- mipmap-xxxhdpi: 192x192px

### 3. **ic_launcher_foreground.png** (Adaptive Icons - Android 8+)
- mipmap-mdpi: 108x108px
- mipmap-hdpi: 162x162px
- mipmap-xhdpi: 216x216px
- mipmap-xxhdpi: 324x324px
- mipmap-xxxhdpi: 432x432px

### 4. **app_logo.png** (Logo en pantalla de login)
- drawable/app_logo.png: 512x512px

---

## 🚀 Cómo Ver el Nuevo Icono

### Opción 1: Instalar en dispositivo actual
```bash
cd ~/Documentos/StockVentasApp

# Si el emulador está corriendo
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Si no está corriendo, iniciar emulador primero
./iniciar_emulador.sh
# Esperar a que inicie, luego:
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Opción 2: Usar script automatizado
```bash
cd ~/Documentos/StockVentasApp
./reinstall-app.sh
```

---

## 🔄 Cambiar el Icono en el Futuro

Si quieres cambiar el icono de nuevo:

### Método 1: Usar el script automático
```bash
cd ~/Documentos/StockVentasApp

# 1. Reemplaza la imagen (debe tener este nombre exacto)
#    Gemini_Generated_Image_ushascushascusha.png

# 2. Ejecuta el script
./cambiar-icono.sh

# 3. Compila e instala
./reinstall-app.sh
```

### Método 2: Manual
1. Coloca tu imagen PNG en la raíz del proyecto
2. Edita `cambiar-icono.sh` para usar el nombre de tu archivo
3. Ejecuta `./cambiar-icono.sh`
4. Compila: `./gradlew assembleDebug`
5. Instala: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

---

## 📋 Requisitos de la Imagen

Para obtener mejores resultados, tu imagen debe:

- ✅ Formato: PNG
- ✅ Tamaño recomendado: 1024x1024px o superior (cuadrada)
- ✅ Fondo: Puede ser transparente o de color
- ✅ Contenido: Centrado con márgenes (safe zone)
- ✅ Resolución: Alta calidad

### Guía de Safe Zone
```
┌─────────────────────────┐
│  ┌───────────────────┐  │  ← Margen de seguridad
│  │                   │  │
│  │    TU LOGO        │  │  ← Área visible en todos
│  │                   │  │     los dispositivos
│  └───────────────────┘  │
└─────────────────────────┘
```

**Recomendación**: Deja un margen del 20% alrededor de tu logo

---

## 🎨 Formatos Soportados

El script genera iconos para:

- ✅ Android 5.0 - 7.1 (Icono cuadrado/redondo)
- ✅ Android 8.0+ (Adaptive Icons con foreground/background)
- ✅ Todos los tamaños de pantalla (mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi)

---

## 📁 Archivos Modificados

```
app/src/main/res/
├── mipmap-mdpi/
│   ├── ic_launcher.png           ✅ Actualizado
│   ├── ic_launcher_round.png     ✅ Actualizado
│   └── ic_launcher_foreground.png ✅ Actualizado
├── mipmap-hdpi/
│   ├── ic_launcher.png           ✅ Actualizado
│   ├── ic_launcher_round.png     ✅ Actualizado
│   └── ic_launcher_foreground.png ✅ Actualizado
├── mipmap-xhdpi/
│   ├── ic_launcher.png           ✅ Actualizado
│   ├── ic_launcher_round.png     ✅ Actualizado
│   └── ic_launcher_foreground.png ✅ Actualizado
├── mipmap-xxhdpi/
│   ├── ic_launcher.png           ✅ Actualizado
│   ├── ic_launcher_round.png     ✅ Actualizado
│   └── ic_launcher_foreground.png ✅ Actualizado
├── mipmap-xxxhdpi/
│   ├── ic_launcher.png           ✅ Actualizado
│   ├── ic_launcher_round.png     ✅ Actualizado
│   └── ic_launcher_foreground.png ✅ Actualizado
└── drawable/
    └── app_logo.png              ✅ Actualizado
```

---

## 🔧 Script Creado

Se creó el script `cambiar-icono.sh` que:

1. ✅ Verifica que exista la imagen de origen
2. ✅ Genera todos los tamaños automáticamente
3. ✅ Crea iconos cuadrados
4. ✅ Crea iconos redondos (con máscara circular)
5. ✅ Crea foreground para Adaptive Icons
6. ✅ Actualiza el logo de login
7. ✅ Muestra instrucciones de instalación

---

## 🐛 Solución de Problemas

### El icono no cambia después de instalar

**Causa**: Android cachea los iconos del launcher

**Solución**:
```bash
# Método 1: Desinstalar y reinstalar
adb uninstall com.stockventas
adb install app/build/outputs/apk/debug/app-debug.apk

# Método 2: Limpiar caché del launcher
adb shell pm clear com.android.launcher3
# o
adb reboot
```

### La imagen se ve pixelada

**Causa**: Imagen de origen de baja resolución

**Solución**: Usa una imagen de al menos 1024x1024px

### Error al generar iconos

**Causa**: PIL/Pillow no instalado

**Solución**:
```bash
pip3 install Pillow
```

---

## ✅ Verificación

Para verificar que los iconos se generaron correctamente:

```bash
cd ~/Documentos/StockVentasApp

# Ver todos los iconos
find app/src/main/res/mipmap-* -name "ic_launcher*" -type f

# Ver tamaños
ls -lh app/src/main/res/mipmap-*/ic_launcher.png
```

---

## 📸 Resultado

Después de instalar la app:

1. **Launcher**: El icono nuevo aparecerá en la lista de apps
2. **Login**: El logo nuevo aparecerá en la pantalla de inicio de sesión
3. **Recientes**: El icono nuevo aparecerá en la lista de apps recientes

---

## 🎉 ¡Completado!

El icono de la app ha sido actualizado exitosamente. 

**Próximos pasos**:
1. Compila la app si aún no lo hiciste: `./gradlew assembleDebug`
2. Instala en el dispositivo: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
3. Verifica que el icono se vea bien

---

**Fecha**: 2025-11-21  
**App**: StockVentas v1.0  
**Icono**: Gemini_Generated_Image_ushascushascusha.png
