package dev.mobilearr.app.core

import dev.mobilearr.app.model.ServiceId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class ServiceHealthChecker {
    private val client = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun check(service: ServiceId, port: Int): Boolean = withContext(Dispatchers.IO) {
        val url = "http://127.0.0.1:$port${service.healthPath}"
        val request = Request.Builder().url(url).get().build()
        try {
            client.newCall(request).execute().use { response ->
                // Transmission may return 401/409 when RPC auth or session header is enforced
                response.code in 200..399 || (service == ServiceId.TRANSMISSION && response.code in listOf(401, 409))
            }
        } catch (_: Exception) {
            false
        }
    }
}
