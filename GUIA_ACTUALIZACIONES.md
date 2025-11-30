# 📱 Guía Completa: Cómo Actualizar la App

## 🚀 Opción 1: Script Automático (RECOMENDADO)

He creado un script que hace todo por ti. Úsalo así:

```bash
cd /home/franco-marin/Documentos/StockVentasApp

# Actualizar via ADB (si el dispositivo está conectado)
./actualizar-app.sh

# O generar APK para instalación manual
./actualizar-app.sh manual

# O incrementar versión y compilar
./actualizar-app.sh version
```

### Lo que hace el script:
- ✅ Compila la app automáticamente
- ✅ Instala via ADB si hay dispositivo conectado
- ✅ O copia el APK al escritorio para instalación manual
- ✅ Muestra el tamaño y ubicación del APK
- ✅ Puede incrementar la versión automáticamente

---

## 🔧 Opción 2: Manual (Paso a Paso)

### PASO 1: Hacer tus Cambios
Edita los archivos que necesites:
```bash
# Por ejemplo, editar un Activity
nano app/src/main/java/com/stockventas/ui/MainActivity.kt

# O un layout
nano app/src/main/res/layout/activity_main.xml
```

### PASO 2: Compilar
```bash
cd /home/franco-marin/Documentos/StockVentasApp
./gradlew assembleDebug
```

Si hay errores, aparecerán en pantalla. Corrígelos y vuelve a compilar.

### PASO 3A: Instalar via ADB (Dispositivo Conectado)
```bash
# Verificar que el dispositivo esté conectado
adb devices

# Instalar/actualizar
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### PASO 3B: Instalar Manualmente (Sin Cable)
```bash
# El APK está en:
app/build/outputs/apk/debug/app-debug.apk

# Cópialo a tu dispositivo y ábrelo para instalar
```

---

## 📊 Incrementar Número de Versión

Cada vez que hagas cambios importantes, deberías incrementar la versión:

### Opción A: Con el Script
```bash
./actualizar-app.sh version
```

### Opción B: Manual
Edita `app/build.gradle`:
```gradle
defaultConfig {
    applicationId "com.stockventas"
    minSdk 24
    targetSdk 34
    versionCode 2        // <- Incrementa este número (era 1)
    versionName "1.1"    // <- Incrementa esto también (era "1.0")
}
```

---

## 🎯 Flujo de Trabajo Típico

### Corrección Pequeña (Bug Fix):
```bash
# 1. Editar archivo
nano app/src/main/java/com/stockventas/ui/MainActivity.kt

# 2. Compilar e instalar
./actualizar-app.sh
```

### Cambio Grande (Nueva Funcionalidad):
```bash
# 1. Editar archivos necesarios
# ... hacer tus cambios ...

# 2. Incrementar versión, compilar e instalar
./actualizar-app.sh version
```

### Sin Dispositivo Conectado:
```bash
# Generar APK para instalación manual
./actualizar-app.sh manual

# El APK se copiará al Escritorio
# Envíalo a tu dispositivo e instálalo
```

---

## 🔄 Ejemplos de Actualizaciones Comunes

### 1. Cambiar un Texto en la UI
```bash
# Editar
nano app/src/main/res/values/strings.xml

# Compilar e instalar
./actualizar-app.sh
```

### 2. Modificar una Función
```bash
# Editar
nano app/src/main/java/com/stockventas/firebase/SyncManager.kt

# Compilar e instalar
./actualizar-app.sh
```

### 3. Cambiar Colores/Estilos
```bash
# Editar
nano app/src/main/res/values/colors.xml

# Compilar e instalar
./actualizar-app.sh
```

### 4. Agregar una Nueva Pantalla
```bash
# Crear archivos necesarios (Activity, Layout, etc.)
# ...

# Incrementar versión y actualizar
./actualizar-app.sh version
```

---

## 📦 Opciones del Script actualizar-app.sh

```bash
# Uso básico (instala via ADB si está conectado)
./actualizar-app.sh

# Instalación manual (genera APK y lo copia al escritorio)
./actualizar-app.sh manual
./actualizar-app.sh m

# Incrementar versión automáticamente
./actualizar-app.sh version
./actualizar-app.sh v

# Ayuda
./actualizar-app.sh help
```

---

## 🐛 Solución de Problemas

### Error: "BUILD FAILED"
**Causa:** Error de compilación en el código
**Solución:** 
```bash
# Ver detalles del error
./gradlew assembleDebug

# Corrige los errores que aparezcan y vuelve a intentar
```

### Error: "Installation failed"
**Causa:** Problemas con ADB o espacio insuficiente
**Solución:**
```bash
# Reiniciar ADB
adb kill-server
adb start-server

# O usa instalación manual
./actualizar-app.sh manual
```

### Error: "Signature mismatch"
**Causa:** Intentas instalar sobre una versión firmada diferente
**Solución:**
```bash
# Desinstalar la app primero
adb uninstall com.stockventas

# Luego instalar de nuevo
./actualizar-app.sh
```

---

## ⚡ Tips y Trucos

### 1. Compilación Rápida
```bash
# Compilar solo lo que cambió (más rápido)
./gradlew assembleDebug --no-rebuild
```

### 2. Limpiar y Compilar
```bash
# Si hay problemas, limpia primero
./gradlew clean assembleDebug
```

### 3. Ver Logs Durante Instalación
```bash
# Terminal 1: Ver logs
./diagnostico-sync.sh

# Terminal 2: Instalar
./actualizar-app.sh
```

### 4. Compilar Versión Release (Producción)
```bash
# Para publicar en Play Store
./gradlew assembleRelease

# El APK estará en:
# app/build/outputs/apk/release/app-release.apk
```

---

## 📝 Checklist Antes de Actualizar

- [ ] ¿Hiciste todos los cambios necesarios?
- [ ] ¿Probaste que compila sin errores?
- [ ] ¿Incrementaste la versión si es necesario?
- [ ] ¿Tienes el dispositivo conectado O estás listo para instalación manual?
- [ ] ¿Guardaste una copia del APK anterior (por si acaso)?

---

## 🎓 Resumen Rápido

**Para actualizar rápidamente:**
```bash
# 1. Haz tus cambios en el código
# 2. Ejecuta:
./actualizar-app.sh

# ¡Eso es todo!
```

**Para instalación manual:**
```bash
./actualizar-app.sh manual
# Copia el APK del Escritorio a tu dispositivo
```

---

**Nota:** La app conservará todos los datos al actualizar. No perderás productos, ventas, ni configuraciones.
