package com.stockventas.ui.sales

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.stockventas.R
import com.stockventas.adapters.SaleAdapter
import com.stockventas.database.AppDatabase

class SaleActivity : AppCompatActivity() {
    
    private lateinit var viewModel: SaleViewModel
    private lateinit var adapter: SaleAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sale)
        
        supportActionBar?.title = "Ventas"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        val database = AppDatabase.getDatabase(this)
        val factory = SaleViewModelFactory(database.saleDao(), database.productDao())
        viewModel = ViewModelProvider(this, factory)[SaleViewModel::class.java]
        
        adapter = SaleAdapter()
        
        findViewById<RecyclerView>(R.id.recyclerSales).apply {
            layoutManager = LinearLayoutManager(this@SaleActivity)
            adapter = this@SaleActivity.adapter
        }
        
        viewModel.allSales.observe(this) { sales ->
            adapter.submitList(sales)
        }
        
        findViewById<FloatingActionButton>(R.id.fabNewSale).setOnClickListener {
            val dialog = NewSaleDialogFragment()
            dialog.show(supportFragmentManager, "NewSaleDialog")
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
