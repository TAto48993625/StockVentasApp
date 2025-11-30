# Sincronización de Caja con Firebase ✅

## Cambios Implementados

### 📋 Resumen
Se implementó la sincronización completa del sistema de caja con Firebase, incluyendo detección en tiempo real de cajas abiertas en otros dispositivos y prevención de conflictos.

---

## 🎯 Funcionalidades Implementadas

### 1. **Sincronización de Cajas Registradoras**

#### A) Subida a Firebase
- Se suben **todas las cajas** (abiertas y cerradas) a Firebase
- Cada caja tiene un ID único: `cash_{openingDate}_{id}`
- Se sincronizan automáticamente al:
  - ✅ Abrir una caja
  - ✅ Cerrar una caja
  - ✅ Sincronización manual

#### B) Descarga desde Firebase
- Se descargan cajas de otros dispositivos
- Se evitan duplicados verificando el ID
- Se mantiene el historial sincronizado

**Datos sincronizados:**
```kotlin
- id
- openingDate
- closingDate
- openingAmount
- expectedClosingAmount
- actualClosingAmount
- difference
- status (ABIERTA/CERRADA)
- cashierName
- notes
- totalSales
- totalCashSales
- totalCardSales
- totalTransferSales
- transactionCount
```

---

### 2. **Sincronización de Movimientos de Caja**

#### Movimientos Sincronizados
- ✅ Entradas de caja (préstamos, reembolsos, etc.)
- ✅ Salidas de caja (gastos, retiros, etc.)
- ✅ Vinculados a la caja correspondiente

**ID único:** `mov_{cashRegisterId}_{date}_{id}`

**Datos sincronizados:**
```kotlin
- id
- cashRegisterId
- type (ENTRADA/SALIDA)
- category
- amount
- description
- date
- createdBy
- receipt
```

---

### 3. **Detección en Tiempo Real** 🔴

#### Listener de Caja Abierta
Se implementó un listener de Firebase que detecta en tiempo real:

**Caso 1: Caja abierta en otro dispositivo**
```
⚠️ Advertencia mostrada:
"Hay una caja abierta en otro dispositivo"
- Nombre del cajero
- Fecha y hora de apertura
- Monto inicial
- Bloquea apertura de nueva caja
```

**Caso 2: Conflicto de cajas**
```
⚠️ Advertencia crítica:
"ADVERTENCIA: Hay dos cajas abiertas simultáneamente"
- Muestra info de caja local
- Muestra info de caja remota
- Opción de sincronizar
- Recomienda cerrar una caja
```

---

### 4. **Flujo de Trabajo**

#### Escenario 1: Dispositivo A abre caja
1. Usuario abre caja en Dispositivo A
2. Se guarda localmente
3. **Se sincroniza automáticamente a Firebase** ✅
4. Dispositivo B detecta en tiempo real la caja abierta
5. Dispositivo B muestra advertencia
6. Dispositivo B no puede abrir nueva caja

#### Escenario 2: Cierre de caja
1. Usuario cierra caja en Dispositivo A
2. Se guarda cierre localmente
3. **Se sincronizan caja y movimientos a Firebase** ✅
4. Dispositivo B recibe actualización
5. Dispositivo B puede abrir nueva caja

#### Escenario 3: Ver ventas de caja abierta
1. Caja abierta en Dispositivo A
2. Dispositivo B descarga información de la caja
3. Dispositivo B puede ver:
   - ✅ Caja abierta actual
   - ✅ Cajero responsable
   - ✅ Monto inicial
   - ✅ Estado actual
   - ❌ No puede modificar (solo el dispositivo con caja abierta)

---

## 🔧 Archivos Modificados

### 1. **SyncManager.kt**
**Nuevas funciones agregadas:**

```kotlin
// Sincronización
suspend fun syncCashRegisters()
suspend fun syncCashMovements()

// Listener en tiempo real
fun listenToOpenCashRegister(onUpdate: (CashRegister?) -> Unit)
fun stopCashRegisterListener()

// Convertidores
private fun cashRegisterToMap(...)
private fun cashMovementToMap(...)
private fun mapToCashRegister(...)
private fun mapToCashMovement(...)
```

**Integración en syncAll():**
```kotlin
fun syncAll() {
    syncProducts()
    syncSales()
    syncTransactions()
    syncCustomers()
    syncCashRegisters()      // ← NUEVO
    syncCashMovements()      // ← NUEVO
}
```

### 2. **CashRegisterActivity.kt**
**Nuevas funcionalidades:**

```kotlin
// Listener de Firebase
private lateinit var syncManager: SyncManager

override fun onCreate() {
    ...
    setupFirebaseListener()  // ← NUEVO
}

override fun onDestroy() {
    syncManager.stopCashRegisterListener()  // ← NUEVO
}

// Funciones agregadas
private fun setupFirebaseListener()
private fun showRemoteCashOpenWarning()
private fun showConflictWarning()
```

**Sincronización automática:**
- Al abrir caja → `syncManager.syncCashRegisters()`
- Al cerrar caja → `syncManager.syncCashRegisters()` + `syncManager.syncCashMovements()`

---

## 📱 Casos de Uso

### Caso 1: Un Solo Dispositivo
```
1. Abrir caja → Sincroniza a Firebase
2. Registrar ventas → Normal
3. Cerrar caja → Sincroniza todo
✅ Todo funciona normal
```

### Caso 2: Dos Dispositivos - Uso Correcto
```
Dispositivo A:
1. Abre caja → Sincroniza
2. Registra ventas
3. Cierra caja → Sincroniza

Dispositivo B:
1. Ve advertencia "Caja abierta en otro dispositivo"
2. Espera a que se cierre
3. Puede abrir nueva caja
✅ No hay conflictos
```

