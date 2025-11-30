package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.Return

@Dao
interface ReturnDao {
    
    @Query("SELECT * FROM returns ORDER BY date DESC")
    fun getAllReturns(): LiveData<List<Return>>
    
    @Query("SELECT * FROM returns WHERE transactionId = :transactionId")
    fun getReturnsByTransaction(transactionId: Long): LiveData<List<Return>>
    
    @Query("SELECT * FROM returns WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    suspend fun getReturnsByDateRange(startDate: Long, endDate: Long): List<Return>
    
    @Query("SELECT SUM(returnAmount) FROM returns WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalReturns(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT COUNT(*) FROM returns WHERE date >= :startDate AND date <= :endDate")
    suspend fun getReturnsCount(startDate: Long, endDate: Long): Int
    
    @Query("SELECT * FROM returns WHERE status = :status ORDER BY date DESC")
    fun getReturnsByStatus(status: String): LiveData<List<Return>>
    
    @Insert
    suspend fun insertReturn(returnItem: Return): Long
    
    @Update
    suspend fun updateReturn(returnItem: Return)
    
    @Delete
    suspend fun deleteReturn(returnItem: Return)
    
    @Query("SELECT * FROM returns WHERE id = :returnId")
    suspend fun getReturnById(returnId: Long): Return?
}
