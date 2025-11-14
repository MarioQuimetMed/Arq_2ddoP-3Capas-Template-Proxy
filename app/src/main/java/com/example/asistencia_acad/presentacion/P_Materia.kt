package com.example.asistencia_acad.presentacion

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.asistencia_acad.negocio.N_Materia
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import com.example.asistencia_acad.datos.Materia

// Convertimos P_Materia en una clase normal que maneja la lógica para Materias
class P_Materia {

    val nMateria = N_Materia()

    suspend fun crearMateria(nombre: String): Boolean {
        return nMateria.crearMateria(nombre) != null
    }

    suspend fun obtenerMaterias(): List<Materia> {
        return nMateria.obtenerMaterias()
    }

    suspend fun editarMateria(id: Int, nuevoNombre: String): Boolean {
        return nMateria.editarMateria(id, nuevoNombre)
    }

    suspend fun eliminarMateria(id: Int): Boolean {
        return nMateria.eliminarMateria(id)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateriasScreen(
    pMateria: P_Materia = P_Materia(), // Proporcionar una instancia por defecto
    onCrearMateria: suspend (String) -> Boolean = { nombre -> pMateria.crearMateria(nombre) },
    onObtenerMaterias: suspend () -> List<com.example.asistencia_acad.datos.Materia> = { pMateria.obtenerMaterias() },
    onEditarMateria: suspend (Int, String) -> Boolean = { id, nuevoNombre -> pMateria.editarMateria(id, nuevoNombre) },
    onEliminarMateria: suspend (Int) -> Boolean = { id -> pMateria.eliminarMateria(id) }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }
    var materias by remember { mutableStateOf(listOf<com.example.asistencia_acad.datos.Materia>()) }
    var isLoading by remember { mutableStateOf(false) }
    var editandoId by remember { mutableStateOf<Int?>(null) }
    var nuevoNombre by remember { mutableStateOf("") }

    // Cargar materias al iniciar y al crear/editar/eliminar
    fun cargarMaterias() {
        scope.launch {
            isLoading = true
            materias = onObtenerMaterias()
            isLoading = false
        }
    }
    LaunchedEffect(Unit) { cargarMaterias() }

    // Eliminamos el Scaffold con TopBar redundante y usamos directamente un Column
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Crear materia centrado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la materia") },
                modifier = Modifier.weight(1f),
                enabled = !isCreating
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    isCreating = true
                    scope.launch {
                        try {
                            val resultado = onCrearMateria(nombre)
                            if (resultado) {
                                Toast.makeText(context, "Materia creada con éxito", Toast.LENGTH_SHORT).show()
                                nombre = ""
                                cargarMaterias()
                            } else {
                                Toast.makeText(context, "Error al crear la materia", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, e.message ?: "Error desconocido", Toast.LENGTH_LONG).show()
                        } finally {
                            isCreating = false
                        }
                    }
                },
                enabled = !isCreating && nombre.isNotBlank()
            ) {
                Text(if (isCreating) "Creando..." else "Crear Materia")
            }
        }

        // Lista de materias con scroll
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            // Utilizamos LazyColumn para permitir desplazamiento
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(materias.size) { index ->
                    val materia = materias[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (editandoId == materia.id) {
                                OutlinedTextField(
                                    value = nuevoNombre,
                                    onValueChange = { nuevoNombre = it },
                                    label = { Text("Nuevo nombre") },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    scope.launch {
                                        val ok = onEditarMateria(materia.id!!, nuevoNombre)
                                        if (ok) {
                                            Toast.makeText(context, "Materia editada", Toast.LENGTH_SHORT).show()
                                            cargarMaterias()
                                            editandoId = null
                                            nuevoNombre = ""
                                        } else {
                                            Toast.makeText(context, "Error al editar", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }) {
                                    Icon(Icons.Default.Check, contentDescription = "Guardar")
                                }
                                IconButton(onClick = {
                                    editandoId = null
                                    nuevoNombre = ""
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancelar")
                                }
                            } else {
                                Text(materia.nombre, modifier = Modifier.weight(1f))
                                IconButton(onClick = {
                                    editandoId = materia.id
                                    nuevoNombre = materia.nombre
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        val ok = onEliminarMateria(materia.id!!)
                                        if (ok) {
                                            Toast.makeText(context, "Materia eliminada", Toast.LENGTH_SHORT).show()
                                            cargarMaterias()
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
    }
}
