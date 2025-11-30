package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.AccountPayment

@Dao
interface AccountPaymentDao {
    
    @Insert
    suspend fun insert(payment: AccountPayment): Long
    
    @Update
    suspend fun update(payment: AccountPayment)
    
    @Delete
    suspend fun delete(payment: AccountPayment)
    
    @Query("SELECT * FROM account_payments ORDER BY createdAt DESC")
    fun getAllPayments(): LiveData<List<AccountPayment>>
    
    @Query("SELECT * FROM account_payments WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getPaymentsByCustomer(customerId: Long): LiveData<List<AccountPayment>>
    
    @Query("SELECT * FROM account_payments WHERE customerId = :customerId ORDER BY createdAt DESC")
    suspend fun getPaymentsByCustomerSync(customerId: Long): List<AccountPayment>
    
    @Query("SELECT SUM(amount) FROM account_payments WHERE customerId = :customerId")
    suspend fun getTotalPaidByCustomer(customerId: Long): Double?
    
    @Query("SELECT * FROM account_payments WHERE createdAt BETWEEN :startDate AND :endDate ORDER BY createdAt DESC")
    suspend fun getPaymentsByDateRange(startDate: Long, endDate: Long): List<AccountPayment>
    
    @Query("DELETE FROM account_payments WHERE customerId = :customerId")
    suspend fun deletePaymentsByCustomer(customerId: Long)
}
