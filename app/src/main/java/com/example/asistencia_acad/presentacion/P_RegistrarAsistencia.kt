package com.example.asistencia_acad.presentacion

import android.Manifest
import android.annotation.SuppressLint
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.asistencia_acad.negocio.N_Asistencia
import com.example.asistencia_acad.negocio.N_Grupo
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch
import com.example.asistencia_acad.PortraitCaptureActivity
import com.example.asistencia_acad.negocio.N_Horario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.FusedLocationProviderClient
import android.location.Location
import com.example.asistencia_acad.datos.Horario
import kotlinx.coroutines.delay


// Clase P_RegistrarAsistencia que maneja la lógica de presentación para registro de asistencias (alumno)
class P_RegistrarAsistencia {
    private val nAsistencia = N_Asistencia()
    private val nGrupo = N_Grupo()

    suspend fun crearAsistencia(estado: String, fecha: String, idTelefono: String, idAlumno: Int, idHorario: Int): Boolean {
        return nAsistencia.crearAsistencia(estado, fecha, idTelefono, idAlumno, idHorario) != null
    }

    suspend fun regristarAsistenciaAlumno(idAlumno: Int, idHorario: Int, idTelefono: String): Boolean {
        return nAsistencia.regristarAsistenciaAlumno(idAlumno, idHorario, idTelefono)
    }

    suspend fun verificarQR(qrContent: String): Int {
        return nGrupo.existeGrupo(qrContent)
    }

    suspend fun obtenerLista(grupoId: Int, idTelefono: String, lat: Float, long: Float): Pair<List<Alumno>, Int>  {
        return nAsistencia.obtenerLista(grupoId, idTelefono, lat, long)
    }
}

// Pantalla para registrar asistencia escaneando QR
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarAsistenciaScreen(
    navController: NavController,
    pAsistencia: P_RegistrarAsistencia = P_RegistrarAsistencia()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showMessage by remember { mutableStateOf<String?>(null) }

    // Launcher para escanear QR (debe declararse primero)
    val qrScannerLauncher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { result ->
        if (result.contents != null) {
            val qrContent = result.contents
            scope.launch {
                try {
                    val grupoId = pAsistencia.verificarQR(qrContent)
                    if (grupoId > 0) {
                        // QR válido, obtener lista de alumnos
                        navController.navigate("lista_alumnos_asistencia/$grupoId")
                    } else {
                        showMessage = "Código QR no válido"
                    }
                } catch (e: Exception) {
                    showMessage = "Error al verificar QR: ${e.message}"
                }
            }
        }
    }

    // Launcher para permisos de cámara
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Configuración para QR en orientación vertical
            val options = ScanOptions()
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            options.setPrompt("Escanea el código QR del aula")
            options.setBeepEnabled(true)
            options.setBarcodeImageEnabled(true)
            options.setOrientationLocked(true)
            options.setCaptureActivity(PortraitCaptureActivity::class.java)

            qrScannerLauncher.launch(options)
        } else {
            showMessage = "Se necesita permiso de cámara para escanear códigos QR"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Asistencia") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Escanea el código QR del aula",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Escanear Código QR")
            }

            showMessage?.let { message ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

// Pantalla para mostrar lista de alumnos y marcar asistencia
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaAlumnosAsistenciaScreen(
    grupoId: Int,
    navController: NavController,
    pAsistencia: P_RegistrarAsistencia = P_RegistrarAsistencia()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var alumnos by remember { mutableStateOf(listOf<Alumno>()) }
    //Idhorario es in Int
    var idHorario : Int = 0
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }

    // Función para cargar alumnos con ubicación
    @SuppressLint("MissingPermission")
    fun cargarAlumnos() {
        scope.launch @androidx.annotation.RequiresPermission(allOf = [android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION]) {
            isLoading = true
            error = null
            locationError = null

            try {
                val idTelefono = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)

                fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        val lat = location.latitude.toFloat()
                        val long = location.longitude.toFloat()

                        scope.launch {
                            try {
                                val (alumnosObtenidos, idHorarioObtenido) = pAsistencia.obtenerLista(grupoId, idTelefono, lat, long)
                                alumnos = alumnosObtenidos
                                idHorario = idHorarioObtenido
                                isLoading = false

                                if (alumnos.isEmpty()) {
                                    error = "No se encontraron alumnos para este grupo o ya has marcado asistencia hoy."
                                    delay(3000)
                                    navController.navigate("inicial") {
                                        popUpTo("inicial") { inclusive = false }
                                    }
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                error = "Error al cargar alumnos: ${e.message}"
                                delay(3000)
                                navController.navigate("inicial") {
                                    popUpTo("inicial") { inclusive = false }
                                }
                            }
                        }
                    } else {
                        isLoading = false
                        locationError = "No se pudo obtener la ubicación actual. Activa el GPS."
                    }
                }.addOnFailureListener { exception ->
                    isLoading = false
                    locationError = "Error al obtener la ubicación: ${exception.message}"
                }
            } catch (e: Exception) {
                isLoading = false
                error = "Error general: ${e.message}"
            }
        }
    }

    // Launcher para permisos de ubicación
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            cargarAlumnos()
        } else {
            locationError = "Se necesitan permisos de ubicación para verificar la asistencia"
        }
    }

    LaunchedEffect(grupoId) {
        // Solicitar permisos de ubicación al iniciar
        locationPermissionLauncher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Marcar Asistencia") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Obteniendo ubicación y cargando alumnos...")
                    }
                }
            }

            locationError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = locationError!!,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    locationError = null
                                    locationPermissionLauncher.launch(arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ))
                                }
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = error!!,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Redirigiendo a la pantalla inicial...")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(alumnos) { alumno ->
                        AlumnoAsistenciaCard(
                            alumno = alumno,
                            onMarcarAsistencia = { estado ->
                                scope.launch {
                                    try {
                                        val fechaActual = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                        val idTelefono = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                                        val resultado = pAsistencia.crearAsistencia(
                                            estado = estado,
                                            fecha = fechaActual,
                                            idTelefono = idTelefono,
                                            idAlumno = alumno.id!!,
                                            idHorario = idHorario
                                        )
                                        if (resultado) {
                                            Toast.makeText(context, "Asistencia marcada: $estado", Toast.LENGTH_SHORT).show()
                                            // Redirigir al InicialScreen después de marcar asistencia
                                            delay(1000) // Esperar un poco para que el usuario vea el mensaje
                                            navController.navigate("inicial") {
                                                popUpTo("inicial") { inclusive = false }
                                            }
                                        } else {
                                            Toast.makeText(context, "Error al marcar asistencia", Toast.LENGTH_SHORT).show()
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

// Card para marcar asistencia de alumno
@Composable
fun AlumnoAsistenciaCard(
    alumno: Alumno,
    onMarcarAsistencia: (String) -> Unit
) {
    var estadoSeleccionado by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${alumno.nombres} ${alumno.apellidoPaterno} ${alumno.apellidoMaterno}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Teléfono: ${alumno.telefono}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        estadoSeleccionado = "Presente"
                        onMarcarAsistencia("Presente")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estadoSeleccionado == "Presente")
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Presente")
                }

                Button(
                    onClick = {
                        estadoSeleccionado = "Ausente"
                        onMarcarAsistencia("Ausente")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estadoSeleccionado == "Ausente")
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Ausente")
                }

                Button(
                    onClick = {
                        estadoSeleccionado = "Tardanza"
                        onMarcarAsistencia("Tardanza")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estadoSeleccionado == "Tardanza")
                            MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Tardanza")
                }
            }
        }
    }
}
