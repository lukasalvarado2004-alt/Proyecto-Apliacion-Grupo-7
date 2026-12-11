package com.example.proyecto_apliacion

import com.example.proyecto_apliacion.data.dto.ActualizacionUsuario
import com.example.proyecto_apliacion.data.remote.ApiService
import com.example.proyecto_apliacion.funcionalidades.autenticacion.validarRegistro
import com.example.proyecto_apliacion.funcionalidades.perfil.PerfilViewModel
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class PerfilYRegistroTest {
    @Test
    fun registroMarcaIndividualmenteCadaCampoInvalido() {
        // Arrange
        val correo = "ana@example.org"

        // Act
        val invalidos = validarRegistro("A", "com", "123", "otra")
        val validos = validarRegistro("Ana", correo, "12345678", "12345678")

        // Assert
        assertNotNull(invalidos.nombre)
        assertNotNull(invalidos.correo)
        assertNotNull(invalidos.clave)
        assertNotNull(invalidos.confirmacion)
        assertFalse(invalidos.valido)
        assertTrue(validos.valido)
    }

    @Test
    fun cargaYGuardaElPerfilQueConfirmaElServidor() = runTest {
        // Arrange
        val api = mockk<ApiService>()
        val vm = PerfilViewModel()
        val perfil = remoto.copy(telefono = "912345678", direccion = "Calle 5")
        coEvery { api.obtenerMiPerfil() } returns perfil
        coEvery { api.actualizarUsuario(perfil.id, ActualizacionUsuario("Alicia", perfil.telefono, perfil.direccion)) } returns Response.success(perfil.copy(nombre = "Alicia"))

        // Act
        vm.cargar(api)
        vm.nombre = " Alicia "
        vm.guardar(api)

        // Assert
        assertEquals("Alicia", vm.cuenta?.nombre)
        assertEquals(perfil.email, vm.cuenta?.email)
        assertFalse(vm.ocupado)
    }

    @Test
    fun perfilInvalidoNoEnviaCambiosYErrorDeRedPermiteReintentar() = runTest {
        // Arrange
        val api = mockk<ApiService>()
        val vm = PerfilViewModel()
        coEvery { api.obtenerMiPerfil() } returns remoto
        coEvery { api.actualizarUsuario(any(), any()) } throws IOException()

        // Act
        vm.cargar(api)
        vm.telefono = "1"
        vm.guardar(api)
        coVerify(exactly = 0) { api.actualizarUsuario(any(), any()) }
        vm.telefono = "912345678"
        vm.guardar(api)

        // Assert
        assertFalse(vm.ocupado)
        assertEquals(remoto, vm.cuenta)
        assertTrue(vm.mensaje.contains("confirmar"))
    }
}
