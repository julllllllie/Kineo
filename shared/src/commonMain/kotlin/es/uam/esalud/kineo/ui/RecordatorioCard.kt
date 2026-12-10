package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RecordatorioCard(
    onProgramar: (hora: Int, minuto: Int) -> Unit,
    onProbar: () -> Unit,
    onCancelar: () -> Unit
) {
    var hora by remember { mutableStateOf("20") }
    var minuto by remember { mutableStateOf("00") }
    var mensaje by remember { mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Recordatorio diario", style = MaterialTheme.typography.titleMedium)
            Text("Te avisaremos si no has terminado tus ejercicios.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hora, onValueChange = { hora = it.take(2) },
                    label = { Text("Hora") }, singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = minuto, onValueChange = { minuto = it.take(2) },
                    label = { Text("Min") }, singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val h = hora.toIntOrNull()
                    val m = minuto.toIntOrNull()
                    if (h != null && m != null && h in 0..23 && m in 0..59) {
                        onProgramar(h, m)
                        mensaje = "Recordatorio a las $h:${m.toString().padStart(2, '0')}"
                    } else {
                        mensaje = "Hora no válida"
                    }
                }) { Text("Activar") }
                OutlinedButton(onClick = { onProbar(); mensaje = "Aviso de prueba en 1 minuto" }) {
                    Text("Probar (1 min)")
                }
                TextButton(onClick = { onCancelar(); mensaje = "Recordatorio cancelado" }) {
                    Text("Cancelar")
                }
            }
            mensaje?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}