package com.app.corpaliv_grupo1.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import com.app.corpaliv_grupo1.R
import com.app.corpaliv_grupo1.model.EstadoEnvio
import com.app.corpaliv_grupo1.model.ModalidadColaboracion
import com.app.corpaliv_grupo1.repository.RegistroRemoteRepository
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
class FotoFormularioTest : FunSpec({

    val repo = mockk<RegistroRemoteRepository>()
    val foto = mockk<Bitmap>()

    fun crearVm() = FormularioViewModel(SavedStateHandle(), repo)

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    test("la foto tomada queda en el estado") {
        val vm = crearVm()
        vm.onFotoTomada(foto)
        vm.estado.value.foto shouldBe foto
    }

    test("cancelar la cámara conserva la foto anterior") {
        val vm = crearVm()
        vm.onFotoTomada(foto)
        vm.onFotoTomada(null)
        vm.estado.value.foto shouldBe foto
    }

    test("quitar la foto la elimina del estado") {
        val vm = crearVm()
        vm.onFotoTomada(foto)
        vm.onFotoEliminada()
        vm.estado.value.foto shouldBe null
    }

    test("negar el permiso muestra un error que se limpia al tomar la foto") {
        val vm = crearVm()
        vm.onPermisoCamaraDenegado()
        vm.estado.value.errores.foto shouldBe R.string.error_foto_permiso

        vm.onFotoTomada(foto)
        vm.estado.value.errores.foto shouldBe null
    }

    test("un error de cámara no bloquea el envío porque la foto es opcional") {
        coEvery { repo.crear(any()) } returns Resultado.Exito(mockk())
        val vm = crearVm()
        vm.onNombreChange("Ana Prueba")
        vm.onCorreoChange("ana@test.cl")
        vm.onModalidadChange(ModalidadColaboracion.COMPRA)
        vm.onTerminosChange(true)
        vm.onCamaraNoDisponible()

        vm.enviar()

        vm.estado.value.envio shouldBe EstadoEnvio.ENVIADO
    }
})