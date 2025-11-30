package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.Supplier

@Dao
interface SupplierDao {
    
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun getAllSuppliers(): LiveData<List<Supplier>>
    
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    suspend fun getAllSuppliersList(): List<Supplier>
    
    @Query("SELECT * FROM suppliers WHERE id = :supplierId")
    suspend fun getSupplierById(supplierId: Long): Supplier?
    
    @Query("SELECT * FROM suppliers WHERE name = :name LIMIT 1")
    suspend fun getSupplierByName(name: String): Supplier?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: Supplier): Long
    
    @Update
    suspend fun updateSupplier(supplier: Supplier)
    
    @Delete
    suspend fun deleteSupplier(supplier: Supplier)
    
    @Query("SELECT COUNT(*) FROM suppliers")
    suspend fun getSuppliersCount(): Int
}
