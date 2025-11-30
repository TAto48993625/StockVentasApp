# 🔧 Configurar ADB - Solución Rápida

**Problema:** El script no encuentra ADB  
**Causa:** ADB no está en el PATH  
**Solución:** 2 minutos ⏱️

---

## ✅ SOLUCIÓN RÁPIDA (Opción 1)

### Un solo comando:

```bash
echo 'export PATH=$PATH:$HOME/Android/Sdk/platform-tools' >> ~/.bashrc && source ~/.bashrc
```

### Verifica:

```bash
which adb
# Debería mostrar: /home/franco-marin/Android/Sdk/platform-tools/adb

adb version
# Debería mostrar: Android Debug Bridge version X.X.X
```

### Ahora ejecuta el script:

```bash
cd /home/franco-marin/Documentos/StockVentasApp
./reinstall-app.sh
```

---

## ✅ SOLUCIÓN COMPLETA (Opción 2)

### Si usas Bash:

```bash
# 1. Edita el archivo de configuración
nano ~/.bashrc

# 2. Agrega al final:
export ANDROID_SDK_ROOT=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_SDK_ROOT/platform-tools
export PATH=$PATH:$ANDROID_SDK_ROOT/emulator

# 3. Guarda: Ctrl+O, Enter, Ctrl+X

# 4. Recarga la configuración
source ~/.bashrc
```

### Si usas Zsh:

```bash
# 1. Edita el archivo de configuración
nano ~/.zshrc

# 2. Agrega al final:
export ANDROID_SDK_ROOT=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_SDK_ROOT/platform-tools
export PATH=$PATH:$ANDROID_SDK_ROOT/emulator

# 3. Guarda: Ctrl+O, Enter, Ctrl+X

# 4. Recarga la configuración
source ~/.zshrc
```

---

## 🚀 ALTERNATIVA: Usar Android Studio (SIN SCRIPTS)

### La forma más simple (sin necesitar ADB):

```
1. Abre Android Studio
2. File → Open → Selecciona el proyecto
3. Espera que sincronice
4. Click en Device Manager (ícono teléfono)
5. Inicia el emulador
6. Click en ▶️ (Run 'app')
7. ¡Listo!
```

**No necesitas scripts ni configurar nada.** Android Studio maneja todo automáticamente.

---

## 📱 VERIFICAR CONFIGURACIÓN

### Test completo:

```bash
# 1. Verifica ADB
which adb
adb version

# 2. Verifica emulador (opcional)
which emulator
emulator -list-avds

# 3. Verifica dispositivos
adb devices

# 4. Prueba el script
cd /home/franco-marin/Documentos/StockVentasApp
./reinstall-app.sh
```

**Resultado esperado:**
```
✅ Dispositivo encontrado
🗑️  Desinstalando versión anterior...
📦 APK encontrado: 29M
📲 Instalando nueva versión...
✅ ¡Instalación exitosa!
```

---

## 🐛 PROBLEMAS COMUNES

### "command not found: adb" después de configurar

**Causa:** No recargaste la configuración

**Solución:**
```bash
source ~/.bashrc  # o ~/.zshrc
```

O cierra y abre la terminal.

### "no devices/emulators found"

**Causa:** El emulador no está corriendo

**Solución:**
```bash
# Opción A: Desde Android Studio
# Device Manager → Play

# Opción B: Desde terminal
emulator -list-avds  # Ver emuladores disponibles
emulator -avd Pixel_6_API_34 &  # Iniciar emulador
```

### "adb: device unauthorized"

**Causa:** No aceptaste la conexión en el emulador

**Solución:**
```bash
adb kill-server
adb start-server
# Aparecerá un diálogo en el emulador
# Acepta "Allow USB debugging"
```

---

## 📊 COMPARACIÓN DE MÉTODOS

| Método | Tiempo | Complejidad | Requiere Config |
|--------|--------|-------------|-----------------|
| **Android Studio ▶️** | 30 seg | Muy fácil | ❌ No |
| **Arrastrar APK** | 1 min | Fácil | ❌ No |
| **Scripts (ADB)** | 15 seg | Media | ✅ Sí (una vez) |
| **ADB manual** | 1 min | Media | ✅ Sí (una vez) |

---

## 🎯 RECOMENDACIÓN

### Para ti ahora mismo:

**Opción 1 (Más Rápida):**
```bash
# Ejecuta estos 3 comandos:
echo 'export PATH=$PATH:$HOME/Android/Sdk/platform-tools' >> ~/.bashrc
source ~/.bashrc
cd /home/franco-marin/Documentos/StockVentasApp && ./reinstall-app.sh
```

**Opción 2 (Más Simple):**
```
1. Abre Android Studio
2. Abre el proyecto
3. Click ▶️
4. ¡Listo!
```

---

## ✨ DESPUÉS DE CONFIGURAR

### Los scripts funcionarán así:

```bash
# Instalación rápida (15 segundos)
./reinstall-app.sh

# Reinicio completo (2-3 minutos)
./restart-and-install.sh
```

### También podrás usar ADB directamente:

```bash
# Ver dispositivos
adb devices

# Instalar APKs
adb install app.apk

# Ver logs
adb logcat

# Tomar screenshot
adb shell screencap /sdcard/screen.png

# Y mucho más...
```

---

## 🎉 RESUMEN

**Tu problema:** ADB no está en el PATH

**Solución más rápida (30 segundos):**
```bash
echo 'export PATH=$PATH:$HOME/Android/Sdk/platform-tools' >> ~/.bashrc && source ~/.bashrc
```

**Alternativa (0 configuración):**
- Usa Android Studio (botón ▶️)

**Después de configurar:**
- Los scripts funcionarán perfectamente
- Podrás usar ADB desde cualquier terminal

---

**¿Qué prefieres hacer?**

1. **Configurar ADB ahora** (30 seg, scripts funcionan siempre)
2. **Usar Android Studio** (0 config, funciona ya)

Ambas opciones funcionan perfecto. Android Studio es más simple para empezar. 🚀

---

**Creado por:** GitHub Copilot CLI  
**Fecha:** 17/11/2024  
**Problema:** ADB no en PATH  
**Solución:** ✅ Explicada
