package com.app.corpaliv_grupo1.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.corpaliv_grupo1.R
import com.app.corpaliv_grupo1.data.remote.dto.LoginResponse
import com.app.corpaliv_grupo1.repository.FuncionarioRepository
import com.app.corpaliv_grupo1.repository.Resultado
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CuentaUiState(
    val usuario: String = "",
    val nombre: String = "",
    val clave: String = "",        // clave nueva
    val claveActual: String = "",
    val respuesta: String = "",
    val esEmpresa: Boolean = false,
    @StringRes val errorUsuario: Int? = null,
    @StringRes val errorNombre: Int? = null,
    @StringRes val errorClave: Int? = null,
    @StringRes val errorClaveActual: Int? = null,
    @StringRes val errorRespuesta: Int? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val listo: Boolean = false,
    val sesion: LoginResponse? = null
)

class CuentaViewModel @JvmOverloads constructor(
    private val repositorio: FuncionarioRepository = FuncionarioRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(CuentaUiState())
    val estado: StateFlow<CuentaUiState> = _estado.asStateFlow()

    fun editar(cambio: CuentaUiState.() -> CuentaUiState) = _estado.update {
        it.cambio().copy(
            errorUsuario = null, errorNombre = null, errorClave = null,
            errorClaveActual = null, errorRespuesta = null,
            errorGeneral = null, listo = false
        )
    }

    private fun claveValida(c: String) =
        c.length in 8..72 && c.any { it.isLetter() } && c.any { it.isDigit() }

    fun registrar() {
        val s = _estado.value
        val v = s.copy(
            errorUsuario = if (!Regex("[A-Za-z0-9._-]{3,40}").matches(s.usuario.trim())) R.string.cuenta_error_usuario else null,
            errorNombre = if (s.nombre.isBlank()) R.string.cuenta_error_obligatorio else null,
            errorClave = if (!claveValida(s.clave)) R.string.cuenta_error_clave else null,
            errorRespuesta = if (s.respuesta.isBlank()) R.string.cuenta_error_obligatorio else null
        )
        _estado.value = v
        if (listOf(v.errorUsuario, v.errorNombre, v.errorClave, v.errorRespuesta).any { it != null }) return

        val rol = if (s.esEmpresa) "EMPRESA" else "PERSONA"
        enviar({ repositorio.registrar(s.usuario, s.nombre, s.clave, rol, s.respuesta) }) {
            copy(sesion = it, listo = true)
        }
    }

    fun recuperar() {
        val s = _estado.value
        val v = s.copy(
            errorUsuario = if (s.usuario.isBlank()) R.string.cuenta_error_obligatorio else null,
            errorClave = if (!claveValida(s.clave)) R.string.cuenta_error_clave else null,
            errorRespuesta = if (s.respuesta.isBlank()) R.string.cuenta_error_obligatorio else null
        )
        _estado.value = v
        if (listOf(v.errorUsuario, v.errorClave, v.errorRespuesta).any { it != null }) return

        enviar({ repositorio.recuperar(s.usuario, s.respuesta, s.clave) }) { copy(listo = true) }
    }

    fun guardarPerfil(id: Long) {
        val s = _estado.value
        val v = s.copy(
            errorNombre = if (s.nombre.isBlank()) R.string.cuenta_error_obligatorio else null,
            errorClaveActual = if (s.claveActual.isBlank()) R.string.cuenta_error_obligatorio else null,
            errorClave = if (s.clave.isNotBlank() && !claveValida(s.clave)) R.string.cuenta_error_clave else null
        )
        _estado.value = v
        if (listOf(v.errorNombre, v.errorClaveActual, v.errorClave).any { it != null }) return

        enviar({ repositorio.actualizarPerfil(id, s.nombre, s.claveActual, s.clave) }) {
            copy(sesion = it, listo = true, clave = "", claveActual = "")
        }
    }

    private fun <T> enviar(
        llamada: suspend () -> Resultado<T>,
        alExito: CuentaUiState.(T) -> CuentaUiState
    ) {
        if (_estado.value.cargando) return
        _estado.update { it.copy(cargando = true, errorGeneral = null, listo = false) }
        viewModelScope.launch {
            when (val r = llamada()) {
                is Resultado.Exito -> _estado.update { it.alExito(r.datos).copy(cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, errorGeneral = r.mensaje) }
            }
        }
    }
}
