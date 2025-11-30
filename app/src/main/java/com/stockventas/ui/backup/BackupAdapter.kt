package com.stockventas.ui.backup

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.databinding.ItemBackupBinding
import com.stockventas.utils.BackupManager

class BackupAdapter(
    private val onRestoreClick: (BackupManager.BackupInfo) -> Unit,
    private val onShareClick: (BackupManager.BackupInfo) -> Unit,
    private val onDeleteClick: (BackupManager.BackupInfo) -> Unit
) : ListAdapter<BackupManager.BackupInfo, BackupAdapter.BackupViewHolder>(BackupDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BackupViewHolder {
        val binding = ItemBackupBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BackupViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: BackupViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class BackupViewHolder(
        private val binding: ItemBackupBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(backup: BackupManager.BackupInfo) {
            binding.apply {
                tvBackupName.text = backup.name
                tvBackupDate.text = backup.getFormattedDate()
                tvBackupSize.text = backup.getFormattedSize()
                
                btnRestore.setOnClickListener { onRestoreClick(backup) }
                btnShare.setOnClickListener { onShareClick(backup) }
                btnDelete.setOnClickListener { onDeleteClick(backup) }
            }
        }
    }
    
    private class BackupDiffCallback : DiffUtil.ItemCallback<BackupManager.BackupInfo>() {
        override fun areItemsTheSame(
            oldItem: BackupManager.BackupInfo,
            newItem: BackupManager.BackupInfo
        ): Boolean = oldItem.path == newItem.path
        
        override fun areContentsTheSame(
            oldItem: BackupManager.BackupInfo,
            newItem: BackupManager.BackupInfo
        ): Boolean = oldItem == newItem
    }
}
