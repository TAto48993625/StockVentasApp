package com.stockventas.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.models.MovementType
import com.stockventas.ui.analytics.AnalyticsActivity
import com.stockventas.ui.backup.BackupActivity
import com.stockventas.ui.cashregister.CashRegisterActivity
import com.stockventas.ui.pos.POSActivity
import com.stockventas.ui.products.ProductActivity
import com.stockventas.ui.reports.ReportActivity
import com.stockventas.ui.returns.ReturnActivity
import com.stockventas.ui.sales.SaleActivity
import com.stockventas.ui.stockentry.StockEntryActivity
import com.stockventas.ui.suppliers.SupplierActivity
import kotlinx.coroutines.launch
import java.util.*

class HomeFragment : Fragment() {
    
    private lateinit var database: AppDatabase
    
    // Widgets
    private var tvPOSSales: TextView? = null
    private var tvPOSCount: TextView? = null
    private var tvProductsCount: TextView? = null
    private var tvProductsStock: TextView? = null
    private var tvCashStatus: TextView? = null
    
    // Cards
    private var cardLowStock: MaterialCardView? = null
    private var textLowStockMessage: TextView? = null
    private var btnViewLowStock: View? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        database = AppDatabase.getDatabase(requireContext())
        
        // Vincular vistas
        bindViews(view)
        
        // Configurar listeners
        setupClickListeners(view)
        
        // Cargar datos
        loadDashboardData()
    }
    
    private fun bindViews(view: View) {
        tvPOSSales = view.findViewById(R.id.tvPOSSales)
        tvPOSCount = view.findViewById(R.id.tvPOSCount)
        tvProductsCount = view.findViewById(R.id.tvProductsCount)
        tvProductsStock = view.findViewById(R.id.tvProductsStock)
        tvCashStatus = view.findViewById(R.id.tvCashStatus)
        
        cardLowStock = view.findViewById(R.id.cardLowStock)
        textLowStockMessage = view.findViewById(R.id.textLowStockMessage)
        btnViewLowStock = view.findViewById(R.id.btnViewLowStock)
    }
    
    private fun setupClickListeners(view: View) {
        // POS
        view.findViewById<MaterialCardView>(R.id.cardPOS)?.setOnClickListener {
            startActivity(Intent(requireContext(), POSActivity::class.java))
        }
        
        // Productos
        view.findViewById<MaterialCardView>(R.id.cardProducts)?.setOnClickListener {
            startActivity(Intent(requireContext(), ProductActivity::class.java))
        }
        
        // Clientes
        view.findViewById<MaterialCardView>(R.id.cardCustomers)?.setOnClickListener {
            // TODO: Implementar CustomerActivity
        }
        
        // Proveedores
        view.findViewById<MaterialCardView>(R.id.cardSuppliers)?.setOnClickListener {
            startActivity(Intent(requireContext(), SupplierActivity::class.java))
        }
        
        // Ingreso Stock
        view.findViewById<MaterialCardView>(R.id.cardStockEntry)?.setOnClickListener {
            startActivity(Intent(requireContext(), StockEntryActivity::class.java))
        }
        
        // Ventas
        view.findViewById<MaterialCardView>(R.id.cardSales)?.setOnClickListener {
            startActivity(Intent(requireContext(), SaleActivity::class.java))
        }
        
        // Caja
        view.findViewById<MaterialCardView>(R.id.cardCashRegister)?.setOnClickListener {
            startActivity(Intent(requireContext(), CashRegisterActivity::class.java))
        }
        
        // Analytics
        view.findViewById<MaterialCardView>(R.id.cardAnalytics)?.setOnClickListener {
            startActivity(Intent(requireContext(), AnalyticsActivity::class.java))
        }
        
        // Reportes
        view.findViewById<MaterialCardView>(R.id.cardReports)?.setOnClickListener {
            startActivity(Intent(requireContext(), ReportActivity::class.java))
        }
        
        // Devoluciones
        view.findViewById<MaterialCardView>(R.id.cardReturns)?.setOnClickListener {
            startActivity(Intent(requireContext(), ReturnActivity::class.java))
        }
        
        // Backups
        view.findViewById<MaterialCardView>(R.id.cardBackup)?.setOnClickListener {
            startActivity(Intent(requireContext(), BackupActivity::class.java))
        }
        
        // Ver stock bajo
        btnViewLowStock?.setOnClickListener {
            val intent = Intent(requireContext(), ProductActivity::class.java)
            intent.putExtra("filter", "low_stock")
            startActivity(intent)
        }
    }
    
    private fun loadDashboardData() {
        loadTodaySales()
        loadProductsCount()
        loadCashRegisterStatus()
        checkLowStock()
    }
    
    private fun loadTodaySales() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startOfDay = calendar.timeInMillis
            
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val endOfDay = calendar.timeInMillis
            
            database.saleDao().getSalesByDateRange(startOfDay, endOfDay).observe(viewLifecycleOwner) { sales ->
                val totalSales = sales.sumOf { it.totalPrice }
                val count = sales.size
                
                tvPOSSales?.text = "Hoy: $${String.format("%,.0f", totalSales)}"
                tvPOSCount?.text = "$count ventas"
            }
        }
    }
    
    private fun loadProductsCount() {
        lifecycleScope.launch {
            val count = database.productDao().getProductCount()
            tvProductsCount?.text = "$count productos"
            
            database.productDao().getLowStockProducts().observe(viewLifecycleOwner) { lowStock ->
                val lowCount = lowStock.size
                if (lowCount > 0) {
                    tvProductsStock?.text = "$lowCount con stock bajo"
                    tvProductsStock?.visibility = View.VISIBLE
                } else {
                    tvProductsStock?.visibility = View.GONE
                }
            }
        }
    }
    
    private fun loadCashRegisterStatus() {
        lifecycleScope.launch {
            val openRegister = database.cashRegisterDao().getOpenCashRegister()
            
            if (openRegister != null) {
                val totalIn = database.cashMovementDao().getTotalByType(openRegister.id, MovementType.ENTRADA) ?: 0.0
                val totalOut = database.cashMovementDao().getTotalByType(openRegister.id, MovementType.SALIDA) ?: 0.0
                val balance = openRegister.openingAmount + totalIn - totalOut
                
                tvCashStatus?.text = "Abierta: $${String.format("%,.0f", balance)}"
                tvCashStatus?.setTextColor(resources.getColor(R.color.success, null))
            } else {
                tvCashStatus?.text = "Cerrada"
                tvCashStatus?.setTextColor(resources.getColor(R.color.text_secondary, null))
            }
        }
    }
    
    private fun checkLowStock() {
        lifecycleScope.launch {
            database.productDao().getLowStockProducts().observe(viewLifecycleOwner) { products ->
                if (products.isNotEmpty()) {
                    cardLowStock?.visibility = View.VISIBLE
                    textLowStockMessage?.text = "${products.size} productos necesitan reposición"
                } else {
                    cardLowStock?.visibility = View.GONE
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refrescar datos cuando volvemos al fragment
        loadDashboardData()
    }
}
