package com.example.asistencia_acad.datos

/**
 * PATRÓN PROXY - ServiceInterface
 *
 * Esta interfaz declara las operaciones del servicio de Grupo.
 * Tanto el Proxy como el Servicio Real deben implementar esta interfaz,
 * permitiendo que el cliente trabaje con ambos de manera transparente.
 */
interface IGrupoService {
    suspend fun crearGrupo(nombre: String, idMateria: Int): Grupo?

    suspend fun existeGrupo(idQr: String): Int

    suspend fun obtenerGrupos(): List<Grupo>

    suspend fun obtenerGruposPorMateria(idMateria: Int): List<Grupo>

    suspend fun editarGrupo(id: Int, nuevoNombre: String, nuevoIdMateria: Int?): Boolean

    suspend fun eliminarGrupo(id: Int): Boolean
}

