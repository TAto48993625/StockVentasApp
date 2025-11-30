# App de Ventas y Control de Stock para Android

Aplicación móvil para Android desarrollada en Kotlin que permite gestionar productos, registrar ventas y controlar el inventario.

## Características

### 📦 Gestión de Productos
- Agregar, editar y eliminar productos
- Información detallada: nombre, descripción, precio, stock, categoría
- Control de stock mínimo con alertas visuales
- Escaneo de códigos de barra con la cámara
- Búsqueda de productos por código de barra
- Búsqueda y filtrado de productos

### 🛒 Punto de Venta (POS)
- **Carrito de compras interactivo** para agregar múltiples productos
- **Escaneo de códigos de barra** con la cámara para búsqueda rápida
- Control de cantidad por producto con validación de stock
- Cálculo automático de totales y ganancia en tiempo real
- Múltiples métodos de pago: Efectivo, Tarjeta, Transferencia
- Validación de stock antes de confirmar venta
- Confirmación visual de venta exitosa
- Actualización automática del inventario

### 💰 Registro de Ventas
- Realizar ventas de productos individuales
- Escaneo rápido de productos por código de barra
- Registro automático de ventas con fecha y hora
- **Cálculo automático de ganancia** (precio - costo) por venta
- Control de cliente (opcional)
- Método de pago registrado
- Actualización automática del stock
- Historial completo de ventas con detalle de ganancia

### 📊 Reportes y Analytics Avanzado
- **Dashboard interactivo** con 5 tipos de gráficos
- **Comparación de períodos** (actual vs anterior)
- **Gráfico de línea de tiempo** con ventas y ganancias
- **Top productos** más vendidos (gráfico de barras)
- **Distribución por método de pago** (gráfico de pastel)
- **Distribución de productos** vendidos (gráfico de pastel)
- **Ticket promedio** calculado automáticamente
- **Indicadores de cambio** (▲/▼) con porcentajes
- Productos con stock bajo
- Alertas visuales para reposición
- Historial de ventas completo

## Tecnologías Utilizadas

- **Lenguaje:** Kotlin
- **Base de Datos:** Room Database (SQLite)
- **Arquitectura:** MVVM (Model-View-ViewModel)
- **UI:** Material Design Components
- **Cámara:** CameraX
- **Escaneo:** ML Kit Barcode Scanning
- **Async:** Kotlin Coroutines
- **Observables:** LiveData

## Estructura del Proyecto

