package com.stockventas.ui.backup

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.stockventas.databinding.ActivityBackupBinding
import com.stockventas.utils.BackupManager
import kotlinx.coroutines.launch

class BackupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityBackupBinding
    private lateinit var backupManager: BackupManager
    private lateinit var adapter: BackupAdapter
    
    private val restoreBackupLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                lifecycleScope.launch {
                    val success = backupManager.restoreBackup(uri)
                    if (success) {
                        loadBackupList()
                        finish()
                    }
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBackupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        backupManager = BackupManager(this)
        
        setupToolbar()
        setupRecyclerView()
        setupButtons()
        loadBackupList()
        updateBackupInfo()
        checkAutoBackupStatus()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
    
    private fun setupRecyclerView() {
        adapter = BackupAdapter(
            onRestoreClick = { backup -> showRestoreDialog(backup) },
            onShareClick = { backup -> backupManager.shareBackup(java.io.File(backup.path)) },
            onDeleteClick = { backup -> showDeleteDialog(backup) }
        )
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@BackupActivity)
            adapter = this@BackupActivity.adapter
        }
    }
    
    private fun setupButtons() {
        binding.btnCreateBackup.setOnClickListener { createBackup() }
        
        binding.btnCreateBackup.setOnLongClickListener {
            showEncryptedBackupDialog()
            true
        }
        
        binding.btnRestoreBackup.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            restoreBackupLauncher.launch(intent)
        }
        binding.btnExportDb.setOnClickListener { exportDatabase() }
        binding.switchAutoBackup.setOnCheckedChangeListener { _, isChecked ->
            saveAutoBackupPreference(isChecked)
        }
    }
    
    private fun createBackup() {
        binding.btnCreateBackup.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            backupManager.createBackup()
            binding.btnCreateBackup.isEnabled = true
            binding.progressBar.visibility = View.GONE
            loadBackupList()
            updateBackupInfo()
        }
    }
    
    private fun exportDatabase() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            val exportFile = backupManager.exportDatabase()
            binding.progressBar.visibility = View.GONE
            exportFile?.let { backupManager.shareBackup(it) }
        }
    }
    
    private fun loadBackupList() {
        val backups = backupManager.getBackupList()
        adapter.submitList(backups)
        
        binding.tvNoBackups.visibility = if (backups.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (backups.isEmpty()) View.GONE else View.VISIBLE
    }
    
    private fun updateBackupInfo() {
        val backups = backupManager.getBackupList()
        binding.tvBackupCount.text = "${backups.size} backups"
        binding.tvBackupSize.text = backupManager.getBackupSize()
    }
    
    private fun showRestoreDialog(backup: BackupManager.BackupInfo) {
        AlertDialog.Builder(this)
            .setTitle("Restaurar Backup")
            .setMessage("Restaurar: ${backup.name}?\nReemplazará los datos actuales.")
            .setPositiveButton("Restaurar") { _, _ ->
                lifecycleScope.launch {
                    val file = java.io.File(backup.path)
                    val uri = file.toUri()
                    backupManager.restoreBackup(uri)
                    loadBackupList()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showDeleteDialog(backup: BackupManager.BackupInfo) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Backup")
            .setMessage("Eliminar: ${backup.name}?")
            .setPositiveButton("Eliminar") { _, _ ->
                backupManager.deleteBackup(backup.path)
                loadBackupList()
                updateBackupInfo()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun checkAutoBackupStatus() {
        val prefs = getSharedPreferences("backup_prefs", MODE_PRIVATE)
        binding.switchAutoBackup.isChecked = prefs.getBoolean("auto_backup_enabled", true)
    }
    
    private fun saveAutoBackupPreference(enabled: Boolean) {
        getSharedPreferences("backup_prefs", MODE_PRIVATE).edit()
            .putBoolean("auto_backup_enabled", enabled).apply()
    }
    
    private fun showEncryptedBackupDialog() {
        val input = android.widget.EditText(this)
        input.hint = "Contraseña de cifrado"
        input.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        
        AlertDialog.Builder(this)
            .setTitle("Backup Cifrado")
            .setMessage("Ingresa una contraseña para cifrar el backup con AES-256")
            .setView(input)
            .setPositiveButton("Crear") { _, _ ->
                val password = input.text.toString()
                if (password.length >= 6) {
                    createEncryptedBackup(password)
                } else {
                    android.widget.Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun createEncryptedBackup(password: String) {
        binding.btnCreateBackup.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            backupManager.createEncryptedBackup(password)
            binding.btnCreateBackup.isEnabled = true
            binding.progressBar.visibility = View.GONE
            loadBackupList()
            updateBackupInfo()
        }
    }
}
