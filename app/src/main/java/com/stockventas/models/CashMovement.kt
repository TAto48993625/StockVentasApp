package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "cash_movements")
data class CashMovement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cashRegisterId: Long,           // A qué caja pertenece
    val type: MovementType,             // ENTRADA o SALIDA
    val category: String,               // Categoría del movimiento
    val amount: Double,                 // Monto
    val description: String,            // Descripción detallada
    val date: Long = System.currentTimeMillis(),  // Fecha/hora
    val createdBy: String,              // Usuario que lo registró
    val receipt: String? = null         // Referencia/número de recibo (opcional)
) : Serializable

enum class MovementType(val displayName: String) {
    ENTRADA("Entrada"),
    SALIDA("Salida")
}

// Categorías predefinidas para movimientos
object MovementCategories {
    // Salidas
    const val PROVEEDOR = "Pago a Proveedor"
    const val SERVICIO_LUZ = "Servicio - Luz"
    const val SERVICIO_AGUA = "Servicio - Agua"
    const val SERVICIO_INTERNET = "Servicio - Internet"
    const val SERVICIO_TELEFONO = "Servicio - Teléfono"
    const val COMIDA = "Comida y Bebida"
    const val TRANSPORTE = "Transporte"
    const val MANTENIMIENTO = "Mantenimiento"
    const val RETIRO_DUENO = "Retiro del Dueño"
    const val DEPOSITO_BANCO = "Depósito al Banco"
    const val IMPUESTOS = "Impuestos"
    const val SALARIO = "Salario/Pago Personal"
    const val OTROS_GASTOS = "Otros Gastos"
    
    // Entradas
    const val DEPOSITO_INICIAL = "Depósito Inicial"
    const val DEPOSITO_ADICIONAL = "Depósito Adicional"
    const val PRESTAMO = "Préstamo/Adelanto"
    const val DEVOLUCION = "Devolución de Gasto"
    const val AJUSTE_POSITIVO = "Ajuste Positivo"
    const val OTROS_INGRESOS = "Otros Ingresos"
    
    fun getSalidasCategories(): List<String> {
        return listOf(
            PROVEEDOR,
            SERVICIO_LUZ,
            SERVICIO_AGUA,
            SERVICIO_INTERNET,
            SERVICIO_TELEFONO,
            COMIDA,
            TRANSPORTE,
            MANTENIMIENTO,
            RETIRO_DUENO,
            DEPOSITO_BANCO,
            IMPUESTOS,
            SALARIO,
            OTROS_GASTOS
        )
    }
    
    fun getEntradasCategories(): List<String> {
        return listOf(
            DEPOSITO_INICIAL,
            DEPOSITO_ADICIONAL,
            PRESTAMO,
            DEVOLUCION,
            AJUSTE_POSITIVO,
            OTROS_INGRESOS
        )
    }
}

// Resumen de movimientos de una caja
data class CashMovementsSummary(
    val totalEntradas: Double,
    val totalSalidas: Double,
    val movementsByCategory: Map<String, Double>,
    val movements: List<CashMovement>
)
