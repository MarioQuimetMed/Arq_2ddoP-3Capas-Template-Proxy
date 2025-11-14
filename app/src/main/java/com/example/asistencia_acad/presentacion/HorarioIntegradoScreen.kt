package com.example.asistencia_acad.presentacion

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.asistencia_acad.datos.Grupo
import com.example.asistencia_acad.datos.Horario
import com.example.asistencia_acad.datos.Materia
import kotlinx.coroutines.launch

/**
 * Pantalla integrada para la gestión de horarios que incluye:
 * - Lista de grupos
 * - Detalles de horarios de un grupo
 * - Creación/edición de horarios
 */
@Composable
fun HorarioIntegradoScreen(
    pHorario: P_Horario,
    onGrupoSeleccionado: (grupoId: Int, grupoNombre: String, materiaNombre: String) -> Unit,
    onMapaRequested: (lat: Float, long: Float, origen: String) -> Unit,
    grupoId: Int = 0,
    grupoNombre: String = "",
    materiaNombre: String = "",
    mantenFormularioAbierto: Boolean = false,
    formularioState: FormularioHorarioState = FormularioHorarioState(),
    onFormularioChange: (FormularioHorarioState) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para manejar la navegación interna
    var mostrarListaGrupos by remember { mutableStateOf(grupoId == 0) }
    var grupoSeleccionadoId by remember { mutableStateOf(grupoId) }
    var grupoSeleccionadoNombre by remember { mutableStateOf(grupoNombre) }
    var materiaSeleccionadaNombre by remember { mutableStateOf(materiaNombre) }

    // Estados para los datos
    var grupos by remember { mutableStateOf<List<Grupo>>(emptyList()) }
    var materias by remember { mutableStateOf<List<Materia>>(emptyList()) }
    var horarios by remember { mutableStateOf<List<Horario>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true)    }

    // Estados para crear/editar horario - Ahora usa el estado compartido
    var showCrearHorarioForm by remember { mutableStateOf(mantenFormularioAbierto) }

    // Usamos el estado persistente del formulario
    var diaSeleccionado by remember(formularioState.diaSeleccionado) { mutableStateOf(formularioState.diaSeleccionado) }
    var horaInicio by remember(formularioState.horaInicio) { mutableStateOf(formularioState.horaInicio) }
    var horaFin by remember(formularioState.horaFin) { mutableStateOf(formularioState.horaFin) }

    // Observar la ubicación seleccionada desde el StateFlow de P_Horario
    val ubicacionSeleccionada by pHorario.ubicacionSeleccionada.collectAsStateWithLifecycle(null)

    // Valores de ubicación actuales
    var latitud by remember { mutableStateOf(0f) }
    var longitud by remember { mutableStateOf(0f) }
    var tieneUbicacion by remember { mutableStateOf(false) }

    // Actualizar el estado compartido del formulario cuando cambian los valores locales
    LaunchedEffect(diaSeleccionado, horaInicio, horaFin) {
        onFormularioChange(
            FormularioHorarioState(
                diaSeleccionado = diaSeleccionado,
                horaInicio = horaInicio,
                horaFin = horaFin
            )
        )
    }

    // Clave para el estado del formulario - Se usa para forzar que se mantenga entre navegaciones
    val formStateKey = remember { mutableStateOf(0) }

    // Efecto para mantener el formulario abierto cuando se regresa del mapa
    LaunchedEffect(mantenFormularioAbierto) {
        if (mantenFormularioAbierto && grupoSeleccionadoId > 0) {
            showCrearHorarioForm = true
        }
    }

    // Actualizar coordenadas cuando cambia la ubicación seleccionada
    LaunchedEffect(ubicacionSeleccionada) {
        ubicacionSeleccionada?.let { (lat, lng) ->
            latitud = lat
            longitud = lng
            tieneUbicacion = true

            // Asegurarnos que el formulario está abierto cuando vuelve con coordenadas
            if (grupoSeleccionadoId > 0) {
                showCrearHorarioForm = true
                // Incrementar la clave para forzar la preservación del estado
                formStateKey.value++
            }
        }
    }

    // Opciones de día para el dropdown
    val diasSemana = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

    // Cargar datos iniciales
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            materias = pHorario.obtenerMaterias()
            grupos = pHorario.obtenerGrupos()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al cargar datos: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            isLoading = false
        }
    }

    // Mapa para relacionar IDs de materias con sus nombres
    val materiasMap = remember(materias) {
        materias.associate { materia ->
            materia.id!! to materia.nombre
        }
    }

    // Cargar horarios si se ha seleccionado un grupo
    LaunchedEffect(grupoSeleccionadoId) {
        if (grupoSeleccionadoId > 0) {
            isLoading = true
            try {
//                val todosHorarios = pHorario.obtenerHorarios()
                val todosHorarios = pHorario.obtenerHorariosPorGrupo(grupoSeleccionadoId)
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar horarios: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }

    // Contenido principal
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        // Si estamos mostrando la lista de grupos
        if (mostrarListaGrupos) {
            // Título de la sección
            Text(
                text = "Seleccione un grupo para gestionar sus horarios",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (grupos.isEmpty()) {
                EmptyStateMessage(
                    icon = Icons.Default.Info,
                    message = "No hay grupos disponibles"
                )
            } else {
                // Lista de grupos
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(grupos.size) { index ->
                        val grupo = grupos[index]
                        val materiaName = materiasMap[grupo.idMateria] ?: "Materia desconocida"

                        GrupoItemCard(
                            grupoNombre = grupo.nombre,
                            materiaNombre = materiaName,
                            onClick = {
                                // Actualizar estado local
                                grupoSeleccionadoId = grupo.id!!
                                grupoSeleccionadoNombre = grupo.nombre
                                materiaSeleccionadaNombre = materiaName
                                mostrarListaGrupos = false

                                // Notificar al componente padre
                                onGrupoSeleccionado(grupo.id!!, grupo.nombre, materiaName)
                            }
                        )
                    }
                }
            }
        } else {
            // Mostrando los horarios de un grupo específico
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Botón para volver a la lista de grupos
                Button(
                    onClick = {
                        mostrarListaGrupos = true
                        showCrearHorarioForm = false
                        pHorario.limpiarUbicacionSeleccionada()

                        // Resetear el formulario al volver a la lista de grupos
                        diaSeleccionado = "Lunes"
                        horaInicio = "07:00"
                        horaFin = "09:00"
                        latitud = 0f
                        longitud = 0f
                        tieneUbicacion = false

                        // Actualizar estado compartido
                        onFormularioChange(FormularioHorarioState())
                    },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Volver a Grupos")
                }

                // Formulario para crear nuevo horario
                if (showCrearHorarioForm) {
                    // Usamos el key para forzar que se mantenga el estado del formulario
                    key(formStateKey.value) {
                        CrearEditarHorarioForm(
                            diaSeleccionado = diaSeleccionado,
                            onDiaChange = { diaSeleccionado = it },
                            horaInicio = horaInicio,
                            onHoraInicioChange = { horaInicio = it },
                            horaFin = horaFin,
                            onHoraFinChange = { horaFin = it },
                            latitud = latitud,
                            longitud = longitud,
                            tieneUbicacion = tieneUbicacion,
                            diasSemana = diasSemana,
                            onSeleccionarUbicacion = {
                                // Al ir al mapa, guardamos el estado actual del formulario en el estado compartido
                                onFormularioChange(
                                    FormularioHorarioState(
                                        diaSeleccionado = diaSeleccionado,
                                        horaInicio = horaInicio,
                                        horaFin = horaFin
                                    )
                                )
                                onMapaRequested(latitud, longitud, "horario_nuevo")
                            },
                            onCambiarUbicacion = {
                                // Al ir al mapa, guardamos el estado actual del formulario en el estado compartido
                                onFormularioChange(
                                    FormularioHorarioState(
                                        diaSeleccionado = diaSeleccionado,
                                        horaInicio = horaInicio,
                                        horaFin = horaFin
                                    )
                                )
                                onMapaRequested(latitud, longitud, "horario_editar")
                            },
                            onGuardar = {
                                scope.launch {
                                    try {
                                        if (!tieneUbicacion) {
                                            Toast.makeText(context, "Debe seleccionar una ubicación", Toast.LENGTH_SHORT).show()
                                            return@launch
                                        }

                                        val resultado = pHorario.crearHorario(
                                            diaSeleccionado,
                                            horaInicio,
                                            horaFin,
                                            grupoSeleccionadoId,
                                            latitud,
                                            longitud
                                        )

                                        if (resultado != null) {
                                            Toast.makeText(context, "Horario creado correctamente", Toast.LENGTH_SHORT).show()

                                            // Actualizar la lista de horarios
//                                            val todosHorarios = pHorario.obtenerHorarios()
//                                            horarios = todosHorarios.filter { it.idGrupo == grupoSeleccionadoId }

                                            val todosHorarios = pHorario.obtenerHorariosPorGrupo(grupoSeleccionadoId)

                                            // Resetear formulario y ocultarlo
                                            diaSeleccionado = "Lunes"
                                            horaInicio = "07:00"
                                            horaFin = "09:00"
                                            latitud = 0f
                                            longitud = 0f
                                            tieneUbicacion = false
                                            showCrearHorarioForm = false

                                            // Resetear estado compartido
                                            onFormularioChange(FormularioHorarioState())

                                            // Limpiar ubicación seleccionada
                                            pHorario.limpiarUbicacionSeleccionada()
                                        } else {
                                            Toast.makeText(context, "Error al crear horario", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onCancelar = {
                                showCrearHorarioForm = false
                                diaSeleccionado = "Lunes"
                                horaInicio = "07:00"
                                horaFin = "09:00"
                                latitud = 0f
                                longitud = 0f
                                tieneUbicacion = false

                                // Resetear estado compartido
                                onFormularioChange(FormularioHorarioState())

                                pHorario.limpiarUbicacionSeleccionada()
                            }
                        )
                    }
                } else {
                    // Mostrar botón para agregar nuevo horario
                    Button(
                        onClick = {
                            showCrearHorarioForm = true
                            // Usar valores del estado compartido
                            diaSeleccionado = formularioState.diaSeleccionado
                            horaInicio = formularioState.horaInicio
                            horaFin = formularioState.horaFin
                            latitud = 0f
                            longitud = 0f
                            tieneUbicacion = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Crear nuevo horario")
                    }
                }

                // Lista de horarios
                Text(
                    text = "Horarios del grupo",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                } else if (horarios.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No hay horarios registrados para este grupo",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(horarios.size) { index ->
                            val horario = horarios[index]
                            HorarioItemCard(
                                horario = horario,
                                onEdit = {
                                    // Implementar edición de horario
                                },
                                onDelete = {
                                    scope.launch {
                                        try {
                                            val resultado = pHorario.eliminarHorario(horario.id!!)
                                            if (resultado) {
                                                Toast.makeText(context, "Horario eliminado", Toast.LENGTH_SHORT).show()

                                                // Actualizar la lista de horarios
//                                                val todosHorarios = pHorario.obtenerHorarios()
//                                                horarios = todosHorarios.filter { it.idGrupo == grupoSeleccionadoId }
                                                val todosHorarios = pHorario.obtenerHorariosPorGrupo(grupoSeleccionadoId)
                                                horarios = todosHorarios
                                            } else {
                                                Toast.makeText(context, "Error al eliminar horario", Toast.LENGTH_SHORT).show()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateMessage(
    icon: ImageVector,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun CrearEditarHorarioForm(
    diaSeleccionado: String,
    onDiaChange: (String) -> Unit,
    horaInicio: String,
    onHoraInicioChange: (String) -> Unit,
    horaFin: String,
    onHoraFinChange: (String) -> Unit,
    latitud: Float,
    longitud: Float,
    tieneUbicacion: Boolean,
    diasSemana: List<String>,
    onSeleccionarUbicacion: () -> Unit,
    onCambiarUbicacion: () -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Crear Nuevo Horario",
                style = MaterialTheme.typography.titleMedium
            )

            // Selector de día
            var expandedDiaMenu by remember { mutableStateOf(false) }
            Column {
                OutlinedTextField(
                    value = diaSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Día de la semana") },
                    trailingIcon = {
                        IconButton(onClick = { expandedDiaMenu = true }) {
                            Icon(Icons.Default.ArrowDropDown, "Desplegar opciones")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                DropdownMenu(
                    expanded = expandedDiaMenu,
                    onDismissRequest = { expandedDiaMenu = false }
                ) {
                    diasSemana.forEach { dia ->
                        DropdownMenuItem(
                            text = { Text(dia) },
                            onClick = {
                                onDiaChange(dia)
                                expandedDiaMenu = false
                            }
                        )
                    }
                }
            }

            // Hora de inicio
            OutlinedTextField(
                value = horaInicio,
                onValueChange = { onHoraInicioChange(it) },
                label = { Text("Hora de inicio (HH:MM)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Hora de fin
            OutlinedTextField(
                value = horaFin,
                onValueChange = { onHoraFinChange(it) },
                label = { Text("Hora de fin (HH:MM)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Ubicación
            if (tieneUbicacion) {
                Text(
                    text = "Ubicación seleccionada: $latitud, $longitud",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = onCambiarUbicacion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Cambiar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cambiar ubicación")
                }
            } else {
                Button(
                    onClick = onSeleccionarUbicacion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Ubicación")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Seleccionar ubicación")
                }
            }

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCancelar) {
                    Text("Cancelar")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onGuardar,
                    enabled = tieneUbicacion
                ) {
                    Text("Guardar Horario")
                }
            }
        }
    }
}

// Componente para mostrar un grupo en una tarjeta
@Composable
fun GrupoItemCard(
    grupoNombre: String,
    materiaNombre: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = grupoNombre,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = materiaNombre,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Ver horarios",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
