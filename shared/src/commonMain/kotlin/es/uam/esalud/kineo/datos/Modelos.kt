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