package com.example.asistencia_acad.negocio

import com.example.asistencia_acad.datos.D_Asignacion
import com.example.asistencia_acad.datos.Asignacion

class N_Asignacion {
    private val dAsignacion = D_Asignacion()

    /**
     * Valida y crea una nueva inscripción de un alumno en un grupo
     * @param idGrupo El ID del grupo al que se inscribe el alumno
     * @param idAlumno El ID del alumno que se inscribe
     * @return La inscripción creada o null si hubo error
     */
    suspend fun crearAsignacion(idGrupo: Int, idAlumno: Int): Asignacion? {
        // Validaciones de negocio
        validarIdGrupo(idGrupo)
        validarIdAlumno(idAlumno)

        // Validar que el alumno no esté ya inscrito en este grupo
        if (dAsignacion.existeAsignacion(idGrupo, idAlumno)) {
            throw IllegalArgumentException("El alumno ya está inscrito en este grupo")
        }

        // Si pasa todas las validaciones, crear la inscripción
        return dAsignacion.crearAsignacion(idGrupo, idAlumno)
    }

    /**
     * Obtiene todas las inscripciones de la base de datos
     */
    suspend fun obtenerAsignacion(): List<Asignacion> {
        return dAsignacion.obtenerAsignaciones()
    }

    suspend fun obtenerListaAlumnosPorGrupo(idGrupo : Int): List<Int> {
        return dAsignacion.obtenerListaAlumnosPorGrupo(idGrupo)
    }

    /**
     * Elimina una inscripción específica de un alumno en un grupo
     * @param idGrupo El ID del grupo
     * @param idAlumno El ID del alumno
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarAsignacion(idGrupo: Int, idAlumno: Int): Boolean {
        validarIdGrupo(idGrupo)
        validarIdAlumno(idAlumno)

        // Verificar que la inscripción exista antes de intentar eliminarla
        if (!dAsignacion.existeAsignacion(idGrupo, idAlumno)) {
            throw IllegalArgumentException("No existe una inscripción para este alumno en este grupo")
        }

        return dAsignacion.eliminarAsignacion(idGrupo, idAlumno)
    }
    /**
     * Valida que el ID del grupo sea un número positivo
     * @param idGrupo El ID del grupo a validar
     * @throws IllegalArgumentException si el ID no es válido
     */
    private fun validarIdGrupo(idGrupo: Int) {
        if (idGrupo <= 0) {
            throw IllegalArgumentException("El ID del grupo debe ser un número positivo")
        }
    }

    /**
     * Valida que el ID del alumno sea un número positivo
     * @param idAlumno El ID del alumno a validar
     * @throws IllegalArgumentException si el ID no es válido
     */
    private fun validarIdAlumno(idAlumno: Int) {
        if (idAlumno <= 0) {
            throw IllegalArgumentException("El ID del alumno debe ser un número positivo")
        }
    }
}
