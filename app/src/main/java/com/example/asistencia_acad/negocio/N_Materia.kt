package com.example.asistencia_acad.negocio

import com.example.asistencia_acad.datos.D_Materia
import com.example.asistencia_acad.datos.Materia

class N_Materia {
    private val dMateria = D_Materia()

    /**
     * Valida y crea una nueva materia
     * @param nombre El nombre de la materia a crear
     * @return La materia creada o null si hubo error
     */
    suspend fun crearMateria(nombre: String): Materia? {
        // Validaciones de negocio uwu
        validarMateria(nombre)
        // Si pasa las validaciones, crear la materia
        return dMateria.crearMateria(nombre)
    }

    private fun validarMateria(nombre: String){
        //validacion nashe
        if (nombre.isBlank()) {
            throw IllegalArgumentException("El nombre de la materia no puede estar vacío")
        }

        if (nombre.length < 2) {
            throw IllegalArgumentException("El nombre de la materia debe tener al menos 2 caracteres")
        }

        if (nombre.length > 100) {
            throw IllegalArgumentException("El nombre de la materia no puede exceder los 100 caracteres")
        }
    }

    /**
     * Obtiene todas las materias de la base de datos
     */
    suspend fun obtenerMaterias(): List<Materia> {
        return dMateria.obtenerMaterias()
    }

    /**
     * Edita una materia existente en la base de datos
     * @param id El id de la materia a editar
     * @param nuevoNombre El nuevo nombre de la materia
     * @return true si la edición fue exitosa, false si hubo error
     */
    suspend fun editarMateria(id: Int, nuevoNombre: String): Boolean {
        // Validaciones de negocio
        validarMateria(nuevoNombre)
        return dMateria.editarMateria(id, nuevoNombre)
    }

    /**
     * Elimina una materia de la base de datos
     * @param id El id de la materia a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarMateria(id: Int): Boolean {
        return dMateria.eliminarMateria(id)
    }
}
