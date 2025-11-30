package com.stockventas.ui.customers

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.adapters.CustomerAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.Customer
import kotlinx.coroutines.launch

class CustomersActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CustomerAdapter
    private lateinit var fabAddCustomer: FloatingActionButton
    private lateinit var tvEmptyState: TextView
    private lateinit var etSearch: TextInputEditText
    
    private lateinit var database: AppDatabase
    private var allCustomers = listOf<Customer>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customers)
        
        supportActionBar?.title = "Clientes"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        
        initViews()
        setupRecyclerView()
        loadCustomers()
        setupSearch()
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewCustomers)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAddCustomer = findViewById(R.id.fabAddCustomer)
        etSearch = findViewById(R.id.etSearchCustomer)
        
        fabAddCustomer.setOnClickListener {
            showAddCustomerDialog()
        }
    }
    
    private fun setupRecyclerView() {
        adapter = CustomerAdapter { customer ->
            showCustomerOptionsDialog(customer)
        }
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun loadCustomers() {
        database.customerDao().getAllCustomers().observe(this) { customers ->
            allCustomers = customers
            filterCustomers("")
        }
    }
    
    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCustomers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
    
    private fun filterCustomers(query: String) {
        val filtered = if (query.isEmpty()) {
            allCustomers
        } else {
            allCustomers.filter { customer ->
                customer.name.contains(query, ignoreCase = true) ||
                customer.phone?.contains(query, ignoreCase = true) == true
            }
        }
        
        if (filtered.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            adapter.submitList(filtered)
        }
    }
    
    private fun showAddCustomerDialog(existingCustomer: Customer? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_customer, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etCustomerName)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.etCustomerPhone)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etCustomerEmail)
        
        existingCustomer?.let { customer ->
            etName.setText(customer.name)
            etPhone.setText(customer.phone)
            etEmail.setText(customer.email)
        }
        
        AlertDialog.Builder(this)
            .setTitle(if (existingCustomer == null) "Agregar Cliente" else "Editar Cliente")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val email = etEmail.text.toString().trim()
                
                if (name.isEmpty()) {
                    Toast.makeText(this, "El nombre es requerido", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                lifecycleScope.launch {
                    val customer = if (existingCustomer == null) {
                        Customer(
                            name = name,
                            phone = phone.ifEmpty { null },
                            email = email.ifEmpty { null }
                        )
                    } else {
                        existingCustomer.copy(
                            name = name,
                            phone = phone.ifEmpty { null },
                            email = email.ifEmpty { null }
                        )
                    }
                    
                    if (existingCustomer == null) {
                        database.customerDao().insertCustomer(customer)
                        Toast.makeText(this@CustomersActivity, "Cliente agregado", Toast.LENGTH_SHORT).show()
                    } else {
                        database.customerDao().updateCustomer(customer)
                        Toast.makeText(this@CustomersActivity, "Cliente actualizado", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showCustomerOptionsDialog(customer: Customer) {
        val options = arrayOf("Ver detalles", "Editar", "Eliminar")
        
        AlertDialog.Builder(this)
            .setTitle(customer.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showCustomerDetailsDialog(customer)
                    1 -> showAddCustomerDialog(customer)
                    2 -> confirmDeleteCustomer(customer)
                }
            }
            .show()
    }
    
    private fun showCustomerDetailsDialog(customer: Customer) {
        val message = buildString {
            append("📱 Teléfono: ${customer.phone ?: "No registrado"}\n")
            append("📧 Email: ${customer.email ?: "No registrado"}\n\n")
            append("📊 Estadísticas:\n")
            append("• Compras realizadas: ${customer.purchaseCount}\n")
            append("• Total gastado: $%.2f\n".format(customer.totalPurchases))
            if (customer.lastPurchaseDate != null) {
                val date = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(customer.lastPurchaseDate))
                append("• Última compra: $date")
            }
        }
        
        AlertDialog.Builder(this)
            .setTitle("Detalles de ${customer.name}")
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .setNeutralButton("Editar") { _, _ ->
                showAddCustomerDialog(customer)
            }
            .show()
    }
    
    private fun confirmDeleteCustomer(customer: Customer) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Cliente")
            .setMessage("¿Estás seguro de eliminar a ${customer.name}?\n\nEsto no eliminará el historial de compras.")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    database.customerDao().deleteCustomer(customer)
                    Toast.makeText(this@CustomersActivity, "Cliente eliminado", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
