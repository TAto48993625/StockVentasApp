package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "account_payments")
data class AccountPayment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long,
    val customerName: String,
    val amount: Double,
    val paymentMethod: String = "Efectivo", // Efectivo, Transferencia, etc.
    val notes: String? = null,
    val createdBy: String = "Sistema",
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
