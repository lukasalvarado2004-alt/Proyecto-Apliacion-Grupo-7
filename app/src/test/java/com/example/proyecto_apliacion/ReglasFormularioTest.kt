package com.example.proyecto_apliacion

import com.example.proyecto_apliacion.funcionalidades.inventario.validarProducto
import com.example.proyecto_apliacion.funcionalidades.autenticacion.validarRegistro
import org.junit.Assert.*
import org.junit.Test

class ReglasFormularioTest {
    @Test fun limitesDeStockYPrecio() {
        val valida = { stock: String, precio: String -> validarProducto("K01", "Bolso", "Ropa", stock, precio) }
        assertNull(valida("0", "1").primero)
        assertNull(valida("1000000", "1").primero)
        for (s in listOf("-1", "1000001", "", "xyz")) assertNotNull(valida(s, "1").stock)
        for (p in listOf("-1", "0", "999999999999", "")) assertNotNull(valida("2", p).precio)
    }

    @Test fun camposDeProductoYCategoriaConfigurada() {
        val errores = validarProducto("?", "X", "Otra", "2", "100")
        assertNotNull(errores.codigo)
        assertNotNull(errores.nombre)
        assertNotNull(errores.categoria)
        assertNull(validarProducto("A-1", "Bolso", "Nueva", "2", "100", listOf("Nueva")).primero)
    }

    @Test fun limitesDelRegistro() {
        val clave = "abcdefgh"
        assertTrue(validarRegistro("Lu", "lu@example.org", clave, clave).valido)
        assertFalse(validarRegistro("L", "lu@example.org", clave, clave).valido)
        assertFalse(validarRegistro("Lu", "correo", clave, clave).valido)
        assertFalse(validarRegistro("Lu", "lu@example.org", clave, "otra").valido)
        assertFalse(validarRegistro("Lu", "lu@example.org", "x".repeat(73), "x".repeat(73)).valido)
    }
}
