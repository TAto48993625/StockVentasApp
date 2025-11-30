package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "purchase_orders")
data class PurchaseOrder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val supplierId: Long,
    val supplierName: String,
    val orderNumber: String,
    val totalAmount: Double,
    val status: String = "Pendiente", // Pendiente, Recibida, Cancelada
    val notes: String? = null,
    val orderDate: Long = System.currentTimeMillis(),
    val receivedDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
