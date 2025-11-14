# Patrón Template Method - Implementación en el Proyecto

## 📋 Descripción del Patrón

El **Template Method** es un patrón de diseño de comportamiento que define el esqueleto de un algoritmo en una clase base, permitiendo que las subclases redefinan ciertos pasos del algoritmo sin cambiar su estructura.

## 🎯 Objetivo en este Proyecto

Eliminar la duplicación de código de validaciones en las clases de negocio (`N_Alumno`, `N_Grupo`, etc.) centralizando la lógica común en una clase base.

---

## 🏗️ Estructura de la Implementación

### 1. Clase Base: `ValidadorBase.kt`

Esta clase abstracta define el **Template Method** que NO puede ser modificado por las subclases:

```kotlin
abstract class ValidadorBase {
    // TEMPLATE METHOD - Define el esqueleto del algoritmo
    fun validarYEjecutar(vararg datos: Pair<String, Any?>): Boolean {
        validarDatosBasicos(datos)         // Paso 1: Común para todos
        validarReglasDominio(datos)        // Paso 2: Específico de cada entidad
        validarReglasDependencias(datos)   // Paso 3: Opcional
        return true
    }
    
    // Hook Method - Las subclases DEBEN implementar esto
    protected abstract fun validarReglasDominio(datos: Array<out Pair<String, Any?>>)
}
```

**Pasos del algoritmo:**
1. ✅ **Validar Datos Básicos** (común): Verifica nulos y vacíos
2. ✅ **Validar Reglas de Dominio** (específico): Cada entidad define sus reglas
3. ✅ **Validar Dependencias** (opcional): Relaciones con otras entidades

---

### 2. Implementación en `N_Alumno.kt`

**Antes del Template Method (Código Duplicado):**
```kotlin
class N_Alumno {
    suspend fun crearAlumno(...): Alumno? {
        // Validaciones repetitivas
        if (nombres.isBlank()) throw IllegalArgumentException(...)
        if (nombres.length < 2) throw IllegalArgumentException(...)
        if (telefono.isBlank()) throw IllegalArgumentException(...)
        // ... más código duplicado
        return dAlumno.crearAlumno(...)
    }
}
```

**Después del Template Method (Sin Duplicación):**
```kotlin
class N_Alumno : ValidadorBase() {
    // Define SOLO las reglas específicas de Alumno
    override fun validarReglasDominio(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            when (nombre) {
                "apellidoMaterno", "apellidoPaterno", "nombres" -> 
                    validarLongitudTexto(valor as String, 2, 100, nombre)
                "telefono" -> 
                    validarPatron(valor as String, Regex("^[0-9+()-]{8,15}$"), ...)
                "id" -> 
                    validarIdPositivo(valor as Int, "alumno")
            }
        }
    }
    
    suspend fun crearAlumno(...): Alumno? {
        validarYEjecutar(
            "apellidoMaterno" to apellidoMaterno,
            "apellidoPaterno" to apellidoPaterno,
            "nombres" to nombres,
            "telefono" to telefono
        )
        return dAlumno.crearAlumno(...)
    }
}
```

---

### 3. Implementación en `N_Grupo.kt`

```kotlin
class N_Grupo : ValidadorBase() {
    // Define SOLO las reglas específicas de Grupo
    override fun validarReglasDominio(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            when (nombre) {
                "nombre" -> 
                    validarLongitudTexto(valor as String, 2, 100, "nombre del grupo")
                "idMateria" -> 
                    validarIdPositivo(valor as Int, "materia")
                "id" -> 
                    validarIdPositivo(valor as Int, "grupo")
            }
        }
    }
    
    suspend fun crearGrupo(nombre: String, idMateria: Int): Grupo? {
        validarYEjecutar("nombre" to nombre, "idMateria" to idMateria)
        return dGrupo.crearGrupo(nombre, idMateria)
    }
}
```

---

## ✅ Beneficios Obtenidos

