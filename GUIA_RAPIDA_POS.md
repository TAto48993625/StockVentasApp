# 🛒 Guía Rápida - Módulo POS

## 🎯 ¿Qué es el Módulo POS?

El **Punto de Venta (POS)** es una interfaz moderna para realizar ventas con carrito de compras, similar a una caja registradora digital.

## ✨ Características Principales

### 1️⃣ Carrito de Compras
- Agrega múltiples productos antes de cobrar
- Ajusta cantidades con botones + y -
- Elimina productos del carrito
- Ve el total y ganancia en tiempo real

### 2️⃣ Escaneo de Códigos de Barras 📷
- Presiona el botón "📷 Escanear"
- Apunta la cámara al código de barras
- El producto se agrega automáticamente al carrito
- Escanea múltiples productos seguidos

### 3️⃣ Cálculo Automático de Ganancia 💰
La app calcula automáticamente:
- **Subtotal**: Precio × Cantidad
- **Ganancia por producto**: (Precio - Costo) × Cantidad
- **Ganancia Total**: Suma de todas las ganancias

### 4️⃣ Métodos de Pago 💳
- Efectivo 💵
- Tarjeta 💳
- Transferencia 🏦

## 📱 Cómo Usar el POS

### Paso a Paso:

```
1. ABRIR POS
   └─ Desde la pantalla principal, toca "PUNTO DE VENTA (POS)"

2. AGREGAR PRODUCTOS
   ├─ Opción A: Escanear código de barras
   │  └─ Presiona "📷 Escanear" → Apunta al código
   └─ Opción B: Búsqueda manual (próximamente)

3. AJUSTAR CARRITO
   ├─ Aumentar cantidad: Botón "+"
   ├─ Disminuir cantidad: Botón "-"
   └─ Eliminar producto: Botón "🗑️"

4. VERIFICAR TOTALES
   ├─ Items totales
   ├─ Subtotal a cobrar
   └─ Ganancia estimada

5. COBRAR
   └─ Presiona "💰 COBRAR"

6. FINALIZAR VENTA
   ├─ (Opcional) Ingresa nombre del cliente
   ├─ Selecciona método de pago
   │  ├─ 💵 Efectivo (predeterminado)
   │  ├─ 💳 Tarjeta
   │  └─ 🏦 Transferencia
   └─ Presiona "Cobrar"

7. CONFIRMACIÓN ✅
   └─ Ve el resumen con total y ganancia
```

## 🎨 Interfaz del POS

```
┌─────────────────────────────────────┐
│  📷 Escanear    🗑️ Limpiar          │
├─────────────────────────────────────┤
│                                     │
│  [Producto 1]  🛒                   │
│  $10.00 c/u                         │
│  [-] 2 [+]           $20.00         │
│  Ganancia: $6.00           🗑️       │
│                                     │
│  [Producto 2]  🛒                   │
│  $5.00 c/u                          │
│  [-] 1 [+]            $5.00         │
│  Ganancia: $2.00           🗑️       │
│                                     │
├─────────────────────────────────────┤
│  3 items                            │
│  Total: $25.00                      │
│  Ganancia: $8.00                    │
│                                     │
│     [💰 COBRAR]                     │
└─────────────────────────────────────┘
```

## 🔍 Validaciones Automáticas

### ✅ El sistema verifica:

1. **Stock Disponible**
   - No puedes agregar más productos de los que hay en stock
   - Mensaje: "Stock insuficiente"

2. **Carrito No Vacío**
   - No puedes cobrar sin productos
   - El botón "COBRAR" se activa solo con productos

3. **Cantidades Válidas**
   - Mínimo 1 producto
   - Máximo = stock disponible

## 💡 Casos de Uso

### Caso 1: Venta Simple (1 producto)
```
1. Escanear código de barras
2. (Opcional) Ajustar cantidad
3. Presionar "COBRAR"
4. Seleccionar método de pago
5. Confirmar
```

