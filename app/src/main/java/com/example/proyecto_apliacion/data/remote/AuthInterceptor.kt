package com.example.proyecto_apliacion.data.remote


import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        // Si hay un token guardado, lo inyectamos en el Header
        val request = chain.request()
        val publica = request.method == "POST" && request.url.encodedPath in setOf("/api/v1/auth/login", "/api/v1/usuarios")
        if (!publica) sessionManager.obtenerToken()?.let { token ->
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}