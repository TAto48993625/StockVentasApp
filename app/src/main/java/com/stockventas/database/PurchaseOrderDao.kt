package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.PurchaseOrder

@Dao
interface PurchaseOrderDao {
    
    @Query("SELECT * FROM purchase_orders ORDER BY orderDate DESC")
    fun getAllPurchaseOrders(): LiveData<List<PurchaseOrder>>
    
    @Query("SELECT * FROM purchase_orders ORDER BY orderDate DESC")
    suspend fun getAllPurchaseOrdersList(): List<PurchaseOrder>
    
    @Query("SELECT * FROM purchase_orders WHERE id = :orderId")
    suspend fun getPurchaseOrderById(orderId: Long): PurchaseOrder?
    
    @Query("SELECT * FROM purchase_orders WHERE supplierId = :supplierId ORDER BY orderDate DESC")
    fun getPurchaseOrdersBySupplier(supplierId: Long): LiveData<List<PurchaseOrder>>
    
    @Query("SELECT * FROM purchase_orders WHERE status = :status ORDER BY orderDate DESC")
    fun getPurchaseOrdersByStatus(status: String): LiveData<List<PurchaseOrder>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseOrder(purchaseOrder: PurchaseOrder): Long
    
    @Update
    suspend fun updatePurchaseOrder(purchaseOrder: PurchaseOrder)
    
    @Delete
    suspend fun deletePurchaseOrder(purchaseOrder: PurchaseOrder)
    
    @Query("SELECT COUNT(*) FROM purchase_orders WHERE status = 'Pendiente'")
    suspend fun getPendingOrdersCount(): Int
}
