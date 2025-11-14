package com.example.asistencia_acad.presentacion

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch

data class NavegacionItem(val titulo: String, val onItemClick: () -> Unit)

// Datos del formulario de horario que deben persistir entre navegaciones
data class FormularioHorarioState(
    var diaSeleccionado: String = "Lunes",
    var horaInicio: String = "07:00",
    var horaFin: String = "09:00",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDocenteScreen(
    navController: NavController,
    onNavegacionSeleccionada: (Int) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // ViewModel compartido para horarios que manejará el SavedStateHandle
    val horarioViewModel = viewModel<HorarioViewModel>()

    // Estados que persisten usando remember con keys específicas
    var contenidoPantalla by remember(navController) {
        mutableStateOf(navController.currentBackStackEntry?.savedStateHandle?.get<Int>("home_pantalla_actual") ?: -1)
    }
    var pantallaTitulo by remember(navController) {
        mutableStateOf(navController.currentBackStackEntry?.savedStateHandle?.get<String>("home_titulo_actual") ?: "Home Docente")
    }

    // Guardar estado cuando cambian
    LaunchedEffect(contenidoPantalla, pantallaTitulo) {
        navController.currentBackStackEntry?.savedStateHandle?.set("home_pantalla_actual", contenidoPantalla)
        navController.currentBackStackEntry?.savedStateHandle?.set("home_titulo_actual", pantallaTitulo)
    }

    // Instancias para operaciones
    val pMateria = remember { P_Materia() }
    val pGrupo = remember { P_Grupo() }
    val pAlumno = remember { P_Alumno() }
    val pInscripcion = remember { P_Asignacion() }

    // Lista de opciones de navegación
    val opcionesNavegacion = listOf(
        NavegacionItem("Materias") {
            pantallaTitulo = "Materias"
            contenidoPantalla = 0
        },
        NavegacionItem("Grupos") {
            pantallaTitulo = "Grupos"
            contenidoPantalla = 1
        },
        NavegacionItem("Alumnos") {
            pantallaTitulo = "Alumnos"
            contenidoPantalla = 2
        },
        NavegacionItem("Asignaciones") {
            pantallaTitulo = "Asignaciones"
            contenidoPantalla = 3
        },
        NavegacionItem("Horarios") {
            pantallaTitulo = "Horarios"
            contenidoPantalla = 4
            onNavegacionSeleccionada(4)
        },
        NavegacionItem("Asistencia") {
            pantallaTitulo = "Asistencia"
            contenidoPantalla = 5
            onNavegacionSeleccionada(5)
        }
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menú Docente",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Elementos del menú de navegación
                opcionesNavegacion.forEachIndexed { index, item ->
                    NavigationDrawerItem(
                        label = { Text(item.titulo) },
                        selected = contenidoPantalla == index,
                        onClick = {
                            item.onItemClick()
                            scope.launch {
                                drawerState.close()
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(pantallaTitulo) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menú de navegación"
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (contenidoPantalla) {
                    0 -> {
                        // Mostrar la pantalla de materias
                        MateriasScreen(pMateria = pMateria)
                    }
                    1 -> {
                        // Mostrar la pantalla de grupos
                        GrupoScreen(pGrupo = pGrupo , navController = navController,)
                    }
                    2 -> {
                        // Mostrar la pantalla de alumnos
                        AlumnoScreen(pAlumno = pAlumno)
                    }
                    3 -> {
                        // Mostrar la pantalla de inscripciones
                        AsignacionScreen(pInscripcion = pInscripcion)
                    }
                    4 -> {
                        // Mostrar la pantalla de horarios usando navegación tradicional
                        HorarioScreen(
                            navController = navController,
                            viewModel = horarioViewModel
                        )
                    }
                    5 -> {
                        AsistenciaDocenteScreen(navController = navController)
                    }
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Bienvenido al panel de docente",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(16.dp))
                            Text("Seleccione una opción del menú para comenzar",
                                modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }
    }
}
