package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.stockventas.R
import com.stockventas.models.PurchaseOrderItem
import java.text.NumberFormat
import java.util.*

class OrderProductAdapter(
    private var items: MutableList<PurchaseOrderItem>,
    private val onRemove: (PurchaseOrderItem, Int) -> Unit
) : RecyclerView.Adapter<OrderProductAdapter.ViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvProductDetails: TextView = view.findViewById(R.id.tvProductDetails)
        val btnRemoveProduct: MaterialButton = view.findViewById(R.id.btnRemoveProduct)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        
        holder.tvProductName.text = item.productName
        holder.tvProductDetails.text = "Cantidad: ${item.quantity} x ${currencyFormat.format(item.unitCost)} = ${currencyFormat.format(item.totalCost)}"
        
        holder.btnRemoveProduct.setOnClickListener {
            onRemove(item, position)
        }
    }

    override fun getItemCount() = items.size

    fun addItem(item: PurchaseOrderItem) {
        items.add(item)
        notifyItemInserted(items.size - 1)
    }

    fun removeItem(position: Int) {
        items.removeAt(position)
        notifyItemRemoved(position)
    }

    fun getItems(): List<PurchaseOrderItem> = items

    fun getTotalAmount(): Double {
        return items.sumOf { it.totalCost }
    }
}
