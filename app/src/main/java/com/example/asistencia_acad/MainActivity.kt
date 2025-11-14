package com.example.asistencia_acad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.asistencia_acad.presentacion.*
import com.example.asistencia_acad.ui.theme.Asistencia_acadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Asistencia_acadTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "inicial") {
        composable("inicial") {
            InicialScreen(
                onEstudianteClick = {
                    // Navegar a la pantalla de registrar asistencia para estudiante
                    navController.navigate("registrar_asistencia")
                },
                onDocenteClick = {
                    // Navegar a la pantalla de login del docente
                    navController.navigate("login_docente")
                }
            )
        }

        composable("login_docente") {
            LoginDocenteScreen(
                onLoginSuccess = {
                    // Al iniciar sesión correctamente, navegar a la pantalla principal del docente
                    navController.navigate("docente") {
                        // Elimina las pantallas anteriores del backstack para evitar volver al login
                        popUpTo("inicial") { inclusive = false }
                    }
                }
            )
        }

        composable("docente") {
            // Pasamos el navController principal a HomeDocenteScreen
            HomeDocenteScreen(navController = navController)
            // Ya no necesitamos el parámetro onNavegacionSeleccionada porque todo se maneja dentro del drawer
        }

        // Ruta para registrar asistencia (estudiante)
        composable("registrar_asistencia") {
            RegistrarAsistenciaScreen(navController = navController)
        }

        // Ruta para lista de alumnos asistencia (después del QR)
        composable("lista_alumnos_asistencia/{grupoId}") { backStackEntry ->
            val grupoId = backStackEntry.arguments?.getString("grupoId")?.toIntOrNull() ?: 0
            ListaAlumnosAsistenciaScreen(
                grupoId = grupoId,
                navController = navController
            )
        }

        // Ruta para gestión de asistencia del docente
        composable("asistencia_docente") {
            AsistenciaDocenteScreen(navController = navController)
        }

        // Mantener la ruta del mapa si la necesitas
        composable("mapa_ubicacion/{lat}/{lng}/{origen}") { backStackEntry ->
            val lat = backStackEntry.arguments?.getString("lat")?.toFloatOrNull() ?: 0.0f
            val lng = backStackEntry.arguments?.getString("lng")?.toFloatOrNull() ?: 0.0f
            val origen = backStackEntry.arguments?.getString("origen") ?: ""

            MapaUbicacionScreen(
                latInicial = lat,
                longInicial = lng,
                onUbicacionSeleccionada = { selectedLat, selectedLng ->
                    // Enviar la ubicación seleccionada de vuelta
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "ubicacion_seleccionada",
                        Pair(selectedLat, selectedLng)
                    )
                    navController.popBackStack()
                },
                onBackPressed = {
                    navController.popBackStack()
                }
            )
        }

        // Ruta para mostrar el QR de un grupo
        composable("grupo_qr/{grupoId}/{grupoNombre}/{qrCode}") { backStackEntry ->
            val grupoId = backStackEntry.arguments?.getString("grupoId")?.toIntOrNull() ?: 0
            val grupoNombre = backStackEntry.arguments?.getString("grupoNombre") ?: ""
            val qrCode = backStackEntry.arguments?.getString("qrCode") ?: ""
            GrupoQRScreen(
                navController = navController,
                grupoId = grupoId,
                grupoNombre = grupoNombre,
                qrCode = qrCode
            )
        }
    }
}
