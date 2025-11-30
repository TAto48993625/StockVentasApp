# Sistema de Notificaciones de Stock Bajo ⚠️

## Implementación Completada

### 🎯 Funcionalidad
Sistema automático que verifica diariamente el stock de productos y envía notificaciones cuando hay productos con stock bajo o agotado.

---

## 📋 Componentes Implementados

### 1. **StockCheckWorker.kt**
Worker que se ejecuta periódicamente para verificar el stock.

**Ubicación:** `app/src/main/java/com/stockventas/workers/StockCheckWorker.kt`

**Características:**
- Hereda de `CoroutineWorker` para operaciones asíncronas
- Consulta productos con stock <= stock mínimo
- Crea y envía notificaciones locales
- Maneja el canal de notificaciones para Android 8+

```kotlin
// Consulta a la base de datos
val lowStockProducts = db.productDao().getLowStockProductsList()

// Query en ProductDao:
// SELECT * FROM products WHERE stock <= minStock AND minStock > 0
```

---

### 2. **StockNotificationScheduler.kt**
Clase utilitaria para programar las verificaciones de stock.

**Ubicación:** `app/src/main/java/com/stockventas/utils/StockNotificationScheduler.kt`

**Métodos:**
- `scheduleStockCheck()` - Programa verificación diaria a las 8:00 AM
- `cancelStockCheck()` - Cancela las verificaciones programadas
- `checkNow()` - Ejecuta verificación inmediata (para pruebas)

---

### 3. **StockVentasApplication.kt**
Clase Application que inicializa el scheduler al arrancar la app.

**Ubicación:** `app/src/main/java/com/stockventas/StockVentasApplication.kt`

```kotlin
override fun onCreate() {
    super.onCreate()
    StockNotificationScheduler.scheduleStockCheck(this)
}
```

---

## ⚙️ Configuración

### AndroidManifest.xml
```xml
<!-- Permiso para notificaciones (Android 13+) -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Clase Application -->
<application android:name=".StockVentasApplication" ...>
```

### build.gradle
```gradle
// WorkManager ya incluido
implementation 'androidx.work:work-runtime-ktx:2.9.0'
```

---

## 🔔 Funcionamiento

### Flujo de Trabajo

1. **Inicialización** (Al abrir la app)
   ```
   StockVentasApplication.onCreate()
   └─> scheduleStockCheck()
       └─> Programa PeriodicWorkRequest
   ```

2. **Verificación Diaria** (8:00 AM)
   ```
   StockCheckWorker.doWork()
   └─> checkLowStock()
       └─> getLowStockProductsList()
           └─> Si hay productos: sendNotification()
   ```

3. **Al Tocar Notificación**
   ```
   Notificación clicked
   └─> Abre ReportActivity
       └─> Enfoca sección "Stock Bajo"
   ```

---

## 🎨 Notificación

### Diseño
```
⚠️ Stock Bajo
X producto(s) con stock mínimo o agotado
```

### Canal de Notificación
- **ID:** `stock_alerts`
- **Nombre:** Alertas de Stock
- **Importancia:** Alta (IMPORTANCE_HIGH)
- **Icono:** ic_warning

### Intent
Al tocar la notificación se abre `ReportActivity` con:
```kotlin
intent.putExtra("show_low_stock", true)
```

---

## 🧪 Pruebas

### Verificación Inmediata (Para Testing)
```kotlin
// Desde cualquier Activity o Fragment
StockNotificationScheduler.checkNow(requireContext())
```

### Cancelar Verificaciones
```kotlin
StockNotificationScheduler.cancelStockCheck(requireContext())
```

### Condiciones para Notificación
1. Debe haber al menos un producto con `stock <= minStock`
2. El producto debe tener `minStock > 0`
3. La batería no debe estar baja (constraint)

---

## 📱 Configuración de WorkManager

### Periodicidad
- **Intervalo:** 1 día (24 horas)
- **Hora inicial:** 8:00 AM
- **Política:** KEEP (mantiene trabajo existente)

### Restricciones
```kotlin
Constraints.Builder()
    .setRequiresBatteryNotLow(true)
    .build()
```

---

## 🔍 Consulta SQL

```sql
SELECT * FROM products 
WHERE stock <= minStock 
  AND minStock > 0
```

Esto retorna productos que:
- Tienen stock menor o igual al mínimo configurado
- Tienen un stock mínimo definido (> 0)

---

## 📊 Integración con Reportes

### ReportActivity
Modificado para manejar intent desde notificación:

```kotlin
if (intent.getBooleanExtra("show_low_stock", false)) {
    // Hace scroll al RecyclerView de stock bajo
    findViewById<View>(R.id.recyclerLowStock)?.post {
        it.requestFocus()
    }
}
```

---

## ✅ Ventajas

1. **Automático:** Se ejecuta sin intervención del usuario
2. **Eficiente:** Solo notifica cuando hay productos con stock bajo
3. **Persistente:** Sobrevive reinicios del dispositivo (WorkManager)
4. **Configurable:** Fácil cambiar hora y periodicidad
5. **Optimizado:** No consume batería innecesariamente

---

## 🔧 Personalización

### Cambiar Hora de Verificación
En `StockNotificationScheduler.kt`:
```kotlin
set(Calendar.HOUR_OF_DAY, 8)  // Cambiar a hora deseada
set(Calendar.MINUTE, 0)
```

### Cambiar Periodicidad
```kotlin
PeriodicWorkRequestBuilder<StockCheckWorker>(
    1, TimeUnit.DAYS  // Cambiar intervalo aquí
)
```

### Personalizar Notificación
En `StockCheckWorker.kt`:
```kotlin
.setContentTitle("Tu título")
.setContentText("Tu mensaje")
.setPriority(NotificationCompat.PRIORITY_DEFAULT)
```

---

## 📝 Notas Importantes

1. **Permisos Runtime:** 
   - En Android 13+ se debe solicitar permiso `POST_NOTIFICATIONS`
   - Agregar solicitud en LoginActivity o MainActivity

2. **Batería:**
   - WorkManager respeta Doze Mode
   - Las verificaciones pueden retrasarse si el dispositivo está en ahorro de batería

3. **Testing:**
   - Usa `checkNow()` para pruebas inmediatas
   - No esperes 24 horas para probar

4. **Persistencia:**
   - WorkManager persiste trabajos en reinicio
   - No es necesario re-programar en cada inicio

---

## 🚀 Próximas Mejoras (Opcional)

- [ ] Configuración de hora personalizada por usuario
- [ ] Notificación con lista de productos específicos
- [ ] Acción rápida "Ver Stock" desde notificación
- [ ] Estadísticas de productos frecuentemente bajos en stock
- [ ] Múltiples umbrales (crítico, bajo, normal)

---

**Estado:** ✅ Implementado y funcional
**Versión:** 2.0-LOCAL
**Fecha:** 29 de Noviembre de 2024
