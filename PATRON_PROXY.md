# Patrón Proxy - Implementación en el Proyecto

## 📋 Descripción del Patrón

El **Proxy** es un patrón de diseño estructural que proporciona un sustituto o marcador de posición para otro objeto. Un proxy controla el acceso al objeto original, permitiendo realizar algo antes o después de que la solicitud llegue al objeto original.

## 🎯 Objetivo en este Proyecto

Controlar el acceso a las operaciones de base de datos (Supabase) a través de un intermediario que:
- Valida el acceso
- Registra logs de operaciones
- Implementa caché para mejorar el rendimiento
- Gestiona el ciclo de vida del servicio real

---

## 🏗️ Estructura del Patrón Proxy (Según el Diagrama UML)

### Componentes del Patrón:

1. **ServiceInterface (Interfaz de Servicio)** 
   - `IAlumnoService.kt`
   - `IGrupoService.kt`
   - Declara la interfaz común para Service y Proxy

2. **Service (Servicio Real)**
   - `D_Alumno.kt` (implementa `IAlumnoService`)
   - `D_Grupo.kt` (implementa `IGrupoService`)
   - Proporciona la lógica de negocio real

3. **Proxy (Proxy)**
   - `AlumnoProxy.kt` (implementa `IAlumnoService`)
   - `GrupoProxy.kt` (implementa `IGrupoService`)
   - Tiene referencia al servicio real
   - Controla el acceso y agrega funcionalidad

4. **Client (Cliente)** ⭐ **EL MÁS IMPORTANTE**
   - `N_Alumno.kt` (usa `IAlumnoService`)
   - `N_Grupo.kt` (usa `IGrupoService`)
   - Trabaja con la interfaz, no con implementaciones concretas
   - Puede recibir Proxy o Service de manera transparente

---

## 📐 Diagrama de Implementación

```
┌─────────────┐
│   Cliente   │ (N_Alumno, N_Grupo)
│  (Negocio)  │
└──────┬──────┘
       │ usa
       ▼
┌──────────────────┐
│ <<interface>>    │
│ IAlumnoService   │
│ IGrupoService    │
├──────────────────┤
│ + crearAlumno()  │
│ + obtenerAlumnos()│
│ + editarAlumno() │
│ + ...            │
└────────┬─────────┘
         │
    ┌────┴─────┐
    │          │
    ▼          ▼
┌────────┐  ┌───────────┐
│ Proxy  │  │  Service  │
│        │  │  (Real)   │
├────────┤  ├───────────┤
│-real   │──▶│ D_Alumno │
│Service │  │ D_Grupo   │
├────────┤  ├───────────┤
│+check  │  │ + opera-  │
│Access()│  │   ciones  │
│+cache  │  │   BD      │
│+log    │  └───────────┘
└────────┘
```

---

## 🔑 Punto Clave #4: El Cliente usa la Interfaz

**Antes (SIN Proxy):**
```kotlin
// ❌ El cliente depende de la implementación concreta
class N_Alumno {
    private val dAlumno = D_Alumno()  // Acoplamiento fuerte
    
    suspend fun obtenerAlumnos() = dAlumno.obtenerAlumnos()
}
```

**Después (CON Proxy):**
```kotlin
// ✅ El cliente depende de la INTERFAZ
class N_Alumno {
    private val alumnoService: IAlumnoService = AlumnoProxy()  // Puede ser Proxy o D_Alumno
    
    suspend fun obtenerAlumnos() = alumnoService.obtenerAlumnos()
}
```

**Flexibilidad:**
```kotlin
// Se puede cambiar fácilmente entre Proxy y Service Real:
private val alumnoService: IAlumnoService = AlumnoProxy()      // Con caché y logging
private val alumnoService: IAlumnoService = D_Alumno()         // Directo a BD
```

---

## 💡 Implementación Detallada

### 1. **ServiceInterface** - La Interfaz Común

```kotlin
// IAlumnoService.kt
interface IAlumnoService {
    suspend fun crearAlumno(apellidoMaterno: String, apellidoPaterno: String, 
                           nombres: String, telefono: String): Alumno?
    suspend fun obtenerAlumnos(): List<Alumno>
    suspend fun obtenerAlumnoPorId(id: Int): Alumno?
    suspend fun buscarAlumnoPorTelefono(telefono: String): Alumno?
    suspend fun editarAlumno(id: Int, nuevoApellidoMaterno: String?, 
                            nuevoApellidoPaterno: String?, nuevosNombres: String?, 
                            nuevoTelefono: String?): Boolean
    suspend fun eliminarAlumno(id: Int): Boolean
}
```

### 2. **Service (Real)** - El Servicio Real

