package com.example.asistencia_acad.datos

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

// Data class para representar un alumno
@Serializable
data class Alumno(
    val id: Int? = null, // Nullable porque al crear puede ser generado automáticamente
    val created_at: String? = null, // Campo gestionado por Supabase
    val apellidoMaterno: String,
    val apellidoPaterno: String,
    val nombres: String,
    val telefono: String
)

/**
 * PATRÓN PROXY - RealService (Servicio Real)
 *
 * Esta clase proporciona la lógica de negocio real para gestionar alumnos.
 * Implementa la interfaz IAlumnoService para poder ser sustituida por un Proxy.
 */
class D_Alumno : IAlumnoService {
    private val supabase = SupabaseClient.instance

    /**
     * Función para crear un nuevo alumno en la base de datos
     * @param apellidoMaterno El apellido materno del alumno
     * @param apellidoPaterno El apellido paterno del alumno
     * @param nombres Los nombres del alumno
     * @param telefono El número telefónico del alumno
     * @return El alumno creado con su ID asignado por la BD
     */
    override suspend fun crearAlumno(apellidoMaterno: String, apellidoPaterno: String, nombres: String, telefono: String): Alumno? {
        try {
            val nuevoAlumno = Alumno(
                apellidoMaterno = apellidoMaterno,
                apellidoPaterno = apellidoPaterno,
                nombres = nombres,
                telefono = telefono
            )
            val response = supabase.postgrest["Alumno"].insert(nuevoAlumno)

            // Si la inserción fue exitosa, devolvemos el alumno creado
            return nuevoAlumno
        } catch (e: Exception) {
            // Manejo de errores básico
            println("Error al crear alumno: ${e.message}")
            return null
        }
    }

    /**
     * Obtener todos los alumnos de la base de datos
     */
    override suspend fun obtenerAlumnos(): List<Alumno> {
        return try {
            val response = supabase.postgrest["Alumno"].select().decodeList<Alumno>()
            response
        } catch (e: Exception) {
            println("Error al obtener alumnos: ${e.message}")
            emptyList()
        }
    }

    /**
     * Obtener un alumno por su ID
     * @param id El ID del alumno a buscar
     * @return El alumno encontrado o null si no existe
     */
    override suspend fun obtenerAlumnoPorId(id: Int): Alumno? {
        return try {
            val response = supabase.from("Alumno").select() {
                filter {
                    eq("id", id)
                }
            }.decodeSingle<Alumno>()
            response
        } catch (e: Exception) {
            println("Error al buscar alumno por ID: ${e.message}")
            null
        }
    }

    /**
     * Buscar un alumno por su teléfono
     * @param telefono El teléfono del alumno a buscar
     * @return El alumno encontrado o null si no existe
     */
    override suspend fun buscarAlumnoPorTelefono(telefono: String): Alumno? {
        return try {
            val response = supabase.from("Alumno").select() {
                filter {
                    eq("telefono", telefono)
                }
            }.decodeSingle<Alumno>()
            response
        } catch (e: Exception) {
            println("Error al buscar alumno por teléfono: ${e.message}")
            null
        }
    }

    /**
     * Editar un alumno existente en la base de datos
     * @param id El id del alumno a editar
     * @param nuevoApellidoMaterno El nuevo apellido materno del alumno (opcional)
     * @param nuevoApellidoPaterno El nuevo apellido paterno del alumno (opcional)
     * @param nuevosNombres Los nuevos nombres del alumno (opcional)
     * @param nuevoTelefono El nuevo teléfono del alumno (opcional)
     * @return true si la edición fue exitosa, false si hubo error
     */
    override suspend fun editarAlumno(
        id: Int,
        nuevoApellidoMaterno: String?,
        nuevoApellidoPaterno: String?,
        nuevosNombres: String?,
        nuevoTelefono: String?
    ): Boolean {
        return try {
            val updates = mutableMapOf<String, Any>()

            nuevoApellidoMaterno?.let { updates["apellidoMaterno"] = it }
            nuevoApellidoPaterno?.let { updates["apellidoPaterno"] = it }
            nuevosNombres?.let { updates["nombres"] = it }
            nuevoTelefono?.let { updates["telefono"] = it }

            if (updates.isEmpty()) return true // No hay cambios para realizar

            val response = supabase.from("Alumno").update(updates) {
                filter {
                    eq("id", id)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al editar alumno: ${e.message}")
            false
        }
    }

    /**
     * Eliminar un alumno de la base de datos
     * @param id El id del alumno a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    override suspend fun eliminarAlumno(id: Int): Boolean {
        return try {
            val response = supabase.from("Alumno").delete {
                filter {
                    eq("id", id)
                }
            }
            true
        } catch (e: Exception) {
            println("Error al eliminar alumno: ${e.message}")
            false
        }
    }
}
