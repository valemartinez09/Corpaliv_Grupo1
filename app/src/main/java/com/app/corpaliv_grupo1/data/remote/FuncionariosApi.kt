package com.app.corpaliv_grupo1.data.remote

import com.app.corpaliv_grupo1.data.remote.dto.LoginRequest
import com.app.corpaliv_grupo1.data.remote.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.*

interface FuncionariosApi {
    @POST("api/funcionarios/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("api/funcionarios/registro")
    suspend fun registrar(@Body datos: Map<String, String>): LoginResponse

    @POST("api/funcionarios/recuperar")
    suspend fun recuperar(@Body datos: Map<String, String>): Response<Unit>

    @PUT("api/funcionarios/{id}/perfil")
    suspend fun perfil(@Path("id") id: Long, @Body datos: Map<String, String>): LoginResponse
}