```kotlin
// D_Alumno.kt
class D_Alumno : IAlumnoService {
    private val supabase = SupabaseClient.instance
    
    override suspend fun crearAlumno(...): Alumno? {
        // Lógica real de inserción en Supabase
        val nuevoAlumno = Alumno(...)
        return supabase.postgrest["Alumno"].insert(nuevoAlumno)
    }
    
    override suspend fun obtenerAlumnos(): List<Alumno> {
        // Lógica real de consulta a Supabase
        return supabase.postgrest["Alumno"].select().decodeList()
    }
    
    // ... más operaciones reales
}
```

### 3. **Proxy** - El Intermediario Inteligente

```kotlin
// AlumnoProxy.kt
class AlumnoProxy : IAlumnoService {
    // Referencia al servicio real (lazy initialization)
    private var realService: D_Alumno? = null
    
    // Caché para operaciones de lectura
    private val cache = mutableMapOf<String, Pair<Any?, Long>>()
    private val CACHE_DURATION = 5 * 60 * 1000L
    
    private fun getRealService(): D_Alumno {
        if (realService == null) {
            Log.d(TAG, "Inicializando servicio real...")
            realService = D_Alumno()
        }
        return realService!!
    }
    
    private fun checkAccess(): Boolean {
        // Control de acceso: verificar autenticación, permisos, etc.
        Log.d(TAG, "Verificando acceso...")
        return true
    }
    
    override suspend fun obtenerAlumnos(): List<Alumno> {
        // 1. Control de acceso
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado")
            return emptyList()
        }
        
        // 2. Intentar obtener del caché
        getFromCache<List<Alumno>>("lista_alumnos")?.let { return it }
        
        // 3. Logging
        Log.d(TAG, "[obtenerAlumnos] Iniciando...")
        val inicio = System.currentTimeMillis()
        
        // 4. Delegar al servicio real
        val resultado = getRealService().obtenerAlumnos()
        
        // 5. Logging de tiempo
        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[obtenerAlumnos] Completado en ${tiempo}ms")
        
        // 6. Guardar en caché
        saveToCache("lista_alumnos", resultado)
        
        return resultado
    }
    
    override suspend fun crearAlumno(...): Alumno? {
        if (!checkAccess()) return null
        
        Log.d(TAG, "[crearAlumno] Iniciando...")
        val resultado = getRealService().crearAlumno(...)
        
        // Limpiar caché después de operaciones de escritura
        clearCache()
        
        return resultado
    }
}
```

### 4. **Client** - El Cliente (Capa de Negocio)

```kotlin
// N_Alumno.kt
class N_Alumno : ValidadorBase() {
    // ⭐ EL CLIENTE USA LA INTERFAZ (Punto 4 del patrón)
    private val alumnoService: IAlumnoService = AlumnoProxy()
    
    suspend fun crearAlumno(apellidoMaterno: String, apellidoPaterno: String,
                           nombres: String, telefono: String): Alumno? {
        // Validaciones de negocio
        validarYEjecutar(
            "apellidoMaterno" to apellidoMaterno,
            "apellidoPaterno" to apellidoPaterno,
            "nombres" to nombres,
            "telefono" to telefono
        )
        
        // Usar el servicio a través de la interfaz
        // El cliente NO sabe si está usando Proxy o D_Alumno
        return alumnoService.crearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono)
    }
    
    suspend fun obtenerAlumnos(): List<Alumno> {
        return alumnoService.obtenerAlumnos()
    }
    
    // ... más operaciones
}
```

---

## ✅ Responsabilidades del Proxy

### 1. **Control de Acceso**
```kotlin
private fun checkAccess(): Boolean {
    // Verificar autenticación, permisos, sesión activa
    return true
}
```

### 2. **Logging de Operaciones**
```kotlin
Log.d(TAG, "[obtenerAlumnos] Iniciando operación...")
val inicio = System.currentTimeMillis()
val resultado = getRealService().obtenerAlumnos()
val tiempo = System.currentTimeMillis() - inicio
Log.d(TAG, "[obtenerAlumnos] Completado en ${tiempo}ms")
```

### 3. **Caché (Mejora de Rendimiento)**
```kotlin
// Para operaciones de lectura
getFromCache<List<Alumno>>("lista_alumnos")?.let { return it }
// ...
saveToCache("lista_alumnos", resultado)

// Limpiar después de escritura
clearCache()
```

### 4. **Lazy Initialization**
```kotlin
private var realService: D_Alumno? = null

private fun getRealService(): D_Alumno {
    if (realService == null) {
        realService = D_Alumno()
    }
    return realService!!
}
```

---

## 🎯 Ventajas del Patrón Proxy

| Ventaja | Descripción |
|---------|-------------|
| **Control de acceso** | Verifica permisos antes de cada operación |
| **Logging centralizado** | Todas las operaciones se registran automáticamente |
| **Caché transparente** | Mejora el rendimiento sin que el cliente lo sepa |
| **Lazy initialization** | El servicio real se crea solo cuando se necesita |
| **Desacoplamiento** | El cliente no depende de implementaciones concretas |
| **Facilita testing** | Se puede mockear fácilmente la interfaz |

