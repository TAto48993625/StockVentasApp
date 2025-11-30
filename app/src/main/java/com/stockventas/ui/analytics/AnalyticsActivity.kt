package com.stockventas.ui.analytics

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.chip.Chip
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.databinding.ActivityAnalyticsBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AnalyticsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAnalyticsBinding
    private lateinit var database: AppDatabase
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "AR"))
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnalyticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        database = AppDatabase.getDatabase(this)
        
        setupToolbar()
        setupPeriodSelector()
        
        loadAnalytics(getPeriodRange(Period.TODAY))
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    
    private fun setupPeriodSelector() {
        binding.chipGroupPeriod.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val period = when (checkedIds[0]) {
                    R.id.chipToday -> Period.TODAY
                    R.id.chipWeek -> Period.WEEK
                    R.id.chipMonth -> Period.MONTH
                    else -> Period.TODAY
                }
                loadAnalytics(getPeriodRange(period))
            }
        }
    }
    
    private fun getPeriodRange(period: Period): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.timeInMillis
        
        when (period) {
            Period.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
            Period.WEEK -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
            }
            Period.MONTH -> {
                calendar.add(Calendar.MONTH, -1)
            }
        }
        
        val startDate = calendar.timeInMillis
        return Pair(startDate, endDate)
    }
    
    private fun loadAnalytics(dateRange: Pair<Long, Long>) {
        lifecycleScope.launch {
            val (startDate, endDate) = dateRange
            
            val totalSales = database.transactionDao().getTotalSales(startDate, endDate) ?: 0.0
            val totalProfit = database.transactionDao().getTotalProfit(startDate, endDate) ?: 0.0
            val transactionCount = database.transactionDao().getTransactionCount(startDate, endDate)
            
            binding.tvTotalSales.text = currencyFormat.format(totalSales)
            binding.tvTotalProfit.text = currencyFormat.format(totalProfit)
            binding.tvTransactionCount.text = "$transactionCount transacciones"
            
            val profitMargin = if (totalSales > 0) {
                (totalProfit / totalSales * 100).toInt()
            } else 0
            binding.tvProfitMargin.text = "$profitMargin% margen"
            
            loadSalesChart(startDate, endDate)
            loadTopProductsChart(startDate, endDate)
            loadPaymentMethodChart(startDate, endDate)
            loadProductDistributionChart(startDate, endDate)
            loadPeriodComparison(startDate, endDate)
        }
    }
    
    private suspend fun loadSalesChart(startDate: Long, endDate: Long) {
        val dailySales = database.transactionDao().getDailySales(startDate, endDate)
        
        if (dailySales.isEmpty()) {
            binding.lineChartSales.clear()
            binding.lineChartSales.setNoDataText("No hay datos para este período")
            return
        }
        
        val salesEntries = mutableListOf<Entry>()
        val profitEntries = mutableListOf<Entry>()
        val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
        val labels = mutableListOf<String>()
        
        dailySales.forEachIndexed { index, stat ->
            salesEntries.add(Entry(index.toFloat(), stat.totalSales.toFloat()))
            profitEntries.add(Entry(index.toFloat(), stat.totalProfit.toFloat()))
            labels.add(dateFormat.format(Date(stat.date)))
        }
        
        val salesDataSet = LineDataSet(salesEntries, "Ventas").apply {
            color = Color.parseColor("#4CAF50")
            setCircleColor(Color.parseColor("#4CAF50"))
            setCircleHoleColor(Color.WHITE)
            lineWidth = 4f // ✨ Líneas más gruesas - Más moderno
            circleRadius = 7f // ✨ Círculos más grandes
            circleHoleRadius = 4f
            valueTextSize = 11f
            valueTextColor = Color.parseColor("#212121")
            setDrawValues(true)
            mode = LineDataSet.Mode.CUBIC_BEZIER // Líneas suaves
            cubicIntensity = 0.15f // Suavidad moderada
            setDrawFilled(true)
            fillColor = Color.parseColor("#4CAF50")
            fillAlpha = 40 // Relleno más sutil
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return if (value > 1000) "${(value / 1000).toInt()}K" else value.toInt().toString()
                }
            }
        }
        
        val profitDataSet = LineDataSet(profitEntries, "Ganancia").apply {
            color = Color.parseColor("#2196F3")
            setCircleColor(Color.parseColor("#2196F3"))
            setCircleHoleColor(Color.WHITE)
            lineWidth = 4f // ✨ Líneas más gruesas
            circleRadius = 7f // ✨ Círculos más grandes
            circleHoleRadius = 4f
            valueTextSize = 11f
            valueTextColor = Color.parseColor("#212121")
            setDrawValues(true)
            mode = LineDataSet.Mode.CUBIC_BEZIER // Líneas suaves
            cubicIntensity = 0.15f
            setDrawFilled(true)
            fillColor = Color.parseColor("#2196F3")
            fillAlpha = 25 // Relleno más sutil
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return if (value > 1000) "${(value / 1000).toInt()}K" else value.toInt().toString()
                }
            }
        }
        
        val lineData = LineData(salesDataSet, profitDataSet)
        
        binding.lineChartSales.apply {
            data = lineData
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            legend.textColor = Color.parseColor("#212121")
            legend.verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.TOP
            
            // ✨ Sin fondo de cuadrícula - diseño limpio
            setDrawGridBackground(false)
            setDrawBorders(false)
            
            setDrawMarkers(true)
            setTouchEnabled(true)
            setDragEnabled(true)
            setScaleEnabled(false)
            setPinchZoom(false)
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false) // ✨ Sin cuadrícula vertical
                setDrawAxisLine(true)
                granularity = 1f
                textSize = 10f
                textColor = Color.parseColor("#757575")
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return if (value.toInt() in labels.indices) {
                            labels[value.toInt()]
                        } else ""
                    }
                }
            }
            
            axisLeft.apply {
                setDrawGridLines(false) // ✨ SIN LÍNEAS DE CUADRÍCULA - Más moderno
                setDrawAxisLine(true)
                textSize = 10f
                textColor = Color.parseColor("#757575")
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return if (value > 1000) "${(value / 1000).toInt()}K" else value.toInt().toString()
                    }
                }
            }
            
            axisRight.isEnabled = false
            
            // Animación más suave
            animateXY(1200, 1200)
            invalidate()
        }
    }
    
    private suspend fun loadTopProductsChart(startDate: Long, endDate: Long) {
        val topProducts = database.saleDao().getTopSellingProducts(startDate, endDate)
        
        if (topProducts.isEmpty()) {
            binding.barChartProducts.clear()
            binding.barChartProducts.setNoDataText("No hay datos para este período")
            return
        }
        
        val entries = mutableListOf<BarEntry>()
        val labels = mutableListOf<String>()
        
        topProducts.take(5).forEachIndexed { index, product ->
            entries.add(BarEntry(index.toFloat(), product.totalQuantity.toFloat()))
            labels.add(product.productName)
        }
        
        val dataSet = BarDataSet(entries, "Cantidad Vendida").apply {
            colors = listOf(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3"),
                Color.parseColor("#FF9800"),
                Color.parseColor("#9C27B0"),
                Color.parseColor("#F44336")
            )
            valueTextSize = 12f
            valueTextColor = Color.BLACK
            // Barras más anchas y modernas
            highLightAlpha = 255
        }
        
        val barData = BarData(dataSet).apply {
            // Barras más gruesas (más moderno)
            barWidth = 0.7f
        }
        
        binding.barChartProducts.apply {
            data = barData
            description.isEnabled = false
            legend.isEnabled = false
            
            // Sin líneas de cuadrícula - diseño limpio
            setDrawGridBackground(false)
            setDrawBorders(false)
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false) // Sin cuadrícula
                setDrawAxisLine(true)
                granularity = 1f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return if (value.toInt() in labels.indices) {
                            labels[value.toInt()]
                        } else ""
                    }
                }
                labelRotationAngle = -45f
                textSize = 11f
            }
            
            axisLeft.apply {
                setDrawGridLines(false) // ✨ SIN LÍNEAS DE CUADRÍCULA - Más limpio
                setDrawAxisLine(true)
                granularity = 1f
                textSize = 10f
            }
            
            axisRight.isEnabled = false
            
            // Animación más fluida
            animateY(800)
            invalidate()
        }
    }
    
    private suspend fun loadPaymentMethodChart(startDate: Long, endDate: Long) {
        val paymentStats = database.transactionDao().getSalesByPaymentMethod(startDate, endDate)
        
        if (paymentStats.isEmpty()) {
            binding.pieChartPayment.clear()
            binding.pieChartPayment.setNoDataText("No hay datos para este período")
            return
        }
        
        val entries = mutableListOf<PieEntry>()
        
        paymentStats.forEach { stat ->
            entries.add(PieEntry(stat.total.toFloat(), stat.paymentMethod))
        }
        
        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3"),
                Color.parseColor("#FF9800")
            )
            valueTextSize = 11f
            valueTextColor = Color.parseColor("#212121") // ✨ Negro en lugar de blanco
            sliceSpace = 4f // Más separación entre sectores
            selectionShift = 8f // Efecto al seleccionar
        }
        
        val pieData = PieData(dataSet).apply {
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return currencyFormat.format(value.toDouble())
                }
            })
        }
        
        // Calcular total para mostrar en el centro
        val total = paymentStats.sumOf { it.total }
        
        binding.pieChartPayment.apply {
            data = pieData
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            legend.textColor = Color.parseColor("#212121")
            
            setDrawEntryLabels(true)
            setEntryLabelColor(Color.parseColor("#212121"))
            setEntryLabelTextSize(11f)
            
            // ✨ Agujero más grande - Diseño moderno tipo donut
            holeRadius = 55f
            transparentCircleRadius = 60f
            setHoleColor(Color.TRANSPARENT)
            
            // ✨ Texto en el centro del donut - TOTAL en grande
            setDrawCenterText(true)
            centerText = "TOTAL\n${currencyFormat.format(total)}"
            setCenterTextSize(16f)
            setCenterTextColor(Color.parseColor("#212121")) // Negro, no blanco
            
            setTouchEnabled(true)
            setHighlightPerTapEnabled(true)
            
            // Animación rotacional más elegante
            animateY(800)
            invalidate()
        }
    }
    
    private suspend fun loadProductDistributionChart(startDate: Long, endDate: Long) {
        val topProducts = database.saleDao().getTopSellingProducts(startDate, endDate)
        
        if (topProducts.isEmpty()) {
            binding.pieChartProducts.clear()
            binding.pieChartProducts.setNoDataText("No hay datos para este período")
            return
        }
        
        val entries = mutableListOf<PieEntry>()
        val colors = mutableListOf<Int>()
        
        val colorPalette = listOf(
            Color.parseColor("#FF6B6B"),
            Color.parseColor("#4ECDC4"),
            Color.parseColor("#45B7D1"),
            Color.parseColor("#FFA07A"),
            Color.parseColor("#98D8C8"),
            Color.parseColor("#F7DC6F"),
            Color.parseColor("#BB8FCE"),
            Color.parseColor("#85C1E2")
        )
        
        topProducts.take(8).forEachIndexed { index, product ->
            entries.add(PieEntry(product.totalQuantity.toFloat(), product.productName))
            colors.add(colorPalette[index % colorPalette.size])
        }
        
        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            valueTextSize = 11f
            valueTextColor = Color.parseColor("#212121") // ✨ Negro en lugar de blanco
            sliceSpace = 3f // Más separación
            selectionShift = 7f // Efecto al tocar
        }
        
        val pieData = PieData(dataSet).apply {
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "${value.toInt()} unid"
                }
            })
        }
        
        binding.pieChartProducts.apply {
            data = pieData
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 11f
            legend.textColor = Color.parseColor("#212121")
            
            setDrawEntryLabels(false)
            
            // ✨ Donut más grande y moderno
            holeRadius = 50f
            transparentCircleRadius = 55f
            setHoleColor(Color.TRANSPARENT)
            
            // ✨ Texto central más visible
            setDrawCenterText(true)
            centerText = "TOP\nPRODUCTOS"
            setCenterTextSize(15f)
            setCenterTextColor(Color.parseColor("#212121")) // Negro
            
            setTouchEnabled(true)
            setHighlightPerTapEnabled(true)
            
            // Animación más elegante
            animateY(800)
            invalidate()
        }
    }
    
    private suspend fun loadPeriodComparison(startDate: Long, endDate: Long) {
        val periodDuration = endDate - startDate
        val previousStartDate = startDate - periodDuration
        val previousEndDate = startDate
        
        val currentSales = database.transactionDao().getTotalSales(startDate, endDate) ?: 0.0
        val currentProfit = database.transactionDao().getTotalProfit(startDate, endDate) ?: 0.0
        val currentTransactions = database.transactionDao().getTransactionCount(startDate, endDate)
        
        val previousSales = database.transactionDao().getTotalSales(previousStartDate, previousEndDate) ?: 0.0
        val previousProfit = database.transactionDao().getTotalProfit(previousStartDate, previousEndDate) ?: 0.0
        val previousTransactions = database.transactionDao().getTransactionCount(previousStartDate, previousEndDate)
        
        binding.tvCurrentSales.text = currencyFormat.format(currentSales)
        binding.tvCurrentProfit.text = currencyFormat.format(currentProfit)
        binding.tvCurrentTransactions.text = "$currentTransactions"
        
        val averageTicket = if (currentTransactions > 0) currentSales / currentTransactions else 0.0
        val previousAverageTicket = if (previousTransactions > 0) previousSales / previousTransactions else 0.0
        binding.tvAverageTicket.text = currencyFormat.format(averageTicket)
        
        val salesChange = calculatePercentageChange(previousSales, currentSales)
        val profitChange = calculatePercentageChange(previousProfit, currentProfit)
        val transactionsChange = calculatePercentageChange(previousTransactions.toDouble(), currentTransactions.toDouble())
        val averageChange = calculatePercentageChange(previousAverageTicket, averageTicket)
        
        binding.tvSalesChange.text = formatChange(salesChange)
        binding.tvProfitChange.text = formatChange(profitChange)
        binding.tvTransactionsChange.text = formatChange(transactionsChange)
        binding.tvAverageChange.text = formatChange(averageChange)
        
        binding.tvSalesChange.setTextColor(getChangeColor(salesChange))
        binding.tvProfitChange.setTextColor(getChangeColor(profitChange))
        binding.tvTransactionsChange.setTextColor(getChangeColor(transactionsChange))
        binding.tvAverageChange.setTextColor(getChangeColor(averageChange))
    }
    
    private fun calculatePercentageChange(previous: Double, current: Double): Double {
        return if (previous > 0) {
            ((current - previous) / previous * 100)
        } else if (current > 0) {
            100.0
        } else {
            0.0
        }
    }
    
    private fun formatChange(change: Double): String {
        val symbol = if (change >= 0) "▲" else "▼"
        val sign = if (change >= 0) "+" else ""
        return "$symbol $sign${String.format("%.1f", change)}%"
    }
    
    private fun getChangeColor(change: Double): Int {
        return when {
            change > 0 -> Color.parseColor("#4CAF50")
            change < 0 -> Color.parseColor("#F44336")
            else -> Color.parseColor("#666666")
        }
    }
    
    enum class Period {
        TODAY, WEEK, MONTH
    }
}
