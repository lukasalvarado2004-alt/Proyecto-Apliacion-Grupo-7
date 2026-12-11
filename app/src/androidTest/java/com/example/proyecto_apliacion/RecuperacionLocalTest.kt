package com.example.proyecto_apliacion

import androidx.test.platform.app.InstrumentationRegistry
import com.example.proyecto_apliacion.data.dto.*
import com.example.proyecto_apliacion.data.local.OperadorInventarioLocal
import com.example.proyecto_apliacion.data.remote.ApiService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response
import java.util.UUID

class RecuperacionLocalTest {
    @Test fun soloAdminPuedeHabilitarYUnCodigoSoloSeUsaUnaVez() = runBlocking {
        // Arrange
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val archivo = "prueba_operador_" + UUID.randomUUID()
        val operador = OperadorInventarioLocal(contexto, archivo)
        var rol = "CLIENTE"
        val api = object : ApiService {
            override suspend fun obtenerMiPerfil() = UsuarioSalidaDTO(1L, "Prueba", "test@example.org", "", "", rol, "")
            override suspend fun login(credenciales: LoginDTO): TokenDTO = error("Fuera del flujo")
            override suspend fun actualizarUsuario(id: Long, usuario: ActualizacionUsuario): Response<UsuarioSalidaDTO> = error("Fuera del flujo")
            override suspend fun eliminarUsuario(id: Long): Response<Unit> = error("Fuera del flujo")
        }
        try {
            // Act
            assertTrue(runCatching { operador.habilitar(api, "primera-clave") }.isFailure)
            rol = "ADMINISTRADOR"
            val inicial = operador.habilitar(api, "primera-clave")
            assertTrue(operador.autenticar("primera-clave"))
            assertTrue(runCatching { operador.recuperar("invalido", "nueva-clave") }.isFailure)
            val nuevo = operador.recuperar(inicial, "nueva-clave")

            // Assert
            assertNotEquals(inicial, nuevo)
            assertFalse(operador.autenticar("primera-clave"))
            assertTrue(operador.autenticar("nueva-clave"))
            assertTrue(runCatching { operador.recuperar(inicial, "tercera-clave") }.isFailure)
        } finally {
            contexto.deleteSharedPreferences(archivo)
        }
    }
}
