package com.example.asistencia_acad.datos

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

// Data class para representar un grupo
@Serializable
data class Grupo(
    val id: Int? = null, // Nullable porque al crear puede ser generado automáticamente
    val created_at: String? = null, // Supabase maneja este campo automáticamente
    val nombre: String,
    val idQr: String?,
    val idMateria: Int
)

/**
 * PATRÓN PROXY - RealService (Servicio Real)
 *
 * Esta clase proporciona la lógica de negocio real para gestionar grupos.
 * Implementa la interfaz IGrupoService para poder ser sustituida por un Proxy.
 */
class D_Grupo : IGrupoService {
    private val supabase = SupabaseClient.instance

    /**
     * Función para crear un nuevo grupo en la base de datos
     * @param nombre El nombre del grupo a crear
     * @param idMateria El id de la materia a la que pertenece el grupo
     * @return El grupo creado con su ID asignado por la BD
     */
    override suspend fun crearGrupo(nombre: String, idMateria: Int): Grupo? {
        try {
            val qrUwU = java.util.UUID.randomUUID().toString()   // p.ej. "c0f7a1f6-1f4b-4f8e-9d6a-6b0a3a0b6f0e"
            val nuevoGrupo = Grupo(nombre = nombre, idMateria = idMateria, idQr = qrUwU)
            val response = supabase.postgrest["Grupo"].insert(nuevoGrupo)

            // Si la inserción fue exitosa, devolvemos el grupo creado
            return nuevoGrupo
        } catch (e: Exception) {
            // Manejo de errores básico
            println("Error al crear grupo: ${e.message}")
            return null
        }
    }

    override suspend fun existeGrupo(idQr: String): Int{
        return try {
            val response = supabase.from("Grupo").select() {
                filter {
                    eq("idQr", idQr)
                }
            }.decodeList<Grupo>()
            if (response.isNotEmpty()) {
                response[0].id ?: -1
            } else {
                -1
            }
        } catch (e: Exception) {
            println("Error al verificar existencia de grupo: ${e.message}")
            -1
        }
    }

    /**
     * Obtener todos los grupos de la base de datos
     */
    override suspend fun obtenerGrupos(): List<Grupo> {
        return try {
            val response = supabase.postgrest["Grupo"].select().decodeList<Grupo>()
            response
        } catch (e: Exception) {
            println("Error al obtener grupos: ${e.message}")
            emptyList()
        }
    }

    /**
     * Obtener grupos por ID de materia
     * @param idMateria El ID de la materia para filtrar los grupos
     */
    override suspend fun obtenerGruposPorMateria(idMateria: Int): List<Grupo> {
        return try {
            val response = supabase.from("Grupo").select() {
                filter {
                    eq("idMateria", idMateria)
                }
            }.decodeList<Grupo>()
            response
        } catch (e: Exception) {
            println("Error al obtener grupos por materia: ${e.message}")
            emptyList()
        }
    }

    /**
     * Editar un grupo existente en la base de datos
     * @param id El id del grupo a editar
     * @param nuevoNombre El nuevo nombre del grupo
     * @param nuevoIdMateria El nuevo id de la materia (opcional)
     * @return true si la edición fue exitosa, false si hubo error
     */
    override suspend fun editarGrupo(id: Int, nuevoNombre: String, nuevoIdMateria: Int?): Boolean {
        return try {
            val updates = mutableMapOf<String, Any>()
            updates["nombre"] = nuevoNombre
            if (nuevoIdMateria != null) {
                updates["idMateria"] = nuevoIdMateria
            }

            val response = supabase.from("Grupo").update(updates) {
                filter {
                    eq("id", id)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al editar grupo: ${e.message}")
            false
        }
    }

    /**
     * Eliminar un grupo de la base de datos
     * @param id El id del grupo a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    override suspend fun eliminarGrupo(id: Int): Boolean {
        return try {
            val response = supabase.from("Grupo").delete {
                filter {
                    eq("id", id)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al eliminar grupo: ${e.message}")
            false
        }
    }
}
