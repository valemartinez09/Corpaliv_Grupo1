package com.app.corpaliv_grupo1.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.app.corpaliv_grupo1.R
import com.app.corpaliv_grupo1.data.Sesion
import com.app.corpaliv_grupo1.data.SesionDataStore
import com.app.corpaliv_grupo1.data.remote.dto.LoginResponse
import com.app.corpaliv_grupo1.model.RolUsuario
import com.app.corpaliv_grupo1.model.TipoColaborador
import com.app.corpaliv_grupo1.navigation.Routes
import com.app.corpaliv_grupo1.ui.components.CampoTexto
import com.app.corpaliv_grupo1.viewmodel.CuentaViewModel
import kotlinx.coroutines.launch

private fun LoginResponse.aSesion() = Sesion(id, usuario, nombre, rol)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PantallaCuenta(
    navController: NavController,
    @StringRes titulo: Int,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(titulo)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_volver)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = contenido
            )
        }
    }
}

@Composable
private fun CampoClave(
    valor: String,
    onCambio: (String) -> Unit,
    @StringRes etiqueta: Int,
    @StringRes error: Int?
) = CampoTexto(
    valor = valor,
    onCambio = onCambio,
    etiqueta = etiqueta,
    icono = Icons.Default.Lock,
    error = error,
    keyboardType = KeyboardType.Password,
    visualTransformation = PasswordVisualTransformation()
)

@Composable
private fun BotonPrincipal(@StringRes texto: Int, habilitado: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) { Text(stringResource(texto)) }
}

@Composable
private fun MensajeError(mensaje: String?) {
    mensaje?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
fun RegistroScreen(navController: NavController, viewModel: CuentaViewModel = viewModel()) {
    val contexto = LocalContext.current.applicationContext
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.sesion) {
        estado.sesion?.let {
            SesionDataStore(contexto).guardar(it.aSesion())
            navController.navigate(Routes.MiCuenta.route) {
                popUpTo(Routes.LoginFuncionario.route) { inclusive = true }
            }
        }
    }

    PantallaCuenta(navController, R.string.cuenta_registro) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !estado.esEmpresa,
                onClick = { viewModel.editar { copy(esEmpresa = false) } },
                label = { Text(stringResource(R.string.valor_persona)) }
            )
            FilterChip(
                selected = estado.esEmpresa,
                onClick = { viewModel.editar { copy(esEmpresa = true) } },
                label = { Text(stringResource(R.string.valor_empresa)) }
            )
        }
        CampoTexto(
            valor = estado.usuario,
            onCambio = { v -> viewModel.editar { copy(usuario = v) } },
            etiqueta = R.string.label_usuario,
            icono = Icons.Default.Person,
            error = estado.errorUsuario
        )
        CampoTexto(
            valor = estado.nombre,
            onCambio = { v -> viewModel.editar { copy(nombre = v) } },
            etiqueta = R.string.cuenta_nombre,
            icono = Icons.Default.Person,
            error = estado.errorNombre
        )
        CampoClave(estado.clave, { v -> viewModel.editar { copy(clave = v) } },
            R.string.label_clave, estado.errorClave)
        CampoTexto(
            valor = estado.respuesta,
            onCambio = { v -> viewModel.editar { copy(respuesta = v) } },
            etiqueta = R.string.cuenta_mascota,
            icono = Icons.Default.Lock,
            error = estado.errorRespuesta
        )
        MensajeError(estado.errorGeneral)
        BotonPrincipal(R.string.cuenta_registro, !estado.cargando, viewModel::registrar)
    }
}

@Composable
fun RecuperarScreen(navController: NavController, viewModel: CuentaViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    PantallaCuenta(navController, R.string.cuenta_recuperar) {
        CampoTexto(
            valor = estado.usuario,
            onCambio = { v -> viewModel.editar { copy(usuario = v) } },
            etiqueta = R.string.label_usuario,
            icono = Icons.Default.Person,
            error = estado.errorUsuario
        )
        CampoTexto(
            valor = estado.respuesta,
            onCambio = { v -> viewModel.editar { copy(respuesta = v) } },
            etiqueta = R.string.cuenta_mascota,
            icono = Icons.Default.Lock,
            error = estado.errorRespuesta
        )
        CampoClave(estado.clave, { v -> viewModel.editar { copy(clave = v) } },
            R.string.cuenta_clave_nueva, estado.errorClave)
        MensajeError(estado.errorGeneral)
        if (estado.listo) Text(stringResource(R.string.cuenta_clave_cambiada))
        BotonPrincipal(R.string.cuenta_cambiar_clave, !estado.cargando, viewModel::recuperar)
    }
}

/** Perfil y opciones según el rol de la sesión guardada. */
@Composable
fun MiCuentaScreen(navController: NavController, viewModel: CuentaViewModel = viewModel()) {
    val contexto = LocalContext.current.applicationContext
    val almacen = remember { SesionDataStore(contexto) }
    val sesion by remember { almacen.observar() }.collectAsStateWithLifecycle(initialValue = null)
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val alcance = rememberCoroutineScope()

    LaunchedEffect(sesion?.id) {
        sesion?.let { viewModel.editar { copy(nombre = it.nombre) } }
    }
    LaunchedEffect(estado.sesion) {
        estado.sesion?.let { almacen.guardar(it.aSesion()) }
    }

    PantallaCuenta(navController, R.string.cuenta_titulo) {
        val actual = sesion ?: return@PantallaCuenta
        val rol = RolUsuario.desde(actual.rol)

        Text(actual.nombre, style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.cuenta_rol, rol.nombre))

        if (rol.veRegistros) {
            BotonPrincipal(R.string.cuenta_ver_registros) {
                navController.navigate(Routes.PanelFuncionario.route)
            }
        }
        rol.tipoAporte?.let { tipo ->
            BotonPrincipal(R.string.cuenta_aportar) {
                navController.navigate(
                    if (tipo == TipoColaborador.PERSONA) Routes.AportePersona.route
                    else Routes.Formulario.crear(tipo)
                )
            }
        }

        HorizontalDivider()
        Text(stringResource(R.string.cuenta_editar), style = MaterialTheme.typography.titleMedium)
        CampoTexto(
            valor = estado.nombre,
            onCambio = { v -> viewModel.editar { copy(nombre = v) } },
            etiqueta = R.string.cuenta_nombre,
            icono = Icons.Default.Person,
            error = estado.errorNombre
        )
        CampoClave(estado.claveActual, { v -> viewModel.editar { copy(claveActual = v) } },
            R.string.cuenta_clave_actual, estado.errorClaveActual)
        CampoClave(estado.clave, { v -> viewModel.editar { copy(clave = v) } },
            R.string.cuenta_clave_opcional, estado.errorClave)
        MensajeError(estado.errorGeneral)
        if (estado.listo) Text(stringResource(R.string.cuenta_guardado))
        BotonPrincipal(R.string.cuenta_guardar, !estado.cargando) {
            viewModel.guardarPerfil(actual.id)
        }

        OutlinedButton(
            onClick = {
                alcance.launch {
                    almacen.cerrar()
                    navController.navigate(Routes.Inicio.route) {
                        popUpTo(Routes.Inicio.route) { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.btn_cerrar_sesion)) }
    }
}
