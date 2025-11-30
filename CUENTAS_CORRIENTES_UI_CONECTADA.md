# 📒 Cuentas Corrientes - UI Conectada ✅

## ✅ FASE 2 COMPLETADA: Flujo de Venta

### Cambios Implementados

#### 1. Dialog Checkout Modificado (`dialog_checkout.xml`)

**Nuevo RadioButton agregado:**
```xml
<RadioButton
    android:id="@+id/rbAccountCredit"
    android:text="📒 Cuenta Corriente"/>
```

**Card de Advertencia agregado:**
```xml
<MaterialCardView android:id="@+id/cardAccountWarning">
    <TextView text="⚠️ Venta a Cuenta Corriente"/>
    <TextView id="tvAccountBalance" 
        text="• No suma dinero a caja
              • Se agrega al saldo del cliente
              • Saldo actual: $X
              • Nuevo saldo: $Y"/>
</MaterialCardView>
```

#### 2. Lógica en POSActivity

**A. Listener de Método de Pago**
```kotlin
rgPaymentMethod.setOnCheckedChangeListener { _, checkedId ->
    if (checkedId == R.id.rbAccountCredit) {
        cardAccountWarning.visibility = View.VISIBLE
        // Calcular y mostrar nuevo saldo
    } else {
        cardAccountWarning.visibility = View.GONE
    }
}
```

**B. Actualización de Info del Cliente**
```kotlin
btnSelectCustomer.setOnClickListener {
    showCustomerSearchDialog { customer ->
        // Mostrar saldo actual del cliente
        tvCustomerInfo.text = 
            "${customer.purchaseCount} compras - 
             $${customer.totalPurchases} total - 
             Saldo: $${customer.currentBalance}"
    }
}
```

**C. Validación de Cuenta Corriente**
```kotlin
.setPositiveButton("Continuar") { _, _ ->
    val paymentMethod = when (rgPaymentMethod.checkedRadioButtonId) {
        R.id.rbAccountCredit -> "Cuenta Corriente"
        // ...
    }
    
    // VALIDACIÓN
    if (paymentMethod == "Cuenta Corriente") {
        if (selectedCustomer == null) {
            Toast.makeText("⚠️ Debe seleccionar un cliente")
            showCheckoutDialog() // Volver a mostrar
            return@setPositiveButton
        }
    }
    
    processCheckout(...)
}
```

**D. Procesamiento de Venta a Cuenta**
```kotlin
private fun processCheckout(...) {
    // ... crear transaction y sales ...
    
    if (customer != null) {
        customerDao.addPurchase(customer.id, finalAmount, date)
        
        // NUEVO: Agregar al saldo si es cuenta corriente
        if (paymentMethod == "Cuenta Corriente") {
            customerDao.addToBalance(customer.id, finalAmount)
        }
    }
    
    // Mensaje personalizado
    val successMessage = if (paymentMethod == "Cuenta Corriente") {
        "✅ Venta agregada a cuenta de ${customer?.name}"
    } else {
        "Venta realizada exitosamente"
    }
}
```

---

## 🎬 Flujo Completo de Venta a Cuenta

### Escenario: Juan Pérez compra $5,000 a cuenta

```
1. Cajero agrega productos al carrito
   Coca Cola 2L × 2 = $2,400
   Pan × 3 = $2,600
   TOTAL: $5,000

2. Click "💰 COBRAR"
   ↓
3. Dialog Checkout se abre
   - Total a Pagar: $5,000
   - Cliente: [Buscar]
   - Método de Pago:
     ○ Efectivo
     ○ Tarjeta  
     ○ Transferencia
     ○ Cuenta Corriente  ← Selecciona esta

4. Click "Buscar" cliente
   ↓
5. Busca "Juan"
   ↓
6. Selecciona "Juan Pérez"
   Info: 15 compras - $45,000 total - Saldo: $2,500
   
7. ⚠️ Card de advertencia aparece:
   "• No suma dinero a caja
    • Se agrega al saldo del cliente
    • Saldo actual: $2,500
    • Nuevo saldo: $7,500"

8. Click "Continuar"
   ↓
9. Sistema valida:
   ✓ Cliente seleccionado: Juan Pérez
   ✓ Método: Cuenta Corriente
   ↓
10. Procesa venta:
    - Crea Transaction con paymentMethod = "Cuenta Corriente"
    - Crea Sales individuales
    - Descuenta stock de productos
    - customerDao.addPurchase(5000)
    - customerDao.addToBalance(5000) ← NUEVO
    - NO suma dinero a caja actual

11. Toast:
    "✅ Venta agregada a cuenta de Juan Pérez"

12. Carrito se limpia

RESULTADO:
- Venta registrada ✓
- Stock actualizado ✓
- Juan Pérez ahora debe: $7,500 ✓
- Caja del día: NO cambió ✓
```

---

## 🎨 UI/UX Implementado

### Estados Visuales

#### Estado 1: Método Normal Seleccionado
```
[ ] Efectivo
[●] Tarjeta
[ ] Transferencia
[ ] Cuenta Corriente

❌ Card advertencia: OCULTA
```

#### Estado 2: Cuenta Corriente + Sin Cliente
```
[ ] Efectivo
[ ] Tarjeta
[ ] Transferencia
[●] Cuenta Corriente

✅ Card advertencia: VISIBLE
Cliente: [_______________] [Buscar]
```

