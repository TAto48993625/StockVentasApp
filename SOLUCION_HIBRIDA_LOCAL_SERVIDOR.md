# Solución Híbrida: Base de Datos Local + Servidor Propio

## ✅ La Mejor Solución para Tu Caso

### Concepto
- **Base de datos local (Room SQLite)** como fuente principal
- **Servidor propio** para sincronización opcional entre dispositivos
- **Control total** sobre tus datos
- **Sin costos** de Firebase
- **Funciona offline** y sincroniza cuando hay conexión

## Arquitectura Propuesta

```
┌─────────────────┐         ┌─────────────────┐         ┌─────────────────┐
│  Dispositivo 1  │         │     Servidor    │         │  Dispositivo 2  │
│                 │         │     Propio      │         │                 │
│  Room SQLite    │◄────────┤   PostgreSQL/   ├────────►│  Room SQLite    │
│   (Principal)   │  Sync   │     MySQL       │  Sync   │   (Principal)   │
│                 │         │   (Respaldo)    │         │                 │
└─────────────────┘         └─────────────────┘         └─────────────────┘
        │                            │                           │
        │                            │                           │
        └────────────────────────────┴───────────────────────────┘
                    Funciona offline individualmente
                    Sincroniza cuando hay conexión
```

## Ventajas vs Firebase

### Firebase (Problemas actuales)
- ❌ Sincronización obligatoria y problemática
- ❌ Dependencia de internet constante
- ❌ Costos potenciales al crecer
- ❌ Menos control sobre los datos
- ❌ Latencia variable

### Solución Híbrida (Local + Servidor Propio)
- ✅ **Funciona offline completamente**
- ✅ **Sincronización opcional** cuando quieras
- ✅ **100% gratis** (solo hosting)
- ✅ **Control total** de tus datos
- ✅ **Más rápido** (local primero)
- ✅ **Escalable** según necesites
- ✅ **Stock mínimo funcionará perfecto**

## Opciones de Implementación

### Opción 1: Servidor Simple con VPS (RECOMENDADO)

**Costo:** $5-10 USD/mes (VPS básico)

**Stack tecnológico:**
```
- Backend: Node.js + Express (o Python + Flask)
- Base de datos: PostgreSQL o MySQL
- API REST simple
- Autenticación: JWT
```

**Proveedor recomendado:**
- DigitalOcean Droplet ($6/mes)
- Linode ($5/mes)
- Vultr ($5/mes)
- Contabo (desde €4/mes - muy económico)

### Opción 2: Servidor en Casa (GRATIS pero requiere configuración)

**Costo:** $0 (usa tu computadora o Raspberry Pi)

**Requisitos:**
- Computadora/Raspberry Pi siempre encendida
- IP pública o servicio No-IP/DuckDNS
- Router con port forwarding

**Ventajas:**
- Totalmente gratis
- Control absoluto
- Datos en tu casa

**Desventajas:**
- Requiere configuración de red
- Depende de tu internet
- Mantenimiento manual

### Opción 3: Servidor Local en la Tienda (IDEAL PARA NEGOCIOS)

**Costo:** $0 a $50 (Raspberry Pi)

**Concepto:**
- Servidor en la misma red local de la tienda
- Múltiples dispositivos (tablets/celulares) sincronizando localmente
- Muy rápido (red local)
- Backup opcional a la nube

```
┌─────────────────────────────────────┐
│        Red Local de la Tienda       │
│                                     │
│  ┌──────────┐    ┌──────────────┐  │
│  │ Tablet 1 │────┤   Raspberry  │  │
│  └──────────┘    │   Pi Server  │  │
│                  │  (PostgreSQL)│  │
│  ┌──────────┐    └──────────────┘  │
│  │ Tablet 2 │────┘        │         │
│  └──────────┘             │         │
│                           │         │
│  ┌──────────┐             │         │
│  │ Celular  │─────────────┘         │
│  └──────────┘                       │
└─────────────────────────────────────┘
              │
              │ (Backup opcional)
              ▼
        ┌──────────┐
        │  Drive/  │
        │Dropbox   │
        └──────────┘
```

## Implementación Paso a Paso

### FASE 1: Preparar App para Modo Híbrido (1-2 días)

#### 1.1 Arquitectura de Datos
```kotlin
// Capa de abstracción para datos
interface DataRepository {
    suspend fun getProducts(): List<Product>
    suspend fun saveProduct(product: Product)
    suspend fun syncToServer()
}

// Implementación local (siempre funciona)
class LocalDataRepository(private val dao: ProductDao) : DataRepository {
    override suspend fun getProducts() = dao.getAllProducts()
    override suspend fun saveProduct(product: Product) = dao.insert(product)
    override suspend fun syncToServer() {
        // Solo si hay servidor configurado
    }
}
```

