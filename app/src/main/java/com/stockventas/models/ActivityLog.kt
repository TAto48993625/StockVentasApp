package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val username: String,
    val action: ActivityAction,
    val module: String,
    val description: String,
    val details: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val ipAddress: String? = null
) : Serializable

enum class ActivityAction(val displayName: String) {
    // Autenticación
    LOGIN("Inicio de sesión"),
    LOGOUT("Cierre de sesión"),
    FAILED_LOGIN("Intento de login fallido"),
    
    // Productos
    CREATE_PRODUCT("Producto creado"),
    EDIT_PRODUCT("Producto editado"),
    DELETE_PRODUCT("Producto eliminado"),
    
    // Ventas
    CREATE_SALE("Venta realizada"),
    DELETE_SALE("Venta eliminada"),
    
    // Clientes
    CREATE_CUSTOMER("Cliente creado"),
    EDIT_CUSTOMER("Cliente editado"),
    DELETE_CUSTOMER("Cliente eliminado"),
    
    // Caja
    OPEN_CASH_REGISTER("Caja abierta"),
    CLOSE_CASH_REGISTER("Caja cerrada"),
    
    // Backup
    CREATE_BACKUP("Backup creado"),
    RESTORE_BACKUP("Backup restaurado"),
    
    // Usuarios
    CREATE_USER("Usuario creado"),
    EDIT_USER("Usuario editado"),
    DELETE_USER("Usuario eliminado"),
    CHANGE_PASSWORD("Contraseña cambiada"),
    
    // Sistema
    EXPORT_DATA("Datos exportados"),
    IMPORT_DATA("Datos importados"),
    CHANGE_SETTINGS("Configuración modificada"),
    
    // Otros
    OTHER("Otra acción")
}
