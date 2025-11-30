package com.stockventas.ui.products

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stockventas.database.ProductDao
import com.stockventas.models.Product
import kotlinx.coroutines.launch

class ProductViewModel(
    private val productDao: ProductDao,
    private val context: Context
) : ViewModel() {
    
    val allProducts: LiveData<List<Product>> = productDao.getAllProducts()
    val lowStockProducts: LiveData<List<Product>> = productDao.getLowStockProducts()
    
    fun insert(product: Product) = viewModelScope.launch {
        productDao.insertProduct(product)
    }
    
    fun update(product: Product) = viewModelScope.launch {
        productDao.updateProduct(product)
    }
    
    fun delete(product: Product) = viewModelScope.launch {
        productDao.deleteProduct(product)
    }
}

class ProductViewModelFactory(
    private val productDao: ProductDao,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(productDao, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
