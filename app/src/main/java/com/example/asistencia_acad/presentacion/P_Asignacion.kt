package com.example.asistencia_acad.presentacion

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.asistencia_acad.negocio.N_Asignacion
import com.example.asistencia_acad.negocio.N_Grupo
import com.example.asistencia_acad.negocio.N_Alumno
import com.example.asistencia_acad.negocio.N_Materia
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import com.example.asistencia_acad.datos.Asignacion
import com.example.asistencia_acad.datos.Grupo
import com.example.asistencia_acad.datos.Alumno
import com.example.asistencia_acad.datos.Materia

// Clase P_Inscripcion que maneja la lógica de presentación para Inscripciones
class P_Asignacion {
    val nInscripcion = N_Asignacion()
    val nGrupo = N_Grupo()
    val nAlumno = N_Alumno()
    val nMateria = N_Materia()

    suspend fun crearAsignacion(idGrupo: Int, idAlumno: Int): Boolean {
        return nInscripcion.crearAsignacion(idGrupo, idAlumno) != null
    }

    suspend fun obtenerAsignaciones(): List<Asignacion> {
        return nInscripcion.obtenerAsignacion()
    }

    suspend fun obtenerGrupos(): List<Grupo> {
        return nGrupo.obtenerGrupos()
    }

    suspend fun obtenerAlumnos(): List<Alumno> {
        return nAlumno.obtenerAlumnos()
    }

    suspend fun obtenerMaterias(): List<Materia> {
        return nMateria.obtenerMaterias()
    }

