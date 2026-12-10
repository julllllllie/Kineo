package es.uam.esalud.kineo.ui

interface GrabadorVideo {
    val disponible: Boolean
    fun grabarYEnviar(ejercicio: String, destinatario: String, paciente: String)
}

/** Escritorio y web: no hay grabación, el botón no se muestra. */
class GrabadorVideoSimulado : GrabadorVideo {
    override val disponible = false
    override fun grabarYEnviar(ejercicio: String, destinatario: String, paciente: String) {
        println("Grabar vídeo: solo disponible en Android")
    }
}