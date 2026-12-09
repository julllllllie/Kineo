package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DialogoDolor(
    onGuardar: (dolor: Int, comentario: String) -> Unit,
    onCancelar: () -> Unit
) {
    var dolor by remember { mutableStateOf(0) }
    var comentario by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("¿Cómo ha ido?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Dolor durante el ejercicio: $dolor / 10")
                Slider(
                    value = dolor.toFloat(),
                    onValueChange = { nuevo -> dolor = nuevo.toInt() },
                    valueRange = 0f..10f,
                    steps = 9
                )
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it },
                    label = { Text("Comentario (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onGuardar(dolor, comentario.trim()) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}