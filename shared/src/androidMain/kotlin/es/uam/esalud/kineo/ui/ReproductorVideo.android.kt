package es.uam.esalud.kineo.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun ReproductorVideo(videoId: String, modifier: Modifier) {
    Text("El vídeo solo está disponible en Android.", modifier = modifier)
}