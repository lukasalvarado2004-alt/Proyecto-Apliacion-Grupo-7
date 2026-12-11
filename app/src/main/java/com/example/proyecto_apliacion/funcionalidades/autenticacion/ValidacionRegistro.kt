package com.example.proyecto_apliacion.funcionalidades.autenticacion

data class ErroresRegistro(
    val nombre: String?, val correo: String?, val clave: String?, val confirmacion: String?
) {
    val valido get() = nombre == null && correo == null && clave == null && confirmacion == null
}

fun validarRegistro(nombre: String, correo: String, clave: String, confirmacion: String) = ErroresRegistro(
    if (nombre.trim().length in 2..80) null else "Usa entre 2 y 80 caracteres.",
    if (correo.trim().length <= 254 && Regex("[^@\\s]+@[^@\\s]+[.][^@\\s]+").matches(correo.trim())) null else "Ingresa un correo válido.",
    if (clave.length in 8..72) null else "Usa entre 8 y 72 caracteres.",
    if (confirmacion.isNotEmpty() && clave == confirmacion) null else "Las contraseñas deben coincidir."
)

fun errorTelefono(valor: String): String? =
    if (valor.trim().matches(Regex("[+]?[0-9]{8,15}"))) null else "Ingresa entre 8 y 15 dígitos."

fun errorDireccion(valor: String): String? =
    if (valor.trim().length in 2..80) null else "Escribe entre 2 y 80 caracteres."
