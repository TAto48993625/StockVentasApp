# 🔍 DIAGNÓSTICO DE LOGIN - STOCKVENTAS APP

## Problema Reportado
Usuario reporta problemas con el inicio de sesión.

## Credenciales por Defecto
- **Usuario**: `admin`
- **Contraseña**: `admin123`

## Solución Implementada

Se ha agregado una herramienta de diagnóstico para identificar el problema exacto.

### Cómo Usar el Diagnóstico

1. **Abrir la App StockVentas**
2. **En la pantalla de Login**, hacer clic en el botón **"🔍 Diagnóstico"** (abajo)
3. **Leer el reporte** que aparece en pantalla negra

### Qué Verifica el Diagnóstico

El diagnóstico ejecuta las siguientes pruebas:

#### 1. Test de Hash
- Verifica que el algoritmo SHA-256 esté funcionando correctamente
- Compara el hash generado con el hash esperado
- Si no coinciden, hay un problema con el algoritmo

#### 2. Usuarios en BD
- Lista todos los usuarios en la base de datos
- Muestra información completa de cada usuario:
  - ID
  - Username
  - FullName
  - Password Hash (hasheado)
  - Role
  - Active status
  - Email

#### 3. Test de Login
- Intenta hacer login con `admin/admin123`
- Muestra si el login es exitoso o fallido
- Si falla, intenta encontrar el problema:
  - ¿El usuario existe?
  - ¿El hash de la contraseña coincide?

#### 4. Estadísticas
- Cuenta cuántos usuarios activos hay en el sistema

## Posibles Problemas y Soluciones

### Problema 1: No hay usuarios en la base de datos
**Síntoma**: El diagnóstico muestra "Total usuarios: 0"

**Solución**: 
```bash
# Opción 1: Desinstalar y reinstalar la app
adb uninstall com.stockventas
cd /home/franco-marin/Documentos/StockVentasApp
adb install app/build/outputs/apk/debug/app-debug.apk

# Opción 2: Limpiar datos de la app
adb shell pm clear com.stockventas
```

### Problema 2: El usuario existe pero el hash no coincide
**Síntoma**: El diagnóstico muestra que el usuario existe pero "Hash en BD" ≠ "Hash probado"

**Solución**: El usuario fue creado con una contraseña diferente. Necesitas:
1. Verificar qué contraseña se usó al crear el usuario
2. O borrar la base de datos y empezar de nuevo

### Problema 3: Usuario existe con hash correcto pero login falla
**Síntoma**: Todo parece correcto pero el login falla

**Causa probable**: El usuario está inactivo (`isActive = false`)

**Solución**: 
```kotlin
// Activar usuario manualmente desde código o base de datos
database.userDao().setUserActive(userId, true)
```

### Problema 4: Espacios en blanco
**Síntoma**: El hash coincide pero login falla

**Causa**: Espacios al principio o final del username

**Solución**: La app ya hace `trim()` al username, pero verifica que no haya espacios en la BD.

## Scripts Útiles

### Ver logs en tiempo real
```bash
adb logcat | grep -i "stockventas\|login\|auth"
```

### Limpiar base de datos
```bash
adb shell pm clear com.stockventas
```

### Verificar hash manualmente
```bash
echo -n "admin123" | sha256sum
# Resultado esperado: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
```

### Acceder a base de datos SQLite
```bash
# Copiar base de datos del dispositivo
adb pull /data/data/com.stockventas/databases/stock_ventas_database .

# Ver contenido de la tabla users
sqlite3 stock_ventas_database "SELECT * FROM users;"
```

## Código de Hash Implementado

```kotlin
fun hashPasswordSimple(password: String): String {
    val bytes = password.toByteArray()
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(bytes)
    return digest.fold("") { str, it -> str + "%02x".format(it) }
}
```

## Query de Login

```kotlin
@Query("SELECT * FROM users WHERE username = :username AND password = :password AND isActive = 1 LIMIT 1")
suspend fun login(username: String, password: String): User?
```

**Importante**: El query busca:
1. Username exacto (case-sensitive)
2. Password (hash) exacto
3. Usuario activo (`isActive = 1`)

## Testing Manual

Para crear un usuario de prueba manualmente:

```kotlin
val testUser = User(
    username = "test",
    password = PasswordHelper.hashPasswordSimple("test123"),
    fullName = "Usuario de Prueba",
    role = UserRole.VENDEDOR,
    isActive = true
)
database.userDao().insertUser(testUser)
```

## Archivos Modificados

1. ✅ `LoginActivity.kt` - Agregado botón de diagnóstico
2. ✅ `DiagnosticActivity.kt` - Nueva actividad de diagnóstico
3. ✅ `activity_login.xml` - Agregado botón de diagnóstico
4. ✅ `activity_diagnostic.xml` - Nuevo layout para diagnóstico
5. ✅ `AndroidManifest.xml` - Registrada DiagnosticActivity

## Próximos Pasos

1. **Ejecutar el diagnóstico** en la app
2. **Tomar captura** de la pantalla con el reporte
3. **Enviar el reporte** para análisis
4. **Aplicar la solución** según el problema identificado

---

**Compilado**: 2025-11-21
**App Version**: StockVentas v1.0 - Multi-Usuario
**Build Type**: Debug
