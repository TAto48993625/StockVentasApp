package com.stockventas.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.stockventas.R
import com.stockventas.ui.products.ProductActivity
import com.stockventas.ui.stockentry.StockEntryActivity
import com.stockventas.ui.suppliers.SupplierActivity

class InventoryFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inventory, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners(view)
    }
    
    private fun setupClickListeners(view: View) {
        view.findViewById<MaterialCardView>(R.id.cardInventoryProducts)?.setOnClickListener {
            startActivity(Intent(requireContext(), ProductActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardInventoryStockEntry)?.setOnClickListener {
            startActivity(Intent(requireContext(), StockEntryActivity::class.java))
        }
        
        view.findViewById<MaterialCardView>(R.id.cardInventorySuppliers)?.setOnClickListener {
            startActivity(Intent(requireContext(), SupplierActivity::class.java))
        }
    }
}
