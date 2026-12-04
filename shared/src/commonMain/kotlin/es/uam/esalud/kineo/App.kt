package es.uam.esalud.kineo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import es.uam.esalud.kineo.auth.ServicioAuth
import es.uam.esalud.kineo.auth.SesionViewModel

@Composable
fun App() {
    MaterialTheme {
        val sesion = viewModel { SesionViewModel(ServicioAuth(FIREBASE_API_KEY)) }
        NavegacionApp(sesion = sesion)
    }
}