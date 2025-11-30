# 🔐 Reglas de Seguridad Firebase - StockVentasApp

## Firestore Security Rules

Copia estas reglas en Firebase Console → Firestore Database → Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Función para verificar autenticación
    function isSignedIn() {
      return request.auth != null;
    }
    
    // Función para verificar que el usuario accede a sus propios datos
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Regla principal: Cada usuario solo puede acceder a su propia "tienda"
    match /businesses/{userId}/{document=**} {
      // Permitir lectura y escritura solo al dueño de la tienda
      allow read, write: if isSignedIn() && isOwner(userId);
    }
    
    // Opcional: Colección de usuarios (si la usas)
    match /users/{userId} {
      allow read: if isSignedIn();
      allow write: if isSignedIn() && isOwner(userId);
    }
    
    // Denegar todo lo demás por defecto
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

## Cómo Aplicar las Reglas

### Paso 1: Ir a Firebase Console
1. Abre https://console.firebase.google.com
2. Selecciona el proyecto: **stockventasapp-cecf0**

### Paso 2: Navegar a Firestore
1. En el menú lateral, busca **Firestore Database**
2. Haz clic en la pestaña **Rules** (Reglas)

### Paso 3: Copiar y Pegar
1. Selecciona todo el texto actual
2. Reemplázalo con las reglas de arriba
3. Haz clic en **Publicar** (Publish)

### Paso 4: Verificar
Deberías ver algo como:
```
✅ Reglas publicadas correctamente
📅 Última actualización: [fecha actual]
```

## 🎯 Qué Hacen Estas Reglas

### ✅ Permiten:
- Usuarios autenticados leer/escribir **solo sus propios datos**
- Cada usuario tiene su "tienda" separada: `businesses/{userId}/`
- Acceso completo a productos, ventas, transacciones, clientes propios

### ❌ Bloquean:
- Acceso sin autenticación
- Usuarios leyendo/modificando datos de otros usuarios
- Acceso a colecciones no especificadas

## 📊 Estructura de Datos Protegida

```
firestore/
  businesses/
    ├── [user-id-1]/              ← Solo accesible por user-id-1
    │   ├── products/
    │   ├── sales/
    │   ├── transactions/
    │   └── customers/
    │
    └── [user-id-2]/              ← Solo accesible por user-id-2
        ├── products/
        ├── sales/
        ├── transactions/
        └── customers/
```

## 🧪 Probar las Reglas

En Firebase Console → Firestore → Rules → **Simulador de Reglas**:

### Test 1: Usuario Autenticado Accede a Sus Datos ✅
```
Tipo: get
Ruta: /businesses/abc123/products/1
Autenticado: ✓
UID: abc123
Resultado: ✅ Permitido
```

### Test 2: Usuario Intenta Acceder a Datos de Otro ❌
```
Tipo: get
Ruta: /businesses/xyz789/products/1
Autenticado: ✓
UID: abc123
Resultado: ❌ Denegado
```

### Test 3: Usuario No Autenticado ❌
```
Tipo: get
Ruta: /businesses/abc123/products/1
Autenticado: ✗
Resultado: ❌ Denegado
```

## 🔄 Reglas para Desarrollo (Solo Testing)

**⚠️ NUNCA uses esto en producción:**

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true; // ⚠️ PELIGROSO - Solo para testing
    }
  }
}
```

## 📝 Reglas Avanzadas (Opcional)

Si quieres agregar validación de datos:

```javascript
match /businesses/{userId}/products/{productId} {
  allow read: if isSignedIn() && isOwner(userId);
  
  allow create: if isSignedIn() 
                && isOwner(userId)
                && request.resource.data.name is string
                && request.resource.data.price is number
                && request.resource.data.price > 0
                && request.resource.data.stock is number
                && request.resource.data.stock >= 0;
  
  allow update: if isSignedIn() 
                && isOwner(userId)
                && request.resource.data.keys().hasAll(['name', 'price', 'stock']);
  
  allow delete: if isSignedIn() && isOwner(userId);
}
```

## 🚨 Errores Comunes

### Error: "Missing or insufficient permissions"
**Causa:** Usuario no autenticado o intentando acceder a datos de otro
**Solución:** Verificar que el usuario haya iniciado sesión

### Error: "PERMISSION_DENIED"
**Causa:** Las reglas bloquean la operación
**Solución:** Verificar que las reglas permiten la operación específica

### Error: "Document doesn't exist"
**Causa:** No es un error de permisos, el documento realmente no existe
**Solución:** Verificar la ruta del documento

## 📞 Soporte

Si las reglas no funcionan:
1. Verifica que se publicaron correctamente
2. Revisa los logs de Firebase Console
3. Usa el simulador de reglas para testing
4. Asegúrate de que `request.auth.uid` coincide con `{userId}` en la ruta

---

**Importante:** Estas reglas protegen tus datos y los de tus usuarios. 
¡No las desactives en producción!
