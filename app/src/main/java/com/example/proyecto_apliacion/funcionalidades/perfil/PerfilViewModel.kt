package com.example.proyecto_apliacion.funcionalidades.perfil

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.proyecto_apliacion.data.dto.ActualizacionUsuario
import com.example.proyecto_apliacion.data.dto.UsuarioSalidaDTO
import com.example.proyecto_apliacion.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class PerfilViewModel : ViewModel() {
    var cuenta by mutableStateOf<UsuarioSalidaDTO?>(null)
        private set
    var nombre by mutableStateOf("")
    var telefono by mutableStateOf("")
    var direccion by mutableStateOf("")
    var ocupado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set

    val errorNombre get() = if (nombre.trim().length in 2..80) null else "Escribe entre 2 y 80 caracteres."
    val errorTelefono get() = if (telefono.trim().matches(Regex("[+]?[0-9]{8,15}"))) null else "Ingresa entre 8 y 15 dígitos."
    val errorDireccion get() = if (direccion.trim().length in 2..80) null else "Escribe entre 2 y 80 caracteres."

    private fun mostrar(perfil: UsuarioSalidaDTO) {
        cuenta = perfil
        nombre = perfil.nombre.orEmpty()
        telefono = perfil.telefono.orEmpty()
        direccion = perfil.direccion.orEmpty()
    }

    suspend fun cargar(api: ApiService) {
        cuenta = null
        ejecutar { mostrar(api.obtenerMiPerfil()) }
    }

    suspend fun guardar(api: ApiService) {
        val id = cuenta?.id ?: return
        if (errorNombre != null || errorTelefono != null || errorDireccion != null) return
        ejecutar {
            val datos = ActualizacionUsuario(nombre.trim(), telefono.trim(), direccion.trim())
            val respuesta = api.actualizarUsuario(id, datos)
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
            mostrar(requireNotNull(respuesta.body()))
            mensaje = "Cambios guardados en tu cuenta."
        }
    }

    private suspend fun ejecutar(operacion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        mensaje = ""
        try {
            operacion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            mensaje = if (e.code() == 401) "La sesión venció. Vuelve a ingresar." else "El servidor respondió con código " + e.code()
        } catch (e: Exception) {
            mensaje = "No se pudo confirmar la operación. Comprueba la conexión."
        } finally {
            ocupado = false
        }
    }
}
