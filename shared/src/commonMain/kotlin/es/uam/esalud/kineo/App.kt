package es.uam.esalud.kineo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import es.uam.esalud.kineo.auth.ServicioAuth
import es.uam.esalud.kineo.auth.ServicioFirestore
import es.uam.esalud.kineo.auth.SesionViewModel
import es.uam.esalud.kineo.ui.KineoTheme
import es.uam.esalud.kineo.ui.Recordatorio
import es.uam.esalud.kineo.ui.RecordatorioSimulado
import es.uam.esalud.kineo.ui.GrabadorVideo
import es.uam.esalud.kineo.ui.GrabadorVideoSimulado

@Composable
fun App(
    recordatorio: Recordatorio = RecordatorioSimulado(),
    grabadorVideo: GrabadorVideo = GrabadorVideoSimulado()
) {
    KineoTheme {
        val sesion = viewModel { SesionViewModel(ServicioAuth(FIREBASE_API_KEY)) }
        val firestore = remember { ServicioFirestore(FIREBASE_PROJECT_ID) }
        NavegacionApp(
            sesion = sesion,
            recordatorio = recordatorio,
            firestore = firestore,
            grabadorVideo = grabadorVideo
        )
    }
}