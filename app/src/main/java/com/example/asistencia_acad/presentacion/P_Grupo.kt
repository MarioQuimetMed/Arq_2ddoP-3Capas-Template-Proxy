package com.example.asistencia_acad.presentacion

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.asistencia_acad.negocio.N_Grupo
import com.example.asistencia_acad.negocio.N_Materia
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCode
import com.example.asistencia_acad.datos.Grupo
import com.example.asistencia_acad.datos.Materia
import androidx.compose.material3.AlertDialog
import androidx.navigation.NavController

// Clase P_Grupo que maneja la lógica de presentación para Grupos
class P_Grupo {
    val nGrupo = N_Grupo()
    val nMateria = N_Materia() // Necesario para obtener los nombres de las materias

    suspend fun crearGrupo(nombre: String, idMateria: Int): Boolean {
        return nGrupo.crearGrupo(nombre, idMateria) != null
    }

    suspend fun obtenerGrupos(): List<Grupo> {
        return nGrupo.obtenerGrupos()
    }

    suspend fun editarGrupo(id: Int, nuevoNombre: String, nuevoIdMateria: Int? = null): Boolean {
        return nGrupo.editarGrupo(id, nuevoNombre, nuevoIdMateria)
    }

    suspend fun eliminarGrupo(id: Int): Boolean {
        return nGrupo.eliminarGrupo(id)
    }

