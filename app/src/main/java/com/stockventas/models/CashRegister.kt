package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "cash_registers")
data class CashRegister(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val openingDate: Long = System.currentTimeMillis(),
    val closingDate: Long? = null,
    val openingAmount: Double,
    val expectedClosingAmount: Double = 0.0,
    val actualClosingAmount: Double = 0.0,
    val difference: Double = 0.0,
    val status: String = "ABIERTA", // ABIERTA, CERRADA
    val cashierName: String,
    val notes: String? = null,
    val totalSales: Double = 0.0,
    val totalCashSales: Double = 0.0,
    val totalCardSales: Double = 0.0,
    val totalTransferSales: Double = 0.0,
    val transactionCount: Int = 0
) : Serializable

enum class CashRegisterStatus {
    ABIERTA,
    CERRADA
}

data class CashRegisterSummary(
    val cashRegister: CashRegister,
    val transactions: List<Transaction>
)
