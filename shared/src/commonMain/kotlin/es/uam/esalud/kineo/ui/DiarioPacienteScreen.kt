package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.RegistroEjercicio

@Composable
fun DiarioPacienteScreen(
    paciente: String,
    entradas: List<Pair<String, RegistroEjercicio>>,
    onVolver: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Text("Diario de $paciente", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        if (entradas.isEmpty()) {
            Text("Todavía no ha completado ningún ejercicio.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(entradas) { (titulo, r) ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(titulo, style = MaterialTheme.typography.titleMedium)
                            Text("Dolor: ${r.dolor} / 10")
                            if (r.comentario.isNotBlank()) Text("Comentario: ${r.comentario}")
                        }
                    }
                }
            }
        }
    }
}