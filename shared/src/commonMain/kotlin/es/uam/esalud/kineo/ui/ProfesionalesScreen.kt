package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.Profesional

@Composable
fun ProfesionalesScreen(
    profesionales: List<Profesional>,
    seleccionado: Profesional?,
    onSeleccionar: (Profesional) -> Unit,
    onVolver: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    val visibles = profesionales.filter {
        it.nombre.contains(busqueda.trim(), ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Text("Mi profesional", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar por nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        if (visibles.isEmpty()) {
            Text("No se ha encontrado ningún profesional.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(visibles) { p ->
                    val elegido = p == seleccionado
                    Card(
                        onClick = { onSeleccionar(p) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("${p.especialidad} · ${p.centro}")
                            if (elegido) Text("✓ Seleccionado", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}