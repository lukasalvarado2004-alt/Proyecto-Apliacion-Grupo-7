package com.example.proyecto_apliacion.funcionalidades.inventario

val categoriasIniciales = listOf("Ropa", "Mochilas", "Accesorios")

data class ErroresProducto(val codigo: String?, val nombre: String?, val categoria: String?, val stock: String?, val precio: String?) {
    val primero get() = codigo ?: nombre ?: categoria ?: stock ?: precio
}

fun validarProducto(id: String, nombre: String, categoria: String, stock: String, precio: String, categorias: List<String> = categoriasIniciales) = ErroresProducto(
    when {
        id.isBlank() -> "Ingresa un código de producto."
        !id.trim().uppercase().matches(Regex("[A-Z0-9-]{3,12}")) -> "Usa 3–12 caracteres: letras, números o guion."
        else -> null
    },
    if (nombre.trim().length < 3) "El nombre debe tener al menos 3 caracteres." else null,
    if (categoria !in categorias) "Selecciona una categoría válida." else null,
    if ((stock.toIntOrNull() ?: -1) !in 0..1_000_000) "El stock debe ser un número entre 0 y 1.000.000." else null,
    if ((precio.toIntOrNull() ?: 0) <= 0) "El precio debe ser mayor que cero." else null
)
