# 🚀 Guía de Compilación y Ejecución

## 📋 Pre-requisitos

### Software Necesario:
1. ✅ **Android Studio** (Arctic Fox o superior)
2. ✅ **JDK 11** o superior
3. ✅ **Android SDK 24** (Android 7.0) o superior
4. ✅ **Kotlin Plugin** 1.9.0
5. ✅ **Gradle** 8.1.0

### Dispositivo:
- 📱 Dispositivo Android físico con cámara, o
- 💻 Emulador de Android (con soporte de cámara)

---

## 🔧 Configuración Inicial

### 1. Abrir el Proyecto

```bash
# Abrir Android Studio
# File → Open → Seleccionar carpeta: StockVentasApp
```

### 2. Sincronizar Gradle

```
Android Studio hará esto automáticamente.
Si no, manualmente:
File → Sync Project with Gradle Files
```

### 3. Verificar Dependencias

El archivo `build.gradle` debe incluir:

```gradle
dependencies {
    // Room Database
    implementation "androidx.room:room-runtime:2.5.0"
    kapt "androidx.room:room-compiler:2.5.0"
    implementation "androidx.room:room-ktx:2.5.0"
    
    // ML Kit Barcode Scanning
    implementation 'com.google.mlkit:barcode-scanning:17.0.3'
    
    // CameraX
    implementation "androidx.camera:camera-camera2:1.2.0"
    implementation "androidx.camera:camera-lifecycle:1.2.0"
    implementation "androidx.camera:camera-view:1.2.0"
    
    // Material Design
    implementation 'com.google.android.material:material:1.9.0'
    
    // Lifecycle components
    implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1"
    implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.6.1"
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1'
}
```

---

## 🏗️ Compilar el Proyecto

### Desde Android Studio:

#### Opción 1: Menú
```
Build → Make Project
O
Build → Rebuild Project (si hay problemas)
```

#### Opción 2: Atajo de Teclado
```
Ctrl + F9 (Windows/Linux)
Cmd + F9 (Mac)
```

### Desde Terminal:

```bash
cd /home/franco-marin/Documentos/StockVentasApp

# Limpiar y compilar
./gradlew clean build

# Solo compilar
./gradlew build
```

---

## ▶️ Ejecutar la Aplicación

### En Dispositivo Físico:

#### 1. Habilitar Opciones de Desarrollador
```
Configuración → Acerca del teléfono → 
Tocar 7 veces "Número de compilación"
```

#### 2. Habilitar Depuración USB
```
Configuración → Opciones de desarrollador → 
Activar "Depuración USB"
```

#### 3. Conectar y Ejecutar
```
1. Conectar el dispositivo con cable USB
2. En Android Studio: Run → Run 'app'
3. O presionar: Shift + F10
4. Seleccionar el dispositivo
```

### En Emulador:

#### 1. Crear Emulador
```
Tools → Device Manager → Create Device
Seleccionar un dispositivo (ej: Pixel 4)
Seleccionar imagen del sistema (Android 11+)
Finish
```

#### 2. Iniciar Emulador
```
Device Manager → Seleccionar emulador → Play
```

#### 3. Ejecutar App
```
Run → Run 'app'
O presionar: Shift + F10
```

---

## 🎥 Configurar Cámara en Emulador

### Para usar el escáner de códigos:

#### 1. Configurar Emulador con Cámara
```
Device Manager → Edit Device → 
Advanced Settings → Camera:
- Front: Webcam0 (tu cámara web)
- Back: Webcam0 (tu cámara web)
```

#### 2. O usar Imágenes de Prueba
```
En el emulador, cuando se active la cámara:
- Presiona el botón "..." (Extended Controls)
- Ve a "Camera"
- Selecciona una imagen con código de barras
```

---

## 🗄️ Migración de Base de Datos

### Automática
La app maneja automáticamente la migración de versión 3 a 4.

### Manual (si hay problemas)
```bash
# Desinstalar app del dispositivo
adb uninstall com.stockventas

# Reinstalar
Run → Run 'app'
```

---

## 🧪 Verificar Instalación

### Checklist:
1. ✅ App se instala sin errores
2. ✅ Pantalla principal muestra 4 opciones:
   - PUNTO DE VENTA (POS) - Nueva ⭐
   - Productos
   - Ventas
   - Reportes
