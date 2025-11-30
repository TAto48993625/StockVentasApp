package com.stockventas.ui.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Transaction
import com.stockventas.database.ProductDao
import com.stockventas.database.SaleDao
import com.stockventas.database.TransactionDao
import com.stockventas.models.Sale
import kotlinx.coroutines.launch

class POSViewModel(
    private val productDao: ProductDao,
    private val saleDao: SaleDao,
    private val transactionDao: TransactionDao
) : ViewModel() {
    
    val allProducts = productDao.getAllProducts()
    val favoriteProducts = productDao.getFavoriteProducts()
    
    suspend fun getProductByBarcode(barcode: String) = productDao.getProductByBarcode(barcode)
    
    suspend fun getProductById(productId: Long) = productDao.getProductById(productId)
    
    fun processSale(transaction: com.stockventas.models.Transaction, sales: List<Sale>) = viewModelScope.launch {
        // Insertar transacción
        transactionDao.insertTransaction(transaction)
        
        // Insertar cada venta individual y actualizar stock
        sales.forEach { sale ->
            saleDao.insertSale(sale)
            
            // Solo descontar stock si NO es un producto temporal (ID > 0)
            if (sale.productId > 0) {
                productDao.decreaseStock(sale.productId, sale.quantity)
            }
        }
    }
}

class POSViewModelFactory(
    private val productDao: ProductDao,
    private val saleDao: SaleDao,
    private val transactionDao: TransactionDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(POSViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return POSViewModel(productDao, saleDao, transactionDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
