package com.stockventas.ui.returns

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.stockventas.R
import com.stockventas.models.Return
import com.stockventas.models.ReturnReason
import java.text.SimpleDateFormat
import java.util.*

class ReturnAdapter(
    private val onItemClick: (Return) -> Unit
) : ListAdapter<Return, ReturnAdapter.ViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_return, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }
    
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardReturn: MaterialCardView = itemView.findViewById(R.id.cardReturn)
        private val tvReturnId: TextView = itemView.findViewById(R.id.tvReturnId)
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        private val tvReturnAmount: TextView = itemView.findViewById(R.id.tvReturnAmount)
        private val tvReason: TextView = itemView.findViewById(R.id.tvReason)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        
        fun bind(returnItem: Return, onItemClick: (Return) -> Unit) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            
            tvReturnId.text = "Devolución #${returnItem.id}"
            tvProductName.text = "📦 ${returnItem.productName}"
            tvQuantity.text = "Cantidad: ${returnItem.quantity}"
            tvReturnAmount.text = "💰 $${String.format("%.2f", returnItem.returnAmount)}"
            tvReason.text = "⚠️ ${ReturnReason.valueOf(returnItem.reason).displayName}"
            tvDate.text = "📅 ${dateFormat.format(Date(returnItem.date))}"
            tvStatus.text = returnItem.status
            
            when (returnItem.status) {
                "APROBADA" -> {
                    tvStatus.setTextColor(itemView.context.getColor(R.color.success_text))
                    cardReturn.setCardBackgroundColor(itemView.context.getColor(android.R.color.white))
                }
                "PENDIENTE" -> {
                    tvStatus.setTextColor(itemView.context.getColor(R.color.warning_text))
                    cardReturn.setCardBackgroundColor(itemView.context.getColor(android.R.color.white))
                }
                "RECHAZADA" -> {
                    tvStatus.setTextColor(itemView.context.getColor(R.color.error_text))
                    cardReturn.setCardBackgroundColor(itemView.context.getColor(android.R.color.white))
                }
            }
            
            cardReturn.setOnClickListener {
                onItemClick(returnItem)
            }
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<Return>() {
        override fun areItemsTheSame(oldItem: Return, newItem: Return): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Return, newItem: Return): Boolean {
            return oldItem == newItem
        }
    }
}
