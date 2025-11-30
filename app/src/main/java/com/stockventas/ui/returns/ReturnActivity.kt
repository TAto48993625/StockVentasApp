package com.stockventas.ui.returns

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.models.Return
import com.stockventas.models.ReturnReason
import com.stockventas.models.Transaction
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReturnActivity : AppCompatActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var adapter: ReturnAdapter
    
    private lateinit var etSearchTransaction: TextInputEditText
    private lateinit var btnSearch: MaterialButton
    private lateinit var cardTransactionInfo: MaterialCardView
    private lateinit var tvTransactionId: TextView
    private lateinit var tvTransactionDate: TextView
    private lateinit var tvTransactionTotal: TextView
    private lateinit var tvPaymentMethod: TextView
    private lateinit var btnProcessReturn: MaterialButton
    private lateinit var rvReturns: RecyclerView
    
    private var currentTransaction: Transaction? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_return)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "🔄 Devoluciones"
        
        database = AppDatabase.getDatabase(this)
        
        initViews()
        setupRecyclerView()
        loadReturns()
    }
    
    private fun initViews() {
        etSearchTransaction = findViewById(R.id.etSearchTransaction)
        btnSearch = findViewById(R.id.btnSearch)
        cardTransactionInfo = findViewById(R.id.cardTransactionInfo)
        tvTransactionId = findViewById(R.id.tvTransactionId)
        tvTransactionDate = findViewById(R.id.tvTransactionDate)
        tvTransactionTotal = findViewById(R.id.tvTransactionTotal)
        tvPaymentMethod = findViewById(R.id.tvPaymentMethod)
        btnProcessReturn = findViewById(R.id.btnProcessReturn)
        rvReturns = findViewById(R.id.rvReturns)
        
        cardTransactionInfo.visibility = View.GONE
        
        btnSearch.setOnClickListener { searchTransaction() }
        btnProcessReturn.setOnClickListener { showReturnDialog() }
    }
    
    private fun setupRecyclerView() {
        adapter = ReturnAdapter { returnItem ->
            showReturnDetails(returnItem)
        }
        rvReturns.layoutManager = LinearLayoutManager(this)
        rvReturns.adapter = adapter
    }
    
    private fun searchTransaction() {
        val searchText = etSearchTransaction.text.toString().trim()
        
        if (searchText.isBlank()) {
            Toast.makeText(this, "Ingresa el ID de transacción", Toast.LENGTH_SHORT).show()
            return
        }
        
        val transactionId = searchText.toLongOrNull()
        if (transactionId == null) {
            Toast.makeText(this, "ID de transacción inválido", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            val transaction = database.transactionDao().getTransactionById(transactionId)
            
            runOnUiThread {
                if (transaction != null) {
                    currentTransaction = transaction
                    displayTransactionInfo(transaction)
                } else {
                    Toast.makeText(this@ReturnActivity, 
                        "Transacción no encontrada", Toast.LENGTH_SHORT).show()
                    cardTransactionInfo.visibility = View.GONE
                    currentTransaction = null
                }
            }
        }
    }
    
    private fun displayTransactionInfo(transaction: Transaction) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        
        tvTransactionId.text = "Transacción #${transaction.id}"
        tvTransactionDate.text = "📅 ${dateFormat.format(Date(transaction.date))}"
        tvTransactionTotal.text = "💰 Total: $${String.format("%.2f", transaction.finalAmount)}"
        tvPaymentMethod.text = "💳 Pago: ${transaction.paymentMethod}"
        
        cardTransactionInfo.visibility = View.VISIBLE
    }
    
    private fun showReturnDialog() {
        val transaction = currentTransaction
        if (transaction == null) {
            Toast.makeText(this, "Selecciona una transacción primero", Toast.LENGTH_SHORT).show()
            return
        }
        
        val dialogView = layoutInflater.inflate(R.layout.dialog_return, null)
        val etProductName = dialogView.findViewById<TextInputEditText>(R.id.etProductName)
        val etQuantity = dialogView.findViewById<TextInputEditText>(R.id.etQuantity)
        val spinnerReason = dialogView.findViewById<Spinner>(R.id.spinnerReason)
        val etNotes = dialogView.findViewById<TextInputEditText>(R.id.etNotes)
        
        val reasons = ReturnReason.values().map { it.displayName }
        val reasonAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, reasons)
        reasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerReason.adapter = reasonAdapter
        
        val dialog = AlertDialog.Builder(this)
            .setTitle("Procesar Devolución")
            .setView(dialogView)
            .create()
        
        dialogView.findViewById<MaterialButton>(R.id.btnCancelReturn).setOnClickListener {
            dialog.dismiss()
        }
        
        dialogView.findViewById<MaterialButton>(R.id.btnConfirmReturn).setOnClickListener {
            val productName = etProductName.text.toString().trim()
            val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
            val selectedReason = ReturnReason.values()[spinnerReason.selectedItemPosition]
            val notes = etNotes.text.toString().trim()
            
            if (productName.isBlank()) {
                Toast.makeText(this, "Ingresa el nombre del producto", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (quantity <= 0) {
                Toast.makeText(this, "La cantidad debe ser mayor a 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            lifecycleScope.launch {
                val product = database.productDao().getProductByName(productName)
                
                if (product == null) {
                    runOnUiThread {
                        Toast.makeText(this@ReturnActivity, 
                            "Producto no encontrado", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                
                val returnItem = Return(
                    transactionId = transaction.id,
                    productId = product.id,
                    productName = product.name,
                    quantity = quantity,
                    returnAmount = product.price * quantity,
                    reason = selectedReason.name,
                    status = "APROBADA",
                    date = System.currentTimeMillis(),
                    notes = notes.ifBlank { null }
                )
                
                database.returnDao().insertReturn(returnItem)
                
                val updatedProduct = product.copy(stock = product.stock + quantity)
                database.productDao().updateProduct(updatedProduct)
                
                runOnUiThread {
                    Toast.makeText(this@ReturnActivity, 
                        "✅ Devolución procesada. Stock actualizado", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                    loadReturns()
                    cardTransactionInfo.visibility = View.GONE
                    currentTransaction = null
                    etSearchTransaction.text?.clear()
                }
            }
        }
        
        dialog.show()
    }
    
    private fun loadReturns() {
        database.returnDao().getAllReturns().observe(this) { returns ->
            adapter.submitList(returns)
        }
    }
    
    private fun showReturnDetails(returnItem: Return) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        
        val message = """
            🔄 Devolución #${returnItem.id}
            
            📦 Producto: ${returnItem.productName}
            📊 Cantidad: ${returnItem.quantity}
            💰 Monto: $${String.format("%.2f", returnItem.returnAmount)}
            
            📅 Fecha: ${dateFormat.format(Date(returnItem.date))}
            🧾 Transacción: #${returnItem.transactionId}
            
            ⚠️ Motivo: ${ReturnReason.valueOf(returnItem.reason).displayName}
            ✅ Estado: ${returnItem.status}
            
            ${if (returnItem.notes != null) "📝 Notas: ${returnItem.notes}" else ""}
        """.trimIndent()
        
        AlertDialog.Builder(this)
            .setTitle("Detalle de Devolución")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
