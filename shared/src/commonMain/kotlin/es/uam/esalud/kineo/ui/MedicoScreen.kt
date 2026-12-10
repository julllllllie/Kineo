package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.Ejercicio
import es.uam.esalud.kineo.datos.Paciente

@Composable
fun MedicoScreen(
    nombre: String?,
    pacientes: List<Paciente>,
    banco: List<Pair<String, Ejercicio>>,
    totalAsignados: Int,
    onVerDiario: (Paciente) -> Unit,
    onAsignar: (paciente: Paciente, exerciseId: String, ejercicio: Ejercicio, sets: Int, reps: Int) -> Unit,
    onCerrarSesion: () -> Unit
) {
    var paciente by remember(pacientes) { mutableStateOf(pacientes.firstOrNull()) }
    var elegido by remember(banco) { mutableStateOf(banco.firstOrNull()) }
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
        if (pacientes.isEmpty()) {
            Text("Ningún paciente te ha elegido todavía como profesional.")
        }
        pacientes.forEach { p ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = p.uid == paciente?.uid,
                    onClick = { paciente = p },
                    label = { Text(p.nombre) }
                )
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { onVerDiario(p) }) { Text("Ver diario") }
            }
        }

        Text("Ejercicio", style = MaterialTheme.typography.titleMedium)
        banco.forEach { par ->
            FilterChip(
                selected = par.first == elegido?.first,
                onClick = { elegido = par },
                label = { Text(par.second.title) }
            )
        }

        OutlinedTextField(
            value = sets, onValueChange = { sets = it },
            label = { Text("Series") }, singleLine = true
        )
        OutlinedTextField(
            value = reps, onValueChange = { reps = it },
            label = { Text("Repeticiones") }, singleLine = true
        )

        val p = paciente
        val e = elegido
        Button(
            onClick = {
                if (p != null && e != null) {
                    onAsignar(p, e.first, e.second, sets.toIntOrNull() ?: 1, reps.toIntOrNull() ?: 1)
                    mensaje = "Asignado: ${e.second.title} a ${p.nombre}"
                }
            },
            enabled = p != null && e != null,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("Asignar ejercicio") }

        mensaje?.let { Text(it) }
        Text("Ejercicios asignados en esta sesión: $totalAsignados")

        OutlinedButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
    }
}