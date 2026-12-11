package com.example.proyecto_apliacion.funcionalidades.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_apliacion.data.DefaultAppContainer
import kotlinx.coroutines.launch

@Composable
fun PerfilScreen(onCerrarSesion: () -> Unit, cuenta: String) {
    val context = LocalContext.current
    val api = remember(context) { DefaultAppContainer(context).apiService }
    val vm: PerfilViewModel = viewModel(key = "perfil/" + cuenta)
    val scope = rememberCoroutineScope()
    LaunchedEffect(vm) { vm.cargar(api) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        if (vm.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (vm.cuenta != null) {
            Text(vm.cuenta?.email.orEmpty())
            CampoPerfil("Nombre", vm.nombre, vm.errorNombre, !vm.ocupado) { vm.nombre = it }
            CampoPerfil("Teléfono", vm.telefono, vm.errorTelefono, !vm.ocupado) { vm.telefono = it }
            CampoPerfil("Dirección", vm.direccion, vm.errorDireccion, !vm.ocupado) { vm.direccion = it }
            Button(onClick = { scope.launch { vm.guardar(api) } }, enabled = !vm.ocupado && vm.errorNombre == null && vm.errorTelefono == null && vm.errorDireccion == null) { Text("Guardar cambios") }
        } else if (!vm.ocupado) {
            OutlinedButton(onClick = { scope.launch { vm.cargar(api) } }) { Text("Volver a cargar") }
        }
        if (vm.mensaje.isNotEmpty()) Text(vm.mensaje)
        TextButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
    }
}

@Composable
private fun CampoPerfil(etiqueta: String, valor: String, error: String?, habilitado: Boolean, alCambiar: (String) -> Unit) {
    OutlinedTextField(value = valor, onValueChange = alCambiar, label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(), enabled = habilitado, singleLine = true, isError = error != null,
        supportingText = { error?.let { Text(it) } },
        trailingIcon = { if (error != null) Icon(Icons.Default.Error, "Error") })
}
