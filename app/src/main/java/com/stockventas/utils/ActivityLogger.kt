package com.stockventas.utils

import android.content.Context
import com.stockventas.database.AppDatabase
import com.stockventas.models.ActivityAction
import com.stockventas.models.ActivityLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ActivityLogger(private val context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val sessionManager = SessionManager.getInstance(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    
    companion object {
        @Volatile
        private var INSTANCE: ActivityLogger? = null
        
        fun getInstance(context: Context): ActivityLogger {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ActivityLogger(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    /**
     * Registra una actividad del usuario actual
     */
    fun log(
        action: ActivityAction,
        module: String,
        description: String,
        details: String? = null
    ) {
        scope.launch {
            try {
                val userId = sessionManager.getUserId()
                val username = sessionManager.getUsername() ?: "Unknown"
                
                if (userId == -1L) return@launch
                
                val log = ActivityLog(
                    userId = userId,
                    username = username,
                    action = action,
                    module = module,
                    description = description,
                    details = details,
                    timestamp = System.currentTimeMillis()
                )
                
                database.activityLogDao().insertLog(log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Registra login exitoso
     */
    fun logLogin(userId: Long, username: String) {
        scope.launch {
            try {
                val log = ActivityLog(
                    userId = userId,
                    username = username,
                    action = ActivityAction.LOGIN,
                    module = "Autenticación",
                    description = "Usuario inició sesión",
                    timestamp = System.currentTimeMillis()
                )
                database.activityLogDao().insertLog(log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Registra logout
     */
    fun logLogout() {
        scope.launch {
            try {
                val userId = sessionManager.getUserId()
                val username = sessionManager.getUsername() ?: "Unknown"
                
                if (userId == -1L) return@launch
                
                val log = ActivityLog(
                    userId = userId,
                    username = username,
                    action = ActivityAction.LOGOUT,
                    module = "Autenticación",
                    description = "Usuario cerró sesión",
                    timestamp = System.currentTimeMillis()
                )
                database.activityLogDao().insertLog(log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Registra intento de login fallido
     */
    fun logFailedLogin(username: String) {
        scope.launch {
            try {
                val log = ActivityLog(
                    userId = -1,
                    username = username,
                    action = ActivityAction.FAILED_LOGIN,
                    module = "Autenticación",
                    description = "Intento de login fallido",
                    timestamp = System.currentTimeMillis()
                )
                database.activityLogDao().insertLog(log)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Limpia logs antiguos (más de 90 días)
     */
    fun cleanOldLogs() {
        scope.launch {
            try {
                val ninetyDaysAgo = System.currentTimeMillis() - (90 * 24 * 60 * 60 * 1000L)
                database.activityLogDao().deleteOldLogs(ninetyDaysAgo)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
