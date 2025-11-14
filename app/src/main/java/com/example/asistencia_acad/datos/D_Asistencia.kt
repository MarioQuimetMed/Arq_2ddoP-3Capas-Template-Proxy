package com.example.asistencia_acad.datos

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class Asistencia(
    val id: Int? = null,
    val created_at: String? = null,
    val estado: String,
    val fecha: String,
    val idTelefono: String,
    val idAlumno: Int,
    val idHorario: Int
)

class D_Asistencia {
    private val supabase = SupabaseClient.instance

    /**
     * Crear una nueva asistencia
     */
    suspend fun crearAsistencia(
        estado: String,
        fecha: String,
        idTelefono: String,
        idAlumno: Int,
        idHorario: Int
    ): Asistencia? {
        return try {
            val nuevaAsistencia = Asistencia(
                estado = estado,
                fecha = fecha,
                idTelefono = idTelefono,
                idAlumno = idAlumno,
                idHorario = idHorario
            )
            supabase.postgrest["Asistencia"].insert(nuevaAsistencia)
            nuevaAsistencia
        } catch (e: Exception) {
            println("Error al crear asistencia: ${e.message}")
            null
        }
    }

    suspend fun regristarAsistenciaAlumno(
        idAlumno: Int,
        idHorario: Int,
        idTelefono: String,
        fecha: String
    ): Boolean {
        return try {
            val nuevaAsistencia = Asistencia(
                estado = "Presente",
                fecha = fecha,
                idTelefono = idTelefono,
                idAlumno = idAlumno,
                idHorario = idHorario
            )
            supabase.postgrest["Asistencia"].insert(nuevaAsistencia)
            true
        } catch (e: Exception) {
            println("Error al registrar asistencia del alumno: ${e.message}")
            false
        }
    }

    suspend fun idTelefonoMarcado(horario: Horario, idTelefono: String, fecha: String): Boolean {
        return try {
            val response = supabase.from("Asistencia").select() {
                filter {
                    eq("idHorario", horario.id!!)
                    eq("idTelefono", idTelefono)
                    eq("fecha", fecha)
                }
            }
            val asistencias: List<Asistencia> = response.decodeList()
            asistencias.isNotEmpty()
        } catch (e: Exception) {
            println("Error al verificar idTelefono marcado: ${e.message}")
            false
        }
    }

    /**
     * Obtener todas las asistencias
     */
    suspend fun obtenerAsistencias(): List<Asistencia> {
        return try {
            supabase.postgrest["Asistencia"].select().decodeList<Asistencia>()
        } catch (e: Exception) {
            println("Error al obtener asistencias: ${e.message}")
            emptyList()
        }
    }

    /**
     * Editar una asistencia por id
     */
    suspend fun editarAsistencia(
        id: Int,
        estado: String? = null,
        fecha: String? = null,
        idTelefono: String? = null,
        idAlumno: Int? = null,
        idHorario: Int? = null
    ): Boolean {
        return try {
            supabase.from("Asistencia").update({
                estado?.let { set("estado", it) }
                fecha?.let { set("fecha", it) }
                idTelefono?.let { set("idTelefono", it) }
                idAlumno?.let { set("idAlumno", it) }
                idHorario?.let { set("idHorario", it) }
            }) {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            println("Error al editar asistencia: ${e.message}")
            false
        }
    }

    suspend fun estaCercaUbicacion(lat: Double, long: Double, idHorario: Int): Boolean {
        return true
    }

    /**
     * Eliminar una asistencia por id
     */
    suspend fun eliminarAsistencia(id: Int): Boolean {
        return try {
            supabase.from("Asistencia").delete {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            println("Error al eliminar asistencia: ${e.message}")
            false
        }
    }

    /**
     * Obtener lista de alumnos para marcar asistencia por horario
     */

    //Funcion para obtener la lista de alumnos no presentes en una clase
    //nota : idsAlumnos es la lista de todos los alumnos asignados al grupo
    //para obtener los alumnos no presentes se busca el idAlumno en la tabla asistencia en ese dia y si no esta en la lista de asistencias es que no ha marcado asistencia
    //o si existe y su estado es "Ausente"
    suspend fun obtenerListaDeAlumnosNoPresentes(
        idsAlumnos: List<Int>,
        idHorario: Int,
        fecha: String
    ): List<Int> {
        return try {
            // Obtener todos los alumnos que ya marcaron asistencia en esta fecha y horario
            val response = supabase.from("Asistencia").select() {
                filter {
                    eq("idHorario", idHorario)
                    eq("fecha", fecha)
                }
            }
            val asistenciasPresentes: List<Asistencia> = response.decodeList()
            val idsAlumnosPresentes = asistenciasPresentes.map { it.idAlumno }

            // Retornar los alumnos que NO están en la lista de presentes
            idsAlumnos.filter { it !in idsAlumnosPresentes }
        } catch (e: Exception) {
            println("Error al obtener alumnos no presentes: ${e.message}")
            idsAlumnos // En caso de error, retornar todos los alumnos
        }
    }

    /**
     * Obtiene las asistencias de un grupo específico en una fecha específica
     */
    suspend fun obtenerAsistenciasPorGrupoYFecha(idsHorario: List<Horario>, fecha: String): List<Asistencia> {
        return try {
            // Extraer los IDs de los horarios de la lista
            val idsHorarioNumeros = idsHorario.mapNotNull { it.id }

            if (idsHorarioNumeros.isEmpty()) {
                return emptyList()
            }

            // Obtener todas las asistencias que coincidan con los horarios y la fecha
            val response = supabase.from("Asistencia").select() {
                filter {
                    isIn("idHorario", idsHorarioNumeros)
                    eq("fecha", fecha)
                }
            }

            response.decodeList<Asistencia>()
        } catch (e: Exception) {
            println("Error al obtener asistencias por grupo y fecha: ${e.message}")
            emptyList()
        }
    }
}
