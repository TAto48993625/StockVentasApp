package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.Sale

@Dao
interface SaleDao {
    
    @Query("SELECT * FROM sales ORDER BY date DESC")
    fun getAllSales(): LiveData<List<Sale>>
    
    @Query("SELECT * FROM sales ORDER BY date DESC")
    suspend fun getAllSalesList(): List<Sale>
    
    @Query("SELECT * FROM sales WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getSalesByDateRange(startDate: Long, endDate: Long): LiveData<List<Sale>>
    
    @Query("SELECT SUM(totalPrice) FROM sales WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalSales(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT SUM(profit) FROM sales WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalProfit(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT productName, SUM(quantity) as totalQuantity, SUM(totalPrice) as totalSales FROM sales WHERE date >= :startDate AND date <= :endDate GROUP BY productId ORDER BY totalQuantity DESC LIMIT 10")
    suspend fun getTopSellingProducts(startDate: Long, endDate: Long): List<ProductStats>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long
    
    @Delete
    suspend fun deleteSale(sale: Sale)
    
    // Optimizaciones para sincronización
    @Query("SELECT * FROM sales WHERE date > :lastSyncTime ORDER BY date ASC")
    suspend fun getSalesModifiedAfter(lastSyncTime: Long): List<Sale>
    
    @Query("""
        SELECT * FROM sales 
        WHERE productId = :productId 
        AND date = :date 
        AND quantity = :quantity 
        AND totalPrice = :totalPrice 
        LIMIT 1
    """)
    suspend fun findSaleByUniqueFields(
        productId: Long, 
        date: Long, 
        quantity: Int,
        totalPrice: Double
    ): Sale?
}

data class ProductStats(
    val productName: String,
    val totalQuantity: Int,
    val totalSales: Double
)
