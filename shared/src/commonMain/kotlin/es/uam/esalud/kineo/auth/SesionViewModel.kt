package es.uam.esalud.kineo.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la sesión: quién ha entrado, si hay una petición en curso y el
 * último mensaje de error.
 *
 * Es el mismo patrón que SuenoViewModel: la pantalla no habla con Firebase,
 * habla con el ViewModel, y observa sus StateFlow para redibujarse cuando
 * cambian.
 */
class SesionViewModel(
    private val servicio: ServicioAuth
) : ViewModel() {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensajePassword = MutableStateFlow<String?>(null)
    val mensajePassword: StateFlow<String?> = _mensajePassword.asStateFlow()

    fun iniciarSesion(email: String, password: String) =
        ejecutar { servicio.iniciarSesion(email, password) }

    fun crearCuenta(email: String, password: String, nombre: String, rol: String) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            val resultado = servicio.crearCuenta(email, password)
            val usuario = resultado.usuario
            if (usuario != null) {
                servicio.guardarNombre(usuario.idToken, "$nombre|$rol")
                _usuario.value = usuario.copy(nombre = nombre, rol = rol)
            }
            _error.value = resultado.error?.let { traducirError(it) }
            _cargando.value = false
        }
    }

    fun cambiarNombre(nuevo: String) {
        val actual = _usuario.value ?: return
        viewModelScope.launch {
            _cargando.value = true
            servicio.guardarNombre(actual.idToken, "$nuevo|${actual.rol}")
            _usuario.value = actual.copy(nombre = nuevo)
            _cargando.value = false
        }
    }

    fun cambiarPassword(actual: String, nueva: String) {
        val email = _usuario.value?.email ?: return
        viewModelScope.launch {
            _cargando.value = true
            val codigo = servicio.cambiarPassword(email, actual, nueva)
            _mensajePassword.value =
                if (codigo == null) "Contraseña modificada." else traducirError(codigo)
            _cargando.value = false
        }
    }

    fun limpiarMensajePassword() {
        _mensajePassword.value = null
    }

    /**
     * Lanza la petición sin bloquear la pantalla, igual que guardar() en
     * SuenoViewModel, y actualiza el estado con la respuesta.
     */

    fun cerrarSesion() {
        _usuario.value = null
        _error.value = null
        _mensajePassword.value = null
    }
    private fun ejecutar(peticion: suspend () -> ResultadoAuth) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null

            val resultado = peticion()

            _usuario.value = resultado.usuario
            _error.value = resultado.error?.let { codigo -> traducirError(codigo) }
            _cargando.value = false
        }
    }
}
