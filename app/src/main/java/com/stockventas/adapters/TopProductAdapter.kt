package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.database.ProductStats

class TopProductAdapter(
    private val products: List<ProductStats>
) : RecyclerView.Adapter<TopProductAdapter.TopProductViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_top_product, parent, false)
        return TopProductViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: TopProductViewHolder, position: Int) {
        holder.bind(products[position], position + 1)
    }
    
    override fun getItemCount() = products.size
    
    class TopProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRank: TextView = itemView.findViewById(R.id.tvRank)
        private val tvName: TextView = itemView.findViewById(R.id.tvTopProductName)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvTopProductQuantity)
        private val tvSales: TextView = itemView.findViewById(R.id.tvTopProductSales)
        
        fun bind(product: ProductStats, rank: Int) {
            tvRank.text = rank.toString()
            tvName.text = product.productName
            tvQuantity.text = "Vendido: ${product.totalQuantity}"
            tvSales.text = "$%.2f".format(product.totalSales)
            
            val colors = listOf(
                "#FFD700", // Gold
                "#C0C0C0", // Silver
                "#CD7F32", // Bronze
                "#FFA000", // Orange
                "#FFA000"
            )
            
            val colorIndex = if (rank <= colors.size) rank - 1 else colors.size - 1
            tvRank.backgroundTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor(colors[colorIndex])
            )
        }
    }
}
