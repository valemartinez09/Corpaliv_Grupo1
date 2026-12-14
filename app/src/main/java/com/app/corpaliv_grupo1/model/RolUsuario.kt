package com.app.corpaliv_grupo1.model

sealed class RolUsuario(val nombre: String) {
    open val veRegistros: Boolean = false
    open val puedeEliminar: Boolean = false
    open val tipoAporte: TipoColaborador? = null

    object Administrador : RolUsuario("Administrador") {
        override val veRegistros = true
        override val puedeEliminar = true
    }
    object Funcionario : RolUsuario("Funcionario") {
        override val veRegistros = true
    }
    object Persona : RolUsuario("Persona") {
        override val tipoAporte = TipoColaborador.PERSONA
    }
    object Empresa : RolUsuario("Empresa") {
        override val tipoAporte = TipoColaborador.EMPRESA
    }

    companion object {
        fun desde(valor: String): RolUsuario = when (valor) {
            "ADMINISTRADOR" -> Administrador
            "FUNCIONARIO" -> Funcionario
            "EMPRESA" -> Empresa
            else -> Persona
        }
    }
}