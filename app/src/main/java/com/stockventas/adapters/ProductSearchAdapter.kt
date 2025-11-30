package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.stockventas.R
import com.stockventas.models.Product

class ProductSearchAdapter(
    private val onProductSelected: (Product) -> Unit
) : ListAdapter<Product, ProductSearchAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_search, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvProductDescription: TextView = itemView.findViewById(R.id.tvProductDescription)
        private val tvProductInfo: TextView = itemView.findViewById(R.id.tvProductInfo)
        private val tvProductBarcode: TextView = itemView.findViewById(R.id.tvProductBarcode)
        private val btnSelectProduct: MaterialButton = itemView.findViewById(R.id.btnSelectProduct)

        fun bind(product: Product) {
            tvProductName.text = product.name
            
            if (!product.description.isNullOrEmpty()) {
                tvProductDescription.text = product.description
                tvProductDescription.visibility = View.VISIBLE
            } else {
                tvProductDescription.visibility = View.GONE
            }
            
            tvProductInfo.text = "Stock: ${product.stock} | $${String.format("%.2f", product.price)}"
            
            if (product.barcode != null) {
                tvProductBarcode.text = "Código: ${product.barcode}"
                tvProductBarcode.visibility = View.VISIBLE
            } else {
                tvProductBarcode.visibility = View.GONE
            }

            btnSelectProduct.setOnClickListener {
                onProductSelected(product)
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}
