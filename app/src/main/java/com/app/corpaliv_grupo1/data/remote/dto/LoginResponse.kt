package com.app.corpaliv_grupo1.data.remote.dto

data class LoginResponse(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val rol: String = "FUNCIONARIO"
)