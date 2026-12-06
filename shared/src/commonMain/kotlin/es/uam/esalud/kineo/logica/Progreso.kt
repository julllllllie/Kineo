package es.uam.esalud.kineo.logica

fun porcentajeProgreso(hechos: Int, asignados: Int): Int {
    require(asignados >= 0 && hechos in 0..asignados) { "Datos de progreso no válidos" }
    return if (asignados == 0) 0 else hechos * 100 / asignados
}