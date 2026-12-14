package com.app.corpaliv_grupo1.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RolUsuarioTest : FunSpec({

    test("solo el administrador puede eliminar") {
        RolUsuario.desde("ADMINISTRADOR").puedeEliminar shouldBe true
        RolUsuario.desde("FUNCIONARIO").puedeEliminar shouldBe false
        RolUsuario.desde("PERSONA").puedeEliminar shouldBe false
        RolUsuario.desde("EMPRESA").puedeEliminar shouldBe false
    }

    test("persona y empresa no ven los registros y aportan según su tipo") {
        RolUsuario.desde("PERSONA").veRegistros shouldBe false
        RolUsuario.desde("PERSONA").tipoAporte shouldBe TipoColaborador.PERSONA
        RolUsuario.desde("EMPRESA").tipoAporte shouldBe TipoColaborador.EMPRESA
    }

    test("un rol desconocido recibe los permisos mínimos") {
        RolUsuario.desde("OTRO") shouldBe RolUsuario.Persona
    }
})
