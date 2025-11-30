package com.stockventas.ui.purchaseorders

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.stockventas.R
import com.stockventas.adapters.OrderProductAdapter
import com.stockventas.adapters.PurchaseOrderAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.Product
import com.stockventas.models.PurchaseOrder
import com.stockventas.models.PurchaseOrderItem
import com.stockventas.utils.CsvExporter
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class PurchaseOrderActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var rvPurchaseOrders: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var fabAddOrder: FloatingActionButton
    private lateinit var chipGroupStatus: ChipGroup
    private lateinit var adapter: PurchaseOrderAdapter
    
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchase_order)
        
        supportActionBar?.title = "Órdenes de Compra"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        
        rvPurchaseOrders = findViewById(R.id.rvPurchaseOrders)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAddOrder = findViewById(R.id.fabAddOrder)
        chipGroupStatus = findViewById(R.id.chipGroupStatus)
        
        setupRecyclerView()
        setupFilters()
        
        fabAddOrder.setOnClickListener {
            showCreateOrderDialog()
        }
        
        findViewById<FloatingActionButton>(R.id.fabExportOrders).setOnClickListener {
            exportOrders()
        }
        
        loadOrders()
    }
    
    private fun exportOrders() {
        lifecycleScope.launch {
            try {
                val orders = database.purchaseOrderDao().getAllPurchaseOrdersList()
                if (orders.isEmpty()) {
                    Toast.makeText(this@PurchaseOrderActivity, "No hay órdenes para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val exporter = CsvExporter(this@PurchaseOrderActivity)
                val file = exporter.exportPurchaseOrders(orders)
                
                Toast.makeText(this@PurchaseOrderActivity, "Exportadas: ${orders.size} órdenes", Toast.LENGTH_SHORT).show()
                exporter.shareFile(file, "Compartir órdenes de compra")
            } catch (e: Exception) {
                Toast.makeText(this@PurchaseOrderActivity, "Error al exportar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun setupRecyclerView() {
        adapter = PurchaseOrderAdapter(
            orders = emptyList(),
            onViewDetails = { order -> showOrderDetails(order) },
            onReceive = { order -> receiveOrder(order) },
            onDelete = { order -> deleteOrder(order) }
        )
        
        rvPurchaseOrders.layoutManager = LinearLayoutManager(this)
        rvPurchaseOrders.adapter = adapter
    }
    
    private fun setupFilters() {
        chipGroupStatus.setOnCheckedStateChangeListener { group, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipPending -> loadOrdersByStatus("Pendiente")
                R.id.chipReceived -> loadOrdersByStatus("Recibida")
                R.id.chipCanceled -> loadOrdersByStatus("Cancelada")
                else -> loadOrders()
            }
        }
    }
    
    private fun loadOrders() {
        database.purchaseOrderDao().getAllPurchaseOrders().observe(this) { orders ->
            updateUI(orders)
        }
    }
    
    private fun loadOrdersByStatus(status: String) {
        database.purchaseOrderDao().getPurchaseOrdersByStatus(status).observe(this) { orders ->
            updateUI(orders)
        }
    }
    
    private fun updateUI(orders: List<PurchaseOrder>) {
        if (orders.isEmpty()) {
            rvPurchaseOrders.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
        } else {
            rvPurchaseOrders.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
            adapter.updateOrders(orders)
        }
    }
    
    private fun showCreateOrderDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_purchase_order, null)
        
        val etOrderNumber = dialogView.findViewById<EditText>(R.id.etOrderNumber)
        val actvSupplier = dialogView.findViewById<AutoCompleteTextView>(R.id.actvSupplier)
        val btnAddProduct = dialogView.findViewById<MaterialButton>(R.id.btnAddProduct)
        val rvOrderProducts = dialogView.findViewById<RecyclerView>(R.id.rvOrderProducts)
        val tvOrderTotal = dialogView.findViewById<TextView>(R.id.tvOrderTotal)
        val etNotes = dialogView.findViewById<EditText>(R.id.etNotes)
        
        // Generar número de orden automático
        lifecycleScope.launch {
            val count = database.purchaseOrderDao().getPendingOrdersCount()
            etOrderNumber.setText(String.format("%04d", count + 1))
        }
        
        // Cargar proveedores
        lifecycleScope.launch {
            val suppliers = database.supplierDao().getAllSuppliersList()
            val supplierNames = suppliers.map { it.name }
            val supplierAdapter = ArrayAdapter(this@PurchaseOrderActivity, 
                android.R.layout.simple_dropdown_item_1line, supplierNames)
            actvSupplier.setAdapter(supplierAdapter)
        }
        
        actvSupplier.setOnClickListener {
            actvSupplier.showDropDown()
        }
        
        // Configurar RecyclerView de productos
        lateinit var orderProductAdapter: OrderProductAdapter
        orderProductAdapter = OrderProductAdapter(
            items = mutableListOf(),
            onRemove = { item, position ->
                orderProductAdapter.removeItem(position)
                tvOrderTotal.text = "Total: ${currencyFormat.format(orderProductAdapter.getTotalAmount())}"
            }
        )
        rvOrderProducts.layoutManager = LinearLayoutManager(this)
        rvOrderProducts.adapter = orderProductAdapter
        
        // Botón agregar producto
        btnAddProduct.setOnClickListener {
            showAddProductDialog { item ->
                orderProductAdapter.addItem(item)
                tvOrderTotal.text = "Total: ${currencyFormat.format(orderProductAdapter.getTotalAmount())}"
            }
        }
        
        AlertDialog.Builder(this)
            .setTitle("Nueva Orden de Compra")
            .setView(dialogView)
            .setPositiveButton("Crear") { _, _ ->
                saveOrder(etOrderNumber, actvSupplier, orderProductAdapter, etNotes)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showAddProductDialog(onProductAdded: (PurchaseOrderItem) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_order_product, null)
        
        val actvProduct = dialogView.findViewById<AutoCompleteTextView>(R.id.actvProduct)
        val etQuantity = dialogView.findViewById<EditText>(R.id.etQuantity)
        val etUnitCost = dialogView.findViewById<EditText>(R.id.etUnitCost)
        val tvTotalCost = dialogView.findViewById<TextView>(R.id.tvTotalCost)
        
        var selectedProduct: Product? = null
        
        // Cargar productos
        lifecycleScope.launch {
            database.productDao().getAllProductsList().let { products ->
                val productNames = products.map { it.name }
                val productAdapter = ArrayAdapter(this@PurchaseOrderActivity,
                    android.R.layout.simple_dropdown_item_1line, productNames)
                actvProduct.setAdapter(productAdapter)
                
                actvProduct.setOnItemClickListener { _, _, position, _ ->
                    selectedProduct = products[position]
                    etUnitCost.setText(selectedProduct!!.costPrice.toString())
                }
            }
        }
        
        actvProduct.setOnClickListener {
            actvProduct.showDropDown()
        }
        
        // Calcular total automáticamente
        val calculateTotal = {
            val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
            val unitCost = etUnitCost.text.toString().toDoubleOrNull() ?: 0.0
            val total = quantity * unitCost
            tvTotalCost.text = "Total: ${currencyFormat.format(total)}"
        }
        
        etQuantity.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calculateTotal() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        
        etUnitCost.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calculateTotal() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        
        AlertDialog.Builder(this)
            .setTitle("Agregar Producto")
            .setView(dialogView)
            .setPositiveButton("Agregar") { _, _ ->
                if (selectedProduct != null) {
                    val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
                    val unitCost = etUnitCost.text.toString().toDoubleOrNull() ?: 0.0
                    
                    if (quantity > 0 && unitCost > 0) {
                        val item = PurchaseOrderItem(
                            purchaseOrderId = 0,
                            productId = selectedProduct!!.id,
                            productName = selectedProduct!!.name,
                            quantity = quantity,
                            unitCost = unitCost,
                            totalCost = quantity * unitCost
                        )
                        onProductAdded(item)
                    } else {
                        Toast.makeText(this, "Cantidad y costo deben ser mayores a 0", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Selecciona un producto", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun saveOrder(
        etOrderNumber: EditText,
        actvSupplier: AutoCompleteTextView,
        orderProductAdapter: OrderProductAdapter,
        etNotes: EditText
    ) {
        val orderNumber = etOrderNumber.text.toString().trim()
        val supplierName = actvSupplier.text.toString().trim()
        val items = orderProductAdapter.getItems()
        val notes = etNotes.text.toString().trim()
        
        if (orderNumber.isEmpty() || supplierName.isEmpty()) {
            Toast.makeText(this, "Completa los campos requeridos", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (items.isEmpty()) {
            Toast.makeText(this, "Agrega al menos un producto", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            val supplier = database.supplierDao().getSupplierByName(supplierName)
            if (supplier == null) {
                Toast.makeText(this@PurchaseOrderActivity, "Proveedor no encontrado", Toast.LENGTH_SHORT).show()
                return@launch
            }
            
            val order = PurchaseOrder(
                supplierId = supplier.id,
                supplierName = supplier.name,
                orderNumber = orderNumber,
                totalAmount = orderProductAdapter.getTotalAmount(),
                status = "Pendiente",
                notes = notes.ifEmpty { null }
            )
            
            val orderId = database.purchaseOrderDao().insertPurchaseOrder(order)
            
            val itemsWithOrderId = items.map { it.copy(purchaseOrderId = orderId) }
            database.purchaseOrderItemDao().insertItems(itemsWithOrderId)
            
            runOnUiThread {
                Toast.makeText(this@PurchaseOrderActivity, "Orden creada exitosamente", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showOrderDetails(order: PurchaseOrder) {
        lifecycleScope.launch {
            val items = database.purchaseOrderItemDao().getItemsByOrderIdSync(order.id)
            
            val details = StringBuilder()
            details.append("Proveedor: ${order.supplierName}\n")
            details.append("Fecha: ${dateFormat.format(Date(order.orderDate))}\n")
            details.append("Estado: ${order.status}\n\n")
            details.append("Productos:\n")
            items.forEach { item ->
                details.append("• ${item.productName}\n")
                details.append("  ${item.quantity} x ${currencyFormat.format(item.unitCost)} = ${currencyFormat.format(item.totalCost)}\n")
            }
            details.append("\nTotal: ${currencyFormat.format(order.totalAmount)}")
            
            if (!order.notes.isNullOrEmpty()) {
                details.append("\n\nNotas:\n${order.notes}")
            }
            
            runOnUiThread {
                AlertDialog.Builder(this@PurchaseOrderActivity)
                    .setTitle("Orden #${order.orderNumber}")
                    .setMessage(details.toString())
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }
    
    private fun receiveOrder(order: PurchaseOrder) {
        AlertDialog.Builder(this)
            .setTitle("Recibir Orden")
            .setMessage("¿Marcar orden #${order.orderNumber} como recibida?\n\nEsto actualizará el stock de los productos.")
            .setPositiveButton("Recibir") { _, _ ->
                lifecycleScope.launch {
                    val items = database.purchaseOrderItemDao().getItemsByOrderIdSync(order.id)
                    items.forEach { item ->
                        val product = database.productDao().getProductById(item.productId)
                        product?.let {
                            val updatedProduct = it.copy(stock = it.stock + item.quantity)
                            database.productDao().updateProduct(updatedProduct)
                        }
                    }
                    
                    val updatedOrder = order.copy(
                        status = "Recibida",
                        receivedDate = System.currentTimeMillis()
                    )
                    database.purchaseOrderDao().updatePurchaseOrder(updatedOrder)
                    
                    runOnUiThread {
                        Toast.makeText(this@PurchaseOrderActivity, "Orden recibida y stock actualizado", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun deleteOrder(order: PurchaseOrder) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Orden")
            .setMessage("¿Eliminar orden #${order.orderNumber}?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    database.purchaseOrderItemDao().deleteItemsByOrderId(order.id)
                    database.purchaseOrderDao().deletePurchaseOrder(order)
                    
                    runOnUiThread {
                        Toast.makeText(this@PurchaseOrderActivity, "Orden eliminada", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
