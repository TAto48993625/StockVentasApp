# Migración a Base de Datos 100% Local (Room SQLite)

## ¿Por qué migrar a solo local?

### Problemas con Firebase:
- ❌ Problemas de sincronización constantes
- ❌ Stock mínimo no funciona correctamente
- ❌ Requiere conexión a internet
- ❌ Lentitud en operaciones
- ❌ Costos potenciales

### Ventajas de solo Room (SQLite local):
- ✅ **Funciona 100% offline**
- ✅ **Más rápido** (sin latencia de red)
- ✅ **Sin problemas de sincronización**
- ✅ **Gratuito totalmente**
- ✅ **Stock mínimo funcionará perfectamente**
- ✅ **Datos seguros en el dispositivo**

## Pasos para migrar

### 1. Desactivar Firebase (RECOMENDADO)

La app ya tiene Room completamente implementado. Solo necesitamos desactivar Firebase.

**Ejecutar:**
```bash
chmod +x desactivar-firebase.sh
./desactivar-firebase.sh
```

### 2. Backup de datos actuales

Antes de desactivar Firebase, exporta tus datos:

```bash
# La app tiene exportación a PDF/Excel implementada
# Desde la app: Configuración → Backup → Exportar Datos
```

### 3. Reinstalar la app

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Estructura de Base de Datos Local (Room)

### Tablas implementadas:

1. **products** - Productos del inventario
   - ID, nombre, descripción, precio, stock, stock mínimo
   - Código de barras
   - Categoría, proveedor
   - Costo, porcentaje de ganancia

2. **sales** - Ventas individuales
   - Producto, cantidad, precio, costo
   - Ganancia calculada
   - Método de pago

3. **transactions** - Transacciones completas
   - Total, costo, ganancia
   - Método de pago (Efectivo/Tarjeta/Transferencia)
   - Cliente, descuentos
   - Monto pagado, vuelto

4. **categories** - Categorías de productos
   - Bebidas, Limpieza, Lácteos, Snacks, etc.

5. **suppliers** - Proveedores
   - Datos de contacto
   - Historial de compras

6. **customers** - Clientes
   - Datos de contacto
   - Historial de compras

7. **cash_registers** - Caja
   - Apertura/cierre de caja
   - Totales por método de pago
   - Diferencias

8. **cash_movements** - Movimientos de caja
   - Ingresos/Egresos
   - Categorías
   - Recibos

9. **users** - Usuarios del sistema
   - Roles (Admin/Cajero/Vendedor)
   - Permisos

10. **activity_logs** - Registro de actividades
    - Auditoría de acciones

11. **returns** - Devoluciones
    - Producto, cantidad, monto
    - Razón

12. **purchase_orders** - Órdenes de compra
    - Proveedor, productos
    - Estado (Pendiente/Recibida)

## Funcionalidades que seguirán funcionando

✅ **TODAS las funcionalidades principales:**

1. **Gestión de Productos**
   - Agregar/Editar/Eliminar
   - Stock mínimo (FUNCIONARÁ CORRECTAMENTE)
   - Categorías
   - Códigos de barras

2. **Punto de Venta (POS)**
   - Ventas rápidas
   - Múltiples métodos de pago
   - Descuentos
   - Vuelto automático

3. **Caja**
   - Apertura/Cierre
   - Movimientos (Ingresos/Egresos)
   - Reportes de cierre

4. **Reportes y Analytics**
   - Ventas por período
   - Productos más vendidos
   - Ganancias
   - Gráficos

5. **Gestión de Usuarios**
   - Múltiples usuarios
   - Roles y permisos
   - Log de actividades

6. **Backup**
   - Exportación a PDF
   - Backup automático local
   - Backup a Google Drive (opcional)

## ¿Qué se pierde al desactivar Firebase?

❌ **Sincronización entre dispositivos**
- Solución: Usar backup/restauración manual
- O implementar exportar/importar base de datos

❌ **Acceso desde múltiples dispositivos simultáneamente**
- Solución: Usar un solo dispositivo principal
- O exportar datos para transferir

## Alternativa: Mantener Firebase solo para backup

Si quieres mantener Firebase SOLO para backup (sin sincronización automática):

```kotlin
// Desactivar sync automático pero mantener backup manual
// Esto se puede configurar desde la app
```

## Recomendación Final

**Para un negocio pequeño/mediano:**
- ✅ **Usar SOLO Room (local)** es la mejor opción
- Es más confiable y rápido
- No depende de internet
- Sin costos

**Si necesitas múltiples dispositivos:**
- Opción 1: Usar un dispositivo principal + backup periódico
- Opción 2: Exportar/Importar base de datos entre dispositivos
- Opción 3: Implementar servidor local propio (más complejo)

## Soporte y Ayuda

Después de migrar, la app funcionará de manera:
- Más rápida
- Más confiable
- Sin problemas de sincronización
- Stock mínimo funcionará perfectamente

## Próximos pasos

1. ✅ Ejecutar `./desactivar-firebase.sh`
2. ✅ Compilar e instalar app
3. ✅ Probar funcionalidades
4. ✅ Configurar backup automático local

---
**Fecha:** 2025-11-29
**Versión App:** 1.0
**Base de Datos:** Room SQLite v13
