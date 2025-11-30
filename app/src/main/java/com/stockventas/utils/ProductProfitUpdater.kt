package com.stockventas.utils

import com.stockventas.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Utilidad para recalcular la ganancia de todos los productos
 */
class ProductProfitUpdater {
    
    companion object {
        /**
         * Recalcula el porcentaje de ganancia para todos los productos
         * que tienen profitPercentage en 0 pero tienen costo y precio válidos
         */
        suspend fun recalculateAllProductProfits(database: AppDatabase): Int = withContext(Dispatchers.IO) {
            val products = database.productDao().getAllProductsList()
            var updatedCount = 0
            
            products.forEach { product ->
                // Recalcular si el porcentaje está en 0 pero hay costo y precio válidos
                if (product.profitPercentage == 0.0 && product.costPrice > 0 && product.price > 0) {
                    val percentage = ((product.price - product.costPrice) / product.costPrice) * 100
                    
                    val updatedProduct = product.copy(
                        profitPercentage = percentage
                    )
                    
                    database.productDao().updateProduct(updatedProduct)
                    updatedCount++
                } else if (product.profitPercentage == 0.0 && product.costPrice == 0.0 && product.price > 0) {
                    // Si no hay costo, calcular 100% de ganancia
                    val updatedProduct = product.copy(
                        profitPercentage = 100.0
                    )
                    
                    database.productDao().updateProduct(updatedProduct)
                    updatedCount++
                }
            }
            
            updatedCount
        }
    }
}
