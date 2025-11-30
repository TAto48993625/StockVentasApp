package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.Product

class FavoriteProductAdapter(
    private val onProductClick: (Product) -> Unit
) : ListAdapter<Product, FavoriteProductAdapter.ProductViewHolder>(ProductDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_product, parent, false)
        return ProductViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvFavoriteProductName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvFavoriteProductDescription)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvFavoriteProductPrice)
        private val tvStock: TextView = itemView.findViewById(R.id.tvFavoriteProductStock)
        
        fun bind(product: Product) {
            tvName.text = product.name
            
            if (!product.description.isNullOrEmpty()) {
                tvDescription.text = product.description
                tvDescription.visibility = View.VISIBLE
            } else {
                tvDescription.visibility = View.GONE
            }
            
            tvPrice.text = "$%.2f".format(product.price)
            tvStock.text = "Stock: ${product.stock}"
            
            if (product.stock <= 0) {
                tvStock.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                itemView.alpha = 0.5f
            } else {
                tvStock.setTextColor(itemView.context.getColor(android.R.color.darker_gray))
                itemView.alpha = 1.0f
            }
            
            itemView.setOnClickListener {
                if (product.stock > 0) {
                    onProductClick(product)
                }
            }
        }
    }
    
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product) = oldItem == newItem
    }
}
