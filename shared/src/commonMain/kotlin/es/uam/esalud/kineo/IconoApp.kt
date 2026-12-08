package es.uam.esalud.kineo

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import kineo.shared.generated.resources.Res
import kineo.shared.generated.resources.icono
import org.jetbrains.compose.resources.painterResource

@Composable
fun iconoApp(): Painter = painterResource(Res.drawable.icono)