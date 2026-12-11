package com.example.proyecto_apliacion.data.local

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.proyecto_apliacion.data.remote.ApiService
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class OperadorInventarioLocal(context: Context, archivo: String = "operador_inventario") {
    companion object {
        const val USUARIO = "inventario.local"
        private val bloqueo = Any()
    }

    private val almacen = EncryptedSharedPreferences.create(
        context.applicationContext, archivo,
        MasterKey.Builder(context.applicationContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    private fun bytes(n: Int) = ByteArray(n).also { SecureRandom().nextBytes(it) }
    private fun codificar(datos: ByteArray) = Base64.encodeToString(datos, Base64.NO_WRAP or Base64.URL_SAFE)
    private fun derivar(clave: String, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(clave.toCharArray(), sal, 210000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
    private fun resumen(codigo: String) = MessageDigest.getInstance("SHA-256").digest(codigo.toByteArray(Charsets.UTF_8))

    suspend fun habilitar(api: ApiService, clave: String): String {
        require(api.obtenerMiPerfil().rol.uppercase() in setOf("ADMIN", "ADMINISTRADOR")) { "Se requiere una cuenta administradora del servidor." }
        return synchronized(bloqueo) {
            check(!almacen.contains("sal")) { "Este dispositivo ya tiene un operador habilitado." }
            guardar(clave)
        }
    }

    fun autenticar(clave: String): Boolean = synchronized(bloqueo) {
        val sal = almacen.getString("sal", null) ?: return@synchronized false
        val esperado = almacen.getString("verificador", null) ?: return@synchronized false
        MessageDigest.isEqual(Base64.decode(esperado, Base64.URL_SAFE), derivar(clave, Base64.decode(sal, Base64.URL_SAFE)))
    }

    fun recuperar(codigo: String, nuevaClave: String): String = synchronized(bloqueo) {
        val previo = almacen.getString("rescate", null)
        require(previo != null && MessageDigest.isEqual(Base64.decode(previo, Base64.URL_SAFE), resumen(codigo.trim()))) { "Código de recuperación inválido." }
        guardar(nuevaClave)
    }

    private fun guardar(clave: String): String {
        require(clave.length in 8..72) { "Usa una contraseña de 8 a 72 caracteres." }
        val sal = bytes(16)
        val rescate = codificar(bytes(24))
        check(almacen.edit().putString("sal", codificar(sal))
            .putString("verificador", codificar(derivar(clave, sal)))
            .putString("rescate", codificar(resumen(rescate))).commit()) { "No se pudo guardar en el dispositivo." }
        return rescate
    }
}
