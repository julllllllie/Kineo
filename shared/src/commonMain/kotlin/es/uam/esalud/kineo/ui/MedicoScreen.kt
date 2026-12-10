package es.uam.esalud.kineo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.*
import androidx.compose.foundation.*
import androidx.compose.foundation.clickable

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
    var paciente by remember(pacientes) {mutableStateOf(pacientes.firstOrNull()) }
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
            .filter { (categoria == null || it.second.categoria == categoria) &&
                    (busqueda.isBlank() || it.second.title.contains(busqueda, ignoreCase = true)) }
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
                                    TextButton(onClick = { onVerDiario(p) }) { Text("Ver diario") }
                                }
                            }
                        }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { paciente = null; busquedaPaciente = "" }) {
                        Text("Cambiar paciente")
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { onVerDiario(seleccionado) }) { Text("Ver diario") }
                }
            }
        }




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