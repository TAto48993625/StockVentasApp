package com.stockventas.ui.pos

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.adapters.FavoriteProductAdapter
import com.stockventas.adapters.SearchProductAdapter
import com.stockventas.adapters.CustomerAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.CartItem
import com.stockventas.models.Product
import com.stockventas.models.Sale
import com.stockventas.models.Transaction
import com.stockventas.models.Customer
import com.stockventas.ui.barcode.BarcodeScannerActivity
import kotlinx.coroutines.launch

class POSActivity : AppCompatActivity() {
    
    private lateinit var viewModel: POSViewModel
    private lateinit var cartAdapter: CartAdapter
    private val cartItems = mutableListOf<CartItem>()
    
    private lateinit var tvSubtotal: TextView
    private lateinit var tvTotalItems: TextView
    private lateinit var tvTotalProfit: TextView
    private lateinit var btnCheckout: MaterialButton
    private lateinit var btnScanBarcode: MaterialButton
    private lateinit var btnSearchProduct: MaterialButton
    private lateinit var btnClearCart: MaterialButton
    
    private var allProducts = listOf<Product>()
    
    private val barcodeScannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Modo simple: un solo código
            val barcode = result.data?.getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE_RESULT)
            barcode?.let { code ->
                searchAndAddProductByBarcode(code)
            }
            
            // Modo continuo: múltiples productos
            @Suppress("DEPRECATION")
            val scannedProducts = result.data?.getSerializableExtra(
                BarcodeScannerActivity.EXTRA_SCANNED_PRODUCTS
            ) as? ArrayList<Product>
            
            scannedProducts?.let { products ->
                processScannedProducts(products)
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pos)
        
        supportActionBar?.title = "Punto de Venta (POS)"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        val database = AppDatabase.getDatabase(this)
        val factory = POSViewModelFactory(
            database.productDao(),
            database.saleDao(),
            database.transactionDao()
        )
        viewModel = ViewModelProvider(this, factory)[POSViewModel::class.java]
        
        initViews()
        setupRecyclerView()
        setupFavorites()
        setupButtons()
        updateCartSummary()
    }
    
    private fun initViews() {
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvTotalItems = findViewById(R.id.tvTotalItems)
        tvTotalProfit = findViewById(R.id.tvTotalProfit)
        btnCheckout = findViewById(R.id.btnCheckout)
        btnScanBarcode = findViewById(R.id.btnScanBarcode)
        btnSearchProduct = findViewById(R.id.btnSearchProduct)
        val btnQuickCalculator = findViewById<MaterialButton>(R.id.btnQuickCalculator)
        btnClearCart = findViewById(R.id.btnClearCart)
        
        btnQuickCalculator.setOnClickListener {
            showQuickCalculatorDialog()
        }
        
        loadAllProducts()
    }
    
    private fun loadAllProducts() {
        viewModel.allProducts.observe(this) { products ->
            allProducts = products
        }
    }
    
    private fun setupFavorites() {
        val recyclerFavorites = findViewById<RecyclerView>(R.id.recyclerFavorites)
        val layoutFavorites = findViewById<LinearLayout>(R.id.layoutFavorites)
        
        val favoriteAdapter = FavoriteProductAdapter { product ->
            addProductToCart(product)
            Toast.makeText(this, "⭐ ${product.name} agregado", Toast.LENGTH_SHORT).show()
        }
        
        recyclerFavorites.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerFavorites.adapter = favoriteAdapter
        
        viewModel.favoriteProducts.observe(this) { favorites ->
            if (favorites.isNotEmpty()) {
                layoutFavorites.visibility = View.VISIBLE
                favoriteAdapter.submitList(favorites)
            } else {
                layoutFavorites.visibility = View.GONE
            }
        }
    }
    
    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onQuantityChanged = { position, newQuantity ->
                if (newQuantity <= 0) {
                    cartItems.removeAt(position)
                } else {
                    cartItems[position].quantity = newQuantity
                }
                cartAdapter.submitList(cartItems.toList())
                updateCartSummary()
            },
            onRemoveItem = { position ->
                cartItems.removeAt(position)
                cartAdapter.submitList(cartItems.toList())
                updateCartSummary()
            }
        )
        
        findViewById<RecyclerView>(R.id.recyclerCart).apply {
            layoutManager = LinearLayoutManager(this@POSActivity)
            adapter = cartAdapter
        }
    }
    
    private fun setupButtons() {
        btnScanBarcode.setOnClickListener {
            showScanModeDialog()
        }
        
        btnSearchProduct.setOnClickListener {
            showSearchProductDialog()
        }
        
        btnClearCart.setOnClickListener {
            if (cartItems.isNotEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle("Limpiar Carrito")
                    .setMessage("¿Desea vaciar el carrito?")
                    .setPositiveButton("Sí") { _, _ ->
                        clearCart()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
        }
        
        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            } else {
                showCheckoutDialog()
            }
        }
    }
    
    private fun showSearchProductDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_search_product, null)
        val etSearch = dialogView.findViewById<TextInputEditText>(R.id.etSearchProduct)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerSearchProducts)
        val tvNoProducts = dialogView.findViewById<TextView>(R.id.tvNoProducts)
        
        val dialog = AlertDialog.Builder(this)
            .setTitle("🔍 Buscar Producto")
            .setView(dialogView)
            .setNegativeButton("Cerrar", null)
            .create()
        
        val searchAdapter = SearchProductAdapter(
            onProductClick = { product, quantity ->
                addProductToCart(product, quantity)
                Toast.makeText(this, "Agregado: ${product.name} x$quantity", Toast.LENGTH_SHORT).show()
            },
            onToggleFavorite = { product ->
                toggleFavorite(product)
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = searchAdapter
        
        fun filterProducts(query: String) {
            val filtered = if (query.isEmpty()) {
                allProducts
            } else {
                allProducts.filter { product ->
                    product.name.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true) ||
                    product.barcode?.contains(query, ignoreCase = true) == true
                }
            }
            
            if (filtered.isEmpty()) {
                tvNoProducts.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                tvNoProducts.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                searchAdapter.submitList(filtered)
            }
        }
        
        filterProducts("")
        
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterProducts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        
        dialog.show()
    }
    
    private fun searchAndAddProductByBarcode(barcode: String) {
        lifecycleScope.launch {
            val product = viewModel.getProductByBarcode(barcode)
            
            if (product != null) {
                addProductToCart(product)
                Toast.makeText(
                    this@POSActivity,
                    "Producto agregado: ${product.name}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this@POSActivity,
                    "Producto no encontrado: $barcode",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    private fun showScanModeDialog() {
        AlertDialog.Builder(this)
            .setTitle("Modo de Escaneo")
            .setMessage("Selecciona el modo de escaneo:")
            .setPositiveButton("🔄 Continuo (Batch)") { _, _ ->
                startContinuousScanning()
            }
            .setNegativeButton("📷 Simple") { _, _ ->
                startSingleScanning()
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }
    
    private fun startSingleScanning() {
        val intent = Intent(this, BarcodeScannerActivity::class.java)
        intent.putExtra(BarcodeScannerActivity.EXTRA_CONTINUOUS_MODE, false)
        barcodeScannerLauncher.launch(intent)
    }
    
    private fun startContinuousScanning() {
        val intent = Intent(this, BarcodeScannerActivity::class.java)
        intent.putExtra(BarcodeScannerActivity.EXTRA_CONTINUOUS_MODE, true)
        barcodeScannerLauncher.launch(intent)
    }
    
    private fun processScannedProducts(products: List<Product>) {
        var addedCount = 0
        products.forEach { product ->
            addProductToCart(product, 1)
            addedCount++
        }
        
        Toast.makeText(
            this,
            "✓ $addedCount productos agregados al carrito",
            Toast.LENGTH_LONG
        ).show()
    }
    
    private fun showQuickCalculatorDialog() {
        val dialog = QuickCalculatorDialog { quickProduct ->
            addProductToCart(quickProduct, 1)
            Toast.makeText(
                this,
                "✓ ${quickProduct.name}: ${'$'}${"%.2f".format(quickProduct.price)}",
                Toast.LENGTH_SHORT
            ).show()
        }
        dialog.show(supportFragmentManager, "QuickCalculator")
    }
    
    private fun addProductToCart(product: Product, quantity: Int = 1) {
        // Si es un producto temporal (ID negativo), no verificar stock
        val isTemporaryProduct = product.id < 0
        
        if (!isTemporaryProduct && product.stock <= 0) {
            Toast.makeText(this, "Producto sin stock", Toast.LENGTH_SHORT).show()
            return
        }
        
        val existingItem = cartItems.find { it.product.id == product.id }
        
        if (existingItem != null) {
            val newQuantity = existingItem.quantity + quantity
            if (isTemporaryProduct || newQuantity <= product.stock) {
                existingItem.quantity = newQuantity
            } else {
                Toast.makeText(this, "Stock insuficiente (disponible: ${product.stock})", Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            if (isTemporaryProduct || quantity <= product.stock) {
                cartItems.add(CartItem(product, quantity))
            } else {
                Toast.makeText(this, "Stock insuficiente (disponible: ${product.stock})", Toast.LENGTH_SHORT).show()
                return
            }
        }
        
        cartAdapter.submitList(cartItems.toList())
        updateCartSummary()
    }
    
    private fun toggleFavorite(product: Product) {
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@POSActivity)
            database.productDao().toggleFavorite(product.id, !product.isFavorite)
            Toast.makeText(
                this@POSActivity,
                if (!product.isFavorite) "⭐ Agregado a favoritos" else "Removido de favoritos",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    
    private fun updateCartSummary() {
        val totalItems = cartItems.sumOf { it.quantity }
        val subtotal = cartItems.sumOf { it.subtotal }
        val totalProfit = cartItems.sumOf { it.profit }
        
        tvTotalItems.text = "$totalItems items"
        tvSubtotal.text = "Total: $%.2f".format(subtotal)
        tvTotalProfit.text = "Ganancia: $%.2f".format(totalProfit)
        
        btnCheckout.isEnabled = cartItems.isNotEmpty()
    }
    
    private fun showCheckoutDialog() {
        // Verificar si hay caja abierta
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@POSActivity)
            val openCash = database.cashRegisterDao().getOpenCashRegister()
            
            if (openCash == null) {
                runOnUiThread {
                    AlertDialog.Builder(this@POSActivity)
                        .setTitle("⚠️ Caja Cerrada")
                        .setMessage("Debes abrir una caja antes de realizar ventas.\n\n¿Deseas abrir una caja ahora?")
                        .setPositiveButton("Abrir Caja") { _, _ ->
                            val intent = Intent(this@POSActivity, com.stockventas.ui.cashregister.CashRegisterActivity::class.java)
                            startActivity(intent)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
                return@launch
            }
            
            runOnUiThread {
                proceedWithCheckout()
            }
        }
    }
    
    private fun proceedWithCheckout() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_checkout, null)
        val etCustomerName = dialogView.findViewById<TextInputEditText>(R.id.etCustomerName)
        val btnSelectCustomer = dialogView.findViewById<MaterialButton>(R.id.btnSelectCustomer)
        val tvCustomerInfo = dialogView.findViewById<TextView>(R.id.tvCustomerInfo)
        val rgPaymentMethod = dialogView.findViewById<RadioGroup>(R.id.rgPaymentMethod)
        val tvCheckoutTotal = dialogView.findViewById<TextView>(R.id.tvCheckoutTotal)
        val etCustomDiscount = dialogView.findViewById<TextInputEditText>(R.id.etCustomDiscount)
        val tvDiscountAmount = dialogView.findViewById<TextView>(R.id.tvDiscountAmount)
        val tvFinalAmount = dialogView.findViewById<TextView>(R.id.tvFinalAmount)
        val cardAccountWarning = dialogView.findViewById<MaterialCardView>(R.id.cardAccountWarning)
        val tvAccountBalance = dialogView.findViewById<TextView>(R.id.tvAccountBalance)
        
        val btnDiscount5 = dialogView.findViewById<MaterialButton>(R.id.btnDiscount5)
        val btnDiscount10 = dialogView.findViewById<MaterialButton>(R.id.btnDiscount10)
        val btnDiscount15 = dialogView.findViewById<MaterialButton>(R.id.btnDiscount15)
        val btnDiscount20 = dialogView.findViewById<MaterialButton>(R.id.btnDiscount20)
        
        val total = cartItems.sumOf { it.subtotal }
        tvCheckoutTotal.text = "Total a Pagar: $%.2f".format(total)
        
        var currentDiscount = 0.0
        var selectedCustomer: Customer? = null
        
        // Listener para mostrar advertencia de cuenta corriente
        rgPaymentMethod.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbAccountCredit) {
                cardAccountWarning.visibility = View.VISIBLE
                if (selectedCustomer != null) {
                    val currentBalance = selectedCustomer?.currentBalance ?: 0.0
                    val newBalance = currentBalance + (total * (1 - currentDiscount / 100.0))
                    tvAccountBalance.text = "• No suma dinero a caja\n• Se agrega al saldo del cliente\n• Saldo actual: ${'$'}%.2f\n• Nuevo saldo: ${'$'}%.2f".format(currentBalance, newBalance)
                }
            } else {
                cardAccountWarning.visibility = View.GONE
            }
        }
        
        fun updateDiscountDisplay() {
            if (currentDiscount > 0) {
                val discountAmount = total * (currentDiscount / 100.0)
                val finalAmount = total - discountAmount
                
                tvDiscountAmount.visibility = View.VISIBLE
                tvFinalAmount.visibility = View.VISIBLE
                tvDiscountAmount.text = "Descuento (%.0f%%): -$%.2f".format(currentDiscount, discountAmount)
                tvFinalAmount.text = "Total Final: $%.2f".format(finalAmount)
            } else {
                tvDiscountAmount.visibility = View.GONE
                tvFinalAmount.visibility = View.GONE
            }
        }
        
        btnSelectCustomer.setOnClickListener {
            showCustomerSearchDialog { customer ->
                selectedCustomer = customer
                etCustomerName.setText(customer.name)
                tvCustomerInfo.visibility = View.VISIBLE
                tvCustomerInfo.text = "${customer.purchaseCount} compras - $%.2f total - Saldo: $%.2f".format(customer.totalPurchases, customer.currentBalance)
                
                // Actualizar advertencia si está en modo cuenta corriente
                if (rgPaymentMethod.checkedRadioButtonId == R.id.rbAccountCredit) {
                    val currentBalance = customer.currentBalance
                    val newBalance = currentBalance + (total * (1 - currentDiscount / 100.0))
                    tvAccountBalance.text = "• No suma dinero a caja\n• Se agrega al saldo del cliente\n• Saldo actual: ${'$'}%.2f\n• Nuevo saldo: ${'$'}%.2f".format(currentBalance, newBalance)
                }
            }
        }
        
        btnDiscount5.setOnClickListener {
            currentDiscount = 5.0
            etCustomDiscount.setText("5")
            updateDiscountDisplay()
        }
        
        btnDiscount10.setOnClickListener {
            currentDiscount = 10.0
            etCustomDiscount.setText("10")
            updateDiscountDisplay()
        }
        
        btnDiscount15.setOnClickListener {
            currentDiscount = 15.0
            etCustomDiscount.setText("15")
            updateDiscountDisplay()
        }
        
        btnDiscount20.setOnClickListener {
            currentDiscount = 20.0
            etCustomDiscount.setText("20")
            updateDiscountDisplay()
        }
        
        etCustomDiscount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val discountText = s.toString()
                currentDiscount = discountText.toDoubleOrNull() ?: 0.0
                if (currentDiscount > 100) {
                    currentDiscount = 100.0
                    etCustomDiscount.setText("100")
                    etCustomDiscount.setSelection(3)
                }
                updateDiscountDisplay()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        
        AlertDialog.Builder(this)
            .setTitle("Finalizar Venta")
            .setView(dialogView)
            .setPositiveButton("Continuar") { _, _ ->
                val paymentMethod = when (rgPaymentMethod.checkedRadioButtonId) {
                    R.id.rbCash -> "Efectivo"
                    R.id.rbCard -> "Tarjeta"
                    R.id.rbTransfer -> "Transferencia"
                    R.id.rbAccountCredit -> "Cuenta Corriente"
                    else -> "Efectivo"
                }
                
                // Validar cuenta corriente
                if (paymentMethod == "Cuenta Corriente") {
                    if (selectedCustomer == null) {
                        Toast.makeText(this, "⚠️ Debe seleccionar un cliente para venta a cuenta", Toast.LENGTH_LONG).show()
                        // Volver a mostrar el diálogo
                        showCheckoutDialog()
                        return@setPositiveButton
                    }
                }
                
                val discountAmount = total * (currentDiscount / 100.0)
                val finalAmount = total - discountAmount
                
                if (paymentMethod == "Efectivo") {
                    showPaymentDialog(finalAmount, selectedCustomer, paymentMethod, currentDiscount)
                } else {
                    processCheckout(selectedCustomer, paymentMethod, currentDiscount, finalAmount, 0.0)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showPaymentDialog(finalAmount: Double, customer: Customer?, paymentMethod: String, discount: Double) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_payment, null)
        val tvTotalToPay = dialogView.findViewById<TextView>(R.id.tvTotalToPay)
        val etAmountPaid = dialogView.findViewById<TextInputEditText>(R.id.etAmountPaid)
        val tvChange = dialogView.findViewById<TextView>(R.id.tvChange)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnConfirm = dialogView.findViewById<MaterialButton>(R.id.btnConfirm)
        
        tvTotalToPay.text = "Total a pagar: $%.2f".format(finalAmount)
        etAmountPaid.setText("%.2f".format(finalAmount))
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        
        fun updateChange() {
            val amountPaid = etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0
            val change = amountPaid - finalAmount
            
            if (change >= 0) {
                tvChange.text = "$%.2f".format(change)
                tvChange.setTextColor(getColor(R.color.success))
                btnConfirm.isEnabled = true
            } else {
                tvChange.text = "Falta: $%.2f".format(-change)
                tvChange.setTextColor(getColor(R.color.error))
                btnConfirm.isEnabled = false
            }
        }
        
        etAmountPaid.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateChange()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        
        updateChange()
        
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        btnConfirm.setOnClickListener {
            val amountPaid = etAmountPaid.text.toString().toDoubleOrNull() ?: finalAmount
            val change = amountPaid - finalAmount
            processCheckout(customer, paymentMethod, discount, amountPaid, change)
            dialog.dismiss()
        }
        
        dialog.show()
        etAmountPaid.requestFocus()
        etAmountPaid.selectAll()
    }
    
    private fun showCustomerSearchDialog(onCustomerSelected: (Customer) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_customer_search, null)
        val etSearch = dialogView.findViewById<TextInputEditText>(R.id.etSearchCustomer)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerCustomers)
        val tvNoCustomers = dialogView.findViewById<TextView>(R.id.tvNoCustomers)
        val btnCreateCustomer = dialogView.findViewById<MaterialButton>(R.id.btnCreateCustomer)
        
        val dialog = AlertDialog.Builder(this)
            .setTitle("👤 Buscar Cliente")
            .setView(dialogView)
            .setNegativeButton("Cancelar", null)
            .create()
        
        val customerAdapter = CustomerAdapter { customer ->
            onCustomerSelected(customer)
            dialog.dismiss()
        }
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = customerAdapter
        
        fun loadCustomers(query: String = "") {
            lifecycleScope.launch {
                val customers = if (query.isEmpty()) {
                    AppDatabase.getDatabase(this@POSActivity).customerDao().getAllCustomers().value ?: emptyList()
                } else {
                    AppDatabase.getDatabase(this@POSActivity).customerDao().searchCustomers(query)
                }
                
                if (customers.isEmpty()) {
                    tvNoCustomers.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvNoCustomers.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    customerAdapter.submitList(customers)
                }
            }
        }
        
        AppDatabase.getDatabase(this).customerDao().getAllCustomers().observe(this) { customers ->
            if (etSearch.text.isNullOrEmpty()) {
                if (customers.isEmpty()) {
                    tvNoCustomers.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvNoCustomers.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    customerAdapter.submitList(customers)
                }
            }
        }
        
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadCustomers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        
        btnCreateCustomer.setOnClickListener {
            showNewCustomerDialog { customer ->
                onCustomerSelected(customer)
                dialog.dismiss()
            }
        }
        
        dialog.show()
    }
    
    private fun showNewCustomerDialog(onCustomerCreated: (Customer) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_new_customer, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etNewCustomerName)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.etNewCustomerPhone)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etNewCustomerEmail)
        
        AlertDialog.Builder(this)
            .setTitle("➕ Nuevo Cliente")
            .setView(dialogView)
            .setPositiveButton("Crear") { _, _ ->
                val name = etName.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "El nombre es requerido", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val customer = Customer(
                    name = name,
                    phone = etPhone.text.toString().trim().ifEmpty { null },
                    email = etEmail.text.toString().trim().ifEmpty { null }
                )
                
                lifecycleScope.launch {
                    val id = AppDatabase.getDatabase(this@POSActivity)
                        .customerDao()
                        .insertCustomer(customer)
                    
                    val newCustomer = customer.copy(id = id)
                    Toast.makeText(this@POSActivity, "Cliente creado", Toast.LENGTH_SHORT).show()
                    onCustomerCreated(newCustomer)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun processCheckout(customer: Customer?, paymentMethod: String, discountPercentage: Double = 0.0, amountPaid: Double = 0.0, changeAmount: Double = 0.0) {
        lifecycleScope.launch {
            try {
                // Validar stock antes de procesar
                for (item in cartItems) {
                    val currentProduct = viewModel.getProductById(item.product.id)
                    if (currentProduct == null || currentProduct.stock < item.quantity) {
                        Toast.makeText(
                            this@POSActivity,
                            "Stock insuficiente para ${item.product.name}",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                }
                
                // Calcular totales
                val totalAmount = cartItems.sumOf { it.subtotal }
                val totalCost = cartItems.sumOf { it.product.costPrice * it.quantity }
                
                // Aplicar descuento
                val discountAmount = totalAmount * (discountPercentage / 100.0)
                val finalAmount = totalAmount - discountAmount
                val totalProfit = finalAmount - totalCost
                
                // Determinar monto pagado y vuelto
                val paidAmount = if (amountPaid > 0) amountPaid else finalAmount
                val change = if (changeAmount > 0) changeAmount else 0.0
                
                // Crear transacción
                val transaction = Transaction(
                    totalAmount = totalAmount,
                    totalCost = totalCost,
                    totalProfit = totalProfit,
                    paymentMethod = paymentMethod,
                    itemCount = cartItems.sumOf { it.quantity },
                    discountPercentage = discountPercentage,
                    discountAmount = discountAmount,
                    finalAmount = finalAmount,
                    amountPaid = paidAmount,
                    changeAmount = change,
                    customerName = customer?.name,
                    customerId = customer?.id
                )
                
                // Crear ventas individuales y actualizar stock
                val sales = cartItems.map { item ->
                    Sale(
                        productId = item.product.id,
                        productName = item.product.name,
                        quantity = item.quantity,
                        unitCost = item.product.costPrice,
                        unitPrice = item.product.price,
                        totalCost = item.product.costPrice * item.quantity,
                        totalPrice = item.subtotal,
                        profit = item.profit,
                        paymentMethod = paymentMethod,
                        customerName = customer?.name
                    )
                }
                
                // Actualizar estadísticas del cliente
                if (customer != null) {
                    val customerDao = AppDatabase.getDatabase(this@POSActivity).customerDao()
                    customerDao.addPurchase(customer.id, finalAmount, System.currentTimeMillis())
                    
                    // Si es cuenta corriente, agregar al saldo
                    if (paymentMethod == "Cuenta Corriente") {
                        customerDao.addToBalance(customer.id, finalAmount)
                    }
                }
                
                // Guardar todo en una transacción
                viewModel.processSale(transaction, sales)
                
                // Mensaje según método de pago
                val successMessage = if (paymentMethod == "Cuenta Corriente") {
                    "✅ Venta agregada a cuenta de ${customer?.name}"
                } else {
                    "Venta realizada exitosamente"
                }
                
                Toast.makeText(
                    this@POSActivity,
                    successMessage,
                    Toast.LENGTH_SHORT
                ).show()
                
                // Mostrar diálogo con opción de compartir
                showSaleSuccessDialog(
                    total = finalAmount,
                    profit = totalProfit,
                    discount = discountAmount,
                    cartItems = cartItems.toList(),
                    paymentMethod = paymentMethod,
                    customerName = customer?.name
                )
                clearCart()
                
            } catch (e: Exception) {
                Toast.makeText(
                    this@POSActivity,
                    "Error al procesar venta: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    private fun showSaleSuccessDialog(
        total: Double,
        profit: Double,
        discount: Double = 0.0,
        cartItems: List<CartItem> = emptyList(),
        paymentMethod: String = "Efectivo",
        customerName: String? = null
    ) {
        val message = StringBuilder()
        message.append("Total Cobrado: $%.2f\n".format(total))
        if (discount > 0) {
            message.append("Descuento Aplicado: -$%.2f\n".format(discount))
        }
        message.append("Ganancia: $%.2f".format(profit))
        
        val dialog = AlertDialog.Builder(this)
            .setTitle("✅ Venta Exitosa")
            .setMessage(message.toString())
            .setPositiveButton("Aceptar", null)
        
        // Agregar botón de WhatsApp si hay items
        if (cartItems.isNotEmpty()) {
            dialog.setNeutralButton("📲 WhatsApp") { _, _ ->
                showWhatsAppOptions(total, discount, cartItems, paymentMethod, customerName)
            }
        }
        
        dialog.show()
    }
    
    private fun showWhatsAppOptions(
        total: Double,
        discount: Double,
        cartItems: List<CartItem>,
        paymentMethod: String,
        customerName: String?
    ) {
        AlertDialog.Builder(this)
            .setTitle("Compartir Ticket")
            .setMessage("¿Cómo deseas enviar el ticket?")
            .setPositiveButton("📱 Con Número") { _, _ ->
                showPhoneInputDialog(total, discount, cartItems, paymentMethod, customerName)
            }
            .setNegativeButton("👥 Elegir Contacto") { _, _ ->
                shareTicketGeneric(total, discount, cartItems, paymentMethod, customerName)
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }
    
    private fun showPhoneInputDialog(
        total: Double,
        discount: Double,
        cartItems: List<CartItem>,
        paymentMethod: String,
        customerName: String?
    ) {
        val input = TextInputEditText(this).apply {
            hint = "Ej: 3515551234"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }
        
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 20, 60, 0)
            addView(input)
        }
        
        AlertDialog.Builder(this)
            .setTitle("Número de WhatsApp")
            .setMessage("Ingresa el número sin 0 ni 15:")
            .setView(container)
            .setPositiveButton("Enviar") { _, _ ->
                val phone = input.text.toString().trim()
                if (phone.isNotEmpty()) {
                    shareTicketToWhatsApp(phone, total, discount, cartItems, paymentMethod, customerName)
                } else {
                    Toast.makeText(this, "Número inválido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun generateTicketText(
        total: Double,
        discount: Double,
        cartItems: List<CartItem>,
        paymentMethod: String,
        customerName: String?
    ): String {
        val ticket = StringBuilder()
        val date = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date())
        
        // Encabezado
        ticket.append("*NEGOCIO FRANCO*\n")
        ticket.append("================================\n")
        ticket.append("📅 Fecha: $date\n")
        if (!customerName.isNullOrEmpty()) {
            ticket.append("👤 Cliente: $customerName\n")
        }
        ticket.append("================================\n\n")
        
        // Items
        ticket.append("*PRODUCTOS:*\n")
        var subtotal = 0.0
        cartItems.forEach { item ->
            val itemTotal = item.subtotal
            subtotal += itemTotal
            ticket.append("• ${item.product.name}\n")
            ticket.append("  ${item.quantity} x $%.2f = $%.2f\n".format(item.product.price, itemTotal))
        }
        
        ticket.append("\n================================\n")
        
        // Totales
        if (discount > 0) {
            ticket.append("Subtotal: $%.2f\n".format(subtotal))
            ticket.append("Descuento: -$%.2f\n".format(discount))
        }
        ticket.append("*TOTAL: $%.2f*\n".format(total))
        ticket.append("💳 Método: $paymentMethod\n")
        ticket.append("================================\n\n")
        
        // Pie de página
        ticket.append("✨ ¡Gracias por su compra! ✨\n")
        ticket.append("Vuelva pronto 😊")
        
        return ticket.toString()
    }
    
    private fun shareTicketToWhatsApp(
        phone: String,
        total: Double,
        discount: Double,
        cartItems: List<CartItem>,
        paymentMethod: String,
        customerName: String?
    ) {
        try {
            val ticketText = generateTicketText(total, discount, cartItems, paymentMethod, customerName)
            val encodedText = android.net.Uri.encode(ticketText)
            
            // Formatear número: agregar código de país (549 para Argentina)
            val formattedPhone = "549$phone"
            val url = "https://api.whatsapp.com/send?phone=$formattedPhone&text=$encodedText"
            
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = android.net.Uri.parse(url)
            
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error al abrir WhatsApp: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    
    private fun shareTicketGeneric(
        total: Double,
        discount: Double,
        cartItems: List<CartItem>,
        paymentMethod: String,
        customerName: String?
    ) {
        try {
            val ticketText = generateTicketText(total, discount, cartItems, paymentMethod, customerName)
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, ticketText)
                putExtra(Intent.EXTRA_SUBJECT, "Ticket de Compra")
            }
            
            startActivity(Intent.createChooser(shareIntent, "Compartir ticket por..."))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error al compartir: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    
    private fun clearCart() {
        cartItems.clear()
        cartAdapter.submitList(emptyList())
        updateCartSummary()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