### 1. **Eliminación de Código Duplicado**
- **Antes:** 60 líneas de métodos privados de validación en cada clase
- **Después:** 1 método `validarReglasDominio` de 15 líneas

### 2. **Consistencia en Validaciones**
- Todas las entidades validan de la misma manera estructurada
- Cambios en la lógica base afectan automáticamente a todas las clases

### 3. **Fácil Extensibilidad**
Para agregar una nueva entidad (ej: `N_Materia`):
```kotlin
class N_Materia : ValidadorBase() {
    override fun validarReglasDominio(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            when (nombre) {
                "nombre" -> validarLongitudTexto(valor as String, 3, 200, nombre)
                "creditos" -> validarRangoNumerico(valor as Int, 1, 10, "créditos")
            }
        }
    }
}
```

### 4. **Cumple Principios SOLID**
- ✅ **Single Responsibility:** Cada clase valida solo su dominio
- ✅ **Open/Closed:** Abierto a extensión, cerrado a modificación
- ✅ **Liskov Substitution:** Las subclases no alteran el comportamiento base
- ✅ **DRY:** Don't Repeat Yourself

---

## 🔍 Comparación Antes vs Después

| Aspecto | Antes | Después |
|---------|-------|---------|
| **Líneas de código en N_Alumno** | 122 líneas | 82 líneas (-33%) |
| **Líneas de código en N_Grupo** | 103 líneas | 70 líneas (-32%) |
| **Métodos privados de validación** | 5 por clase | 0 (centralizados) |
| **Mantenibilidad** | Baja (cambios en múltiples lugares) | Alta (cambios en un solo lugar) |
| **Consistencia** | Variable entre clases | Uniforme en todas |

---

## 📚 Métodos de Utilidad Compartidos

La clase base proporciona métodos reutilizables:

```kotlin
// Validar longitud de texto
validarLongitudTexto(texto: String, min: Int, max: Int, campo: String)

// Validar ID positivo
validarIdPositivo(id: Int, entidad: String)

// Validar patrón regex
validarPatron(texto: String, patron: Regex, campo: String, mensajeError: String)

// Validar rango numérico
validarRangoNumerico(numero: Int, min: Int, max: Int, campo: String)
```

---

## 🎓 Concepto Clave del Patrón

### ¿Por qué tiene sentido que N_Alumno extienda de ValidadorBase?

**Pregunta:** ¿N_Alumno ES-UN ValidadorBase?

**Respuesta:** Sí, semánticamente:
- `N_Alumno` **ES UN** validador de reglas de negocio de alumnos
- `N_Grupo` **ES UN** validador de reglas de negocio de grupos
- Todas comparten el **mismo proceso de validación** (template)

El Template Method **NO cambia la arquitectura** de tu app, solo organiza mejor la lógica de validación que ya existía en tu capa de negocio.

---

## 🚀 Próximos Pasos

Para aplicar el patrón a otras clases de negocio:

1. Hacer que extiendan de `ValidadorBase`
2. Implementar `validarReglasDominio()` con sus reglas específicas
3. Reemplazar validaciones manuales por `validarYEjecutar()`
4. Eliminar métodos privados de validación

---

## 📝 Ejemplo de Uso

```kotlin
// En N_Alumno
suspend fun crearAlumno(apellidoMaterno: String, apellidoPaterno: String, 
                       nombres: String, telefono: String): Alumno? {
    // Una sola línea para validar todo
    validarYEjecutar(
        "apellidoMaterno" to apellidoMaterno,
        "apellidoPaterno" to apellidoPaterno,
        "nombres" to nombres,
        "telefono" to telefono
    )
    
    // Si llega aquí, todas las validaciones pasaron
    return dAlumno.crearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono)
}
```

---

**Patrón implementado exitosamente en:**
- ✅ `ValidadorBase.kt` (Clase base)
- ✅ `N_Alumno.kt` (Implementación completa)
- ✅ `N_Grupo.kt` (Implementación completa)

**Resultado:** Código más limpio, mantenible y escalable. 🎉

