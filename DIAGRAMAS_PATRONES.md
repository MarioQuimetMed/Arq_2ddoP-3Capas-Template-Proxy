# 📐 Diagramas de los Patrones Implementados

## 1️⃣ Template Method - Diagrama de Clases

```
┌─────────────────────────────────────────────┐
│         <<abstract>>                        │
│         ValidadorBase                       │
├─────────────────────────────────────────────┤
│ + validarYEjecutar(datos): Boolean          │◄─── TEMPLATE METHOD
│ - validarDatosBasicos(datos)                │     (no se modifica)
│ # validarReglasDominio(datos)               │◄─── HOOK METHOD
│ # validarReglasDependencias(datos)          │     (abstracto)
│                                             │
│ # validarLongitudTexto(...)                 │◄─── Métodos de
│ # validarIdPositivo(...)                    │     utilidad
│ # validarPatron(...)                        │     compartidos
└─────────────────────────────────────────────┘
                    △
                    │ extends
         ┌──────────┴──────────┐
         │                     │
┌────────┴─────────┐  ┌───────┴──────────┐
│   N_Alumno       │  │   N_Grupo        │
├──────────────────┤  ├──────────────────┤
│ + validarReglas  │  │ + validarReglas  │
│   Dominio()      │  │   Dominio()      │
│                  │  │                  │
│ Reglas de Alumno:│  │ Reglas de Grupo: │
│ - nombres (2-100)│  │ - nombre (2-100) │
│ - telefono       │  │ - idMateria > 0  │
│ - id > 0         │  │ - id > 0         │
└──────────────────┘  └──────────────────┘
```

### Flujo de Ejecución:

```
Cliente llama: n_alumno.crearAlumno("Juan", "987654321")
       ↓
N_Alumno.crearAlumno()
       ↓
validarYEjecutar("nombres" to "Juan", "telefono" to "987654321")
       ↓
┌───────────────────────────────────────────────────┐
│ ValidadorBase.validarYEjecutar()                  │
│ ┌───────────────────────────────────────────────┐ │
│ │ 1. validarDatosBasicos()                      │ │ ← Común
│ │    - Verificar que no sean nulos              │ │
│ │    - Verificar que Strings no estén vacíos    │ │
│ └───────────────────────────────────────────────┘ │
│ ┌───────────────────────────────────────────────┐ │
│ │ 2. validarReglasDominio()                     │ │ ← Específico
│ │    → N_Alumno.validarReglasDominio()          │ │   (polimorfismo)
│ │      - Validar longitud de "nombres"          │ │
│ │      - Validar patrón de "telefono"           │ │
│ └───────────────────────────────────────────────┘ │
│ ┌───────────────────────────────────────────────┐ │
│ │ 3. validarReglasDependencias()                │ │ ← Opcional
│ │    (implementación por defecto vacía)         │ │
│ └───────────────────────────────────────────────┘ │
└───────────────────────────────────────────────────┘
       ↓
Validación exitosa → return true
```

---

## 2️⃣ Proxy - Diagrama de Clases (Según UML Estándar)

