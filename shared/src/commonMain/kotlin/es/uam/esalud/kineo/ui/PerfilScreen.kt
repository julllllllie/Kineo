package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PerfilScreen(
    nombre: String?,
    email: String?,
    onCambiarPassword: () -> Unit,
    onCerrarSesion: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Text("Nombre: ${nombre ?: "..."}")
        Text("Email: ${email ?: "..."}")

        Button(onClick = onCambiarPassword) { Text("Modificar la contraseña") }
        OutlinedButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
        TextButton(onClick = onVolver) { Text("Volver") }
    }
}