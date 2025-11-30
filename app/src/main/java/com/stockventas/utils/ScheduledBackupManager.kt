package com.stockventas.utils

import android.content.Context
import androidx.work.*
import com.stockventas.workers.AutoBackupWorker
import java.util.concurrent.TimeUnit

object ScheduledBackupManager {
    
    private const val WORK_NAME = "scheduled_backup"
    
    enum class BackupFrequency(val days: Long, val displayName: String) {
        DAILY(1, "Diario"),
        WEEKLY(7, "Semanal"),
        MONTHLY(30, "Mensual")
    }
    
    fun scheduleBackup(context: Context, frequency: BackupFrequency) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val backupRequest = PeriodicWorkRequestBuilder<AutoBackupWorker>(
            frequency.days, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.HOURS)
            .addTag("backup")
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            backupRequest
        )
        
        saveFrequencyPreference(context, frequency)
    }
    
    fun cancelScheduledBackup(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        saveFrequencyPreference(context, null)
    }
    
    fun isBackupScheduled(context: Context): Boolean {
        val workInfo = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(WORK_NAME)
            .get()
        
        return workInfo.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
    }
    
    fun getCurrentFrequency(context: Context): BackupFrequency? {
        val prefs = context.getSharedPreferences("backup_prefs", Context.MODE_PRIVATE)
        val frequencyName = prefs.getString("backup_frequency", null) ?: return null
        return BackupFrequency.values().find { it.name == frequencyName }
    }
    
    private fun saveFrequencyPreference(context: Context, frequency: BackupFrequency?) {
        context.getSharedPreferences("backup_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("backup_frequency", frequency?.name)
            .putBoolean("scheduled_backup_enabled", frequency != null)
            .apply()
    }
    
    fun scheduleOneTimeBackup(context: Context, delayMinutes: Long = 5) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        
        val backupRequest = OneTimeWorkRequestBuilder<AutoBackupWorker>()
            .setConstraints(constraints)
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .addTag("backup_onetime")
            .build()
        
        WorkManager.getInstance(context).enqueue(backupRequest)
    }
}
