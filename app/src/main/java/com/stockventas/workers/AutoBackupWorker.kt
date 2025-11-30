package com.stockventas.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.stockventas.utils.BackupManager

class AutoBackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    companion object {
        const val CHANNEL_ID = "backup_channel"
        const val NOTIFICATION_ID = 1001
    }
    
    override suspend fun doWork(): Result {
        return try {
            createNotificationChannel()
            
            showNotification("Creando backup automático...")
            
            val backupManager = BackupManager(applicationContext)
            val backupFile = backupManager.createBackup()
            
            if (backupFile != null) {
                showNotification("Backup completado exitosamente", true)
                Result.success()
            } else {
                showNotification("Error al crear backup", true)
                Result.failure()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            showNotification("Error: ${e.message}", true)
            Result.failure()
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Backups Automáticos",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificaciones de backups automáticos"
            }
            
            val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun showNotification(message: String, autoCancel: Boolean = false) {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setContentTitle("StockVentas Backup")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(autoCancel)
            .build()
        
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
