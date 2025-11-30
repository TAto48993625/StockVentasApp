# 🚀 Scripts de Instalación Automática

**Fecha:** 17/11/2024  
**Scripts:** 2 archivos

---

## 📜 Scripts Disponibles

### 1. `reinstall-app.sh` - Instalación Rápida
**Uso:** Cuando el emulador YA está corriendo

```bash
./reinstall-app.sh
```

**Lo que hace:**
1. ✅ Detecta dispositivos/emuladores conectados
2. ✅ Desinstala la versión anterior
3. ✅ Instala el APK nuevo
4. ✅ Abre la app automáticamente

**Tiempo:** ~10-15 segundos

---

### 2. `restart-and-install.sh` - Reinicio Completo
**Uso:** Para reiniciar el emulador e instalar

```bash
./restart-and-install.sh
```

**Lo que hace:**
1. ✅ Cierra emuladores existentes
2. ✅ Lista emuladores disponibles
3. ✅ Inicia el primer emulador encontrado
4. ✅ Espera que arranque completamente (1-2 min)
5. ✅ Ejecuta reinstall-app.sh automáticamente

**Tiempo:** ~2-3 minutos (incluye arranque del emulador)

---

## 🎯 Cuándo Usar Cada Uno

### Usa `reinstall-app.sh` si:
- ✅ El emulador ya está corriendo
- ✅ Solo quieres actualizar la app rápidamente
- ✅ Hiciste cambios pequeños en el código

### Usa `restart-and-install.sh` si:
- ✅ El emulador no está corriendo
- ✅ Quieres empezar desde cero
- ✅ El emulador está lento o con problemas
- ✅ Actualizaste la base de datos

---

## 💻 Configuración Inicial

### Verificar que ADB está disponible

```bash
which adb
```

**Si no lo encuentra:**

```bash
# Agregar al ~/.bashrc o ~/.zshrc
export ANDROID_SDK_ROOT=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_SDK_ROOT/platform-tools
export PATH=$PATH:$ANDROID_SDK_ROOT/emulator

# Recargar configuración
source ~/.bashrc  # o source ~/.zshrc
```

### Verificar emuladores disponibles

```bash
emulator -list-avds
```

**Ejemplo de salida:**
```
Pixel_6_API_34
Medium_Phone_API_33
```

---

## 📱 Uso Paso a Paso

### Opción 1: Con Emulador Corriendo

```bash
# 1. Navega al proyecto
cd /home/franco-marin/Documentos/StockVentasApp

# 2. Ejecuta el script
./reinstall-app.sh

# Resultado:
# 🚀 Script de Reinstalación de StockVentasApp
# =============================================
# 
# 📱 Verificando dispositivos conectados...
# List of devices attached
# emulator-5554	device
# 
# ✅ Dispositivo encontrado
# 
# 🗑️  Desinstalando versión anterior...
# Success
# ✅ App anterior desinstalada
# 
# 📦 APK encontrado: 29M
# 
# 📲 Instalando nueva versión...
# Success
# 
# ✅ ¡Instalación exitosa!
# 🚀 Abriendo la app...
# ✅ App abierta
```

### Opción 2: Reinicio Completo

```bash
# 1. Navega al proyecto
cd /home/franco-marin/Documentos/StockVentasApp

# 2. Ejecuta el script de reinicio
./restart-and-install.sh

# Resultado:
# 🔄 Script de Reinicio e Instalación Completo
# ==============================================
# 
# 🛑 Cerrando emuladores existentes...
# ✅ Emuladores cerrados
# 
# 📱 Emuladores disponibles:
# Pixel_6_API_34
# 
# 🚀 Iniciando emulador: Pixel_6_API_34
# 
# ⏳ Esperando que el emulador inicie...
# ✅ Dispositivo detectado
# 
# ⏳ Esperando que el sistema arranque...
# ........
# ✅ Emulador completamente iniciado
# 
# ⏳ Esperando estabilización...
# 
# 📦 Instalando aplicación...
# [continúa con reinstall-app.sh]
```

---

## 🔧 Solución de Problemas

### Problema: "ADB no encontrado"

**Solución:**
```bash
# Encuentra dónde está instalado
find $HOME -name "adb" 2>/dev/null

# Agrega la ruta a tu PATH
export PATH=$PATH:/ruta/a/android-sdk/platform-tools
```

### Problema: "No hay dispositivos conectados"

**Solución:**
```bash
# Verifica dispositivos
adb devices

# Reinicia el servidor ADB
adb kill-server
adb start-server

# Lista emuladores
emulator -list-avds

# Inicia un emulador manualmente
emulator -avd Pixel_6_API_34 &
```

### Problema: "Error en la instalación"

