package com.example.asistencia_acad.presentacion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.asistencia_acad.datos.Alumno
import com.example.asistencia_acad.datos.Asistencia
import com.example.asistencia_acad.datos.Materia
import com.example.asistencia_acad.datos.Grupo
import com.example.asistencia_acad.negocio.N_Alumno
import com.example.asistencia_acad.negocio.N_Asistencia
import com.example.asistencia_acad.negocio.N_Materia
import com.example.asistencia_acad.negocio.N_Grupo
import kotlinx.coroutines.launch

// Clase P_Asistencia que maneja la lógica de presentación para Asistencias (docente)
class P_Asistencia {
    private val nAsistencia = N_Asistencia()
    private val nMateria = N_Materia()
    private val nGrupo = N_Grupo()
    private val nAlumno = N_Alumno()

    suspend fun obtenerMaterias(): List<Materia> {
        return nMateria.obtenerMaterias()
    }
    suspend fun obtenerGruposPorMateria(idMateria: Int): List<Grupo> {
        return nGrupo.obtenerGruposPorMateria(idMateria)
    }

    suspend fun obtenerFechasDeClasesPorGrupo(idGrupo: Int): List<String> {
        return nAsistencia.obtenerFechasDeClasesPorGrupo(idGrupo)
    }
    suspend fun obtenerAsistenciasPorGrupoYFecha(idGrupo: Int, fecha: String): List<Asistencia> {
        return nAsistencia.obtenerAsistenciasPorGrupoYFecha(idGrupo, fecha)
    }

    suspend fun obtenerAlumnosPorId(Asistencias: List<Asistencia>): List<Alumno>{
        val alumnosIds = Asistencias.map { it.idAlumno }.distinct()
        val alumnos = mutableListOf<Alumno>()
        for (id in alumnosIds) {
            nAlumno.obtenerAlumnoPorId(id)?.let { alumnos.add(it) }
        }
        return alumnos
    }

    suspend fun editarAsistencia(id: Int, estado: String? = null, fecha: String? = null, idTelefono: String? = null, idAlumno: Int? = null, idHorario: Int? = null): Boolean {
        return nAsistencia.editarAsistencia(id, estado, fecha, idTelefono, idAlumno, idHorario)
    }
}

