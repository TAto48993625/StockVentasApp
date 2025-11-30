package com.stockventas.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.stockventas.models.*
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class CsvExporter(private val context: Context) {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    private val dateFormatShort = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val fileNameFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    // Exportar productos
    fun exportProducts(products: List<Product>): File {
        val fileName = "productos_${fileNameFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        FileWriter(file).use { writer ->
            // Encabezados
            writer.append("ID,Nombre,Descripción,Precio Costo,% Ganancia,Precio Venta,Stock,Categoría,Stock Mínimo,Código Barras,Proveedor,Favorito\n")
            
            // Datos
            products.forEach { product ->
                writer.append("${product.id},")
                writer.append("\"${escapeCsv(product.name)}\",")
                writer.append("\"${escapeCsv(product.description)}\",")
                writer.append("${product.costPrice},")
                writer.append("${product.profitPercentage},")
                writer.append("${product.price},")
                writer.append("${product.stock},")
                writer.append("\"${escapeCsv(product.category)}\",")
                writer.append("${product.minStock},")
                writer.append("\"${escapeCsv(product.barcode ?: "")}\",")
                writer.append("\"${escapeCsv(product.supplierName ?: "")}\",")
                writer.append("${if (product.isFavorite) "Sí" else "No"}\n")
            }
        }
        
        return file
    }

    // Exportar transacciones
    fun exportTransactions(transactions: List<Transaction>): File {
        val fileName = "transacciones_${fileNameFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        FileWriter(file).use { writer ->
            // Encabezados
            writer.append("ID,Fecha,Monto Total,Costo Total,Ganancia,Método Pago,Cantidad Items,Descuento %,Descuento $,Total Final,Cliente\n")
            
            // Datos
            transactions.forEach { transaction ->
                writer.append("${transaction.id},")
                writer.append("\"${dateFormat.format(Date(transaction.date))}\",")
                writer.append("${transaction.totalAmount},")
                writer.append("${transaction.totalCost},")
                writer.append("${transaction.totalProfit},")
                writer.append("\"${transaction.paymentMethod}\",")
                writer.append("${transaction.itemCount},")
                writer.append("${transaction.discountPercentage},")
                writer.append("${transaction.discountAmount},")
                writer.append("${transaction.finalAmount},")
                writer.append("\"${escapeCsv(transaction.customerName ?: "")}\"\n")
            }
        }
        
        return file
    }

    // Exportar ventas
    fun exportSales(sales: List<Sale>): File {
        val fileName = "ventas_${fileNameFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        FileWriter(file).use { writer ->
            // Encabezados
            writer.append("ID,Fecha,Producto,Cantidad,Precio Unitario,Costo Unitario,Total,Costo Total,Ganancia,Método Pago,Cliente\n")
            
            // Datos
            sales.forEach { sale ->
                writer.append("${sale.id},")
                writer.append("\"${dateFormat.format(Date(sale.date))}\",")
                writer.append("\"${escapeCsv(sale.productName)}\",")
                writer.append("${sale.quantity},")
                writer.append("${sale.unitPrice},")
                writer.append("${sale.unitCost},")
                writer.append("${sale.totalPrice},")
                writer.append("${sale.totalCost},")
                writer.append("${sale.profit},")
                writer.append("\"${sale.paymentMethod}\",")
                writer.append("\"${escapeCsv(sale.customerName ?: "")}\"\n")
            }
        }
        
        return file
    }

    // Exportar proveedores
    fun exportSuppliers(suppliers: List<Supplier>): File {
        val fileName = "proveedores_${fileNameFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        FileWriter(file).use { writer ->
            // Encabezados
            writer.append("ID,Nombre,Empresa,Teléfono,Email,Dirección,Notas,Fecha Creación\n")
            
            // Datos
            suppliers.forEach { supplier ->
                writer.append("${supplier.id},")
                writer.append("\"${escapeCsv(supplier.name)}\",")
                writer.append("\"${escapeCsv(supplier.company)}\",")
                writer.append("\"${escapeCsv(supplier.phone)}\",")
                writer.append("\"${escapeCsv(supplier.email)}\",")
                writer.append("\"${escapeCsv(supplier.address)}\",")
                writer.append("\"${escapeCsv(supplier.notes)}\",")
                writer.append("\"${dateFormat.format(Date(supplier.createdAt))}\"\n")
            }
        }
        
        return file
    }

    // Exportar órdenes de compra
    fun exportPurchaseOrders(orders: List<PurchaseOrder>): File {
        val fileName = "ordenes_compra_${fileNameFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        FileWriter(file).use { writer ->
            // Encabezados
            writer.append("ID,Número Orden,Proveedor,Monto Total,Estado,Fecha Orden,Fecha Recibida,Notas\n")
            
            // Datos
            orders.forEach { order ->
                writer.append("${order.id},")
                writer.append("\"${escapeCsv(order.orderNumber)}\",")
                writer.append("\"${escapeCsv(order.supplierName)}\",")
                writer.append("${order.totalAmount},")
                writer.append("\"${order.status}\",")
                writer.append("\"${dateFormat.format(Date(order.orderDate))}\",")
                writer.append("\"${if (order.receivedDate != null) dateFormat.format(Date(order.receivedDate)) else ""}\",")
                writer.append("\"${escapeCsv(order.notes ?: "")}\"\n")
            }
        }
        
        return file
    }

    // Exportar clientes
    fun exportCustomers(customers: List<Customer>): File {
        val fileName = "clientes_${fileNameFormat.format(Date())}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        FileWriter(file).use { writer ->
            // Encabezados
            writer.append("ID,Nombre,Teléfono,Email,Total Compras,Cantidad Compras,Última Compra,Fecha Creación\n")
            
            // Datos
            customers.forEach { customer ->
                writer.append("${customer.id},")
                writer.append("\"${escapeCsv(customer.name)}\",")
                writer.append("\"${escapeCsv(customer.phone ?: "")}\",")
                writer.append("\"${escapeCsv(customer.email ?: "")}\",")
                writer.append("${customer.totalPurchases},")
                writer.append("${customer.purchaseCount},")
                writer.append("\"${if (customer.lastPurchaseDate != null) dateFormat.format(Date(customer.lastPurchaseDate)) else ""}\",")
                writer.append("\"${dateFormat.format(Date(customer.createdAt))}\"\n")
            }
        }
        
        return file
    }

    // Compartir archivo
    fun shareFile(file: File, title: String = "Compartir CSV") {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Exportación de datos - Stock y Ventas")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, title))
    }

    // Escapar caracteres especiales CSV
    private fun escapeCsv(text: String): String {
        return text.replace("\"", "\"\"")
    }
}
