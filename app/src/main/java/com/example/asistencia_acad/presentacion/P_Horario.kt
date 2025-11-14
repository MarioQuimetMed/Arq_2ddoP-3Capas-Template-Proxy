package com.example.asistencia_acad.presentacion

    import android.Manifest
    import android.annotation.SuppressLint
    import android.content.Context
    import android.content.pm.PackageManager
    import android.location.LocationManager
    import android.os.Looper
    import android.widget.Toast
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.filled.ArrowBack
    import androidx.compose.material.icons.filled.*
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.runtime.saveable.rememberSaveable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.unit.dp
    import androidx.core.content.ContextCompat
    import androidx.lifecycle.compose.collectAsStateWithLifecycle
    import androidx.navigation.NavController
    import com.example.asistencia_acad.datos.Grupo
    import com.example.asistencia_acad.datos.Horario
    import com.example.asistencia_acad.datos.Materia
    import com.example.asistencia_acad.negocio.N_Grupo
    import com.example.asistencia_acad.negocio.N_Horario
    import com.example.asistencia_acad.negocio.N_Materia
    import com.google.android.gms.location.*
    import com.google.android.gms.maps.model.CameraPosition
    import com.google.android.gms.maps.model.LatLng
    import com.google.maps.android.compose.*
    import kotlinx.coroutines.flow.MutableStateFlow
    import kotlinx.coroutines.flow.StateFlow
    import kotlinx.coroutines.flow.asStateFlow
    import kotlinx.coroutines.flow.update
    import kotlinx.coroutines.launch
    
    class P_Horario {
        private val nHorario = N_Horario()
        private val nGrupo = N_Grupo()
        private val nMateria = N_Materia()
        // Estado para manejar ubicaciones seleccionadas
        private val _ubicacionSeleccionada = MutableStateFlow<Pair<Float, Float>?>(null)
        val ubicacionSeleccionada: StateFlow<Pair<Float, Float>?> = _ubicacionSeleccionada.asStateFlow()
    
        suspend fun crearHorario(
            dia: String,
            horaIni: String,
            horaFin: String,
            idGrupo: Int,
            lat: Float,
            long: Float
        ): Horario? {
            return nHorario.crearHorario(dia, horaIni, horaFin, idGrupo, lat, long)
        }


        suspend fun obtenerHorariosPorGrupo(idGrupo: Int): List<Horario> {
            return nHorario.obtenerHorariosPorGrupo(idGrupo)
        }
    
        suspend fun editarHorario(
            id: Int,
            dia: String? ,
            horaIni: String? ,
            horaFin: String? ,
            lat: Float? ,
            long: Float?
        ): Boolean {
            return nHorario.editarHorario(id, dia, horaIni, horaFin, lat, long)
        }
    
        suspend fun eliminarHorario(id: Int): Boolean {
            return nHorario.eliminarHorario(id)
        }
    
        suspend fun obtenerGrupos(): List<Grupo> {
            return nGrupo.obtenerGrupos()
        }
    
        suspend fun obtenerMaterias(): List<Materia> {
            return nMateria.obtenerMaterias()
        }
    
        suspend fun obtenerGruposPorMateria(idMateria: Int): List<Grupo> {
            return nGrupo.obtenerGruposPorMateria(idMateria)
        }



        // Método para actualizar la ubicación seleccionada
        fun setUbicacionSeleccionada(lat: Float, long: Float) {
            _ubicacionSeleccionada.update { Pair(lat, long) }
        }
    
        // Método para limpiar la ubicación seleccionada
        fun limpiarUbicacionSeleccionada() {
            _ubicacionSeleccionada.update { null }
        }
    }
    
    // Variable global para mantener el estado entre recomposiciones
    private val estadoHorarioGlobal = mutableStateMapOf<String, Any>()
    
    // Componente reutilizable para formularios de horario (crear y editar) - MOVIDO ANTES DE SU USO
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun FormularioHorario(
        titulo: String,
        diaSeleccionado: String,
        horaInicio: String,
        horaFin: String,
        tieneUbicacion: Boolean,
        latitud: Float,
        longitud: Float,
        isLoading: Boolean,
        diasSemana: List<String>,
        onDiaChange: (String) -> Unit,
        onHoraInicioChange: (String) -> Unit,
        onHoraFinChange: (String) -> Unit,
        onSeleccionarUbicacion: () -> Unit,
        onCancelar: () -> Unit,
        onGuardar: () -> Unit,
        textoBotonGuardar: String = "Guardar Horario"
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium
        )

        // Selección de día
        var expandedDiaMenu by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedDiaMenu,
            onExpandedChange = { expandedDiaMenu = it }
        ) {
            OutlinedTextField(
                value = diaSeleccionado,
                onValueChange = {},
                readOnly = true,
                label = { Text("Día de la semana") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDiaMenu)
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )

            ExposedDropdownMenu(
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
            onValueChange = onHoraInicioChange,
            label = { Text("Hora de inicio (HH:MM)") },
            modifier = Modifier.fillMaxWidth()
        )

        // Hora de fin
        OutlinedTextField(
            value = horaFin,
            onValueChange = onHoraFinChange,
            label = { Text("Hora de fin (HH:MM)") },
            modifier = Modifier.fillMaxWidth()
        )

        // Botón de ubicación
        if (tieneUbicacion) {
            Text(
                text = "Ubicación seleccionada: $latitud, $longitud",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = onSeleccionarUbicacion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar ubicación")
            }
        } else {
            Button(
                onClick = onSeleccionarUbicacion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seleccionar ubicación")
            }
        }

        // Botones de acción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onGuardar,
                enabled = tieneUbicacion && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(textoBotonGuardar)
                }
            }
        }
    }

    // Componente para mostrar un horario en una tarjeta - MOVIDO ANTES DE SU USO
    @Composable
    fun HorarioItemCard(
        horario: Horario,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = horario.dia,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${horario.hora_ini} - ${horario.hora_fin}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Ubicación: ${horario.lat}, ${horario.long}",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                    }
                }
            }
        }
    }

    // Pantalla principal unificada para horarios - TODO EN UNA SOLA SCREEN CON VIEWMODEL
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun HorarioScreen(
        navController: NavController? = null,
        viewModel: HorarioViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    ) {
        val context = LocalContext.current
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        // Escuchar cuando regresa del mapa con la ubicación seleccionada
        LaunchedEffect(navController) {
            navController?.currentBackStackEntry?.savedStateHandle?.let { savedStateHandle ->
                savedStateHandle.getLiveData<Pair<Float, Float>>("ubicacion_seleccionada")
                    .observeForever { ubicacion ->
                        ubicacion?.let { (lat, lng) ->
                            viewModel.procesarUbicacionDelMapa(lat, lng)
                            // Limpiar el dato para evitar que se procese múltiples veces
                            savedStateHandle.remove<Pair<Float, Float>>("ubicacion_seleccionada")
                        }
                    }
            }
        }

        // Mostrar errores si existen
        LaunchedEffect(uiState.error) {
            uiState.error?.let { error ->
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                viewModel.limpiarError()
            }
        }

        val diasSemana = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

        Scaffold(

        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // PASO 1: Menú desplegable de MATERIAS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Seleccionar Materia",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        if (uiState.isLoading && uiState.materias.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {
                            var isMateriaExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = isMateriaExpanded,
                                onExpandedChange = { isMateriaExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = uiState.materiaSeleccionada?.nombre
                                        ?: "Seleccione una materia",
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMateriaExpanded)
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )

                                ExposedDropdownMenu(
                                    expanded = isMateriaExpanded,
                                    onDismissRequest = { isMateriaExpanded = false }
                                ) {
                                    uiState.materias.forEach { materia ->
                                        DropdownMenuItem(
                                            text = { Text(materia.nombre) },
                                            onClick = {
                                                viewModel.setMateria(materia)
                                                isMateriaExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // PASO 2: Menú desplegable de GRUPOS (solo se muestra si hay una materia seleccionada)
                if (uiState.materiaSeleccionada != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Seleccionar Grupo de ${uiState.materiaSeleccionada!!.nombre}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            if (uiState.grupos.isEmpty()) {
                                Text(
                                    text = "No hay grupos disponibles para esta materia",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                var isGrupoExpanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = isGrupoExpanded,
                                    onExpandedChange = { isGrupoExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = uiState.grupoSeleccionado?.nombre
                                            ?: "Seleccione un grupo",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isGrupoExpanded)
                                        },
                                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )

                                    ExposedDropdownMenu(
                                        expanded = isGrupoExpanded,
                                        onDismissRequest = { isGrupoExpanded = false }
                                    ) {
                                        uiState.grupos.forEach { grupo ->
                                            DropdownMenuItem(
                                                text = { Text(grupo.nombre) },
                                                onClick = {
                                                    viewModel.setGrupo(grupo)
                                                    isGrupoExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // PASO 3: Formulario para crear horario (solo si hay grupo seleccionado y showCrearForm es true)
                if (uiState.grupoSeleccionado != null && uiState.showCrearForm) {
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
                            FormularioHorario(
                                titulo = "Crear Nuevo Horario para ${uiState.grupoSeleccionado!!.nombre}",
                                diaSeleccionado = uiState.diaSeleccionado,
                                horaInicio = uiState.horaInicio,
                                horaFin = uiState.horaFin,
                                tieneUbicacion = uiState.tieneUbicacion,
                                latitud = uiState.latitud,
                                longitud = uiState.longitud,
                                isLoading = uiState.isLoading,
                                diasSemana = diasSemana,
                                onDiaChange = { viewModel.setDia(it) },
                                onHoraInicioChange = { viewModel.setHoraInicio(it) },
                                onHoraFinChange = { viewModel.setHoraFin(it) },
                                onSeleccionarUbicacion = {
                                    // Usar navegación tradicional siempre
                                    if (uiState.tieneUbicacion) {
                                        navController?.navigate("mapa_ubicacion/${uiState.latitud}/${uiState.longitud}/horario_editar")
                                    } else {
                                        navController?.navigate("mapa_ubicacion/0.0/0.0/horario_nuevo")
                                    }
                                },
                                onCancelar = { viewModel.resetearFormulario() },
                                onGuardar = { viewModel.crearHorario() }
                            )
                        }
                    }
                }

                // PASO 3.1: Formulario para EDITAR horario (solo si hay grupo seleccionado y showEditarForm es true)
                if (uiState.grupoSeleccionado != null && uiState.showEditarForm) {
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
                            FormularioHorario(
                                titulo = "Editar Horario (ID: ${uiState.horarioEnEdicion?.id})",
                                diaSeleccionado = uiState.diaSeleccionado,
                                horaInicio = uiState.horaInicio,
                                horaFin = uiState.horaFin,
                                tieneUbicacion = uiState.tieneUbicacion,
                                latitud = uiState.latitud,
                                longitud = uiState.longitud,
                                isLoading = uiState.isLoading,
                                diasSemana = diasSemana,
                                onDiaChange = { viewModel.setDia(it) },
                                onHoraInicioChange = { viewModel.setHoraInicio(it) },
                                onHoraFinChange = { viewModel.setHoraFin(it) },
                                onSeleccionarUbicacion = {
                                    navController?.navigate("mapa_ubicacion/${uiState.latitud}/${uiState.longitud}/horario_editar")
                                },
                                onCancelar = { viewModel.cancelarEdicion() },
                                onGuardar = { viewModel.guardarEdicionHorario() },
                                textoBotonGuardar = "Actualizar Horario"
                            )
                        }
                    }
                }

                // PASO 4: Lista de horarios (solo se muestra si hay un grupo seleccionado) - MOVIDO FUERA DEL FORMULARIO DE EDITAR
                if (uiState.grupoSeleccionado != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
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
                                    text = "Horarios de ${uiState.grupoSeleccionado!!.nombre} - ${uiState.materiaSeleccionada!!.nombre}",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )

                                if (!uiState.showCrearForm && !uiState.showEditarForm) {
                                    Button(
                                        onClick = { viewModel.mostrarFormulario(true) }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Agregar")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Nuevo")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (uiState.horarios.isEmpty()) {
                                Text(
                                    text = "No hay horarios registrados para este grupo",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.horarios.forEach { horario ->
                                        HorarioItemCard(
                                            horario = horario,
                                            onEdit = {
                                                // Conectar funcionalidad de edición
                                                viewModel.iniciarEdicionHorario(horario)
                                            },
                                            onDelete = {
                                                viewModel.eliminarHorario(horario.id!!)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // Función para obtener la ubicación actual del dispositivo - MOVIDA ANTES DE SU USO
    @SuppressLint("MissingPermission")
    fun getDeviceLocation(
        context: Context,
        fusedLocationClient: FusedLocationProviderClient,
        callback: (LatLng?) -> Unit
    ) {
        try {
            val locationManager =
                context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val isNetworkEnabled =
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

            if (!isGpsEnabled && !isNetworkEnabled) {
                Toast.makeText(
                    context,
                    "Por favor active la ubicación en su dispositivo",
                    Toast.LENGTH_SHORT
                ).show()
                callback(null)
                return
            }

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    callback(LatLng(location.latitude, location.longitude))
                } else {
                    val locationRequest =
                        LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                            .setWaitForAccurateLocation(false)
                            .setMinUpdateIntervalMillis(5000)
                            .setMaxUpdateDelayMillis(10000)
                            .build()

                    val locationCallback = object : LocationCallback() {
                        override fun onLocationResult(locationResult: LocationResult) {
                            for (location in locationResult.locations) {
                                if (location != null) {
                                    callback(LatLng(location.latitude, location.longitude))
                                    fusedLocationClient.removeLocationUpdates(this)
                                    return
                                }
                            }
                            callback(null)
                            fusedLocationClient.removeLocationUpdates(this)
                        }
                    }

                    fusedLocationClient.requestLocationUpdates(
                        locationRequest,
                        locationCallback,
                        Looper.getMainLooper()
                    )
                }
            }.addOnFailureListener {
                Toast.makeText(
                    context,
                    "Error al obtener la ubicación: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
                callback(null)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            callback(null)
        }
    }

    // Pantalla del mapa para seleccionar ubicación - Versión compatible con HomeDocenteScreen
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MapaUbicacionScreen(
        latInicial: Float,
        longInicial: Float,
        onUbicacionSeleccionada: (Float, Float) -> Unit,
        onBackPressed: () -> Unit = {}
    ) {
        val context = LocalContext.current

        // Estado del mapa
        val posicionInicial = LatLng(latInicial.toDouble(), longInicial.toDouble())
        var ubicacionSeleccionada by remember { mutableStateOf(posicionInicial) }
        var permisoUbicacion by remember { mutableStateOf(false) }
        var isRequestingLocation by remember { mutableStateOf(false) }

        // Cliente de ubicación
        val fusedLocationClient = remember {
            LocationServices.getFusedLocationProviderClient(context)
        }

        // Launcher para permisos
        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            permisoUbicacion = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (permisoUbicacion && isRequestingLocation) {
                getDeviceLocation(context, fusedLocationClient) { location ->
                    location?.let {
                        ubicacionSeleccionada = it
                    }
                    isRequestingLocation = false
                }
            } else if (isRequestingLocation) {
                Toast.makeText(context, "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show()
                isRequestingLocation = false
            }
        }

        // Verificar permisos al inicio
        LaunchedEffect(Unit) {
            val fineLocationPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            val coarseLocationPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

            permisoUbicacion = fineLocationPermission == PackageManager.PERMISSION_GRANTED ||
                    coarseLocationPermission == PackageManager.PERMISSION_GRANTED

            // Si no tenemos ubicación inicial y tenemos permisos, obtener ubicación actual
            if (permisoUbicacion && latInicial == 0f && longInicial == 0f) {
                getDeviceLocation(context, fusedLocationClient) { location ->
                    location?.let {
                        ubicacionSeleccionada = it
                    }
                }
            }
        }

        // Estado de la cámara
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(ubicacionSeleccionada, 15f)
        }

        // Actualizar posición del marcador cuando se mueve la cámara
        LaunchedEffect(cameraPositionState.position) {
            ubicacionSeleccionada = cameraPositionState.position.target
        }

        // Usar Scaffold para evitar superposiciones con elementos del sistema
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Mapa
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isMyLocationEnabled = permisoUbicacion,
                        mapType = MapType.NORMAL
                    ),
                    onMapClick = { latLng ->
                        ubicacionSeleccionada = latLng
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, cameraPositionState.position.zoom)
                    }
                ) {
                    Marker(
                        state = MarkerState(position = ubicacionSeleccionada),
                        title = "Ubicación seleccionada"
                    )
                }

                // Tarjeta con coordenadas lat/long en la parte superior
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Lat: ${String.format("%.6f", ubicacionSeleccionada.latitude)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Lon: ${String.format("%.6f", ubicacionSeleccionada.longitude)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Botón para mi ubicación actual (esquina inferior izquierda)
                FloatingActionButton(
                    onClick = {
                        isRequestingLocation = true
                        if (permisoUbicacion) {
                            getDeviceLocation(context, fusedLocationClient) { location ->
                                location?.let {
                                    ubicacionSeleccionada = it
                                    cameraPositionState.position = CameraPosition.fromLatLngZoom(it, 15f)
                                } ?: run {
                                    Toast.makeText(context, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show()
                                }
                                isRequestingLocation = false
                            }
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                ) {
                    if (isRequestingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            Icons.Default.MyLocation,
                            contentDescription = "Mi ubicación",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                // Botón para confirmar ubicación (esquina inferior derecha)
                FloatingActionButton(
                    onClick = {
                        val lat = ubicacionSeleccionada.latitude.toFloat()
                        val lng = ubicacionSeleccionada.longitude.toFloat()
                        Toast.makeText(context, "Ubicación confirmada", Toast.LENGTH_SHORT).show()
                        onUbicacionSeleccionada(lat, lng)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.secondary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Confirmar ubicación",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
