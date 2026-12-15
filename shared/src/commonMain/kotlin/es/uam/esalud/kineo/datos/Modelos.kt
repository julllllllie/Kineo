package es.uam.esalud.kineo.datos

data class Ejercicio(
    val title: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val img: String = "",
    val videoUrl: String = "",
    val duracion: Int = 0
)

data class Asignacion(
    val id: String = "",
    val exerciseId: String = "",
    val status: String = "active",
    val sets: Int = 0,
    val reps: Int = 0,
    val time: Int = 0,
    val notes: String = ""
)

data class EjercicioAsignado(
    val asignacion: Asignacion,
    val ejercicio: Ejercicio
)

data class RegistroEjercicio(
    val asignacionId: String,
    val dolor: Int,
    val comentario: String
)

data class Consejo(
    val titulo: String,
    val patologia: String,
    val texto: String
)

val consejosDePrueba = listOf(
    Consejo("Subir escaleras", "Rodilla", "Sube con la pierna sana primero y baja con la operada. Apóyate en la barandilla."),
    Consejo("Levantarse de la cama", "Espalda", "Gira de lado, baja las piernas y empújate con los brazos. Evita incorporarte de golpe."),
    Consejo("Cargar una bolsa", "Hombro", "Reparte el peso entre los dos brazos y mantén la bolsa cerca del cuerpo."),
    Consejo("Sentarse y levantarse", "Rodilla", "Usa una silla con reposabrazos y empuja con los brazos para ayudarte.")
)

data class Profesional(
    val nombre: String,
    val especialidad: String = "Profesional sanitario",
    val centro: String = "",
    val uid: String = "",
    val email: String = ""
)

data class Mensaje(
    val autorUid: String,
    val autorNombre: String,
    val texto: String,
    val creado: String
)

data class Paciente(val uid: String, val nombre: String)