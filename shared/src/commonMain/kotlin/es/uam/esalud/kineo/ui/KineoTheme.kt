package es.uam.esalud.kineo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Rojo = Color(0xFFD32F2F)
private val RojoOscuro = Color(0xFF9A0007)
private val Naranja = Color(0xFFFF7043)
private val NaranjaClaro = Color(0xFFFFE0D6)
private val Fondo = Color(0xFFFFF8F5)

private val EsquemaKineo = lightColorScheme(
    primary = Rojo,
    onPrimary = Color.White,
    primaryContainer = NaranjaClaro,
    onPrimaryContainer = RojoOscuro,
    secondary = Naranja,
    onSecondary = Color.White,
    tertiary = Naranja,
    background = Fondo,
    surface = Fondo,
    surfaceVariant = NaranjaClaro,
    error = RojoOscuro
)

@Composable
fun KineoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaKineo,
        content = content
    )
}