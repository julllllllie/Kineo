package es.uam.esalud.kineo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Kineo",
        icon = iconoApp()
    ) {
        App()
    }
}