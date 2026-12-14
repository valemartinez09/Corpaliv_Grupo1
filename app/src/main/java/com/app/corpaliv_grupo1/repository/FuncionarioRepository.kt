package com.app.corpaliv_grupo1.repository

import com.app.corpaliv_grupo1.data.remote.FuncionariosApi
import com.app.corpaliv_grupo1.data.remote.RetrofitClient
import com.app.corpaliv_grupo1.data.remote.dto.LoginRequest
import com.app.corpaliv_grupo1.data.remote.dto.LoginResponse
import retrofit2.HttpException

class FuncionarioRepository(
    private val api: FuncionariosApi = RetrofitClient.funcionarios
) {
    suspend fun login(usuario: String, clave: String): Resultado<LoginResponse> =
        llamarApi { api.login(LoginRequest(usuario.trim(), clave)) }

    suspend fun registrar(
        usuario: String, nombre: String, clave: String, rol: String, respuesta: String
    ): Resultado<LoginResponse> = llamarApi {
        api.registrar(mapOf(
            "usuario" to usuario.trim(), "nombre" to nombre.trim(),
            "clave" to clave, "rol" to rol, "respuesta" to respuesta
        ))
    }

    suspend fun recuperar(usuario: String, respuesta: String, claveNueva: String): Resultado<Unit> =
        llamarApi {
            val r = api.recuperar(mapOf(
                "usuario" to usuario.trim(), "respuesta" to respuesta, "claveNueva" to claveNueva
            ))
            if (!r.isSuccessful) throw HttpException(r)
        }

    suspend fun actualizarPerfil(
        id: Long, nombre: String, claveActual: String, claveNueva: String
    ): Resultado<LoginResponse> = llamarApi {
        api.perfil(id, mapOf(
            "nombre" to nombre.trim(), "claveActual" to claveActual, "claveNueva" to claveNueva
        ))
    }
}