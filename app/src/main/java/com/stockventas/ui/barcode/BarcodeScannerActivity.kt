package com.stockventas.ui.barcode

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.models.Product
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class BarcodeScannerActivity : AppCompatActivity() {
    
    private lateinit var previewView: PreviewView
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var cardCounter: MaterialCardView
    private lateinit var tvCounter: TextView
    private lateinit var btnFinish: ExtendedFloatingActionButton
    private var camera: Camera? = null
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
    
    // Modo continuo
    private var isContinuousMode = false
    private var scannedCount = 0
    private val scannedProducts = mutableListOf<Product>()
    
    companion object {
        const val EXTRA_BARCODE_RESULT = "barcode_result"
        const val EXTRA_CONTINUOUS_MODE = "continuous_mode"
        const val EXTRA_SCANNED_PRODUCTS = "scanned_products"
        private const val CAMERA_PERMISSION_CODE = 100
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barcode_scanner)
        
        // Verificar si viene en modo continuo
        isContinuousMode = intent.getBooleanExtra(EXTRA_CONTINUOUS_MODE, false)
        
        supportActionBar?.apply {
            title = if (isContinuousMode) "Escaneo Continuo" else "Escanear Código"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
        
        previewView = findViewById(R.id.previewView)
        cardCounter = findViewById(R.id.cardCounter)
        tvCounter = findViewById(R.id.tvCounter)
        btnFinish = findViewById(R.id.btnFinish)
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        // Botón "Terminar" siempre visible (arriba)
        findViewById<ExtendedFloatingActionButton>(R.id.btnFinishScanning).setOnClickListener {
            if (isContinuousMode) {
                finishBatchScanning()
            } else {
                // En modo simple, solo cierra
                finish()
            }
        }
        
        // Configurar UI según el modo
        if (isContinuousMode) {
            cardCounter.visibility = View.VISIBLE
            btnFinish.visibility = View.VISIBLE
            updateCounter()
        }
        
        findViewById<FloatingActionButton>(R.id.btnBack).setOnClickListener {
            finish()
        }
        
        btnFinish.setOnClickListener {
            finishBatchScanning()
        }
        
        if (checkCameraPermission()) {
            startCamera()
        } else {
            requestCameraPermission()
        }
    }
    
    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_CODE
        )
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera()
            } else {
                Toast.makeText(this, "Permiso de cámara requerido", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
    
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
            
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, BarcodeAnalyzer { barcode ->
                        returnBarcodeResult(barcode)
                    })
                }
            
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            
            try {
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Toast.makeText(this, "Error al iniciar cámara", Toast.LENGTH_SHORT).show()
            }
            
        }, ContextCompat.getMainExecutor(this))
    }
    
    private fun returnBarcodeResult(barcode: String) {
        if (isContinuousMode) {
            // Modo continuo: procesar sin cerrar
            processBarcodeInBackground(barcode)
        } else {
            // Modo simple: devolver resultado y cerrar
            val resultIntent = Intent()
            resultIntent.putExtra(EXTRA_BARCODE_RESULT, barcode)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
    
    private fun processBarcodeInBackground(barcode: String) {
        lifecycleScope.launch {
            try {
                val product = AppDatabase.getDatabase(this@BarcodeScannerActivity)
                    .productDao()
                    .getProductByBarcode(barcode)
                
                if (product != null) {
                    // Producto encontrado
                    playBeepSound()
                    scannedProducts.add(product)
                    scannedCount++
                    updateCounter()
                    showProductAddedFeedback(product)
                } else {
                    // Producto no encontrado
                    playErrorSound()
                    showProductNotFoundFeedback(barcode)
                }
            } catch (e: Exception) {
                showErrorFeedback("Error: ${e.message}")
            }
        }
    }
    
    private fun playBeepSound() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
    }
    
    private fun playErrorSound() {
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
    }
    
    private fun updateCounter() {
        runOnUiThread {
            tvCounter.text = scannedCount.toString()
        }
    }
    
    private fun showProductAddedFeedback(product: Product) {
        runOnUiThread {
            val message = "✓ ${product.name} - Stock: ${product.stock}"
            Snackbar.make(previewView, message, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(getColor(R.color.success))
                .setTextColor(getColor(android.R.color.white))
                .show()
        }
    }
    
    private fun showProductNotFoundFeedback(barcode: String) {
        runOnUiThread {
            Snackbar.make(previewView, "⚠️ Código $barcode no encontrado", Snackbar.LENGTH_SHORT)
                .setBackgroundTint(getColor(R.color.warning))
                .setTextColor(getColor(android.R.color.white))
                .show()
        }
    }
    
    private fun showErrorFeedback(message: String) {
        runOnUiThread {
            Snackbar.make(previewView, message, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(getColor(R.color.error))
                .setTextColor(getColor(android.R.color.white))
                .show()
        }
    }
    
    private fun finishBatchScanning() {
        if (scannedProducts.isEmpty()) {
            Toast.makeText(this, "No se escanearon productos", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        val resultIntent = Intent()
        resultIntent.putExtra(EXTRA_SCANNED_PRODUCTS, ArrayList(scannedProducts))
        setResult(RESULT_OK, resultIntent)
        finish()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        toneGenerator.release()
        cameraExecutor.shutdown()
    }
    
    private inner class BarcodeAnalyzer(
        private val onBarcodeDetected: (String) -> Unit
    ) : ImageAnalysis.Analyzer {
        
        private val scanner = BarcodeScanning.getClient()
        private var isProcessing = false
        private var lastScannedBarcode = ""
        private var lastScanTime = 0L
        private val SCAN_COOLDOWN_MS = 1000L // 1 segundo entre escaneos del mismo código
        
        @androidx.camera.core.ExperimentalGetImage
        override fun analyze(imageProxy: ImageProxy) {
            val mediaImage = imageProxy.image
            if (mediaImage != null && !isProcessing) {
                isProcessing = true
                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        for (barcode in barcodes) {
                            when (barcode.valueType) {
                                Barcode.TYPE_TEXT,
                                Barcode.TYPE_PRODUCT,
                                Barcode.TYPE_ISBN -> {
                                    barcode.rawValue?.let { value ->
                                        val currentTime = System.currentTimeMillis()
                                        
                                        // En modo continuo, evitar escanear el mismo código repetidamente
                                        if (isContinuousMode) {
                                            if (value != lastScannedBarcode || 
                                                (currentTime - lastScanTime) > SCAN_COOLDOWN_MS) {
                                                lastScannedBarcode = value
                                                lastScanTime = currentTime
                                                runOnUiThread {
                                                    onBarcodeDetected(value)
                                                }
                                            }
                                        } else {
                                            runOnUiThread {
                                                onBarcodeDetected(value)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .addOnFailureListener {
                        isProcessing = false
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
                        isProcessing = false
                    }
            } else {
                imageProxy.close()
            }
        }
    }
}
