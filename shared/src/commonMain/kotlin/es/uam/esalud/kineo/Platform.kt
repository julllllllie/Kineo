package es.uam.esalud.kineo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform