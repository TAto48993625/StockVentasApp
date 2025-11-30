package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.stockventas.R
import com.stockventas.models.Product

class ProductAdapter(
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardProduct: MaterialCardView = itemView.findViewById(R.id.cardProduct)
        private val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvProductDescription)
        private val tvCostPrice: TextView = itemView.findViewById(R.id.tvProductCostPrice)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        private val tvProfit: TextView = itemView.findViewById(R.id.tvProductProfit)
        private val tvStock: TextView = itemView.findViewById(R.id.tvProductStock)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvProductCategory)
        private val tvBarcode: TextView = itemView.findViewById(R.id.tvProductBarcode)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditProduct)
        
        fun bind(product: Product) {
            tvName.text = product.name
            
            if (!product.description.isNullOrEmpty()) {
                tvDescription.text = product.description
                tvDescription.visibility = View.VISIBLE
            } else {
                tvDescription.visibility = View.GONE
            }
            
            // Formato mejorado sin etiquetas
            tvCostPrice.text = "Costo: $%.2f".format(product.costPrice)
            tvPrice.text = "$%.2f".format(product.price)
            
            // Calcular ganancia en tiempo real si no está guardada o es 0
            val profitPercentage = if (product.profitPercentage == 0.0 && product.costPrice > 0) {
                ((product.price - product.costPrice) / product.costPrice) * 100
            } else {
                product.profitPercentage
            }
            
            tvProfit.text = "+%.1f%%".format(profitPercentage)
            tvStock.text = "Stock: ${product.stock}"
            tvCategory.text = product.category
            
            if (product.barcode != null && product.barcode.isNotEmpty()) {
                tvBarcode.text = "⊟ ${product.barcode}"
                tvBarcode.visibility = View.VISIBLE
            } else {
                tvBarcode.visibility = View.GONE
            }
            
            // Color de stock según nivel
            if (product.stock <= product.minStock) {
                tvStock.setTextColor(itemView.context.getColor(R.color.error_text))
            } else {
                tvStock.setTextColor(itemView.context.getColor(R.color.text_secondary))
            }
            
            btnEdit.setOnClickListener { onEdit(product) }
            
            // Swipe to delete implementation
            var dX = 0f
            cardProduct.setOnTouchListener { v, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        dX = v.x - event.rawX
                        true
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        val newX = event.rawX + dX
                        if (newX <= 0) {
                            v.animate()
                                .x(newX.coerceAtLeast(-300f))
                                .setDuration(0)
                                .start()
                        }
                        true
                    }
                    android.view.MotionEvent.ACTION_UP -> {
                        if (v.x < -200) {
                            // Deslizó suficiente para eliminar
                            onDelete(product)
                        }
                        // Volver a posición original
                        v.animate()
                            .x(0f)
                            .setDuration(200)
                            .start()
                        true
                    }
                    else -> false
                }
            }
        }
    }
    
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product) = oldItem == newItem
    }
}
