package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val totalPurchases: Double = 0.0,
    val purchaseCount: Int = 0,
    val lastPurchaseDate: Long? = null,
    val currentBalance: Double = 0.0, // Saldo actual de cuenta corriente
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
