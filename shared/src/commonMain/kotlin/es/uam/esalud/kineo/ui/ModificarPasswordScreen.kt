package es.uam.esalud.kineo.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kineo.shared.generated.resources.Res
import kineo.shared.generated.resources.logo_kineo_general
import org.jetbrains.compose.resources.painterResource

@Composable
fun ModificarPasswordScreen(
    mensaje: String?,
    onCambiar: (actual: String, nueva: String) -> Unit,
    onVolver: () -> Unit
) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo
        Image(
            painter = painterResource(Res.drawable.logo_kineo_general),
            contentDescription = "Logo Kineo",
            modifier = Modifier.size(120.dp)
        )

        Spacer(Modifier.height(16.dp))


        Text(
            text = "Modificar la contraseña",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))


        Column(
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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

            TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}