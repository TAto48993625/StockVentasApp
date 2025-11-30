# 📒 Cuentas Corrientes ("El Fiado") - Progreso

## ✅ FASE 1: Base de Datos - COMPLETADA

### Cambios Implementados

#### 1. Modelo Customer Actualizado
```kotlin
@Entity(tableName = "customers")
data class Customer(
    ...
    val currentBalance: Double = 0.0  // ← NUEVO CAMPO
)
```

#### 2. Nuevo Modelo AccountPayment
```kotlin
@Entity(tableName = "account_payments")
data class AccountPayment(
    val id: Long = 0,
    val customerId: Long,
    val customerName: String,
    val amount: Double,
    val paymentMethod: String = "Efectivo",
    val notes: String? = null,
    val createdBy: String = "Sistema",
    val createdAt: Long
)
```

#### 3. AccountPaymentDao Creado
- `insert()` - Registrar pago
- `getPaymentsByCustomer()` - Historial de pagos
- `getTotalPaidByCustomer()` - Total abonado
- `getPaymentsByDateRange()` - Pagos por rango de fecha

#### 4. CustomerDao Extendido
```kotlin
// Nuevos métodos para cuenta corriente
suspend fun addToBalance(customerId: Long, amount: Double)
suspend fun subtractFromBalance(customerId: Long, amount: Double)
suspend fun setBalance(customerId: Long, balance: Double)
suspend fun getCustomerBalance(customerId: Long): Double?
fun getCustomersWithDebt(): LiveData<List<Customer>>
```

#### 5. Migración 13 → 14 Implementada
```sql
-- Agregar columna a customers
ALTER TABLE customers ADD COLUMN currentBalance REAL NOT NULL DEFAULT 0.0

-- Crear nueva tabla
CREATE TABLE account_payments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    customerId INTEGER NOT NULL,
    customerName TEXT NOT NULL,
    amount REAL NOT NULL,
    paymentMethod TEXT NOT NULL DEFAULT 'Efectivo',
    notes TEXT,
    createdBy TEXT NOT NULL DEFAULT 'Sistema',
    createdAt INTEGER NOT NULL
)
```

---

## 📋 FASE 2: Modificar Flujo de Venta - PENDIENTE

### Cambios Necesarios en POSActivity

#### 1. Diálogo de Checkout con Selector de Método de Pago

**Archivo**: `dialog_checkout.xml`

Agregar RadioGroup para seleccionar método:
```xml
<RadioGroup>
    <RadioButton id="rbEfectivo" text="💵 Efectivo"/>
    <RadioButton id="rbTransferencia" text="💳 Transferencia"/>
    <RadioButton id="rbCuentaCorriente" text="📒 Cuenta Corriente"/>
</RadioGroup>
```

#### 2. Validación de Cliente para Cuenta Corriente

```kotlin
fun onCheckoutClick() {
    when (selectedPaymentMethod) {
        "Cuenta Corriente" -> {
            if (selectedCustomer == null) {
                showError("Debe seleccionar un cliente")
                return
            }
            processAccountSale()
        }
        else -> processNormalSale()
    }
}
```

#### 3. Método para Procesar Venta a Cuenta

```kotlin
private suspend fun processAccountSale(
    customer: Customer,
    total: Double,
    cartItems: List<CartItem>
) {
    // 1. Crear la venta normalmente
    val transaction = Transaction(...)
    val sales = cartItems.map { ... }
    
    // 2. NO sumar a caja del día
    // (No llamar a addCashToRegister)
    
    // 3. Sumar al saldo del cliente
    customerDao.addToBalance(customer.id, total)
    
    // 4. Registrar en transacciones con método "Cuenta Corriente"
    transaction.paymentMethod = "Cuenta Corriente"
    transactionDao.insert(transaction)
    
    // 5. Mostrar confirmación
    showMessage("Venta agregada a cuenta de ${customer.name}")
}
```

---

## 📱 FASE 3: Pantalla Detalle de Cliente - PENDIENTE

### Nueva Activity: CustomerDetailActivity

#### Layout: `activity_customer_detail.xml`

```xml
<ScrollView>
    <!-- Header del Cliente -->
    <CardView>
        <TextView text="Nombre Cliente"/>
        <TextView text="Teléfono / Email"/>
        <TextView 
            text="Deuda Actual: $X,XXX"
            textColor="@color/error_text"
            textSize="24sp"/>
    </CardView>
    
    <!-- Estadísticas -->
    <CardView>
        <TextView text="Total comprado"/>
        <TextView text="Total abonado"/>
        <TextView text="Cantidad de compras"/>
    </CardView>
    
    <!-- Botón Registrar Pago -->
    <MaterialButton
        text="💰 Registrar Pago"
        enabled="${currentBalance > 0}"/>
    
    <!-- Tabs: Compras | Pagos -->
    <TabLayout>
        <Tab text="Compras a Cuenta"/>
        <Tab text="Historial de Pagos"/>
    </TabLayout>
    
    <ViewPager>
        <!-- Tab 1: RecyclerView de ventas -->
        <!-- Tab 2: RecyclerView de pagos -->
    </ViewPager>
</ScrollView>
```

#### Lógica del Activity

