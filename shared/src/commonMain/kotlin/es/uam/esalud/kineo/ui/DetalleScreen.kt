package es.uam.esalud.kineo.ui

import es.uam.esalud.kineo.datos.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource

@Composable
fun DetalleScreen(
    item: EjercicioAsignado?,
    hecho: Boolean,
    registro: RegistroEjercicio?,
    onMarcarHecho: (dolor: Int, comentario: String) -> Unit,
    videoDisponible: Boolean,
    onGrabarVideo: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Volver") }

        if (item == null) {
            Text("Ejercicio no encontrado.")
        } else {
            DetalleContenido(
                item = item,
                hecho = hecho,
                registro = registro,
                videoDisponible = videoDisponible,
                onGrabarVideo = onGrabarVideo,
                onMarcarHecho = onMarcarHecho
            )
        }
    }
}

@Composable
private fun DetalleContenido(
    item: EjercicioAsignado,
    hecho: Boolean,
    registro: RegistroEjercicio?,
    videoDisponible: Boolean,
    onGrabarVideo: () -> Unit,
    onMarcarHecho: (Int, String) -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    val ej = item.ejercicio
    val asig = item.asignacion
    val uriHandler = LocalUriHandler.current
    val imagen = imagenPorNombre(ej.img)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            ej.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        if (ej.videoUrl.isNotBlank()) {
            OutlinedButton(
                onClick = { uriHandler.openUri(ej.videoUrl) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("▶ Ver vídeo en YouTube")
            }
        } else {
            Text(
                "Vídeo no disponible.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(28.dp))


        // IMAGEN + PROGRAMA EN DOS COLUMNAS + DESCRIPCION
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {


            val imagen = imagenPorNombre(ej.img)

            if (imagen != null) {
                Image(
                    painter = painterResource(imagen),
                    contentDescription = ej.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            // Card del programa
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Programa",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Series
                    Column {
                        Text(
                            "${asig.sets}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Series", style = MaterialTheme.typography.bodySmall)
                    }

                    HorizontalDivider()

                    // Repeticiones
                    Column {
                        Text(
                            "${asig.reps}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Repeticiones", style = MaterialTheme.typography.bodySmall)
                    }

                    if (asig.time > 0) {
                        HorizontalDivider()

                        // Tiempo
                        Column {
                            Text(
                                "${asig.time} s",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("Tiempo", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Text(
                    "Descripción",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    ej.descripcion,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(20.dp))



        Spacer(Modifier.height(20.dp))

        // NOTAS
        if (asig.notes.isNotBlank()) {
            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Notas del profesional",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(asig.notes)
                }
            }
        }


        if (asig.time > 0) {
            Spacer(Modifier.height(16.dp))
            CronometroEjercicio(
                duracionSegundos = asig.time
            )
        }


        if (videoDisponible) {
            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = onGrabarVideo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🎥 Grabar vídeo y enviarlo al profesional")
            }
        }


        if (registro != null) {
            Spacer(Modifier.height(20.dp))

            Text(
                "Diario",
                style = MaterialTheme.typography.titleLarge
            )

            Text("Dolor: ${registro.dolor} / 10")

            if (registro.comentario.isNotBlank()) {
                Text("Comentario: ${registro.comentario}")
            }
        }

        Spacer(Modifier.height(24.dp))


        Button(
            onClick = { mostrarDialogo = true },
            enabled = !hecho,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                if (hecho) "Ejercicio hecho ✓"
                else "Marcar como hecho"
            )
        }
    }

    if (mostrarDialogo) {
        DialogoDolor(
            onGuardar = { dolor, comentario ->
                onMarcarHecho(dolor, comentario)
                mostrarDialogo = false
            },
            onCancelar = {
                mostrarDialogo = false
            }
        )
    }
}