    suspend fun eliminarAsignacion(idGrupo: Int, idAlumno: Int): Boolean {
        return nInscripcion.eliminarAsignacion(idGrupo, idAlumno)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsignacionScreen(
    pInscripcion: P_Asignacion = P_Asignacion(),
    onCrearInscripcion: suspend (Int, Int) -> Boolean = { idGrupo, idAlumno ->
        pInscripcion.crearAsignacion(idGrupo, idAlumno)
    },
    onObtenerInscripciones: suspend () -> List<Asignacion> = { pInscripcion.obtenerAsignaciones() },
    onObtenerGrupos: suspend () -> List<Grupo> = { pInscripcion.obtenerGrupos() },
    onObtenerAlumnos: suspend () -> List<Alumno> = { pInscripcion.obtenerAlumnos() },
    onObtenerMaterias: suspend () -> List<Materia> = { pInscripcion.obtenerMaterias() },
    onEliminarInscripcion: suspend (Int, Int) -> Boolean = { idGrupo, idAlumno ->
        pInscripcion.eliminarAsignacion(idGrupo, idAlumno)
    }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para la creación de inscripciones
    var selectedMateriaId by remember { mutableStateOf<Int?>(null) }
    var selectedGrupoId by remember { mutableStateOf<Int?>(null) }
    var selectedAlumnoId by remember { mutableStateOf<Int?>(null) }
    var isCreating by remember { mutableStateOf(false) }

    // Estados para controlar los dropdowns
    var isMateriaDropdownExpanded by remember { mutableStateOf(false) }
    var isGrupoDropdownExpanded by remember { mutableStateOf(false) }
    var isAlumnoDropdownExpanded by remember { mutableStateOf(false) }

    // Estados para las listas
    var inscripciones by remember { mutableStateOf(listOf<Asignacion>()) }
    var grupos by remember { mutableStateOf(listOf<Grupo>()) }
    var alumnos by remember { mutableStateOf(listOf<Alumno>()) }
    var materias by remember { mutableStateOf(listOf<Materia>()) }
    var materiasMap by remember { mutableStateOf(mapOf<Int, String>()) }
    var gruposMap by remember { mutableStateOf(mapOf<Int, String>()) }
    var alumnosMap by remember { mutableStateOf(mapOf<Int, String>()) }
    var isLoading by remember { mutableStateOf(false) }

    // Función para obtener grupos filtrados por materia
    val gruposFiltrados = remember(selectedMateriaId, grupos) {
        if (selectedMateriaId != null) {
            grupos.filter { it.idMateria == selectedMateriaId }
        } else {
            emptyList()
        }
    }

    // Función para cargar todos los datos
    fun cargarDatos() {
        scope.launch {
            isLoading = true

            // Cargar materias primero
            materias = onObtenerMaterias()
            val matMap = mutableMapOf<Int, String>()
            materias.forEach { materia ->
                materia.id?.let { id ->
                    matMap[id] = materia.nombre
                }
            }
            materiasMap = matMap

            // Cargar grupos y crear mapa solo con nombres
            grupos = onObtenerGrupos()
            val grMap = mutableMapOf<Int, String>()
            grupos.forEach { grupo ->
                grupo.id?.let { id ->
                    grMap[id] = grupo.nombre
                }
            }
            gruposMap = grMap

            // Cargar alumnos y crear mapa con nombres completos
            alumnos = onObtenerAlumnos()
            val alMap = mutableMapOf<Int, String>()
            alumnos.forEach { alumno ->
                alumno.id?.let { id ->
                    alMap[id] = "${alumno.nombres} ${alumno.apellidoPaterno} ${alumno.apellidoMaterno}"
                }
            }
            alumnosMap = alMap

            // Cargar inscripciones
            inscripciones = onObtenerInscripciones()
            isLoading = false
        }
    }

    // Cargar datos al iniciar
    LaunchedEffect(Unit) { cargarDatos() }

    // UI principal con todo en un LazyColumn scrolleable
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sección de crear inscripción
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Crear Nueva Inscripción",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Dropdown para seleccionar materia
                    ExposedDropdownMenuBox(
                        expanded = isMateriaDropdownExpanded,
                        onExpandedChange = { isMateriaDropdownExpanded = !isMateriaDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedMateriaId?.let { id -> materiasMap[id] ?: "Seleccione una materia" }
                                ?: "Seleccione una materia",
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Materia") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMateriaDropdownExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            enabled = !isCreating
                        )

                        ExposedDropdownMenu(
                            expanded = isMateriaDropdownExpanded,
                            onDismissRequest = { isMateriaDropdownExpanded = false }
                        ) {
                            materias.forEach { materia ->
                                materia.id?.let { id ->
                                    DropdownMenuItem(
                                        text = { Text(materia.nombre) },
                                        onClick = {
                                            selectedMateriaId = id
                                            selectedGrupoId = null // Resetear grupo cuando cambia la materia
                                            isMateriaDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Dropdown para seleccionar grupo (se activa solo si hay materia seleccionada)
                    ExposedDropdownMenuBox(
                        expanded = isGrupoDropdownExpanded,
                        onExpandedChange = {
                            if (selectedMateriaId != null) {
                                isGrupoDropdownExpanded = !isGrupoDropdownExpanded
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedGrupoId?.let { id -> gruposMap[id] ?: "Seleccione un grupo" }
                                ?: "Seleccione un grupo",
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Grupo") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = isGrupoDropdownExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            enabled = !isCreating && selectedMateriaId != null
                        )

                        ExposedDropdownMenu(
                            expanded = isGrupoDropdownExpanded,
                            onDismissRequest = { isGrupoDropdownExpanded = false }
                        ) {
                            gruposFiltrados.forEach { grupo ->
                                grupo.id?.let { id ->
                                    val displayText = gruposMap[id] ?: grupo.nombre
                                    DropdownMenuItem(
                                        text = { Text(displayText) },
                                        onClick = {
                                            selectedGrupoId = id
                                            isGrupoDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Dropdown para seleccionar alumno
                    ExposedDropdownMenuBox(
                        expanded = isAlumnoDropdownExpanded,
                        onExpandedChange = { isAlumnoDropdownExpanded = !isAlumnoDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedAlumnoId?.let { id -> alumnosMap[id] ?: "Seleccione un alumno" }
                                ?: "Seleccione un alumno",
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Alumno") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = isAlumnoDropdownExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            enabled = !isCreating
                        )

                        ExposedDropdownMenu(
                            expanded = isAlumnoDropdownExpanded,
                            onDismissRequest = { isAlumnoDropdownExpanded = false }
                        ) {
                            alumnos.forEach { alumno ->
                                alumno.id?.let { id ->
                                    val displayText = alumnosMap[id] ?: "Alumno desconocido"
                                    DropdownMenuItem(
                                        text = { Text(displayText) },
                                        onClick = {
                                            selectedAlumnoId = id
                                            isAlumnoDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Botón para crear inscripción
                    Button(
                        onClick = {
                            val grupoId = selectedGrupoId
                            val alumnoId = selectedAlumnoId
                            if (grupoId != null && alumnoId != null) {
                                isCreating = true
                                scope.launch {
                                    try {
                                        val resultado = onCrearInscripcion(grupoId, alumnoId)
                                        if (resultado) {
                                            Toast.makeText(context, "Inscripción creada con éxito", Toast.LENGTH_SHORT).show()
                                            selectedMateriaId = null
                                            selectedGrupoId = null
                                            selectedAlumnoId = null
                                            cargarDatos()
                                        } else {
                                            Toast.makeText(context, "Error al crear la inscripción", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, e.message ?: "Error desconocido", Toast.LENGTH_LONG).show()
                                    } finally {
                                        isCreating = false
                                    }
                                }
                            } else {
                                Toast.makeText(context, "Seleccione una materia, grupo y alumno", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        enabled = !isCreating && selectedGrupoId != null && selectedAlumnoId != null
                    ) {
                        Text(if (isCreating) "Creando..." else "Crear Asignacion")
                    }
                }
            }
        }

        // Título de la lista de inscripciones
        item {
            Text(
                text = "Lista de Inscripciones",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }

        // Indicador de carga
        item {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Lista de inscripciones
        if (!isLoading) {
            items(inscripciones.size) { index ->
                val inscripcion = inscripciones[index]
                val grupo = grupos.find { it.id == inscripcion.idGrupo }
                val materiaNombre = grupo?.let { materiasMap[it.idMateria] } ?: "Materia desconocida"
                val grupoNombre = gruposMap[inscripcion.idGrupo] ?: "Grupo desconocido"
                val alumnoNombre = alumnosMap[inscripcion.idAlumno] ?: "Alumno desconocido"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Materia: $materiaNombre",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Grupo: $grupoNombre",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Alumno: $alumnoNombre",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        IconButton(
                            onClick = {
                                scope.launch {
                                    val ok = onEliminarInscripcion(inscripcion.idGrupo, inscripcion.idAlumno)
                                    if (ok) {
                                        Toast.makeText(context, "Inscripción eliminada", Toast.LENGTH_SHORT).show()
                                        cargarDatos()
                                    } else {
                                        Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            }
        }

        // Espacio adicional al final para asegurar que todo sea visible
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}