package es.uam.esalud.kineo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onChat: (Paciente) -> Unit,
    onAsignar: (paciente: Paciente, exerciseId: String, ejercicio: Ejercicio, sets: Int, reps: Int) -> Unit,
    onCerrarSesion: () -> Unit
) {
    var paciente by remember(pacientes) { mutableStateOf(pacientes.firstOrNull()) }
    var elegido by remember(banco) { mutableStateOf<Pair<String, Ejercicio>?>(null) }
    var categoria by remember(banco) { mutableStateOf<String?>(null) }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var mensaje by remember { mutableStateOf<String?>(null) }

    var menuAbierto by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var busquedaPaciente by remember { mutableStateOf("") }

    val categorias = remember(banco) {
        banco.map { it.second.categoria }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val sugerencias = remember(banco, categoria, busqueda) {
        banco
            .filter {
                (categoria == null || it.second.categoria == categoria) &&
                        (busqueda.isBlank() || it.second.title.contains(busqueda, ignoreCase = true))
            }
            .sortedWith(
                compareByDescending<Pair<String, Ejercicio>> {
                    busqueda.isNotBlank() && it.second.title.startsWith(busqueda, ignoreCase = true)
                }.thenBy { it.second.title }
            )
    }

    val pacientesFiltrados = pacientes
        .filter { busquedaPaciente.isBlank() || it.nombre.contains(busquedaPaciente, ignoreCase = true) }
        .sortedWith(
            compareByDescending<Paciente> {
                busquedaPaciente.isNotBlank() && it.nombre.startsWith(busquedaPaciente, ignoreCase = true)
            }.thenBy { it.nombre }
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Panel del profesional", style = MaterialTheme.typography.headlineMedium)
        Text("Dr/a. ${nombre ?: ""}")

        // ---------- Paciente ----------
        Text("Paciente", style = MaterialTheme.typography.titleMedium)
        if (pacientes.isEmpty()) {
            Text("Ningún paciente te ha elegido todavía como profesional.")
        } else {
            OutlinedTextField(
                value = busquedaPaciente,
                onValueChange = { busquedaPaciente = it; paciente = null },
                label = { Text("Buscar paciente") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val seleccionado = paciente
            if (seleccionado == null) {
                // Lista de coincidencias: cada paciente con Ver diario y Chat
                if (pacientesFiltrados.isEmpty()) {
                    Text("Ningún paciente coincide.")
                } else {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 240.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            pacientesFiltrados.forEach { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { paciente = p; busquedaPaciente = p.nombre }
                                        .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(p.nombre, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onVerDiario(p) }) { Text("Diario") }
                                    TextButton(onClick = { onChat(p) }) { Text("Chat") }
                                }
                            }
                        }
                    }
                }
            } else {
                // Paciente seleccionado: nombre y acciones
                Text("Paciente: ${seleccionado.nombre}", style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { paciente = null; busquedaPaciente = "" }) {
                        Text("Cambiar")
                    }
                    Spacer(Modifier.width(4.dp))
                    TextButton(onClick = { onVerDiario(seleccionado) }) { Text("Ver diario") }
                    Spacer(Modifier.width(4.dp))
                    TextButton(onClick = { onChat(seleccionado) }) { Text("Chat") }
                }
            }
        }

        // ---------- Ejercicio ----------
        Text("Ejercicio", style = MaterialTheme.typography.titleMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                OutlinedButton(onClick = { menuAbierto = true }) {
                    Text("${categoria ?: "Todas"} ▾", maxLines = 1)
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    DropdownMenuItem(
                        text = { Text("Todas") },
                        onClick = { categoria = null; elegido = null; busqueda = ""; menuAbierto = false }
                    )
                    categorias.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = { categoria = cat; elegido = null; busqueda = ""; menuAbierto = false }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it; elegido = null },
                label = { Text("Buscar ejercicio") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        if (elegido == null) {
            if (sugerencias.isEmpty()) {
                Text("Ningún ejercicio coincide.")
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        sugerencias.forEach { par ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { elegido = par; busqueda = par.second.title }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(par.second.title)
                                Text(par.second.categoria, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        } else {
            TextButton(onClick = { elegido = null; busqueda = "" }) {
                Text("Cambiar ejercicio")
            }
        }

        OutlinedTextField(
            value = sets, onValueChange = { sets = it },
            label = { Text("Series") }, singleLine = true
        )
        OutlinedTextField(
            value = reps, onValueChange = { reps = it },
            label = { Text("Repeticiones") }, singleLine = true
        )

        // ---------- Asignar ----------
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