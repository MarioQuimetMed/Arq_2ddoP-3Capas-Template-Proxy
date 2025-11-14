package com.example.asistencia_acad.negocio

import com.example.asistencia_acad.datos.IAlumnoService
import com.example.asistencia_acad.datos.AlumnoProxy
import com.example.asistencia_acad.datos.Alumno

/**
 * Clase de negocio para gestionar Alumnos
 * Implementa el patrón Template Method heredando de ValidadorBase
 *
 * PATRÓN PROXY - Cliente
 * Esta clase actúa como CLIENTE del patrón Proxy.
 * Trabaja con la interfaz IAlumnoService, permitiendo que se le pase
 * tanto un Proxy como un servicio real de manera transparente.
 */
class N_Alumno : ValidadorBase() {
    // El cliente trabaja con la INTERFAZ, no con la implementación concreta
    private val alumnoService: IAlumnoService = AlumnoProxy()

    /**
     * Implementación del Hook Method del patrón Template Method
     * Define las reglas de validación específicas para la entidad Alumno
     */
    override fun validarReglasDominio(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            when (nombre) {
                "apellidoMaterno", "apellidoPaterno", "nombres" -> {
                    validarLongitudTexto(valor as String, 2, 100, nombre)
                }
                "telefono" -> {
                    val telefono = valor as String
                    validarPatron(
                        telefono,
                        Regex("^[0-9+()-]{8,15}$"),
                        "Teléfono",
                        "Debe tener entre 8 y 15 caracteres y contener solo números y símbolos +()-"
                    )
                }
                "id" -> {
                    validarIdPositivo(valor as Int, "alumno")
                }
            }
        }
    }

    /**
     * Valida y crea un nuevo alumno
     * @param apellidoMaterno El apellido materno del alumno
     * @param apellidoPaterno El apellido paterno del alumno
     * @param nombres Los nombres del alumno
     * @param telefono El número de teléfono del alumno
     * @return El alumno creado o null si hubo error
     */
    suspend fun crearAlumno(apellidoMaterno: String, apellidoPaterno: String, nombres: String, telefono: String): Alumno? {
        // Usar el Template Method para validar
        validarYEjecutar(
            "apellidoMaterno" to apellidoMaterno,
            "apellidoPaterno" to apellidoPaterno,
            "nombres" to nombres,
            "telefono" to telefono
        )

        // Si pasa las validaciones, crear el alumno usando el servicio (a través del Proxy)
        return alumnoService.crearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono)
    }

    /**
     * Obtiene todos los alumnos de la base de datos
     */
    suspend fun obtenerAlumnos(): List<Alumno> {
        return alumnoService.obtenerAlumnos()
    }

    suspend fun obtenerAlumnoPorId(id: Int): Alumno? {
        return alumnoService.obtenerAlumnoPorId(id)
    }

    /**
     * Busca un alumno por su teléfono
     * @param telefono El teléfono del alumno a buscar
     * @return El alumno encontrado o null si no existe
     */
    suspend fun buscarAlumnoPorTelefono(telefono: String): Alumno? {
        validarYEjecutar("telefono" to telefono)
        return alumnoService.buscarAlumnoPorTelefono(telefono)
    }

    /**
     * Edita un alumno existente en la base de datos
     * @param id El id del alumno a editar
     * @param nuevoApellidoMaterno El nuevo apellido materno del alumno (opcional)
     * @param nuevoApellidoPaterno El nuevo apellido paterno del alumno (opcional)
     * @param nuevosNombres Los nuevos nombres del alumno (opcional)
     * @param nuevoTelefono El nuevo teléfono del alumno (opcional)
     * @return true si la edición fue exitosa, false si hubo error
     */
    suspend fun editarAlumno(
        id: Int,
        nuevoApellidoMaterno: String? = null,
        nuevoApellidoPaterno: String? = null,
        nuevosNombres: String? = null,
        nuevoTelefono: String? = null
    ): Boolean {
        // Construir datos a validar dinámicamente
        val datosAValidar = mutableListOf<Pair<String, Any?>>("id" to id)
        nuevoApellidoMaterno?.let { datosAValidar.add("apellidoMaterno" to it) }
        nuevoApellidoPaterno?.let { datosAValidar.add("apellidoPaterno" to it) }
        nuevosNombres?.let { datosAValidar.add("nombres" to it) }
        nuevoTelefono?.let { datosAValidar.add("telefono" to it) }

        // Usar el Template Method para validar
        validarYEjecutar(*datosAValidar.toTypedArray())

        return alumnoService.editarAlumno(id, nuevoApellidoMaterno, nuevoApellidoPaterno, nuevosNombres, nuevoTelefono)
    }

    /**
     * Elimina un alumno de la base de datos
     * @param id El id del alumno a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarAlumno(id: Int): Boolean {
        validarYEjecutar("id" to id)
        return alumnoService.eliminarAlumno(id)
    }

}