### Caso 2: Venta Múltiple (varios productos)
```
1. Escanear producto 1
2. Escanear producto 2
3. Escanear producto 3
4. Ajustar cantidades si es necesario
5. Verificar total y ganancia
6. Presionar "COBRAR"
7. Seleccionar método de pago
8. Confirmar
```

### Caso 3: Corrección de Carrito
```
1. Agregar varios productos
2. Ver que uno no es correcto
3. Presionar botón 🗑️ en ese producto
4. O ajustar cantidad con - hasta 0
5. Continuar con la venta
```

### Caso 4: Cancelar Venta
```
1. Agregar productos al carrito
2. Decidir cancelar
3. Presionar "🗑️ Limpiar"
4. Confirmar
5. Carrito vacío
```

## 📊 Información Mostrada

### En el Carrito:
- ✅ Nombre del producto
- ✅ Precio unitario
- ✅ Cantidad seleccionada
- ✅ Subtotal por producto
- ✅ Ganancia por producto

### En el Resumen:
- ✅ Total de items
- ✅ Total a cobrar
- ✅ Ganancia total

### Después de Vender:
- ✅ Confirmación de venta exitosa
- ✅ Total cobrado
- ✅ Ganancia obtenida

## ⚡ Atajos y Tips

### Velocidad Máxima:
1. Tener productos con códigos de barras
2. Usar solo el escáner
3. No ajustar cantidades (deja en 1)
4. Cobrar en efectivo (opción predeterminada)

### Para Productos sin Código:
- Usa el modo de ventas simple
- Menú principal → Ventas → +
- Selecciona producto del listado

## 🛡️ Seguridad

### El sistema garantiza:
- ✅ **Transacciones atómicas**: Todo o nada
- ✅ **Validación de stock**: No vende lo que no hay
- ✅ **Registro completo**: Cada venta queda registrada
- ✅ **Actualización automática**: Stock se actualiza al instante
- ✅ **Cálculo preciso**: Ganancia calculada correctamente

## 🔄 Después de una Venta

### El sistema automáticamente:
1. ✅ Guarda la transacción completa
2. ✅ Registra cada producto vendido
3. ✅ Actualiza el stock de cada producto
4. ✅ Calcula y guarda la ganancia
5. ✅ Limpia el carrito
6. ✅ Queda listo para la próxima venta

## 📈 Ver Historial de Ventas

```
Menú Principal → Ventas
```

Verás:
- Lista de todas las ventas
- Producto vendido
- Cantidad
- Total cobrado
- **Ganancia obtenida**
- Método de pago
- Fecha y hora
- Cliente (si se registró)

## 🎓 Preguntas Frecuentes

### ¿Puedo editar una venta después de cobrar?
❌ No. Las ventas son finales para mantener integridad de datos.

### ¿Qué pasa si no hay stock?
⚠️ No puedes agregar el producto al carrito. Mensaje de error.

### ¿Puedo vender sin escanear?
✅ Sí, usa el modo de ventas simple del menú principal.

### ¿Se puede cancelar una venta en proceso?
✅ Sí, presiona "🗑️ Limpiar" o vuelve atrás.

### ¿Dónde veo las ganancias totales?
📊 En la sección "Reportes" del menú principal.

### ¿Qué pasa si el producto no tiene costo configurado?
⚠️ La ganancia será incorrecta. Configura el costo en Productos.

## 🚀 Mejores Prácticas

### ✅ Recomendado:
1. Configurar costo de productos antes de vender
2. Usar códigos de barras siempre que sea posible
3. Registrar nombre del cliente para ventas grandes
4. Verificar el total antes de cobrar
5. Usar el método de pago correcto

### ❌ Evitar:
1. No configurar el costo de productos
2. No validar el carrito antes de cobrar
3. Cerrar la app durante una venta

## 📞 Soporte

Si encuentras algún problema:
1. Verifica que los productos tengan stock
2. Asegúrate de que los productos tengan precio y costo
3. Reinicia la app si es necesario

---

**¡Disfruta tu nuevo sistema POS! 🎉**

Diseñado para hacer tus ventas más rápidas, eficientes y rentables.
