package com.example.asistencia_acad.presentacion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.asistencia_acad.datos.Grupo
import com.example.asistencia_acad.datos.Horario
import com.example.asistencia_acad.datos.Materia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HorarioUiState(
    val materias: List<Materia> = emptyList(),
    val grupos: List<Grupo> = emptyList(),
    val horarios: List<Horario> = emptyList(),
    val materiaSeleccionada: Materia? = null,
    val grupoSeleccionado: Grupo? = null,
    val isLoading: Boolean = false,
    val showCrearForm: Boolean = false,
    val showEditarForm: Boolean = false,
    val horarioEnEdicion: Horario? = null,
    val diaSeleccionado: String = "Lunes",
    val horaInicio: String = "07:00",
    val horaFin: String = "09:00",
    val latitud: Float = 0f,
    val longitud: Float = 0f,
    val tieneUbicacion: Boolean = false,
    val error: String? = null
)

class HorarioViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val pHorario = P_Horario()

    // Keys para SavedStateHandle
    private companion object {
        const val KEY_MATERIA_ID = "materia_id"
        const val KEY_MATERIA_NOMBRE = "materia_nombre"
        const val KEY_GRUPO_ID = "grupo_id"
        const val KEY_GRUPO_NOMBRE = "grupo_nombre"
        const val KEY_DIA_SELECCIONADO = "dia_seleccionado"
        const val KEY_HORA_INICIO = "hora_inicio"
        const val KEY_HORA_FIN = "hora_fin"
        const val KEY_LATITUD = "latitud"
        const val KEY_LONGITUD = "longitud"
        const val KEY_TIENE_UBICACION = "tiene_ubicacion"
        const val KEY_SHOW_CREAR_FORM = "show_crear_form"
        const val KEY_SHOW_EDITAR_FORM = "show_editar_form"
    }

    private val _uiState = MutableStateFlow(HorarioUiState())
    val uiState: StateFlow<HorarioUiState> = _uiState.asStateFlow()

    init {
        cargarMaterias()
        restaurarEstado()
    }

    private fun restaurarEstado() {
        // Restaurar datos del formulario desde SavedStateHandle
        val materiaId = savedStateHandle.get<Int>(KEY_MATERIA_ID)
        val materiaNombre = savedStateHandle.get<String>(KEY_MATERIA_NOMBRE)
        val grupoId = savedStateHandle.get<Int>(KEY_GRUPO_ID)
        val grupoNombre = savedStateHandle.get<String>(KEY_GRUPO_NOMBRE)

        _uiState.update { currentState ->
            currentState.copy(
                diaSeleccionado = savedStateHandle.get<String>(KEY_DIA_SELECCIONADO) ?: "Lunes",
                horaInicio = savedStateHandle.get<String>(KEY_HORA_INICIO) ?: "07:00",
                horaFin = savedStateHandle.get<String>(KEY_HORA_FIN) ?: "09:00",
                latitud = savedStateHandle.get<Float>(KEY_LATITUD) ?: 0f,
                longitud = savedStateHandle.get<Float>(KEY_LONGITUD) ?: 0f,
                tieneUbicacion = savedStateHandle.get<Boolean>(KEY_TIENE_UBICACION) ?: false,
                showCrearForm = savedStateHandle.get<Boolean>(KEY_SHOW_CREAR_FORM) ?: false,
                showEditarForm = savedStateHandle.get<Boolean>(KEY_SHOW_EDITAR_FORM) ?: false,
                materiaSeleccionada = if (materiaId != null && materiaNombre != null) {
                    Materia(id = materiaId, nombre = materiaNombre)
                } else null,
                grupoSeleccionado = if (grupoId != null && grupoNombre != null) {
                    Grupo(id = grupoId, nombre = grupoNombre, idMateria = materiaId ?: 0 , idQr = null)
                } else null
            )
        }

        // Si hay materia y grupo seleccionados, cargar sus datos
        val materia = _uiState.value.materiaSeleccionada
        val grupo = _uiState.value.grupoSeleccionado

        if (materia != null) {
            cargarGruposPorMateria(materia.id!!)
            if (grupo != null) {
                cargarHorariosPorGrupo(grupo.id!!)
            }
        }
    }

    private fun guardarEstado() {
        val state = _uiState.value

        // Guardar materia
        state.materiaSeleccionada?.let { materia ->
            savedStateHandle[KEY_MATERIA_ID] = materia.id
            savedStateHandle[KEY_MATERIA_NOMBRE] = materia.nombre
        }

        // Guardar grupo
        state.grupoSeleccionado?.let { grupo ->
            savedStateHandle[KEY_GRUPO_ID] = grupo.id
            savedStateHandle[KEY_GRUPO_NOMBRE] = grupo.nombre
        }

        // Guardar datos del formulario
        savedStateHandle[KEY_DIA_SELECCIONADO] = state.diaSeleccionado
        savedStateHandle[KEY_HORA_INICIO] = state.horaInicio
        savedStateHandle[KEY_HORA_FIN] = state.horaFin
        savedStateHandle[KEY_LATITUD] = state.latitud
        savedStateHandle[KEY_LONGITUD] = state.longitud
        savedStateHandle[KEY_TIENE_UBICACION] = state.tieneUbicacion
        savedStateHandle[KEY_SHOW_CREAR_FORM] = state.showCrearForm
        savedStateHandle[KEY_SHOW_EDITAR_FORM] = state.showEditarForm
    }

    fun setMateria(materia: Materia) {
        _uiState.update { currentState ->
            currentState.copy(
                materiaSeleccionada = materia,
                grupoSeleccionado = null, // Resetear grupo si cambió la materia
                horarios = emptyList(),
                showCrearForm = false
            )
        }
        guardarEstado()
        cargarGruposPorMateria(materia.id!!)
    }

    fun setGrupo(grupo: Grupo) {
        _uiState.update { currentState ->
            currentState.copy(
                grupoSeleccionado = grupo,
                showCrearForm = false
            )
        }
        guardarEstado()
        cargarHorariosPorGrupo(grupo.id!!)
    }

    fun setDia(dia: String) {
        _uiState.update { it.copy(diaSeleccionado = dia) }
        guardarEstado()
    }

    fun setHoraInicio(hora: String) {
        _uiState.update { it.copy(horaInicio = hora) }
        guardarEstado()
    }

    fun setHoraFin(hora: String) {
        _uiState.update { it.copy(horaFin = hora) }
        guardarEstado()
    }

    fun setUbicacion(lat: Float, lng: Float) {
        _uiState.update {
            it.copy(
                latitud = lat,
                longitud = lng,
                tieneUbicacion = true
            )
        }
        guardarEstado()
    }

    fun mostrarFormulario(mostrar: Boolean) {
        _uiState.update { it.copy(showCrearForm = mostrar) }
    }

    fun limpiarUbicacion() {
        _uiState.update {
            it.copy(
                latitud = 0f,
                longitud = 0f,
                tieneUbicacion = false
            )
        }
    }

    fun resetearFormulario() {
        _uiState.update {
            it.copy(
                showCrearForm = false,
                diaSeleccionado = "Lunes",
                horaInicio = "07:00",
                horaFin = "09:00",
                latitud = 0f,
                longitud = 0f,
                tieneUbicacion = false
            )
        }
    }

    fun crearHorario() {
        val currentState = _uiState.value
        if (currentState.grupoSeleccionado == null || !currentState.tieneUbicacion) {
            _uiState.update { it.copy(error = "Faltan datos para crear el horario") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val resultado = pHorario.crearHorario(
                    currentState.diaSeleccionado,
                    currentState.horaInicio,
                    currentState.horaFin,
                    currentState.grupoSeleccionado.id!!,
                    currentState.latitud,
                    currentState.longitud
                )

                if (resultado != null) {
                    // Recargar horarios y resetear formulario
                    cargarHorariosPorGrupo(currentState.grupoSeleccionado.id!!)
                    resetearFormulario()
                    _uiState.update { it.copy(error = null) }
                } else {
                    _uiState.update { it.copy(error = "Error al crear horario") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error: ${e.message}") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun eliminarHorario(horarioId: Int) {
        viewModelScope.launch {
            try {
                val resultado = pHorario.eliminarHorario(horarioId)
                if (resultado) {
                    // Recargar horarios del grupo actual
                    _uiState.value.grupoSeleccionado?.let { grupo ->
                        cargarHorariosPorGrupo(grupo.id!!)
                    }
                } else {
                    _uiState.update { it.copy(error = "Error al eliminar horario") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error: ${e.message}") }
            }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    // Método para preparar la navegación al mapa manteniendo el estado
    fun prepararNavegacionMapa(): Triple<Float, Float, String> {
        val currentState = _uiState.value
        return Triple(currentState.latitud, currentState.longitud, "horario_nuevo")
    }

    // Método para restaurar la ubicación cuando se regresa del mapa
    fun procesarUbicacionDelMapa(lat: Float?, lng: Float?) {
        if (lat != null && lng != null) {
            setUbicacion(lat, lng)
        }
    }

    // NUEVOS MÉTODOS PARA EDITAR HORARIO

    /**
     * Inicia la edición de un horario existente
     */
    fun iniciarEdicionHorario(horario: Horario) {
        _uiState.update { currentState ->
            currentState.copy(
                showEditarForm = true,
                showCrearForm = false,
                horarioEnEdicion = horario,
                diaSeleccionado = horario.dia,
                horaInicio = horario.hora_ini,
                horaFin = horario.hora_fin,
                latitud = horario.lat,
                longitud = horario.long,
                tieneUbicacion = true
            )
        }
    }

    /**
     * Cancela la edición y resetea el formulario
     */
    fun cancelarEdicion() {
        _uiState.update {
            it.copy(
                showEditarForm = false,
                horarioEnEdicion = null,
                diaSeleccionado = "Lunes",
                horaInicio = "07:00",
                horaFin = "09:00",
                latitud = 0f,
                longitud = 0f,
                tieneUbicacion = false
            )
        }
    }

    /**
     * Guarda los cambios del horario editado
     */
    fun guardarEdicionHorario() {
        val currentState = _uiState.value
        val horarioEnEdicion = currentState.horarioEnEdicion

        if (horarioEnEdicion == null || !currentState.tieneUbicacion) {
            _uiState.update { it.copy(error = "Faltan datos para editar el horario") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val resultado = pHorario.editarHorario(
                    id = horarioEnEdicion.id!!,
                    dia = currentState.diaSeleccionado,
                    horaIni = currentState.horaInicio,
                    horaFin = currentState.horaFin,
                    lat = currentState.latitud,
                    long = currentState.longitud
                )

                if (resultado) {
                    // Recargar horarios del grupo y cancelar edición
                    currentState.grupoSeleccionado?.let { grupo ->
                        cargarHorariosPorGrupo(grupo.id!!)
                    }
                    cancelarEdicion()
                    _uiState.update { it.copy(error = null) }
                } else {
                    _uiState.update { it.copy(error = "Error al editar horario") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error: ${e.message}") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun cargarMaterias() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val materias = pHorario.obtenerMaterias()
                _uiState.update {
                    it.copy(
                        materias = materias,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Error al cargar materias: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun cargarGruposPorMateria(materiaId: Int) {
        viewModelScope.launch {
            try {
                val grupos = pHorario.obtenerGruposPorMateria(materiaId)
                _uiState.update { it.copy(grupos = grupos) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al cargar grupos: ${e.message}") }
            }
        }
    }

    private fun cargarHorariosPorGrupo(grupoId: Int) {
        viewModelScope.launch {
            try {
//                val todosHorarios = pHorario.obtenerHorarios()
                val todosHorarios = pHorario.obtenerHorariosPorGrupo(grupoId)
                _uiState.update {
                    it.copy(
                        horarios = todosHorarios,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al cargar horarios: ${e.message}") }
            }
        }
    }
}
