package com.stockventas.ui.products

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.models.Product
import com.stockventas.ui.barcode.BarcodeScannerActivity
import kotlinx.coroutines.launch

class ProductDialogFragment : DialogFragment() {
    
    private var product: Product? = null
    private lateinit var etBarcode: EditText
    
    private val barcodeScannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE_RESULT)
            barcode?.let {
                etBarcode.setText(it)
            }
        }
    }
    
    companion object {
        private const val ARG_PRODUCT = "product"
        
        fun newInstance(product: Product?): ProductDialogFragment {
            val fragment = ProductDialogFragment()
            val args = Bundle()
            args.putSerializable(ARG_PRODUCT, product as java.io.Serializable?)
            fragment.arguments = args
            return fragment
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        product = arguments?.getSerializable(ARG_PRODUCT) as Product?
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_product, null)
        
        val etName = view.findViewById<EditText>(R.id.etProductName)
        val etDescription = view.findViewById<EditText>(R.id.etProductDescription)
        val etCostPrice = view.findViewById<EditText>(R.id.etProductCostPrice)
        val etProfitPercentage = view.findViewById<EditText>(R.id.etProductProfitPercentage)
        val etPrice = view.findViewById<EditText>(R.id.etProductPrice)
        val etStock = view.findViewById<EditText>(R.id.etProductStock)
        val actvCategory = view.findViewById<AutoCompleteTextView>(R.id.actvProductCategory)
        val actvSupplier = view.findViewById<AutoCompleteTextView>(R.id.actvProductSupplier)
        val etMinStock = view.findViewById<EditText>(R.id.etProductMinStock)
        etBarcode = view.findViewById(R.id.etProductBarcode)
        val btnScanBarcode = view.findViewById<Button>(R.id.btnScanBarcode)
        val btnAddCategory = view.findViewById<Button>(R.id.btnAddCategory)
        
        // Cargar categorías desde la base de datos
        val database = AppDatabase.getDatabase(requireContext())
        
        fun loadCategories() {
            lifecycleScope.launch {
                val categories = database.categoryDao().getAllCategoriesList()
                val categoryNames = categories.map { it.name }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryNames)
                actvCategory.setAdapter(adapter)
            }
        }
        
        fun loadSuppliers() {
            lifecycleScope.launch {
                val suppliers = database.supplierDao().getAllSuppliersList()
                val supplierNames = suppliers.map { it.name }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, supplierNames)
                actvSupplier.setAdapter(adapter)
            }
        }
        
        loadCategories()
        loadSuppliers()
        
        // Mostrar el dropdown al hacer clic
        actvCategory.setOnClickListener {
            actvCategory.showDropDown()
        }
        
        actvSupplier.setOnClickListener {
            actvSupplier.showDropDown()
        }
        
        // Botón para agregar nueva categoría
        btnAddCategory.setOnClickListener {
            showAddCategoryDialog { loadCategories() }
        }
        
        var isUpdatingPrice = false
        var isUpdatingPercentage = false
        
        // Calcular precio de venta desde costo y porcentaje
        val calculateSalePriceFromCostAndPercentage = {
            if (!isUpdatingPrice) {
                isUpdatingPrice = true
                val costPrice = etCostPrice.text.toString().toDoubleOrNull() ?: 0.0
                val profitPercentage = etProfitPercentage.text.toString().toDoubleOrNull() ?: 0.0
                val salePrice = costPrice + (costPrice * profitPercentage / 100)
                etPrice.setText(String.format("%.2f", salePrice))
                isUpdatingPrice = false
            }
        }
        
        // Calcular porcentaje desde costo y precio de venta
        val calculatePercentageFromCostAndPrice = {
            if (!isUpdatingPercentage) {
                isUpdatingPercentage = true
                val costPrice = etCostPrice.text.toString().toDoubleOrNull() ?: 0.0
                val salePrice = etPrice.text.toString().toDoubleOrNull() ?: 0.0
                if (costPrice > 0) {
                    val percentage = ((salePrice - costPrice) / costPrice) * 100
                    etProfitPercentage.setText(String.format("%.2f", percentage))
                }
                isUpdatingPercentage = false
            }
        }
        
        etCostPrice.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { 
                calculateSalePriceFromCostAndPercentage()
            }
        })
        
        etProfitPercentage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { 
                if (!isUpdatingPercentage) {
                    calculateSalePriceFromCostAndPercentage()
                }
            }
        })
        
        etPrice.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { 
                if (!isUpdatingPrice) {
                    calculatePercentageFromCostAndPrice()
                }
            }
        })
        
        btnScanBarcode.setOnClickListener {
            val intent = Intent(requireContext(), BarcodeScannerActivity::class.java)
            barcodeScannerLauncher.launch(intent)
        }
        
        product?.let {
            etName.setText(it.name)
            etDescription.setText(it.description)
            etCostPrice.setText(it.costPrice.toString())
            etProfitPercentage.setText(it.profitPercentage.toString())
            etPrice.setText(it.price.toString())
            etStock.setText(it.stock.toString())
            actvCategory.setText(it.category, false)
            actvSupplier.setText(it.supplierName ?: "", false)
            etMinStock.setText(it.minStock.toString())
            etBarcode.setText(it.barcode ?: "")
        }
        
        return AlertDialog.Builder(requireContext())
            .setTitle(if (product == null) "Nuevo Producto" else "Editar Producto")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                saveProduct(etName, etDescription, etCostPrice, etProfitPercentage, etPrice, etStock, actvCategory, actvSupplier, etMinStock, etBarcode)
            }
            .setNegativeButton("Cancelar", null)
            .create()
    }
    
    private fun saveProduct(
        etName: EditText, etDescription: EditText, etCostPrice: EditText, 
        etProfitPercentage: EditText, etPrice: EditText,
        etStock: EditText, actvCategory: AutoCompleteTextView, actvSupplier: AutoCompleteTextView, 
        etMinStock: EditText, etBarcode: EditText
    ) {
        val name = etName.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val costPrice = etCostPrice.text.toString().toDoubleOrNull() ?: 0.0
        val profitPercentage = etProfitPercentage.text.toString().toDoubleOrNull() ?: 0.0
        val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
        val stock = etStock.text.toString().toIntOrNull() ?: 0
        val category = actvCategory.text.toString().trim()
        val supplierName = actvSupplier.text.toString().trim().ifEmpty { null }
        val minStock = etMinStock.text.toString().toIntOrNull() ?: 5
        val barcode = etBarcode.text.toString().trim().ifEmpty { null }
        
        if (name.isEmpty()) {
            Toast.makeText(context, "El nombre es requerido", Toast.LENGTH_SHORT).show()
            return
        }
        
        val database = AppDatabase.getDatabase(requireContext())
        
        lifecycleScope.launch {
            // Obtener el supplierId si hay un proveedor seleccionado
            var supplierId: Long? = null
            if (supplierName != null) {
                val supplier = database.supplierDao().getSupplierByName(supplierName)
                supplierId = supplier?.id
            }
            
            val factory = ProductViewModelFactory(database.productDao(), requireContext())
            val viewModel = ViewModelProvider(requireActivity(), factory)[ProductViewModel::class.java]
            
            val newProduct = Product(
                id = product?.id ?: 0,
                name = name,
                description = description,
                costPrice = costPrice,
                profitPercentage = profitPercentage,
                price = price,
                stock = stock,
                category = category,
                barcode = barcode,
                minStock = minStock,
                supplierId = supplierId,
                supplierName = supplierName
            )
            
            if (product == null) {
                viewModel.insert(newProduct)
            } else {
                viewModel.update(newProduct)
            }
            
            Toast.makeText(context, "Producto guardado", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showAddCategoryDialog(onCategoryAdded: () -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_category, null)
        val etCategoryName = dialogView.findViewById<EditText>(R.id.etCategoryName)
        val etCategoryDescription = dialogView.findViewById<EditText>(R.id.etCategoryDescription)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Nueva Categoría")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val name = etCategoryName.text.toString().trim()
                val description = etCategoryDescription.text.toString().trim()
                
                if (name.isEmpty()) {
                    Toast.makeText(context, "El nombre es requerido", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val database = AppDatabase.getDatabase(requireContext())
                lifecycleScope.launch {
                    val category = com.stockventas.models.Category(
                        name = name,
                        description = description
                    )
                    database.categoryDao().insert(category)
                    
                    Toast.makeText(context, "Categoría agregada", Toast.LENGTH_SHORT).show()
                    onCategoryAdded()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
