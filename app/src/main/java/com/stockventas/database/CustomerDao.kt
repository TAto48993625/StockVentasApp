package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.Customer

@Dao
interface CustomerDao {
    
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): LiveData<List<Customer>>
    
    @Query("SELECT * FROM customers ORDER BY name ASC")
    suspend fun getAllCustomersList(): List<Customer>
    
    @Query("SELECT * FROM customers WHERE id = :customerId")
    suspend fun getCustomerById(customerId: Long): Customer?
    
    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    suspend fun getCustomerByPhone(phone: String): Customer?
    
    @Query("SELECT * FROM customers ORDER BY totalPurchases DESC LIMIT 10")
    fun getTopCustomers(): LiveData<List<Customer>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: Customer): Long
    
    @Update
    suspend fun updateCustomer(customer: Customer)
    
    @Delete
    suspend fun deleteCustomer(customer: Customer)
    
    @Query("UPDATE customers SET totalPurchases = totalPurchases + :amount, purchaseCount = purchaseCount + 1, lastPurchaseDate = :date WHERE id = :customerId")
    suspend fun addPurchase(customerId: Long, amount: Double, date: Long)
    
    // Métodos para Cuenta Corriente
    @Query("UPDATE customers SET currentBalance = currentBalance + :amount WHERE id = :customerId")
    suspend fun addToBalance(customerId: Long, amount: Double)
    
    @Query("UPDATE customers SET currentBalance = currentBalance - :amount WHERE id = :customerId")
    suspend fun subtractFromBalance(customerId: Long, amount: Double)
    
    @Query("UPDATE customers SET currentBalance = :balance WHERE id = :customerId")
    suspend fun setBalance(customerId: Long, balance: Double)
    
    @Query("SELECT currentBalance FROM customers WHERE id = :customerId")
    suspend fun getCustomerBalance(customerId: Long): Double?
    
    @Query("SELECT * FROM customers WHERE currentBalance > 0 ORDER BY currentBalance DESC")
    fun getCustomersWithDebt(): LiveData<List<Customer>>
    
    @Query("SELECT * FROM customers WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%'")
    suspend fun searchCustomers(query: String): List<Customer>
    
    // Optimizaciones para sincronización
    @Query("SELECT * FROM customers WHERE createdAt > :lastSyncTime ORDER BY createdAt ASC")
    suspend fun getCustomersModifiedAfter(lastSyncTime: Long): List<Customer>
}
