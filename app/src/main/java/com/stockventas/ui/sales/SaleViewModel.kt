package com.stockventas.ui.sales

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stockventas.database.ProductDao
import com.stockventas.database.SaleDao
import com.stockventas.models.Sale
import kotlinx.coroutines.launch

class SaleViewModel(
    private val saleDao: SaleDao,
    private val productDao: ProductDao
) : ViewModel() {
    
    val allSales: LiveData<List<Sale>> = saleDao.getAllSales()
    
    fun insertSale(sale: Sale) = viewModelScope.launch {
        val product = productDao.getProductById(sale.productId)
        if (product != null) {
            val saleWithProfit = sale.copy(
                unitCost = product.costPrice,
                totalCost = product.costPrice * sale.quantity,
                profit = (sale.unitPrice - product.costPrice) * sale.quantity
            )
            saleDao.insertSale(saleWithProfit)
            productDao.decreaseStock(sale.productId, sale.quantity)
        }
    }
    
    suspend fun getProduct(productId: Long) = productDao.getProductById(productId)
}

class SaleViewModelFactory(
    private val saleDao: SaleDao,
    private val productDao: ProductDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SaleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SaleViewModel(saleDao, productDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