3. ✅ Al entrar a POS se ve:
   - Botones de Escanear y Limpiar
   - Área de carrito (vacía)
   - Panel de resumen
4. ✅ Botón de escanear abre la cámara
5. ✅ Se pueden agregar productos

---

## 🐛 Solución de Problemas

### Error: "Room database migration required"
**Solución:**
```bash
# Opción 1: Limpiar datos de la app
Settings → Apps → StockVentas → Clear Data

# Opción 2: Desinstalar y reinstalar
adb uninstall com.stockventas
```

### Error: "Camera permission denied"
**Solución:**
```
En el dispositivo:
Settings → Apps → StockVentas → Permissions → 
Permitir "Camera"
```

### Error: "Gradle sync failed"
**Solución:**
```
1. File → Invalidate Caches → Invalidate and Restart
2. Build → Clean Project
3. Build → Rebuild Project
```

### Error: "SDK not found"
**Solución:**
```
Tools → SDK Manager → 
Verificar que Android SDK 24+ esté instalado
```

### Error de Compilación
**Solución:**
```bash
# Limpiar y reconstruir
./gradlew clean
./gradlew build --refresh-dependencies
```

---

## 📱 Probar Funcionalidades

### 1. Probar POS
```
1. Abrir app
2. Tocar "PUNTO DE VENTA (POS)"
3. Tocar "📷 Escanear"
4. Apuntar a un código de barras
5. Verificar que el producto se agregue
```

### 2. Agregar Producto de Prueba
```
1. Ir a "Productos"
2. Presionar "+"
3. Llenar datos:
   - Nombre: "Producto Test"
   - Precio: 100
   - Costo: 50
   - Stock: 10
   - Código: 123456789
4. Guardar
```

### 3. Probar Venta Completa
```
1. Ir a POS
2. Escanear producto de prueba
3. Ajustar cantidad si deseas
4. Presionar "COBRAR"
5. Seleccionar método de pago
6. Confirmar
7. Verificar mensaje de éxito
```

### 4. Verificar en Ventas
```
1. Ir a "Ventas"
2. Verificar que aparezca la venta
3. Verificar que muestre:
   - Producto vendido
   - Ganancia calculada
   - Método de pago
```

---

## 📊 Logs y Debug

### Ver Logs en Android Studio:
```
View → Tool Windows → Logcat
Filtrar por: "StockVentas" o "POSActivity"
```

### Comandos útiles:
```bash
# Ver logs en tiempo real
adb logcat | grep StockVentas

# Ver solo errores
adb logcat | grep -E "E/StockVentas"

# Limpiar logs
adb logcat -c
```

---

## 🎯 Build para Producción

### Generar APK:
```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```

### Generar AAB (para Google Play):
```
Build → Build Bundle(s) / APK(s) → Build Bundle(s)
```

### Ubicación de archivos:
```
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/bundle/release/app-release.aab
```

---

## 📚 Recursos Adicionales

### Documentación:
- `README.md` - Información general del proyecto
- `CAMBIOS_POS.md` - Cambios técnicos detallados
- `GUIA_RAPIDA_POS.md` - Manual de usuario
- `RESUMEN_IMPLEMENTACION.md` - Resumen técnico

### Links Útiles:
- [Documentación de Android](https://developer.android.com)
- [Kotlin Docs](https://kotlinlang.org/docs/home.html)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [ML Kit Barcode](https://developers.google.com/ml-kit/vision/barcode-scanning)

---

## ✅ Checklist Final

Antes de considerar completa la instalación:

- [ ] Proyecto compila sin errores
- [ ] App se instala en dispositivo/emulador
- [ ] Pantalla principal muestra POS
- [ ] POS abre correctamente
- [ ] Cámara funciona para escaneo
- [ ] Se pueden agregar productos al carrito
- [ ] Se pueden realizar ventas
- [ ] Stock se actualiza correctamente
- [ ] Ventas se registran con ganancia
- [ ] No hay crashes

---

## 🆘 Soporte

Si encuentras problemas que no están en esta guía:

1. Revisa los logs en Logcat
2. Verifica que todas las dependencias estén instaladas
3. Asegúrate de que la versión de la BD sea 4
4. Prueba limpiar y reconstruir el proyecto

---

**¡Listo para vender! 🎉**

Tu sistema POS está configurado y funcionando.
