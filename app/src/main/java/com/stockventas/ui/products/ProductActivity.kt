package com.stockventas.ui.products

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.stockventas.R
import com.stockventas.adapters.ProductAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.Product
import com.stockventas.utils.CsvExporter
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class ProductActivity : AppCompatActivity() {
    
    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter
    private lateinit var database: AppDatabase
    private lateinit var searchView: SearchView
    private var allProducts = listOf<Product>()
    
    private lateinit var tvInventoryCost: TextView
    private lateinit var tvInventorySale: TextView
    private lateinit var tvInventoryProfit: TextView
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "AR"))
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product)
        
        supportActionBar?.title = "Productos"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        val factory = ProductViewModelFactory(database.productDao(), this)
        viewModel = ViewModelProvider(this, factory)[ProductViewModel::class.java]
        
        // Inicializar vistas de inventario
        tvInventoryCost = findViewById(R.id.tvInventoryCost)
        tvInventorySale = findViewById(R.id.tvInventorySale)
        tvInventoryProfit = findViewById(R.id.tvInventoryProfit)
        
        // Recalcular ganancias de productos antiguos
        recalculateProductProfits()
        
        adapter = ProductAdapter(
            onEdit = { product -> showProductDialog(product) },
            onDelete = { product -> deleteProduct(product) }
        )
        
        findViewById<RecyclerView>(R.id.recyclerProducts).apply {
            layoutManager = LinearLayoutManager(this@ProductActivity)
            adapter = this@ProductActivity.adapter
        }
        
        viewModel.allProducts.observe(this) { products ->
            allProducts = products
            adapter.submitList(products)
            updateInventoryValues(products)
        }
        
        // Configurar el buscador
        searchView = findViewById(R.id.searchProducts)
        setupSearchView()
        
        findViewById<FloatingActionButton>(R.id.fabAddProduct).setOnClickListener {
            showProductDialog(null)
        }
        
        findViewById<FloatingActionButton>(R.id.fabExportProducts).setOnClickListener {
            exportProducts()
        }
    }
    
    private fun recalculateProductProfits() {
        lifecycleScope.launch {
            try {
                val updatedCount = com.stockventas.utils.ProductProfitUpdater.recalculateAllProductProfits(database)
                if (updatedCount > 0) {
                    runOnUiThread {
                        Toast.makeText(
                            this@ProductActivity,
                            "✅ $updatedCount producto(s) actualizado(s)",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterProducts(query)
                return true
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                filterProducts(newText)
                return true
            }
        })
    }
    
    private fun filterProducts(query: String?) {
        val filteredList = if (query.isNullOrBlank()) {
            allProducts
        } else {
            allProducts.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                product.description.contains(query, ignoreCase = true) ||
                product.barcode?.contains(query, ignoreCase = true) == true ||
                product.category.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filteredList)
        updateInventoryValues(filteredList)
    }
    
    private fun updateInventoryValues(products: List<Product>) {
        var totalCost = 0.0
        var totalSale = 0.0
        
        products.forEach { product ->
            val costValue = product.costPrice * product.stock
            val saleValue = product.price * product.stock
            
            totalCost += costValue
            totalSale += saleValue
        }
        
        val profit = totalSale - totalCost
        
        tvInventoryCost.text = currencyFormat.format(totalCost)
        tvInventorySale.text = currencyFormat.format(totalSale)
        tvInventoryProfit.text = "Ganancia Potencial: ${currencyFormat.format(profit)}"
    }
    
    private fun exportProducts() {
        AlertDialog.Builder(this)
            .setTitle("Exportar Productos")
            .setMessage("¿En qué formato deseas exportar?")
            .setPositiveButton("📄 PDF") { _, _ ->
                exportProductsPdf()
            }
            .setNegativeButton("📊 CSV") { _, _ ->
                exportProductsCsv()
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }
    
    private fun exportProductsPdf() {
        lifecycleScope.launch {
            try {
                val products = database.productDao().getAllProductsList()
                if (products.isEmpty()) {
                    Toast.makeText(this@ProductActivity, "No hay productos para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val pdfExporter = com.stockventas.utils.PdfExporter(this@ProductActivity)
                val file = pdfExporter.exportProducts(products)
                
                Toast.makeText(this@ProductActivity, "PDF generado: ${products.size} productos", Toast.LENGTH_SHORT).show()
                pdfExporter.shareFile(file, "Compartir productos PDF")
            } catch (e: Exception) {
                Toast.makeText(this@ProductActivity, "Error al exportar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun exportProductsCsv() {
        lifecycleScope.launch {
            try {
                val products = database.productDao().getAllProductsList()
                if (products.isEmpty()) {
                    Toast.makeText(this@ProductActivity, "No hay productos para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val exporter = CsvExporter(this@ProductActivity)
                val file = exporter.exportProducts(products)
                
                Toast.makeText(this@ProductActivity, "CSV generado: ${products.size} productos", Toast.LENGTH_SHORT).show()
                exporter.shareFile(file, "Compartir productos CSV")
            } catch (e: Exception) {
                Toast.makeText(this@ProductActivity, "Error al exportar CSV: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showProductDialog(product: com.stockventas.models.Product?) {
        val dialog = ProductDialogFragment.newInstance(product)
        dialog.show(supportFragmentManager, "ProductDialog")
    }
    
    private fun deleteProduct(product: com.stockventas.models.Product) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Producto")
            .setMessage("¿Estás seguro de eliminar ${product.name}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.delete(product)
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
