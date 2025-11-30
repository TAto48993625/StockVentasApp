package com.stockventas.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val costPrice: Double = 0.0,
    val profitPercentage: Double = 0.0,
    val price: Double,
    val stock: Int,
    val category: String,
    val barcode: String? = null,
    val minStock: Int = 5,
    val supplierId: Long? = null,
    val supplierName: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
