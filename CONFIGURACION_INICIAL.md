# ⚙️ Configuración Inicial - StockVentasApp

## 📱 Información del APK

**Ubicación:** `app/build/outputs/apk/debug/app-debug.apk`  
**Tamaño:** 29 MB  
**Versión:** 1.0  
**Versión de Base de Datos:** 11  
**Mínimo Android:** 7.0 (API 24)  
**Target Android:** 13 (API 33)

---

## 🔧 Configuración por Defecto

### Base de Datos
- **Nombre:** `stock_ventas_database`
- **Tipo:** SQLite (Room)
- **Ubicación:** `/data/data/com.stockventas/databases/`
- **Versión actual:** 11
- **Cifrado:** No (datos locales)

### Backups
- **Ubicación:** `/storage/emulated/0/Download/StockVentasBackups/`
- **Formato:** ZIP cifrado con AES-256
- **Nombre:** `backup_YYYYMMDD_HHmmss.zip`
- **Automático:** Al cerrar la app (si está activado)
- **Programado:** Configurable (diario/semanal/mensual)
- **Limpieza:** Automática (mantiene últimos 10)

### Permisos Requeridos
```xml
- CAMERA (para escaneo de códigos)
- INTERNET (para futuras integraciones)
- ACCESS_NETWORK_STATE (verificar conectividad)
- READ_EXTERNAL_STORAGE (leer backups)
- WRITE_EXTERNAL_STORAGE (guardar backups)
```

---

## 🗄️ Estructura de Base de Datos

### Tablas Principales

#### 1. products
```sql
id: Long (PK, AUTO)
name: String
description: String
price: Double
costPrice: Double
profitPercentage: Double
stock: Int
minStock: Int
category: String
barcode: String?
supplierId: Long?
supplierName: String?
isFavorite: Boolean (0/1)
createdAt: Long
```

#### 2. customers (Nueva v8)
```sql
id: Long (PK, AUTO)
name: String
phone: String?
email: String?
totalPurchases: Double (auto-calculado)
purchaseCount: Int (auto-calculado)
lastPurchaseDate: Long? (auto-actualizado)
createdAt: Long
```

#### 3. transactions
```sql
id: Long (PK, AUTO)
totalAmount: Double
totalCost: Double
totalProfit: Double
paymentMethod: String
itemCount: Int
discountPercentage: Double (v7)
discountAmount: Double (v7)
finalAmount: Double (v7)
amountPaid: Double (v10)
changeAmount: Double (v10)
customerName: String?
customerId: Long? (v8)
date: Long
```

#### 4. sales
```sql
id: Long (PK, AUTO)
productId: Long
productName: String
quantity: Int
unitCost: Double
unitPrice: Double
totalCost: Double
totalPrice: Double
profit: Double
paymentMethod: String
customerName: String?
date: Long
```

#### 5. cash_registers (v11)
```sql
id: Long (PK, AUTO)
openingDate: Long
closingDate: Long?
openingAmount: Double
expectedClosingAmount: Double
actualClosingAmount: Double
difference: Double
status: String (ABIERTA/CERRADA)
cashierName: String
notes: String?
totalSales: Double
totalCashSales: Double
totalCardSales: Double
totalTransferSales: Double
transactionCount: Int
```

#### Otras tablas:
- `categories` (v3)
- `suppliers` (v5)
- `purchase_orders` (v9)
- `purchase_order_items` (v9)
- `returns` (v10)

---

## 🎨 Categorías Predeterminadas

Al crear la base de datos, se insertan automáticamente:

1. **Bebidas** - Bebidas y refrescos
2. **Limpieza** - Productos de limpieza
3. **Lácteos** - Productos lácteos
4. **Snacks** - Botanas y golosinas
5. **Panadería** - Pan y pasteles
6. **Abarrotes** - Productos básicos

---

## 🔐 Seguridad

