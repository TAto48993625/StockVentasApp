package com.stockventas.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.stockventas.R
import com.stockventas.models.PurchaseOrder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class PurchaseOrderAdapter(
    private var orders: List<PurchaseOrder>,
    private val onViewDetails: (PurchaseOrder) -> Unit,
    private val onReceive: (PurchaseOrder) -> Unit,
    private val onDelete: (PurchaseOrder) -> Unit
) : RecyclerView.Adapter<PurchaseOrderAdapter.ViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderNumber: TextView = view.findViewById(R.id.tvOrderNumber)
        val chipStatus: Chip = view.findViewById(R.id.chipStatus)
        val tvSupplierName: TextView = view.findViewById(R.id.tvSupplierName)
        val tvTotalAmount: TextView = view.findViewById(R.id.tvTotalAmount)
        val tvOrderDate: TextView = view.findViewById(R.id.tvOrderDate)
        val btnViewDetails: MaterialButton = view.findViewById(R.id.btnViewDetails)
        val btnReceiveOrder: MaterialButton = view.findViewById(R.id.btnReceiveOrder)
        val btnDeleteOrder: MaterialButton = view.findViewById(R.id.btnDeleteOrder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_purchase_order, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orders[position]
        
        holder.tvOrderNumber.text = "Orden #${order.orderNumber}"
        holder.tvSupplierName.text = "Proveedor: ${order.supplierName}"
        holder.tvTotalAmount.text = "Total: ${currencyFormat.format(order.totalAmount)}"
        holder.tvOrderDate.text = "Fecha: ${dateFormat.format(Date(order.orderDate))}"
        
        // Configurar estado
        holder.chipStatus.text = order.status
        when (order.status) {
            "Pendiente" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light)
                holder.btnReceiveOrder.visibility = View.VISIBLE
            }
            "Recibida" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
                holder.btnReceiveOrder.visibility = View.GONE
            }
            "Cancelada" -> {
                holder.chipStatus.setChipBackgroundColorResource(android.R.color.holo_red_light)
                holder.btnReceiveOrder.visibility = View.GONE
            }
        }
        
        // Listeners
        holder.btnViewDetails.setOnClickListener { onViewDetails(order) }
        holder.btnReceiveOrder.setOnClickListener { onReceive(order) }
        holder.btnDeleteOrder.setOnClickListener { onDelete(order) }
    }

    override fun getItemCount() = orders.size

    fun updateOrders(newOrders: List<PurchaseOrder>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
