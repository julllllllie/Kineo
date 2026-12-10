package es.uam.esalud.kineo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import es.uam.esalud.kineo.ui.contextoApp
import es.uam.esalud.kineo.ui.GrabadorVideo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        contextoApp = applicationContext

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            pedirNotificaciones.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            App(
                recordatorio = RecordatorioAndroid(applicationContext),
                grabadorVideo = grabadorVideo
            )
        }
    }
    private val grabadorVideo = GrabadorVideoAndroid(this)
    private val pedirNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}