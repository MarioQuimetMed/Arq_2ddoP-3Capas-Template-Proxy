package com.example.asistencia_acad.negocio

import com.example.asistencia_acad.datos.IGrupoService
import com.example.asistencia_acad.datos.GrupoProxy
import com.example.asistencia_acad.datos.Grupo

/**
 * Clase de negocio para gestionar Grupos
 * Implementa el patrón Template Method heredando de ValidadorBase
 *
 * PATRÓN PROXY - Cliente
 * Esta clase actúa como CLIENTE del patrón Proxy.
 * Trabaja con la interfaz IGrupoService, permitiendo que se le pase
 * tanto un Proxy como un servicio real de manera transparente.
 */
class N_Grupo : ValidadorBase() {
    // El cliente trabaja con la INTERFAZ, no con la implementación concreta
    private val grupoService: IGrupoService = GrupoProxy()

    /**
     * Implementación del Hook Method del patrón Template Method
     * Define las reglas de validación específicas para la entidad Grupo
     */
    override fun validarReglasDominio(datos: Array<out Pair<String, Any?>>) {
        datos.forEach { (nombre, valor) ->
            when (nombre) {
                "nombre" -> {
                    validarLongitudTexto(valor as String, 2, 100, "nombre del grupo")
                }
                "idMateria" -> {
                    validarIdPositivo(valor as Int, "materia")
                }
                "id" -> {
                    validarIdPositivo(valor as Int, "grupo")
                }
            }
        }
    }

    /**
     * Valida y crea un nuevo grupo
     * @param nombre El nombre del grupo a crear
     * @param idMateria El ID de la materia asociada al grupo
     * @return El grupo creado o null si hubo error
     */
    suspend fun crearGrupo(nombre: String, idMateria: Int): Grupo? {
        // Usar el Template Method para validar
        validarYEjecutar(
            "nombre" to nombre,
            "idMateria" to idMateria
        )

        // Si pasa las validaciones, crear el grupo usando el servicio (a través del Proxy)
        return grupoService.crearGrupo(nombre, idMateria)
    }

    /**
     * Obtiene todos los grupos de la base de datos
     */
    suspend fun obtenerGrupos(): List<Grupo> {
        return grupoService.obtenerGrupos()
    }

    /**
     * Obtiene grupos asociados a una materia específica
     * @param idMateria El ID de la materia para filtrar los grupos
     */
    suspend fun obtenerGruposPorMateria(idMateria: Int): List<Grupo> {
        validarYEjecutar("idMateria" to idMateria)
        return grupoService.obtenerGruposPorMateria(idMateria)
    }

    suspend fun existeGrupo(idQr: String): Int{
        return grupoService.existeGrupo(idQr)
    }

    /**
     * Edita un grupo existente en la base de datos
     * @param id El id del grupo a editar
     * @param nuevoNombre El nuevo nombre del grupo
     * @param nuevoIdMateria El nuevo ID de la materia (opcional)
     * @return true si la edición fue exitosa, false si hubo error
     */
    suspend fun editarGrupo(id: Int, nuevoNombre: String, nuevoIdMateria: Int? = null): Boolean {
        // Construir datos a validar dinámicamente
        val datosAValidar = mutableListOf<Pair<String, Any?>>(
            "id" to id,
            "nombre" to nuevoNombre
        )
        nuevoIdMateria?.let { datosAValidar.add("idMateria" to it) }

        // Usar el Template Method para validar
        validarYEjecutar(*datosAValidar.toTypedArray())

        return grupoService.editarGrupo(id, nuevoNombre, nuevoIdMateria)
    }


    /**
     * Elimina un grupo de la base de datos
     * @param id El id del grupo a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarGrupo(id: Int): Boolean {
        validarYEjecutar("id" to id)
        return grupoService.eliminarGrupo(id)
    }

}