**Solución:**
```bash
# Desinstala manualmente
adb uninstall com.stockventas

# Verifica el APK
ls -lh app/build/outputs/apk/debug/app-debug.apk

# Si no existe, compila
./gradlew assembleDebug

# Intenta de nuevo
./reinstall-app.sh
```

### Problema: "Emulador muy lento"

**Solución:**
```bash
# Inicia con más memoria
emulator -avd Pixel_6_API_34 -memory 2048 &

# O desde Android Studio con aceleración:
# Tools > Device Manager > Play
```

### Problema: "Script no ejecutable"

**Solución:**
```bash
# Dale permisos de ejecución
chmod +x reinstall-app.sh
chmod +x restart-and-install.sh
```

---

## 🎨 Características de los Scripts

### Colores en Terminal
- 🟢 **Verde:** Operación exitosa
- 🟡 **Amarillo:** En proceso / Advertencia
- 🔴 **Rojo:** Error
- 🔵 **Azul:** Información

### Validaciones Incluidas
- ✅ Verifica que ADB esté disponible
- ✅ Detecta dispositivos automáticamente
- ✅ Valida que el APK exista
- ✅ Espera a que el emulador esté listo
- ✅ Compila si el APK no existe
- ✅ Mensajes de error descriptivos

### Funcionalidades Automáticas
- ✅ Desinstalación de versión anterior
- ✅ Instalación de nueva versión
- ✅ Apertura automática de la app
- ✅ Detección del primer emulador disponible
- ✅ Cierre de emuladores previos

---

## 📊 Comparación de Scripts

| Característica | reinstall-app.sh | restart-and-install.sh |
|----------------|------------------|------------------------|
| Tiempo | ~15 seg | ~2-3 min |
| Cierra emulador | ❌ No | ✅ Sí |
| Inicia emulador | ❌ No | ✅ Sí |
| Espera arranque | ❌ No | ✅ Sí |
| Desinstala app | ✅ Sí | ✅ Sí |
| Instala app | ✅ Sí | ✅ Sí |
| Abre app | ✅ Sí | ✅ Sí |
| Requiere emulador corriendo | ✅ Sí | ❌ No |

---

## 🚀 Flujo de Desarrollo Recomendado

### Desarrollo Normal (cambios pequeños)
```bash
# 1. Haces cambios en el código
# 2. El emulador ya está corriendo
./reinstall-app.sh
```

### Después de Cambios en BD (v9 → v10)
```bash
# 1. Hiciste cambios en la base de datos
# 2. Necesitas reinicio completo
./restart-and-install.sh
```

### Testing Rápido
```bash
# Loop de testing
while true; do
    # Hacer cambios en el código
    ./reinstall-app.sh
    read -p "Presiona Enter para reinstalar de nuevo..."
done
```

---

## 📝 Notas Importantes

### Sobre el Emulador
- El script usa el **primer emulador** de la lista
- Si tienes varios, edita el script para elegir uno específico
- El arranque toma 1-2 minutos (es normal)

### Sobre la Base de Datos
- La desinstalación **elimina todos los datos**
- Si quieres conservar datos, usa backup antes
- La nueva instalación crea BD limpia (v10)

### Sobre los Scripts
- Son **idempotentes** (puedes ejecutarlos múltiples veces)
- Tienen **manejo de errores** robusto
- Muestran **progreso visual** claro

---

## 🎯 Ejemplo Completo de Uso

### Escenario: Probando Sistema de Vuelto

```bash
# Terminal 1: Reinicia e instala
cd /home/franco-marin/Documentos/StockVentasApp
./restart-and-install.sh

# Espera que termine (~2-3 min)

# En el emulador:
# 1. Abre StockVentas (se abre automáticamente)
# 2. Ve a "Punto de Venta (POS)"
# 3. Agrega productos
# 4. Click "Finalizar Venta"
# 5. Selecciona "Efectivo"
# 6. Click "Continuar"
# 7. 🎉 ¡Ves el diálogo de vuelto!

# Para probar con datos diferentes:
# - Cambia el monto
# - Ve el cálculo en tiempo real
# - Verifica colores (verde/rojo)
# - Prueba validaciones
```

---

## 🎉 Resumen

**Creados 2 scripts potentes:**

1. **reinstall-app.sh** - Rápido y simple
2. **restart-and-install.sh** - Completo con reinicio

**Ambos:**
- ✅ Automatizan instalación
- ✅ Manejan errores
- ✅ Muestran progreso
- ✅ Abren la app
- ✅ Son fáciles de usar

**Ejecuta y listo:** `./restart-and-install.sh` 🚀

---

**Creado por:** GitHub Copilot CLI  
**Fecha:** 17/11/2024  
**Versión:** 1.0
