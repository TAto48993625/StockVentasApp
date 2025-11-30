package com.stockventas.ui.reports

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.stockventas.R
import com.stockventas.adapters.ProductAdapter
import com.stockventas.adapters.TopProductAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.ui.products.ProductViewModelFactory
import com.stockventas.utils.CsvExporter
import kotlinx.coroutines.launch
import java.util.Calendar

class ReportActivity : AppCompatActivity() {
    
    private lateinit var database: AppDatabase
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)
        
        supportActionBar?.title = "Reportes"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        
        setupDashboard()
        setupTopProducts()
        setupLowStockProducts()
        setupExportButtons()
        
        // Si viene desde notificación, hacer scroll al reporte de stock bajo
        if (intent.getBooleanExtra("show_low_stock", false)) {
            findViewById<View>(R.id.recyclerLowStock)?.post {
                findViewById<View>(R.id.recyclerLowStock)?.requestFocus()
            }
        }
    }
    
    private fun setupExportButtons() {
        findViewById<MaterialButton>(R.id.btnExportTransactions).setOnClickListener {
            exportTransactions()
        }
        
        findViewById<MaterialButton>(R.id.btnExportSales).setOnClickListener {
            exportSales()
        }
        
        findViewById<MaterialButton>(R.id.btnExportLowStock).setOnClickListener {
            exportLowStockProducts()
        }
    }
    
    private fun exportTransactions() {
        AlertDialog.Builder(this)
            .setTitle("Exportar Transacciones")
            .setMessage("¿En qué formato deseas exportar?")
            .setPositiveButton("📄 PDF") { _, _ ->
                exportTransactionsPdf()
            }
            .setNegativeButton("📊 CSV") { _, _ ->
                exportTransactionsCsv()
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }
    
    private fun exportTransactionsPdf() {
        lifecycleScope.launch {
            try {
                val transactions = database.transactionDao().getAllTransactionsList()
                if (transactions.isEmpty()) {
                    Toast.makeText(this@ReportActivity, "No hay transacciones para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val pdfExporter = com.stockventas.utils.PdfExporter(this@ReportActivity)
                val file = pdfExporter.exportTransactions(transactions)
                
                Toast.makeText(this@ReportActivity, "PDF generado: ${transactions.size} transacciones", Toast.LENGTH_SHORT).show()
                pdfExporter.shareFile(file, "Compartir transacciones PDF")
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error al exportar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun exportTransactionsCsv() {
        lifecycleScope.launch {
            try {
                val transactions = database.transactionDao().getAllTransactionsList()
                if (transactions.isEmpty()) {
                    Toast.makeText(this@ReportActivity, "No hay transacciones para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val exporter = CsvExporter(this@ReportActivity)
                val file = exporter.exportTransactions(transactions)
                
                Toast.makeText(this@ReportActivity, "CSV generado: ${transactions.size} transacciones", Toast.LENGTH_SHORT).show()
                exporter.shareFile(file, "Compartir transacciones CSV")
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error al exportar CSV: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun exportSales() {
        AlertDialog.Builder(this)
            .setTitle("Exportar Ventas")
            .setMessage("¿En qué formato deseas exportar?")
            .setPositiveButton("📄 PDF") { _, _ ->
                exportSalesPdf()
            }
            .setNegativeButton("📊 CSV") { _, _ ->
                exportSalesCsv()
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }
    
    private fun exportSalesPdf() {
        lifecycleScope.launch {
            try {
                val sales = database.saleDao().getAllSalesList()
                if (sales.isEmpty()) {
                    Toast.makeText(this@ReportActivity, "No hay ventas para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val pdfExporter = com.stockventas.utils.PdfExporter(this@ReportActivity)
                val file = pdfExporter.exportSales(sales)
                
                Toast.makeText(this@ReportActivity, "PDF generado: ${sales.size} ventas", Toast.LENGTH_SHORT).show()
                pdfExporter.shareFile(file, "Compartir ventas PDF")
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error al exportar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun exportSalesCsv() {
        lifecycleScope.launch {
            try {
                val sales = database.saleDao().getAllSalesList()
                if (sales.isEmpty()) {
                    Toast.makeText(this@ReportActivity, "No hay ventas para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val exporter = CsvExporter(this@ReportActivity)
                val file = exporter.exportSales(sales)
                
                Toast.makeText(this@ReportActivity, "CSV generado: ${sales.size} ventas", Toast.LENGTH_SHORT).show()
                exporter.shareFile(file, "Compartir ventas CSV")
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error al exportar CSV: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun exportLowStockProducts() {
        AlertDialog.Builder(this)
            .setTitle("Exportar Stock Bajo")
            .setMessage("¿En qué formato deseas exportar?")
            .setPositiveButton("📄 PDF") { _, _ ->
                exportLowStockPdf()
            }
            .setNegativeButton("📊 CSV") { _, _ ->
                exportLowStockCsv()
            }
            .setNeutralButton("Cancelar", null)
            .show()
    }
    
    private fun exportLowStockPdf() {
        lifecycleScope.launch {
            try {
                val products = database.productDao().getLowStockProductsList()
                if (products.isEmpty()) {
                    Toast.makeText(this@ReportActivity, "No hay productos con stock bajo", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val pdfExporter = com.stockventas.utils.PdfExporter(this@ReportActivity)
                val file = pdfExporter.exportLowStockProducts(products)
                
                Toast.makeText(this@ReportActivity, "PDF generado: ${products.size} productos", Toast.LENGTH_SHORT).show()
                pdfExporter.shareFile(file, "Compartir stock bajo PDF")
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error al exportar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun exportLowStockCsv() {
        lifecycleScope.launch {
            try {
                val products = database.productDao().getLowStockProductsList()
                if (products.isEmpty()) {
                    Toast.makeText(this@ReportActivity, "No hay productos con stock bajo", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val exporter = CsvExporter(this@ReportActivity)
                val file = exporter.exportProducts(products)
                
                Toast.makeText(this@ReportActivity, "CSV generado: ${products.size} productos", Toast.LENGTH_SHORT).show()
                exporter.shareFile(file, "Compartir stock bajo CSV")
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error al exportar CSV: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun setupDashboard() {
        val tvTodaySales = findViewById<TextView>(R.id.tvTodaySales)
        val tvTodayProfit = findViewById<TextView>(R.id.tvTodayProfit)
        
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        
        lifecycleScope.launch {
            val totalSales = database.transactionDao().getTotalSales(startOfDay, endOfDay) ?: 0.0
            val totalProfit = database.transactionDao().getTotalProfit(startOfDay, endOfDay) ?: 0.0
            
            tvTodaySales.text = "$%.2f".format(totalSales)
            tvTodayProfit.text = "$%.2f".format(totalProfit)
        }
    }
    
    private fun setupTopProducts() {
        val recyclerTopProducts = findViewById<RecyclerView>(R.id.recyclerTopProducts)
        val tvNoTopProducts = findViewById<TextView>(R.id.tvNoTopProducts)
        
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        
        lifecycleScope.launch {
            val topProducts = database.saleDao().getTopSellingProducts(startOfDay, endOfDay)
            
            if (topProducts.isEmpty()) {
                tvNoTopProducts.visibility = View.VISIBLE
                recyclerTopProducts.visibility = View.GONE
            } else {
                tvNoTopProducts.visibility = View.GONE
                recyclerTopProducts.visibility = View.VISIBLE
                
                val adapter = TopProductAdapter(topProducts)
                recyclerTopProducts.layoutManager = LinearLayoutManager(this@ReportActivity)
                recyclerTopProducts.adapter = adapter
            }
        }
    }
    
    private fun setupLowStockProducts() {
        val recyclerLowStock = findViewById<RecyclerView>(R.id.recyclerLowStock)
        val tvNoLowStock = findViewById<TextView>(R.id.tvNoLowStock)
        
        val productFactory = ProductViewModelFactory(database.productDao(), this)
        val viewModel = ViewModelProvider(this, productFactory)[com.stockventas.ui.products.ProductViewModel::class.java]
        
        val adapter = ProductAdapter(
            onEdit = {},
            onDelete = {}
        )
        
        recyclerLowStock.apply {
            layoutManager = LinearLayoutManager(this@ReportActivity)
            this.adapter = adapter
        }
        
        viewModel.lowStockProducts.observe(this) { products ->
            if (products.isEmpty()) {
                tvNoLowStock.visibility = View.VISIBLE
                recyclerLowStock.visibility = View.GONE
            } else {
                tvNoLowStock.visibility = View.GONE
                recyclerLowStock.visibility = View.VISIBLE
                adapter.submitList(products)
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
