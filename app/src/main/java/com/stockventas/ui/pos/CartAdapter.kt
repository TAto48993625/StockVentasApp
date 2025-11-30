package com.stockventas.ui.pos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.CartItem

class CartAdapter(
    private val onQuantityChanged: (position: Int, newQuantity: Int) -> Unit,
    private val onRemoveItem: (position: Int) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(CartItemDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }
    
    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvProductName: TextView = itemView.findViewById(R.id.tvCartProductName)
        private val tvProductDescription: TextView = itemView.findViewById(R.id.tvCartProductDescription)
        private val tvProductPrice: TextView = itemView.findViewById(R.id.tvCartProductPrice)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvCartQuantity)
        private val tvSubtotal: TextView = itemView.findViewById(R.id.tvCartSubtotal)
        private val tvProfit: TextView = itemView.findViewById(R.id.tvCartProfit)
        private val btnDecrease: ImageButton = itemView.findViewById(R.id.btnDecreaseQuantity)
        private val btnIncrease: ImageButton = itemView.findViewById(R.id.btnIncreaseQuantity)
        private val btnRemove: ImageButton = itemView.findViewById(R.id.btnRemoveItem)
        
        fun bind(cartItem: CartItem, position: Int) {
            tvProductName.text = cartItem.product.name
            
            if (!cartItem.product.description.isNullOrEmpty()) {
                tvProductDescription.text = cartItem.product.description
                tvProductDescription.visibility = View.VISIBLE
            } else {
                tvProductDescription.visibility = View.GONE
            }
            
            tvProductPrice.text = "$%.2f c/u".format(cartItem.product.price)
            tvQuantity.text = cartItem.quantity.toString()
            tvSubtotal.text = "$%.2f".format(cartItem.subtotal)
            tvProfit.text = "Ganancia: $%.2f".format(cartItem.profit)
            
            btnDecrease.setOnClickListener {
                onQuantityChanged(position, cartItem.quantity - 1)
            }
            
            btnIncrease.setOnClickListener {
                if (cartItem.quantity < cartItem.product.stock) {
                    onQuantityChanged(position, cartItem.quantity + 1)
                }
            }
            
            btnRemove.setOnClickListener {
                onRemoveItem(position)
            }
        }
    }
}

class CartItemDiffCallback : DiffUtil.ItemCallback<CartItem>() {
    override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
        return oldItem.product.id == newItem.product.id
    }
    
    override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
        return oldItem == newItem
    }
}
