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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.EjercicioAsignado
import es.uam.esalud.kineo.logica.porcentajeProgreso
import kineo.shared.generated.resources.Res
import kineo.shared.generated.resources.hombro1
import kineo.shared.generated.resources.rodilla1
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

fun imagenPorNombre(nombre: String): DrawableResource? = when (nombre) {
    "rodilla1" -> Res.drawable.rodilla1
    "hombro1" -> Res.drawable.hombro1
    else -> null
}
@Composable
fun DashboardScreen(
    nombre: String?,
    ejercicios: List<EjercicioAsignado>,
    hechos: Set<String>,
    onPerfil: () -> Unit,
    onEjercicio: (String) -> Unit,
    onConsejos: () -> Unit,
    onProgramarRecordatorio: (Int, Int) -> Unit,
    onProbarRecordatorio: () -> Unit,
    onCancelarRecordatorio: () -> Unit
) {
    val hechosHoy = ejercicios.count { it.asignacion.id in hechos }
    val progreso = porcentajeProgreso(hechosHoy, ejercicios.size)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera con degradado
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hola,", color = Color.White)
                        Text(
                            nombre ?: "usuario",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                    Button(
                        onClick = onPerfil,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) { Text("Mi perfil") }
                }
            }
        }

        // Progreso
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Progreso de hoy", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "$progreso %",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progreso / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text("$hechosHoy de ${ejercicios.size} ejercicios", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Ejercicios
        item { Text("Tus ejercicios", style = MaterialTheme.typography.titleLarge) }

        if (ejercicios.isEmpty()) {
            item { Text("Ningún ejercicio asignado por el momento.") }
        } else {
            items(ejercicios, key = { it.asignacion.id }) { item ->
                EjercicioCard(item, hecho = item.asignacion.id in hechos) {
                    onEjercicio(item.asignacion.id)
                }
            }
        }

        // Accesos
        item {
            OutlinedButton(onClick = onConsejos, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("💡 Consejos para la vida diaria")
            }
        }
        item {
            RecordatorioCard(
                onProgramar = onProgramarRecordatorio,
                onProbar = onProbarRecordatorio,
                onCancelar = onCancelarRecordatorio
            )
        }
    }
}

@Composable
fun EjercicioCard(item: EjercicioAsignado, hecho: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imagen = imagenPorNombre(item.ejercicio.img)
            if (imagen != null) {
                Image(
                    painter = painterResource(imagen),
                    contentDescription = item.ejercicio.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        item.ejercicio.title.take(1),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.ejercicio.title, style = MaterialTheme.typography.titleMedium)
                Text("${item.asignacion.sets} x ${item.asignacion.reps}")
                Text(item.ejercicio.categoria, style = MaterialTheme.typography.bodySmall)
            }
            if (hecho) {
                Text("✓", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}