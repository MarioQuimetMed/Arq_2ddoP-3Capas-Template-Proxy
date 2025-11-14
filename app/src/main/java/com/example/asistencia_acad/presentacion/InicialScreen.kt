package com.example.asistencia_acad.presentacion

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InicialScreen(
    onEstudianteClick: () -> Unit = {},
    onDocenteClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = onEstudianteClick) {
            Text("Registrar Asistencia como estudiante")
        }
        Button(onClick = onDocenteClick) {
            Text("Iniciar como Docente")
        }
    }
}
