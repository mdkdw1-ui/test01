package com.example.test01

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object AiCorrector {

    /** 마지막 실패 이유 (연결 테스트 화면 표시용) */
    @Volatile
    var lastError: String = ""

    fun correct(text: String, endpoint: String, apiKey: String, model: String): String? {
        if (text.isBlank() || endpoint.isBlank() || apiKey.isBlank()) {
            lastError = "엔드포인트/키가 비어 있습니다"
            return null
        }
        return try {
            val url = URL(endpoint.trim())
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
            conn.doOutput = true
            conn.connectTimeout = 8000
            conn.readTimeout = 15000

            val messages = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put(
                        "content",
                        "You are a typo corrector. Fix spelling/grammar errors. " +
                            "Reply with ONLY the corrected text. If no errors, reply with the original text unchanged."
                    )
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", text)
                })
            }

            val body = JSONObject().apply {
                put("model", model.trim())
                put("messages", messages)
                put("temperature", 0.0)
            }.toString()

            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code !in 200..299) {
                val err = try {
                    BufferedReader(
                        InputStreamReader(conn.errorStream, Charsets.UTF_8)
                    ).use { it.readText() }
                } catch (_: Exception) {
                    ""
                }
                lastError = "HTTP $code ${err.take(300)}"
                return null
            }

            val resp = BufferedReader(
                InputStreamReader(conn.inputStream, Charsets.UTF_8)
            ).use { it.readText() }
            val json = JSONObject(resp)
            val out = json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
                .trim('"')
            if (out.isBlank()) {
                lastError = "빈 응답: ${resp.take(300)}"
                null
            } else {
                lastError = ""
                out
            }
        } catch (e: Exception) {
            lastError = "${e.javaClass.simpleName}: ${e.message}"
            null
        }
    }
}
