# 🎯 Patrones de Diseño - Proyecto Asistencia Académica

## 📌 Resumen

Este proyecto implementa **2 patrones de diseño** en una aplicación móvil Android de Asistencia Académica con arquitectura de 3 capas:

1. **Template Method** (Comportamiento) - Capa de Negocio
2. **Proxy** (Estructural) - Capa de Datos

---

## 📚 Documentación

### 🚀 **Para comenzar - Lee esto primero:**
- 📄 **[GUIA_RAPIDA_PATRONES.md](GUIA_RAPIDA_PATRONES.md)** - Guía rápida con ejemplos visuales

### 📖 **Documentación detallada:**
- 📄 **[PATRON_TEMPLATE_METHOD.md](PATRON_TEMPLATE_METHOD.md)** - Explicación completa del Template Method
- 📄 **[PATRON_PROXY.md](PATRON_PROXY.md)** - Explicación completa del Proxy con diagrama UML
- 📄 **[RESUMEN_PATRONES.md](RESUMEN_PATRONES.md)** - Comparación antes/después de ambos patrones

### ✅ **Para verificación:**
- 📄 **[CHECKLIST_FINAL.md](CHECKLIST_FINAL.md)** - Lista de verificación completa

---

## 🏗️ Estructura del Proyecto

```
app/src/main/java/com/example/asistencia_acad/
│
├── negocio/                          # CAPA DE NEGOCIO
│   ├── ValidadorBase.kt             # ⭐ Template Method (Clase base)
│   ├── N_Alumno.kt                  # ⭐ Template Method + Proxy (Cliente)
│   └── N_Grupo.kt                   # ⭐ Template Method + Proxy (Cliente)
│
└── datos/                            # CAPA DE DATOS
    ├── IAlumnoService.kt            # ⭐ Proxy (1. ServiceInterface)
    ├── IGrupoService.kt             # ⭐ Proxy (1. ServiceInterface)
    ├── D_Alumno.kt                  # ⭐ Proxy (2. Service Real)
    ├── D_Grupo.kt                   # ⭐ Proxy (2. Service Real)
    ├── AlumnoProxy.kt               # ⭐ Proxy (3. Proxy)
    └── GrupoProxy.kt                # ⭐ Proxy (3. Proxy)
```

---

## 1️⃣ Template Method

### 📍 Ubicación:
- `negocio/ValidadorBase.kt` (Clase base)
- `negocio/N_Alumno.kt` (Implementación)
- `negocio/N_Grupo.kt` (Implementación)

### 🎯 Problema resuelto:
Elimina **código duplicado** en validaciones de la capa de negocio.

### ✅ Resultados:
- **-33%** líneas de código en N_Alumno
- **-32%** líneas de código en N_Grupo
- **0** código duplicado
- Validaciones consistentes en todas las entidades

### 📝 Ejemplo de uso:
```kotlin
class N_Alumno : ValidadorBase() {
    override fun validarReglasDominio(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            when (nombre) {
                "nombres" -> validarLongitudTexto(valor as String, 2, 100, nombre)
                "telefono" -> validarPatron(valor as String, Regex("^[0-9+()-]{8,15}$"), ...)
            }
        }
    }
    
    suspend fun crearAlumno(...): Alumno? {
        validarYEjecutar("nombres" to nombres, "telefono" to telefono)
        return alumnoService.crearAlumno(...)
    }
}
```

---

## 2️⃣ Proxy

### 📍 Ubicación:
- `datos/IAlumnoService.kt` & `IGrupoService.kt` (Interfaces)
- `datos/D_Alumno.kt` & `D_Grupo.kt` (Servicios Reales)
- `datos/AlumnoProxy.kt` & `GrupoProxy.kt` (Proxies)
- `negocio/N_Alumno.kt` & `N_Grupo.kt` (Clientes)

### 🎯 Problema resuelto:
Agrega **control de acceso**, **logging** y **caché** sin modificar el servicio real.

### ✅ Resultados:
- Control de acceso automático
- Logging con tiempo de ejecución
- Caché transparente (5 minutos)
- Lazy initialization
- Desacoplamiento (Cliente → Interfaz)

