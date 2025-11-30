package com.stockventas.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.stockventas.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(private val context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val backupDir = File(context.getExternalFilesDir(null), "backups")
    private val databaseName = "stock_ventas_database"
    
    init {
        if (!backupDir.exists()) {
            backupDir.mkdirs()
        }
    }
    
    suspend fun createBackup(): File? = withContext(Dispatchers.IO) {
        try {
            database.close()
            
            val dbPath = context.getDatabasePath(databaseName)
            if (!dbPath.exists()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Base de datos no encontrada", Toast.LENGTH_SHORT).show()
                }
                return@withContext null
            }
            
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val backupFileName = "backup_stockventas_$timestamp.zip"
            val backupFile = File(backupDir, backupFileName)
            
            ZipOutputStream(FileOutputStream(backupFile)).use { zipOut ->
                val dbEntry = ZipEntry(databaseName)
                zipOut.putNextEntry(dbEntry)
                FileInputStream(dbPath).use { input ->
                    input.copyTo(zipOut)
                }
                zipOut.closeEntry()
                
                val shmPath = File(dbPath.parent, "$databaseName-shm")
                if (shmPath.exists()) {
                    val shmEntry = ZipEntry("$databaseName-shm")
                    zipOut.putNextEntry(shmEntry)
                    FileInputStream(shmPath).use { input ->
                        input.copyTo(zipOut)
                    }
                    zipOut.closeEntry()
                }
                
                val walPath = File(dbPath.parent, "$databaseName-wal")
                if (walPath.exists()) {
                    val walEntry = ZipEntry("$databaseName-wal")
                    zipOut.putNextEntry(walEntry)
                    FileInputStream(walPath).use { input ->
                        input.copyTo(zipOut)
                    }
                    zipOut.closeEntry()
                }
            }
            
            AppDatabase.getDatabase(context)
            
            cleanOldBackups()
            
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Backup creado exitosamente", Toast.LENGTH_SHORT).show()
            }
            
            backupFile
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al crear backup: ${e.message}", Toast.LENGTH_LONG).show()
            }
            null
        }
    }
    
    suspend fun restoreBackup(backupUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            database.close()
            
            val tempDir = File(context.cacheDir, "restore_temp")
            if (!tempDir.exists()) {
                tempDir.mkdirs()
            }
            
            context.contentResolver.openInputStream(backupUri)?.use { inputStream ->
                ZipInputStream(inputStream).use { zipIn ->
                    var entry: ZipEntry? = zipIn.nextEntry
                    while (entry != null) {
                        val extractedFile = File(tempDir, entry.name)
                        if (!entry.isDirectory) {
                            extractedFile.parentFile?.mkdirs()
                            FileOutputStream(extractedFile).use { output ->
                                zipIn.copyTo(output)
                            }
                        }
                        zipIn.closeEntry()
                        entry = zipIn.nextEntry
                    }
                }
            }
            
            val restoredDbFile = File(tempDir, databaseName)
            if (!restoredDbFile.exists()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Backup inválido: base de datos no encontrada", Toast.LENGTH_LONG).show()
                }
                return@withContext false
            }
            
            val dbPath = context.getDatabasePath(databaseName)
            restoredDbFile.copyTo(dbPath, overwrite = true)
            
            val shmFile = File(tempDir, "$databaseName-shm")
            if (shmFile.exists()) {
                val shmPath = File(dbPath.parent, "$databaseName-shm")
                shmFile.copyTo(shmPath, overwrite = true)
            }
            
            val walFile = File(tempDir, "$databaseName-wal")
            if (walFile.exists()) {
                val walPath = File(dbPath.parent, "$databaseName-wal")
                walFile.copyTo(walPath, overwrite = true)
            }
            
            tempDir.deleteRecursively()
            
            AppDatabase.getDatabase(context)
            
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Backup restaurado exitosamente", Toast.LENGTH_SHORT).show()
            }
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al restaurar backup: ${e.message}", Toast.LENGTH_LONG).show()
            }
            false
        }
    }
    
    suspend fun exportDatabase(): File? = withContext(Dispatchers.IO) {
        try {
            database.close()
            
            val dbPath = context.getDatabasePath(databaseName)
            if (!dbPath.exists()) {
                return@withContext null
            }
            
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val exportFileName = "stockventas_export_$timestamp.db"
            val exportFile = File(backupDir, exportFileName)
            
            dbPath.copyTo(exportFile, overwrite = true)
            
            AppDatabase.getDatabase(context)
            
            exportFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun shareBackup(backupFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                backupFile
            )
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Backup StockVentas")
                putExtra(Intent.EXTRA_TEXT, "Backup de base de datos generado el ${Date()}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(shareIntent, "Compartir backup con..."))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error al compartir backup", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun getBackupList(): List<BackupInfo> {
        val backups = mutableListOf<BackupInfo>()
        backupDir.listFiles()?.forEach { file ->
            if (file.extension == "zip") {
                backups.add(
                    BackupInfo(
                        name = file.name,
                        path = file.absolutePath,
                        size = file.length(),
                        date = file.lastModified()
                    )
                )
            }
        }
        return backups.sortedByDescending { it.date }
    }
    
    fun deleteBackup(backupPath: String): Boolean {
        return try {
            val file = File(backupPath)
            file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    private fun cleanOldBackups(maxBackups: Int = 10) {
        val backups = getBackupList()
        if (backups.size > maxBackups) {
            backups.drop(maxBackups).forEach { backup ->
                deleteBackup(backup.path)
            }
        }
    }
    
    fun getBackupSize(): String {
        var totalSize = 0L
        backupDir.listFiles()?.forEach { file ->
            totalSize += file.length()
        }
        return formatFileSize(totalSize)
    }
    
    private fun formatFileSize(size: Long): String {
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${size / 1024} KB"
            else -> "${size / (1024 * 1024)} MB"
        }
    }
    
    suspend fun createEncryptedBackup(password: String): File? = withContext(Dispatchers.IO) {
        try {
            val backupFile = createBackup() ?: return@withContext null
            
            val encryptedFileName = backupFile.name.replace(".zip", "_encrypted.enc")
            val encryptedFile = File(backupDir, encryptedFileName)
            
            val backupBytes = backupFile.readBytes()
            val encryptedBytes = EncryptionManager.encryptFile(backupBytes, password)
            
            encryptedFile.writeBytes(encryptedBytes)
            
            backupFile.delete()
            
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Backup cifrado creado exitosamente", Toast.LENGTH_SHORT).show()
            }
            
            encryptedFile
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al cifrar backup: ${e.message}", Toast.LENGTH_LONG).show()
            }
            null
        }
    }
    
    suspend fun restoreEncryptedBackup(encryptedUri: Uri, password: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val tempDir = File(context.cacheDir, "restore_encrypted")
            if (!tempDir.exists()) {
                tempDir.mkdirs()
            }
            
            val encryptedBytes = context.contentResolver.openInputStream(encryptedUri)?.readBytes()
                ?: return@withContext false
            
            val decryptedBytes = EncryptionManager.decryptFile(encryptedBytes, password)
            
            val tempZipFile = File(tempDir, "temp_backup.zip")
            tempZipFile.writeBytes(decryptedBytes)
            
            val success = restoreBackup(tempZipFile.toUri())
            
            tempDir.deleteRecursively()
            
            success
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error al descifrar: contraseña incorrecta o archivo corrupto", Toast.LENGTH_LONG).show()
            }
            false
        }
    }
    
    data class BackupInfo(
        val name: String,
        val path: String,
        val size: Long,
        val date: Long
    ) {
        fun getFormattedSize(): String {
            return when {
                size < 1024 -> "$size B"
                size < 1024 * 1024 -> "${size / 1024} KB"
                else -> "${size / (1024 * 1024)} MB"
            }
        }
        
        fun getFormattedDate(): String {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            return dateFormat.format(Date(date))
        }
    }
}
