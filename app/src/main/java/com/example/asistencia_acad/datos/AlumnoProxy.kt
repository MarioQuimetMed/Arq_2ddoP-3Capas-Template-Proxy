package com.example.asistencia_acad.datos

import android.util.Log

/**
 * PATRÓN PROXY - Proxy Class
 *
 * Esta clase actúa como intermediario entre el cliente y el servicio real (D_Alumno).
 * Implementa la misma interfaz (IAlumnoService) que el servicio real, permitiendo
 * que el cliente trabaje con el Proxy de manera transparente.
 *
 * Responsabilidades del Proxy:
 * - Control de acceso
 * - Logging de operaciones
 * - Caché de resultados
 * - Validación de sesión
 * - Gestión del ciclo de vida del servicio real
 */
class AlumnoProxy : IAlumnoService {
    // Campo de referencia al servicio real (inicialización perezosa)
    private var realService: D_Alumno? = null

    // Caché simple para operaciones de lectura
    private val cache = mutableMapOf<String, Pair<Any?, Long>>()
    private val CACHE_DURATION = 5 * 60 * 1000L // 5 minutos

    companion object {
        private const val TAG = "AlumnoProxy"
    }

    /**
     * Obtiene o crea la instancia del servicio real (Lazy Initialization)
     */
    private fun getRealService(): D_Alumno {
        if (realService == null) {
            Log.d(TAG, "Inicializando servicio real D_Alumno...")
            realService = D_Alumno()
        }
        return realService!!
    }

    /**
     * Valida que exista una sesión activa (Control de Acceso)
     */
    private fun checkAccess(): Boolean {
        // Aquí podrías verificar autenticación, permisos, etc.
        // Por ahora retornamos true para permitir todas las operaciones
        Log.d(TAG, "Verificando acceso...")
        return true
    }

    /**
     * Obtiene un valor del caché si existe y no ha expirado
     */
    private fun <T> getFromCache(key: String): T? {
        val cached = cache[key] ?: return null
        val (value, timestamp) = cached

        if (System.currentTimeMillis() - timestamp > CACHE_DURATION) {
            cache.remove(key)
            Log.d(TAG, "Caché expirado para: $key")
            return null
        }

        Log.d(TAG, "Dato obtenido del caché: $key")
        @Suppress("UNCHECKED_CAST")
        return value as? T
    }

    /**
     * Guarda un valor en el caché
     */
    private fun saveToCache(key: String, value: Any?) {
        cache[key] = value to System.currentTimeMillis()
        Log.d(TAG, "Dato guardado en caché: $key")
    }

    /**
     * Limpia el caché (útil después de operaciones de escritura)
     */
    private fun clearCache() {
        cache.clear()
        Log.d(TAG, "Caché limpiado")
    }

    // ========== IMPLEMENTACIÓN DE LA INTERFAZ IAlumnoService ==========

    override suspend fun crearAlumno(
        apellidoMaterno: String,
        apellidoPaterno: String,
        nombres: String,
        telefono: String
    ): Alumno? {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para crearAlumno")
            return null
        }

        Log.d(TAG, "[crearAlumno] Iniciando operación...")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().crearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[crearAlumno] Completado en ${tiempo}ms")

        // Limpiar caché después de crear
        clearCache()

        return resultado
    }

    override suspend fun obtenerAlumnos(): List<Alumno> {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para obtenerAlumnos")
            return emptyList()
        }

        // Intentar obtener del caché
        getFromCache<List<Alumno>>("lista_alumnos")?.let { return it }

        Log.d(TAG, "[obtenerAlumnos] Iniciando operación...")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().obtenerAlumnos()

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[obtenerAlumnos] Completado en ${tiempo}ms - ${resultado.size} registros")

        // Guardar en caché
        saveToCache("lista_alumnos", resultado)

        return resultado
    }

    override suspend fun obtenerAlumnoPorId(id: Int): Alumno? {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para obtenerAlumnoPorId")
            return null
        }

        val cacheKey = "alumno_$id"
        getFromCache<Alumno>(cacheKey)?.let { return it }

        Log.d(TAG, "[obtenerAlumnoPorId] Iniciando operación para ID: $id")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().obtenerAlumnoPorId(id)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[obtenerAlumnoPorId] Completado en ${tiempo}ms")

        if (resultado != null) {
            saveToCache(cacheKey, resultado)
        }

        return resultado
    }

    override suspend fun buscarAlumnoPorTelefono(telefono: String): Alumno? {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para buscarAlumnoPorTelefono")
            return null
        }

        Log.d(TAG, "[buscarAlumnoPorTelefono] Iniciando operación...")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().buscarAlumnoPorTelefono(telefono)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[buscarAlumnoPorTelefono] Completado en ${tiempo}ms")

        return resultado
    }

    override suspend fun editarAlumno(
        id: Int,
        nuevoApellidoMaterno: String?,
        nuevoApellidoPaterno: String?,
        nuevosNombres: String?,
        nuevoTelefono: String?
    ): Boolean {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para editarAlumno")
            return false
        }

        Log.d(TAG, "[editarAlumno] Iniciando operación para ID: $id")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().editarAlumno(
            id, nuevoApellidoMaterno, nuevoApellidoPaterno, nuevosNombres, nuevoTelefono
        )

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[editarAlumno] Completado en ${tiempo}ms - Resultado: $resultado")

        // Limpiar caché después de editar
        clearCache()

        return resultado
    }

    override suspend fun eliminarAlumno(id: Int): Boolean {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para eliminarAlumno")
            return false
        }

        Log.d(TAG, "[eliminarAlumno] Iniciando operación para ID: $id")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().eliminarAlumno(id)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[eliminarAlumno] Completado en ${tiempo}ms - Resultado: $resultado")

        // Limpiar caché después de eliminar
        clearCache()

        return resultado
    }
}