```
┌──────────────────────────────────────────────┐
│              <<Cliente>>                     │
│              N_Alumno                        │
│              N_Grupo                         │
├──────────────────────────────────────────────┤
│ - alumnoService: IAlumnoService              │◄─── Usa la INTERFAZ
│                                              │     (no la implementación)
│ + crearAlumno(...)                           │
│ + obtenerAlumnos()                           │
│ + editarAlumno(...)                          │
└────────────────┬─────────────────────────────┘
                 │ usa
                 ▼
┌──────────────────────────────────────────────┐
│         <<interface>>                        │
│         IAlumnoService                       │◄─── ServiceInterface
├──────────────────────────────────────────────┤     (1)
│ + crearAlumno(...): Alumno?                  │
│ + obtenerAlumnos(): List<Alumno>             │
│ + obtenerAlumnoPorId(id): Alumno?            │
│ + buscarAlumnoPorTelefono(tel): Alumno?      │
│ + editarAlumno(...): Boolean                 │
│ + eliminarAlumno(id): Boolean                │
└──────────────────┬───────────────────────────┘
                   △ implements
          ┌────────┴────────┐
          │                 │
┌─────────┴────────┐  ┌────┴──────────────────┐
│  AlumnoProxy     │  │  D_Alumno             │
│  (3)             │  │  (2)                  │
├──────────────────┤  ├───────────────────────┤
│ - realService: ──┼──►│ - supabase           │◄─── Service Real
│   D_Alumno?      │  │                       │     (lógica de BD)
│ - cache: Map     │  │ + crearAlumno()       │
│                  │  │ + obtenerAlumnos()    │
│ + checkAccess()  │  │ + editarAlumno()      │
│ + getFromCache() │  │ + eliminarAlumno()    │
│ + saveToCache()  │  │                       │
│ + getRealService()  │                       │
│                  │  │ Acceso directo a      │
│ + crearAlumno()  │  │ Supabase              │
│ + obtenerAlumnos()  │                       │
│ + editarAlumno() │  └───────────────────────┘
│ + eliminarAlumno()
└──────────────────┘
   ↑ Proxy
   │ - Control de acceso
   │ - Logging
   │ - Caché
   │ - Lazy initialization
```

### Flujo de Ejecución Detallado:

```
1. CLIENTE (N_Alumno) 
   ↓
   alumnoService.obtenerAlumnos()
   
2. PROXY (AlumnoProxy) intercepta
   ├─ checkAccess()
   │  └─ Log.d("Verificando acceso...")
   │  └─ return true ✓
   │
   ├─ getFromCache("lista_alumnos")
   │  └─ Cache vacío → null
   │
   ├─ Log.d("[obtenerAlumnos] Iniciando...")
   ├─ inicio = System.currentTimeMillis()
   │
   ├─ getRealService() → Lazy initialization
   │  └─ if (realService == null) {
   │      realService = D_Alumno() ✓
   │      Log.d("Inicializando servicio real...")
   │      }
   │
   ├─ realService.obtenerAlumnos() → DELEGA AL SERVICIO REAL
   │  │
   │  └─── 3. SERVICE REAL (D_Alumno)
   │       ├─ supabase.postgrest["Alumno"].select()
   │       └─ return List<Alumno> ✓
   │
   ├─ tiempo = System.currentTimeMillis() - inicio
   ├─ Log.d("[obtenerAlumnos] Completado en ${tiempo}ms")
   │
   ├─ saveToCache("lista_alumnos", resultado)
   │  └─ Log.d("Dato guardado en caché")
   │
   └─ return resultado
   
4. CLIENTE recibe List<Alumno>
   (Sin saber que pasó por el Proxy)


═══════════════════════════════════════════════════
SEGUNDA LLAMADA (con caché):
═══════════════════════════════════════════════════

1. CLIENTE (N_Alumno)
   ↓
   alumnoService.obtenerAlumnos()
   
2. PROXY (AlumnoProxy)
   ├─ checkAccess() ✓
   │
   ├─ getFromCache("lista_alumnos")
   │  └─ Encontrado en caché ✓
   │  └─ No expiró (< 5 min) ✓
   │  └─ Log.d("Dato obtenido del caché")
   │  └─ return cachedData ← ¡Instantáneo!
   │
   └─ NO llama al servicio real ✓

3. CLIENTE recibe List<Alumno>
   (Mucho más rápido gracias al caché)
```

---

## 🔑 Componentes del Patrón Proxy

