package com.example.asistencia_acad.negocio

/**
 * Clase base abstracta que implementa el patrón Template Method
 * Define el esqueleto del algoritmo de validación que será compartido
 * por todas las clases de negocio (N_Alumno, N_Grupo, N_Materia, etc.)
 */
abstract class ValidadorBase {

    /**
     * TEMPLATE METHOD - Define el esqueleto del algoritmo de validación
     * Este método NO debe ser modificado por las subclases
     *
     * Pasos del algoritmo:
     * 1. Validar datos básicos (nulos, vacíos) - COMÚN para todos
     * 2. Validar reglas de dominio - ESPECÍFICO de cada entidad
     * 3. Validar dependencias - OPCIONAL según la entidad
     */
    fun validarYEjecutar(vararg datos: Pair<String, Any?>): Boolean {
        try {
            validarDatosBasicos(datos)
            validarReglasDominio(datos)
            validarReglasDependencias(datos)
            return true
        } catch (e: IllegalArgumentException) {
            throw e
        }
    }

    /**
     * Paso 1: Validaciones básicas comunes para TODAS las entidades
     * - Verifica que los valores no sean nulos
     * - Verifica que los Strings no estén vacíos
     */
    private fun validarDatosBasicos(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            if (valor == null) {
                throw IllegalArgumentException("El campo $nombre no puede ser nulo")
            }
            if (valor is String && valor.isBlank()) {
                throw IllegalArgumentException("El campo $nombre no puede estar vacío")
            }
        }
    }

    /**
     * Paso 2: HOOK METHOD - Cada subclase DEBE implementar sus reglas específicas
     * Aquí se definen las validaciones particulares de cada entidad
     * Ejemplos:
     * - N_Alumno: validar formato de teléfono, longitud de nombres
     * - N_Grupo: validar longitud del nombre del grupo
     * - N_Materia: validar rango de créditos
     */
    protected abstract fun validarReglasDominio(datos: Array<out Pair<String, Any?>>)

    /**
     * Paso 3: HOOK METHOD (Opcional) - Las subclases PUEDEN sobrescribir si necesitan
     * validar relaciones con otras entidades
     */
    protected open fun validarReglasDependencias(datos: Array<out Pair<String, Any?>>) {
        // Implementación por defecto vacía - las subclases pueden sobrescribirla si necesitan
    }

    // ========== MÉTODOS DE UTILIDAD COMPARTIDOS ==========

    /**
     * Valida que un texto tenga una longitud dentro de un rango permitido
     */
    protected fun validarLongitudTexto(texto: String, min: Int, max: Int, campo: String) {
        if (texto.length < min) {
            throw IllegalArgumentException("El $campo debe tener al menos $min caracteres")
        }
        if (texto.length > max) {
            throw IllegalArgumentException("El $campo no puede exceder los $max caracteres")
        }
    }

    /**
     * Valida que un ID sea un número positivo
     */
    protected fun validarIdPositivo(id: Int, entidad: String) {
        if (id <= 0) {
            throw IllegalArgumentException("El ID de $entidad debe ser un número positivo")
        }
    }

    /**
     * Valida que un número esté dentro de un rango específico
     */
    protected fun validarRangoNumerico(numero: Int, min: Int, max: Int, campo: String) {
        if (numero < min || numero > max) {
            throw IllegalArgumentException("El $campo debe estar entre $min y $max")
        }
    }

    /**
     * Valida que un texto coincida con un patrón regex
     */
    protected fun validarPatron(texto: String, patron: Regex, campo: String, mensajeError: String) {
        if (!texto.matches(patron)) {
            throw IllegalArgumentException("$campo inválido: $mensajeError")
        }
    }
}