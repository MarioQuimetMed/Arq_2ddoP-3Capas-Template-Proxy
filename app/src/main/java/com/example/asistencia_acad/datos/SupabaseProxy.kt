package com.example.asistencia_acad.datos

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SupabaseProxy(private val supabaseClient: SupabaseClient) {
    private val mutex = Mutex()
    private val cache = mutableMapOf<String, Pair<Any?, Long>>()
    private val CACHE_DURATION = 5 * 60 * 1000L // 5 minutos

    companion object {
        private const val TAG = "SupabaseProxy"
    }

    /**
     * Ejecuta una operación con control de acceso y logging
     */
    suspend fun <T> ejecutarConControl(
        operacion: String,
        usarCache: Boolean = false,
        cacheKey: String? = null,
        block: suspend (SupabaseClient) -> T
    ): T = mutex.withLock {
        try {
            // 1. Verificar si hay sesión activa
            validarSesion()

            // 2. Verificar caché si está habilitado
            if (usarCache && cacheKey != null) {
                obtenerDeCache<T>(cacheKey)?.let { valorCacheado ->
                    Log.d(TAG, "[$operacion] Datos obtenidos de caché")
                    return@withLock valorCacheado
                }
            }

            // 3. Logging antes de ejecutar
            Log.d(TAG, "[$operacion] Iniciando operación")
            val tiempoInicio = System.currentTimeMillis()

            // 4. Ejecutar operación
            val resultado = block(supabaseClient)

            // 5. Logging después de ejecutar
            val tiempoTranscurrido = System.currentTimeMillis() - tiempoInicio
            Log.d(TAG, "[$operacion] Completada en ${tiempoTranscurrido}ms")

            // 6. Guardar en caché si está habilitado
            if (usarCache && cacheKey != null && resultado != null) {
                guardarEnCache(cacheKey, resultado)
            }

            return@withLock resultado

        } catch (e: Exception) {
            Log.e(TAG, "[$operacion] Error: ${e.message}", e)
            throw e
        }
    }

    private fun validarSesion() {
        // Lógica para verificar sesión activa
        // Por ahora solo un placeholder
    }

    private fun <T> obtenerDeCache(key: String): T? {
        val (valor, timestamp) = cache[key] ?: return null

        // Verificar si el caché expiró
        if (System.currentTimeMillis() - timestamp > CACHE_DURATION) {
            cache.remove(key)
            return null
        }

        @Suppress("UNCHECKED_CAST")
        return valor as? T
    }

    private fun guardarEnCache(key: String, valor: Any) {
        cache[key] = valor to System.currentTimeMillis()
    }

    fun limpiarCache() {
        cache.clear()
        Log.d(TAG, "Caché limpiado")
    }
}