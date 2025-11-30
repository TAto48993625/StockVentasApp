package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.Transaction

@Dao
interface TransactionDao {
    
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>
    
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getAllTransactionsList(): List<Transaction>
    
    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): LiveData<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    suspend fun getTransactionsByDateRangeSuspend(startDate: Long, endDate: Long): List<Transaction>
    
    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getTransactionById(transactionId: Long): Transaction?
    
    @Query("SELECT SUM(totalProfit) FROM transactions WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalProfit(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalSales(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT COUNT(*) FROM transactions WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTransactionCount(startDate: Long, endDate: Long): Int
    
    @Query("SELECT paymentMethod, COUNT(*) as count, SUM(totalAmount) as total FROM transactions WHERE date >= :startDate AND date <= :endDate GROUP BY paymentMethod")
    suspend fun getSalesByPaymentMethod(startDate: Long, endDate: Long): List<PaymentMethodStats>
    
    @Query("SELECT date, SUM(totalAmount) as totalSales, SUM(totalProfit) as totalProfit FROM transactions WHERE date >= :startDate AND date <= :endDate GROUP BY date ORDER BY date ASC")
    suspend fun getDailySales(startDate: Long, endDate: Long): List<DailySalesStats>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long
    
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
    
    // Optimizaciones para sincronización
    @Query("SELECT * FROM transactions WHERE date > :lastSyncTime ORDER BY date ASC")
    suspend fun getTransactionsModifiedAfter(lastSyncTime: Long): List<Transaction>
    
    @Query("""
        SELECT * FROM transactions 
        WHERE date = :date 
        AND totalAmount = :totalAmount 
        AND itemCount = :itemCount 
        LIMIT 1
    """)
    suspend fun findTransactionByUniqueFields(
        date: Long, 
        totalAmount: Double,
        itemCount: Int
    ): Transaction?
}

data class PaymentMethodStats(
    val paymentMethod: String,
    val count: Int,
    val total: Double
)

data class DailySalesStats(
    val date: Long,
    val totalSales: Double,
    val totalProfit: Double
)
