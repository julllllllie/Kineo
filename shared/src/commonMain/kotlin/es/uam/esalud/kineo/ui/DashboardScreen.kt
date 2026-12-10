package es.uam.esalud.kineo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.EjercicioAsignado
import es.uam.esalud.kineo.logica.porcentajeProgreso
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

fun imagenPorNombre(nombre: String): DrawableResource? = null

@Composable
fun DashboardScreen(
    nombre: String?,
    ejercicios: List<EjercicioAsignado>,
    onPerfil: () -> Unit,
    hechos: Set<String>,
    onEjercicio: (String) -> Unit,
    onConsejos: () -> Unit,
    onProgramarRecordatorio: (Int, Int) -> Unit,
    onProbarRecordatorio: () -> Unit,
    onCancelarRecordatorio: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Saludo(nombre)
                BotonPerfil(onPerfil)
            }

            Spacer(Modifier.height(24.dp))

            val hechosHoy = ejercicios.count { it.asignacion.id in hechos }
            val progreso = porcentajeProgreso(hechosHoy, ejercicios.size)

            Text("Progreso de hoy: $progreso %")
            LinearProgressIndicator(
                progress = { progreso / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = onConsejos,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Consejos para la vida diaria") }
            Spacer(Modifier.height(16.dp))

            RecordatorioCard(
                onProgramar = onProgramarRecordatorio,
                onProbar = onProbarRecordatorio,
                onCancelar = onCancelarRecordatorio
            )
            Spacer(Modifier.height(16.dp))

            if (ejercicios.isEmpty()) {
                Text("Ningún ejercicio asignado por el momento.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ejercicios, key = { it.asignacion.id }) { item ->
                        EjercicioCard(item) { onEjercicio(item.asignacion.id) }
                    }
                }
            }
        }
    }
}

@Composable
fun EjercicioCard(item: EjercicioAsignado, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imagen = imagenPorNombre(item.ejercicio.img)
            if (imagen != null) {
                Image(
                    painter = painterResource(imagen),
                    contentDescription = item.ejercicio.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(item.ejercicio.title, style = MaterialTheme.typography.titleMedium)
                Text("${item.asignacion.sets} x ${item.asignacion.reps}")
                Text(item.ejercicio.categoria, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun Saludo(nombre: String?) {
    Text("Hola, ${nombre ?: "usuario"}", style = MaterialTheme.typography.headlineMedium)
}

@Composable
fun BotonPerfil(onPerfil: () -> Unit) {
    Button(onClick = onPerfil) { Text("Mi perfil") }
}