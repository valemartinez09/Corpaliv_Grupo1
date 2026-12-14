package com.app.corpaliv_grupo1.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.corpaliv_grupo1.R
import com.app.corpaliv_grupo1.data.remote.dto.RegistroRequest
import com.app.corpaliv_grupo1.data.remote.dto.RegistroResponse
import com.app.corpaliv_grupo1.model.TipoColaborador
import com.app.corpaliv_grupo1.repository.RegistroRemoteRepository
import com.app.corpaliv_grupo1.repository.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Formulario de edición de un registro (los campos que el funcionario puede corregir). */
data class EdicionUi(
    val registro: RegistroResponse,
    val nombre: String,
    val contacto: String,
    val correo: String,
    val mensaje: String,
    @StringRes val errorNombre: Int? = null,
    @StringRes val errorContacto: Int? = null,
    @StringRes val errorCorreo: Int? = null,
    val guardando: Boolean = false
) {
    val esEmpresa: Boolean get() = registro.tipo == TipoColaborador.EMPRESA
}

data class PanelUiState(
    val registros: List<RegistroResponse> = emptyList(),
    val cargando: Boolean = true,
    val errorCarga: Boolean = false,
    val procesandoId: Long? = null,   // registro con una acción en curso
    val errorAccion: Boolean = false,
    val edicion: EdicionUi? = null    // null = sin diálogo de edición abierto
)

class PanelFuncionarioViewModel @JvmOverloads constructor(
    private val repositorio: RegistroRemoteRepository = RegistroRemoteRepository(),
    // Se ejecuta al cerrar sesión (ej: borrar la sesión guardada en DataStore)
    private val alCerrarSesion: suspend () -> Unit = {}
) : ViewModel() {

    private val _estado = MutableStateFlow(PanelUiState())
    val estado: StateFlow<PanelUiState> = _estado.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorCarga = false) }
            when (val r = repositorio.listar()) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        // Más recientes primero
                        registros = r.datos.sortedByDescending { reg -> reg.fecha },
                        cargando = false
                    )
                }
                is Resultado.Error -> _estado.update {
                    it.copy(cargando = false, errorCarga = true)
                }
            }
        }
    }

    fun marcarContactado(id: Long) {
        viewModelScope.launch {
            _estado.update { it.copy(procesandoId = id, errorAccion = false) }
            when (val r = repositorio.marcarContactado(id)) {
                is Resultado.Exito -> _estado.update { s ->
                    s.copy(
                        procesandoId = null,
                        registros = s.registros.map { if (it.id == id) r.datos else it }
                    )
                }
                is Resultado.Error -> _estado.update {
                    it.copy(procesandoId = null, errorAccion = true)
                }
            }
        }
    }

    fun eliminar(id: Long) {
        viewModelScope.launch {
            _estado.update { it.copy(procesandoId = id, errorAccion = false) }
            when (repositorio.eliminar(id)) {
                is Resultado.Exito -> _estado.update { s ->
                    s.copy(
                        procesandoId = null,
                        registros = s.registros.filterNot { it.id == id }
                    )
                }
                is Resultado.Error -> _estado.update {
                    it.copy(procesandoId = null, errorAccion = true)
                }
            }
        }
    }

    // ---------- Edición de registros ----------

    fun editar(registro: RegistroResponse) = _estado.update {
        it.copy(
            edicion = EdicionUi(
                registro = registro,
                nombre = registro.nombre,
                contacto = registro.contacto.orEmpty(),
                correo = registro.correo,
                mensaje = registro.mensaje.orEmpty()
            )
        )
    }

    fun onEdicionNombre(valor: String) =
        cambiarEdicion { it.copy(nombre = valor, errorNombre = null) }

    fun onEdicionContacto(valor: String) =
        cambiarEdicion { it.copy(contacto = valor, errorContacto = null) }

    fun onEdicionCorreo(valor: String) =
        cambiarEdicion { it.copy(correo = valor, errorCorreo = null) }

    fun onEdicionMensaje(valor: String) =
        cambiarEdicion { it.copy(mensaje = valor.take(MAX_MENSAJE)) }

    fun cancelarEdicion() = _estado.update { it.copy(edicion = null) }

    fun guardarEdicion() {
        val e = _estado.value.edicion ?: return
        if (e.guardando) return

        // Mismas reglas que el formulario de colaboración
        val errorNombre = if (e.nombre.isBlank()) R.string.error_nombre else null
        val errorContacto =
            if (e.esEmpresa && e.contacto.isBlank()) R.string.error_contacto else null
        val errorCorreo =
            if (!CORREO_REGEX.matches(e.correo.trim())) R.string.error_correo else null

        if (errorNombre != null || errorContacto != null || errorCorreo != null) {
            cambiarEdicion {
                it.copy(
                    errorNombre = errorNombre,
                    errorContacto = errorContacto,
                    errorCorreo = errorCorreo
                )
            }
            return
        }

        viewModelScope.launch {
            cambiarEdicion { it.copy(guardando = true) }

            val original = e.registro
            val datos = RegistroRequest(
                tipo = original.tipo,
                nombre = e.nombre.trim(),
                contacto = e.contacto.trim(),
                correo = e.correo.trim(),
                modalidad = original.modalidad,
                frecuencia = original.frecuencia,
                mensaje = e.mensaje.trim(),
                cartaNombre = original.cartaNombre
            )

            when (val r = repositorio.actualizar(original.id, datos)) {
                is Resultado.Exito -> _estado.update { s ->
                    s.copy(
                        edicion = null,
                        registros = s.registros.map { if (it.id == original.id) r.datos else it }
                    )
                }
                is Resultado.Error -> {
                    cambiarEdicion { it.copy(guardando = false) }
                    _estado.update { it.copy(errorAccion = true) }
                }
            }
        }
    }

    private fun cambiarEdicion(cambio: (EdicionUi) -> EdicionUi) =
        _estado.update { s -> s.edicion?.let { s.copy(edicion = cambio(it)) } ?: s }

    // ---------- Sesión ----------

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            runCatching { alCerrarSesion() }
            alTerminar()
        }
    }

    fun descartarErrorAccion() = _estado.update { it.copy(errorAccion = false) }

    private companion object {
        const val MAX_MENSAJE = 1000
        val CORREO_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}