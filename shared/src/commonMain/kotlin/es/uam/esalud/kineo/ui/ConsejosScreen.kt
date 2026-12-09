package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.Consejo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsejosScreen(
    consejos: List<Consejo>,
    onVolver: () -> Unit
) {
    var filtro by remember { mutableStateOf<String?>(null) }
    val patologias = consejos.map { it.patologia }.distinct()
    val visibles = if (filtro == null) consejos else consejos.filter { it.patologia == filtro }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Text("Consejos para la vida diaria", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filtro == null, onClick = { filtro = null }, label = { Text("Todos") })
            patologias.forEach { p ->
                FilterChip(selected = filtro == p, onClick = { filtro = p }, label = { Text(p) })
            }
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(visibles) { c ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(c.titulo, style = MaterialTheme.typography.titleMedium)
                        Text(c.patologia, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Text(c.texto)
                    }
                }
            }
        }
    }
}