package es.uam.esalud.kineo.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Rojo = Color(0xFFD84315)
private val RojoOscuro = Color(0xFF8E1B00)
private val Naranja = Color(0xFFFF8F00)
private val NaranjaClaro = Color(0xFFFFE8D6)
private val Fondo = Color(0xFFFFF8F4)

private val Esquema = lightColorScheme(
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
    onSurfaceVariant = RojoOscuro,
    error = RojoOscuro
)

private val Formas = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

private val Base = Typography()
private val Tipografia = Typography(
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun KineoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Esquema,
        shapes = Formas,
        typography = Tipografia,
        content = content
    )
}