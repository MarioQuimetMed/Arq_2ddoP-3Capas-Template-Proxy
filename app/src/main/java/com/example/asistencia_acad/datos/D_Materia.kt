package com.example.asistencia_acad.datos

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import java.lang.reflect.Array.set

// Data class para representar una materia
@Serializable
data class Materia(
    val id: Int? = null, // Nullable porque al crear puede ser generado automáticamente
    val nombre: String
)

class D_Materia {
    private val supabase = SupabaseClient.instance

    /**
     * Función para crear una nueva materia en la base de datos asda ds
     * @param nombre El nombre de la materia a crear
     * @return La materia creada con su ID asignado por la BD
     */
    suspend fun crearMateria(nombre: String): Materia? {
        try {
            val nuevaMateria = Materia(nombre = nombre)
            val response = supabase.postgrest["Materia"].insert(nuevaMateria)

            // Si la inserción fue exitosa, devolvemos la materia creada
            return nuevaMateria
        } catch (e: Exception) {
            // Manejo de errores uwu
            println("Error al crear materia: ${e.message}")
            return null
        }
    }

    /**
     * Obtener todas las materias de la base de datos
     */
    suspend fun obtenerMaterias(): List<Materia> {
        return try {
            val response = supabase.postgrest["Materia"].select().decodeList<Materia>()
            response
        } catch (e: Exception) {
            println("Error al obtener materias: ${e.message}")
            emptyList()
        }
    }

    /**
     * Editar una materia existente en la base de datos
     * @param id El id de la materia a editar
     * @param nuevoNombre El nuevo nombre de la materia
     * @return true si la edición fue exitosa, false si hubo error
     */
    suspend fun editarMateria(id: Int, nuevoNombre: String): Boolean {
        return try {
            val response = supabase.from("Materia").update({
                set("nombre", nuevoNombre)
            }) {
                filter {
                    eq("id", id)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al editar materia: ${e.message}")
            false
        }
    }

    /**
     * Eliminar una materia de la base de datos
     * @param id El id de la materia a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarMateria(id: Int): Boolean {
        return try {
            val response = supabase.from("Materia").delete {
                filter {
                    eq("id", id)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al eliminar materia: ${e.message}")
            false
        }
    }

}
