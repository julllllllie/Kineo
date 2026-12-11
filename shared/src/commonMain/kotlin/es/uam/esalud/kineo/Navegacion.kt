package es.uam.esalud.kineo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import es.uam.esalud.kineo.auth.ServicioFirestore
import es.uam.esalud.kineo.auth.SesionViewModel
import es.uam.esalud.kineo.datos.Ejercicio
import es.uam.esalud.kineo.datos.EjercicioAsignado
import es.uam.esalud.kineo.datos.Paciente
import es.uam.esalud.kineo.datos.Profesional
import es.uam.esalud.kineo.datos.RegistroEjercicio
import es.uam.esalud.kineo.datos.consejosDePrueba
import es.uam.esalud.kineo.datos.Mensaje
import es.uam.esalud.kineo.ui.ChatScreen
import kotlinx.coroutines.delay
import es.uam.esalud.kineo.ui.ConsejosScreen
import es.uam.esalud.kineo.ui.DashboardScreen
import es.uam.esalud.kineo.ui.DetalleScreen
import es.uam.esalud.kineo.ui.InicioScreen
import es.uam.esalud.kineo.ui.LoginScreen
import es.uam.esalud.kineo.ui.MedicoScreen
import es.uam.esalud.kineo.ui.ModificarPasswordScreen
import es.uam.esalud.kineo.ui.PerfilScreen
import es.uam.esalud.kineo.ui.ProfesionalesScreen
import es.uam.esalud.kineo.ui.Recordatorio
import es.uam.esalud.kineo.ui.RegistroScreen
import es.uam.esalud.kineo.ui.DiarioPacienteScreen
import es.uam.esalud.kineo.ui.GrabadorVideo
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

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

