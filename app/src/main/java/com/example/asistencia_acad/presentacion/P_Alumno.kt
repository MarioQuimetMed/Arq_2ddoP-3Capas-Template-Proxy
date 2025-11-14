package com.example.asistencia_acad.presentacion

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.asistencia_acad.negocio.N_Alumno
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import com.example.asistencia_acad.datos.Alumno
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

// Clase P_Alumno que maneja la lógica para Alumnos
class P_Alumno {

    val nAlumno = N_Alumno()

    suspend fun crearAlumno(apellidoMaterno: String, apellidoPaterno: String, nombres: String, telefono: String): Boolean {
        return nAlumno.crearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono) != null
    }

    suspend fun obtenerAlumnos(): List<Alumno> {
        return nAlumno.obtenerAlumnos()
    }

    suspend fun buscarAlumnoPorTelefono(telefono: String): Alumno? {
        return nAlumno.buscarAlumnoPorTelefono(telefono)
    }

    suspend fun editarAlumno(
        id: Int,
        nuevoApellidoMaterno: String? = null,
        nuevoApellidoPaterno: String? = null,
        nuevosNombres: String? = null,
        nuevoTelefono: String? = null
    ): Boolean {
        return nAlumno.editarAlumno(id, nuevoApellidoMaterno, nuevoApellidoPaterno, nuevosNombres, nuevoTelefono)
    }

    suspend fun eliminarAlumno(id: Int): Boolean {
        return nAlumno.eliminarAlumno(id)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlumnoScreen(
    pAlumno: P_Alumno = P_Alumno(), // Proporcionar una instancia por defecto
    onCrearAlumno: suspend (String, String, String, String) -> Boolean = { apellidoMaterno, apellidoPaterno, nombres, telefono ->
        pAlumno.crearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono)
    },
    onObtenerAlumnos: suspend () -> List<Alumno> = { pAlumno.obtenerAlumnos() },
    onEditarAlumno: suspend (Int, String?, String?, String?, String?) -> Boolean = { id, nuevoApellidoMaterno, nuevoApellidoPaterno, nuevosNombres, nuevoTelefono ->
        pAlumno.editarAlumno(id, nuevoApellidoMaterno, nuevoApellidoPaterno, nuevosNombres, nuevoTelefono)
    },
    onEliminarAlumno: suspend (Int) -> Boolean = { id -> pAlumno.eliminarAlumno(id) }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para la creación de alumnos
    var apellidoMaterno by remember { mutableStateOf("") }
    var apellidoPaterno by remember { mutableStateOf("") }
    var nombres by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }

    // Estados para la lista de alumnos
    var alumnos by remember { mutableStateOf(listOf<Alumno>()) }
    var isLoading by remember { mutableStateOf(false) }

    // Estados para la edición
    var editandoId by remember { mutableStateOf<Int?>(null) }
    var nuevoApellidoMaterno by remember { mutableStateOf("") }
    var nuevoApellidoPaterno by remember { mutableStateOf("") }
    var nuevosNombres by remember { mutableStateOf("") }
    var nuevoTelefono by remember { mutableStateOf("") }

    // Cargar alumnos al iniciar y al crear/editar/eliminar
    fun cargarAlumnos() {
        scope.launch {
            isLoading = true
            alumnos = onObtenerAlumnos()
            isLoading = false
        }
    }
    LaunchedEffect(Unit) { cargarAlumnos() }

    // UI principal con todo en un LazyColumn scrolleable
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sección para crear un alumno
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
                        text = "Crear Nuevo Alumno",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Campos para crear alumno
                    OutlinedTextField(
                        value = nombres,
                        onValueChange = { nombres = it },
                        label = { Text("Nombres") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCreating
                    )

                    OutlinedTextField(
                        value = apellidoPaterno,
                        onValueChange = { apellidoPaterno = it },
                        label = { Text("Apellido Paterno") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCreating
                    )

                    OutlinedTextField(
                        value = apellidoMaterno,
                        onValueChange = { apellidoMaterno = it },
                        label = { Text("Apellido Materno") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCreating
                    )

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCreating
                    )

                    // Botón para crear
                    Button(
                        onClick = {
                            isCreating = true
                            scope.launch {
                                try {
                                    val resultado = onCrearAlumno(apellidoMaterno, apellidoPaterno, nombres, telefono)
                                    if (resultado) {
                                        Toast.makeText(context, "Alumno creado con éxito", Toast.LENGTH_SHORT).show()
                                        apellidoMaterno = ""
                                        apellidoPaterno = ""
                                        nombres = ""
                                        telefono = ""
                                        cargarAlumnos()
                                    } else {
                                        Toast.makeText(context, "Error al crear el alumno", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, e.message ?: "Error desconocido", Toast.LENGTH_LONG).show()
                                } finally {
                                    isCreating = false
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        enabled = !isCreating && apellidoMaterno.isNotBlank() && apellidoPaterno.isNotBlank() && nombres.isNotBlank() && telefono.isNotBlank()
                    ) {
                        Text(if (isCreating) "Creando..." else "Crear Alumno")
                    }
                }
            }
        }

        // Título de la lista de alumnos
        item {
            Text(
                text = "Lista de Alumnos",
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

        // Lista de alumnos
        if (!isLoading) {
            items(alumnos) { alumno ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    if (editandoId == alumno.id) {
                        // Modo edición
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            OutlinedTextField(
                                value = nuevosNombres,
                                onValueChange = { nuevosNombres = it },
                                label = { Text("Nombres") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = nuevoApellidoPaterno,
                                onValueChange = { nuevoApellidoPaterno = it },
                                label = { Text("Apellido Paterno") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = nuevoApellidoMaterno,
                                onValueChange = { nuevoApellidoMaterno = it },
                                label = { Text("Apellido Materno") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = nuevoTelefono,
                                onValueChange = { nuevoTelefono = it },
                                label = { Text("Teléfono") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = {
                                    scope.launch {
                                        val ok = onEditarAlumno(
                                            alumno.id!!,
                                            nuevoApellidoMaterno.ifBlank { null },
                                            nuevoApellidoPaterno.ifBlank { null },
                                            nuevosNombres.ifBlank { null },
                                            nuevoTelefono.ifBlank { null }
                                        )
                                        if (ok) {
                                            Toast.makeText(context, "Alumno editado", Toast.LENGTH_SHORT).show()
                                            cargarAlumnos()
                                            editandoId = null
                                            nuevoApellidoMaterno = ""
                                            nuevoApellidoPaterno = ""
                                            nuevosNombres = ""
                                            nuevoTelefono = ""
                                        } else {
                                            Toast.makeText(context, "Error al editar", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }) {
                                    Icon(Icons.Default.Check, contentDescription = "Guardar")
                                }
                                IconButton(onClick = {
                                    editandoId = null
                                    nuevoApellidoMaterno = ""
                                    nuevoApellidoPaterno = ""
                                    nuevosNombres = ""
                                    nuevoTelefono = ""
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancelar")
                                }
                            }
                        }
                    } else {
                        // Modo visualización
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "${alumno.nombres} ${alumno.apellidoPaterno} ${alumno.apellidoMaterno}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(text = "Teléfono: ${alumno.telefono}")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = {
                                    editandoId = alumno.id
                                    nuevosNombres = alumno.nombres
                                    nuevoApellidoPaterno = alumno.apellidoPaterno
                                    nuevoApellidoMaterno = alumno.apellidoMaterno
                                    nuevoTelefono = alumno.telefono
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        val ok = onEliminarAlumno(alumno.id!!)
                                        if (ok) {
                                            Toast.makeText(context, "Alumno eliminado", Toast.LENGTH_SHORT).show()
                                            cargarAlumnos()
                                        } else {
                                            Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                }
                            }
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
