package com.app.corpaliv_grupo1.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Sesión que se guarda en el teléfono (almacenamiento local). Nunca incluye la contraseña. */
data class Sesion(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val rol: String = "FUNCIONARIO"
)

class SesionDataStore(private val context: Context) {
    private val id = longPreferencesKey("sesion_id")
    private val usuario = stringPreferencesKey("sesion_usuario")
    private val nombre = stringPreferencesKey("sesion_nombre")
    private val rol = stringPreferencesKey("sesion_rol")

    fun observar(): Flow<Sesion?> = context.dataStore.data.map { p ->
        p[id]?.let {
            Sesion(it, p[usuario].orEmpty(), p[nombre].orEmpty(), p[rol] ?: "FUNCIONARIO")
        }
    }

    suspend fun guardar(sesion: Sesion) {
        context.dataStore.edit {
            it[id] = sesion.id
            it[usuario] = sesion.usuario
            it[nombre] = sesion.nombre
            it[rol] = sesion.rol
        }
    }

    suspend fun cerrar() {
        context.dataStore.edit {
            it.remove(id)
            it.remove(usuario)
            it.remove(nombre)
            it.remove(rol)
        }
    }
}