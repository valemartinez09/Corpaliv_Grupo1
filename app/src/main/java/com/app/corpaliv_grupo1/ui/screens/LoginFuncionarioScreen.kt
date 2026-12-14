package com.app.corpaliv_grupo1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import com.app.corpaliv_grupo1.R
import com.app.corpaliv_grupo1.data.SesionDataStore
import com.app.corpaliv_grupo1.navigation.Routes
import com.app.corpaliv_grupo1.ui.components.CampoTexto
import com.app.corpaliv_grupo1.viewmodel.LoginViewModel
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginFuncionarioScreen(navController: NavController) {
    val contexto = LocalContext.current.applicationContext

    // El ViewModel recibe cómo guardar la sesión sin conocer DataStore
    val viewModel: LoginViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                LoginViewModel(alIngresar = { sesion -> SesionDataStore(contexto).guardar(sesion) })
            }
        }
    )

    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val foco = LocalFocusManager.current

    fun abrirCuenta() {
        navController.navigate(Routes.MiCuenta.route) {
            popUpTo(Routes.LoginFuncionario.route) { inclusive = true }
        }
    }

    // Si ya hay una sesión guardada, se salta el login
    LaunchedEffect(Unit) {
        if (SesionDataStore(contexto).observar().first() != null) abrirCuenta()
    }

    LaunchedEffect(estado.autenticado) {
        if (estado.autenticado) abrirCuenta()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.login_titulo)) },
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
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Text(
                        text = stringResource(R.string.login_demo),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                CampoTexto(
                    valor = estado.usuario,
                    onCambio = viewModel::onUsuarioChange,
                    etiqueta = R.string.label_usuario,
                    icono = Icons.Default.Person,
                    error = estado.errorUsuario
                )

                CampoTexto(
                    valor = estado.clave,
                    onCambio = viewModel::onClaveChange,
                    etiqueta = R.string.label_clave,
                    icono = Icons.Default.Lock,
                    error = estado.errorClave,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = {
                        foco.clearFocus()
                        viewModel.ingresar()
                    }),
                    visualTransformation = PasswordVisualTransformation()
                )

                estado.errorGeneral?.let {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = {
                        foco.clearFocus()
                        viewModel.ingresar()
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.btn_ingresar),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                TextButton(onClick = { navController.navigate(Routes.Registro.route) }) {
                    Text(stringResource(R.string.cuenta_registro))
                }

                TextButton(onClick = { navController.navigate(Routes.Recuperar.route) }) {
                    Text(stringResource(R.string.cuenta_recuperar))
                }
            }
        }
    }
}
