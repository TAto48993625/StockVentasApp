package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.Sale
import java.text.SimpleDateFormat
import java.util.*

class SaleAdapter : ListAdapter<Sale, SaleAdapter.SaleViewHolder>(SaleDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaleViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sale, parent, false)
        return SaleViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: SaleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class SaleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvProductName: TextView = itemView.findViewById(R.id.tvSaleProductName)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvSaleQuantity)
        private val tvTotal: TextView = itemView.findViewById(R.id.tvSaleTotal)
        private val tvProfit: TextView = itemView.findViewById(R.id.tvSaleProfit)
        private val tvPaymentMethod: TextView = itemView.findViewById(R.id.tvSalePaymentMethod)
        private val tvDate: TextView = itemView.findViewById(R.id.tvSaleDate)
        private val tvCustomer: TextView = itemView.findViewById(R.id.tvSaleCustomer)
        
        fun bind(sale: Sale) {
            tvProductName.text = sale.productName
            tvQuantity.text = "Cantidad: ${sale.quantity}"
            tvTotal.text = "$%.2f".format(sale.totalPrice)
            tvProfit.text = "Ganancia: $%.2f".format(sale.profit)
            tvPaymentMethod.text = "Método: ${sale.paymentMethod}"
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            tvDate.text = dateFormat.format(Date(sale.date))
            
            if (sale.customerName != null) {
                tvCustomer.text = "Cliente: ${sale.customerName}"
                tvCustomer.visibility = View.VISIBLE
            } else {
                tvCustomer.visibility = View.GONE
            }
        }
    }
    
    class SaleDiffCallback : DiffUtil.ItemCallback<Sale>() {
        override fun areItemsTheSame(oldItem: Sale, newItem: Sale) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Sale, newItem: Sale) = oldItem == newItem
    }
}