### Caso 3: Dos Dispositivos - Intento de Conflicto
```
Dispositivo A:
1. Abre caja a las 8:00 AM

Dispositivo B (sin conexión):
1. Intenta abrir caja a las 9:00 AM (offline)
2. Se abre localmente

Dispositivo B (se conecta):
3. ⚠️ Detecta conflicto
4. Muestra advertencia de dos cajas abiertas
5. Recomienda cerrar una
6. Permite sincronizar
```

### Caso 4: Ver Ventas de Otra Caja
```
Dispositivo A:
- Caja abierta con ventas activas

Dispositivo B:
- Sincroniza datos
- Ve información de caja abierta:
  ✅ Cajero: Juan Pérez
  ✅ Apertura: 25/11/2025 08:00
  ✅ Monto inicial: $1000.00
  ✅ Estado: ABIERTA
- No puede modificar
```

---

## 🔒 Reglas de Firebase (Actualizar)

Agregar estas reglas en Firebase Console:

```javascript
// Reglas para cash_registers
match /businesses/{businessId}/cash_registers/{cashId} {
  allow read: if request.auth != null;
  allow write: if request.auth != null;
}

// Reglas para cash_movements
match /businesses/{businessId}/cash_movements/{movementId} {
  allow read: if request.auth != null;
  allow write: if request.auth != null;
}
```

---

## ⚠️ Consideraciones Importantes

### 1. **Solo una caja abierta a la vez**
- El sistema detecta y advierte sobre múltiples cajas abiertas
- Se recomienda cerrar una antes de abrir otra
- Previene conflictos en el registro de ventas

### 2. **Sincronización automática**
- Al abrir caja → Firebase actualizado inmediatamente
- Al cerrar caja → Firebase actualizado con todos los datos
- Listener activo mientras la actividad está abierta

### 3. **Conexión requerida**
- La detección en tiempo real requiere conexión a Internet
- Si no hay conexión, se sincroniza al reconectar
- Puede haber delay en la detección de conflictos

### 4. **Movimientos de caja**
- Solo se sincronizan movimientos de cajas cerradas
- Los movimientos de caja abierta se sincronizan al cerrarla
- Mantiene integridad referencial con cashRegisterId

---

## 📊 Ejemplo de Flujo Completo

### Día 1 - Dispositivo A
```
08:00 - Apertura de caja
        Cajero: María López
        Inicial: $1,000.00
        ↓ Sincroniza a Firebase

09:30 - Entrada de caja
        Préstamo: $500.00
        
14:00 - Ventas: $2,500.00
        Efectivo: $1,500.00
        Tarjeta: $800.00
        Transferencia: $200.00

15:30 - Salida de caja
        Gasto (Proveedor): $300.00

18:00 - Cierre de caja
        Esperado: $2,700.00
        Contado: $2,700.00
        Diferencia: $0.00
        ↓ Sincroniza caja y movimientos
```

### Día 1 - Dispositivo B (en paralelo)
```
10:00 - Intenta abrir caja
        ⚠️ "Caja abierta en otro dispositivo"
        Cajero: María López
        No permite apertura

18:15 - Sincroniza
        ✅ Recibe cierre de caja
        ✅ Ve historial completo
        ✅ Puede abrir nueva caja
```

---

## ✅ Beneficios Implementados

1. **Visibilidad total**
   - Todos los dispositivos ven el estado actual de la caja
   - Historial completo sincronizado

2. **Prevención de conflictos**
   - Detecta cajas abiertas en otros dispositivos
   - Advierte sobre conflictos potenciales

3. **Integridad de datos**
   - Movimientos vinculados correctamente a sus cajas
   - No se pierden registros

4. **Trazabilidad**
   - Quién abrió la caja
   - Cuándo se abrió
   - Qué movimientos se registraron

5. **Sincronización automática**
   - No requiere acción manual del usuario
   - Se sincroniza en momentos clave

---

## 🔄 Próximas Mejoras Sugeridas

### Opcional (si se necesita):

1. **Cerrar caja remota**
   - Permitir cerrar caja de otro dispositivo (con permisos admin)
   
2. **Notificaciones push**
   - Notificar cuando se abre/cierra una caja
   
3. **Dashboard de cajas**
   - Vista de todas las cajas abiertas en todos los dispositivos
   
4. **Sincronización de ventas en tiempo real**
   - Ver ventas de la caja abierta en tiempo real

5. **Bloqueo optimista**
   - Prevenir apertura si se detecta caja abierta antes del intento

---

## 🧪 Cómo Probar

### Test 1: Sincronización básica
```
1. Dispositivo A: Abrir caja
2. Dispositivo B: Sincronizar (ver si aparece la caja abierta)
3. Dispositivo A: Cerrar caja
4. Dispositivo B: Sincronizar (ver cierre)
✅ Debe mostrar toda la información
```

### Test 2: Detección en tiempo real
```
1. Dispositivo B: Abrir pantalla de caja
2. Dispositivo A: Abrir una caja
3. Dispositivo B: Debe mostrar advertencia automáticamente
✅ Advertencia visible sin refrescar
```

### Test 3: Movimientos de caja
```
1. Dispositivo A: Abrir caja
2. Dispositivo A: Agregar entrada de $500
3. Dispositivo A: Agregar salida de $200
4. Dispositivo A: Cerrar caja
5. Dispositivo B: Sincronizar
✅ Debe ver los movimientos en el historial
```

---

## 📝 Compilación

```bash
./gradlew assembleDebug
```

✅ **BUILD SUCCESSFUL**

---

**Fecha de implementación:** 2025-11-25  
**Versión:** 1.0  
**Compatibilidad:** Compatible con versión anterior
