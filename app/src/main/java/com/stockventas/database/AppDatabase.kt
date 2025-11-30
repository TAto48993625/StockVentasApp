package com.stockventas.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.stockventas.models.Product
import com.stockventas.models.Sale
import com.stockventas.models.Category
import com.stockventas.models.Transaction
import com.stockventas.models.Supplier
import com.stockventas.models.Customer
import com.stockventas.models.PurchaseOrder
import com.stockventas.models.PurchaseOrderItem
import com.stockventas.models.Return
import com.stockventas.models.CashRegister
import com.stockventas.models.User
import com.stockventas.models.ActivityLog
import com.stockventas.models.CashMovement
import com.stockventas.models.AccountPayment

@Database(entities = [Product::class, Sale::class, Category::class, Transaction::class, Supplier::class, Customer::class, PurchaseOrder::class, PurchaseOrderItem::class, Return::class, CashRegister::class, User::class, ActivityLog::class, CashMovement::class, AccountPayment::class], version = 14, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun supplierDao(): SupplierDao
    abstract fun customerDao(): CustomerDao
    abstract fun purchaseOrderDao(): PurchaseOrderDao
    abstract fun purchaseOrderItemDao(): PurchaseOrderItemDao
    abstract fun userDao(): UserDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun returnDao(): ReturnDao
    abstract fun cashRegisterDao(): CashRegisterDao
    abstract fun cashMovementDao(): CashMovementDao
    abstract fun accountPaymentDao(): AccountPaymentDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE products ADD COLUMN costPrice REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE products ADD COLUMN profitPercentage REAL NOT NULL DEFAULT 0.0")
            }
        }
        
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """)
                
                // Insertar categorías predeterminadas
                database.execSQL("INSERT INTO categories (name, description, createdAt) VALUES ('Bebidas', 'Bebidas y refrescos', ${System.currentTimeMillis()})")
                database.execSQL("INSERT INTO categories (name, description, createdAt) VALUES ('Limpieza', 'Productos de limpieza', ${System.currentTimeMillis()})")
                database.execSQL("INSERT INTO categories (name, description, createdAt) VALUES ('Lácteos', 'Productos lácteos', ${System.currentTimeMillis()})")
                database.execSQL("INSERT INTO categories (name, description, createdAt) VALUES ('Snacks', 'Botanas y golosinas', ${System.currentTimeMillis()})")
                database.execSQL("INSERT INTO categories (name, description, createdAt) VALUES ('Panadería', 'Pan y pasteles', ${System.currentTimeMillis()})")
                database.execSQL("INSERT INTO categories (name, description, createdAt) VALUES ('Abarrotes', 'Productos básicos', ${System.currentTimeMillis()})")
            }
        }
        
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Agregar nuevas columnas a la tabla sales
                database.execSQL("ALTER TABLE sales ADD COLUMN unitCost REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE sales ADD COLUMN totalCost REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE sales ADD COLUMN profit REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE sales ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'Efectivo'")
                
                // Crear tabla de transacciones
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        totalAmount REAL NOT NULL,
                        totalCost REAL NOT NULL,
                        totalProfit REAL NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        itemCount INTEGER NOT NULL,
                        date INTEGER NOT NULL,
                        customerName TEXT
                    )
                """)
            }
        }
        
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Crear tabla de proveedores
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS suppliers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        company TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        email TEXT NOT NULL,
                        address TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """)
                
                // Agregar columnas de proveedor a productos
                database.execSQL("ALTER TABLE products ADD COLUMN supplierId INTEGER")
                database.execSQL("ALTER TABLE products ADD COLUMN supplierName TEXT")
            }
        }
        
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Agregar campo de favorito a productos
                database.execSQL("ALTER TABLE products ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
            }
        }
        
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Agregar campos de descuento a transacciones
                database.execSQL("ALTER TABLE transactions ADD COLUMN discountPercentage REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE transactions ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE transactions ADD COLUMN finalAmount REAL NOT NULL DEFAULT 0.0")
                
                // Actualizar finalAmount con el valor de totalAmount para registros existentes
                database.execSQL("UPDATE transactions SET finalAmount = totalAmount WHERE finalAmount = 0.0")
            }
        }
        
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Crear tabla de clientes
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS customers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        phone TEXT,
                        email TEXT,
                        totalPurchases REAL NOT NULL DEFAULT 0.0,
                        purchaseCount INTEGER NOT NULL DEFAULT 0,
                        lastPurchaseDate INTEGER,
                        createdAt INTEGER NOT NULL
                    )
                """)
                
                // Agregar campo customerId a transacciones
                database.execSQL("ALTER TABLE transactions ADD COLUMN customerId INTEGER")
            }
        }
        
        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Crear tabla de órdenes de compra
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS purchase_orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        supplierId INTEGER NOT NULL,
                        supplierName TEXT NOT NULL,
                        orderNumber TEXT NOT NULL,
                        totalAmount REAL NOT NULL,
                        status TEXT NOT NULL DEFAULT 'Pendiente',
                        notes TEXT,
                        orderDate INTEGER NOT NULL,
                        receivedDate INTEGER,
                        createdAt INTEGER NOT NULL
                    )
                """)
                
                // Crear tabla de items de órdenes de compra
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS purchase_order_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        purchaseOrderId INTEGER NOT NULL,
                        productId INTEGER NOT NULL,
                        productName TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        unitCost REAL NOT NULL,
                        totalCost REAL NOT NULL
                    )
                """)
            }
        }
        
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    ALTER TABLE transactions ADD COLUMN amountPaid REAL NOT NULL DEFAULT 0.0
                """)
                database.execSQL("""
                    ALTER TABLE transactions ADD COLUMN changeAmount REAL NOT NULL DEFAULT 0.0
                """)
                database.execSQL("""
                    UPDATE transactions SET amountPaid = finalAmount WHERE amountPaid = 0.0
                """)
                
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS returns (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        transactionId INTEGER NOT NULL,
                        productId INTEGER NOT NULL,
                        productName TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        returnAmount REAL NOT NULL,
                        reason TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'APROBADA',
                        date INTEGER NOT NULL,
                        notes TEXT
                    )
                """)
            }
        }
        
        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS cash_registers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        openingDate INTEGER NOT NULL,
                        closingDate INTEGER,
                        openingAmount REAL NOT NULL,
                        expectedClosingAmount REAL NOT NULL DEFAULT 0.0,
                        actualClosingAmount REAL NOT NULL DEFAULT 0.0,
                        difference REAL NOT NULL DEFAULT 0.0,
                        status TEXT NOT NULL DEFAULT 'ABIERTA',
                        cashierName TEXT NOT NULL,
                        notes TEXT,
                        totalSales REAL NOT NULL DEFAULT 0.0,
                        totalCashSales REAL NOT NULL DEFAULT 0.0,
                        totalCardSales REAL NOT NULL DEFAULT 0.0,
                        totalTransferSales REAL NOT NULL DEFAULT 0.0,
                        transactionCount INTEGER NOT NULL DEFAULT 0
                    )
                """)
            }
        }
        
        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Crear tabla de usuarios
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        username TEXT NOT NULL UNIQUE,
                        password TEXT NOT NULL,
                        fullName TEXT NOT NULL,
                        email TEXT,
                        role TEXT NOT NULL,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL,
                        lastLogin INTEGER,
                        createdBy INTEGER
                    )
                """)
                
                // Crear tabla de logs de actividad
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS activity_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        username TEXT NOT NULL,
                        action TEXT NOT NULL,
                        module TEXT NOT NULL,
                        description TEXT NOT NULL,
                        details TEXT,
                        timestamp INTEGER NOT NULL,
                        ipAddress TEXT
                    )
                """)
                
                // Insertar usuario admin por defecto
                // Usuario: admin, Contraseña: admin123 (hasheada con SHA-256)
                database.execSQL("""
                    INSERT INTO users (username, password, fullName, email, role, isActive, createdAt)
                    VALUES (
                        'admin',
                        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
                        'Administrador',
                        'admin@stockventas.com',
                        'ADMIN',
                        1,
                        ${System.currentTimeMillis()}
                    )
                """)
            }
        }
        
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Crear tabla de movimientos de caja
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS cash_movements (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        cashRegisterId INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        amount REAL NOT NULL,
                        description TEXT NOT NULL,
                        date INTEGER NOT NULL,
                        createdBy TEXT NOT NULL,
                        receipt TEXT
                    )
                """)
            }
        }
        
        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Agregar campo currentBalance a customers
                database.execSQL("ALTER TABLE customers ADD COLUMN currentBalance REAL NOT NULL DEFAULT 0.0")
                
                // Crear tabla de pagos de cuenta corriente
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS account_payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        customerId INTEGER NOT NULL,
                        customerName TEXT NOT NULL,
                        amount REAL NOT NULL,
                        paymentMethod TEXT NOT NULL DEFAULT 'Efectivo',
                        notes TEXT,
                        createdBy TEXT NOT NULL DEFAULT 'Sistema',
                        createdAt INTEGER NOT NULL
                    )
                """)
            }
        }
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stock_ventas_database"
                )
                .addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, 
                    MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, 
                    MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13,
                    MIGRATION_13_14
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        createDefaultAdmin(db)
                    }
                })
                .build()
                INSTANCE = instance
                // Crear admin al inicializar
                createDefaultAdminIfNotExists(instance)
                instance
            }
        }
        
        private fun createDefaultAdmin(db: SupportSQLiteDatabase) {
            // Hash de "admin123" con SHA-256
            val hashedPassword = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"
            db.execSQL("""
                INSERT OR IGNORE INTO users (username, password, fullName, email, role, isActive, createdAt)
                VALUES ('admin', '$hashedPassword', 'Administrador', null, 'ADMIN', 1, ${System.currentTimeMillis()})
            """)
        }
        
        private fun createDefaultAdminIfNotExists(db: AppDatabase) {
            Thread {
                try {
                    // Hash de "admin123" con SHA-256
                    val hashedPassword = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"
                    db.openHelper.writableDatabase.execSQL("""
                        INSERT OR IGNORE INTO users (username, password, fullName, email, role, isActive, createdAt)
                        VALUES ('admin', '$hashedPassword', 'Administrador', null, 'ADMIN', 1, ${System.currentTimeMillis()})
                    """)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }
}
