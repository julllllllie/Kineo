package es.uam.esalud.kineo.datos

data class Ejercicio(
    val title: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val img: String = "",
    val videoUrl: String = ""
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

val ejerciciosDePrueba = listOf(
    EjercicioAsignado(
        Asignacion("1", exerciseId = "e1", sets = 3, reps = 10, notes = "Sin dolor"),
        Ejercicio(
            "Elevación de rodilla",
            "Levanta la rodilla despacio.",
            "Rodilla",
            "rodilla1",
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
        )
    ),
    EjercicioAsignado(
        Asignacion("2", exerciseId = "e2", sets = 2, reps = 15, time = 30),
        Ejercicio(
            "Rotación de hombro",
            "Gira el hombro en círculos.",
            "Hombro",
            "hombro1",
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
        )
    )
)

val bancoEjercicios: List<Pair<String, Ejercicio>> = listOf(
    "e1" to ejerciciosDePrueba[0].ejercicio,
    "e2" to ejerciciosDePrueba[1].ejercicio
)

val pacientesDePrueba = listOf("Ana López", "Luis Pérez")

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
    val uid: String = ""
)

val profesionalesDePrueba = listOf(
    Profesional("Dra. Elena Ruiz", "Fisioterapeuta", "Hospital La Paz"),
    Profesional("Dr. Carlos Mena", "Traumatólogo", "Hospital Ramón y Cajal"),
    Profesional("Dra. Laura Gil", "Rehabilitación", "Clínica Universitaria"),
    Profesional("Dr. Pablo Soto", "Fisioterapeuta", "Centro de Salud Chamberí")
)

data class Paciente(val uid: String, val nombre: String)