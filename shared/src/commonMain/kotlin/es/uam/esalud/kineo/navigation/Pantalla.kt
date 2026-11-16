package es.uam.esalud.kineo.navigation

sealed interface Pantalla {
    data object Inicio : Pantalla
    data object Registro : Pantalla
    data object Login : Pantalla
    data object Dashboard : Pantalla
    data class Detalle(val ejercicioId: Int) : Pantalla
    data object Perfil : Pantalla
    data object Modificar : Pantalla
}