```
┌──────────────────────────────────────────────────────────┐
│ COMPONENTE 1: ServiceInterface                           │
│ ────────────────────────────────────────────────────     │
│ IAlumnoService.kt, IGrupoService.kt                      │
│                                                          │
│ Rol: Define las operaciones que Service y Proxy         │
│      deben implementar                                   │
└──────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│ COMPONENTE 2: Service (Real)                             │
│ ────────────────────────────────────────────────────     │
│ D_Alumno.kt, D_Grupo.kt                                  │
│                                                          │
│ Rol: Proporciona la lógica de negocio real              │
│      (acceso a Supabase)                                 │
└──────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│ COMPONENTE 3: Proxy                                      │
│ ────────────────────────────────────────────────────     │
│ AlumnoProxy.kt, GrupoProxy.kt                            │
│                                                          │
│ Rol: Controla el acceso al servicio real                │
│      - Tiene referencia al servicio real                 │
│      - Agrega funcionalidad extra:                       │
│        * Control de acceso (checkAccess)                 │
│        * Logging (Log.d)                                 │
│        * Caché (getFromCache/saveToCache)                │
│        * Lazy initialization (getRealService)            │
│      - Delega operaciones al servicio real               │
└──────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│ COMPONENTE 4: Cliente ⭐ (MÁS IMPORTANTE)                 │
│ ────────────────────────────────────────────────────     │
│ N_Alumno.kt, N_Grupo.kt                                  │
│                                                          │
│ Rol: Trabaja con la INTERFAZ, no con implementaciones   │
│      - Declara: IAlumnoService alumnoService             │
│      - Puede recibir: AlumnoProxy() o D_Alumno()         │
│      - NO SABE cuál está usando                          │
│      - Funciona igual con ambos (transparente)           │
│                                                          │
│ ★★★ Este es el punto 4 del patrón: ★★★                   │
│ "El Cliente debe funcionar con servicios y proxies      │
│  a través de la misma interfaz"                          │
└──────────────────────────────────────────────────────────┘
```

---

## 🎯 Comparación Visual: Sin Proxy vs Con Proxy

### SIN PROXY:
```
┌──────────┐
│ Cliente  │
│ N_Alumno │
└────┬─────┘
     │ Acoplamiento directo
     ▼
┌────────────┐
│  D_Alumno  │
│            │
│ Sin caché  │❌
│ Sin logging│❌
│ Sin control│❌
└─────┬──────┘
      │
      ▼
┌──────────┐
│ Supabase │
└──────────┘
```

### CON PROXY:
```
┌──────────────┐
│   Cliente    │
│   N_Alumno   │
└──────┬───────┘
       │ usa IAlumnoService (interfaz)
       ▼
┌──────────────────────────┐
│   <<interface>>          │
│   IAlumnoService         │
└──────┬───────────────────┘
       │ implements
       ▼
┌──────────────────────────┐
│   AlumnoProxy            │
│                          │
│ ✓ Control de acceso      │
│ ✓ Logging automático     │
│ ✓ Caché inteligente      │
│ ✓ Lazy initialization    │
└──────┬───────────────────┘
       │ delega a
       ▼
┌──────────────────────────┐
│   D_Alumno               │
│   (Servicio Real)        │
└──────┬───────────────────┘
       │
       ▼
┌──────────────────────────┐
│   Supabase               │
└──────────────────────────┘
```

---

## 📊 Resumen de Responsabilidades

### Template Method:

| Clase | Responsabilidad |
|-------|----------------|
| **ValidadorBase** | Define el algoritmo de validación (template) |
| **N_Alumno** | Implementa reglas específicas de Alumno |
| **N_Grupo** | Implementa reglas específicas de Grupo |

### Proxy:

| Componente | Responsabilidad |
|------------|----------------|
| **IAlumnoService** | Define el contrato (interfaz común) |
| **D_Alumno** | Ejecuta las operaciones reales en BD |
| **AlumnoProxy** | Controla acceso, cachea, registra logs |
| **N_Alumno** | Usa la interfaz (desacoplamiento) |

---

**Diagramas creados según:**
- UML estándar
- Diagrama del patrón Proxy proporcionado
- Gang of Four (Design Patterns book)

---

📌 **Nota:** Estos diagramas representan la implementación real del código en el proyecto.

