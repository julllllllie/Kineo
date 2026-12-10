package es.uam.esalud.kineo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import es.uam.esalud.kineo.datos.EjercicioAsignado
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalUriHandler
import es.uam.esalud.kineo.datos.RegistroEjercicio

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

    Text(ej.title, style = MaterialTheme.typography.headlineLarge)
    Spacer(Modifier.height(16.dp))

    if (ej.videoUrl.isNotBlank()) {
        val uriHandler = LocalUriHandler.current
        OutlinedButton(
            onClick = { uriHandler.openUri(ej.videoUrl) },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("▶ Ver vídeo en YouTube")
        }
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
    if (asig.time > 0) Text("Tiempo: ${asig.time} s")
    if (asig.notes.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text("Notas", style = MaterialTheme.typography.titleMedium)
        Text(asig.notes)
    }

    // Cronómetro, solo si el ejercicio tiene tiempo
    if (asig.time > 0) {
        Spacer(Modifier.height(24.dp))
        CronometroEjercicio(duracionSegundos = asig.time)
    }

    // Imagen (devuelve null mientras imagenPorNombre no tenga imágenes)
    val imagen = imagenPorNombre(ej.img)
    if (imagen != null) {
        Spacer(Modifier.height(24.dp))
        Image(
            painter = painterResource(imagen),
            contentDescription = ej.title,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        )
    }

    if (videoDisponible) {
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onGrabarVideo,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) { Text("🎥 Grabar vídeo y enviarlo al profesional") }
    }

    Spacer(Modifier.height(24.dp))
    Button(
        onClick = { mostrarDialogo = true },
        enabled = !hecho,
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Text(if (hecho) "Ejercicio hecho ✓" else "Marcar como hecho")
    }

    if (registro != null) {
        Spacer(Modifier.height(16.dp))
        Text("Diario", style = MaterialTheme.typography.titleMedium)
        Text("Dolor: ${registro.dolor} / 10")
        if (registro.comentario.isNotBlank()) Text("Comentario: ${registro.comentario}")
    }

    if (mostrarDialogo) {
        DialogoDolor(
            onGuardar = { dolor, comentario ->
                onMarcarHecho(dolor, comentario)
                mostrarDialogo = false
            },
            onCancelar = { mostrarDialogo = false }
        )
    }
}