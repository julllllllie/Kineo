package es.uam.esalud.kineo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import es.uam.esalud.kineo.auth.SesionViewModel
import es.uam.esalud.kineo.datos.ejerciciosDePrueba
import es.uam.esalud.kineo.ui.DashboardScreen
import es.uam.esalud.kineo.ui.DetalleScreen
import es.uam.esalud.kineo.ui.InicioScreen
import es.uam.esalud.kineo.ui.LoginScreen
import es.uam.esalud.kineo.ui.ModificarPasswordScreen
import es.uam.esalud.kineo.ui.PerfilScreen
import es.uam.esalud.kineo.ui.RegistroScreen
import kotlinx.serialization.Serializable

// Rutas de Kineo. object = pantalla sin datos; data class = pantalla con datos.
@Serializable object RutaInicio
@Serializable object RutaRegistro
@Serializable object RutaLogin
@Serializable object RutaDashboard
@Serializable object RutaPerfil
@Serializable object RutaModificarPassword
@Serializable data class RutaDetalle(val asignacionId: String)

@Composable
fun NavegacionApp(sesion: SesionViewModel) {
    val navController = rememberNavController()
    val usuario by sesion.usuario.collectAsState()
    val error by sesion.error.collectAsState()

    // El nombre del formulario de registro (Firebase por REST solo guarda el correo).
    var nombre by remember { mutableStateOf<String?>(null) }
    var hechos by remember { mutableStateOf(setOf<String>()) }
    var rolUsuario by remember { mutableStateOf<String?>(null) }
    val mensajePassword by sesion.mensajePassword.collectAsState()

    NavHost(navController = navController, startDestination = RutaInicio) {

        composable<RutaInicio> {
            InicioScreen(
                onRegistro = { navController.navigate(RutaRegistro) },
                onLogin = { navController.navigate(RutaLogin) },
                onRegistroMedico = { navController.navigate(RutaRegistro) } // v2: flujo propio
            )
        }

        composable<RutaLogin> {
            // Cuando el login tiene éxito, usuario deja de ser null: ir al dashboard
            // y borrar del historial Inicio (y con él Login) para que "volver" no regrese.
            LaunchedEffect(usuario) {
                if (usuario != null) {
                    navController.navigate(RutaDashboard) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                error = error,
                onAceptar = { email, password -> sesion.iniciarSesion(email, password) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaRegistro> {
            LaunchedEffect(usuario) {
                if (usuario != null) {
                    navController.navigate(RutaDashboard) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                }
            }

            RegistroScreen(
                error = error,
                onCrearCuenta = { n, email, password, rol ->
                    nombre = n
                    rolUsuario = rol
                    sesion.crearCuenta(email, password)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaDashboard> {
            DashboardScreen(
                nombre = nombre ?: usuario?.email,
                ejercicios = ejerciciosDePrueba,
                hechos = hechos,
                onPerfil = { navController.navigate(RutaPerfil) },
                onEjercicio = { id -> navController.navigate(RutaDetalle(id)) }
            )
        }

        composable<RutaDetalle> { entrada ->
            val ruta: RutaDetalle = entrada.toRoute()
            DetalleScreen(
                item = ejerciciosDePrueba.find { it.asignacion.id == ruta.asignacionId },
                hecho = ruta.asignacionId in hechos,
                onMarcarHecho = { hechos = hechos + ruta.asignacionId },
                onBack = { navController.popBackStack() }
            )
        }

        composable<RutaPerfil> {
            PerfilScreen(
                nombre = nombre,
                email = usuario?.email,
                onCambiarPassword = { navController.navigate(RutaModificarPassword) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaModificarPassword> {
            ModificarPasswordScreen(
                mensaje = mensajePassword,
                onCambiar = { actual, nueva -> sesion.cambiarPassword(actual, nueva) },
                onVolver = {
                    sesion.limpiarMensajePassword()
                    navController.popBackStack()
                }
            )
        }
    }
}