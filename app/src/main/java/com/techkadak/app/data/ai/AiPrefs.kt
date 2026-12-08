package com.techkadak.app.data.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.aiDataStore by preferencesDataStore(name = "tk_ai")

data class AiProvider(
    val id: String = "",
    val name: String = "",
    val type: String = "openai", // openai | gemini | openrouter
    val baseUrl: String = "",
    val apiKeyEnc: String = "",
    val model: String = "",
    val temperature: Double = 0.7,
    val maxTokens: Int = 1024,
    val timeoutSec: Int = 60,
    val enabled: Boolean = true
)

data class AiMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: String = "user", // user | assistant | system
    val content: String = "",
    val ts: Long = System.currentTimeMillis()
)

data class AiConversation(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "New chat",
    val model: String = "",
    val providerId: String = "",
    val messages: List<AiMessage> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object AiKeystore {
    private const val ALIAS = "tk_ai_vault"
    private const val TX = "AES/GCM/NoPadding"
    private const val IV = 12

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        g.init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).build())
        return g.generateKey()
    }

    fun encrypt(plain: String): String? = try {
        val c = Cipher.getInstance(TX); c.init(Cipher.ENCRYPT_MODE, key())
        val ct = c.doFinal(plain.toByteArray(Charsets.UTF_8))
        android.util.Base64.encodeToString(c.iv + ct, android.util.Base64.NO_WRAP)
    } catch (_: Exception) { null }

    fun decrypt(enc: String): String? = try {
        val raw = android.util.Base64.decode(enc, android.util.Base64.NO_WRAP)
        val c = Cipher.getInstance(TX)
        c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, raw.copyOfRange(0, IV)))
        String(c.doFinal(raw.copyOfRange(IV, raw.size)), Charsets.UTF_8)
    } catch (_: Exception) { null }
}

object AiPrefs {
    private object K {
        val PROVIDERS = stringPreferencesKey("providers")
        val DEFAULT_PROVIDER = stringPreferencesKey("default_provider")
        val CONVOS = stringPreferencesKey("convos")
        val ACTIVE_CONVO = stringPreferencesKey("active_convo")
        val VOICE_RATE = intPreferencesKey("voice_rate")
        val VOICE_PITCH = intPreferencesKey("voice_pitch")
        val VOICE_LANG = stringPreferencesKey("voice_lang")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val WAKE_ENABLED = booleanPreferencesKey("wake_enabled")
        val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
        val ACTIVE_AGENTS = stringPreferencesKey("active_agents")
    }

