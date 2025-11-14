package com.example.asistencia_acad.negocio

import com.example.asistencia_acad.datos.Alumno
import com.example.asistencia_acad.datos.D_Asistencia
import com.example.asistencia_acad.datos.Asistencia
import com.example.asistencia_acad.datos.Horario
import android.location.Location
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.TimeZone

class N_Asistencia {
    private val dAsistencia = D_Asistencia()
    private val nAsignacion = N_Asignacion()
    private val nHorario = N_Horario()
    private val nAlumno = N_Alumno()
    // Crear asistencia con validaciones estrictas
    suspend fun crearAsistencia(
        estado: String,
        fecha: String,
        idTelefono: String,
        idAlumno: Int,
        idHorario: Int
    ): Asistencia? {
        validarDatos(estado, fecha, idTelefono, idAlumno, idHorario)

        return dAsistencia.crearAsistencia(estado, fecha, idTelefono, idAlumno, idHorario)
    }

    suspend fun regristarAsistenciaAlumno(idAlumno: Int, idHorario: Int,idTelefono:String): Boolean{
        var fecha = obtenerFechaActual()
        validarDatos("Presente", fecha, idTelefono, idAlumno, idHorario)
        return dAsistencia.regristarAsistenciaAlumno(idAlumno, idHorario,idTelefono, fecha)
    }

    // Obtener todas las asistencias
    suspend fun obtenerAsistencias(): List<Asistencia> {
        return dAsistencia.obtenerAsistencias()
    }

    // Editar asistencia con validaciones solo para campos no nulos
    suspend fun editarAsistencia(
        id: Int,
        estado: String? = null,
        fecha: String? = null,
        idTelefono: String? = null,
        idAlumno: Int? = null,
        idHorario: Int? = null
    ): Boolean {
        validarId(id)
        validarDatos(estado, fecha, idTelefono, idAlumno, idHorario)
        return dAsistencia.editarAsistencia(id, estado, fecha, idTelefono, idAlumno, idHorario)
    }


    // Validaciones para editar (solo si el campo no es nulo)
    private fun validarDatos(
        estado: String?,
        fecha: String?,
        idTelefono: String?,
        idAlumno: Int?,
        idHorario: Int?
    ) {
        if (estado != null && estado.isEmpty()) throw IllegalArgumentException("El estado es obligatorio")
        if (fecha != null && fecha.isEmpty()) throw IllegalArgumentException("La fecha es obligatoria")
        if (idTelefono != null && idTelefono.isEmpty()) throw IllegalArgumentException("El idTelefono es obligatorio")
        if (idAlumno != null && idAlumno <= 0) throw IllegalArgumentException("El ID del alumno debe ser un número positivo")
        if (idHorario != null && idHorario <= 0) throw IllegalArgumentException("El ID del horario debe ser un número positivo")
    }

    suspend fun obtenerListaDeAlumnosPorGrupo(idGrupo: Int, idHorario : Int): List<Alumno> {
        validarId(idGrupo)
        var idsAlumnos = nAsignacion.obtenerListaAlumnosPorGrupo(idGrupo)
        var fecha = obtenerFechaActual()
        var idsAlumnosNoPresentes = dAsistencia.obtenerListaDeAlumnosNoPresentes(idsAlumnos, idHorario, fecha)
            var alumnos = mutableListOf<Alumno>()
        for (idAlumno in idsAlumnosNoPresentes) {
            val alumno = nAlumno.obtenerAlumnoPorId(idAlumno)
            if (alumno != null) {
                alumnos.add(alumno)
            }
        }
        return alumnos
    }


    //Metodo para saber si el telefono ya marco una asistencia si lo marca true, si no marco false
    suspend fun idTelefonoMarcado(horario : Horario,idTelefono : String): Boolean{
        val fecha = obtenerFechaActual()
        return dAsistencia.idTelefonoMarcado(horario , idTelefono, fecha)
    }

