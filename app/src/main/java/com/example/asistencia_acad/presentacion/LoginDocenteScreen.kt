package com.example.asistencia_acad.presentacion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import android.util.Patterns

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginDocenteScreen(
    onLoginSuccess: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isEmailError by remember { mutableStateOf(false) }
    var isPasswordError by remember { mutableStateOf(false) }
    var emailErrorMessage by remember { mutableStateOf("") }
    var passwordErrorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    // Función de validación de correo electrónico
    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun correoYpassword(): Boolean {
        if(email == "veizagaUwU@gmail.com" && password == "123456"){
            return true;
        }else{
            return false;
        }
    }

    // Función para validar el formulario completo
    fun validateForm(): Boolean {
        var isValid = true

        if (!isValidEmail(email)) {
            isEmailError = true
            emailErrorMessage = if (email.isEmpty()) "El correo es requerido" else "Correo electrónico inválido"
            isValid = false
        } else {
            isEmailError = false
            emailErrorMessage = ""
        }

        if (password.isEmpty()) {
            isPasswordError = true
            passwordErrorMessage = "La contraseña es requerida"
            isValid = false
        } else if (password.length < 6) {
            isPasswordError = true
            passwordErrorMessage = "La contraseña debe tener al menos 6 caracteres"
            isValid = false
        } else {
            isPasswordError = false
            passwordErrorMessage = ""
        }

        if(!correoYpassword()){
            isValid = false
            emailErrorMessage = "correo mal che"
        }

        return isValid
    }


    // Función para procesar el inicio de sesión
    fun handleLogin() {
        if (validateForm()) {
            isLoading = true
        }
    }

    // Efecto para manejar el estado de carga
    LaunchedEffect(isLoading) {
        if (isLoading) {
            kotlinx.coroutines.delay(1000)
            isLoading = false
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Iniciar Sesión - Docente",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 32.dp),
            textAlign = TextAlign.Center
        )

        // Campo de correo
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                if (isEmailError) validateForm()
            },
            label = { Text("Correo Electrónico") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            isError = isEmailError,
            supportingText = {
                if (isEmailError) {
                    Text(emailErrorMessage)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true
        )

        // Campo de contraseña
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                if (isPasswordError) validateForm()
            },
            label = { Text("Contraseña") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            visualTransformation = PasswordVisualTransformation(),
            isError = isPasswordError,
            supportingText = {
                if (isPasswordError) {
                    Text(passwordErrorMessage)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    handleLogin()
                }
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { handleLogin() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Iniciar Sesión")
            }
        }
    }
}
