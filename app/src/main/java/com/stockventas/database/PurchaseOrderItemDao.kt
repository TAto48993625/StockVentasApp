package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.PurchaseOrderItem

@Dao
interface PurchaseOrderItemDao {
    
    @Query("SELECT * FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    fun getItemsByOrderId(orderId: Long): LiveData<List<PurchaseOrderItem>>
    
    @Query("SELECT * FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    suspend fun getItemsByOrderIdSync(orderId: Long): List<PurchaseOrderItem>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: PurchaseOrderItem): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<PurchaseOrderItem>)
    
    @Delete
    suspend fun deleteItem(item: PurchaseOrderItem)
    
    @Query("DELETE FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    suspend fun deleteItemsByOrderId(orderId: Long)
}
