package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PerfilScreen(
    nombre: String?,
    email: String?,
    medico: String,
    onGuardarNombre: (String) -> Unit,
    onCambiarPassword: () -> Unit,
    onCerrarSesion: () -> Unit,
    onVolver: () -> Unit,
    chatDisponible: Boolean,
    onAbrirChat: () -> Unit,
    onElegirProfesional: () -> Unit
) {
    var editando by remember { mutableStateOf(false) }
    var texto by remember { mutableStateOf(nombre ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)

        Text("Información personal", style = MaterialTheme.typography.titleMedium)
        if (editando) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        onGuardarNombre(texto.trim())
                        editando = false
                    },
                    enabled = texto.isNotBlank()
                ) { Text("Guardar") }
                TextButton(onClick = {
                    texto = nombre ?: ""
                    editando = false
                }) { Text("Cancelar") }
            }
        } else {
            Text("Nombre: ${nombre ?: "..."}")
            OutlinedButton(onClick = { texto = nombre ?: ""; editando = true }) {
                Text("Modificar nombre")
            }
        }
        Text("Email: ${email ?: "..."}")

        Text("Mi profesional", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(medico, modifier = Modifier.padding(16.dp))
            if (chatDisponible) {
                Button(onClick = onAbrirChat, modifier = Modifier.fillMaxWidth()) {
                    Text("💬 Chat con mi profesional")
                }
            }
            OutlinedButton(onClick = onElegirProfesional) { Text("Buscar / cambiar profesional") }
        }

        Button(onClick = onCambiarPassword) { Text("Modificar la contraseña") }
        OutlinedButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
        TextButton(onClick = onVolver) { Text("Volver") }
    }
}