package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.CashMovement
import com.stockventas.models.MovementType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class CashMovementAdapter(
    private val onItemClick: (CashMovement) -> Unit,
    private val onItemLongClick: (CashMovement) -> Boolean
) : RecyclerView.Adapter<CashMovementAdapter.ViewHolder>() {
    
    private var movements = listOf<CashMovement>()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "AR"))
    
    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvType: TextView = view.findViewById(R.id.tvMovementType)
        val tvCategory: TextView = view.findViewById(R.id.tvMovementCategory)
        val tvAmount: TextView = view.findViewById(R.id.tvMovementAmount)
        val tvDescription: TextView = view.findViewById(R.id.tvMovementDescription)
        val tvDate: TextView = view.findViewById(R.id.tvMovementDate)
        val tvCreatedBy: TextView = view.findViewById(R.id.tvMovementCreatedBy)
        
        fun bind(movement: CashMovement) {
            // Tipo de movimiento
            tvType.text = when (movement.type) {
                MovementType.ENTRADA -> "⬆️ ${movement.type.displayName}"
                MovementType.SALIDA -> "⬇️ ${movement.type.displayName}"
            }
            
            tvType.setTextColor(
                when (movement.type) {
                    MovementType.ENTRADA -> itemView.context.getColor(R.color.success_text)
                    MovementType.SALIDA -> itemView.context.getColor(R.color.error_text)
                }
            )
            
            // Categoría
            tvCategory.text = movement.category
            
            // Monto
            tvAmount.text = currencyFormat.format(movement.amount)
            tvAmount.setTextColor(
                when (movement.type) {
                    MovementType.ENTRADA -> itemView.context.getColor(R.color.success_text)
                    MovementType.SALIDA -> itemView.context.getColor(R.color.error_text)
                }
            )
            
            // Descripción
            tvDescription.text = movement.description
            
            // Fecha
            tvDate.text = dateFormat.format(Date(movement.date))
            
            // Creado por
            tvCreatedBy.text = "Por: ${movement.createdBy}"
            
            // Clicks
            itemView.setOnClickListener { onItemClick(movement) }
            itemView.setOnLongClickListener { onItemLongClick(movement) }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cash_movement, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(movements[position])
    }
    
    override fun getItemCount() = movements.size
    
    fun updateMovements(newMovements: List<CashMovement>) {
        movements = newMovements
        notifyDataSetChanged()
    }
}
