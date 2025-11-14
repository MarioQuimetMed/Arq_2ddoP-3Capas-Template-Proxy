package com.example.asistencia_acad.negocio
import com.example.asistencia_acad.datos.D_Horario
import com.example.asistencia_acad.datos.Horario
import java.util.TimeZone

class N_Horario {
    private val dHorario = D_Horario()

    /**
     * Valida y crea un nuevo horario
     * @param dia Día de la semana (solo puede ser "Lunes" a "Sábado")
     * @param horaIni Hora de inicio
     * @param horaFin Hora de finalización
     * @param idGrupo ID del grupo al que pertenece este horario
     * @param lat Latitud de la ubicación del aula
     * @param long Longitud de la ubicación del aula
     * @return El horario creado o null si hubo error
     */
    suspend fun crearHorario(
        dia: String,
        horaIni: String,
        horaFin: String,
        idGrupo: Int,
        lat: Float,
        long: Float
    ): Horario? {
        // Validaciones de negocio
        validarDia(dia)
        validarHorario(horaIni, horaFin)
        validarIdGrupo(idGrupo)
        validarCoordenadas(lat, long)

        // Si pasa todas las validaciones, crear el horario
        return dHorario.crearHorario(dia, horaIni, horaFin, idGrupo, lat, long)
    }

    /**
     * Obtiene todos los horarios de la base de datos
     */
    suspend fun obtenerHorarios(): List<Horario> {
        return dHorario.obtenerHorarios()
    }

    suspend fun obtenerHorariosPorGrupo(idGrupo: Int): List<Horario> {
        return dHorario.obtenerHorariosPorGrupo(idGrupo)
    }

    /**
     * Edita un horario existente
     * @param id ID del horario a editar
     * @param dia Día de la semana (opcional)
     * @param horaIni Hora de inicio (opcional)
     * @param horaFin Hora de finalización (opcional)
     * @param lat Latitud de la ubicación del aula (opcional)
     * @param long Longitud de la ubicación del aula (opcional)
     * @return true si la edición fue exitosa, false si hubo error
     */
    suspend fun editarHorario(
        id: Int,
        dia: String? = null,
        horaIni: String? = null,
        horaFin: String? = null,
        lat: Float? = null,
        long: Float? = null
    ): Boolean {
        // Validaciones de negocio
        validarDatos(id, dia ?: "", horaIni ?: "", horaFin ?: "", lat ?: 0f, long ?: 0f)
        // Si pasa todas las validaciones, editar el horario
        return dHorario.editarHorario(id, dia, horaIni, horaFin, lat, long)
    }

    private fun validarDatos(
        id: Int,
        dia: String,
        horaIni: String,
        horaFin: String,
        lat: Float,
        long: Float
    ) {
        if (id <= 0) {
            throw IllegalArgumentException("El ID del horario debe ser un número positivo")
        }
        if (dia != null) {
            validarDia(dia)
        }

        if (horaIni != null && horaFin != null) {
            validarHorario(horaIni, horaFin)
        }

        if (lat != null && long != null) {
            validarCoordenadas(lat, long)
        }
    }

    /**
     * Elimina un horario específico
     * @param id ID del horario a eliminar
     * @return true si la eliminación fue exitosa, false si hubo error
     */
    suspend fun eliminarHorario(id: Int): Boolean {
        return dHorario.eliminarHorario(id)
    }

    suspend fun estaEnDiaHorario(idGrupo: Int): Horario? {
        val zonaHoraria = TimeZone.getDefault().id
        val hora =
            java.time.LocalTime.now(java.time.ZoneId.of(zonaHoraria)).toString().substring(0, 5)
        val diaActual =
            when (java.time.LocalDate.now(java.time.ZoneId.of(zonaHoraria)).dayOfWeek.value) {
                1 -> "Lunes"
                2 -> "Martes"
                3 -> "Miércoles"
                4 -> "Jueves"
                5 -> "Viernes"
                6 -> "Sábado"
                7 -> "Domingo"
                else -> throw IllegalStateException("Día de la semana inválido")
            }

        val horarios = dHorario.obtenerHorariosPorGrupo(idGrupo)

        // Buscar el horario que coincida con el día actual
        val horarioDelDia = horarios.find { it.dia == diaActual }

        if (horarioDelDia != null) {
            val horaIni = horarioDelDia.hora_ini
            val horaFin = horarioDelDia.hora_fin

            //validar que la hora estre entre el horario
            if (hora >= horaIni && hora <= horaFin) {
                return horarioDelDia
            } else {
                throw IllegalArgumentException("No estás en el horario establecido")
            }
        } else {
            throw IllegalArgumentException("No estás en el día establecido")
        }
    }


    /**
     * Valida que el día sea uno de los permitidos (de "Lunes" a "Sábado")
     * @param dia Día a validar
     * @throws IllegalArgumentException si el día no es válido
     */
    private fun validarDia(dia: String) {
        val diasPermitidos =
            listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
        if (dia !in diasPermitidos) {
            throw IllegalArgumentException("El día debe ser entre Lunes y Sábado")
        }
    }

    /**
     * Valida que las horas sean correctas  que la hora fin sea posterior a la hora inicio
     * @param horaIni Hora de inicio en formato HH:MM
     * @param horaFin Hora de fin en formato HH:MM
     * @throws IllegalArgumentException si las horas no son válidas
     */


    private fun validarHorario(horaIni: String, horaFin: String) {
        val regexHora = Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")

        if (!horaIni.matches(regexHora)) {
            throw IllegalArgumentException("El formato de hora inicial no es válido. Use HH:MM")
        }

        if (!horaFin.matches(regexHora)) {
            throw IllegalArgumentException("El formato de hora final no es válido. Use HH:MM")
        }

        // Comparar horas para verificar que hora fin es posterior a hora inicio
        val (horaIniHora, horaIniMin) = horaIni.split(":").map { it.toInt() }
        val (horaFinHora, horaFinMin) = horaFin.split(":").map { it.toInt() }

        val iniTotal = horaIniHora * 60 + horaIniMin
        val finTotal = horaFinHora * 60 + horaFinMin

        if (finTotal <= iniTotal) {
            throw IllegalArgumentException("La hora de finalización debe ser posterior a la hora de inicio")
        }
    }

    /**
     * Valida que el ID del grupo sea un número positivo
     * @param idGrupo ID del grupo a validar
     * @throws IllegalArgumentException si el ID no es válido
     */
    private fun validarIdGrupo(idGrupo: Int) {
        if (idGrupo <= 0) {
            throw IllegalArgumentException("El ID del grupo debe ser un número positivo")
        }
    }

    /**
     * Valida que las coordenadas sean válidas
     * @param lat Latitud (-90 a 90)
     * @param long Longitud (-180 a 180)
     * @throws IllegalArgumentException si las coordenadas no son válidas
     */
    private fun validarCoordenadas(lat: Float, long: Float) {
        if (lat < -90 || lat > 90) {
            throw IllegalArgumentException("La latitud debe estar entre -90 y 90")
        }

        if (long < -180 || long > 180) {
            throw IllegalArgumentException("La longitud debe estar entre -180 y 180")
        }
    }
}