@Serializable object RutaDiario
@Serializable object RutaChat
@Composable
fun NavegacionApp(
    sesion: SesionViewModel,
    recordatorio: Recordatorio,
    firestore: ServicioFirestore,
    grabadorVideo: GrabadorVideo
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val usuario by sesion.usuario.collectAsState()
    val error by sesion.error.collectAsState()
    val mensajePassword by sesion.mensajePassword.collectAsState()

    var registros by remember { mutableStateOf(mapOf<String, RegistroEjercicio>()) }
    var banco by remember { mutableStateOf<List<Pair<String, Ejercicio>>>(emptyList()) }
    var asignaciones by remember { mutableStateOf<List<EjercicioAsignado>>(emptyList()) }
    var pacientes by remember { mutableStateOf<List<Paciente>>(emptyList()) }
    var asignadosSesion by remember { mutableStateOf(0) }
    var profesional by remember { mutableStateOf<Profesional?>(null) }
    var profesionales by remember { mutableStateOf<List<Profesional>>(emptyList()) }
    var diario by remember {
        mutableStateOf<Pair<String, List<Pair<String, RegistroEjercicio>>>?>(null)
    }
    var chat by remember { mutableStateOf<Pair<String, String>?>(null) }  // (uid del paciente, título)
    var mensajes by remember { mutableStateOf<List<Mensaje>>(emptyList()) }

    // Guarda nombre y rol como campos reales en users/{uid}
    LaunchedEffect(usuario?.uid, usuario?.nombre) {
        val u = usuario
        if (u != null) {
            firestore.guardarPerfil(u.uid, u.idToken, u.nombre ?: u.email, u.rol, u.email)
        }
    }

    // Carga catálogo, diario, médicos y el médico que el paciente tenía elegido
    LaunchedEffect(usuario?.uid) {
        val u = usuario
        if (u != null) {
            val nube = firestore.cargarEjercicios(u.idToken)
            if (nube.isNotEmpty()) banco = nube
            registros = firestore.cargarRegistros(u.uid, u.idToken)

            val lista = firestore.cargarProfesionales(u.idToken)
            profesionales = lista
            if (u.rol == "paciente") {
                val id = firestore.cargarMedicoId(u.uid, u.idToken)
                profesional = lista.find { it.uid == id }
            }
        }
    }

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
            // Recarga las asignaciones cada vez que se entra al dashboard
            LaunchedEffect(banco, usuario?.uid) {
                val u = usuario
                if (u != null) {
                    val mapa = banco.toMap()
                    asignaciones = firestore.cargarAsignaciones(u.uid, u.idToken)
                        .mapNotNull { a -> mapa[a.exerciseId]?.let { EjercicioAsignado(a, it) } }
                }
            }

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
                    val nuevo = RegistroEjercicio(ruta.asignacionId, dolor, comentario)
                    registros = registros + (ruta.asignacionId to nuevo)
                    usuario?.let { u ->
                        scope.launch { firestore.guardarRegistro(u.uid, u.idToken, nuevo) }
                    }
                },
                videoDisponible = grabadorVideo.disponible,
                onGrabarVideo = {
                    val titulo = asignaciones
                        .find { it.asignacion.id == ruta.asignacionId }?.ejercicio?.title ?: "ejercicio"
                    grabadorVideo.grabarYEnviar(
                        ejercicio = titulo,
                        destinatario = profesional?.email ?: "",
                        paciente = usuario?.nombre ?: usuario?.email ?: ""
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable<RutaPerfil> {
            PerfilScreen(
                nombre = usuario?.nombre,
                email = usuario?.email,
                medico = profesional?.let { "${it.nombre} · ${it.especialidad}" }
                    ?: "Sin profesional asignado",
                onElegirProfesional = { navController.navigate(RutaProfesionales) },
                onGuardarNombre = { sesion.cambiarNombre(it) },
                onCambiarPassword = { navController.navigate(RutaModificarPassword) },
                onCerrarSesion = {
                    sesion.cerrarSesion()
                    registros = emptyMap()
                    asignaciones = emptyList()
                    profesional = null
                    profesionales = emptyList()
                    recordatorio.cancelar()
                    chat = null
                    mensajes = emptyList()
                    navController.navigate(RutaInicio) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                },
                chatDisponible = profesional != null,
                onAbrirChat = {
                    val u = usuario
                    if (u != null) {
                        chat = u.uid to "Chat con ${profesional?.nombre ?: "mi profesional"}"
                        mensajes = emptyList()
                        navController.navigate(RutaChat)
                    }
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
            // Cada vez que se entra, recarga SOLO los pacientes que le han elegido
            LaunchedEffect(usuario?.uid) {
                val u = usuario
                if (u != null) pacientes = firestore.cargarPacientes(u.idToken, u.uid)
            }

            MedicoScreen(
                nombre = usuario?.nombre ?: usuario?.email,
                pacientes = pacientes,
                banco = banco,
                totalAsignados = asignadosSesion,
                onChat = { p ->
                    chat = p.uid to "Chat con ${p.nombre}"
                    mensajes = emptyList()
                    navController.navigate(RutaChat)
                },
                onAsignar = { paciente, exerciseId, _, sets, reps ->
                    val u = usuario
                    if (u != null) scope.launch {
                        if (firestore.asignarEjercicio(paciente.uid, u.idToken, exerciseId, sets, reps)) {
                            asignadosSesion++
                        }
                    }
                },
                onVerDiario = { p ->
                    val u = usuario
                    if (u != null) scope.launch {
                        val asign = firestore.cargarAsignaciones(p.uid, u.idToken)
                        val regs = firestore.cargarRegistros(p.uid, u.idToken)
                        val mapa = banco.toMap()
                        val lista = asign.mapNotNull { a ->
                            regs[a.id]?.let { r -> (mapa[a.exerciseId]?.title ?: a.exerciseId) to r }
                        }
                        diario = p.nombre to lista
                        navController.navigate(RutaDiario)
                    }
                },
                onCerrarSesion = {
                    sesion.cerrarSesion()
                    asignaciones = emptyList()
                    registros = emptyMap()
                    pacientes = emptyList()
                    asignadosSesion = 0
                    diario = null
                    chat = null
                    mensajes = emptyList()
                    recordatorio.cancelar()
                    navController.navigate(RutaInicio) {
                        popUpTo(RutaInicio) { inclusive = true }
                    }
                }
            )
        }

        composable<RutaProfesionales> {
            ProfesionalesScreen(
                profesionales = profesionales,
                seleccionado = profesional,
                onSeleccionar = { p ->
                    profesional = p
                    val u = usuario
                    if (u != null && p.uid.isNotBlank()) {
                        scope.launch { firestore.guardarMedico(u.uid, u.idToken, p.uid) }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }
        composable<RutaDiario> {
            DiarioPacienteScreen(
                paciente = diario?.first ?: "",
                entradas = diario?.second ?: emptyList(),
                onVolver = { navController.popBackStack() }
            )
        }
        composable<RutaChat> {
            val c = chat

            // Actualiza la conversación cada 3 segundos mientras la pantalla está abierta
            LaunchedEffect(c?.first) {
                val u = usuario
                if (u != null && c != null) {
                    while (true) {
                        mensajes = firestore.cargarMensajes(c.first, u.idToken)
                        delay(3000)
                    }
                }
            }

            ChatScreen(
                titulo = c?.second ?: "",
                mensajes = mensajes,
                miUid = usuario?.uid ?: "",
                onEnviar = { texto ->
                    val u = usuario
                    if (u != null && c != null) scope.launch {
                        if (firestore.enviarMensaje(c.first, u.idToken, u.uid, u.nombre ?: u.email, texto)) {
                            mensajes = firestore.cargarMensajes(c.first, u.idToken)
                        }
                    }
                },
                onVolver = {
                    mensajes = emptyList()
                    navController.popBackStack()
                }
            )
        }
    }
}