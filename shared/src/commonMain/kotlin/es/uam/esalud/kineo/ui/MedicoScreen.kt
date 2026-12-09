package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.Ejercicio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicoScreen(
    nombre: String?,
    pacientes: List<String>,
    banco: List<Pair<String, Ejercicio>>,
    totalAsignados: Int,
    onAsignar: (paciente: String, exerciseId: String, ejercicio: Ejercicio, sets: Int, reps: Int) -> Unit,
    onCerrarSesion: () -> Unit
) {
    var paciente by remember { mutableStateOf(pacientes.first()) }
    var elegido by remember { mutableStateOf(banco.first()) }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var mensaje by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Panel del profesional", style = MaterialTheme.typography.headlineMedium)
        Text("Dr/a. ${nombre ?: ""}")

        Text("Paciente", style = MaterialTheme.typography.titleMedium)
        pacientes.forEach { p ->
            FilterChip(
                selected = p == paciente,
                onClick = { paciente = p },
                label = { Text(p) }
            )
        }

        Text("Ejercicio", style = MaterialTheme.typography.titleMedium)
        banco.forEach { par ->
            FilterChip(
                selected = par.first == elegido.first,
                onClick = { elegido = par },
                label = { Text(par.second.title) }
            )
        }

        OutlinedTextField(
            value = sets,
            onValueChange = { sets = it },
            label = { Text("Series") },
            singleLine = true
        )
        OutlinedTextField(
            value = reps,
            onValueChange = { reps = it },
            label = { Text("Repeticiones") },
            singleLine = true
        )

        Button(
            onClick = {
                onAsignar(
                    paciente,
                    elegido.first,
                    elegido.second,
                    sets.toIntOrNull() ?: 1,
                    reps.toIntOrNull() ?: 1
                )
                mensaje = "Asignado: ${elegido.second.title} a $paciente"
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("Asignar ejercicio") }

        mensaje?.let { Text(it) }
        Text("Ejercicios asignados en total: $totalAsignados")

        OutlinedButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
    }
}