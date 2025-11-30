package com.stockventas.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.models.User

class UserAdapter(
    private val onUserClick: (User) -> Unit,
    private val currentUserId: Long
) : ListAdapter<User, UserAdapter.UserViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view, onUserClick, currentUserId)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class UserViewHolder(
        itemView: View,
        private val onUserClick: (User) -> Unit,
        private val currentUserId: Long
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        private val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        private val tvRole: TextView = itemView.findViewById(R.id.tvRole)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(user: User) {
            tvUserName.text = user.fullName
            tvUsername.text = "@${user.username}"
            tvRole.text = "🔖 ${user.role.displayName}"
            
            if (user.id == currentUserId) {
                tvStatus.visibility = View.VISIBLE
                tvStatus.text = "✨ TÚ"
                tvStatus.setBackgroundColor(0xFF4CAF50.toInt())
            } else if (!user.isActive) {
                tvStatus.visibility = View.VISIBLE
                tvStatus.text = "INACTIVO"
                tvStatus.setBackgroundColor(0xFFE53935.toInt())
            } else {
                tvStatus.visibility = View.GONE
            }
            
            itemView.setOnClickListener {
                onUserClick(user)
            }
        }
    }

    class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem == newItem
        }
    }
}