// Pantalla principal de asistencia para docente
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenciaDocenteScreen(
    navController: NavController,
    pAsistencia: P_Asistencia = P_Asistencia()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para los desplegables
    var materias by remember { mutableStateOf(listOf<Materia>()) }
    var grupos by remember { mutableStateOf(listOf<Grupo>()) }
    var fechasClases by remember { mutableStateOf(listOf<String>()) }
    var asistencias by remember { mutableStateOf(listOf<Asistencia>()) }
    var alumnos by remember { mutableStateOf(listOf<Alumno>()) } // Nuevo estado para alumnos

    // Estados de selección
    var materiaSeleccionada by remember { mutableStateOf<Materia?>(null) }
    var grupoSeleccionado by remember { mutableStateOf<Grupo?>(null) }
    var fechaSeleccionada by remember { mutableStateOf<String?>(null) }

    // Estados de UI
    var expandedMateria by remember { mutableStateOf(false) }
    var expandedGrupo by remember { mutableStateOf(false) }
    var expandedFecha by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showAsistencias by remember { mutableStateOf(false) }

    // Estados para el dialog de edición
    var showEditDialog by remember { mutableStateOf(false) }
    var asistenciaSeleccionada by remember { mutableStateOf<Asistencia?>(null) }
    var nombreAlumnoSeleccionado by remember { mutableStateOf("") }
    var nuevoEstado by remember { mutableStateOf("") }

    // Cargar materias al iniciar
    LaunchedEffect(Unit) {
        isLoading = true
        materias = pAsistencia.obtenerMaterias()
        isLoading = false
    }

    // Cargar grupos cuando se selecciona una materia
    LaunchedEffect(materiaSeleccionada) {
        materiaSeleccionada?.let { materia ->
            isLoading = true
            grupos = pAsistencia.obtenerGruposPorMateria(materia.id!!)
            grupoSeleccionado = null
            fechaSeleccionada = null
            fechasClases = emptyList()
            asistencias = emptyList()
            showAsistencias = false
            isLoading = false
        }
    }

    // Cargar fechas cuando se selecciona un grupo
    LaunchedEffect(grupoSeleccionado) {
        grupoSeleccionado?.let { grupo ->
            isLoading = true
            fechasClases = pAsistencia.obtenerFechasDeClasesPorGrupo(grupo.id!!)
            fechaSeleccionada = null
            asistencias = emptyList()
            showAsistencias = false
            isLoading = false
        }
    }

    // Cargar asistencias cuando se selecciona una fecha
    LaunchedEffect(fechaSeleccionada) {
        if (fechaSeleccionada != null && grupoSeleccionado != null) {
            isLoading = true
            asistencias = pAsistencia.obtenerAsistenciasPorGrupoYFecha(grupoSeleccionado!!.id!!, fechaSeleccionada!!)
            // Cargar los alumnos correspondientes a las asistencias
            alumnos = pAsistencia.obtenerAlumnosPorId(asistencias)
            showAsistencias = true
            isLoading = false
        }
    }

    Scaffold(

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Desplegable de Materias
            ExposedDropdownMenuBox(
                expanded = expandedMateria,
                onExpandedChange = { expandedMateria = !expandedMateria }
            ) {
                OutlinedTextField(
                    value = materiaSeleccionada?.nombre ?: "Seleccionar Materia",
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Materia") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMateria) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedMateria,
                    onDismissRequest = { expandedMateria = false }
                ) {
                    materias.forEach { materia ->
                        DropdownMenuItem(
                            text = { Text(materia.nombre) },
                            onClick = {
                                materiaSeleccionada = materia
                                expandedMateria = false
                            }
                        )
                    }
                }
            }

            // Desplegable de Grupos (habilitado solo si hay materia seleccionada)
            ExposedDropdownMenuBox(
                expanded = expandedGrupo,
                onExpandedChange = {
                    if (materiaSeleccionada != null) {
                        expandedGrupo = !expandedGrupo
                    }
                }
            ) {
                OutlinedTextField(
                    value = grupoSeleccionado?.nombre ?: "Seleccionar Grupo",
                    onValueChange = { },
                    readOnly = true,
                    enabled = materiaSeleccionada != null,
                    label = { Text("Grupo") },
                    trailingIcon = {
                        if (materiaSeleccionada != null) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGrupo)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedGrupo,
                    onDismissRequest = { expandedGrupo = false }
                ) {
                    grupos.forEach { grupo ->
                        DropdownMenuItem(
                            text = { Text(grupo.nombre) },
                            onClick = {
                                grupoSeleccionado = grupo
                                expandedGrupo = false
                            }
                        )
                    }
                }
            }

            // Desplegable de Fechas (habilitado solo si hay grupo seleccionado)
            ExposedDropdownMenuBox(
                expanded = expandedFecha,
                onExpandedChange = {
                    if (grupoSeleccionado != null) {
                        expandedFecha = !expandedFecha
                    }
                }
            ) {
                OutlinedTextField(
                    value = fechaSeleccionada ?: "Seleccionar Fecha de Clase",
                    onValueChange = { },
                    readOnly = true,
                    enabled = grupoSeleccionado != null,
                    label = { Text("Fecha de Clase") },
                    trailingIcon = {
                        if (grupoSeleccionado != null) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFecha)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedFecha,
                    onDismissRequest = { expandedFecha = false }
                ) {
                    fechasClases.forEach { fecha ->
                        DropdownMenuItem(
                            text = { Text(formatearFecha(fecha)) },
                            onClick = {
                                fechaSeleccionada = fecha
                                expandedFecha = false
                            }
                        )
                    }
                }
            }

            // Indicador de carga
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Lista de asistencias
            if (showAsistencias && !isLoading) {
                Text(
                    text = "Asistencias del ${formatearFecha(fechaSeleccionada!!)}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                if (asistencias.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No hay asistencias registradas para esta fecha",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(asistencias) { asistencia ->
                            // Encontrar el alumno correspondiente
                            val alumno = alumnos.find { it.id == asistencia.idAlumno }
                            AsistenciaCard(
                                asistencia = asistencia,
                                nombreAlumno = alumno?.let { "${it.nombres} ${it.apellidoPaterno} ${it.apellidoMaterno}" } ?: "Alumno no encontrado",
                                onCardClick = {
                                    asistenciaSeleccionada = asistencia
                                    nombreAlumnoSeleccionado = alumno?.let { "${it.nombres} ${it.apellidoPaterno} ${it.apellidoMaterno}" } ?: "Alumno no encontrado"
                                    nuevoEstado = asistencia.estado
                                    showEditDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog para editar estado de asistencia
    if (showEditDialog && asistenciaSeleccionada != null) {
        EditarEstadoDialog(
            nombreAlumno = nombreAlumnoSeleccionado,
            estadoActual = asistenciaSeleccionada!!.estado,
            nuevoEstado = nuevoEstado,
            onEstadoChange = { nuevoEstado = it },
            onDismiss = {
                showEditDialog = false
                asistenciaSeleccionada = null
                nombreAlumnoSeleccionado = ""
                nuevoEstado = ""
            },
            onConfirm = {
                scope.launch {
                    val exito = pAsistencia.editarAsistencia(
                        id = asistenciaSeleccionada!!.id!!,
                        estado = nuevoEstado
                    )

                    if (exito) {
                        // Actualizar la lista de asistencias
                        asistencias = pAsistencia.obtenerAsistenciasPorGrupoYFecha(
                            grupoSeleccionado!!.id!!,
                            fechaSeleccionada!!
                        )
                        showEditDialog = false
                        asistenciaSeleccionada = null
                        nombreAlumnoSeleccionado = ""
                        nuevoEstado = ""
                    }
                }
            }
        )
    }
}

// Card mejorada para mostrar asistencia
@Composable
fun AsistenciaCard(asistencia: Asistencia, nombreAlumno: String, onCardClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onCardClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = nombreAlumno,
                    style = MaterialTheme.typography.titleMedium
                )
                Badge(
                    containerColor = when (asistencia.estado) {
                        "Presente" -> MaterialTheme.colorScheme.primary
                        "Ausente" -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.secondary
                    }
                ) {
                    Text(
                        text = asistencia.estado,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

        }
    }
}

// Función para formatear fechas
@Composable
fun formatearFecha(fecha: String): String {
    return try {
        val fechaParts = fecha.split("-")
        if (fechaParts.size == 3) {
            "${fechaParts[2]}/${fechaParts[1]}/${fechaParts[0]}"
        } else {
            fecha
        }
    } catch (e: Exception) {
        fecha
    }
}

// Dialogo para editar el estado de la asistencia
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarEstadoDialog(
    nombreAlumno: String,
    estadoActual: String,
    nuevoEstado: String,
    onEstadoChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val estadosDisponibles = listOf("Presente", "Ausente")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Editar Estado de Asistencia",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Alumno: $nombreAlumno",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Estado actual: $estadoActual",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    text = "Seleccionar nuevo estado:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // RadioButtons para seleccionar el estado
                estadosDisponibles.forEach { estado ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = nuevoEstado == estado,
                            onClick = { onEstadoChange(estado) }
                        )
                        Text(
                            text = estado,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clickable { onEstadoChange(estado) },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = nuevoEstado.isNotEmpty()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
