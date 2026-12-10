package com.techkadak.app.data.calx

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

private val Context.calxDataStore by preferencesDataStore(name = "calx_prefs")

data class CalxHistoryEntry(
    val id: Long = System.currentTimeMillis(),
    val expression: String = "",
    val result: String = "",
    val mode: String = "basic", // basic | scientific | programmer
    val favourite: Boolean = false,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class CalxThemePrefs(
    val useDark: Boolean = false,
    val accentHex: Long = 0xFFE98BB0,
    val backgroundHex: Long = 0xFFFAF7EF
)

data class VaultMeta(
    val id: String = "",
    val name: String = "",
    val type: String = "image", // image | video | note
    val sizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val album: String = "default"
)

object CalxPrefs {
    private object Keys {
        val HISTORY = stringPreferencesKey("calx_history")
        val THEME_DARK = booleanPreferencesKey("calx_theme_dark")
        val THEME_ACCENT = longPreferencesKey("calx_theme_accent")
        val THEME_BG = longPreferencesKey("calx_theme_bg")
        val PIN_HASH = stringPreferencesKey("calx_pin_hash")
        val PIN_SALT = stringPreferencesKey("calx_pin_salt")
        val VAULT_READY = booleanPreferencesKey("calx_vault_ready")
        val VAULT_META = stringPreferencesKey("calx_vault_meta")
        val NOTES = stringPreferencesKey("calx_notes")
        val VAULT_AUTOLOCK_SEC = longPreferencesKey("calx_vault_autolock_sec")
    }

    fun hashPin(pin: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val input = "$pin::$salt"
        return md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    fun newSalt(): String = (0 until 16).map { ('a'..'z').random() }.joinToString("")

    private fun historyFromJson(raw: String): List<CalxHistoryEntry> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            CalxHistoryEntry(
                id = o.optLong("id", System.currentTimeMillis()),
                expression = o.optString("expression"),
                result = o.optString("result"),
                mode = o.optString("mode", "basic"),
                favourite = o.optBoolean("favourite"),
                note = o.optString("note"),
                timestamp = o.optLong("timestamp")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun historyToJson(entries: List<CalxHistoryEntry>): String {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(JSONObject().put("id", e.id).put("expression", e.expression).put("result", e.result)
                .put("mode", e.mode).put("favourite", e.favourite).put("note", e.note).put("timestamp", e.timestamp))
        }
        return arr.toString()
    }

    private fun vaultFromJson(raw: String): List<VaultMeta> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            VaultMeta(
                id = o.optString("id"),
                name = o.optString("name"),
                type = o.optString("type", "image"),
                sizeBytes = o.optLong("sizeBytes"),
                createdAt = o.optLong("createdAt"),
                album = o.optString("album", "default")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun vaultToJson(list: List<VaultMeta>): String {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().put("id", m.id).put("name", m.name).put("type", m.type)
                .put("sizeBytes", m.sizeBytes).put("createdAt", m.createdAt).put("album", m.album))
        }
        return arr.toString()
    }

    fun history(context: Context): Flow<List<CalxHistoryEntry>> = context.calxDataStore.data.map { p ->
        historyFromJson(p[Keys.HISTORY] ?: "[]")
    }

    suspend fun saveHistory(context: Context, entries: List<CalxHistoryEntry>) {
        context.calxDataStore.edit { it[Keys.HISTORY] = historyToJson(entries) }
    }

    fun theme(context: Context): Flow<CalxThemePrefs> = context.calxDataStore.data.map { p ->
        CalxThemePrefs(
            useDark = p[Keys.THEME_DARK] ?: false,
            accentHex = p[Keys.THEME_ACCENT] ?: 0xFFE98BB0,
            backgroundHex = p[Keys.THEME_BG] ?: 0xFFFAF7EF
        )
    }

    suspend fun saveTheme(context: Context, t: CalxThemePrefs) {
        context.calxDataStore.edit { p ->
            p[Keys.THEME_DARK] = t.useDark
            p[Keys.THEME_ACCENT] = t.accentHex
            p[Keys.THEME_BG] = t.backgroundHex
        }
    }

    fun pinConfigured(context: Context): Flow<Boolean> = context.calxDataStore.data.map { p ->
        !(p[Keys.PIN_HASH].isNullOrBlank())
    }

    fun vaultReady(context: Context): Flow<Boolean> = context.calxDataStore.data.map { it[Keys.VAULT_READY] ?: false }

    suspend fun configurePin(context: Context, pin: String) {
        val salt = newSalt()
        context.calxDataStore.edit { p ->
            p[Keys.PIN_SALT] = salt
            p[Keys.PIN_HASH] = hashPin(pin, salt)
            p[Keys.VAULT_READY] = true
        }
    }

    suspend fun verifyPin(context: Context, pin: String): Boolean {
        val data = context.calxDataStore.data
        val salt = data.first()[Keys.PIN_SALT] ?: return false
        val hash = data.first()[Keys.PIN_HASH] ?: return false
        return hashPin(pin, salt) == hash
    }

    fun vaultMeta(context: Context): Flow<List<VaultMeta>> = context.calxDataStore.data.map { p ->
        vaultFromJson(p[Keys.VAULT_META] ?: "[]")
    }

    fun notes(context: Context): Flow<String> = context.calxDataStore.data.map { it[Keys.NOTES] ?: "" }

    suspend fun saveNotes(context: Context, text: String) {
        context.calxDataStore.edit { it[Keys.NOTES] = text }
    }

    suspend fun saveVaultMeta(context: Context, list: List<VaultMeta>) {
        context.calxDataStore.edit { it[Keys.VAULT_META] = vaultToJson(list) }
    }

    fun autolockSec(context: Context): Flow<Long> = context.calxDataStore.data.map { it[Keys.VAULT_AUTOLOCK_SEC] ?: 60L }

    suspend fun setAutolockSec(context: Context, sec: Long) {
        context.calxDataStore.edit { it[Keys.VAULT_AUTOLOCK_SEC] = sec }
    }
}
