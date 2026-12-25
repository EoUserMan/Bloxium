package com.eouser.bloxium

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class FlagEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val value: String,
    val enabled: Boolean = true
)

data class UserProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val flags: List<FlagEntry>,
    val createdAt: Long = System.currentTimeMillis()
)

data class FlagValidation(val code: String, val message: String) {
    val valid: Boolean get() = code == "VALID_UNKNOWN" || code == "VALID_KNOWN"
}

data class BackupData(
    val flags: List<FlagEntry>,
    val profiles: List<UserProfile>,
    val theme: Int,
    val animations: Boolean
)

object FlagValidator {
    fun validate(name: String, value: String): FlagValidation {
        val nativeCode = runCatching {
            if (NativeBridge.available) NativeBridge.validateFlag(name, value) else null
        }.getOrNull()

        val code = nativeCode ?: validateInKotlin(name, value)
        return when (code) {
            "INVALID_NAME" -> FlagValidation(code, "Nome inválido. Confira o prefixo e use apenas letras, números e _.")
            "INVALID_VALUE" -> FlagValidation(code, "Valor incompatível com o tipo indicado pelo prefixo.")
            "VALID_UNKNOWN" -> FlagValidation(code, "Formato válido; suporte desta flag não confirmado.")
            "VALID_KNOWN" -> FlagValidation(code, "Flag reconhecida pelo catálogo de compatibilidade.")
            else -> FlagValidation("INVALID_NAME", "Não foi possível validar esta configuração.")
        }
    }

    private fun validateInKotlin(name: String, value: String): String {
        if (name.length !in 6..128 ||
            !Regex("^(DFFlag|FFlag|DFInt|FInt|DFFloat|FFloat|DFString|FString|DFLog|FLog)[A-Za-z0-9_]+$").matches(name)
        ) return "INVALID_NAME"

        val valid = when {
            name.startsWith("DFFlag") || name.startsWith("FFlag") ->
                value.equals("true", true) || value.equals("false", true)
            name.startsWith("DFInt") || name.startsWith("FInt") ->
                value.toLongOrNull() != null
            name.startsWith("DFFloat") || name.startsWith("FFloat") ->
                value.toDoubleOrNull()?.isFinite() == true
            name.startsWith("DFString") || name.startsWith("FString") ||
                name.startsWith("DFLog") || name.startsWith("FLog") ->
                value.length <= 4096 && !value.contains('\u0000')
            else -> false
        }
        return if (valid) "VALID_UNKNOWN" else "INVALID_VALUE"
    }
}

object NativeBridge {
    val available: Boolean = try {
        System.loadLibrary("bloxium_core")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    } catch (_: Exception) {
        false
    }

    external fun validateFlag(name: String, value: String): String
}

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("bloxium_local", Context.MODE_PRIVATE)

    fun loadFlags(): List<FlagEntry> = runCatching {
        decodeFlags(prefs.getString("flags", null) ?: return emptyList())
    }.getOrDefault(emptyList())

    fun saveFlags(flags: List<FlagEntry>) {
        prefs.edit().putString("flags", encodeFlags(flags)).apply()
    }

    fun loadProfiles(): List<UserProfile> = runCatching {
        val array = JSONArray(prefs.getString("profiles", "[]"))
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(UserProfile(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    name = obj.optString("name", "Perfil"),
                    flags = decodeFlags(obj.optJSONArray("flags")?.toString() ?: "[]"),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                ))
            }
        }
    }.getOrDefault(emptyList())

    fun saveProfiles(profiles: List<UserProfile>) {
        val array = JSONArray()
        profiles.forEach { profile ->
            array.put(JSONObject()
                .put("id", profile.id)
                .put("name", profile.name)
                .put("createdAt", profile.createdAt)
                .put("flags", JSONArray(encodeFlags(profile.flags).let { JSONObject(it).getJSONArray("flags").toString() }))
            )
        }
        prefs.edit().putString("profiles", array.toString()).apply()
    }

    fun theme(): Int = prefs.getInt("theme", 0).coerceIn(0, 3)
    fun saveTheme(theme: Int) { prefs.edit().putInt("theme", theme.coerceIn(0, 3)).apply() }
    fun animations(): Boolean = prefs.getBoolean("animations", true)
    fun saveAnimations(enabled: Boolean) { prefs.edit().putBoolean("animations", enabled).apply() }

    fun appendLog(message: String) {
        val logs = loadLogs().toMutableList()
        val time = SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date())
        logs.add(0, "$time  $message")
        prefs.edit().putString("logs", JSONArray(logs.take(100)).toString()).apply()
    }

    fun loadLogs(): List<String> = runCatching {
        val array = JSONArray(prefs.getString("logs", "[]"))
        buildList { for (i in 0 until array.length()) add(array.optString(i)) }
    }.getOrDefault(emptyList())

    fun clearLogs() { prefs.edit().putString("logs", "[]").apply() }

    fun exportFlags(flags: List<FlagEntry>): String = encodeFlags(flags)

    fun importFlags(json: String): List<FlagEntry> = decodeFlags(json)

    fun exportBackup(flags: List<FlagEntry>, profiles: List<UserProfile>): String {
        return JSONObject()
            .put("format", "bloxium-backup")
            .put("version", 1)
            .put("theme", theme())
            .put("animations", animations())
            .put("flags", JSONObject(encodeFlags(flags)).getJSONArray("flags"))
            .put("profiles", JSONArray().apply {
                profiles.forEach { profile ->
                    put(JSONObject()
                        .put("id", profile.id)
                        .put("name", profile.name)
                        .put("createdAt", profile.createdAt)
                        .put("flags", JSONObject(encodeFlags(profile.flags)).getJSONArray("flags")))
                }
            })
            .toString(2)
    }

    fun importBackup(json: String): BackupData {
        val root = JSONObject(json)
        require(root.optString("format") == "bloxium-backup") { "Este arquivo não é um backup Bloxium." }
        val flags = decodeFlags(JSONObject().put("flags", root.optJSONArray("flags") ?: JSONArray()).toString())
        val profiles = JSONArray(root.optJSONArray("profiles")?.toString() ?: "[]")
        val decodedProfiles = buildList {
            for (i in 0 until profiles.length()) {
                val obj = profiles.getJSONObject(i)
                add(UserProfile(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    name = obj.optString("name", "Perfil importado"),
                    flags = decodeFlags(JSONObject().put("flags", obj.optJSONArray("flags") ?: JSONArray()).toString()),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                ))
            }
        }
        return BackupData(flags, decodedProfiles, root.optInt("theme", 0).coerceIn(0, 3), root.optBoolean("animations", true))
    }

    companion object {
        fun encodeFlags(flags: List<FlagEntry>): String {
            val array = JSONArray()
            flags.forEach { flag ->
                array.put(JSONObject()
                    .put("id", flag.id)
                    .put("name", flag.name)
                    .put("value", flag.value)
                    .put("enabled", flag.enabled))
            }
            return JSONObject().put("version", 1).put("flags", array).toString(2)
        }

        fun decodeFlags(json: String): List<FlagEntry> {
            val trimmed = json.trim()
            val array = if (trimmed.startsWith("[")) JSONArray(trimmed)
                else JSONObject(trimmed).optJSONArray("flags") ?: JSONArray()
            return buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(FlagEntry(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        name = obj.optString("name", ""),
                        value = obj.optString("value", ""),
                        enabled = obj.optBoolean("enabled", true)
                    ))
                }
            }
        }
    }
}
