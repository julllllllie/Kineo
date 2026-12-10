package es.uam.esalud.kineo

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import es.uam.esalud.kineo.ui.GrabadorVideo
import java.io.File

class GrabadorVideoAndroid(private val activity: ComponentActivity) : GrabadorVideo {

    override val disponible = true

    private var uri: Uri? = null
    private var ejercicio = ""
    private var destinatario = ""
    private var paciente = ""

    private val lanzador = activity.registerForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { grabado ->
        val u = uri
        if (grabado && u != null) enviar(u)
    }

    override fun grabarYEnviar(ejercicio: String, destinatario: String, paciente: String) {
        this.ejercicio = ejercicio
        this.destinatario = destinatario
        this.paciente = paciente

        val carpeta = File(activity.cacheDir, "videos").apply { mkdirs() }
        val archivo = File(carpeta, "ejercicio_${System.currentTimeMillis()}.mp4")
        val nuevo = FileProvider.getUriForFile(
            activity, "${activity.packageName}.fileprovider", archivo
        )
        uri = nuevo
        lanzador.launch(nuevo)
    }

    private fun enviar(u: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, u)
            if (destinatario.isNotBlank()) putExtra(Intent.EXTRA_EMAIL, arrayOf(destinatario))
            putExtra(Intent.EXTRA_SUBJECT, "Kineo: vídeo del ejercicio $ejercicio")
            putExtra(
                Intent.EXTRA_TEXT,
                "Hola, le envío el vídeo del ejercicio \"$ejercicio\". Paciente: $paciente."
            )
            clipData = ClipData.newRawUri("", u)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        activity.startActivity(Intent.createChooser(intent, "Enviar vídeo por correo"))
    }
}