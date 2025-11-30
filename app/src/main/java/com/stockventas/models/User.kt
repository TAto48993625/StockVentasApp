package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val password: String, // Será hasheado con SHA-256
    val fullName: String,
    val email: String? = null,
    val role: UserRole,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLogin: Long? = null,
    val createdBy: Long? = null
) : Serializable

enum class UserRole(val displayName: String, val permissions: Set<Permission>) {
    ADMIN("Administrador", Permission.ALL_PERMISSIONS),
    SUPERVISOR("Supervisor", setOf(
        Permission.VIEW_DASHBOARD,
        Permission.VIEW_PRODUCTS,
        Permission.EDIT_PRODUCTS,
        Permission.VIEW_SALES,
        Permission.CREATE_SALES,
        Permission.VIEW_CUSTOMERS,
        Permission.EDIT_CUSTOMERS,
        Permission.VIEW_REPORTS,
        Permission.VIEW_ANALYTICS,
        Permission.MANAGE_CASH_REGISTER,
        Permission.VIEW_SUPPLIERS,
        Permission.VIEW_ACTIVITY_LOG
    )),
    VENDEDOR("Vendedor", setOf(
        Permission.VIEW_DASHBOARD,
        Permission.VIEW_PRODUCTS,
        Permission.CREATE_SALES,
        Permission.VIEW_SALES,
        Permission.VIEW_CUSTOMERS,
        Permission.MANAGE_CASH_REGISTER
    ))
}

enum class Permission {
    // Dashboard
    VIEW_DASHBOARD,
    
    // Productos
    VIEW_PRODUCTS,
    CREATE_PRODUCTS,
    EDIT_PRODUCTS,
    DELETE_PRODUCTS,
    
    // Ventas
    VIEW_SALES,
    CREATE_SALES,
    DELETE_SALES,
    
    // Clientes
    VIEW_CUSTOMERS,
    CREATE_CUSTOMERS,
    EDIT_CUSTOMERS,
    DELETE_CUSTOMERS,
    
    // Reportes y Analytics
    VIEW_REPORTS,
    VIEW_ANALYTICS,
    EXPORT_DATA,
    
    // Proveedores
    VIEW_SUPPLIERS,
    MANAGE_SUPPLIERS,
    
    // Órdenes de compra
    VIEW_PURCHASE_ORDERS,
    MANAGE_PURCHASE_ORDERS,
    
    // Caja
    MANAGE_CASH_REGISTER,
    VIEW_CASH_REGISTER,
    
    // Backups
    CREATE_BACKUP,
    RESTORE_BACKUP,
    
    // Usuarios (solo Admin)
    MANAGE_USERS,
    VIEW_ACTIVITY_LOG,
    
    // Configuración
    MANAGE_SETTINGS;
    
    companion object {
        val ALL_PERMISSIONS = Permission.values().toSet()
    }
}