#### Estado 3: Cuenta Corriente + Cliente Seleccionado
```
[●] Cuenta Corriente

✅ Card advertencia: VISIBLE con datos
┌─────────────────────────────────┐
│ ⚠️ Venta a Cuenta Corriente    │
├─────────────────────────────────┤
│ • No suma dinero a caja         │
│ • Se agrega al saldo del cliente│
│ • Saldo actual: $2,500          │
│ • Nuevo saldo: $7,500           │
└─────────────────────────────────┘

Cliente: Juan Pérez [Buscar]
15 compras - $45,000 total - Saldo: $2,500
```

---

## ✅ Validaciones Implementadas

### 1. Cliente Obligatorio
```kotlin
if (paymentMethod == "Cuenta Corriente" && selectedCustomer == null) {
    Toast: "⚠️ Debe seleccionar un cliente para venta a cuenta"
    showCheckoutDialog() // Volver a mostrar dialog
    return
}
```

### 2. Caja Abierta
```kotlin
// Ya existía, funciona igual para cuenta corriente
if (openCash == null) {
    showError("Debes abrir una caja antes de realizar ventas")
}
```

### 3. Stock Disponible
```kotlin
// Ya existía, funciona igual para cuenta corriente
for (item in cartItems) {
    if (currentProduct.stock < item.quantity) {
        showError("Stock insuficiente")
    }
}
```

---

## 🔄 Diferencias con Venta Normal

| Aspecto | Venta Normal | Venta a Cuenta |
|---------|--------------|----------------|
| **Cliente** | Opcional | **OBLIGATORIO** |
| **Dinero a Caja** | ✓ Se suma | ✗ NO se suma |
| **Saldo Cliente** | No afecta | ✓ Se incrementa |
| **Transaction** | paymentMethod normal | paymentMethod = "Cuenta Corriente" |
| **Sales** | Se crean igual | Se crean igual |
| **Stock** | Se descuenta | Se descuenta |
| **Toast** | "Venta realizada" | "Venta agregada a cuenta de X" |

---

## 📊 Datos Registrados

### Transaction
```kotlin
Transaction(
    totalAmount = 5000.00,
    finalAmount = 5000.00,
    totalProfit = 1250.00,
    paymentMethod = "Cuenta Corriente", // ← IDENTIFICA LA VENTA
    itemCount = 5,
    customerName = "Juan Pérez",
    customerId = 42,
    // ...
)
```

### Customer Update
```kotlin
// Compra agregada
customer.totalPurchases += 5000
customer.purchaseCount += 1

// Saldo actualizado
customer.currentBalance += 5000  // ← NUEVO
```

### Sales
```kotlin
// Se crean normales, marcadas por paymentMethod
Sale(
    productName = "Coca Cola 2L",
    paymentMethod = "Cuenta Corriente",
    customerName = "Juan Pérez",
    // ...
)
```

---

## 🎯 Estado del Proyecto

### ✅ Completado

- [x] Base de datos con currentBalance
- [x] Modelo AccountPayment
- [x] DAOs extendidos
- [x] Migración 13→14
- [x] RadioButton Cuenta Corriente en UI
- [x] Card de advertencia
- [x] Listener de método de pago
- [x] Validación de cliente obligatorio
- [x] Lógica addToBalance en checkout
- [x] Mensaje personalizado de éxito
- [x] Compilación exitosa ✅

### 🔄 Pendiente (Fase 3)

- [ ] CustomerDetailActivity (pantalla nueva)
- [ ] Layout activity_customer_detail.xml
- [ ] Dialog para registrar pago
- [ ] Mostrar historial de ventas a cuenta
- [ ] Mostrar historial de pagos
- [ ] Botón "Registrar Pago" funcional
- [ ] Filtro de clientes con deuda
- [ ] Adapter mostrar saldo en lista
- [ ] Testing completo

---

## 🚀 Cómo Probar

### Test 1: Venta a Cuenta Corriente

```
1. Abrir app
2. Ir a POS
3. Agregar productos (ej: 3 items = $500)
4. Click "COBRAR"
5. Click "Buscar" cliente
6. Buscar y seleccionar un cliente
7. Seleccionar "📒 Cuenta Corriente"
8. Verificar que aparezca card naranja
9. Click "Continuar"
10. Verificar toast: "Venta agregada a cuenta de..."
11. Ir a Clientes
12. Buscar mismo cliente
13. Verificar que su saldo aumentó
```

### Test 2: Validación Sin Cliente

```
1. Agregar productos
2. Click "COBRAR"
3. NO buscar cliente
4. Seleccionar "📒 Cuenta Corriente"
5. Click "Continuar"
6. Debe mostrar: "⚠️ Debe seleccionar un cliente"
7. Dialog se vuelve a abrir
8. Ahora sí buscar cliente
9. Click "Continuar"
10. Debe procesar correctamente
```

### Test 3: Cálculo de Nuevo Saldo

```
Cliente: María López
Saldo actual: $1,200

Compra: $800

Advertencia debe mostrar:
"Saldo actual: $1,200
 Nuevo saldo: $2,000"

Después de venta:
Verificar en DB que saldo = $2,000
```

---

**Siguiente paso**: Crear CustomerDetailActivity para ver deuda y registrar pagos

**Compilación**: ✅ BUILD SUCCESSFUL
