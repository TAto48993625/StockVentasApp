package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.CashMovement
import com.stockventas.models.MovementType

@Dao
interface CashMovementDao {
    
    @Query("SELECT * FROM cash_movements WHERE cashRegisterId = :cashRegisterId ORDER BY date DESC")
    fun getMovementsByCashRegister(cashRegisterId: Long): LiveData<List<CashMovement>>
    
    @Query("SELECT * FROM cash_movements WHERE cashRegisterId = :cashRegisterId ORDER BY date DESC")
    suspend fun getMovementsByCashRegisterSuspend(cashRegisterId: Long): List<CashMovement>
    
    @Query("SELECT * FROM cash_movements WHERE cashRegisterId = :cashRegisterId AND type = :type ORDER BY date DESC")
    suspend fun getMovementsByType(cashRegisterId: Long, type: MovementType): List<CashMovement>
    
    @Query("SELECT * FROM cash_movements WHERE cashRegisterId = :cashRegisterId AND category = :category ORDER BY date DESC")
    suspend fun getMovementsByCategory(cashRegisterId: Long, category: String): List<CashMovement>
    
    @Query("SELECT * FROM cash_movements WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    suspend fun getMovementsByDateRange(startDate: Long, endDate: Long): List<CashMovement>
    
    @Query("SELECT SUM(amount) FROM cash_movements WHERE cashRegisterId = :cashRegisterId AND type = :type")
    suspend fun getTotalByType(cashRegisterId: Long, type: MovementType): Double?
    
    @Query("SELECT SUM(amount) FROM cash_movements WHERE cashRegisterId = :cashRegisterId AND type = 'ENTRADA'")
    suspend fun getTotalEntradas(cashRegisterId: Long): Double?
    
    @Query("SELECT SUM(amount) FROM cash_movements WHERE cashRegisterId = :cashRegisterId AND type = 'SALIDA'")
    suspend fun getTotalSalidas(cashRegisterId: Long): Double?
    
    @Query("SELECT * FROM cash_movements WHERE cashRegisterId = :cashRegisterId AND type = :type ORDER BY category")
    suspend fun getMovementsByTypeForSummary(cashRegisterId: Long, type: MovementType): List<CashMovement>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: CashMovement): Long
    
    @Update
    suspend fun updateMovement(movement: CashMovement)
    
    @Delete
    suspend fun deleteMovement(movement: CashMovement)
    
    @Query("DELETE FROM cash_movements WHERE cashRegisterId = :cashRegisterId")
    suspend fun deleteMovementsByCashRegister(cashRegisterId: Long)
    
    @Query("SELECT COUNT(*) FROM cash_movements WHERE cashRegisterId = :cashRegisterId")
    suspend fun getMovementsCount(cashRegisterId: Long): Int
    
    // Optimizaciones para sincronización
    @Query("SELECT * FROM cash_movements WHERE date > :lastSyncTime ORDER BY date ASC")
    suspend fun getMovementsModifiedAfter(lastSyncTime: Long): List<CashMovement>
}
