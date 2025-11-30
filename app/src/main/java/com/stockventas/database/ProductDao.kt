package com.stockventas.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.stockventas.models.Product

@Dao
interface ProductDao {
    
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): LiveData<List<Product>>
    
    @Query("SELECT * FROM products ORDER BY name ASC")
    suspend fun getAllProductsList(): List<Product>
    
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(productId: Long): Product?
    
    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): Product?
    
    @Query("SELECT * FROM products WHERE name = :name LIMIT 1")
    suspend fun getProductByName(name: String): Product?
    
    @Query("SELECT * FROM products WHERE stock <= minStock AND minStock > 0")
    fun getLowStockProducts(): LiveData<List<Product>>
    
    @Query("SELECT * FROM products WHERE stock <= minStock AND minStock > 0")
    suspend fun getLowStockProductsList(): List<Product>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long
    
    @Update
    suspend fun updateProduct(product: Product)
    
    @Delete
    suspend fun deleteProduct(product: Product)
    
    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :productId")
    suspend fun decreaseStock(productId: Long, quantity: Int)
    
    @Query("UPDATE products SET stock = stock + :quantity WHERE id = :productId")
    suspend fun increaseStock(productId: Long, quantity: Int)
    
    @Query("UPDATE products SET costPrice = :costPrice, price = :price, profitPercentage = :profitPercentage WHERE id = :productId")
    suspend fun updateProductPrices(productId: Long, costPrice: Double, price: Double, profitPercentage: Double)
    
    @Query("SELECT * FROM products WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteProducts(): LiveData<List<Product>>
    
    @Query("UPDATE products SET isFavorite = :isFavorite WHERE id = :productId")
    suspend fun toggleFavorite(productId: Long, isFavorite: Boolean)
    
    // Optimizaciones para sincronización
    @Query("SELECT * FROM products WHERE createdAt > :lastSyncTime ORDER BY createdAt ASC")
    suspend fun getProductsModifiedAfter(lastSyncTime: Long): List<Product>
    
    @Query("SELECT * FROM products WHERE name = :name AND price = :price LIMIT 1")
    suspend fun findProductByNameAndPrice(name: String, price: Double): Product?
    
    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int
}
