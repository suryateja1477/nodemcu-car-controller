package com.example

import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

object CarApiClient {
    private val ALLOWED_COMMANDS = setOf("F", "B", "L", "R", "G", "I", "H", "J", "S")
    private val IPV4_PORT_REGEX = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})(?::(\\d{1,5}))?$")

    private val client = OkHttpClient.Builder()
        .connectTimeout(500, TimeUnit.MILLISECONDS)
        .readTimeout(500, TimeUnit.MILLISECONDS)
        .build()

    fun isValidLocalIpAddress(input: String): Boolean {
        return parseLocalIpAndPort(input) != null
    }

    internal fun buildCommandUrl(ipAddress: String, command: String): HttpUrl? {
        if (command !in ALLOWED_COMMANDS) return null
        val (host, port) = parseLocalIpAndPort(ipAddress) ?: return null
        return HttpUrl.Builder()
            .scheme("http")
            .host(host)
            .apply { if (port != null) port(port) }
            .addPathSegment("")
            .addQueryParameter("State", command)
            .build()
    }

    private fun parseLocalIpAndPort(input: String): Pair<String, Int?>? {
        val trimmed = input.trim()
        val match = IPV4_PORT_REGEX.matchEntire(trimmed) ?: return null

        val octets = (1..4).map { idx ->
            match.groupValues[idx].toIntOrNull()?.takeIf { it in 0..255 } ?: return null
        }

        val isPrivateLocal =
            octets[0] == 10 ||
                (octets[0] == 172 && octets[1] in 16..31) ||
                (octets[0] == 192 && octets[1] == 168) ||
                (octets[0] == 169 && octets[1] == 254)
        if (!isPrivateLocal) return null

        val portStr = match.groupValues[5]
        val port = if (portStr.isEmpty()) {
            null
        } else {
            portStr.toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
        }

        val host = octets.joinToString(".")
        return host to port
    }

    fun sendCommand(ipAddress: String, command: String) {
        val url = buildCommandUrl(ipAddress, command) ?: return
        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // Ignore network errors when car is unreachable
            }

            override fun onResponse(call: Call, response: Response) {
                response.close()
            }
        })
    }
}