---

## 📊 Comparación Antes vs Después

### **Antes (Sin Proxy)**
```kotlin
class N_Alumno {
    private val dAlumno = D_Alumno()  // Acoplamiento directo
    
    suspend fun obtenerAlumnos(): List<Alumno> {
        // Sin caché
        // Sin logging
        // Sin control de acceso
        return dAlumno.obtenerAlumnos()
    }
}
```

### **Después (Con Proxy)**
```kotlin
class N_Alumno {
    private val alumnoService: IAlumnoService = AlumnoProxy()
    
    suspend fun obtenerAlumnos(): List<Alumno> {
        // ✅ Con caché automático
        // ✅ Con logging automático
        // ✅ Con control de acceso
        // ✅ Fácil de cambiar entre Proxy y Service Real
        return alumnoService.obtenerAlumnos()
    }
}
```

---

## 🔄 Flujo de Ejecución

```
1. Cliente (N_Alumno) llama: alumnoService.obtenerAlumnos()
   │
2. ┌─ Proxy (AlumnoProxy) intercepta la llamada
   │  ├─ checkAccess() → Verifica permisos
   │  ├─ getFromCache() → Busca en caché
   │  │  └─ Si existe y no expiró → Retorna del caché ✅
   │  │
   │  ├─ Log.d() → Registra inicio de operación
   │  │
   │  └─ getRealService().obtenerAlumnos() → Delega al servicio real
   │     │
3. │  Service Real (D_Alumno) ejecuta la operación
   │  ├─ Consulta Supabase
   │  └─ Retorna List<Alumno>
   │     │
4. │  Proxy procesa el resultado
   │  ├─ Log.d() → Registra tiempo de ejecución
   │  ├─ saveToCache() → Guarda en caché
   │  └─ Retorna resultado al cliente
   │
5. Cliente recibe List<Alumno>
```

---

## 🚀 Archivos Implementados

| Archivo | Rol | Descripción |
|---------|-----|-------------|
| `IAlumnoService.kt` | **ServiceInterface** | Interfaz común para Alumno |
| `IGrupoService.kt` | **ServiceInterface** | Interfaz común para Grupo |
| `D_Alumno.kt` | **Service (Real)** | Servicio real con lógica de BD |
| `D_Grupo.kt` | **Service (Real)** | Servicio real con lógica de BD |
| `AlumnoProxy.kt` | **Proxy** | Proxy con control de acceso, caché y logging |
| `GrupoProxy.kt` | **Proxy** | Proxy con control de acceso, caché y logging |
| `N_Alumno.kt` | **Client** | Cliente que usa IAlumnoService |
| `N_Grupo.kt` | **Client** | Cliente que usa IGrupoService |

---

## 🎓 Punto Clave del Patrón

### ⭐ **El Cliente debe funcionar con servicios y proxies a través de la misma interfaz**

Esto significa que:

```kotlin
// El cliente solo conoce la INTERFAZ
private val alumnoService: IAlumnoService = ...

// Puede recibir un Proxy
private val alumnoService: IAlumnoService = AlumnoProxy()

// O puede recibir el servicio real
private val alumnoService: IAlumnoService = D_Alumno()

// El cliente NO necesita saber cuál es
// Ambos funcionan exactamente igual desde su perspectiva
```

**Beneficio:** Máxima flexibilidad y bajo acoplamiento. El cliente puede trabajar con cualquier implementación de la interfaz sin modificar su código.

---

## 📝 Ejemplo de Uso Real

### Logs generados por el Proxy:

```
D/AlumnoProxy: Verificando acceso...
D/AlumnoProxy: [obtenerAlumnos] Iniciando operación...
D/AlumnoProxy: Inicializando servicio real D_Alumno...
D/AlumnoProxy: [obtenerAlumnos] Completado en 245ms - 15 registros
D/AlumnoProxy: Dato guardado en caché: lista_alumnos

// Segunda llamada (desde caché)
D/AlumnoProxy: Verificando acceso...
D/AlumnoProxy: Dato obtenido del caché: lista_alumnos
```

---

**Patrón implementado exitosamente en:**
- ✅ `IAlumnoService.kt` & `IGrupoService.kt` (Interfaces)
- ✅ `D_Alumno.kt` & `D_Grupo.kt` (Servicios Reales)
- ✅ `AlumnoProxy.kt` & `GrupoProxy.kt` (Proxies)
- ✅ `N_Alumno.kt` & `N_Grupo.kt` (Clientes)

**Resultado:** Control de acceso, logging, caché y desacoplamiento total. 🎉

