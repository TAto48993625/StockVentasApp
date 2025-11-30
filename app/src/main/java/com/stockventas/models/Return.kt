package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "returns")
data class Return(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transactionId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val returnAmount: Double,
    val reason: String,
    val status: String = "APROBADA",
    val date: Long = System.currentTimeMillis(),
    val notes: String? = null
) : Serializable

enum class ReturnStatus {
    PENDIENTE,
    APROBADA,
    RECHAZADA
}

enum class ReturnReason(val displayName: String) {
    DEFECTUOSO("Producto defectuoso"),
    NO_SATISFECHO("Cliente no satisfecho"),
    ERROR_PEDIDO("Error en el pedido"),
    PRODUCTO_EQUIVOCADO("Producto equivocado"),
    OTRO("Otro motivo")
}