### Backup
- **Algoritmo:** AES-256
- **Modo:** CBC
- **IV:** Generado aleatoriamente por backup
- **Key derivation:** PBKDF2WithHmacSHA256
- **Iteraciones:** 65,536
- **Salt:** Generado aleatoriamente

### Datos Locales
- Todos los datos se almacenan localmente
- No hay transmisión de datos a servidores externos
- Backups se almacenan en el dispositivo
- El usuario controla completamente sus datos

---

## 📊 Valores por Defecto

### Productos
- **Stock mínimo:** 10 unidades
- **Porcentaje de ganancia:** 30%
- **Favorito:** No

### Transacciones
- **Método de pago:** Efectivo
- **Descuento:** 0%

### Backup
- **Automático al cerrar:** Activado
- **Programado:** Desactivado
- **Frecuencia:** Diario
- **Retención:** Últimos 10 backups

### Notificaciones
- **Stock bajo:** Activadas
- **Frecuencia máxima:** 1 cada 6 horas

---

## 🚀 Proceso de Inicialización

### Primera Vez
1. **Instalar APK**
2. **Otorgar permisos** (cámara, almacenamiento)
3. **Base de datos se crea automáticamente**
4. **Categorías predeterminadas se insertan**
5. **Listo para usar**

### Configuración Recomendada
1. **Abrir una caja** (Caja Chica)
2. **Agregar al menos 5 productos**
3. **Agregar algunos clientes** (opcional)
4. **Marcar productos favoritos** (los más vendidos)
5. **Configurar backup automático** (Backups > Ajustes)
6. **Realizar venta de prueba**

---

## 🔄 Migraciones de Base de Datos

La app maneja automáticamente las actualizaciones de base de datos:

```
v1 → v2: Precio de costo y ganancia
v2 → v3: Categorías
v3 → v4: Sales mejorado + Transactions
v4 → v5: Proveedores
v5 → v6: Productos favoritos
v6 → v7: Descuentos ✅
v7 → v8: Clientes ✅
v8 → v9: Órdenes de compra
v9 → v10: Devoluciones y vuelto
v10 → v11: Caja chica
```

**Todas las migraciones preservan los datos existentes.**

---

## 📱 Compatibilidad

### Dispositivos Compatibles
- ✅ Smartphones Android 7.0+
- ✅ Tablets Android 7.0+
- ⚠️ Android TV (no optimizado)
- ❌ iOS (no compatible)

### Características del Dispositivo
- **Cámara:** Opcional (para escaneo)
- **Almacenamiento:** Mínimo 50 MB libres
- **RAM:** Mínimo 2 GB recomendado
- **Procesador:** Cualquier ARM o x86

---

## 🛠️ Troubleshooting Común

### Base de Datos Corrupta
```bash
# Restaurar desde backup más reciente
Backups > Seleccionar backup > Restaurar
```

### Permisos Denegados
```
Configuración del dispositivo > Apps > StockVentas > Permisos
- Activar Cámara
- Activar Almacenamiento
```

### App Lenta
```
1. Ir a Backups
2. Crear backup
3. Desinstalar app
4. Reinstalar
5. Restaurar backup
```

---

## 📞 Información Técnica

### Package Name
```
com.stockventas
```

### Versioning
```
versionCode: 1
versionName: "1.0"
```

### Build Type
```
debug (para desarrollo)
release (para producción - requiere firma)
```

---

## ✅ Checklist de Verificación

Antes de usar en producción:

- [ ] App instalada correctamente
- [ ] Permisos otorgados
- [ ] Base de datos creada (automático)
- [ ] Caja abierta
- [ ] Al menos 1 producto agregado
- [ ] Backup automático configurado
- [ ] Venta de prueba realizada
- [ ] Analytics mostrando datos
- [ ] Notificaciones funcionando

---

**¡La app está lista para usar! 🎉**

---

*Última actualización: 18 de Noviembre, 2024*
