package es.uam.esalud.kineo.logica

fun formatearTiempo(segundos: Int): String {
    require(segundos >= 0) { "Los segundos no pueden ser negativos" }
    val m = segundos / 60
    val s = segundos % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}