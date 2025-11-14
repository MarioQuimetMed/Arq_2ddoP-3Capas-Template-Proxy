package com.example.asistencia_acad.datos

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

// Data class para representar una inscripción (relación muchos a muchos entre Alumno y Grupo)
@Serializable
data class Asignacion(
    val id: Int? = null, // Puede ser que la tabla tenga ID autogenerado
    val created_at: String? = null, // Campo manejado por Supabase
    val idGrupo: Int,
    val idAlumno: Int
)

class D_Asignacion {
    private val supabase = SupabaseClient.instance

    /**
     * Función para inscribir un alumno a un grupo
     * @param idGrupo El ID del grupo al que se inscribe el alumno
     * @param idAlumno El ID del alumno que se inscribe
     * @return La inscripción creada o null si hubo error
     */
    suspend fun crearAsignacion(idGrupo: Int, idAlumno: Int): Asignacion? {
        try {
            val nuevaInscripcion = Asignacion(idGrupo = idGrupo, idAlumno = idAlumno)
            val response = supabase.postgrest["Asignacion"].insert(nuevaInscripcion)

            // Si la inserción fue exitosa, devolvemos la inscripción creada
            return nuevaInscripcion
        } catch (e: Exception) {
            // Manejo de errores básico
            println("Error al crear inscripción: ${e.message}")
            return null
        }
    }

    /**
     * Obtener todas las inscripciones de la base de datos
     */
    suspend fun obtenerAsignaciones(): List<Asignacion> {
        return try {
            val response = supabase.postgrest["Asignacion"].select().decodeList<Asignacion>()
            response
        } catch (e: Exception) {
            println("Error al obtener Asignaciones : ${e.message}")
            emptyList()
        }
    }

    /**
     * Verificar si un alumno ya está inscrito en un grupo específico
     * @param idGrupo El ID del grupo a verificar
     * @param idAlumno El ID del alumno a verificar
     * @return true si ya existe la inscripción, false en caso contrario
     */
    suspend fun existeAsignacion(idGrupo: Int, idAlumno: Int): Boolean {
        return try {
            val response = supabase.from("Asignacion").select() {
                filter {
                    eq("idGrupo", idGrupo)
                    eq("idAlumno", idAlumno)
                }
            }.decodeList<Asignacion>()
            response.isNotEmpty()
        } catch (e: Exception) {
            println("Error al verificar inscripción: ${e.message}")
            false
        }
    }

    //Funcion para obtener la lista de los alumngos asignados a un grupo
    suspend fun obtenerListaAlumnosPorGrupo(idGrupo: Int): List<Int> {
        return try {
            // Primero obtenemos todas las asignaciones para el grupo especificado
            val asignaciones = supabase.from("Asignacion").select() {
                filter {
                    eq("idGrupo", idGrupo)
                }
            }.decodeList<Asignacion>()
            // Si no hay asignaciones, devolvemos lista vacía
            if (asignaciones.isEmpty()) return emptyList()
            // Obtenemos los IDs de alumnos de las asignaciones
            val idsAlumnos = asignaciones.map { it.idAlumno }
            idsAlumnos
        } catch (e: Exception) {
            println("Error al obtener lista de alumnos por grupo: ${e.message}")
            emptyList()
        }

    }

    /**
     * Eliminar una inscripción específica de un alumno en un grupo
     * @param idGrupo El ID del grupo
     * @param idAlumno El ID del alumno
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarAsignacion(idGrupo: Int, idAlumno: Int): Boolean {
        return try {
            val response = supabase.from("Asignacion").delete {
                filter {
                    eq("idGrupo", idGrupo)
                    eq("idAlumno", idAlumno)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al eliminar inscripción: ${e.message}")
            false
        }
    }


}
