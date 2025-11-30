package com.stockventas.ui.suppliers

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stockventas.database.SupplierDao
import com.stockventas.models.Supplier
import kotlinx.coroutines.launch

class SupplierViewModel(private val supplierDao: SupplierDao) : ViewModel() {
    
    val allSuppliers: LiveData<List<Supplier>> = supplierDao.getAllSuppliers()
    
    fun insert(supplier: Supplier) = viewModelScope.launch {
        supplierDao.insertSupplier(supplier)
    }
    
    fun update(supplier: Supplier) = viewModelScope.launch {
        supplierDao.updateSupplier(supplier)
    }
    
    fun delete(supplier: Supplier) = viewModelScope.launch {
        supplierDao.deleteSupplier(supplier)
    }
}

class SupplierViewModelFactory(private val supplierDao: SupplierDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SupplierViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SupplierViewModel(supplierDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
