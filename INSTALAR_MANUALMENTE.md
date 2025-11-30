# 📱 Cómo Instalar la App Manualmente

**APK Actualizado:** ✅ Listo  
**Ubicación:** `app/build/outputs/apk/debug/app-debug.apk`  
**Tamaño:** 29 MB  
**Versión BD:** 10 (con sistema de vuelto)

---

## 🎯 OPCIÓN 1: Desde Android Studio (MÁS FÁCIL)

### Paso a Paso:

1. **Abre Android Studio**

2. **Abre el proyecto:**
   ```
   File → Open → Selecciona: /home/franco-marin/Documentos/StockVentasApp
   ```

3. **Espera que sincronice** (barra inferior)

4. **Inicia el emulador:**
   - Click en el ícono del teléfono (arriba a la derecha)
   - O: `Tools → Device Manager → Play`

5. **Ejecuta la app:**
   - Click en el botón ▶️ (Run 'app')
   - O: `Shift + F10`

6. **¡Listo!** La app se instala y abre automáticamente

---

## 🎯 OPCIÓN 2: Instalar APK Directamente en Emulador

### Si el emulador ya está corriendo:

1. **Arrastra el APK** al emulador:
   ```
   Ubicación: app/build/outputs/apk/debug/app-debug.apk
   ```
   - Arrastra el archivo
   - Suelta en la ventana del emulador
   - Aparecerá mensaje "Installing..."
   - Espera que diga "App installed"

2. **Abre la app:**
   - Ve al drawer de apps
   - Busca "StockVentas"
   - Click para abrir

---

## 🎯 OPCIÓN 3: Usar ADB (Manual)

### Si tienes ADB configurado:

```bash
# 1. Verificar dispositivos
adb devices

# 2. Desinstalar versión anterior
adb uninstall com.stockventas

# 3. Instalar nueva versión
adb install app/build/outputs/apk/debug/app-debug.apk

# 4. Abrir la app
adb shell am start -n com.stockventas/.ui.MainActivity
```

---

## 🎯 OPCIÓN 4: Dispositivo Físico

### Conecta tu celular por USB:

1. **En el celular:**
   - Configuración → Acerca del teléfono
   - Toca 7 veces en "Número de compilación"
   - Se activan "Opciones de desarrollador"

2. **Activa depuración USB:**
   - Configuración → Sistema → Opciones de desarrollador
   - Activa "Depuración USB"

3. **Conecta por USB al PC**

4. **Instala el APK:**
   - Android Studio detectará el dispositivo
   - Click en ▶️ (Run)
   - Selecciona tu dispositivo

---

## ✅ Verificar que Todo Funciona

### 1. Sistema de Vuelto

**Pasos:**
1. Abre la app
2. Ve a "Punto de Venta (POS)"
3. Agrega un producto (ej: $50)
4. Click "Finalizar Venta"
5. **Selecciona "Efectivo"** ← IMPORTANTE
6. Click "Continuar"

**Deberías ver:**
```
┌──────────────────────────┐
│  💰 Completar Pago      │
├──────────────────────────┤
│                          │
│  Total a pagar: $50.00  │
│                          │
│  ┌────────────────────┐ │
│  │ $ 50.00           │ │ ← Cambia a 100
│  └────────────────────┘ │
│                          │
│  Cambio a devolver:     │
│       $50.00            │ ← Se calcula automático
│                          │
│  [Cancelar] [Confirmar] │
└──────────────────────────┘
```

### 2. Sistema de Backup

1. Ve a "💾 Gestión de Backups"
2. Click "Crear Backup Ahora"
3. Verás el backup en la lista
4. Prueba compartir, restaurar, etc.

### 3. Analytics Mejorado

1. Ve a "📊 Analytics"
2. Verás 5 gráficos diferentes
3. Gráfico de pastel
4. Comparación de períodos

---

## 🐛 Si Algo No Funciona

### La app no se instala

**Solución 1:** Desinstala la versión anterior
```
Configuración → Apps → StockVentas → Desinstalar
```

**Solución 2:** Compila de nuevo
```bash
cd /home/franco-marin/Documentos/StockVentasApp
./gradlew clean assembleDebug
```

### No veo el diálogo de vuelto

**Verificaciones:**
- ✅ ¿Seleccionaste "Efectivo"?
- ✅ ¿Instalaste la versión nueva (29 MB)?
- ✅ ¿La fecha del APK es 17/11/2024?

**Verifica la versión:**
```bash
ls -lh app/build/outputs/apk/debug/app-debug.apk
```
Debe mostrar: `29M nov 16 20:56` o posterior

### El emulador está lento

**Soluciones:**
1. Ciérralo y ábrelo de nuevo
2. Asigna más RAM en AVD Manager
3. Activa aceleración de hardware
4. Usa un dispositivo físico

### Base de datos no se actualiza

**Solución:** Desinstala completamente
```
Configuración → Apps → StockVentas → 
  → Almacenamiento → Borrar datos
  → Desinstalar
```
Luego instala de nuevo.

---

## 📋 Checklist de Instalación

```
□ Android Studio abierto
□ Proyecto sincronizado
□ Emulador iniciado
□ App compilada (APK existe)
□ Versión anterior desinstalada
□ Nueva versión instalada
□ App abierta
□ Probado sistema de vuelto
□ Verificado que funciona
```

---

## 🎉 Notas Finales

### Cambios Importantes en Esta Versión

**Base de Datos v10:**
- ✅ Campos `amountPaid` y `changeAmount` en transacciones
- ✅ Tabla `returns` para devoluciones
- ✅ Migración automática desde v9

**Funcionalidades Nuevas:**
- ✅ Diálogo de pago con cálculo de vuelto
- ✅ Validación en tiempo real
- ✅ Colores visuales (verde/rojo)
- ✅ Solo para pagos en efectivo

**Sistema de Backup Completo:**
- ✅ Backup automático al cerrar
- ✅ Cifrado AES-256
- ✅ Backup programado
- ✅ Interfaz gráfica completa

---

## 💡 Consejos

### Para Testing
- Usa el emulador para pruebas rápidas
- Usa dispositivo físico para rendimiento real
- Borra datos entre pruebas si cambias la BD

### Para Desarrollo
- Android Studio instala automáticamente
- No necesitas scripts si usas el IDE
- Hot reload con Ctrl+F10 (no reinstala)

### Para Producción
- Genera APK release (firmado)
- Habilita ProGuard
- Optimiza el tamaño del APK

---

**¡Listo para probar el sistema de vuelto!** 🚀💰

La instalación más fácil es desde Android Studio con el botón ▶️

---

**Creado por:** GitHub Copilot CLI  
**Fecha:** 17/11/2024  
**Versión:** 1.0