#### 1.2 Sistema de Sincronización Inteligente
```kotlin
class SyncManager {
    private var serverUrl: String? = null // null = solo local
    
    // Sincronización en segundo plano
    suspend fun sync() {
        if (serverUrl == null) return // No hace nada si no hay servidor
        
        // Obtener cambios locales pendientes
        val localChanges = getLocalChanges()
        
        // Enviar al servidor
        try {
            serverApi.sync(localChanges)
        } catch (e: Exception) {
            // Guarda para reintentar después
            saveForRetry(localChanges)
        }
    }
}
```

### FASE 2: Configurar Servidor Backend (3-4 horas)

#### 2.1 Backend Simple con Node.js + Express

**Instalar en VPS o computadora:**
```bash
# Instalar Node.js
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt-get install -y nodejs

# Crear proyecto
mkdir stockventas-server
cd stockventas-server
npm init -y

# Instalar dependencias
npm install express pg cors jsonwebtoken bcrypt
```

**Código del servidor (server.js):**
```javascript
const express = require('express');
const cors = require('cors');
const jwt = require('jsonwebtoken');

const app = express();
app.use(cors());
app.use(express.json());

// API simple para sincronización
app.post('/api/sync', async (req, res) => {
    const { products, sales, timestamp } = req.body;
    
    try {
        // Guardar en base de datos
        await db.saveProducts(products);
        await db.saveSales(sales);
        
        // Devolver cambios del servidor
        const serverChanges = await db.getChangesSince(timestamp);
        
        res.json({
            success: true,
            changes: serverChanges,
            serverTimestamp: Date.now()
        });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

app.listen(3000, () => {
    console.log('Servidor corriendo en puerto 3000');
});
```

#### 2.2 Base de Datos en Servidor

**PostgreSQL (recomendado):**
```sql
-- Crear tablas espejo de la app
CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    barcode VARCHAR(100),
    price DECIMAL(10,2),
    stock INTEGER,
    minimum_stock INTEGER,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    device_id VARCHAR(100), -- Para saber de qué dispositivo viene
    sync_status VARCHAR(20) DEFAULT 'synced'
);

-- Índices para búsqueda rápida
CREATE INDEX idx_barcode ON products(barcode);
CREATE INDEX idx_updated_at ON products(updated_at);
```

### FASE 3: Integración en la App Android (2-3 días)

#### 3.1 Agregar Retrofit para API
```gradle
// En app/build.gradle
dependencies {
    // ... dependencias existentes ...
    
    // Retrofit para comunicación con servidor
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.11.0'
}
```

#### 3.2 Servicio de API
```kotlin
interface ServerApi {
    @POST("api/sync")
    suspend fun syncData(@Body syncRequest: SyncRequest): Response<SyncResponse>
    
    @GET("api/products")
    suspend fun getProducts(): Response<List<Product>>
}

// Configuración
object ApiClient {
    private var serverUrl: String? = null
    
    fun configure(url: String?) {
        serverUrl = url
    }
    
    val api: ServerApi? by lazy {
        serverUrl?.let { url ->
            Retrofit.Builder()
                .baseUrl(url)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ServerApi::class.java)
        }
    }
}
```

#### 3.3 Sincronización Automática (WorkManager)
```kotlin
class SyncWorker(context: Context, params: WorkerParameters) 
    : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        // Solo sincronizar si hay servidor configurado
        val serverUrl = PreferenceManager.getServerUrl() ?: return Result.success()
        
        return try {
            // Sincronizar cambios
            syncManager.syncAll()
            Result.success()
        } catch (e: Exception) {
            // Reintentar después
            Result.retry()
        }
    }
}

// Programar sincronización periódica (cada 15 minutos)
val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
    .setConstraints(
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    )
    .build()

WorkManager.getInstance(context).enqueueUniquePeriodicWork(
    "sync_work",
    ExistingPeriodicWorkPolicy.KEEP,
    syncRequest
)
```

## Estrategia de Sincronización

### Modo Optimista (Recomendado)
```kotlin
// 1. Guardar local primero (instantáneo)
dao.insert(product)

// 2. Sincronizar al servidor en segundo plano
lifecycleScope.launch {
    try {
        api?.syncProduct(product)
    } catch (e: Exception) {
        // Marcar para reintentar después
        markForRetry(product)
    }
}
```

