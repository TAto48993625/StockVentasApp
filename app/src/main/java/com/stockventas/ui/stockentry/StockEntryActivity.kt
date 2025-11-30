package com.stockventas.ui.stockentry

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import android.widget.Toast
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
import com.stockventas.adapters.ProductSearchAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.Product
import com.stockventas.ui.barcode.BarcodeScannerActivity
import com.stockventas.ui.products.ProductViewModel
import com.stockventas.ui.products.ProductViewModelFactory
import kotlinx.coroutines.launch

class StockEntryActivity : AppCompatActivity() {

    private lateinit var viewModel: ProductViewModel
    private lateinit var searchAdapter: ProductSearchAdapter
    
    private lateinit var etSearchProduct: TextInputEditText
    private lateinit var btnScanBarcode: MaterialButton
    private lateinit var recyclerSearchResults: RecyclerView
    private lateinit var tvNoResults: TextView
    private lateinit var cardEntryForm: MaterialCardView
    
    private lateinit var tvSelectedProduct: TextView
    private lateinit var tvCurrentStock: TextView
    private lateinit var etQuantity: TextInputEditText
    private lateinit var etCostPrice: TextInputEditText
    private lateinit var etSalePrice: TextInputEditText
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnConfirm: MaterialButton
    
    private var selectedProduct: Product? = null
    private var allProducts = listOf<Product>()

