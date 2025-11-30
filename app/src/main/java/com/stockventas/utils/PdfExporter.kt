package com.stockventas.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.stockventas.models.*
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class PdfExporter(private val context: Context) {
    
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val dateFormatShort = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val fileNameFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "AR"))
    
    // Colores corporativos
    private val primaryColor = DeviceRgb(33, 150, 243) // Azul Material
    private val dangerColor = DeviceRgb(244, 67, 54)   // Rojo Material
    private val successColor = DeviceRgb(76, 175, 80)  // Verde Material
    
    /**
     * Exportar productos con stock bajo a PDF
     */
    fun exportLowStockProducts(products: List<Product>): File {
        val fileName = "stock_bajo_${fileNameFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        
        // Título
        document.add(
            Paragraph("⚠️ PRODUCTOS CON STOCK BAJO")
                .setBold()
                .setFontSize(20f)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(dangerColor)
        )
        
        // Fecha y hora
        document.add(
            Paragraph("Generado: ${dateFormat.format(Date())}")
                .setFontSize(10f)
                .setTextAlignment(TextAlignment.CENTER)
        )
        
        document.add(Paragraph("\n"))
        
        // Resumen
        document.add(
            Paragraph("Total de productos con stock bajo: ${products.size}")
                .setBold()
                .setFontSize(12f)
        )
        
        document.add(Paragraph("\n"))
        
        // Tabla
        val table = Table(UnitValue.createPercentArray(floatArrayOf(30f, 15f, 15f, 20f, 20f)))
        table.setWidth(UnitValue.createPercentValue(100f))
        
        // Encabezados
        addHeaderCell(table, "Producto")
        addHeaderCell(table, "Stock Actual")
        addHeaderCell(table, "Stock Mínimo")
        addHeaderCell(table, "Precio")
        addHeaderCell(table, "Estado")
        
        // Datos
        products.forEach { product ->
            table.addCell(Cell().add(Paragraph(product.name).setFontSize(9f)))
            
            val stockCell = Cell().add(Paragraph("${product.stock}").setFontSize(9f))
            if (product.stock == 0) {
                stockCell.setBackgroundColor(DeviceRgb(255, 235, 238)) // Rojo claro
            }
            table.addCell(stockCell)
            
            table.addCell(Cell().add(Paragraph("${product.minStock}").setFontSize(9f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(product.price)).setFontSize(9f)))
            
            val status = when {
                product.stock == 0 -> "AGOTADO"
                product.stock <= product.minStock -> "BAJO"
                else -> "OK"
            }
            val statusColor = when {
                product.stock == 0 -> dangerColor
                product.stock <= product.minStock -> DeviceRgb(255, 152, 0) // Naranja
                else -> successColor
            }
            table.addCell(
                Cell().add(
                    Paragraph(status)
                        .setFontSize(9f)
                        .setBold()
                        .setFontColor(statusColor)
                )
            )
        }
        
        document.add(table)
        
        // Pie de página
        document.add(Paragraph("\n\n"))
        document.add(
            Paragraph("Este reporte fue generado automáticamente por StockVentas App")
                .setFontSize(8f)
                .setItalic()
                .setTextAlignment(TextAlignment.CENTER)
        )
        
        document.close()
        return file
    }
    
    /**
     * Exportar todos los productos a PDF
     */
    fun exportProducts(products: List<Product>): File {
        val fileName = "productos_${fileNameFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        
        // Título
        document.add(
            Paragraph("📦 LISTADO DE PRODUCTOS")
                .setBold()
                .setFontSize(20f)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(primaryColor)
        )
        
        document.add(
            Paragraph("Generado: ${dateFormat.format(Date())}")
                .setFontSize(10f)
                .setTextAlignment(TextAlignment.CENTER)
        )
        
        document.add(Paragraph("\n"))
        
        // Resumen
        val totalValue = products.sumOf { it.price * it.stock }
        document.add(Paragraph("Total de productos: ${products.size}").setFontSize(10f))
        document.add(Paragraph("Valor total en inventario: ${currencyFormat.format(totalValue)}").setFontSize(10f).setBold())
        
        document.add(Paragraph("\n"))
        
        // Tabla
        val table = Table(UnitValue.createPercentArray(floatArrayOf(25f, 15f, 15f, 15f, 15f, 15f)))
        table.setWidth(UnitValue.createPercentValue(100f))
        
        addHeaderCell(table, "Producto")
        addHeaderCell(table, "Categoría")
        addHeaderCell(table, "Stock")
        addHeaderCell(table, "P. Costo")
        addHeaderCell(table, "P. Venta")
        addHeaderCell(table, "% Ganancia")
        
        products.forEach { product ->
            table.addCell(Cell().add(Paragraph(product.name).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(product.category).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph("${product.stock}").setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(product.costPrice)).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(product.price)).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph("${product.profitPercentage}%").setFontSize(8f)))
        }
        
        document.add(table)
        addFooter(document)
        
        document.close()
        return file
    }
    
    /**
     * Exportar transacciones a PDF
     */
    fun exportTransactions(transactions: List<Transaction>): File {
        val fileName = "transacciones_${fileNameFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        
        // Título
        document.add(
            Paragraph("💰 REPORTE DE TRANSACCIONES")
                .setBold()
                .setFontSize(20f)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(primaryColor)
        )
        
        document.add(
            Paragraph("Generado: ${dateFormat.format(Date())}")
                .setFontSize(10f)
                .setTextAlignment(TextAlignment.CENTER)
        )
        
        document.add(Paragraph("\n"))
        
        // Resumen
        val totalSales = transactions.sumOf { it.finalAmount }
        val totalCost = transactions.sumOf { it.totalCost }
        val totalProfit = transactions.sumOf { it.totalProfit }
        
        document.add(Paragraph("Resumen del Período").setBold().setFontSize(12f))
        document.add(Paragraph("Total de transacciones: ${transactions.size}").setFontSize(10f))
        document.add(Paragraph("Ventas totales: ${currencyFormat.format(totalSales)}").setFontSize(10f))
        document.add(Paragraph("Costo total: ${currencyFormat.format(totalCost)}").setFontSize(10f))
        document.add(Paragraph("Ganancia total: ${currencyFormat.format(totalProfit)}").setFontSize(10f).setBold().setFontColor(successColor))
        
        document.add(Paragraph("\n"))
        
        // Tabla
        val table = Table(UnitValue.createPercentArray(floatArrayOf(20f, 15f, 15f, 15f, 15f, 20f)))
        table.setWidth(UnitValue.createPercentValue(100f))
        
        addHeaderCell(table, "Fecha")
        addHeaderCell(table, "Items")
        addHeaderCell(table, "Método")
        addHeaderCell(table, "Total")
        addHeaderCell(table, "Ganancia")
        addHeaderCell(table, "Cliente")
        
        transactions.forEach { tx ->
            table.addCell(Cell().add(Paragraph(dateFormatShort.format(Date(tx.date))).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph("${tx.itemCount}").setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(tx.paymentMethod).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(tx.finalAmount)).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(tx.totalProfit)).setFontSize(8f).setFontColor(successColor)))
            table.addCell(Cell().add(Paragraph(tx.customerName ?: "Sin cliente").setFontSize(8f)))
        }
        
        document.add(table)
        addFooter(document)
        
        document.close()
        return file
    }
    
    /**
     * Exportar ventas a PDF
     */
    fun exportSales(sales: List<Sale>): File {
        val fileName = "ventas_${fileNameFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        
        document.add(
            Paragraph("🛒 DETALLE DE VENTAS")
                .setBold()
                .setFontSize(20f)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(primaryColor)
        )
        
        document.add(
            Paragraph("Generado: ${dateFormat.format(Date())}")
                .setFontSize(10f)
                .setTextAlignment(TextAlignment.CENTER)
        )
        
        document.add(Paragraph("\n"))
        
        // Tabla
        val table = Table(UnitValue.createPercentArray(floatArrayOf(20f, 25f, 10f, 15f, 15f, 15f)))
        table.setWidth(UnitValue.createPercentValue(100f))
        
        addHeaderCell(table, "Fecha")
        addHeaderCell(table, "Producto")
        addHeaderCell(table, "Cant.")
        addHeaderCell(table, "P. Unit.")
        addHeaderCell(table, "Total")
        addHeaderCell(table, "Ganancia")
        
        sales.forEach { sale ->
            table.addCell(Cell().add(Paragraph(dateFormatShort.format(Date(sale.date))).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(sale.productName).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph("${sale.quantity}").setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(sale.unitPrice)).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(sale.totalPrice)).setFontSize(8f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(sale.profit)).setFontSize(8f).setFontColor(successColor)))
        }
        
        document.add(table)
        addFooter(document)
        
        document.close()
        return file
    }
    
    /**
     * Exportar proveedores a PDF
     */
    fun exportSuppliers(suppliers: List<Supplier>): File {
        val fileName = "proveedores_${fileNameFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        
        document.add(
            Paragraph("📞 LISTADO DE PROVEEDORES")
                .setBold()
                .setFontSize(20f)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(primaryColor)
        )
        
        document.add(Paragraph("\n"))
        
        suppliers.forEach { supplier ->
            // Card para cada proveedor
            val card = Paragraph()
                .setBold()
                .setFontSize(12f)
                .add("${supplier.name} - ${supplier.company}\n")
            
            val details = Paragraph()
                .setFontSize(9f)
                .add("📱 ${supplier.phone}\n")
                .add("📧 ${supplier.email}\n")
                .add("📍 ${supplier.address}\n")
            
            if (supplier.notes.isNotBlank()) {
                details.add("📝 ${supplier.notes}\n")
            }
            
            document.add(card)
            document.add(details)
            document.add(Paragraph("\n"))
        }
        
        addFooter(document)
        document.close()
        return file
    }
    
    /**
     * Exportar clientes a PDF
     */
    fun exportCustomers(customers: List<Customer>): File {
        val fileName = "clientes_${fileNameFormat.format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        
        document.add(
            Paragraph("👥 LISTADO DE CLIENTES")
                .setBold()
                .setFontSize(20f)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(primaryColor)
        )
        
        document.add(Paragraph("\n"))
        
        val table = Table(UnitValue.createPercentArray(floatArrayOf(25f, 20f, 20f, 15f, 20f)))
        table.setWidth(UnitValue.createPercentValue(100f))
        
        addHeaderCell(table, "Nombre")
        addHeaderCell(table, "Teléfono")
        addHeaderCell(table, "Email")
        addHeaderCell(table, "Compras")
        addHeaderCell(table, "Total Gastado")
        
        customers.forEach { customer ->
            table.addCell(Cell().add(Paragraph(customer.name).setFontSize(9f)))
            table.addCell(Cell().add(Paragraph(customer.phone ?: "-").setFontSize(9f)))
            table.addCell(Cell().add(Paragraph(customer.email ?: "-").setFontSize(9f)))
            table.addCell(Cell().add(Paragraph("${customer.purchaseCount}").setFontSize(9f)))
            table.addCell(Cell().add(Paragraph(currencyFormat.format(customer.totalPurchases)).setFontSize(9f)))
        }
        
        document.add(table)
        addFooter(document)
        
        document.close()
        return file
    }
    
    // Helper functions
    private fun addHeaderCell(table: Table, text: String) {
        table.addCell(
            Cell().add(
                Paragraph(text)
                    .setBold()
                    .setFontSize(10f)
                    .setFontColor(ColorConstants.WHITE)
            ).setBackgroundColor(primaryColor)
        )
    }
    
    private fun addFooter(document: Document) {
        document.add(Paragraph("\n\n"))
        document.add(
            Paragraph("Generado por StockVentas App - ${dateFormat.format(Date())}")
                .setFontSize(8f)
                .setItalic()
                .setTextAlignment(TextAlignment.CENTER)
        )
    }
    
    /**
     * Compartir archivo PDF
     */
    fun shareFile(file: File, title: String = "Compartir PDF") {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte - StockVentas")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(shareIntent, title))
    }
}
