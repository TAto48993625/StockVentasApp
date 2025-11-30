package com.stockventas.ui.sales

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.models.Sale
import com.stockventas.ui.barcode.BarcodeScannerActivity
import com.stockventas.ui.products.ProductViewModel
import com.stockventas.ui.products.ProductViewModelFactory
import kotlinx.coroutines.launch

class NewSaleDialogFragment : DialogFragment() {
    
    private lateinit var saleViewModel: SaleViewModel
    private lateinit var productViewModel: ProductViewModel
    private var selectedProductId: Long = 0
    private lateinit var spinnerProducts: Spinner
    private val productMap = mutableMapOf<String, Pair<Long, Double>>()
    
    private val barcodeScannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra(BarcodeScannerActivity.EXTRA_BARCODE_RESULT)
            barcode?.let { code ->
                searchProductByBarcode(code)
            }
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_new_sale, null)
        
        val database = AppDatabase.getDatabase(requireContext())
        val saleFactory = SaleViewModelFactory(database.saleDao(), database.productDao())
        saleViewModel = ViewModelProvider(requireActivity(), saleFactory)[SaleViewModel::class.java]
        
        val productFactory = ProductViewModelFactory(database.productDao(), requireContext())
        productViewModel = ViewModelProvider(requireActivity(), productFactory)[ProductViewModel::class.java]
        
        spinnerProducts = view.findViewById(R.id.spinnerProducts)
        val etQuantity = view.findViewById<EditText>(R.id.etQuantity)
        val tvTotalPrice = view.findViewById<TextView>(R.id.tvTotalPrice)
        val etCustomer = view.findViewById<EditText>(R.id.etCustomerName)
        val btnScanProduct = view.findViewById<ImageButton>(R.id.btnScanProductBarcode)
        
        btnScanProduct.setOnClickListener {
            val intent = Intent(requireContext(), BarcodeScannerActivity::class.java)
            barcodeScannerLauncher.launch(intent)
        }
        
        val productNames = mutableListOf<String>()
        
        productViewModel.allProducts.observe(this) { products ->
            productNames.clear()
            productMap.clear()
            
            products.forEach { product ->
                val displayName = "${product.name} - Stock: ${product.stock}"
                productNames.add(displayName)
                productMap[displayName] = Pair(product.id, product.price)
            }
            
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, productNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerProducts.adapter = adapter
        }
        
        spinnerProducts.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedProduct = productNames[position]
                selectedProductId = productMap[selectedProduct]?.first ?: 0
                updateTotalPrice(etQuantity, tvTotalPrice, productMap[selectedProduct]?.second ?: 0.0)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        etQuantity.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val selectedProduct = productNames.getOrNull(spinnerProducts.selectedItemPosition)
                val price = productMap[selectedProduct]?.second ?: 0.0
                updateTotalPrice(etQuantity, tvTotalPrice, price)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        
        return AlertDialog.Builder(requireContext())
            .setTitle("Nueva Venta")
            .setView(view)
            .setPositiveButton("Vender") { _, _ ->
                processSale(spinnerProducts, etQuantity, etCustomer, productMap)
            }
            .setNegativeButton("Cancelar", null)
            .create()
    }
    
    private fun updateTotalPrice(etQuantity: EditText, tvTotalPrice: TextView, unitPrice: Double) {
        val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
        val total = quantity * unitPrice
        tvTotalPrice.text = "Total: $%.2f".format(total)
    }
    
    private fun processSale(
        spinnerProducts: Spinner,
        etQuantity: EditText,
        etCustomer: EditText,
        productMap: Map<String, Pair<Long, Double>>
    ) {
        val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
        val customerName = etCustomer.text.toString().trim()
        
        if (quantity <= 0) {
            Toast.makeText(context, "Cantidad inválida", Toast.LENGTH_SHORT).show()
            return
        }
        
        val selectedProductName = spinnerProducts.selectedItem?.toString() ?: ""
        val productData = productMap[selectedProductName]
        
        if (productData == null) {
            Toast.makeText(context, "Seleccione un producto", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            val product = saleViewModel.getProduct(productData.first)
            
            if (product == null) {
                Toast.makeText(context, "Producto no encontrado", Toast.LENGTH_SHORT).show()
                return@launch
            }
            
            if (product.stock < quantity) {
                Toast.makeText(context, "Stock insuficiente", Toast.LENGTH_SHORT).show()
                return@launch
            }
            
            val sale = Sale(
                productId = product.id,
                productName = product.name,
                quantity = quantity,
                unitPrice = product.price,
                totalPrice = quantity * product.price,
                customerName = customerName.ifEmpty { null }
            )
            
            saleViewModel.insertSale(sale)
            
            Toast.makeText(context, "Venta realizada", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun searchProductByBarcode(barcode: String) {
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(requireContext())
            val product = database.productDao().getProductByBarcode(barcode)
            
            if (product != null) {
                val displayName = "${product.name} - Stock: ${product.stock}"
                val position = productMap.keys.indexOf(displayName)
                
                if (position >= 0) {
                    spinnerProducts.setSelection(position)
                    Toast.makeText(context, "Producto encontrado: ${product.name}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Producto encontrado pero no en la lista", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Producto no encontrado con código: $barcode", Toast.LENGTH_LONG).show()
            }
        }
    }
}
