package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.stockventas.R
import com.stockventas.models.Product

class SearchProductAdapter(
    private val onProductClick: (Product, Int) -> Unit,
    private val onToggleFavorite: (Product) -> Unit
) : ListAdapter<Product, SearchProductAdapter.ProductViewHolder>(ProductDiffCallback()) {
    
    private val quantities = mutableMapOf<Long, Int>()
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_product, parent, false)
        return ProductViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvSearchProductName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvSearchProductDescription)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvSearchProductCategory)
        private val tvStock: TextView = itemView.findViewById(R.id.tvSearchProductStock)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvSearchProductPrice)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        private val btnDecrease: ImageButton = itemView.findViewById(R.id.btnDecreaseQuantity)
        private val btnIncrease: ImageButton = itemView.findViewById(R.id.btnIncreaseQuantity)
        private val btnAddToCart: MaterialButton = itemView.findViewById(R.id.btnAddToCart)
        private val btnToggleFavorite: ImageButton = itemView.findViewById(R.id.btnToggleFavorite)
        
        fun bind(product: Product) {
            tvName.text = product.name
            
            if (!product.description.isNullOrEmpty()) {
                tvDescription.text = product.description
                tvDescription.visibility = View.VISIBLE
            } else {
                tvDescription.visibility = View.GONE
            }
            
            tvCategory.text = product.category
            tvStock.text = "Stock: ${product.stock}"
            tvPrice.text = "$%.2f".format(product.price)
            
            val currentQuantity = quantities[product.id] ?: 1
            tvQuantity.text = currentQuantity.toString()
            
            btnToggleFavorite.setImageResource(
                if (product.isFavorite) android.R.drawable.btn_star_big_on 
                else android.R.drawable.btn_star_big_off
            )
            
            btnToggleFavorite.setOnClickListener {
                onToggleFavorite(product)
            }
            
            if (product.stock <= 0) {
                tvStock.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                btnAddToCart.isEnabled = false
                btnIncrease.isEnabled = false
                btnDecrease.isEnabled = false
                itemView.alpha = 0.5f
            } else if (product.stock <= product.minStock) {
                tvStock.setTextColor(itemView.context.getColor(android.R.color.holo_orange_dark))
                btnAddToCart.isEnabled = true
                itemView.alpha = 1.0f
            } else {
                tvStock.setTextColor(itemView.context.getColor(android.R.color.black))
                btnAddToCart.isEnabled = true
                itemView.alpha = 1.0f
            }
            
            btnDecrease.setOnClickListener {
                val qty = quantities[product.id] ?: 1
                if (qty > 1) {
                    quantities[product.id] = qty - 1
                    tvQuantity.text = (qty - 1).toString()
                }
            }
            
            btnIncrease.setOnClickListener {
                val qty = quantities[product.id] ?: 1
                if (qty < product.stock) {
                    quantities[product.id] = qty + 1
                    tvQuantity.text = (qty + 1).toString()
                }
            }
            
            btnAddToCart.setOnClickListener {
                val qty = quantities[product.id] ?: 1
                onProductClick(product, qty)
                quantities[product.id] = 1
                tvQuantity.text = "1"
            }
        }
    }
    
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product) = oldItem == newItem
    }
}
