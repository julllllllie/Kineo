package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun ModificarPasswordScreen(
    mensaje: String?,
    onCambiar: (actual: String, nueva: String) -> Unit,
    onVolver: () -> Unit
) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Modificar la contraseña", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = actual,
            onValueChange = { actual = it },
            label = { Text("Contraseña actual") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nueva,
            onValueChange = { nueva = it },
            label = { Text("Nueva contraseña (6 caracteres mínimo)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        mensaje?.let { Text(it) }

        Button(
            onClick = { onCambiar(actual, nueva) },
            enabled = actual.isNotBlank() && nueva.length >= 6,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Validar") }

        TextButton(onClick = onVolver) { Text("Volver") }
    }
}