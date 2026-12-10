package es.uam.esalud.kineo.ui

interface Recordatorio {
    fun programarHora(hora: Int, minuto: Int)
    fun programarEnSegundos(segundos: Int)
    fun cancelar()
}

/** Versión para escritorio y web: solo escribe en la consola. */
class RecordatorioSimulado : Recordatorio {
    override fun programarHora(hora: Int, minuto: Int) { println("Recordatorio a las $hora:$minuto") }
    override fun programarEnSegundos(segundos: Int) { println("Recordatorio en $segundos s") }
    override fun cancelar() { println("Recordatorio cancelado") }
}