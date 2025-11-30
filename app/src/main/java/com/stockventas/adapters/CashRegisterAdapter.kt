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
import com.stockventas.models.CashRegister
import java.text.SimpleDateFormat
import java.util.*

class CashRegisterAdapter(
    private val onItemClick: (CashRegister) -> Unit
) : ListAdapter<CashRegister, CashRegisterAdapter.CashRegisterViewHolder>(CashRegisterDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CashRegisterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cash_register, parent, false)
        return CashRegisterViewHolder(view)
    }

    override fun onBindViewHolder(holder: CashRegisterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CashRegisterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardCashRegister: MaterialCardView = itemView.findViewById(R.id.cardCash)
        private val tvCashId: TextView = itemView.findViewById(R.id.tvCashId)
        private val tvCashierName: TextView = itemView.findViewById(R.id.tvCashierName)
        private val tvOpeningDate: TextView = itemView.findViewById(R.id.tvOpeningDate)
        private val tvTotalSales: TextView = itemView.findViewById(R.id.tvTotalSales)
        private val tvDifference: TextView = itemView.findViewById(R.id.tvDifference)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(cashRegister: CashRegister) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            
            tvCashId.text = "Caja #${cashRegister.id}"
            tvCashierName.text = "👤 ${cashRegister.cashierName}"
            tvOpeningDate.text = "📅 ${dateFormat.format(Date(cashRegister.openingDate))}"
            
            tvTotalSales.text = "💰 Ventas: $${String.format("%.2f", cashRegister.totalSales)}"
            
            if (cashRegister.status == "CERRADA") {
                val difference = cashRegister.difference
                tvDifference.visibility = View.VISIBLE
                when {
                    difference > 0 -> {
                        tvDifference.text = "✅ Sobra: $${String.format("%.2f", difference)}"
                        tvDifference.setTextColor(itemView.context.getColor(R.color.success_text))
                    }
                    difference < 0 -> {
                        tvDifference.text = "⚠️ Falta: $${String.format("%.2f", -difference)}"
                        tvDifference.setTextColor(itemView.context.getColor(R.color.error_text))
                    }
                    else -> {
                        tvDifference.text = "✅ Cuadra perfecto"
                        tvDifference.setTextColor(itemView.context.getColor(R.color.info_text))
                    }
                }
            } else {
                tvDifference.visibility = View.GONE
            }
            
            tvStatus.text = if (cashRegister.status == "ABIERTA") "🟢 ABIERTA" else "🔴 CERRADA"
            tvStatus.setTextColor(
                if (cashRegister.status == "ABIERTA") 
                    itemView.context.getColor(R.color.success_text)
                else 
                    itemView.context.getColor(R.color.text_secondary)
            )
            
            cardCashRegister.setOnClickListener {
                onItemClick(cashRegister)
            }
        }
    }

    private class CashRegisterDiffCallback : DiffUtil.ItemCallback<CashRegister>() {
        override fun areItemsTheSame(oldItem: CashRegister, newItem: CashRegister): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: CashRegister, newItem: CashRegister): Boolean {
            return oldItem == newItem
        }
    }
}
