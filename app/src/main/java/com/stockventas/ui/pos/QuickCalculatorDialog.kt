package com.stockventas.ui.pos

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.google.android.material.button.MaterialButton
import com.stockventas.R
import com.stockventas.models.Product

class QuickCalculatorDialog(
    private val onAddItem: (Product) -> Unit
) : DialogFragment() {

    private lateinit var tvAmount: TextView
    private lateinit var etDescription: EditText
    private var currentAmount = ""

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return Dialog(requireContext()).apply {
            setCancelable(true)
            window?.setBackgroundDrawableResource(android.R.color.transparent)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_quick_calculator, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvAmount = view.findViewById(R.id.tvQuickAmount)
        etDescription = view.findViewById(R.id.etQuickDescription)

        setupNumberButtons(view)
        setupActionButtons(view)

        updateDisplay()
    }

    private fun setupNumberButtons(view: View) {
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        numberButtons.forEach { buttonId ->
            view.findViewById<MaterialButton>(buttonId).setOnClickListener { button ->
                val digit = (button as MaterialButton).text.toString()
                appendDigit(digit)
            }
        }

        // Botón 00
        view.findViewById<MaterialButton>(R.id.btn00).setOnClickListener {
            if (currentAmount.isNotEmpty()) {
                appendDigit("00")
            }
        }

        // Botón Clear
        view.findViewById<MaterialButton>(R.id.btnClear).setOnClickListener {
            currentAmount = ""
            updateDisplay()
        }
    }

    private fun setupActionButtons(view: View) {
        // Cancelar
        view.findViewById<MaterialButton>(R.id.btnCancel).setOnClickListener {
            dismiss()
        }

        // Agregar al carrito
        view.findViewById<MaterialButton>(R.id.btnAddQuickItem).setOnClickListener {
            val amount = getCurrentAmount()
            if (amount > 0) {
                val description = etDescription.text.toString().trim()
                    .ifEmpty { "Varios" }

                // Crear producto temporal con ID negativo
                val quickProduct = Product(
                    id = -System.currentTimeMillis(), // ID negativo único
                    name = description,
                    description = "Venta rápida - Sin inventario",
                    price = amount,
                    costPrice = 0.0,
                    profitPercentage = 0.0,
                    stock = 1, // Stock ficticio
                    minStock = 0,
                    category = "Ventas Rápidas",
                    barcode = null,
                    supplierId = null,
                    supplierName = null,
                    isFavorite = false,
                    createdAt = System.currentTimeMillis()
                )

                onAddItem(quickProduct)
                dismiss()
            }
        }
    }

    private fun appendDigit(digit: String) {
        // Limitar a 8 dígitos (99999999 = $999,999.99)
        if (currentAmount.length < 8) {
            currentAmount += digit
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        val amount = getCurrentAmount()
        tvAmount.text = "$${"%.2f".format(amount)}"
    }

    private fun getCurrentAmount(): Double {
        if (currentAmount.isEmpty()) return 0.0
        
        // Interpretar como centavos: "100" = $1.00, "1050" = $10.50
        val cents = currentAmount.toLongOrNull() ?: 0L
        return cents / 100.0
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
