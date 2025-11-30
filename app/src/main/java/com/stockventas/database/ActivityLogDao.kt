package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.ActivityLog
import com.stockventas.models.ActivityAction

@Dao
interface ActivityLogDao {
    
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): LiveData<List<ActivityLog>>
    
    @Query("SELECT * FROM activity_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun getLogsByUser(userId: Long): LiveData<List<ActivityLog>>
    
    @Query("SELECT * FROM activity_logs WHERE action = :action ORDER BY timestamp DESC")
    fun getLogsByAction(action: ActivityAction): LiveData<List<ActivityLog>>
    
    @Query("SELECT * FROM activity_logs WHERE timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    fun getLogsByDateRange(startDate: Long, endDate: Long): LiveData<List<ActivityLog>>
    
    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    fun getUserLogsByDateRange(userId: Long, startDate: Long, endDate: Long): LiveData<List<ActivityLog>>
    
    @Query("SELECT * FROM activity_logs WHERE module = :module ORDER BY timestamp DESC LIMIT 50")
    fun getLogsByModule(module: String): LiveData<List<ActivityLog>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog): Long
    
    @Query("DELETE FROM activity_logs WHERE timestamp < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)
    
    @Query("DELETE FROM activity_logs")
    suspend fun clearAllLogs()
    
    @Query("SELECT COUNT(*) FROM activity_logs")
    suspend fun getLogCount(): Int
    
    @Query("SELECT COUNT(*) FROM activity_logs WHERE userId = :userId")
    suspend fun getUserLogCount(userId: Long): Int
}
