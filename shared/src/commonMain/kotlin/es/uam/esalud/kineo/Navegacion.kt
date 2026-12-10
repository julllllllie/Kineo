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
import es.uam.esalud.kineo.datos.Asignacion
import es.uam.esalud.kineo.datos.EjercicioAsignado
import es.uam.esalud.kineo.datos.bancoEjercicios
import es.uam.esalud.kineo.datos.ejerciciosDePrueba
import es.uam.esalud.kineo.datos.pacientesDePrueba
import es.uam.esalud.kineo.ui.DashboardScreen
import es.uam.esalud.kineo.ui.DetalleScreen
import es.uam.esalud.kineo.ui.InicioScreen
import es.uam.esalud.kineo.ui.LoginScreen
import es.uam.esalud.kineo.ui.MedicoScreen
import es.uam.esalud.kineo.ui.ModificarPasswordScreen
import es.uam.esalud.kineo.ui.PerfilScreen
import es.uam.esalud.kineo.ui.RegistroScreen
import kotlinx.serialization.Serializable
import es.uam.esalud.kineo.datos.RegistroEjercicio
import es.uam.esalud.kineo.datos.consejosDePrueba
import es.uam.esalud.kineo.ui.ConsejosScreen
import es.uam.esalud.kineo.datos.Profesional
import es.uam.esalud.kineo.datos.profesionalesDePrueba
import es.uam.esalud.kineo.ui.ProfesionalesScreen
import es.uam.esalud.kineo.ui.Recordatorio

@Serializable object RutaInicio
@Serializable data class RutaRegistro(val medico: Boolean = false)
@Serializable object RutaLogin
@Serializable object RutaDashboard
@Serializable object RutaPerfil
@Serializable object RutaModificarPassword
@Serializable data class RutaDetalle(val asignacionId: String)

@Serializable object RutaMedico
@Serializable object RutaConsejos
@Serializable object RutaProfesionales
@Composable
fun NavegacionApp(sesion: SesionViewModel, recordatorio: Recordatorio) {
    val navController = rememberNavController()
    val usuario by sesion.usuario.collectAsState()
    val error by sesion.error.collectAsState()


    var registros by remember { mutableStateOf(mapOf<String, RegistroEjercicio>()) }
    var profesional by remember { mutableStateOf<Profesional?>(null) }
    var asignaciones by remember { mutableStateOf(ejerciciosDePrueba) }
    val mensajePassword by sesion.mensajePassword.collectAsState()


// Si ya has hecho todos los ejercicios, no hace falta avisar
    LaunchedEffect(registros.size, asignaciones.size) {
        if (asignaciones.isNotEmpty() && registros.size >= asignaciones.size) {
            recordatorio.cancelar()
        }
    }

    NavHost(navController = navController, startDestination = RutaInicio) {

        composable<RutaInicio> {
            InicioScreen(
                onRegistro = { navController.navigate(RutaRegistro(medico = false)) },
                onLogin = { navController.navigate(RutaLogin) },
                onRegistroMedico = { navController.navigate(RutaRegistro(medico = true)) }
            )
        }

        composable<RutaLogin> {
            LaunchedEffect(usuario) {
                if (usuario != null) {
                    val destino = if (usuario?.rol == "medico") RutaMedico else RutaDashboard
                    navController.navigate(destino) {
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

        composable<RutaRegistro> { entrada ->
            val ruta: RutaRegistro = entrada.toRoute()

            LaunchedEffect(usuario) {
                if (usuario != null) {
                    val destino = if (usuario?.rol == "medico") RutaMedico else RutaDashboard
                    navController.navigate(destino) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                }
            }

            RegistroScreen(
                medicoInicial = ruta.medico,
                error = error,
                onCrearCuenta = { n, email, password, rol ->
                    sesion.crearCuenta(email, password, n, rol)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaDashboard> {
            DashboardScreen(
                nombre = usuario?.nombre ?: usuario?.email,
                ejercicios = asignaciones,
                hechos = registros.keys,
                onConsejos = { navController.navigate(RutaConsejos) },
                onPerfil = { navController.navigate(RutaPerfil) },
                onProgramarRecordatorio = { h, m -> recordatorio.programarHora(h, m) },
                onProbarRecordatorio = { recordatorio.programarEnSegundos(60) },
                onCancelarRecordatorio = { recordatorio.cancelar() },
                onEjercicio = { id -> navController.navigate(RutaDetalle(id)) }
            )
        }

        composable<RutaConsejos> {
            ConsejosScreen(
                consejos = consejosDePrueba,
                onVolver = { navController.popBackStack() }
            )
        }

        composable<RutaDetalle> { entrada ->
            val ruta: RutaDetalle = entrada.toRoute()
            DetalleScreen(
                item = asignaciones.find { it.asignacion.id == ruta.asignacionId },
                hecho = ruta.asignacionId in registros,
                registro = registros[ruta.asignacionId],
                onMarcarHecho = { dolor, comentario ->
                    registros = registros + (ruta.asignacionId to
                            RegistroEjercicio(ruta.asignacionId, dolor, comentario))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable<RutaPerfil> {
            PerfilScreen(
                nombre = usuario?.nombre,
                email = usuario?.email,
                medico = profesional?.let { "${it.nombre} · ${it.especialidad}" } ?: "Sin profesional asignado",
                onElegirProfesional = { navController.navigate(RutaProfesionales) },
                onGuardarNombre = { sesion.cambiarNombre(it) },
                onCambiarPassword = { navController.navigate(RutaModificarPassword) },
                onCerrarSesion = {
                    sesion.cerrarSesion()
                    registros = emptyMap()
                    navController.navigate(RutaInicio) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                    recordatorio.cancelar()
                },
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
        composable<RutaMedico> {
            MedicoScreen(
                nombre = usuario?.nombre ?: usuario?.email,
                pacientes = pacientesDePrueba,
                banco = bancoEjercicios,
                totalAsignados = asignaciones.size,
                onAsignar = { _, exerciseId, ejercicio, sets, reps ->
                    val id = (asignaciones.size + 1).toString()
                    asignaciones = asignaciones +
                            EjercicioAsignado(Asignacion(id, exerciseId, sets = sets, reps = reps), ejercicio)
                },
                onCerrarSesion = {
                    sesion.cerrarSesion()
                    navController.navigate(RutaInicio) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                    recordatorio.cancelar()
                }
            )
        }
        composable<RutaProfesionales> {
            ProfesionalesScreen(
                profesionales = profesionalesDePrueba,
                seleccionado = profesional,
                onSeleccionar = { profesional = it },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}