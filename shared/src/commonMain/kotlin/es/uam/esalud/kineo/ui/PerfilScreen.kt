package es.uam.esalud.kineo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kineo.shared.generated.resources.Res
import kineo.shared.generated.resources.emoji
import org.jetbrains.compose.resources.painterResource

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
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Mi perfil",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Image(
            painter = painterResource(Res.drawable.emoji),
            contentDescription = "Avatar",
            modifier = Modifier.size(96.dp)
        )

        Spacer(Modifier.height(16.dp))


        Column(
            modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (editando) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            onGuardarNombre(texto.trim())
                            editando = false
                        },
                        enabled = texto.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Guardar") }
                    TextButton(
                        onClick = {
                            texto = nombre ?: ""
                            editando = false
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancelar") }
                }
            } else {
                Text(
                    "Nombre: ${nombre ?: "..."}",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Text("Email: ${email ?: "..."}", textAlign = TextAlign.Center)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { texto = nombre ?: ""; editando = true },
                        modifier = Modifier.weight(1f)
                    ) { Text("Modificar nombre") }
                    OutlinedButton(
                        onClick = onCerrarSesion,
                        modifier = Modifier.weight(1f)
                    ) { Text("Cerrar sesión") }
                }
            }

            HorizontalDivider()

            Text(
                "Mi profesional",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(medico)
                    if (chatDisponible) {
                        Button(onClick = onAbrirChat, modifier = Modifier.fillMaxWidth()) {
                            Text("💬 Chat con mi profesional")
                        }
                    }
                    OutlinedButton(
                        onClick = onElegirProfesional,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Buscar / cambiar profesional") }
                }
            }

            Button(onClick = onCambiarPassword, modifier = Modifier.fillMaxWidth()) {
                Text("Modificar la contraseña")
            }
            TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}