```kotlin
class CustomerDetailActivity : AppCompatActivity() {
    
    private lateinit var customer: Customer
    private val payments = mutableListOf<AccountPayment>()
    private val sales = mutableListOf<Sale>()
    
    override fun onCreate() {
        loadCustomerData()
        setupTabs()
        setupPaymentButton()
    }
    
    private fun loadCustomerData() {
        lifecycleScope.launch {
            customer = customerDao.getCustomerById(customerId)
            payments = accountPaymentDao.getPaymentsByCustomerSync(customerId)
            sales = saleDao.getSalesByCustomer(customerName)
            
            updateUI()
        }
    }
    
    private fun showRegisterPaymentDialog() {
        val dialog = DialogFragment().apply {
            // Input de monto
            // Selector de método (Efectivo/Transferencia)
            // Campo de notas
        }
        dialog.show()
    }
    
    private fun registerPayment(amount: Double, method: String, notes: String?) {
        lifecycleScope.launch {
            // 1. Crear registro de pago
            val payment = AccountPayment(
                customerId = customer.id,
                customerName = customer.name,
                amount = amount,
                paymentMethod = method,
                notes = notes
            )
            accountPaymentDao.insert(payment)
            
            // 2. Restar del saldo del cliente
            customerDao.subtractFromBalance(customer.id, amount)
            
            // 3. Sumar a caja del día
            cashRegisterDao.addToCash(amount)
            
            // 4. Registrar movimiento de caja
            val movement = CashMovement(
                cashRegisterId = currentCashRegisterId,
                type = MovementType.ENTRADA,
                category = "Pago Cuenta Corriente",
                amount = amount,
                description = "Pago de ${customer.name}",
                createdBy = currentUserName
            )
            cashMovementDao.insert(movement)
            
            // 5. Actualizar UI
            Toast.makeText("Pago registrado: $$amount")
            loadCustomerData()
        }
    }
}
```

---

## 📊 FASE 4: Lista de Clientes con Deuda - PENDIENTE

### Modificar CustomersActivity

Agregar filtro para ver solo clientes con deuda:

```kotlin
// En toolbar o menú
menuItem "Ver deudores" → {
    customerDao.getCustomersWithDebt().observe { customers ->
        adapter.submitList(customers)
    }
}
```

### Adapter mostrar saldo

```kotlin
// En CustomerAdapter
if (customer.currentBalance > 0) {
    tvBalance.visibility = View.VISIBLE
    tvBalance.text = "Debe: $${customer.currentBalance}"
    tvBalance.textColor = getColor(R.color.error_text)
}
```

---

## 🎨 UI/UX Consideraciones

### Colores Semánticos

```xml
<!-- Deuda (rojo) -->
<TextView 
    android:textColor="@color/error_text"
    android:text="Debe: $5,000"/>

<!-- Pago (verde) -->
<TextView 
    android:textColor="@color/success_text"
    android:text="Abonó: $2,000"/>

<!-- Saldo a favor (azul) -->
<TextView 
    android:textColor="@color/info_text"
    android:text="A favor: $500"/>
```

### Iconografía

| Estado | Icono | Color |
|--------|-------|-------|
| Tiene deuda | 📒 o ⚠️ | Rojo |
| Al día | ✅ | Verde |
| Saldo a favor | ⭐ | Azul |

---

## 🔒 Validaciones Importantes

### Al Vender a Cuenta

```kotlin
// 1. Verificar que haya cliente seleccionado
if (customer == null) {
    showError("Seleccione un cliente para venta a cuenta")
    return
}

// 2. Opcional: Límite de crédito
if (customer.currentBalance + total > CREDIT_LIMIT) {
    showWarning("Cliente excede límite de crédito")
    // Pedir confirmación
}

// 3. Validar caja abierta (aunque no suma dinero)
if (!isCashRegisterOpen()) {
    showError("Debe abrir la caja primero")
    return
}
```

### Al Registrar Pago

```kotlin
// 1. Verificar que el pago no exceda la deuda
if (paymentAmount > customer.currentBalance) {
    showWarning("El pago ($paymentAmount) excede la deuda ($currentBalance)")
    // Permitir, pero ajustar a saldo a favor
}

// 2. Validar caja abierta
if (!isCashRegisterOpen()) {
    showError("Debe abrir la caja para registrar pagos")
    return
}

// 3. Validar monto positivo
if (paymentAmount <= 0) {
    showError("Ingrese un monto válido")
    return
}
```

---

## 📈 Reportes y Analytics

### Nuevas Métricas

```kotlin
// Total en cuentas corrientes
val totalDebt = customerDao.getAll().sumOf { it.currentBalance }

// Clientes con deuda
val debtorsCount = customerDao.getCustomersWithDebt().size

// Cliente con mayor deuda
val topDebtor = customerDao.getCustomersWithDebt()
    .maxByOrNull { it.currentBalance }

// Pagos del mes
val monthlyPayments = accountPaymentDao
    .getPaymentsByDateRange(startOfMonth, endOfMonth)
    .sumOf { it.amount }
```

### Dashboard de Cuentas Corrientes

```
┌─────────────────────────────────┐
│  📒 Cuentas Corrientes         │
├─────────────────────────────────┤
│ Total en deuda:  $125,500      │
│ Clientes activos: 23           │
│ Pagos este mes:  $45,200       │
│                                 │
│ Top Deudores:                  │
│ 1. Juan Pérez    $12,500       │
│ 2. María López   $8,900        │
│ 3. Carlos Díaz   $7,300        │
└─────────────────────────────────┘
```

---

## ✅ Progreso Actual

- [x] Modelo Customer con currentBalance
- [x] Modelo AccountPayment creado
- [x] AccountPaymentDao implementado
- [x] CustomerDao extendido con métodos de saldo
- [x] Migración 13→14 creada
- [x] Base de datos compila correctamente
- [ ] Modificar dialog_checkout.xml
- [ ] Actualizar POSActivity para cuenta corriente
- [ ] Crear CustomerDetailActivity
- [ ] Crear layout customer_detail
- [ ] Crear DialogFragment para registrar pago
- [ ] Modificar CustomerAdapter para mostrar saldo
- [ ] Agregar filtro de deudores
- [ ] Testing completo

---

**Siguiente paso**: Modificar el flujo de checkout en POSActivity
