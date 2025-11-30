package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "purchase_order_items")
data class PurchaseOrderItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val purchaseOrderId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitCost: Double,
    val totalCost: Double
) : Serializable
