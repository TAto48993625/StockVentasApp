package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.ActivityLog
import java.text.SimpleDateFormat
import java.util.*

class ActivityLogAdapter : ListAdapter<ActivityLog, ActivityLogAdapter.LogViewHolder>(LogDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvAction: TextView = itemView.findViewById(R.id.tvAction)
        private val tvUser: TextView = itemView.findViewById(R.id.tvUser)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(log: ActivityLog) {
            tvAction.text = "${getActionIcon(log.action.name)} ${log.action.displayName}"
            tvUser.text = "👤 ${log.username}"
            tvDescription.text = log.description
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            tvTimestamp.text = dateFormat.format(Date(log.timestamp))
        }
        
        private fun getActionIcon(action: String): String {
            return when {
                action.contains("LOGIN") -> "🔐"
                action.contains("LOGOUT") -> "🚪"
                action.contains("CREATE") -> "➕"
                action.contains("EDIT") -> "✏️"
                action.contains("DELETE") -> "❌"
                action.contains("BACKUP") -> "💾"
                action.contains("SALE") -> "🛒"
                action.contains("CASH") -> "💰"
                else -> "📝"
            }
        }
    }

    class LogDiffCallback : DiffUtil.ItemCallback<ActivityLog>() {
        override fun areItemsTheSame(oldItem: ActivityLog, newItem: ActivityLog): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ActivityLog, newItem: ActivityLog): Boolean {
            return oldItem == newItem
        }
    }
}
