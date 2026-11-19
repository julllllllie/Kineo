package es.uam.esalud.kineo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import es.uam.esalud.kineo.datos.RepositorioMemoria
import es.uam.esalud.kineo.navigation.Pantalla
import es.uam.esalud.kineo.ui.*

@Composable
fun App() {
    MaterialTheme {
        val repositorio = remember { RepositorioMemoria() }
        var pantalla by remember { mutableStateOf<Pantalla>(Pantalla.Inicio) }

        when (val p = pantalla) {
            Pantalla.Inicio -> InicioScreen(
                onRegistro = { pantalla = Pantalla.Registro },
                onLogin = { pantalla = Pantalla.Login }
            )
            Pantalla.Registro -> RegistroScreen(onCrear = { pantalla = Pantalla.Dashboard })
            Pantalla.Login -> LoginScreen(onAceptar = { pantalla = Pantalla.Dashboard })
            Pantalla.Dashboard -> DashboardScreen(
                ejercicios = repositorio.ejercicios(),
                onPerfil = { pantalla = Pantalla.Perfil },
                onDetalle = { pantalla = Pantalla.Detalle(it) }
            )
            is Pantalla.Detalle -> DetalleScreen(
                ejercicio = repositorio.ejercicio(p.ejercicioId),
                onVolver = { pantalla = Pantalla.Dashboard }
            )
            Pantalla.Perfil -> PerfilScreen(
                onVolver = { pantalla = Pantalla.Dashboard },
                onModificar = { pantalla = Pantalla.Modificar }
            )
            Pantalla.Modificar -> ModificarScreen(onConfirmar = { pantalla = Pantalla.Perfil })
        }
    }
}