    suspend fun obtenerMaterias(): List<Materia> {
        return nMateria.obtenerMaterias()
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrupoScreen(
    navController: NavController, // Añadido parámetro NavController para navegación
    pGrupo: P_Grupo = P_Grupo(), // Instancia por defecto
    onCrearGrupo: suspend (String, Int) -> Boolean = { nombre, idMateria -> pGrupo.crearGrupo(nombre, idMateria) },
    onObtenerGrupos: suspend () -> List<Grupo> = { pGrupo.obtenerGrupos() },
    onEditarGrupo: suspend (Int, String, Int?) -> Boolean = { id, nuevoNombre, nuevoIdMateria ->
        pGrupo.editarGrupo(id, nuevoNombre, nuevoIdMateria)
    },
    onEliminarGrupo: suspend (Int) -> Boolean = { id -> pGrupo.eliminarGrupo(id) },
    onObtenerMaterias: suspend () -> List<Materia> = { pGrupo.obtenerMaterias() }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados para la creación de grupos
    var nombre by remember { mutableStateOf("") }
    var selectedMateriaId by remember { mutableStateOf<Int?>(null) }
    var isCreating by remember { mutableStateOf(false) }

    // Estado para controlar la apertura del dropdown
    var isDropdownExpanded by remember { mutableStateOf(false) }

    // Estado para controlar el diálogo de selección de materias
    var showMateriaDialog by remember { mutableStateOf(false) }

    // Estados para la lista de grupos y materias
    var grupos by remember { mutableStateOf(listOf<Grupo>()) }
    var materias by remember { mutableStateOf(listOf<Materia>()) }
    var materiasMap by remember { mutableStateOf(mapOf<Int, String>()) }
    var isLoading by remember { mutableStateOf(false) }

    // Estados para la edición
    var editandoId by remember { mutableStateOf<Int?>(null) }
    var nuevoNombre by remember { mutableStateOf("") }
    var nuevaMateriaId by remember { mutableStateOf<Int?>(null) }

    // Función para cargar grupos y materias
    fun cargarDatos() {
        scope.launch {
            isLoading = true

            // Cargar materias primero para el dropdown
            materias = onObtenerMaterias()

            // Crear un mapa de ID de materia -> nombre para uso rápido
            val map = mutableMapOf<Int, String>()
            materias.forEach { materia ->
                materia.id?.let { id ->
                    map[id] = materia.nombre
                }
            }
            materiasMap = map

            // Cargar los grupos
            grupos = onObtenerGrupos()
            isLoading = false
        }
    }

    // Cargar datos al iniciar
    LaunchedEffect(Unit) { cargarDatos() }

    // Diálogo para seleccionar materia
    if (showMateriaDialog) {
        AlertDialog(
            onDismissRequest = { showMateriaDialog = false },
            title = { Text("Seleccionar Materia") },
            text = {
                Column {
                    materias.forEach { materia ->
                        Text(
                            text = materia.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedMateriaId = materia.id
                                    showMateriaDialog = false
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showMateriaDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // UI principal
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sección de crear grupo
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
                    text = "Crear Nuevo Grupo",
                    style = MaterialTheme.typography.titleMedium
                )

                // Nombre del grupo
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del grupo") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isCreating
                )

                // Dropdown para seleccionar materia
                ExposedDropdownMenuBox(
                    expanded = isDropdownExpanded,
                    onExpandedChange = { isDropdownExpanded = !isDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedMateriaId?.let { id -> materiasMap[id] ?: "Seleccione una materia" }
                                ?: "Seleccione una materia",
                        onValueChange = { },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = !isCreating
                    )

                    ExposedDropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false }
                    ) {
                        materias.forEach { materia ->
                            DropdownMenuItem(
                                text = { Text(materia.nombre) },
                                onClick = {
                                    selectedMateriaId = materia.id
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Botón para crear
                Button(
                    onClick = {
                        val materiaId = selectedMateriaId
                        if (nombre.isNotBlank() && materiaId != null) {
                            isCreating = true
                            scope.launch {
                                try {
                                    val resultado = onCrearGrupo(nombre, materiaId)
                                    if (resultado) {
                                        Toast.makeText(context, "Grupo creado con éxito", Toast.LENGTH_SHORT).show()
                                        nombre = ""
                                        selectedMateriaId = null
                                        cargarDatos()
                                    } else {
                                        Toast.makeText(context, "Error al crear el grupo", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, e.message ?: "Error desconocido", Toast.LENGTH_LONG).show()
                                } finally {
                                    isCreating = false
                                }
                            }
                        } else {
                            Toast.makeText(context, "Ingrese un nombre y seleccione una materia", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.align(Alignment.End),
                    enabled = !isCreating && nombre.isNotBlank() && selectedMateriaId != null
                ) {
                    Text(if (isCreating) "Creando..." else "Crear Grupo")
                }
            }
        }

        // Lista de grupos
        Text(
            text = "Lista de Grupos",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            // Usamos LazyColumn para permitir desplazamiento
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(grupos.size) { index ->
                    val grupo = grupos[index]
                    val materiaName = grupo.idMateria.let { id -> materiasMap[id] ?: "Materia desconocida" }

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
                            if (editandoId == grupo.id) {
                                // Modo edición
                                OutlinedTextField(
                                    value = nuevoNombre,
                                    onValueChange = { nuevoNombre = it },
                                    label = { Text("Nuevo nombre") },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    scope.launch {
                                        val ok = onEditarGrupo(grupo.id!!, nuevoNombre, nuevaMateriaId)
                                        if (ok) {
                                            Toast.makeText(context, "Grupo editado", Toast.LENGTH_SHORT).show()
                                            cargarDatos()
                                            editandoId = null
                                            nuevoNombre = ""
                                            nuevaMateriaId = null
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
                                    nuevaMateriaId = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancelar")
                                }
                            } else {
                                // Modo visualización
                                Text(
                                    text = "${grupo.nombre} - $materiaName",
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    editandoId = grupo.id
                                    nuevoNombre = grupo.nombre
                                    nuevaMateriaId = grupo.idMateria
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        val ok = onEliminarGrupo(grupo.id!!)
                                        if (ok) {
                                            Toast.makeText(context, "Grupo eliminado", Toast.LENGTH_SHORT).show()
                                            cargarDatos()
                                        } else {
                                            Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                }
                                IconButton(onClick = {
                                    // Navegar a la pantalla de código QR
                                    grupo.idQr?.let { idQr ->
                                        navController.navigate("grupo_qr/${grupo.id}/${grupo.nombre}/${idQr}")
                                    } ?: run {
                                        Toast.makeText(context, "Este grupo no tiene código QR asignado", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Default.QrCode, contentDescription = "Código QR")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Función para generar un bitmap de código QR a partir de texto
fun generateQRCode(content: String, width: Int = 512, height: Int = 512): Bitmap? {
    try {
        val bitMatrix = MultiFormatWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            width,
            height,
            null
        )

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                // Usamos el color de android.graphics en lugar del Color de Compose
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        return bitmap
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

// Pantalla para mostrar el QR de un grupo
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrupoQRScreen(
    navController: NavController,
    grupoId: Int,
    grupoNombre: String,
    qrCode: String
) {
    val qrBitmap = remember {
        generateQRCode(qrCode)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Código QR de grupo") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Grupo: $grupoNombre",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Código QR para asistencia",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Card(
                modifier = Modifier
                    .size(300.dp)
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    qrBitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Código QR",
                            modifier = Modifier
                                .size(250.dp)
                                .padding(8.dp),
                            contentScale = ContentScale.Fit
                        )
                    } ?: Text("Error al generar código QR")
                }
            }

            Text(
                text = "Haz que los alumnos escaneen este código para registrar su asistencia",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
