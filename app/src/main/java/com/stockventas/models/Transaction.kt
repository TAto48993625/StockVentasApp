package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val totalAmount: Double,
    val totalCost: Double,
    val totalProfit: Double,
    val paymentMethod: String = "Efectivo",
    val itemCount: Int,
    val discountPercentage: Double = 0.0,
    val discountAmount: Double = 0.0,
    val finalAmount: Double = totalAmount,
    val amountPaid: Double = finalAmount,
    val changeAmount: Double = 0.0,
    val date: Long = System.currentTimeMillis(),
    val customerName: String? = null,
    val customerId: Long? = null
) : Serializable
