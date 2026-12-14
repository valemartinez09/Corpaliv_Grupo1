package com.app.corpaliv_grupo1.viewmodel

import com.app.corpaliv_grupo1.R
import com.app.corpaliv_grupo1.data.remote.dto.LoginResponse
import com.app.corpaliv_grupo1.repository.FuncionarioRepository
import com.app.corpaliv_grupo1.repository.Resultado
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest : FunSpec({

    val repo = mockk<FuncionarioRepository>()
    val respuesta = LoginResponse(5, "ana", "Ana", "PERSONA")

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    test("el registro vacío marca los errores de cada campo") {
        val vm = CuentaViewModel(repo)
        vm.registrar()
        vm.estado.value.errorUsuario shouldBe R.string.cuenta_error_usuario
        vm.estado.value.errorNombre shouldBe R.string.cuenta_error_obligatorio
        vm.estado.value.errorClave shouldBe R.string.cuenta_error_clave
        vm.estado.value.errorRespuesta shouldBe R.string.cuenta_error_obligatorio
    }

    test("el registro correcto entrega la sesión") {
        coEvery { repo.registrar("ana", "Ana", "clave1234", "PERSONA", "michi") } returns
                Resultado.Exito(respuesta)
        val vm = CuentaViewModel(repo)
        vm.editar { copy(usuario = "ana", nombre = "Ana", clave = "clave1234", respuesta = "michi") }
        vm.registrar()
        vm.estado.value.sesion shouldBe respuesta
    }

    test("recuperar muestra el error del servidor") {
        coEvery { repo.recuperar(any(), any(), any()) } returns Resultado.Error("Datos incorrectos")
        val vm = CuentaViewModel(repo)
        vm.editar { copy(usuario = "ana", clave = "clave1234", respuesta = "otra") }
        vm.recuperar()
        vm.estado.value.errorGeneral shouldBe "Datos incorrectos"
        vm.estado.value.listo shouldBe false
    }

    test("recuperar con datos correctos queda listo") {
        coEvery { repo.recuperar(any(), any(), any()) } returns Resultado.Exito(Unit)
        val vm = CuentaViewModel(repo)
        vm.editar { copy(usuario = "ana", clave = "clave1234", respuesta = "michi") }
        vm.recuperar()
        vm.estado.value.listo shouldBe true
    }

    test("editar el perfil exige la contraseña actual") {
        val vm = CuentaViewModel(repo)
        vm.editar { copy(nombre = "Ana") }
        vm.guardarPerfil(5)
        vm.estado.value.errorClaveActual shouldBe R.string.cuenta_error_obligatorio
    }

    test("guardar el perfil limpia las contraseñas") {
        coEvery { repo.actualizarPerfil(5, "Ana", "clave1234", "") } returns
                Resultado.Exito(respuesta)
        val vm = CuentaViewModel(repo)
        vm.editar { copy(nombre = "Ana", claveActual = "clave1234") }
        vm.guardarPerfil(5)
        vm.estado.value.listo shouldBe true
        vm.estado.value.claveActual shouldBe ""
    }
})
