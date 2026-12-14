package com.app.corpaliv_grupo1.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Datos mínimos de la sesión del funcionario. Nunca incluye la contraseña. */
data class Sesion(
    val id: Long,
    val usuario: String,
    val nombre: String
)

/**
 * Almacenamiento LOCAL de la sesión (DataStore).
 * Los datos de negocio viven en los microservicios; en el teléfono solo queda
 * quién inició sesión, para no pedir el login cada vez que se abre la app.
 */
class SesionDataStore(context: Context) {

    private val contexto = context.applicationContext

    private val claveId = longPreferencesKey("sesion_id")
    private val claveUsuario = stringPreferencesKey("sesion_usuario")
    private val claveNombre = stringPreferencesKey("sesion_nombre")

    /** Emite la sesión guardada, o null si nadie ha iniciado sesión. */
    fun observar(): Flow<Sesion?> = contexto.dataStore.data.map { prefs ->
        val id = prefs[claveId]
        val usuario = prefs[claveUsuario]
        val nombre = prefs[claveNombre]
        if (id != null && usuario != null && nombre != null) {
            Sesion(id, usuario, nombre)
        } else {
            null
        }
    }

    suspend fun guardar(sesion: Sesion) {
        contexto.dataStore.edit { prefs ->
            prefs[claveId] = sesion.id
            prefs[claveUsuario] = sesion.usuario
            prefs[claveNombre] = sesion.nombre
        }
    }

    suspend fun cerrar() {
        contexto.dataStore.edit { prefs ->
            prefs.remove(claveId)
            prefs.remove(claveUsuario)
            prefs.remove(claveNombre)
        }
    }
}