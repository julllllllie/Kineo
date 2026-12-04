package es.uam.esalud.kineo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.EjercicioAsignado
import org.jetbrains.compose.resources.painterResource

@Composable
fun DetalleScreen(item: EjercicioAsignado?, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Volver") }

        if (item == null) Text("Ejercicio no encontrado.")
        else DetalleContenido(item)
    }
}

@Composable
private fun DetalleContenido(item: EjercicioAsignado) {
    val ej = item.ejercicio
    val asig = item.asignacion

    Text(ej.title, style = MaterialTheme.typography.headlineLarge)
    Spacer(Modifier.height(16.dp))

    val videoId = extractYouTubeId(ej.videoUrl)
    if (videoId != null) {
        ReproductorVideo(
            videoId = videoId,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        )
    } else {
        Text("Vídeo no disponible.")
    }
    Spacer(Modifier.height(16.dp))

    Text(ej.descripcion, style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(24.dp))

    Text("Programa", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
    Text("Series: ${asig.sets}")
    Text("Repeticiones: ${asig.reps}")
    if (asig.time > 0) Text("Tiempo: ${asig.time}")
    if (asig.notes.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text("Notas", style = MaterialTheme.typography.titleMedium)
        Text(asig.notes)
    }
    Spacer(Modifier.height(24.dp))

    val imagen = imagenPorNombre(ej.img)
    if (imagen != null) {
        Image(
            painter = painterResource(imagen),
            contentDescription = ej.title,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        )
    }
}

fun extractYouTubeId(url: String): String? =
    Regex("(?:youtu\\.be/|v=|embed/|shorts/)([A-Za-z0-9_-]{11})")
        .find(url)?.groupValues?.get(1)