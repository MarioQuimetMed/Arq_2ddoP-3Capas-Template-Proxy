package com.example.asistencia_acad.datos

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class Horario(
    val id: Int? = null,
    val dia: String, // Solo puede ser "Lunes" a "Sábado"
    val hora_ini: String,
    val hora_fin: String,
    val idGrupo: Int,
    val lat: Float,
    val long: Float
)

class D_Horario {
    private val supabase = SupabaseClient.instance

    /**
     * Crear un nuevo horario
     */
    suspend fun crearHorario(
        dia: String,
        horaIni: String,
        horaFin: String,
        idGrupo: Int,
        lat: Float,
        long: Float
    ): Horario? {
        val diasPermitidos = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
        if (dia !in diasPermitidos) return null
        return try {
            val nuevoHorario = Horario(
                dia = dia,
                hora_ini = horaIni,
                hora_fin = horaFin,
                idGrupo = idGrupo,
                lat = lat,
                long = long
            )
            supabase.postgrest["Horario"].insert(nuevoHorario)
            nuevoHorario
        } catch (e: Exception) {
            println("Error al crear horario: ${e.message}")
            null
        }
    }

    /**
     * Obtener todos los horarios
     */
    suspend fun obtenerHorarios(): List<Horario> {
        return try {
            supabase.postgrest["Horario"].select().decodeList<Horario>()
        } catch (e: Exception) {
            println("Error al obtener horarios: ${e.message}")
            emptyList()
        }
    }

    suspend fun obtenerHorarioPorId(id: Int): Horario? {
        return try {
            val resultado = supabase.from("Horario").select() {
                filter {
                    eq("id", id)
                }
            }.decodeList<Horario>()
            if (resultado.isNotEmpty()) {
                resultado[0]
            } else {
                null
            }
        } catch (e: Exception) {
            println("Error al obtener horario por ID: ${e.message}")
            null
        }
    }

    suspend fun obtenerHorariosPorGrupo(idGrupo: Int): List<Horario> {
        return try {
            supabase.from("Horario").select() {
                filter {
                    eq("idGrupo", idGrupo)
                }
            }.decodeList<Horario>()
        } catch (e: Exception) {
            println("Error al obtener horarios por grupo: ${e.message}")
            emptyList()
        }
    }


    /**
     * Editar un horario existente
     */
    suspend fun editarHorario(
        id: Int,
        dia: String? = null,
        horaIni: String? = null,
        horaFin: String? = null,
        lat: Float? = null,
        long: Float? = null
    ): Boolean {
        // Validar día si se proporciona
        if (dia != null) {
            val diasPermitidos = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
            if (dia !in diasPermitidos) return false
        }

        return try {
            // Primero obtenemos el horario actual
            val horarioActual = obtenerHorarioPorId(id) ?: return false

            // Creamos el horario actualizado usando la clase Horario existente
            val horarioActualizado = Horario(
                id = id,
                dia = dia ?: horarioActual.dia,
                hora_ini = horaIni ?: horarioActual.hora_ini,
                hora_fin = horaFin ?: horarioActual.hora_fin,
                idGrupo = horarioActual.idGrupo, // No se puede cambiar
                lat = lat ?: horarioActual.lat,
                long = long ?: horarioActual.long
            )

            supabase.from("Horario").update(horarioActualizado) {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            println("Error al editar horario: ${e.message}")
            false
        }
    }

    /**
     * Eliminar un horario
     */
    suspend fun eliminarHorario(id: Int): Boolean {
        return try {
            supabase.from("Horario").delete {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            println("Error al eliminar horario: ${e.message}")
            false
        }
    }

}
