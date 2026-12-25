package com.eouser.bloxium

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SessionLaunch(
    val id: String,
    val version: String,
    val launchedAt: Long
)

class ExtraStore(context: Context) {
    private val prefs = context.getSharedPreferences("bloxium_extras", Context.MODE_PRIVATE)

    fun activityTrackingEnabled(): Boolean = prefs.getBoolean("activity_tracking", false)
    fun setActivityTrackingEnabled(value: Boolean) {
        prefs.edit().putBoolean("activity_tracking", value).apply()
    }

    fun recordLaunch(version: String) {
        if (!activityTrackingEnabled()) return
        val entries = sessions().toMutableList()
        entries.add(0, SessionLaunch(UUID.randomUUID().toString(), version, System.currentTimeMillis()))
        prefs.edit().putString("sessions", encodeSessions(entries.take(50))).apply()
    }

    fun sessions(): List<SessionLaunch> = runCatching {
        val array = JSONArray(prefs.getString("sessions", "[]"))
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(SessionLaunch(
                    item.optString("id", UUID.randomUUID().toString()),
                    item.optString("version", "unknown"),
                    item.optLong("launchedAt", 0L)
                ))
            }
        }
    }.getOrDefault(emptyList())

    fun clearSessions() {
        prefs.edit().putString("sessions", "[]").apply()
    }

    fun observeRobloxVersion(version: String) {
        if (version.isBlank() || version == "-") return
        val previous = prefs.getString("last_roblox_version", null)
        if (previous == version) return

        val history = versionHistory().toMutableList()
        history.add(0, version)
        prefs.edit()
            .putString("last_roblox_version", version)
            .putString("version_history", JSONArray(history.distinct().take(20)).toString())
            .apply()
    }

    fun versionHistory(): List<String> = runCatching {
        val array = JSONArray(prefs.getString("version_history", "[]"))
        buildList { for (i in 0 until array.length()) add(array.optString(i)) }
    }.getOrDefault(emptyList())

    fun backgroundUri(): String? = prefs.getString("background_uri", null)
    fun setBackgroundUri(uri: String?) {
        prefs.edit().putString("background_uri", uri).apply()
    }

    fun customFontPath(): String? = prefs.getString("font_path", null)
    fun customFontName(): String = prefs.getString("font_name", null) ?: "Padrão"
    fun setCustomFont(path: String?, name: String?) {
        prefs.edit().putString("font_path", path).putString("font_name", name).apply()
    }

    fun customAccent(): String = prefs.getString("custom_accent", "#9B6DFF") ?: "#9B6DFF"
    fun setCustomAccent(hex: String) {
        prefs.edit().putString("custom_accent", hex).apply()
    }

    fun removeCustomFont() {
        val path = customFontPath()
        if (!path.isNullOrBlank()) runCatching { java.io.File(path).delete() }
        setCustomFont(null, null)
    }

    companion object {
        private fun encodeSessions(entries: List<SessionLaunch>): String {
            val array = JSONArray()
            entries.forEach { entry ->
                array.put(JSONObject()
                    .put("id", entry.id)
                    .put("version", entry.version)
                    .put("launchedAt", entry.launchedAt))
            }
            return array.toString()
        }

        fun formatDate(timestamp: Long): String {
            return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }
}
