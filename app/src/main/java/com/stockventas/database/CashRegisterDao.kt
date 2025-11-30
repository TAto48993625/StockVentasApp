package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.CashRegister

@Dao
interface CashRegisterDao {
    
    @Query("SELECT * FROM cash_registers ORDER BY openingDate DESC")
    fun getAllCashRegisters(): LiveData<List<CashRegister>>
    
    @Query("SELECT * FROM cash_registers WHERE status = 'ABIERTA' ORDER BY openingDate DESC LIMIT 1")
    suspend fun getOpenCashRegister(): CashRegister?
    
    @Query("SELECT * FROM cash_registers WHERE status = 'ABIERTA' ORDER BY openingDate DESC LIMIT 1")
    fun getOpenCashRegisterLive(): LiveData<CashRegister?>
    
    @Query("SELECT * FROM cash_registers WHERE id = :id")
    suspend fun getCashRegisterById(id: Long): CashRegister?
    
    @Query("SELECT * FROM cash_registers WHERE openingDate >= :startDate AND openingDate <= :endDate ORDER BY openingDate DESC")
    suspend fun getCashRegistersByDateRange(startDate: Long, endDate: Long): List<CashRegister>
    
    @Query("SELECT * FROM cash_registers WHERE status = :status ORDER BY openingDate DESC")
    suspend fun getCashRegistersByStatus(status: String): List<CashRegister>
    
    @Query("SELECT SUM(difference) FROM cash_registers WHERE openingDate >= :startDate AND openingDate <= :endDate AND status = 'CERRADA'")
    suspend fun getTotalDifference(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT AVG(difference) FROM cash_registers WHERE status = 'CERRADA'")
    suspend fun getAverageDifference(): Double?
    
    @Insert
    suspend fun insertCashRegister(cashRegister: CashRegister): Long
    
    @Update
    suspend fun updateCashRegister(cashRegister: CashRegister)
    
    @Delete
    suspend fun deleteCashRegister(cashRegister: CashRegister)
    
    @Query("""
        UPDATE cash_registers 
        SET closingDate = :closingDate,
            actualClosingAmount = :actualAmount,
            expectedClosingAmount = :expectedAmount,
            difference = :difference,
            status = 'CERRADA',
            totalSales = :totalSales,
            totalCashSales = :totalCashSales,
            totalCardSales = :totalCardSales,
            totalTransferSales = :totalTransferSales,
            transactionCount = :transactionCount,
            notes = :notes
        WHERE id = :id
    """)
    suspend fun closeCashRegister(
        id: Long,
        closingDate: Long,
        actualAmount: Double,
        expectedAmount: Double,
        difference: Double,
        totalSales: Double,
        totalCashSales: Double,
        totalCardSales: Double,
        totalTransferSales: Double,
        transactionCount: Int,
        notes: String?
    )
    
    // Optimizaciones para sincronización
    @Query("SELECT * FROM cash_registers WHERE openingDate > :lastSyncTime ORDER BY openingDate ASC")
    suspend fun getCashRegistersModifiedAfter(lastSyncTime: Long): List<CashRegister>
}
