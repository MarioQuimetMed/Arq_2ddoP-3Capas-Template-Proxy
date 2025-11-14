package com.example.asistencia_acad.datos

/**
 * PATRÓN PROXY - ServiceInterface
 *
 * Esta interfaz declara las operaciones del servicio.
 * Tanto el Proxy como el Servicio Real deben implementar esta interfaz,
 * permitiendo que el cliente trabaje con ambos de manera transparente.
 */
interface IAlumnoService {
    suspend fun crearAlumno(
        apellidoMaterno: String,
        apellidoPaterno: String,
        nombres: String,
        telefono: String
    ): Alumno?

    suspend fun obtenerAlumnos(): List<Alumno>

    suspend fun obtenerAlumnoPorId(id: Int): Alumno?

    suspend fun buscarAlumnoPorTelefono(telefono: String): Alumno?

    suspend fun editarAlumno(
        id: Int,
        nuevoApellidoMaterno: String?,
        nuevoApellidoPaterno: String?,
        nuevosNombres: String?,
        nuevoTelefono: String?
    ): Boolean

    suspend fun eliminarAlumno(id: Int): Boolean
}