    private val barcodeScannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE_RESULT)
            barcode?.let { code ->
                searchProductByBarcode(code)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock_entry)

        supportActionBar?.title = "Ingreso de Productos"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val database = AppDatabase.getDatabase(this)
        val factory = ProductViewModelFactory(database.productDao(), this)
        viewModel = ViewModelProvider(this, factory)[ProductViewModel::class.java]

        initViews()
        setupRecyclerView()
        setupListeners()
        loadProducts()
    }

    private fun initViews() {
        etSearchProduct = findViewById(R.id.etSearchProduct)
        btnScanBarcode = findViewById(R.id.btnScanBarcode)
        recyclerSearchResults = findViewById(R.id.recyclerSearchResults)
        tvNoResults = findViewById(R.id.tvNoResults)
        cardEntryForm = findViewById(R.id.cardEntryForm)
        
        tvSelectedProduct = findViewById(R.id.tvSelectedProduct)
        tvCurrentStock = findViewById(R.id.tvCurrentStock)
        etQuantity = findViewById(R.id.etQuantity)
        etCostPrice = findViewById(R.id.etCostPrice)
        etSalePrice = findViewById(R.id.etSalePrice)
        btnCancel = findViewById(R.id.btnCancel)
        btnConfirm = findViewById(R.id.btnConfirm)
    }

    private fun setupRecyclerView() {
        searchAdapter = ProductSearchAdapter { product ->
            selectProduct(product)
        }
        recyclerSearchResults.layoutManager = LinearLayoutManager(this)
        recyclerSearchResults.adapter = searchAdapter
    }

    private fun setupListeners() {
        etSearchProduct.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterProducts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnScanBarcode.setOnClickListener {
            val intent = Intent(this, BarcodeScannerActivity::class.java)
            barcodeScannerLauncher.launch(intent)
        }

        btnCancel.setOnClickListener {
            clearForm()
        }

        btnConfirm.setOnClickListener {
            processStockEntry()
        }
    }

    private fun loadProducts() {
        viewModel.allProducts.observe(this) { products ->
            allProducts = products
        }
    }

    private fun filterProducts(query: String) {
        if (query.isEmpty()) {
            recyclerSearchResults.visibility = View.GONE
            tvNoResults.visibility = View.VISIBLE
            tvNoResults.text = "🔍\n\nBusca un producto para agregar stock"
            return
        }

        val filtered = allProducts.filter { product ->
            product.name.contains(query, ignoreCase = true) ||
            product.category.contains(query, ignoreCase = true) ||
            product.barcode?.contains(query, ignoreCase = true) == true
        }

        if (filtered.isEmpty()) {
            recyclerSearchResults.visibility = View.GONE
            tvNoResults.visibility = View.VISIBLE
            tvNoResults.text = "❌\n\nNo se encontraron productos"
        } else {
            recyclerSearchResults.visibility = View.VISIBLE
            tvNoResults.visibility = View.GONE
            searchAdapter.submitList(filtered)
        }
    }

    private fun searchProductByBarcode(barcode: String) {
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@StockEntryActivity)
            val product = database.productDao().getProductByBarcode(barcode)

            if (product != null) {
                etSearchProduct.setText(product.name)
                selectProduct(product)
                Toast.makeText(
                    this@StockEntryActivity,
                    "Producto encontrado: ${product.name}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this@StockEntryActivity,
                    "Producto no encontrado: $barcode",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun selectProduct(product: Product) {
        selectedProduct = product
        
        tvSelectedProduct.text = product.name
        tvCurrentStock.text = "Stock actual: ${product.stock}"
        
        etCostPrice.setText(String.format("%.2f", product.costPrice))
        etSalePrice.setText(String.format("%.2f", product.price))
        
        cardEntryForm.visibility = View.VISIBLE
        recyclerSearchResults.visibility = View.GONE
        tvNoResults.visibility = View.GONE
        
        etQuantity.requestFocus()
    }

    private fun clearForm() {
        selectedProduct = null
        cardEntryForm.visibility = View.GONE
        etSearchProduct.setText("")
        etQuantity.setText("1")
        etCostPrice.setText("")
        etSalePrice.setText("")
        
        recyclerSearchResults.visibility = View.GONE
        tvNoResults.visibility = View.VISIBLE
        tvNoResults.text = "🔍\n\nBusca un producto para agregar stock"
    }

    private fun processStockEntry() {
        val product = selectedProduct
        if (product == null) {
            Toast.makeText(this, "No hay producto seleccionado", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
        if (quantity <= 0) {
            Toast.makeText(this, "Cantidad inválida", Toast.LENGTH_SHORT).show()
            return
        }

        val costPrice = etCostPrice.text.toString().toDoubleOrNull() ?: product.costPrice
        val salePrice = etSalePrice.text.toString().toDoubleOrNull() ?: product.price

        AlertDialog.Builder(this)
            .setTitle("Confirmar Ingreso")
            .setMessage(
                "Producto: ${product.name}\n" +
                "Cantidad a agregar: +$quantity\n" +
                "Stock actual: ${product.stock}\n" +
                "Nuevo stock: ${product.stock + quantity}\n\n" +
                "Precio costo: $${String.format("%.2f", costPrice)}\n" +
                "Precio venta: $${String.format("%.2f", salePrice)}"
            )
            .setPositiveButton("Confirmar") { _, _ ->
                confirmStockEntry(product, quantity, costPrice, salePrice)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmStockEntry(product: Product, quantity: Int, costPrice: Double, salePrice: Double) {
        lifecycleScope.launch {
            try {
                val database = AppDatabase.getDatabase(this@StockEntryActivity)
                
                database.productDao().increaseStock(product.id, quantity)
                
                if (costPrice != product.costPrice || salePrice != product.price) {
                    val profitPercentage = if (costPrice > 0) {
                        ((salePrice - costPrice) / costPrice) * 100
                    } else {
                        0.0
                    }
                    
                    database.productDao().updateProductPrices(
                        product.id,
                        costPrice,
                        salePrice,
                        profitPercentage
                    )
                }
                
                Toast.makeText(
                    this@StockEntryActivity,
                    "✅ Stock actualizado: ${product.name}",
                    Toast.LENGTH_SHORT
                ).show()
                
                clearForm()
                
            } catch (e: Exception) {
                Toast.makeText(
                    this@StockEntryActivity,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
