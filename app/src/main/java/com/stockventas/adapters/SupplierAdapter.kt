package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.Supplier

class SupplierAdapter(
    private val onEdit: (Supplier) -> Unit,
    private val onDelete: (Supplier) -> Unit,
    private val onClick: (Supplier) -> Unit
) : ListAdapter<Supplier, SupplierAdapter.SupplierViewHolder>(SupplierDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupplierViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_supplier, parent, false)
        return SupplierViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: SupplierViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class SupplierViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvSupplierName)
        private val tvCompany: TextView = itemView.findViewById(R.id.tvSupplierCompany)
        private val tvPhone: TextView = itemView.findViewById(R.id.tvSupplierPhone)
        private val tvEmail: TextView = itemView.findViewById(R.id.tvSupplierEmail)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditSupplier)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteSupplier)
        
        fun bind(supplier: Supplier) {
            tvName.text = supplier.name
            
            if (supplier.company.isNotEmpty()) {
                tvCompany.text = supplier.company
                tvCompany.visibility = View.VISIBLE
            } else {
                tvCompany.visibility = View.GONE
            }
            
            if (supplier.phone.isNotEmpty()) {
                tvPhone.text = "📞 ${supplier.phone}"
                tvPhone.visibility = View.VISIBLE
            } else {
                tvPhone.visibility = View.GONE
            }
            
            if (supplier.email.isNotEmpty()) {
                tvEmail.text = "📧 ${supplier.email}"
                tvEmail.visibility = View.VISIBLE
            } else {
                tvEmail.visibility = View.GONE
            }
            
            itemView.setOnClickListener { onClick(supplier) }
            btnEdit.setOnClickListener { onEdit(supplier) }
            btnDelete.setOnClickListener { onDelete(supplier) }
        }
    }
    
    class SupplierDiffCallback : DiffUtil.ItemCallback<Supplier>() {
        override fun areItemsTheSame(oldItem: Supplier, newItem: Supplier) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Supplier, newItem: Supplier) = oldItem == newItem
    }
}
