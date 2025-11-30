package com.stockventas

import android.app.Application
import com.stockventas.utils.StockNotificationScheduler

class StockVentasApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Inicializar verificación diaria de stock
        StockNotificationScheduler.scheduleStockCheck(this)
    }
}
