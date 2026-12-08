package com.techkadak.app.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiTestResult(val ok: Boolean, val message: String, val latencyMs: Long = 0L)

/**
 * Provider-independent engine: OpenAI-compatible, Gemini, OpenRouter.
 * Keys are decrypted from Keystore-backed storage just-in-time and never logged.
 */
object AiEngine {

    private val json = "application/json; charset=utf-8".toMediaType()

    private fun clientFor(timeoutSec: Int): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(timeoutSec.toLong().coerceAtLeast(20L), TimeUnit.SECONDS)
        .writeTimeout(timeoutSec.toLong().coerceAtLeast(20L), TimeUnit.SECONDS)
        .build()

    private fun keyOf(p: AiProvider): String? =
        p.apiKeyEnc.takeIf { it.isNotBlank() }?.let { AiKeystore.decrypt(it) }

    fun providerLabel(p: AiProvider): String = "${p.name} • ${p.model.ifBlank { "no model" }}"

    /** Build a chat-completion request body independent of provider type. */
    private fun buildBody(p: AiProvider, messages: List<AiMessage>): Pair<String, Request.Builder> {
        val key = keyOf(p) ?: error("API key not found. Add it in AI Settings.")
        val msgs = JSONArray()
        (listOf(AiMessage(role = "system", content = "You are TECH KADAK AI — a helpful Android assistant inside the Tech Kadak app. Answer concisely and accurately.")) + messages)
            .forEach { m -> msgs.put(JSONObject().put("role", m.role).put("content", m.content)) }

        return when (p.type) {
            "gemini" -> {
                val body = JSONObject()
                    .put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", messages.last().content)))))
                    .put("generationConfig", JSONObject().put("temperature", p.temperature).put("maxOutputTokens", p.maxTokens))
                val url = p.baseUrl.trimEnd('/') + ":generateContent?key=" + key
                body.toString() to Request.Builder().url(url).post(body.toString().toRequestBody(json))
            }
            else -> {
                val body = JSONObject()
                    .put("model", p.model)
                    .put("messages", msgs)
                    .put("temperature", p.temperature)
                    .put("max_tokens", p.maxTokens)
                val url = p.baseUrl.trimEnd('/') + "/chat/completions"
                val req = Request.Builder().url(url)
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .post(body.toString().toRequestBody(json))
                if (p.type == "openrouter") req.header("HTTP-Referer", "https://techkadak.github.io") else req
                body.toString() to req
            }
        }
    }

    /** Complete a message (non-streaming). Returns full assistant text. */
    suspend fun complete(p: AiProvider, messages: List<AiMessage>): String = withContext(Dispatchers.IO) {
        val (_, req) = buildBody(p, messages)
        clientFor(p.timeoutSec).newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}: ${resp.body?.string()?.take(200)}")
            when (p.type) {
                "gemini" -> {
                    val body = JSONObject(resp.body!!.string())
                    val cands = body.optJSONArray("candidates")
                    if (cands == null || cands.length() == 0) error("No candidates in response")
                    cands.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
                        ?.getJSONObject(0)?.optString("text", "")?.trim() ?: error("Malformed response")
                }
                else -> {
                    val body = JSONObject(resp.body!!.string())
                    val choices = body.optJSONArray("choices")
                    if (choices == null || choices.length() == 0) error("No choices in response")
                    choices.getJSONObject(0).optJSONObject("message")?.optString("content", "")?.trim()
                        ?: error("Malformed response")
                }
            }
        }
    }

    /**
     * Streaming completion. [onDelta] receives text chunks as they arrive.
     * OpenAI-compatible SSE; Gemini falls back to full response (server streams
     * only via alternate endpoints — we read the full body for reliability).
     */
    suspend fun completeStreaming(
        p: AiProvider,
        messages: List<AiMessage>,
        onDelta: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        if (p.type == "gemini") {
            val full = complete(p, messages)
            onDelta(full)
            return@withContext full
        }
        val (_, reqBuilder) = buildBody(p, messages)
        val req = reqBuilder.header("Accept", "text/event-stream").build()
        val sb = StringBuilder()
        clientFor(p.timeoutSec).newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}: ${resp.body?.string()?.take(200)}")
            val src = resp.body?.source() ?: error("empty body")
            while (true) {
                val line = src.readUtf8Line() ?: break
                if (line.startsWith("data:")) {
                    val data = line.removePrefix("data:").trim()
                    if (data == "[DONE]") break
                    runCatching {
                        val obj = JSONObject(data)
                        val delta = obj.optJSONArray("choices")?.getJSONObject(0)
                            ?.optJSONObject("delta")?.optString("content", "")
                        if (!delta.isNullOrBlank()) {
                            sb.append(delta); onDelta(delta)
                        }
                    }
                }
            }
        }
        if (sb.isEmpty()) error("Stream returned no content")
        sb.toString()
    }

    suspend fun testConnection(p: AiProvider, rawKey: String? = null): AiTestResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val key = rawKey?.takeIf { it.isNotBlank() } ?: keyOf(p) ?: return@withContext AiTestResult(false, "No API key — add one first.", 0)
            val client = clientFor(p.timeoutSec)
            val req = when (p.type) {
                "gemini" -> Request.Builder().url(p.baseUrl.trimEnd('/') + "?key=" + key).get().build()
                else -> Request.Builder().url(p.baseUrl.trimEnd('/') + "/models")
                    .header("Authorization", "Bearer $key").get().build()
            }
            client.newCall(req).execute().use { resp ->
                val ms = System.currentTimeMillis() - start
                if (resp.isSuccessful) AiTestResult(true, "Connected (HTTP ${resp.code}) in ${ms}ms", ms)
                else AiTestResult(false, "HTTP ${resp.code}: ${resp.body?.string()?.take(160)}", ms)
            }
        } catch (e: Exception) {
            AiTestResult(false, e.message ?: "Connection failed", System.currentTimeMillis() - start)
        }
    }

    suspend fun fetchModels(p: AiProvider): List<String> = withContext(Dispatchers.IO) {
        val key = keyOf(p) ?: return@withContext emptyList()
        val client = clientFor(p.timeoutSec)
        val req = when (p.type) {
            "gemini" -> Request.Builder().url(p.baseUrl.trimEnd('/') + "/models?key=" + key).get().build()
            else -> Request.Builder().url(p.baseUrl.trimEnd('/') + "/models").header("Authorization", "Bearer $key").get().build()
        }
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val body = JSONObject(resp.body!!.string())
            val arr = body.optJSONArray("data") ?: body.optJSONArray("models") ?: return@use emptyList()
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                o.optString("id", o.optString("name", ""))
            }.filter { it.isNotBlank() }
        }
    }
}
