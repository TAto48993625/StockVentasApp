package com.stockventas.ui.suppliers

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.adapters.SupplierAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.Supplier
import com.stockventas.utils.CsvExporter
import kotlinx.coroutines.launch

class SupplierActivity : AppCompatActivity() {
    
    private lateinit var viewModel: SupplierViewModel
    private lateinit var adapter: SupplierAdapter
    private lateinit var database: AppDatabase
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_supplier)
        
        supportActionBar?.title = "Proveedores"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        val factory = SupplierViewModelFactory(database.supplierDao())
        viewModel = ViewModelProvider(this, factory)[SupplierViewModel::class.java]
        
        adapter = SupplierAdapter(
            onEdit = { supplier -> showSupplierDialog(supplier) },
            onDelete = { supplier -> deleteSupplier(supplier) },
            onClick = { supplier -> showSupplierDetails(supplier) }
        )
        
        findViewById<RecyclerView>(R.id.recyclerSuppliers).apply {
            layoutManager = LinearLayoutManager(this@SupplierActivity)
            adapter = this@SupplierActivity.adapter
        }
        
        viewModel.allSuppliers.observe(this) { suppliers ->
            adapter.submitList(suppliers)
        }
        
        findViewById<FloatingActionButton>(R.id.fabAddSupplier).setOnClickListener {
            showSupplierDialog(null)
        }
        
        findViewById<FloatingActionButton>(R.id.fabExportSuppliers).setOnClickListener {
            exportSuppliers()
        }
    }
    
    private fun exportSuppliers() {
        lifecycleScope.launch {
            try {
                val suppliers = database.supplierDao().getAllSuppliersList()
                if (suppliers.isEmpty()) {
                    Toast.makeText(this@SupplierActivity, "No hay proveedores para exportar", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val exporter = CsvExporter(this@SupplierActivity)
                val file = exporter.exportSuppliers(suppliers)
                
                Toast.makeText(this@SupplierActivity, "Exportados: ${suppliers.size} proveedores", Toast.LENGTH_SHORT).show()
                exporter.shareFile(file, "Compartir proveedores")
            } catch (e: Exception) {
                Toast.makeText(this@SupplierActivity, "Error al exportar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showSupplierDialog(supplier: Supplier?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_supplier, null)
        
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etSupplierName)
        val etCompany = dialogView.findViewById<TextInputEditText>(R.id.etSupplierCompany)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.etSupplierPhone)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etSupplierEmail)
        val etAddress = dialogView.findViewById<TextInputEditText>(R.id.etSupplierAddress)
        val etNotes = dialogView.findViewById<TextInputEditText>(R.id.etSupplierNotes)
        
        supplier?.let {
            etName.setText(it.name)
            etCompany.setText(it.company)
            etPhone.setText(it.phone)
            etEmail.setText(it.email)
            etAddress.setText(it.address)
            etNotes.setText(it.notes)
        }
        
        AlertDialog.Builder(this)
            .setTitle(if (supplier == null) "Nuevo Proveedor" else "Editar Proveedor")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val name = etName.text.toString().trim()
                
                if (name.isEmpty()) {
                    Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val newSupplier = Supplier(
                    id = supplier?.id ?: 0,
                    name = name,
                    company = etCompany.text.toString().trim(),
                    phone = etPhone.text.toString().trim(),
                    email = etEmail.text.toString().trim(),
                    address = etAddress.text.toString().trim(),
                    notes = etNotes.text.toString().trim()
                )
                
                if (supplier == null) {
                    viewModel.insert(newSupplier)
                    Toast.makeText(this, "Proveedor agregado", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.update(newSupplier)
                    Toast.makeText(this, "Proveedor actualizado", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun deleteSupplier(supplier: Supplier) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Proveedor")
            .setMessage("¿Estás seguro de eliminar a ${supplier.name}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.delete(supplier)
                Toast.makeText(this, "Proveedor eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun showSupplierDetails(supplier: Supplier) {
        val message = buildString {
            append("📋 Nombre: ${supplier.name}\n")
            if (supplier.company.isNotEmpty()) append("🏢 Empresa: ${supplier.company}\n")
            if (supplier.phone.isNotEmpty()) append("📞 Teléfono: ${supplier.phone}\n")
            if (supplier.email.isNotEmpty()) append("📧 Email: ${supplier.email}\n")
            if (supplier.address.isNotEmpty()) append("📍 Dirección: ${supplier.address}\n")
            if (supplier.notes.isNotEmpty()) append("\n📝 Notas:\n${supplier.notes}")
        }
        
        AlertDialog.Builder(this)
            .setTitle("Detalles del Proveedor")
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