    private fun providersFromJson(raw: String): List<AiProvider> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            AiProvider(
                id = o.optString("id"), name = o.optString("name"), type = o.optString("type", "openai"),
                baseUrl = o.optString("baseUrl"), apiKeyEnc = o.optString("apiKeyEnc"),
                model = o.optString("model"), temperature = o.optDouble("temperature", 0.7),
                maxTokens = o.optInt("maxTokens", 1024), timeoutSec = o.optInt("timeoutSec", 60),
                enabled = o.optBoolean("enabled", true)
            )
        }
    } catch (_: Exception) { emptyList() }

    private fun providersToJson(list: List<AiProvider>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().put("id", p.id).put("name", p.name).put("type", p.type)
                .put("baseUrl", p.baseUrl).put("apiKeyEnc", p.apiKeyEnc).put("model", p.model)
                .put("temperature", p.temperature).put("maxTokens", p.maxTokens)
                .put("timeoutSec", p.timeoutSec).put("enabled", p.enabled))
        }
        return arr.toString()
    }

    private fun convosFromJson(raw: String): List<AiConversation> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val msgs = JSONArray(o.optString("messages", "[]"))
            val list = (0 until msgs.length()).map { j ->
                val m = msgs.getJSONObject(j)
                AiMessage(id = m.optString("id"), role = m.optString("role", "user"), content = m.optString("content"), ts = m.optLong("ts"))
            }
            AiConversation(
                id = o.optString("id"), title = o.optString("title", "New chat"),
                model = o.optString("model"), providerId = o.optString("providerId"),
                messages = list, createdAt = o.optLong("createdAt"), updatedAt = o.optLong("updatedAt")
            )
        }
    } catch (_: Exception) { emptyList() }

    private fun convosToJson(list: List<AiConversation>): String {
        val arr = JSONArray()
        list.forEach { c ->
            val msgs = JSONArray()
            c.messages.forEach { m ->
                msgs.put(JSONObject().put("id", m.id).put("role", m.role).put("content", m.content).put("ts", m.ts))
            }
            arr.put(JSONObject().put("id", c.id).put("title", c.title).put("model", c.model)
                .put("providerId", c.providerId).put("messages", msgs.toString())
                .put("createdAt", c.createdAt).put("updatedAt", c.updatedAt))
        }
        return arr.toString()
    }

    fun providers(context: Context): Flow<List<AiProvider>> = context.aiDataStore.data.map { providersFromJson(it[K.PROVIDERS] ?: "[]") }
    suspend fun saveProviders(context: Context, list: List<AiProvider>) {
        context.aiDataStore.edit { it[K.PROVIDERS] = providersToJson(list) }
    }

    fun defaultProviderId(context: Context): Flow<String> = context.aiDataStore.data.map { it[K.DEFAULT_PROVIDER] ?: "" }
    suspend fun setDefaultProvider(context: Context, id: String) { context.aiDataStore.edit { it[K.DEFAULT_PROVIDER] = id } }

    fun conversations(context: Context): Flow<List<AiConversation>> = context.aiDataStore.data.map { convosFromJson(it[K.CONVOS] ?: "[]") }
    suspend fun saveConversations(context: Context, list: List<AiConversation>) {
        context.aiDataStore.edit { it[K.CONVOS] = convosToJson(list) }
    }

    fun activeConversationId(context: Context): Flow<String> = context.aiDataStore.data.map { it[K.ACTIVE_CONVO] ?: "" }
    suspend fun setActiveConversation(context: Context, id: String) { context.aiDataStore.edit { it[K.ACTIVE_CONVO] = id } }

    fun voiceRate(context: Context): Flow<Int> = context.aiDataStore.data.map { it[K.VOICE_RATE] ?: 100 }
    fun voicePitch(context: Context): Flow<Int> = context.aiDataStore.data.map { it[K.VOICE_PITCH] ?: 100 }
    fun voiceLang(context: Context): Flow<String> = context.aiDataStore.data.map { it[K.VOICE_LANG] ?: "en-IN" }
    fun ttsEnabled(context: Context): Flow<Boolean> = context.aiDataStore.data.map { it[K.TTS_ENABLED] ?: true }
    fun wakeEnabled(context: Context): Flow<Boolean> = context.aiDataStore.data.map { it[K.WAKE_ENABLED] ?: false }
    fun memoryEnabled(context: Context): Flow<Boolean> = context.aiDataStore.data.map { it[K.MEMORY_ENABLED] ?: true }

    suspend fun saveVoicePrefs(context: Context, rate: Int, pitch: Int, lang: String, tts: Boolean) {
        context.aiDataStore.edit { p ->
            p[K.VOICE_RATE] = rate; p[K.VOICE_PITCH] = pitch; p[K.VOICE_LANG] = lang; p[K.TTS_ENABLED] = tts
        }
    }

    suspend fun setWakeEnabled(context: Context, on: Boolean) { context.aiDataStore.edit { it[K.WAKE_ENABLED] = on } }
    suspend fun setMemoryEnabled(context: Context, on: Boolean) { context.aiDataStore.edit { it[K.MEMORY_ENABLED] = on } }

    val agentIds = listOf(
        "main" to "Main Assistant",
        "coding" to "Coding Agent",
        "review" to "Code Reviewer",
        "debug" to "Debugging Agent",
        "research" to "Research Agent",
        "automation" to "Automation Agent",
        "security" to "Security Agent",
        "testing" to "Testing Agent"
    )

    fun activeAgents(context: Context): Flow<Set<String>> = context.aiDataStore.data.map { p ->
        val raw = p[K.ACTIVE_AGENTS] ?: ""
        if (raw.isBlank()) agentIds.map { it.first }.toSet() else raw.split(",").filter { it.isNotBlank() }.toSet()
    }
    suspend fun setActiveAgents(context: Context, ids: Set<String>) {
        context.aiDataStore.edit { it[K.ACTIVE_AGENTS] = ids.joinToString(",") }
    }
    suspend fun clearAiData(context: Context) {
        context.aiDataStore.edit { p ->
            p.remove(K.CONVOS); p.remove(K.ACTIVE_CONVO); p.remove(K.PROVIDERS); p.remove(K.DEFAULT_PROVIDER)
        }
    }
}
