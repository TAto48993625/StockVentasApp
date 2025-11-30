package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.Customer
import java.text.SimpleDateFormat
import java.util.*

class CustomerAdapter(
    private val onCustomerClick: (Customer) -> Unit
) : ListAdapter<Customer, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer, parent, false)
        return CustomerViewHolder(view, onCustomerClick)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CustomerViewHolder(
        itemView: View,
        private val onCustomerClick: (Customer) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvCustomerName: TextView = itemView.findViewById(R.id.tvCustomerName)
        private val tvCustomerPhone: TextView = itemView.findViewById(R.id.tvCustomerPhone)
        private val tvCustomerStats: TextView = itemView.findViewById(R.id.tvCustomerStats)

        fun bind(customer: Customer) {
            tvCustomerName.text = customer.name
            
            if (!customer.phone.isNullOrEmpty()) {
                tvCustomerPhone.visibility = View.VISIBLE
                tvCustomerPhone.text = "📱 ${customer.phone}"
            } else {
                tvCustomerPhone.visibility = View.GONE
            }
            
            val stats = "${customer.purchaseCount} compras - $%.2f".format(customer.totalPurchases)
            tvCustomerStats.text = stats
            
            itemView.setOnClickListener {
                onCustomerClick(customer)
            }
        }
    }

    class CustomerDiffCallback : DiffUtil.ItemCallback<Customer>() {
        override fun areItemsTheSame(oldItem: Customer, newItem: Customer): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Customer, newItem: Customer): Boolean {
            return oldItem == newItem
        }
    }
}