### Resolución de Conflictos
```kotlin
data class SyncItem<T>(
    val data: T,
    val timestamp: Long,
    val deviceId: String,
    val version: Int
)

fun resolveConflict(local: SyncItem<Product>, server: SyncItem<Product>): Product {
    // Estrategia: último cambio gana
    return if (local.timestamp > server.timestamp) {
        local.data
    } else {
        server.data
    }
}
```

## Costos Comparativos

### Firebase (Plan Blaze - pago por uso)
- Reads: $0.06 por 100K lecturas
- Writes: $0.18 por 100K escrituras
- Storage: $0.18/GB
- **Costo estimado:** $10-50/mes (variable)

### Servidor Propio VPS
- VPS Básico: $5-10/mes (fijo)
- 1GB RAM, 25GB SSD
- Tráfico ilimitado
- **Costo fijo:** $5-10/mes

### Servidor Local/Raspberry Pi
- Hardware: $0-50 (una vez)
- Electricidad: ~$2/mes
- Internet: Ya lo tienes
- **Costo:** ~$2/mes

## Plan de Implementación Recomendado

### Semana 1: Preparación
1. ✅ Desactivar Firebase (usar script ya creado)
2. ✅ Asegurar que todo funciona solo con Room
3. ✅ Implementar capa de abstracción de datos

### Semana 2: Backend Básico
1. Configurar VPS o servidor local
2. Instalar Node.js + PostgreSQL
3. Crear API REST básica
4. Probar endpoints

### Semana 3: Integración App
1. Agregar Retrofit
2. Implementar sincronización manual
3. Probar con datos reales
4. Implementar resolución de conflictos

### Semana 4: Automatización
1. WorkManager para sync automático
2. Configuración desde la app
3. Monitoreo y logs
4. Backup automático

## Configuración en la App

### Pantalla de Configuración
```kotlin
// Permitir configurar servidor opcional
class SettingsActivity : AppCompatActivity() {
    private fun setupServerConfig() {
        binding.switchEnableServer.setOnCheckedChangeListener { _, isEnabled ->
            if (isEnabled) {
                // Mostrar configuración de servidor
                binding.layoutServerConfig.visibility = View.VISIBLE
            } else {
                // Solo modo local
                binding.layoutServerConfig.visibility = View.GONE
                disableSync()
            }
        }
        
        binding.btnTestConnection.setOnClickListener {
            testServerConnection(binding.etServerUrl.text.toString())
        }
    }
}
```

## Monitoreo y Logs

```kotlin
class SyncLogger {
    fun log(event: String, details: String) {
        val log = SyncLog(
            event = event,
            details = details,
            timestamp = System.currentTimeMillis(),
            status = "success"
        )
        dao.insertLog(log)
    }
}

// Ver logs desde la app
// Configuración → Sincronización → Ver Historial
```

## Seguridad

### 1. Autenticación JWT
```kotlin
// Generar token al login
@POST("api/login")
suspend fun login(@Body credentials: Credentials): Response<AuthToken>

// Usar en requests
@Headers("Authorization: Bearer {token}")
```

### 2. HTTPS Obligatorio
```bash
# Usar Let's Encrypt (gratis)
sudo certbot --nginx -d tudominio.com
```

### 3. Rate Limiting
```javascript
// En el servidor
const rateLimit = require('express-rate-limit');

const limiter = rateLimit({
    windowMs: 15 * 60 * 1000, // 15 minutos
    max: 100 // 100 requests por IP
});

app.use('/api/', limiter);
```

## Próximos Pasos - ¿Qué te gustaría hacer?

### Opción A: Implementación Completa (Recomendado)
1. Primero desactivar Firebase
2. Configurar servidor (te ayudo paso a paso)
3. Integrar en la app
4. Testing completo

### Opción B: Solo Local por Ahora
1. Desactivar Firebase
2. Usar solo Room
3. Después agregar servidor cuando necesites

### Opción C: Prototipo Rápido
1. Servidor simple en tu PC
2. Prueba de concepto
3. Después migrar a VPS

## Recomendación Personal

**Para tu caso específico:**

1. **Corto plazo (Esta semana):**
   - Desactivar Firebase YA
   - Usar solo Room local
   - Solucionar problemas inmediatos

2. **Mediano plazo (Próximo mes):**
   - Configurar VPS económico ($5/mes)
   - Implementar backend simple
   - Sincronización opcional

3. **Largo plazo:**
   - Expandir funcionalidades del servidor
   - Agregar analytics propios
   - Panel web de administración

¿Quieres que empecemos con alguna opción específica?
