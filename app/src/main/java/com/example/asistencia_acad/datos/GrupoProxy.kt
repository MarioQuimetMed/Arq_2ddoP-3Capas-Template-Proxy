package com.example.asistencia_acad.datos

import android.util.Log

/**
 * PATRÓN PROXY - Proxy Class
 *
 * Esta clase actúa como intermediario entre el cliente y el servicio real (D_Grupo).
 * Implementa la misma interfaz (IGrupoService) que el servicio real, permitiendo
 * que el cliente trabaje con el Proxy de manera transparente.
 *
 * Responsabilidades del Proxy:
 * - Control de acceso
 * - Logging de operaciones
 * - Caché de resultados
 * - Validación de sesión
 * - Gestión del ciclo de vida del servicio real
 */
class GrupoProxy : IGrupoService {
    // Campo de referencia al servicio real (inicialización perezosa)
    private var realService: D_Grupo? = null

    // Caché simple para operaciones de lectura
    private val cache = mutableMapOf<String, Pair<Any?, Long>>()
    private val CACHE_DURATION = 5 * 60 * 1000L // 5 minutos

    companion object {
        private const val TAG = "GrupoProxy"
    }

    /**
     * Obtiene o crea la instancia del servicio real (Lazy Initialization)
     */
    private fun getRealService(): D_Grupo {
        if (realService == null) {
            Log.d(TAG, "Inicializando servicio real D_Grupo...")
            realService = D_Grupo()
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

    // ========== IMPLEMENTACIÓN DE LA INTERFAZ IGrupoService ==========

    override suspend fun crearGrupo(nombre: String, idMateria: Int): Grupo? {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para crearGrupo")
            return null
        }

        Log.d(TAG, "[crearGrupo] Iniciando operación...")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().crearGrupo(nombre, idMateria)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[crearGrupo] Completado en ${tiempo}ms")

        // Limpiar caché después de crear
        clearCache()

        return resultado
    }

    override suspend fun existeGrupo(idQr: String): Int {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para existeGrupo")
            return -1
        }

        Log.d(TAG, "[existeGrupo] Iniciando operación para QR: $idQr")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().existeGrupo(idQr)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[existeGrupo] Completado en ${tiempo}ms - Resultado: $resultado")

        return resultado
    }

    override suspend fun obtenerGrupos(): List<Grupo> {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para obtenerGrupos")
            return emptyList()
        }

        // Intentar obtener del caché
        getFromCache<List<Grupo>>("lista_grupos")?.let { return it }

        Log.d(TAG, "[obtenerGrupos] Iniciando operación...")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().obtenerGrupos()

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[obtenerGrupos] Completado en ${tiempo}ms - ${resultado.size} registros")

        // Guardar en caché
        saveToCache("lista_grupos", resultado)

        return resultado
    }

    override suspend fun obtenerGruposPorMateria(idMateria: Int): List<Grupo> {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para obtenerGruposPorMateria")
            return emptyList()
        }

        val cacheKey = "grupos_materia_$idMateria"
        getFromCache<List<Grupo>>(cacheKey)?.let { return it }

        Log.d(TAG, "[obtenerGruposPorMateria] Iniciando operación para materia: $idMateria")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().obtenerGruposPorMateria(idMateria)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[obtenerGruposPorMateria] Completado en ${tiempo}ms - ${resultado.size} registros")

        // Guardar en caché
        saveToCache(cacheKey, resultado)

        return resultado
    }

    override suspend fun editarGrupo(id: Int, nuevoNombre: String, nuevoIdMateria: Int?): Boolean {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para editarGrupo")
            return false
        }

        Log.d(TAG, "[editarGrupo] Iniciando operación para ID: $id")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().editarGrupo(id, nuevoNombre, nuevoIdMateria)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[editarGrupo] Completado en ${tiempo}ms - Resultado: $resultado")

        // Limpiar caché después de editar
        clearCache()

        return resultado
    }

    override suspend fun eliminarGrupo(id: Int): Boolean {
        if (!checkAccess()) {
            Log.e(TAG, "Acceso denegado para eliminarGrupo")
            return false
        }

        Log.d(TAG, "[eliminarGrupo] Iniciando operación para ID: $id")
        val inicio = System.currentTimeMillis()

        val resultado = getRealService().eliminarGrupo(id)

        val tiempo = System.currentTimeMillis() - inicio
        Log.d(TAG, "[eliminarGrupo] Completado en ${tiempo}ms - Resultado: $resultado")

        // Limpiar caché después de eliminar
        clearCache()

        return resultado
    }
}