    // Convertida a función suspendida para usar withContext
    private suspend fun obtenerFechaActual(): String {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val zonaHoraria = TimeZone.getDefault().id
                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("http://worldtimeapi.org/api/timezone/$zonaHoraria")
                    .build()
                val response = client.newCall(request).execute()
                if (!response.isSuccessful) throw Exception("No se pudo obtener la fecha de internet")
                val json = JSONObject(response.body?.string() ?: throw Exception("Respuesta vacía"))
                val fechaHora = json.getString("datetime") // Ejemplo: 2024-06-07T15:23:45.123456-05:00
                fechaHora.substring(0, 10) // yyyy-MM-dd
            } catch (e: Exception) {
                // Si hay un error al obtener la fecha de internet, usar la fecha local como fallback
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            }
        }
    }

    suspend fun obtenerLista(grupoId:Int , idTelefono: String ,lat : Float, long : Float): Pair<List<Alumno>, Int> {
        val horario = nHorario.estaEnDiaHorario(grupoId)
        if (idTelefonoMarcado(horario!!, idTelefono)) {
            // Este teléfono ya marcó su asistencia así que no podrá obtener la lista para marcar
                throw IllegalArgumentException("Ya marcaste tu asistencia para este horario")
        } else {
            // Este teléfono no marcó su asistencia así que podrá obtener la lista para marcar
            if(!estaCercaUbicacion(lat,long,horario!!)){
                throw IllegalArgumentException("Estas fuera del rango permitido para marcar asistencia")
            }
            var alumnos = obtenerListaDeAlumnosPorGrupo(grupoId, horario.id!!)
            return Pair(alumnos, horario.id!!)

        }
    }

    private fun estaCercaUbicacion(lat:Float , long: Float , horario : Horario):Boolean{
        val metros = calcularDistancia(lat.toDouble(), long.toDouble(), horario.lat.toDouble(), horario.long.toDouble())
        return metros <= 50 // Si la distancia es menor o igual a 100 metros,
    }

    private fun calcularDistancia(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val result = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, result)
        return result[0] // Retorna la distancia en metros
    }

    private fun validarId(id: Int) {
        if (id <= 0) throw IllegalArgumentException("El ID debe ser un número positivo")
    }

    // Nuevos métodos para la funcionalidad de asistencia del docente

    /**
     * Obtiene las asistencias de un grupo específico en una fecha específica
     */
    suspend fun obtenerAsistenciasPorGrupoYFecha(idGrupo: Int, fecha: String): List<Asistencia> {
        validarId(idGrupo)
        if (fecha.isEmpty()) throw IllegalArgumentException("La fecha es obligatoria")
        val idsHorario = nHorario.obtenerHorariosPorGrupo(idGrupo)
        return dAsistencia.obtenerAsistenciasPorGrupoYFecha(idsHorario, fecha)
    }

    /**
     * Obtiene las fechas de clases de un grupo (basado en los horarios del grupo)
     * Genera fechas desde hace 30 días hasta hoy para cada día de la semana que tiene horario
     */
    suspend fun obtenerFechasDeClasesPorGrupo(idGrupo: Int): List<String> {
        validarId(idGrupo)
        val horarios = nHorario.obtenerHorariosPorGrupo(idGrupo)
        val fechasClases = mutableSetOf<String>()

        // Obtener días de la semana que tienen horario
        val diasConHorario = horarios.map { it.dia }.distinct()

        // Generar fechas de los últimos 30 días que coincidan con los días de horario
        val fechaActual = java.time.LocalDate.now()
        for (i in 0..30) {
            val fecha = fechaActual.minusDays(i.toLong())
            val nombreDia = obtenerNombreDia(fecha.dayOfWeek.value)

            if (diasConHorario.contains(nombreDia)) {
                fechasClases.add(fecha.toString()) // formato yyyy-MM-dd
            }
        }
        return fechasClases.sorted().reversed() // Más recientes primero
    }

    /**
     * Convierte el número del día de la semana al nombre en español
     */
    private fun obtenerNombreDia(diaSemana: Int): String {
        return when (diaSemana) {
            1 -> "Lunes"
            2 -> "Martes"
            3 -> "Miércoles"
            4 -> "Jueves"
            5 -> "Viernes"
            6 -> "Sábado"
            7 -> "Domingo"
            else -> ""
        }
    }
}