### 📝 Ejemplo de uso:
```kotlin
// Cliente usa la INTERFAZ (puede recibir Proxy o Service Real)
class N_Alumno : ValidadorBase() {
    private val alumnoService: IAlumnoService = AlumnoProxy()
    
    suspend fun obtenerAlumnos() = alumnoService.obtenerAlumnos()
    // Automáticamente: control de acceso + caché + logging
}
```

### 📊 Logs generados:
```
D/AlumnoProxy: Verificando acceso...
D/AlumnoProxy: [obtenerAlumnos] Iniciando operación...
D/AlumnoProxy: Completado en 245ms - 15 registros
D/AlumnoProxy: Dato guardado en caché: lista_alumnos
```

---

## 🔑 Conceptos Clave

### Template Method:
> **"Define el esqueleto de un algoritmo, permitiendo que las subclases implementen pasos específicos"**

**¿Por qué funciona?**
- N_Alumno **ES UN** validador de reglas de negocio
- Comparte el mismo **proceso** de validación
- Solo implementa las **reglas específicas** de su dominio

### Proxy:
> **"Proporciona un sustituto que controla el acceso al objeto real"**

**¿Por qué funciona?**
- El cliente usa la **interfaz**, no la implementación
- Proxy y Service Real implementan la **misma interfaz**
- Se pueden intercambiar de manera **transparente**
- **Punto 4 del patrón:** "El Cliente debe funcionar con servicios y proxies a través de la misma interfaz"

---

## 📊 Comparación Antes vs Después

| Métrica | Antes | Después | Mejora |
|---------|-------|---------|--------|
| Líneas N_Alumno | 122 | 82 | **-33%** |
| Líneas N_Grupo | 103 | 70 | **-32%** |
| Código duplicado | Alto | **0** | **-100%** |
| Logging | Manual | **Automático** | ∞ |
| Caché | No | **Sí (5 min)** | +Rendimiento |
| Control acceso | No | **Sí** | +Seguridad |
| Acoplamiento | Alto | **Bajo** | +Flexibilidad |

---

## 🚀 Cómo Ejecutar

1. **Abrir el proyecto** en Android Studio
2. **Sincronizar Gradle**
3. **Ejecutar la aplicación**
4. **Verificar logs** en Logcat:
   - Filtro: `AlumnoProxy` o `GrupoProxy`
   - Ver mensajes de control de acceso, caché y tiempos

---

## 🎓 Para la Presentación

### Archivos clave para demostrar:
1. `ValidadorBase.kt` - Template Method
2. `N_Alumno.kt` - Usa ambos patrones
3. `AlumnoProxy.kt` - Implementación del Proxy
4. `IAlumnoService.kt` - Interfaz común

### Puntos a mencionar:

**Template Method:**
- ✅ Elimina duplicación (33% menos código)
- ✅ Consistencia en validaciones
- ✅ Fácil de extender

**Proxy:**
- ✅ Cumple los 4 componentes del patrón
- ✅ Cliente usa interfaz (punto 4 - más importante)
- ✅ Caché + Logging + Control de acceso
- ✅ Sin modificar el servicio real

---

## 📝 Notas Técnicas

### Tecnologías:
- **Lenguaje:** Kotlin
- **Plataforma:** Android
- **Base de datos:** Supabase
- **Arquitectura:** 3 Capas (Presentación, Negocio, Datos)

### Principios aplicados:
- ✅ SOLID (SRP, OCP, DIP)
- ✅ DRY (Don't Repeat Yourself)
- ✅ Separation of Concerns
- ✅ Dependency Inversion

---

## ✅ Estado del Proyecto

**✅ IMPLEMENTACIÓN COMPLETA**

- ✅ 2 patrones de diseño implementados
- ✅ 15 archivos creados/modificados
- ✅ Documentación completa
- ✅ Sin errores críticos
- ✅ Listo para demostración

---

## 👥 Autor

**Mario** - Estudiante de Arquitectura de Software  
**Fecha:** 14 de Noviembre de 2025  
**Proyecto:** Asistencia Académica - Aplicación Móvil Android

---

## 📖 Referencias

- [Refactoring.Guru - Template Method](https://refactoring.guru/design-patterns/template-method)
- [Refactoring.Guru - Proxy](https://refactoring.guru/design-patterns/proxy)
- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). Design Patterns: Elements of Reusable Object-Oriented Software.

---

**¡Gracias por revisar este proyecto! 🎉**

Para más detalles, consulta la documentación completa en los archivos `.md` de este directorio.

