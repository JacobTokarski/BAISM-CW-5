package com.example.baism_cw_5.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ApiClient {

    private const val BASE_URL = "http://10.0.2.2:8000"

    suspend fun registerPublicKey(publicKeyBase64: String): String = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL/register-key")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            connectTimeout = 5000
            readTimeout = 5000
            doOutput = true
        }

        val jsonBody = JSONObject().apply {
            put("public_key", publicKeyBase64)
        }.toString()

        connection.outputStream.use { os ->
            os.write(jsonBody.toByteArray(Charsets.UTF_8))
        }

        val responseText = readResponse(connection)
        JSONObject(responseText).getString("status")
    }

    suspend fun getEncryptedSecret(): String = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL/get-secret")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            connectTimeout = 5000
            readTimeout = 5000
        }

        val responseText = readResponse(connection)
        JSONObject(responseText).getString("encrypted_secret")
    }

    suspend fun getEncryptedMessage(): String = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL/get-message")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            connectTimeout = 5000
            readTimeout = 5000
        }

        val responseText = readResponse(connection)
        JSONObject(responseText).getString("ciphertext")
    }

    private fun readResponse(connection: HttpURLConnection): String {
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

        if (code !in 200..299) {
            val detail = try {
                JSONObject(body).optString("detail", body)
            } catch (_: Exception) {
                body
            }
            throw RuntimeException("Błąd serwera ($code): $detail")
        }
        return body
    }
}