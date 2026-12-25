package com.eouser.bloxium

import android.os.Process
import java.io.File
import java.io.FileOutputStream
import org.json.JSONObject

class BloxiumShizukuUserService : IBloxiumShizukuService.Stub() {
    private val target = File("/data/local/tmp/ClientAppSettings.json")
    private val backup = File("/data/local/tmp/ClientAppSettings.json.bloxium-backup")

    override fun uid(): Int = Process.myUid()

    override fun probe(): String {
        checkShellIdentity()
        val directory = target.parentFile ?: error("Diretório de destino inválido.")
        require(directory.exists() && directory.isDirectory) { "O diretório /data/local/tmp não está disponível." }
        val probeFile = File(directory, ".bloxium_probe_" + Process.myPid())
        return try {
            FileOutputStream(probeFile).use { stream ->
                stream.write("Bloxium Shizuku OK".toByteArray(Charsets.UTF_8))
                stream.fd.sync()
            }
            require(probeFile.setReadable(true, false)) { "O teste foi gravado, mas não pôde ser marcado como legível." }
            "UID ${Process.myUid()} · gravação em /data/local/tmp: OK"
        } finally {
            probeFile.delete()
        }
    }

    override fun writeFastFlags(jsonText: String): String {
        checkShellIdentity()
        require(jsonText.toByteArray(Charsets.UTF_8).size <= 512 * 1024) { "JSON maior que 512 KB." }
        val parsed = JSONObject(jsonText)
        val normalized = parsed.toString(2)
        val directory = target.parentFile ?: error("Diretório de destino inválido.")
        require(directory.exists() && directory.isDirectory) { "O diretório /data/local/tmp não está disponível." }

        if (target.exists() && !backup.exists()) {
            target.copyTo(backup, overwrite = false)
            backup.setReadable(true, false)
        }

        val temporary = File(directory, target.name + ".bloxium-new")
        if (temporary.exists()) temporary.delete()
        FileOutputStream(temporary).use { stream ->
            stream.write(normalized.toByteArray(Charsets.UTF_8))
            stream.fd.sync()
        }
        require(temporary.setReadable(true, false)) { "Não foi possível tornar o JSON legível para o cliente." }

        if (target.exists()) require(target.delete()) { "Não foi possível substituir o arquivo anterior." }
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            temporary.delete()
        }
        require(target.setReadable(true, false)) { "Não foi possível ajustar a leitura do arquivo final." }

        val readBack = JSONObject(target.readText(Charsets.UTF_8))
        require(readBack.toString() == parsed.toString()) { "A conferência após a gravação não corresponde ao JSON enviado." }
        return "JSON gravado e relido com sucesso: ${target.length()} bytes em ${target.absolutePath}"
    }

    override fun restoreBackup(): String {
        checkShellIdentity()
        require(backup.exists() && backup.isFile) { "Ainda não existe backup anterior para restaurar." }
        val directory = target.parentFile ?: error("Diretório de destino inválido.")
        val temporary = File(directory, target.name + ".bloxium-restore")
        if (temporary.exists()) temporary.delete()
        backup.copyTo(temporary, overwrite = true)
        require(temporary.setReadable(true, false)) { "Não foi possível preparar a cópia de restauração." }
        if (target.exists()) target.delete()
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            temporary.delete()
        }
        require(target.setReadable(true, false)) { "Não foi possível ajustar as permissões do arquivo restaurado." }
        JSONObject(target.readText(Charsets.UTF_8))
        return "Backup restaurado e validado: ${target.absolutePath}"
    }

    override fun forceStopRoblox(): String {
        checkShellIdentity()
        val process = ProcessBuilder("sh", "-c", "am force-stop com.roblox.client")
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val code = process.waitFor()
        require(code == 0) { "Não foi possível encerrar o Roblox: $output" }
        return "Roblox encerrado para recarregar as configurações."
    }

    override fun destroy() {
        System.exit(0)
    }

    private fun checkShellIdentity() {
        val uid = Process.myUid()
        require(uid == 0 || uid == 2000) { "Identidade Shizuku inesperada: UID $uid." }
    }
}
