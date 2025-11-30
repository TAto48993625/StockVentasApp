package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitCost: Double = 0.0,
    val unitPrice: Double,
    val totalCost: Double = 0.0,
    val totalPrice: Double,
    val profit: Double = 0.0,
    val paymentMethod: String = "Efectivo",
    val date: Long = System.currentTimeMillis(),
    val customerName: String? = null
) : Serializable
