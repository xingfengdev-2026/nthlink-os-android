package com.nthlink.android.client.server

import android.os.Build
import android.util.Log
import com.nthlink.android.core.Root
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.UUID

/**
 * Embedded HTTP server that serves VPN config data as JSON.
 *
 * Endpoints:
 *   GET /config     - Fetches fresh VPN config from Go native SDK and returns as JSON
 *   GET /encrypt    - Encrypts the "text" query parameter
 *   GET /decrypt    - Decrypts the "text" query parameter
 *   GET /health     - Simple health check
 *   GET /debug      - Intercept Go SDK internal HTTP requests via DoRequestListener
 */
class ConfigHttpServer(port: Int) : NanoHTTPD(port) {

    companion object {
        private const val TAG = "ConfigHttpServer"
        private const val MIME_JSON = "application/json"
    }

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val method = session.method

        Log.d(TAG, "$method $uri")

        return try {
            when {
                uri == "/config" || uri == "/" -> serveConfig()
                uri == "/encrypt" -> serveEncrypt(session)
                uri == "/decrypt" -> serveDecrypt(session)
                uri == "/health" -> serveHealth()
                uri == "/debug" -> serveDebug()
                else -> newFixedLengthResponse(
                    Response.Status.NOT_FOUND,
                    MIME_JSON,
                    """{"error": "Not found", "path": "$uri"}"""
                )
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error serving $uri", e)
            newFixedLengthResponse(
                Response.Status.INTERNAL_ERROR,
                MIME_JSON,
                """{"error": "${e.message?.replace("\"", "\\\"") ?: "Unknown error"}"}"""
            )
        }
    }

    private fun serveConfig(): Response {
        val configJson = Root.getConfig()
        val response = newFixedLengthResponse(Response.Status.OK, MIME_JSON, configJson)
        response.addHeader("Access-Control-Allow-Origin", "*")
        return response
    }

    private fun serveEncrypt(session: IHTTPSession): Response {
        val text = session.parms["text"] ?: return newFixedLengthResponse(
            Response.Status.BAD_REQUEST,
            MIME_JSON,
            """{"error": "Missing 'text' query parameter"}"""
        )
        val encrypted = root.Root.encrypt(text)
        val response = newFixedLengthResponse(
            Response.Status.OK,
            MIME_JSON,
            """{"result": "$encrypted"}"""
        )
        response.addHeader("Access-Control-Allow-Origin", "*")
        return response
    }

    private fun serveDecrypt(session: IHTTPSession): Response {
        val text = session.parms["text"] ?: return newFixedLengthResponse(
            Response.Status.BAD_REQUEST,
            MIME_JSON,
            """{"error": "Missing 'text' query parameter"}"""
        )
        val decrypted = root.Root.decrypt(text)
        val response = newFixedLengthResponse(
            Response.Status.OK,
            MIME_JSON,
            """{"result": "$decrypted"}"""
        )
        response.addHeader("Access-Control-Allow-Origin", "*")
        return response
    }

    private fun serveHealth(): Response {
        val response = newFixedLengthResponse(
            Response.Status.OK,
            MIME_JSON,
            """{"status": "ok", "sdkVersion": "${root.Root.Version}"}"""
        )
        response.addHeader("Access-Control-Allow-Origin", "*")
        return response
    }

    private fun serveDebug(): Response {
        Root.initialize()

        val captured = mutableListOf<JSONObject>()

        // Create DoRequestListener to intercept SDK's HTTP requests
        val requestListener = object : root.DoRequestListener {
            override fun onReceived(result: root.DoRequestResult) {
                val entry = JSONObject()
                entry.put("timestamp", result.timestamp ?: "")
                entry.put("domainName", result.domainName ?: "")
                entry.put("message", result.message ?: "")
                entry.put("responseStatusCode", result.responseStatusCode)
                entry.put("responseBody", result.responseBody ?: "")
                captured.add(entry)
                Log.d(TAG, "DoRequestListener.onReceived: domain=${result.domainName} status=${result.responseStatusCode} body_len=${result.responseBody?.length ?: 0}")
            }
        }

        val verifyListener = object : root.VerifyResponseListener {
            override fun onReceived(result: root.VerifyResponseResult) {
                val entry = JSONObject()
                entry.put("type", "verify")
                entry.put("timestamp", result.timestamp ?: "")
                entry.put("message", result.message ?: "")
                captured.add(entry)
                Log.d(TAG, "VerifyResponseListener.onReceived: msg=${result.message}")
            }
        }

        // Build config params
        val configParams = root.ConfigParams()
        configParams.language = Locale.getDefault().language
        configParams.timezone = "CST"
        configParams.appVersion = "6.8.0"
        configParams.sdkVersion = root.Root.Version
        val deviceParams = root.DeviceParams()
        deviceParams.os = "android"
        deviceParams.osVersion = Build.VERSION.RELEASE
        deviceParams.manufacturer = Build.MANUFACTURER
        deviceParams.model = Build.MODEL
        configParams.device = deviceParams
        configParams.clientId = UUID.randomUUID().toString()

        // Call getConfig WITH listeners to capture intermediate data
        val configJson: String
        try {
            configJson = root.Root.getConfig("", configParams, requestListener, verifyListener)
        } catch (e: Throwable) {
            val errResult = JSONObject()
            errResult.put("error", e.message)
            errResult.put("captured", JSONArray(captured))
            val resp = newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_JSON, errResult.toString(2))
            resp.addHeader("Access-Control-Allow-Origin", "*")
            return resp
        }

        val result = JSONObject()
        result.put("config_length", configJson.length)
        result.put("captured_events", JSONArray(captured))
        result.put("config_preview", if (configJson.length > 500) configJson.substring(0, 500) + "..." else configJson)

        val resp = newFixedLengthResponse(Response.Status.OK, MIME_JSON, result.toString(2))
        resp.addHeader("Access-Control-Allow-Origin", "*")
        return resp
    }
}
