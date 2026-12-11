package com.example.proyecto_apliacion.funcionalidades.autenticacion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.proyecto_apliacion.data.DefaultAppContainer
import com.example.proyecto_apliacion.data.local.OperadorInventarioLocal
import kotlinx.coroutines.*

@Composable
fun DialogoOperador(alta: Boolean, alCerrar: () -> Unit) {
    val contexto = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var codigo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var nuevoCodigo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var trabajando by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = { if (!trabajando && nuevoCodigo.isEmpty()) alCerrar() },
        title = { Text(if (alta) "Habilitar inventario local" else "Recuperar contraseña") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (nuevoCodigo.isNotEmpty()) {
                    Text("Guarda el código de recuperación de inventario.local en un lugar privado. Solo se muestra ahora.")
                    SelectionContainer { Text(nuevoCodigo) }
                } else {
                    Text(if (alta) "La cuenta inventario.local podrá gestionar productos y movimientos en este dispositivo."
                        else "Para inventario.local, ingresa el código entregado al habilitar la cuenta. Para cuentas con correo, contacta al administrador. La API no admite restablecer sus contraseñas.")
                    if (!alta) OutlinedTextField(codigo, { codigo = it }, label = { Text("Código de recuperación") }, singleLine = true)
                    OutlinedTextField(clave, { clave = it }, label = { Text("Nueva contraseña") }, visualTransformation = PasswordVisualTransformation(), singleLine = true,
                        supportingText = { Text("De 8 a 72 caracteres") }, isError = clave.isNotEmpty() && clave.length !in 8..72)
                    OutlinedTextField(confirmar, { confirmar = it }, label = { Text("Confirmar contraseña") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(), isError = confirmar.isNotEmpty() && clave != confirmar,
                        supportingText = { if (confirmar.isNotEmpty() && clave != confirmar) Text("Las contraseñas deben coincidir.") })
                    if (mensaje.isNotBlank()) Text(mensaje)
                    if (trabajando) LinearProgressIndicator()
                }
            }
        },
        confirmButton = {
            if (nuevoCodigo.isNotEmpty()) TextButton(onClick = alCerrar) { Text("Guardé el código") }
            else Button(enabled = !trabajando && clave.length in 8..72 && clave == confirmar && (alta || codigo.isNotBlank()), onClick = {
                trabajando = true
                scope.launch {
                    try {
                        nuevoCodigo = withContext(Dispatchers.IO) {
                            val operador = OperadorInventarioLocal(contexto)
                            if (alta) operador.habilitar(DefaultAppContainer(contexto).apiService, clave)
                            else operador.recuperar(codigo, clave)
                        }
                        clave = ""; confirmar = ""; codigo = ""
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { mensaje = e.localizedMessage ?: "No se pudo completar la operación." }
                    finally { trabajando = false }
                }
            }) { Text(if (alta) "Habilitar" else "Cambiar contraseña") }
        },
        dismissButton = { if (nuevoCodigo.isEmpty() && !trabajando) TextButton(onClick = alCerrar) { Text("Cancelar") } }
    )
}
