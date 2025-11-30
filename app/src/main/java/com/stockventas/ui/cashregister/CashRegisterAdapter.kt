package com.stockventas.ui.cashregister

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.stockventas.R
import com.stockventas.models.CashRegister
import java.text.SimpleDateFormat
import java.util.*

class CashRegisterAdapter(
    private val onItemClick: (CashRegister) -> Unit
) : ListAdapter<CashRegister, CashRegisterAdapter.ViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cash_register, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }
    
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardCash: MaterialCardView = itemView.findViewById(R.id.cardCash)
        private val tvCashId: TextView = itemView.findViewById(R.id.tvCashId)
        private val tvCashierName: TextView = itemView.findViewById(R.id.tvCashierName)
        private val tvOpeningDate: TextView = itemView.findViewById(R.id.tvOpeningDate)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvDifference: TextView = itemView.findViewById(R.id.tvDifference)
        private val tvTotalSales: TextView = itemView.findViewById(R.id.tvTotalSales)
        
        fun bind(cashRegister: CashRegister, onItemClick: (CashRegister) -> Unit) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            
            tvCashId.text = "Caja #${cashRegister.id}"
            tvCashierName.text = "👤 ${cashRegister.cashierName}"
            tvOpeningDate.text = "📅 ${dateFormat.format(Date(cashRegister.openingDate))}"
            tvTotalSales.text = "💰 Total: $${String.format("%.2f", cashRegister.totalSales)}"
            
            if (cashRegister.status == "ABIERTA") {
                tvStatus.text = "✅ ABIERTA"
                tvStatus.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                cardCash.setCardBackgroundColor(itemView.context.getColor(android.R.color.holo_green_light))
                tvDifference.visibility = View.GONE
            } else {
                tvStatus.text = "❌ CERRADA"
                tvStatus.setTextColor(itemView.context.getColor(android.R.color.darker_gray))
                cardCash.setCardBackgroundColor(itemView.context.getColor(android.R.color.white))
                
                val difference = cashRegister.difference
                when {
                    difference > 0 -> {
                        tvDifference.text = "⚖️ Sobra: $${String.format("%.2f", difference)}"
                        tvDifference.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                    }
                    difference < 0 -> {
                        tvDifference.text = "⚖️ Falta: $${String.format("%.2f", -difference)}"
                        tvDifference.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                    }
                    else -> {
                        tvDifference.text = "✅ Cuadra perfecto"
                        tvDifference.setTextColor(itemView.context.getColor(android.R.color.holo_blue_dark))
                    }
                }
                tvDifference.visibility = View.VISIBLE
            }
            
            cardCash.setOnClickListener {
                onItemClick(cashRegister)
            }
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<CashRegister>() {
        override fun areItemsTheSame(oldItem: CashRegister, newItem: CashRegister): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: CashRegister, newItem: CashRegister): Boolean {
            return oldItem == newItem
        }
    }
}
