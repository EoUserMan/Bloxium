package com.eouser.bloxium

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import rikka.shizuku.Shizuku

data class ShizukuUiState(
    val binderAlive: Boolean = false,
    val permissionGranted: Boolean = false,
    val connected: Boolean = false,
    val uid: Int = -1,
    val message: String = "O Bloxium usa Shizuku para executar operações autorizadas pelo usuário."
)

class BloxiumShizukuController(private val context: Context) {
    var state by mutableStateOf(ShizukuUiState())
        private set

    private var remote: IBloxiumShizukuService? = null
    private var binding = false
    private val mainHandler = Handler(Looper.getMainLooper())

    private val serviceArgs = Shizuku.UserServiceArgs(
        ComponentName(context, BloxiumShizukuUserService::class.java)
    )
        .daemon(false)
        .processNameSuffix("bloxium")
        .debuggable(BuildConfig.DEBUG)
        .version(BuildConfig.VERSION_CODE)

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener { refresh() }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        remote = null
        binding = false
        state = ShizukuUiState(message = "O serviço Shizuku foi desconectado.")
    }
    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, result ->
        if (result == PackageManager.PERMISSION_GRANTED) {
            state = state.copy(permissionGranted = true, message = "Permissão concedida. Conectando o serviço…")
            bindUserService()
        } else {
            state = state.copy(permissionGranted = false, message = "O acesso do Bloxium foi negado no Shizuku.")
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val connected = binder?.let { IBloxiumShizukuService.Stub.asInterface(it) }
            remote = connected
            binding = false
            val uid = runCatching { connected?.uid() ?: -1 }.getOrDefault(-1)
            state = state.copy(
                binderAlive = true,
                permissionGranted = true,
                connected = connected != null,
                uid = uid,
                message = if (connected != null) "Canal Shizuku pronto. Identidade confirmada." else "O serviço respondeu sem uma interface válida."
            )
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            remote = null
            binding = false
            state = state.copy(connected = false, uid = -1, message = "Conexão com o serviço encerrada.")
        }
    }

    fun start() {
        runCatching { Shizuku.addBinderReceivedListenerSticky(binderReceivedListener) }
        runCatching { Shizuku.addBinderDeadListener(binderDeadListener) }
        runCatching { Shizuku.addRequestPermissionResultListener(permissionListener) }
        refresh()
    }

    fun refresh() {
        val alive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val granted = alive && runCatching {
            !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)

        if (!alive) {
            state = ShizukuUiState(message = "Inicie o serviço no aplicativo Shizuku e volte ao Bloxium.")
        } else {
            state = state.copy(
                binderAlive = true,
                permissionGranted = granted,
                message = when {
                    !granted -> "O serviço está ativo. Autorize o Bloxium para continuar."
                    remote == null -> "Permissão concedida. Preparando o serviço seguro do Bloxium…"
                    else -> "Conectado ao Shizuku."
                }
            )
            if (granted && remote == null && !binding) bindUserService()
        }
    }

    fun connect() {
        val alive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (!alive) {
            state = state.copy(binderAlive = false, message = "Abra o Shizuku, toque em Iniciar e depois volte ao Bloxium.")
            return
        }
        val granted = runCatching {
            !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        if (granted) {
            state = state.copy(binderAlive = true, permissionGranted = true, message = "Permissão já concedida. Conectando…")
            bindUserService()
        } else {
            runCatching { Shizuku.requestPermission(7301) }
                .onSuccess { state = state.copy(binderAlive = true, message = "Confirme a permissão do Bloxium no diálogo do Shizuku.") }
                .onFailure { state = state.copy(message = "Não foi possível pedir a permissão: " + (it.message ?: "erro")) }
        }
    }

    private fun bindUserService() {
        if (binding || remote != null) return
        binding = true
        runCatching { Shizuku.bindUserService(serviceArgs, serviceConnection) }
            .onFailure {
                binding = false
                state = state.copy(connected = false, message = "Falha ao iniciar o serviço Shizuku: " + (it.message ?: "erro"))
            }
    }

    fun testAccess(callback: (Result<String>) -> Unit) {
        runRemote(callback) { service -> service.probe() }
    }

    fun apply(json: String, callback: (Result<String>) -> Unit) {
        runRemote(callback) { service ->
            val probe = service.probe()
            val written = service.writeFastFlags(json)
            val stopped = service.forceStopRoblox()
            "$probe\n$written\n$stopped"
        }
    }

    fun restore(callback: (Result<String>) -> Unit) {
        runRemote(callback) { service ->
            val restored = service.restoreBackup()
            val stopped = service.forceStopRoblox()
            "$restored\n$stopped"
        }
    }

    private fun runRemote(callback: (Result<String>) -> Unit, action: (IBloxiumShizukuService) -> String) {
        val service = remote
        if (service == null) {
            callback(Result.failure(IllegalStateException("Conecte o Shizuku antes de continuar.")))
            return
        }
        state = state.copy(message = "Executando operação autorizada…")
        Thread {
            val result = runCatching { action(service) }
            mainHandler.post {
                state = state.copy(
                    connected = remote != null,
                    message = result.fold({ "Última operação concluída. Confira os detalhes abaixo." }, { "Falha na operação: " + (it.message ?: "erro") })
                )
                callback(result)
            }
        }.start()
    }

    fun close() {
        runCatching { Shizuku.removeBinderReceivedListener(binderReceivedListener) }
        runCatching { Shizuku.removeBinderDeadListener(binderDeadListener) }
        runCatching { Shizuku.removeRequestPermissionResultListener(permissionListener) }
        if (binding || remote != null) {
            runCatching { Shizuku.unbindUserService(serviceArgs, serviceConnection, true) }
        }
        remote = null
        binding = false
    }
}

internal fun buildFastFlagJson(flags: List<FlagEntry>): String {
    val json = org.json.JSONObject()
    flags.forEach { flag ->
        val validation = FlagValidator.validate(flag.name, flag.value)
        require(validation.valid) { flag.name + ": " + validation.message }
        val value: Any = when {
            flag.name.startsWith("DFFlag") || flag.name.startsWith("FFlag") ->
                flag.value.lowercase().toBooleanStrict()
            flag.name.startsWith("DFInt") || flag.name.startsWith("FInt") ->
                flag.value.toLong()
            flag.name.startsWith("DFFloat") || flag.name.startsWith("FFloat") ->
                flag.value.toDouble()
            else -> flag.value
        }
        json.put(flag.name, value)
    }
    return json.toString(2)
}
