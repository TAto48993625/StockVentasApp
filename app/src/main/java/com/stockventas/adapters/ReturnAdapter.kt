package com.stockventas.adapters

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
) : ListAdapter<Return, ReturnAdapter.ReturnViewHolder>(ReturnDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReturnViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_return, parent, false)
        return ReturnViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReturnViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReturnViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardReturn: MaterialCardView = itemView.findViewById(R.id.cardReturn)
        private val tvReturnId: TextView = itemView.findViewById(R.id.tvReturnId)
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        private val tvReturnAmount: TextView = itemView.findViewById(R.id.tvReturnAmount)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvReason: TextView = itemView.findViewById(R.id.tvReason)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(returnItem: Return) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            
            tvReturnId.text = "Devolución #${returnItem.id}"
            tvProductName.text = "📦 ${returnItem.productName}"
            tvQuantity.text = "Cantidad: ${returnItem.quantity}"
            tvReturnAmount.text = "💰 $${String.format("%.2f", returnItem.returnAmount)}"
            tvDate.text = "📅 ${dateFormat.format(Date(returnItem.date))}"
            tvReason.text = "⚠️ ${ReturnReason.valueOf(returnItem.reason).displayName}"
            tvStatus.text = when (returnItem.status) {
                "APROBADA" -> "✅ APROBADA"
                "PENDIENTE" -> "⏳ PENDIENTE"
                "RECHAZADA" -> "❌ RECHAZADA"
                else -> returnItem.status
            }
            
            val statusColor = when (returnItem.status) {
                "APROBADA" -> android.R.color.holo_green_dark
                "PENDIENTE" -> android.R.color.holo_orange_dark
                "RECHAZADA" -> android.R.color.holo_red_dark
                else -> android.R.color.darker_gray
            }
            tvStatus.setTextColor(itemView.context.getColor(statusColor))
            
            cardReturn.setOnClickListener {
                onItemClick(returnItem)
            }
        }
    }

    private class ReturnDiffCallback : DiffUtil.ItemCallback<Return>() {
        override fun areItemsTheSame(oldItem: Return, newItem: Return): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Return, newItem: Return): Boolean {
            return oldItem == newItem
        }
    }
}