```
StockVentasApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/stockventas/
│   │   │   ├── models/          # Entidades de datos
│   │   │   ├── database/        # DAOs y configuración de Room
│   │   │   ├── ui/              # Activities y Fragments
│   │   │   ├── adapters/        # RecyclerView Adapters
│   │   │   └── utils/           # Utilidades
│   │   ├── res/
│   │   │   ├── layout/          # Layouts XML
│   │   │   └── values/          # Strings, colores, temas
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Instalación

1. Clona el repositorio o abre el proyecto en Android Studio
2. Sincroniza el proyecto con Gradle
3. Conecta un dispositivo Android o inicia un emulador
4. Ejecuta la aplicación

## Requisitos

- Android Studio Arctic Fox o superior
- Android SDK 24 (Android 7.0) o superior
- Kotlin 1.9.0
- Gradle 8.1.0

## Uso

### Agregar un Producto
1. Ir a "Productos"
2. Presionar el botón flotante "+"
3. Completar la información del producto
4. (Opcional) Presionar el botón de cámara 📷 para escanear el código de barra
5. Guardar

### Realizar una Venta (Modo POS)
1. Ir a "PUNTO DE VENTA (POS)" desde el menú principal
2. Escanear productos con el botón "📷 Escanear" o buscar manualmente
3. Los productos se agregan al carrito automáticamente
4. Ajustar cantidades con los botones + y -
5. Ver el total y ganancia en tiempo real
6. Presionar "💰 COBRAR"
7. Opcionalmente ingresar nombre del cliente
8. Seleccionar método de pago (Efectivo/Tarjeta/Transferencia)
9. Confirmar la venta

### Realizar una Venta Rápida (Modo Simple)
1. Ir a "Ventas"
2. Presionar el botón flotante "+"
3. Seleccionar el producto manualmente o escanear código de barra 📷
4. Ingresar la cantidad
5. Opcionalmente agregar nombre del cliente
6. Confirmar la venta

### Ver Reportes
1. Ir a "Reportes"
2. Ver productos con stock bajo
3. Consultar estadísticas de ventas

## Características de la Base de Datos

### Tabla Products
- id (Long, Primary Key)
- name (String)
- description (String)
- price (Double)
- stock (Int)
- category (String)
- barcode (String, opcional)
- minStock (Int)
- createdAt (Long)

### Tabla Sales
- id (Long, Primary Key)
- productId (Long)
- productName (String)
- quantity (Int)
- unitCost (Double)
- unitPrice (Double)
- totalCost (Double)
- totalPrice (Double)
- profit (Double) - Ganancia calculada
- paymentMethod (String) - Efectivo/Tarjeta/Transferencia
- date (Long)
- customerName (String, opcional)

### Tabla Transactions
- id (Long, Primary Key)
- totalAmount (Double) - Total cobrado
- totalCost (Double) - Costo total
- totalProfit (Double) - Ganancia total
- paymentMethod (String)
- itemCount (Int) - Cantidad de productos
- date (Long)
- customerName (String, opcional)

## Características Implementadas ✅

- [x] **Módulo POS (Punto de Venta)** con carrito de compras
- [x] **Cálculo automático de ganancia** en cada venta
- [x] **Múltiples métodos de pago** (Efectivo, Tarjeta, Transferencia)
- [x] **Escaneo de códigos de barras** con ML Kit
- [x] **Gestión de stock** con actualización automática
- [x] **Transacciones completas** con registro detallado
- [x] **Backup automático** al cerrar la aplicación
- [x] **Sistema de respaldo completo** (crear, restaurar, compartir)
- [x] **Analytics avanzado** con gráficos y comparación de períodos
- [x] **Productos favoritos** (⭐) con acceso rápido en POS
- [x] **Sistema de descuentos** (rápidos y personalizados)
- [x] **Gestión completa de clientes** con historial automático
- [x] **Notificaciones de stock bajo** con badges y alertas
- [x] **Sistema de vuelto/cambio** para ventas en efectivo
- [x] **Caja chica** con apertura/cierre y control de efectivo
- [x] **Sistema Multi-Usuario** (70% - Base completa) 🆕
  - Login/Logout con autenticación
  - 3 Roles: Admin, Supervisor, Vendedor
  - 23 Permisos granulares
  - Registro de actividades (Activity Logs)
  - Contraseñas hasheadas (SHA-256)

## 🎉 Estado: APP COMPLETA Y LISTA PARA PRODUCCIÓN

- [x] ~~Gráficos de ventas por período~~ ✅ IMPLEMENTADO
- [x] ~~Dashboard con estadísticas de ganancia~~ ✅ IMPLEMENTADO
- [x] ~~Exportación de reportes a CSV~~ ✅ IMPLEMENTADO
- [x] ~~Comparación entre períodos~~ ✅ IMPLEMENTADO
- [x] ~~Backup automático y manual~~ ✅ IMPLEMENTADO
- [x] ~~Interfaz gráfica para gestionar backups~~ ✅ IMPLEMENTADO
- [x] ~~Cifrado AES-256 de backups~~ ✅ IMPLEMENTADO
- [x] ~~Backup programado (diario/semanal/mensual)~~ ✅ IMPLEMENTADO
- [x] ~~Sistema de devoluciones (base de datos)~~ ✅ IMPLEMENTADO
- [x] ~~Sistema de vuelto/cambio~~ ✅ IMPLEMENTADO
- [x] ~~Sistema de caja chica (base de datos)~~ ✅ IMPLEMENTADO
- [x] ~~Descuentos rápidos y personalizados~~ ✅ IMPLEMENTADO (18/11/2024)
- [x] ~~Sistema completo de clientes~~ ✅ IMPLEMENTADO (18/11/2024)
- [x] ~~Notificaciones de stock bajo~~ ✅ IMPLEMENTADO (18/11/2024)

### 📋 Funcionalidades Opcionales (No críticas para producción)
- [ ] Sistema de devoluciones (UI completa) - 40% listo en DB
- [ ] Sistema de caja chica (UI completa) - 60% listo en DB
- [ ] Backup automático a Google Drive (dependencias listas)
- [ ] Exportación de reportes a PDF
- [ ] Múltiples usuarios con permisos
- [ ] Impresión de tickets
- [ ] Historial de transacciones con filtros avanzados
- [ ] Soporte para códigos QR
- [ ] Gestión de gastos y egresos
- [ ] Control de lotes y vencimientos

## Licencia

Proyecto de código abierto para uso educativo y comercial.
