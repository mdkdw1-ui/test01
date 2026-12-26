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
        if (text.isBlank() || endpoint.isBlank() || apiKey.isBlank() ||
            model.isBlank()
        ) {
            lastError = "엔드포인트/모델/키가 비어 있습니다"
            return null
        }
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(endpoint.trim())
            // API 키를 평문 HTTP로 보내지 않습니다. 같은 기기의
            // 로컬 서버(localhost)만 예외로 둡니다.
            val host = url.host.lowercase()
            if (url.protocol != "https" &&
                host != "localhost" && host != "127.0.0.1" && host != "::1"
            ) {
                lastError = "HTTPS 엔드포인트만 사용할 수 있습니다"
                return null
            }
            val connection = url.openConnection() as HttpURLConnection
            conn = connection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
            connection.doOutput = true
            connection.connectTimeout = 8000
            connection.readTimeout = 15000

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

            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val code = connection.responseCode
            if (code !in 200..299) {
                val err = try {
                    val stream = connection.errorStream
                    if (stream == null) {
                        ""
                    } else {
                        BufferedReader(
                            InputStreamReader(stream, Charsets.UTF_8)
                        ).use { readCapped(it) }
                    }
                } catch (_: Exception) {
                    ""
                }
                lastError = "HTTP $code ${err.take(300)}"
                return null
            }

            val resp = BufferedReader(
                InputStreamReader(connection.inputStream, Charsets.UTF_8)
            ).use { readCapped(it) }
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
        } finally {
            // 연결을 닫지 않으면 소켓이 남아 다음 요청이 늦어집니다.
            conn?.disconnect()
        }
    }

    /** 응답이 비정상적으로 커도 메모리를 다 쓰지 않게 상한을 둡니다. */
    private fun readCapped(reader: BufferedReader): String {
        val sb = StringBuilder()
        val buf = CharArray(4096)
        while (sb.length < 65536) {
            val read = reader.read(buf)
            if (read < 0) break
            sb.append(buf, 0, minOf(read, 65536 - sb.length))
        }
        return sb.toString()
    }
}
