package com.stockventas.ui.cashregister

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.adapters.CashMovementAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.CashMovement
import com.stockventas.models.CashRegister
import com.stockventas.models.MovementCategories
import com.stockventas.models.MovementType
import com.stockventas.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CashRegisterActivity : AppCompatActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var adapter: CashRegisterAdapter
    private lateinit var sessionManager: SessionManager
    
    private lateinit var cardCurrentStatus: MaterialCardView
    private lateinit var tvStatusTitle: TextView
    private lateinit var tvCashierName: TextView
    private lateinit var tvOpeningAmount: TextView
    private lateinit var tvCurrentSales: TextView
    private lateinit var tvExpectedAmount: TextView
    private lateinit var btnOpenCash: MaterialButton
    private lateinit var btnCloseCash: MaterialButton
    private lateinit var rvHistory: RecyclerView
    
    // Movimientos de caja
    private lateinit var movementAdapter: CashMovementAdapter
    private lateinit var rvMovements: RecyclerView
    private lateinit var btnAddEntry: MaterialButton
    private lateinit var btnAddExpense: MaterialButton
    private var totalEntradas: Double = 0.0
    private var totalSalidas: Double = 0.0
    
    private var currentOpenCash: CashRegister? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cash_register)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "💰 Gestión de Caja"
        
        database = AppDatabase.getDatabase(this)
        sessionManager = SessionManager.getInstance(this)
        
        initViews()
        setupRecyclerView()
        setupMovementsRecyclerView()
        observeOpenCash()
        loadHistory()
        setupFirebaseListener()
    }
    
    private fun initViews() {
        cardCurrentStatus = findViewById(R.id.cardCurrentStatus)
        tvStatusTitle = findViewById(R.id.tvStatusTitle)
        tvCashierName = findViewById(R.id.tvCashierName)
        tvOpeningAmount = findViewById(R.id.tvOpeningAmount)
        tvCurrentSales = findViewById(R.id.tvCurrentSales)
        tvExpectedAmount = findViewById(R.id.tvExpectedAmount)
        btnOpenCash = findViewById(R.id.btnOpenCash)
        btnCloseCash = findViewById(R.id.btnCloseCash)
        rvHistory = findViewById(R.id.rvCashHistory)
        
        // Movimientos de caja
        rvMovements = findViewById(R.id.rvCashMovements)
        btnAddEntry = findViewById(R.id.btnAddEntry)
        btnAddExpense = findViewById(R.id.btnAddExpense)
        
        btnOpenCash.setOnClickListener { showOpenDialog() }
        btnCloseCash.setOnClickListener { showCloseDialog() }
        btnAddEntry.setOnClickListener { showAddMovementDialog(MovementType.ENTRADA) }
        btnAddExpense.setOnClickListener { showAddMovementDialog(MovementType.SALIDA) }
    }
    
    private fun setupRecyclerView() {
        adapter = CashRegisterAdapter { cashRegister ->
            showCashDetails(cashRegister)
        }
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = adapter
    }
    
    private fun setupMovementsRecyclerView() {
        movementAdapter = CashMovementAdapter(
            onItemClick = { movement ->
                showMovementDetails(movement)
            },
            onItemLongClick = { movement ->
                showDeleteMovementDialog(movement)
                true
            }
        )
        rvMovements.layoutManager = LinearLayoutManager(this)
        rvMovements.adapter = movementAdapter
    }
    
    private fun observeOpenCash() {
        database.cashRegisterDao().getOpenCashRegisterLive().observe(this) { openCash ->
            currentOpenCash = openCash
            updateStatusCard(openCash)
            observeMovements()
        }
    }
    
    private fun observeMovements() {
        currentOpenCash?.let { cashRegister ->
            database.cashMovementDao().getMovementsByCashRegister(cashRegister.id)
                .observe(this) { movements ->
                    movementAdapter.updateMovements(movements)
                    calculateMovementsTotals(movements)
                }
        }
    }
    
    private fun calculateMovementsTotals(movements: List<CashMovement>) {
        totalEntradas = movements.filter { it.type == MovementType.ENTRADA }
            .sumOf { it.amount }
        totalSalidas = movements.filter { it.type == MovementType.SALIDA }
            .sumOf { it.amount }
        updateStatusCard(currentOpenCash)
    }
    
    private fun updateStatusCard(openCash: CashRegister?) {
        if (openCash != null) {
            cardCurrentStatus.setCardBackgroundColor(getColor(android.R.color.holo_green_light))
            tvStatusTitle.text = "✅ Caja Abierta"
            tvCashierName.text = "Cajero: ${openCash.cashierName}"
            tvOpeningAmount.text = "Inicial: $${String.format("%.2f", openCash.openingAmount)}"
            
            btnOpenCash.visibility = View.GONE
            btnCloseCash.visibility = View.VISIBLE
            btnAddEntry.visibility = View.VISIBLE
            btnAddExpense.visibility = View.VISIBLE
            rvMovements.visibility = View.VISIBLE
            
            lifecycleScope.launch {
                val transactions = database.transactionDao()
                    .getTransactionsByDateRangeSuspend(openCash.openingDate, System.currentTimeMillis())
                
                val cashSales = transactions.filter { it.paymentMethod == "Efectivo" }
                    .sumOf { it.finalAmount }
                
                // Incluir movimientos de caja
                val expected = openCash.openingAmount + cashSales + totalEntradas - totalSalidas
                
                runOnUiThread {
                    tvCurrentSales.text = "Ventas efectivo: $${String.format("%.2f", cashSales)}"
                    tvExpectedAmount.text = "Esperado: $${String.format("%.2f", expected)}"
                }
            }
        } else {
            cardCurrentStatus.setCardBackgroundColor(getColor(android.R.color.holo_red_light))
            tvStatusTitle.text = "❌ Caja Cerrada"
            tvCashierName.text = "No hay caja abierta"
            tvOpeningAmount.text = ""
            tvCurrentSales.text = ""
            tvExpectedAmount.text = ""
            
            btnOpenCash.visibility = View.VISIBLE
            btnCloseCash.visibility = View.GONE
            btnAddEntry.visibility = View.GONE
            btnAddExpense.visibility = View.GONE
            rvMovements.visibility = View.GONE
        }
    }
    
    private fun showOpenDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_open_cash_register, null)
        val etCashierName = dialogView.findViewById<TextInputEditText>(R.id.etCashierName)
        val etOpeningAmount = dialogView.findViewById<TextInputEditText>(R.id.etOpeningAmount)
        val etOpeningNotes = dialogView.findViewById<TextInputEditText>(R.id.etOpeningNotes)
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        
        dialogView.findViewById<MaterialButton>(R.id.btnCancelOpen).setOnClickListener {
            dialog.dismiss()
        }
        
        dialogView.findViewById<MaterialButton>(R.id.btnConfirmOpen).setOnClickListener {
            val cashierName = etCashierName.text.toString().trim()
            val openingAmount = etOpeningAmount.text.toString().toDoubleOrNull() ?: 0.0
            val notes = etOpeningNotes.text.toString().trim()
            
            if (cashierName.isBlank()) {
                Toast.makeText(this, "Ingresa el nombre del cajero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (openingAmount < 0) {
                Toast.makeText(this, "El monto debe ser positivo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            lifecycleScope.launch {
                val existing = database.cashRegisterDao().getOpenCashRegister()
                if (existing != null) {
                    runOnUiThread {
                        Toast.makeText(this@CashRegisterActivity, 
                            "Ya hay una caja abierta", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                
                val cashRegister = CashRegister(
                    openingDate = System.currentTimeMillis(),
                    openingAmount = openingAmount,
                    cashierName = cashierName,
                    status = "ABIERTA",
                    notes = notes.ifBlank { null }
                )
                
                database.cashRegisterDao().insertCashRegister(cashRegister)
                
                runOnUiThread {
                    Toast.makeText(this@CashRegisterActivity, 
                        "✅ Caja abierta correctamente", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    loadHistory()
                }
            }
        }
        
        dialog.show()
    }
    
    private fun showCloseDialog() {
        val openCash = currentOpenCash
        if (openCash == null) {
            Toast.makeText(this, "No hay caja abierta", Toast.LENGTH_SHORT).show()
            return
        }
        
        val dialogView = layoutInflater.inflate(R.layout.dialog_close_cash_register, null)
        val tvOpeningAmountDialog = dialogView.findViewById<TextView>(R.id.tvOpeningAmount)
        val tvTotalSales = dialogView.findViewById<TextView>(R.id.tvTotalSales)
        val tvCashSales = dialogView.findViewById<TextView>(R.id.tvCashSales)
        val tvCardSales = dialogView.findViewById<TextView>(R.id.tvCardSales)
        val tvTransferSales = dialogView.findViewById<TextView>(R.id.tvTransferSales)
        val tvTransactionCount = dialogView.findViewById<TextView>(R.id.tvTransactionCount)
        val tvExpectedAmountDialog = dialogView.findViewById<TextView>(R.id.tvExpectedAmount)
        val etActualAmount = dialogView.findViewById<TextInputEditText>(R.id.etActualAmount)
        val tvDifference = dialogView.findViewById<TextView>(R.id.tvDifference)
        val cardDifference = dialogView.findViewById<MaterialCardView>(R.id.cardDifference)
        val etClosingNotes = dialogView.findViewById<TextInputEditText>(R.id.etClosingNotes)
        
        lifecycleScope.launch {
            val transactions = database.transactionDao()
                .getTransactionsByDateRangeSuspend(openCash.openingDate, System.currentTimeMillis())
            
            // Separar ventas por método de pago
            val cashSales = transactions.filter { it.paymentMethod == "Efectivo" }
                .sumOf { it.finalAmount }
            val cardSales = transactions.filter { 
                it.paymentMethod == "Tarjeta" || 
                it.paymentMethod == "Tarjeta Débito" || 
                it.paymentMethod == "Tarjeta Crédito" 
            }.sumOf { it.finalAmount }
            val transferSales = transactions.filter { it.paymentMethod == "Transferencia" }
                .sumOf { it.finalAmount }
            
            // Total de ventas del día (todos los métodos de pago)
            val totalSales = cashSales + cardSales + transferSales
            
            // INCLUIR MOVIMIENTOS DE CAJA
            val movements = database.cashMovementDao()
                .getMovementsByCashRegisterSuspend(openCash.id)
            val entradas = movements.filter { it.type == MovementType.ENTRADA }
                .sumOf { it.amount }
            val salidas = movements.filter { it.type == MovementType.SALIDA }
                .sumOf { it.amount }
            
            // EFECTIVO ESPERADO: Solo cuenta efectivo inicial + ventas en efectivo + entradas - salidas
            val expectedAmount = openCash.openingAmount + cashSales + entradas - salidas
            
            runOnUiThread {
                // Total de ventas del día (todos los métodos)
                tvTotalSales.text = "Total ventas: $${String.format("%.2f", totalSales)}"
                tvTransactionCount.text = "Transacciones: ${transactions.size}"
                
                // Desglose por método de pago
                tvCashSales.text = "💵 Efectivo: $${String.format("%.2f", cashSales)}"
                tvCardSales.text = "💳 Tarjeta: $${String.format("%.2f", cardSales)}"
                tvTransferSales.text = "📱 Transferencias: $${String.format("%.2f", transferSales)}"
                
                // Información de efectivo en caja
                tvOpeningAmountDialog.text = "Efectivo inicial: $${String.format("%.2f", openCash.openingAmount)}"
                tvExpectedAmountDialog.text = "Efectivo esperado: $${String.format("%.2f", expectedAmount)}"
                
                etActualAmount.setText(String.format("%.2f", expectedAmount))
                
                etActualAmount.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        val actualAmount = s.toString().toDoubleOrNull() ?: 0.0
                        val difference = actualAmount - expectedAmount
                        
                        tvDifference.text = "$${String.format("%.2f", difference)}"
                        
                        when {
                            difference > 0 -> {
                                tvDifference.setTextColor(getColor(android.R.color.holo_green_dark))
                                cardDifference.setCardBackgroundColor(getColor(android.R.color.holo_green_light))
                            }
                            difference < 0 -> {
                                tvDifference.setTextColor(getColor(android.R.color.holo_red_dark))
                                cardDifference.setCardBackgroundColor(getColor(android.R.color.holo_red_light))
                            }
                            else -> {
                                tvDifference.setTextColor(getColor(android.R.color.holo_blue_dark))
                                cardDifference.setCardBackgroundColor(getColor(android.R.color.holo_blue_light))
                            }
                        }
                    }
                    override fun afterTextChanged(s: Editable?) {}
                })
                
                val dialog = AlertDialog.Builder(this@CashRegisterActivity)
                    .setView(dialogView)
                    .create()
                
                dialogView.findViewById<MaterialButton>(R.id.btnCancelClose).setOnClickListener {
                    dialog.dismiss()
                }
                
                dialogView.findViewById<MaterialButton>(R.id.btnConfirmClose).setOnClickListener {
                    val actualAmount = etActualAmount.text.toString().toDoubleOrNull() ?: 0.0
                    val difference = actualAmount - expectedAmount
                    val notes = etClosingNotes.text.toString().trim()
                    
                    lifecycleScope.launch {
                        database.cashRegisterDao().closeCashRegister(
                            id = openCash.id,
                            closingDate = System.currentTimeMillis(),
                            actualAmount = actualAmount,
                            expectedAmount = expectedAmount,
                            difference = difference,
                            totalSales = totalSales,
                            totalCashSales = cashSales,
                            totalCardSales = cardSales,
                            totalTransferSales = transferSales,
                            transactionCount = transactions.size,
                            notes = notes.ifBlank { null }
                        )
                        
                        runOnUiThread {
                            val msg = when {
                                difference == 0.0 -> "✅ Caja cerrada - Cuadra perfecto"
                                difference > 0 -> "✅ Caja cerrada - Sobra: $${String.format("%.2f", difference)}"
                                else -> "⚠️ Caja cerrada - Falta: $${String.format("%.2f", -difference)}"
                            }
                            Toast.makeText(this@CashRegisterActivity, msg, Toast.LENGTH_LONG).show()
                            dialog.dismiss()
                            loadHistory()
                        }
                    }
                }
                
                dialog.show()
            }
        }
    }
    
    private fun loadHistory() {
        database.cashRegisterDao().getAllCashRegisters().observe(this) { cashRegisters ->
            adapter.submitList(cashRegisters)
        }
    }
    
    private fun showCashDetails(cashRegister: CashRegister) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val openDate = dateFormat.format(Date(cashRegister.openingDate))
        val closeDate = if (cashRegister.closingDate != null) {
            dateFormat.format(Date(cashRegister.closingDate))
        } else {
            "Aún abierta"
        }
        
        val message = """
            📅 Apertura: $openDate
            📅 Cierre: $closeDate
            
            👤 Cajero: ${cashRegister.cashierName}
            
            💵 Efectivo inicial: $${String.format("%.2f", cashRegister.openingAmount)}
            💵 Efectivo esperado: $${String.format("%.2f", cashRegister.expectedClosingAmount)}
            💵 Efectivo contado: $${String.format("%.2f", cashRegister.actualClosingAmount)}
            
            ${if (cashRegister.difference != 0.0) {
                "⚖️ Diferencia: $${String.format("%.2f", cashRegister.difference)}"
            } else {
                "✅ Cuadra perfecto"
            }}
            
            📊 Ventas totales: $${String.format("%.2f", cashRegister.totalSales)}
            💵 Efectivo: $${String.format("%.2f", cashRegister.totalCashSales)}
            💳 Tarjeta: $${String.format("%.2f", cashRegister.totalCardSales)}
            📱 Transferencias: $${String.format("%.2f", cashRegister.totalTransferSales)}
            
            🧾 Transacciones: ${cashRegister.transactionCount}
            
            ${if (cashRegister.notes != null) "📝 Notas: ${cashRegister.notes}" else ""}
        """.trimIndent()
        
        AlertDialog.Builder(this)
            .setTitle("Detalle de Caja #${cashRegister.id}")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
    
    override fun onDestroy() {
        super.onDestroy()
    }
    
    private fun setupFirebaseListener() {
        // Firebase desactivado - usando solo base de datos local
    }
    
    // Métodos para movimientos de caja
    
    private fun showAddMovementDialog(type: MovementType) {
        val openCash = currentOpenCash
        if (openCash == null) {
            Toast.makeText(this, "No hay caja abierta", Toast.LENGTH_SHORT).show()
            return
        }
        
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_cash_movement, null)
        val actvType = dialogView.findViewById<AutoCompleteTextView>(R.id.actvMovementType)
        val actvCategory = dialogView.findViewById<AutoCompleteTextView>(R.id.actvCategory)
        val etAmount = dialogView.findViewById<TextInputEditText>(R.id.etMovementAmount)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etMovementDescription)
        val etReceipt = dialogView.findViewById<TextInputEditText>(R.id.etMovementReceipt)
        
        // Configurar tipo
        val types = arrayOf(MovementType.ENTRADA.displayName, MovementType.SALIDA.displayName)
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        actvType.setAdapter(typeAdapter)
        actvType.setText(type.displayName, false)
        
        // Configurar categorías según el tipo
        fun updateCategories(selectedType: MovementType) {
            val categories = when (selectedType) {
                MovementType.ENTRADA -> MovementCategories.getEntradasCategories()
                MovementType.SALIDA -> MovementCategories.getSalidasCategories()
            }
            val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
            actvCategory.setAdapter(categoryAdapter)
            if (categories.isNotEmpty()) {
                actvCategory.setText(categories[0], false)
            }
        }
        
        updateCategories(type)
        
        actvType.setOnItemClickListener { _, _, position, _ ->
            val selectedType = if (position == 0) MovementType.ENTRADA else MovementType.SALIDA
            updateCategories(selectedType)
        }
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        
        dialogView.findViewById<MaterialButton>(R.id.btnCancelMovement).setOnClickListener {
            dialog.dismiss()
        }
        
        dialogView.findViewById<MaterialButton>(R.id.btnSaveMovement).setOnClickListener {
            val selectedTypeText = actvType.text.toString()
            val selectedType = if (selectedTypeText == MovementType.ENTRADA.displayName) 
                MovementType.ENTRADA else MovementType.SALIDA
            val category = actvCategory.text.toString()
            val amount = etAmount.text.toString().toDoubleOrNull() ?: 0.0
            val description = etDescription.text.toString().trim()
            val receipt = etReceipt.text.toString().trim()
            
            if (category.isBlank()) {
                Toast.makeText(this, "Selecciona una categoría", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (amount <= 0) {
                Toast.makeText(this, "Ingresa un monto válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (description.isBlank()) {
                Toast.makeText(this, "Ingresa una descripción", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val currentUser = sessionManager.getFullName() ?: "Usuario"
            
            val movement = CashMovement(
                cashRegisterId = openCash.id,
                type = selectedType,
                category = category,
                amount = amount,
                description = description,
                createdBy = currentUser,
                receipt = receipt.ifBlank { null }
            )
            
            lifecycleScope.launch {
                database.cashMovementDao().insertMovement(movement)
                runOnUiThread {
                    Toast.makeText(
                        this@CashRegisterActivity,
                        "✅ Movimiento registrado",
                        Toast.LENGTH_SHORT
                    ).show()
                    dialog.dismiss()
                }
            }
        }
        
        dialog.show()
    }
    
    private fun showMovementDetails(movement: CashMovement) {
        val typeIcon = when (movement.type) {
            MovementType.ENTRADA -> "⬆️"
            MovementType.SALIDA -> "⬇️"
        }
        
        val message = """
            $typeIcon ${movement.type.displayName}
            
            📂 Categoría: ${movement.category}
            💵 Monto: $${String.format("%.2f", movement.amount)}
            
            📝 Descripción:
            ${movement.description}
            
            ${if (movement.receipt != null) "🧾 Recibo: ${movement.receipt}\n" else ""}
            📅 Fecha: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(movement.date))}
            👤 Registrado por: ${movement.createdBy}
        """.trimIndent()
        
        AlertDialog.Builder(this)
            .setTitle("Detalle del Movimiento")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
    
    private fun showDeleteMovementDialog(movement: CashMovement) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Movimiento")
            .setMessage("¿Estás seguro de eliminar este movimiento?\n\n${movement.category}: $${String.format("%.2f", movement.amount)}")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    database.cashMovementDao().deleteMovement(movement)
                    runOnUiThread {
                        Toast.makeText(
                            this@CashRegisterActivity,
                            "Movimiento eliminado",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
