package com.example.test01

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object AiCorrector {

fun correct(text: String, endpoint: String, apiKey: String, model: String): String? {
if (text.isBlank() || endpoint.isBlank() || apiKey.isBlank()) return null
return try {
val url = URL(endpoint)
val conn = url.openConnection() as HttpURLConnection
conn.requestMethod = "POST"
conn.setRequestProperty("Content-Type", "application/json")
conn.setRequestProperty("Authorization", "Bearer $apiKey")
conn.doOutput = true
conn.connectTimeout = 5000
conn.readTimeout = 5000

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
put("model", model)
put("messages", messages)
put("temperature", 0.0)
}.toString()

conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

if (conn.responseCode !in 200..299) return null

val resp = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
val json = JSONObject(resp)
val out = json.getJSONArray("choices")
.getJSONObject(0)
.getJSONObject("message")
.getString("content")
.trim()
.trim('"')
if (out.isBlank()) null else out
} catch (_: Exception) {
null
}
}
}
