package com.eouser.bloxium

import android.content.Context
import android.content.Intent
import android.graphics.Typeface as AndroidTypeface
import android.net.Uri
import java.io.File
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.json.JSONObject
import java.util.UUID

private data class AppPalette(
    val background: Color,
    val panel: Color,
    val panelAlt: Color,
    val accent: Color,
    val accentSoft: Color
)

private val palettes = listOf(
    AppPalette(Color(0xFF100D16), Color(0xFF1B1723), Color(0xFF2A2040), Color(0xFF9B6DFF), Color(0xFFC7AEFF)),
    AppPalette(Color(0xFF101116), Color(0xFF1C1E26), Color(0xFF292C38), Color(0xFF8D9BFF), Color(0xFFC3CBFF)),
    AppPalette(Color(0xFF160F16), Color(0xFF241923), Color(0xFF35243A), Color(0xFFE18BD5), Color(0xFFFFC6F3)),
    AppPalette(Color(0xFF0D1516), Color(0xFF172326), Color(0xFF203438), Color(0xFF55C9B3), Color(0xFFA1F0E1))
)

private enum class Page(val label: String, val icon: ImageVector) {
    Home("Início", Icons.Filled.Home),
    Flags("FastFlags", Icons.Filled.Bolt),
    Roblox("Roblox", Icons.Filled.Tune),
    Profiles("Perfis", Icons.Filled.Folder),
    System("Sistema", Icons.Filled.Settings)
}

private data class RobloxInfo(
    val installed: Boolean,
    val version: String,
    val versionCode: String,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
    val installer: String,
    val detail: String
)

class MainActivity : ComponentActivity() {
    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemBars()
        setContent { BloxiumApp() }
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }
}

@Composable
private fun BloxiumApp() {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }
    val extras = remember { ExtraStore(context) }
    val shizuku = remember { BloxiumShizukuController(context.applicationContext) }
    DisposableEffect(shizuku) {
        shizuku.start()
        onDispose { shizuku.close() }
    }

    var currentPage by remember { mutableIntStateOf(0) }
    var flags by remember { mutableStateOf(store.loadFlags()) }
    var profiles by remember { mutableStateOf(store.loadProfiles()) }
    var themeIndex by remember { mutableIntStateOf(store.theme()) }
    var animations by remember { mutableStateOf(store.animations()) }
    var logs by remember { mutableStateOf(store.loadLogs()) }
    var sessions by remember { mutableStateOf(extras.sessions()) }
    var versionHistory by remember { mutableStateOf(extras.versionHistory()) }
    var trackingEnabled by remember { mutableStateOf(extras.activityTrackingEnabled()) }
    var customAccent by remember { mutableStateOf(extras.customAccent()) }
    var backgroundUri by remember { mutableStateOf(extras.backgroundUri()) }
    var customFontPath by remember { mutableStateOf(extras.customFontPath()) }
    var customFontName by remember { mutableStateOf(extras.customFontName()) }
    var showFlagEditor by remember { mutableStateOf(false) }
    var editingFlag by remember { mutableStateOf<FlagEntry?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showFlagCatalog by remember { mutableStateOf(false) }
    var exportPayload by remember { mutableStateOf("") }
    val palette = palettes[0]
    val activeFontFamily = remember(customFontPath) {
        if (!customFontPath.isNullOrBlank() && File(customFontPath).exists()) {
            runCatching { FontFamily(AndroidTypeface.createFromFile(customFontPath)) }.getOrDefault(FontFamily.Default)
        } else FontFamily.Default
    }

    fun record(message: String) {
        store.appendLog(message)
        logs = store.loadLogs()
    }

    fun persistFlags(updated: List<FlagEntry>, message: String) {
        flags = updated
        store.saveFlags(updated)
        record(message)
    }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val createDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(exportPayload.toByteArray(Charsets.UTF_8))
                } ?: error("Não foi possível abrir o arquivo.")
            }.onSuccess { toast("Arquivo exportado.") }
                .onFailure { toast("Falha ao exportar: " + (it.message ?: "erro")) }
        }
    }

    val importFlagsDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Não foi possível ler o arquivo.")
            }.mapCatching { LocalStore.decodeFlags(it) }
                .onSuccess { imported ->
                    persistFlags(imported, "Importadas " + imported.size + " FastFlags de arquivo JSON")
                    toast(imported.size.toString() + " configurações importadas.")
                }
                .onFailure { toast("JSON inválido: " + (it.message ?: "erro")) }
        }
    }

    val importBackupDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Não foi possível ler o arquivo.")
            }.mapCatching { raw -> raw to store.importBackup(raw) }
                .onSuccess { (raw, backup) ->
                    flags = backup.flags
                    profiles = backup.profiles
                    themeIndex = backup.theme
                    animations = backup.animations
                    store.saveFlags(flags)
                    store.saveProfiles(profiles)
                    store.saveTheme(themeIndex)
                    store.saveAnimations(animations)
                    val restoredAccent = JSONObject(raw).optString("customAccent", customAccent)
                    if (Regex("^#([0-9A-Fa-f]{6})$").matches(restoredAccent)) {
                        customAccent = restoredAccent
                        extras.setCustomAccent(restoredAccent)
                    }
                    record("Backup restaurado")
                    toast("Backup restaurado com sucesso.")
                }
                .onFailure { toast("Backup inválido: " + (it.message ?: "erro")) }
        }
    }

    val backgroundPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                extras.setBackgroundUri(uri.toString())
                backgroundUri = uri.toString()
                record("Imagem de fundo selecionada")
            }.onFailure { toast("Não foi possível salvar a imagem: " + (it.message ?: "erro")) }
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val target = File(context.filesDir, "bloxium-custom-font.ttf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Não foi possível ler a fonte.")
                require(target.length() in 1024L..(15L * 1024L * 1024L)) { "O arquivo de fonte precisa ter entre 1 KB e 15 MB." }
                AndroidTypeface.createFromFile(target)
                extras.setCustomFont(target.absolutePath, uri.lastPathSegment ?: "Fonte personalizada")
                customFontPath = target.absolutePath
                customFontName = uri.lastPathSegment ?: "Fonte personalizada"
                record("Fonte personalizada adicionada")
                toast("Fonte personalizada aplicada ao Bloxium.")
            }.onFailure { toast("Fonte inválida: " + (it.message ?: "erro")) }
        }
    }

    fun launchRoblox() {
        val info = detectRoblox(context)
        val intent = context.packageManager.getLaunchIntentForPackage("com.roblox.client")
        if (intent == null) {
            toast("Roblox não está instalado ou não pode ser aberto.")
            record("Tentativa de abrir Roblox: aplicativo não encontrado")
        } else {
            runCatching { context.startActivity(intent) }
                .onSuccess {
                    extras.observeRobloxVersion(info.version)
                    if (trackingEnabled) extras.recordLaunch(info.version)
                    sessions = extras.sessions()
                    versionHistory = extras.versionHistory()
                    record("Solicitada abertura do Roblox pelo Bloxium")
                }
                .onFailure { toast("Não foi possível abrir o Roblox.") }
        }
    }

    fun openShizuku() {
        val launch = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (launch != null) {
            runCatching { context.startActivity(launch) }.onFailure { toast("Não foi possível abrir o Shizuku.") }
        } else {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/download/"))) }
                .onFailure { toast("Não foi possível abrir o site do Shizuku.") }
        }
    }

    fun openRobloxStore() {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.roblox.client"))
        runCatching { context.startActivity(market) }.onFailure {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.roblox.client")))
            }.onFailure { toast("Não foi possível abrir a página da loja.") }
        }
    }

    fun openBloxiumReleases() {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/EoUserMan/Bloxium/releases")))
        }.onFailure { toast("Não foi possível abrir as versões do Bloxium.") }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
        primary = palette.accent,
        secondary = palette.accentSoft,
        background = palette.background,
        surface = palette.panel,
        onPrimary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    ),
        typography = bloxiumTypography(activeFontFamily)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
            Box(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxSize()) {
                AnimatedContent(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    targetState = currentPage,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                    },
                    label = "BloxiumPageTransition"
                ) { pageIndex ->
                    when (Page.entries[pageIndex]) {
                        Page.Home -> HomeScreen(
                            palette = palette,
                            flagCount = flags.size,
                            profileCount = profiles.size,
                            onNavigate = { currentPage = it },
                            onOpenStore = ::openRobloxStore,
                            onLaunchRoblox = ::launchRoblox,
                            backgroundUri = backgroundUri,
                            customFontName = customFontName,
                            onPickBackground = { backgroundPicker.launch(arrayOf("image/*")) },
                            onClearBackground = { extras.setBackgroundUri(null); backgroundUri = null; record("Imagem de fundo removida") },
                            onPickFont = { fontPicker.launch(arrayOf("font/ttf", "application/x-font-ttf", "application/octet-stream")) },
                            onClearFont = { extras.removeCustomFont(); customFontPath = null; customFontName = "Padrão"; record("Fonte personalizada removida"); toast("Fonte padrão restaurada.") }
                        )
                        Page.Flags -> FlagsScreen(
                            palette = palette,
                            flags = flags,
                            onAdd = { editingFlag = null; showFlagEditor = true },
                            onEdit = { editingFlag = it; showFlagEditor = true },
                            onDelete = { target ->
                                persistFlags(flags.filterNot { it.id == target.id }, "FastFlag removida: " + target.name)
                            },
                            onToggle = { target, enabled ->
                                persistFlags(flags.map { if (it.id == target.id) it.copy(enabled = enabled) else it }, "Estado local alterado: " + target.name)
                            },
                            onImport = { importFlagsDocument.launch(arrayOf("application/json", "text/json", "text/plain")) },
                            onExport = {
                                exportPayload = store.exportFlags(flags)
                                createDocument.launch("bloxium-fastflags.json")
                            },
                            onValidate = {
                                val results = flags.map { validateFlagSet(it, flags) }
                                val invalid = results.count { it.code == "INVALID_NAME" || it.code == "INVALID_VALUE" }
                                val conflicts = results.count { it.code == "CONFLICT" }
                                val unconfirmed = results.count { it.code == "VALID_UNKNOWN" }
                                toast("Inválidas: " + invalid + " · Conflitos: " + conflicts + " · Suporte não confirmado: " + unconfirmed)
                                record("Validação de formato executada em " + flags.size + " FastFlags; suporte do Roblox não confirmado")
                            },
                            onCatalog = { showFlagCatalog = true }
                        )
                        Page.Roblox -> RobloxSettingsScreen(
                            palette = palette,
                            flags = flags,
                            shizukuState = shizuku.state,
                            onOpenShizuku = ::openShizuku,
                            onConnectShizuku = { shizuku.connect() },
                            onRefreshShizuku = { shizuku.refresh() },
                            onTestShizuku = {
                                shizuku.testAccess { result ->
                                    result.onSuccess { message -> toast("Acesso Shizuku verificado."); record("Diagnóstico Shizuku concluído") }
                                    result.onFailure { error -> toast("Teste falhou: " + (error.message ?: "erro")); record("Diagnóstico Shizuku falhou") }
                                }
                            },
                            onApplyFastFlags = {
                                runCatching { buildFastFlagJson(flags.filter { it.enabled }) }
                                    .onSuccess { payload ->
                                        shizuku.apply(payload) { result ->
                                            result.onSuccess { message -> toast("Arquivo FastFlags gravado e conferido."); record("FastFlags gravadas e verificadas via Shizuku") }
                                            result.onFailure { error -> toast("Falha ao aplicar: " + (error.message ?: "erro")); record("Falha ao gravar FastFlags via Shizuku") }
                                        }
                                    }
                                    .onFailure { error -> toast("Configuração inválida: " + (error.message ?: "erro")) }
                            },
                            onRestoreFastFlags = {
                                shizuku.restore { result ->
                                    result.onSuccess { message -> toast("Backup restaurado."); record("Backup de FastFlags restaurado via Shizuku") }
                                    result.onFailure { error -> toast("Não foi possível restaurar: " + (error.message ?: "erro")); record("Falha ao restaurar backup de FastFlags") }
                                }
                            },
                            onLaunchRoblox = ::launchRoblox
                        )
                        Page.Profiles -> ProfilesScreen(
                            palette = palette,
                            profiles = profiles,
                            activeFlagCount = flags.size,
                            onCreate = { showProfileDialog = true },
                            onLoad = { profile ->
                                persistFlags(profile.flags, "Perfil carregado localmente: " + profile.name)
                                toast("Perfil carregado.")
                            },
                            onDelete = { profile ->
                                profiles = profiles.filterNot { it.id == profile.id }
                                store.saveProfiles(profiles)
                                record("Perfil removido: " + profile.name)
                            }
                        )
                        Page.System -> SystemScreen(
                            palette = palette,
                            logs = logs,
                            sessions = sessions,
                            versionHistory = versionHistory,
                            trackingEnabled = trackingEnabled,
                            onTrackingChanged = {
                                trackingEnabled = it
                                extras.setActivityTrackingEnabled(it)
                                record("Activity Tracking local " + if (it) "ativado" else "desativado")
                            },
                            onClearSessions = {
                                extras.clearSessions()
                                sessions = emptyList()
                                record("Histórico local de inicializações apagado")
                            },
                            onOpenRobloxStore = ::openRobloxStore,
                            onOpenBloxiumReleases = ::openBloxiumReleases,
                            onExportBackup = {
                                exportPayload = JSONObject(store.exportBackup(flags, profiles))
                                    .put("customAccent", extras.customAccent())
                                    .toString(2)
                                createDocument.launch("bloxium-backup.json")
                            },
                            onImportBackup = {
                                importBackupDocument.launch(arrayOf("application/json", "text/json", "text/plain"))
                            },
                            onClearLogs = {
                                store.clearLogs()
                                logs = emptyList()
                                toast("Logs do Bloxium apagados.")
                            },
                            onRefreshLogs = { logs = store.loadLogs() }
                        )
                    }
                }

                NavigationRail(containerColor = palette.panel, contentColor = palette.accentSoft) {
                    Page.entries.forEachIndexed { index, page ->
                        NavigationRailItem(
                            selected = currentPage == index,
                            onClick = { currentPage = index },
                            icon = { Icon(page.icon, contentDescription = page.label) },
                            label = { Text(page.label, fontSize = 9.sp, maxLines = 1) }
                        )
                    }
                }
                }
            }
        }
    }

    if (showFlagEditor) {
        FlagEditorDialog(
            palette = palette,
            existing = editingFlag,
            onDismiss = { showFlagEditor = false },
            onSave = { entry ->
                val duplicate = flags.any { it.name.equals(entry.name, true) && it.id != entry.id }
                if (duplicate) toast("Já existe uma configuração com esse nome.")
                else {
                    val updated = if (flags.any { it.id == entry.id }) flags.map { if (it.id == entry.id) entry else it } else flags + entry
                    persistFlags(updated, "FastFlag salva localmente: " + entry.name)
                    showFlagEditor = false
                }
            }
        )
    }

    if (showFlagCatalog) {
        FlagCatalogDialog(palette = palette, onDismiss = { showFlagCatalog = false })
    }

    if (showProfileDialog) {
        ProfileNameDialog(
            palette = palette,
            onDismiss = { showProfileDialog = false },
            onCreate = { name ->
                val profile = UserProfile(name = name, flags = flags.toList())
                profiles = profiles + profile
                store.saveProfiles(profiles)
                record("Perfil criado: " + name)
                showProfileDialog = false
                toast("Perfil criado.")
            }
        )
    }
}

@Composable
private fun PageHeader(palette: AppPalette, title: String, subtitle: String) {
    Column(Modifier.padding(bottom = 18.dp)) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, fontSize = 12.sp, color = Color(0xFFAAA2B7))
    }
}

@Composable
private fun HomeScreen(
    palette: AppPalette,
    flagCount: Int,
    profileCount: Int,
    onNavigate: (Int) -> Unit,
    onOpenStore: () -> Unit,
    onLaunchRoblox: () -> Unit
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val roblox = remember(refresh) { detectRoblox(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 25.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(palette.accent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Memory, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("BLOXIUM", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                    Text("ANDROID COMPANION", fontSize = 9.sp, color = palette.accentSoft, letterSpacing = 1.4.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("0.1.0", fontSize = 10.sp, color = Color(0xFFAAA2B7))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt), shape = RoundedCornerShape(23.dp)) {
                Column(Modifier.fillMaxWidth().padding(19.dp)) {
                    Text("ROBLOX, ORGANIZADO.", color = palette.accentSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Seu espaço para\\nconfigurações e perfis.", fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Organize seus perfis e consulte as opções de configuração disponíveis dentro do próprio Roblox.", color = Color(0xFFD3CCDC), fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (roblox.installed) Icons.Filled.CheckCircle else Icons.Filled.Warning, contentDescription = null, tint = if (roblox.installed) Color(0xFF65D6A0) else Color(0xFFFFC56D))
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (roblox.installed) "Roblox detectado" else "Roblox não detectado", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(roblox.detail, color = Color(0xFFAAA2B7), fontSize = 10.sp)
                        }
                        Icon(Icons.Filled.Refresh, contentDescription = "Atualizar", tint = palette.accentSoft,
                            modifier = Modifier.clickable { refresh++ }.padding(5.dp))
                    }
                    if (roblox.installed) {
                        Spacer(Modifier.height(10.dp))
                        InfoLine("Versão", roblox.version)
                        InfoLine("Código", roblox.versionCode)
                        InfoLine("Instalado", formatTimestamp(roblox.firstInstallTime))
                        InfoLine("Atualizado", formatTimestamp(roblox.lastUpdateTime))
                        InfoLine("Origem", roblox.installer)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onLaunchRoblox, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir Roblox")
                        }
                        OutlinedButton(onClick = onOpenStore, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver página oficial e atualizações")
                        }
                    } else {
                        Spacer(Modifier.height(7.dp))
                        Text("Roblox não está instalado ou não está visível para o Android.", fontSize = 10.sp, color = Color(0xFFAAA2B7))
                        OutlinedButton(onClick = onOpenStore, modifier = Modifier.fillMaxWidth()) {
                            Text("Abrir página oficial na Play Store")
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard(palette, "FastFlags", flagCount.toString(), Modifier.weight(1f))
                StatCard(palette, "Perfis", profileCount.toString(), Modifier.weight(1f))
                StatCard(palette, "Validador", if (NativeBridge.available) "Rust" else "Local", Modifier.weight(1f))
            }
        }
        item {
            Text("ATALHOS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFAAA2B7), letterSpacing = 1.5.sp)
            QuickAction(palette, Icons.Filled.Bolt, "Gerenciador de FastFlags", "Editar, validar e exportar JSON", 1) { onNavigate(1) }
            QuickAction(palette, Icons.Filled.Tune, "Personalização do Roblox", "Gráficos e ajustes dentro do jogo", 2) { onNavigate(2) }
            QuickAction(palette, Icons.Filled.Folder, "Perfis", "Salvar e recuperar conjuntos", 3) { onNavigate(3) }
            QuickAction(palette, Icons.Filled.Settings, "Sistema e backup", "Diagnóstico, logs e cópias", 4) { onNavigate(4) }
        }
        item {
            Text("As FastFlags são mantidas como configurações locais. O Bloxium não altera os arquivos privados do Roblox nem afirma que uma flag foi aplicada ao jogo.", color = Color(0xFFAAA2B7), fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun StatCard(palette: AppPalette, title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.padding(11.dp)) {
            Text(title, color = Color(0xFFAAA2B7), fontSize = 9.sp)
            Spacer(Modifier.height(7.dp))
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAction(palette: AppPalette, icon: ImageVector, title: String, subtitle: String, target: Int, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 7.dp).clip(RoundedCornerShape(15.dp))
            .background(palette.panel).clickable(onClick = onClick).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent.copy(alpha = 0.17f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = palette.accentSoft)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 10.sp, color = Color(0xFFAAA2B7))
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFFAAA2B7))
    }
}

@Composable
private fun FlagsScreen(
    palette: AppPalette,
    flags: List<FlagEntry>,
    onAdd: () -> Unit,
    onEdit: (FlagEntry) -> Unit,
    onDelete: (FlagEntry) -> Unit,
    onToggle: (FlagEntry, Boolean) -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onValidate: () -> Unit,
    onCatalog: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<FlagEntry?>(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 23.dp)) {
        PageHeader(palette, "FastFlags", "Editor local com validação de formato.")
        Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt), shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = palette.accentSoft)
                Spacer(Modifier.width(9.dp))
                Column {
                    Text("Validação antes de qualquer uso", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Formato válido não confirma suporte no Roblox.", fontSize = 10.sp, color = Color(0xFFD3CCDC))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Button(onClick = onAdd, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Adicionar")
            }
            OutlinedButton(onClick = onValidate, modifier = Modifier.weight(1f)) { Text("Validar tudo") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedButton(onClick = onCatalog, modifier = Modifier.weight(1f)) { Text("Tipos de flags") }
            OutlinedButton(onClick = onValidate, modifier = Modifier.weight(1f)) { Text("Verificar tudo") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedButton(onClick = onImport, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.FileUpload, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("Importar")
            }
            OutlinedButton(onClick = onExport, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.FileDownload, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("Exportar")
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Pesquisar por nome") }
        )
        Spacer(Modifier.height(10.dp))
        if (flags.isEmpty()) {
            EmptyState(palette, "Nenhuma FastFlag salva", "Toque em Adicionar ou importe um JSON para começar.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(flags.filter { it.name.contains(search, true) }, key = { it.id }) { flag ->
                    val validation = validateFlagSet(flag, flags)
                    FlagCard(palette, flag, validation, onEdit = { onEdit(flag) }, onDelete = { pendingDelete = flag }, onToggle = { onToggle(flag, it) })
                }
            }
        }
    }
    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remover FastFlag?") },
            text = { Text("A configuração " + target.name + " será removida do armazenamento local.") },
            confirmButton = {
                TextButton(onClick = { onDelete(target); pendingDelete = null }) { Text("Remover") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") } },
            containerColor = palette.panel
        )
    }
}

@Composable
private fun FlagCatalogDialog(palette: AppPalette, onDismiss: () -> Unit) {
    val entries = listOf(
        Triple("FFlag / DFFlag", "Booleano", "Aceita true ou false."),
        Triple("FInt / DFInt", "Número inteiro", "Aceita números inteiros, sem casas decimais."),
        Triple("FFloat / DFFloat", "Número decimal", "Aceita números finitos, como 0.5 ou 1.25."),
        Triple("FString / DFString", "Texto", "Aceita texto de até 4096 caracteres.")
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catálogo de tipos FastFlag") },
        text = {
            Column(
                Modifier.fillMaxWidth().height(310.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    "Este catálogo explica somente os formatos aceitos pelo validador do Bloxium. Ele não é uma lista de flags oficiais nem confirma que o Roblox reconhece uma chave.",
                    fontSize = 10.sp, color = Color(0xFFAAA2B7), lineHeight = 15.sp
                )
                entries.forEach { (prefix, type, description) ->
                    Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt), shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.fillMaxWidth().padding(11.dp)) {
                            Text(prefix, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(type, fontSize = 10.sp, color = palette.accentSoft)
                            Text(description, fontSize = 10.sp, color = Color(0xFFAAA2B7))
                        }
                    }
                }
                Text(
                    "Status atual das chaves: suporte não confirmado. A validação do nome e do valor não significa compatibilidade com uma versão do Roblox.",
                    fontSize = 10.sp, color = Color(0xFFFFD58B), lineHeight = 15.sp
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
        containerColor = palette.panel
    )
}

@Composable
private fun FlagCard(
    palette: AppPalette,
    flag: FlagEntry,
    validation: FlagValidation,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(flag.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Valor: " + flag.value, fontSize = 10.sp, color = Color(0xFFAAA2B7))
                }
                Switch(checked = flag.enabled, onCheckedChange = onToggle)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (validation.valid) Icons.Filled.Warning else Icons.Filled.Error,
                    contentDescription = null,
                    tint = if (validation.valid) Color(0xFFFFC56D) else Color(0xFFFF7777),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(validation.message, fontSize = 9.sp, color = if (validation.valid) Color(0xFFFFD58B) else Color(0xFFFF9999), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Editar")
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFFF8888))
                    Spacer(Modifier.width(4.dp)); Text("Remover")
                }
            }
        }
    }
}

@Composable
private fun FlagEditorDialog(
    palette: AppPalette,
    existing: FlagEntry?,
    onDismiss: () -> Unit,
    onSave: (FlagEntry) -> Unit
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var value by remember(existing?.id) { mutableStateOf(existing?.value ?: "") }
    var enabled by remember(existing?.id) { mutableStateOf(existing?.enabled ?: true) }
    val validation = FlagValidator.validate(name, value)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nova FastFlag" else "Editar FastFlag") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it.trim() }, modifier = Modifier.fillMaxWidth(), label = { Text("Nome da flag") }, singleLine = true)
                OutlinedTextField(value = value, onValueChange = { value = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Valor") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ativa no perfil local", modifier = Modifier.weight(1f), fontSize = 12.sp)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Text(validation.message, color = if (validation.valid) Color(0xFFFFC56D) else Color(0xFFFF8888), fontSize = 10.sp)
                Text("A validação verifica somente nome e tipo do valor. Ela não confirma se o Roblox reconhece essa flag.", color = Color(0xFFAAA2B7), fontSize = 10.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(FlagEntry(id = existing?.id ?: UUID.randomUUID().toString(), name = name, value = value, enabled = enabled))
            }, enabled = name.isNotBlank()) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = palette.panel
    )
}

@Composable
private fun RobloxSettingsScreen(
    palette: AppPalette,
    flags: List<FlagEntry>,
    shizukuState: ShizukuUiState,
    onOpenShizuku: () -> Unit,
    onConnectShizuku: () -> Unit,
    onRefreshShizuku: () -> Unit,
    onTestShizuku: () -> Unit,
    onApplyFastFlags: () -> Unit,
    onRestoreFastFlags: () -> Unit,
    onLaunchRoblox: () -> Unit,
    backgroundUri: String?,
    customFontName: String,
    onPickBackground: () -> Unit,
    onClearBackground: () -> Unit,
    onPickFont: () -> Unit,
    onClearFont: () -> Unit
) {
    var selectedPreset by remember { mutableIntStateOf(1) }
    val presets = listOf(
        Triple("Desempenho", "Prioriza fluidez", "Dentro de uma experiência: Menu do Roblox → Configurações → Modo de gráficos → Manual. Depois reduza Qualidade gráfica."),
        Triple("Equilibrado", "Deixa o Roblox ajustar", "Dentro de uma experiência: Menu do Roblox → Configurações → Modo de gráficos → Automático."),
        Triple("Qualidade visual", "Prioriza os detalhes", "Dentro de uma experiência: Menu do Roblox → Configurações → Modo de gráficos → Manual. Depois aumente Qualidade gráfica, observando o desempenho do aparelho.")
    )
    val shizukuLabel = when {
        !shizukuState.binderAlive -> "Shizuku não está iniciado"
        !shizukuState.permissionGranted -> "Permissão do Bloxium pendente"
        !shizukuState.connected -> "Permissão concedida · conectando serviço"
        else -> "Conectado · UID " + shizukuState.uid
    }
    val enabledFlags = flags.count { it.enabled }

    Box(Modifier.fillMaxSize()) {
        if (!backgroundUri.isNullOrBlank()) {
            AsyncImage(model = Uri.parse(backgroundUri), contentDescription = null, modifier = Modifier.fillMaxSize().alpha(0.28f), contentScale = ContentScale.Crop)
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(19.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
        PageHeader(palette, "Personalização do Roblox", "Perfis gráficos e FastFlags com Shizuku.")

        Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt), shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp)) {
                Text("INTEGRAÇÃO SHIZUKU", fontSize = 10.sp, color = palette.accentSoft, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (shizukuState.connected) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (shizukuState.connected) Color(0xFF65D6A0) else Color(0xFFFFC56D)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(shizukuLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(shizukuState.message, fontSize = 10.sp, color = Color(0xFFD3CCDC), lineHeight = 15.sp)
                    }
                    Icon(Icons.Filled.Refresh, contentDescription = "Atualizar estado", tint = palette.accentSoft,
                        modifier = Modifier.clickable { onRefreshShizuku() }.padding(5.dp))
                }
                if (shizukuState.connected) {
                    Spacer(Modifier.height(7.dp))
                    InfoLine("Identidade", if (shizukuState.uid == 0) "Root" else "Shell / ADB")
                    InfoLine("Destino", "/data/local/tmp/ClientAppSettings.json")
                    InfoLine("FastFlags ativas no editor", enabledFlags.toString())
                }
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenShizuku, modifier = Modifier.weight(1f)) {
                        Text("Abrir Shizuku")
                    }
                    Button(onClick = onConnectShizuku, modifier = Modifier.weight(1f)) {
                        Text(if (shizukuState.permissionGranted) "Conectar" else "Permitir acesso")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onTestShizuku, enabled = shizukuState.connected, modifier = Modifier.weight(1f)) {
                        Text("Testar gravação")
                    }
                    OutlinedButton(onClick = onRestoreFastFlags, enabled = shizukuState.connected, modifier = Modifier.weight(1f)) {
                        Text("Restaurar backup")
                    }
                }
                Button(onClick = onApplyFastFlags, enabled = shizukuState.connected, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Aplicar $enabledFlags FastFlags ativadas")
                }
                Text(
                    "O Bloxium grava o JSON, relê o arquivo e compara o conteúdo. Isso confirma a gravação no dispositivo, mas não prova que toda versão do Roblox carregue esse caminho. Teste o resultado dentro do jogo.",
                    fontSize = 10.sp, color = Color(0xFFFFD58B), lineHeight = 15.sp
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt), shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp)) {
                Text("CONFIGURAÇÕES NATIVAS", fontSize = 10.sp, color = palette.accentSoft, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(6.dp))
                Text("Escolha um perfil visual para orientar o ajuste dos gráficos do Roblox.", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Você confirma esses ajustes no menu oficial do Roblox.", fontSize = 10.sp, color = Color(0xFFD3CCDC), lineHeight = 15.sp)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt.copy(alpha = 0.94f)), shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("APARÊNCIA DO ROBLOX NO BLOXIUM", fontSize = 10.sp, color = palette.accentSoft, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text("Personalize a tela desta seção com sua própria imagem e fonte.", fontSize = 11.sp, color = Color(0xFFD3CCDC))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onPickBackground, modifier = Modifier.weight(1f)) { Text(if (backgroundUri.isNullOrBlank()) "Imagem de fundo" else "Trocar imagem") }
                    OutlinedButton(onClick = onClearBackground, enabled = !backgroundUri.isNullOrBlank(), modifier = Modifier.weight(1f)) { Text("Remover fundo") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("Fonte: $customFontName", fontSize = 11.sp, fontWeight = FontWeight.Medium); Text("Arquivo TTF", fontSize = 9.sp, color = Color(0xFFAAA2B7)) }
                    OutlinedButton(onClick = onPickFont) { Text("Escolher fonte") }
                    TextButton(onClick = onClearFont) { Text("Padrão") }
                }
            }
        }
        Text("PERFIS VISUAIS", fontSize = 10.sp, color = Color(0xFFAAA2B7), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        presets.forEachIndexed { index, preset ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { selectedPreset = index },
                colors = CardDefaults.cardColors(containerColor = if (selectedPreset == index) palette.panelAlt else palette.panel),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(preset.first, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(preset.second, fontSize = 10.sp, color = Color(0xFFAAA2B7))
                    }
                    if (selectedPreset == index) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selecionado", tint = palette.accentSoft)
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("COMO APLICAR NO ROBLOX", fontSize = 10.sp, color = palette.accentSoft, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Spacer(Modifier.height(8.dp))
                Text(presets[selectedPreset].third, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onLaunchRoblox, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Abrir Roblox")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("SOBRE AS FASTFLAGS", fontSize = 10.sp, color = Color(0xFFFFD58B), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("O Roblox mantém uma lista oficial de FastFlags locais aceitas. Chaves fora dessa lista podem ser ignoradas mesmo quando o arquivo foi gravado corretamente. O Bloxium não altera a memória do jogo nem injeta código.", fontSize = 10.sp, color = Color(0xFFAAA2B7), lineHeight = 15.sp)
            }
        }
        }
    }
}
@Composable
private fun ProfilesScreen(
    palette: AppPalette,
    profiles: List<UserProfile>,
    activeFlagCount: Int,
    onCreate: () -> Unit,
    onLoad: (UserProfile) -> Unit,
    onDelete: (UserProfile) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<UserProfile?>(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 23.dp)) {
        PageHeader(palette, "Perfis", "Salve e recupere conjuntos locais.")
        Card(colors = CardDefaults.cardColors(containerColor = palette.panelAlt), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("Configuração atual", color = palette.accentSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(activeFlagCount.toString() + " FastFlags no conjunto atual", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Criar perfil salva uma cópia deste conjunto.", color = Color(0xFFD3CCDC), fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp)); Text("Salvar configuração como perfil")
        }
        Spacer(Modifier.height(10.dp))
        if (profiles.isEmpty()) {
            EmptyState(palette, "Nenhum perfil salvo", "Crie um perfil para guardar uma cópia das suas configurações.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(profiles, key = { it.id }) { profile ->
                    Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(15.dp)) {
                        Column(Modifier.padding(13.dp)) {
                            Text(profile.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(profile.flags.size.toString() + " FastFlags · salvo em " + java.text.DateFormat.getDateInstance().format(java.util.Date(profile.createdAt)), fontSize = 9.sp, color = Color(0xFFAAA2B7))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { onLoad(profile) }) { Text("Carregar") }
                                TextButton(onClick = { pendingDelete = profile }) { Text("Excluir", color = Color(0xFFFF8888)) }
                            }
                        }
                    }
                }
            }
        }
    }
    pendingDelete?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Excluir perfil?") },
            text = { Text("O perfil " + profile.name + " será removido do aparelho.") },
            confirmButton = { TextButton(onClick = { onDelete(profile); pendingDelete = null }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") } },
            containerColor = palette.panel
        )
    }
}

@Composable
private fun ProfileNameDialog(
    palette: AppPalette,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo perfil") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nome do perfil") },
                singleLine = true
            )
        },
        confirmButton = { Button(onClick = { onCreate(name.trim()) }, enabled = name.isNotBlank()) { Text("Salvar perfil") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = palette.panel
    )
}

@Composable
private fun SystemScreen(
    palette: AppPalette,
    logs: List<String>,
    sessions: List<SessionLaunch>,
    versionHistory: List<String>,
    trackingEnabled: Boolean,
    onTrackingChanged: (Boolean) -> Unit,
    onClearSessions: () -> Unit,
    onOpenRobloxStore: () -> Unit,
    onOpenBloxiumReleases: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onClearLogs: () -> Unit,
    onRefreshLogs: () -> Unit
) {
    val context = LocalContext.current
    val roblox = remember { detectRoblox(context) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        PageHeader(palette, "Sistema", "Versões, sessões, backup e diagnóstico.")
        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("DIAGNÓSTICO DO APARELHO", fontSize = 10.sp, color = palette.accentSoft, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(9.dp))
                InfoLine("Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")")
                InfoLine("Arquitetura", Build.SUPPORTED_ABIS.firstOrNull() ?: "Desconhecida")
                InfoLine("Roblox", if (roblox.installed) "Instalado" else "Não detectado")
                InfoLine("Versão", roblox.version)
                InfoLine("Código", roblox.versionCode)
                InfoLine("Instalado em", formatTimestamp(roblox.firstInstallTime))
                InfoLine("Atualizado em", formatTimestamp(roblox.lastUpdateTime))
                InfoLine("Origem", roblox.installer)
                InfoLine("Núcleo Rust", if (NativeBridge.available) "Carregado" else "Fallback Kotlin ativo")
                InfoLine("Armazenamento", "Área privada do Bloxium")
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onOpenRobloxStore, modifier = Modifier.fillMaxWidth()) {
            Text("Abrir página oficial do Roblox para verificar atualizações")
        }
        OutlinedButton(onClick = onOpenBloxiumReleases, modifier = Modifier.fillMaxWidth()) {
            Text("Ver versões e atualizações do Bloxium")
        }

        Spacer(Modifier.height(14.dp))
        Text("HISTÓRICO DE VERSÕES DETECTADAS", fontSize = 10.sp, color = Color(0xFFAAA2B7), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(13.dp)) {
                if (versionHistory.isEmpty()) {
                    Text("A versão será registrada quando você abrir o Roblox pelo Bloxium.", fontSize = 10.sp, color = Color(0xFFAAA2B7))
                } else {
                    versionHistory.take(10).forEachIndexed { index, version ->
                        InfoLine(if (index == 0) "Detectada (atual)" else "Anterior", version)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("ACTIVITY TRACKING LOCAL", fontSize = 10.sp, color = Color(0xFFAAA2B7), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Registrar aberturas do Roblox", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Registra somente os lançamentos iniciados pelo botão do Bloxium.", fontSize = 10.sp, color = Color(0xFFAAA2B7))
                    }
                    Switch(checked = trackingEnabled, onCheckedChange = onTrackingChanged)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HISTÓRICO DE INICIALIZAÇÕES", fontSize = 9.sp, color = palette.accentSoft, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearSessions) { Text("Limpar") }
                }
                if (sessions.isEmpty()) {
                    Text("Nenhuma inicialização registrada.", color = Color(0xFFAAA2B7), fontSize = 10.sp)
                } else {
                    sessions.take(15).forEach { session ->
                        Text(
                            ExtraStore.formatDate(session.launchedAt) + " · Roblox " + session.version,
                            color = Color(0xFFD3CCDC), fontSize = 10.sp, modifier = Modifier.padding(vertical = 3.dp)
                        )
                        Divider(color = Color(0xFF39313F))
                    }
                }
                Text("O Bloxium não monitora uso em segundo plano nem mede duração da sessão. O registro é local e pode ser desativado.", color = Color(0xFFAAA2B7), fontSize = 9.sp, lineHeight = 14.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("INTEGRAÇÕES", fontSize = 10.sp, color = Color(0xFFAAA2B7), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(13.dp)) {
                Text("Discord Rich Presence", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Não integrado nesta versão. O Bloxium não envia atividade para o Discord nem simula uma conexão.", fontSize = 10.sp, color = Color(0xFFAAA2B7))
                Divider(Modifier.padding(vertical = 9.dp), color = Color(0xFF39313F))
                Text("Histórico de servidores", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Sem API oficial acessível para consultar o histórico interno de servidores. O histórico local acima registra somente aberturas feitas pelo Bloxium.", fontSize = 10.sp, color = Color(0xFFAAA2B7))
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("BACKUP E RESTAURAÇÃO", fontSize = 10.sp, color = Color(0xFFAAA2B7), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(13.dp)) {
                Text("Backup completo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Inclui FastFlags locais, perfis e preferências básicas do Bloxium.", fontSize = 10.sp, color = Color(0xFFAAA2B7))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.FileDownload, contentDescription = null)
                        Spacer(Modifier.width(4.dp)); Text("Exportar")
                    }
                    OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.FileUpload, contentDescription = null)
                        Spacer(Modifier.width(4.dp)); Text("Restaurar")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("LOGS DO BLOXIUM", fontSize = 10.sp, color = Color(0xFFAAA2B7), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = onRefreshLogs) { Icon(Icons.Filled.Refresh, contentDescription = null); Text("Atualizar") }
            TextButton(onClick = onClearLogs) { Icon(Icons.Filled.Delete, contentDescription = null); Text("Limpar") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
            if (logs.isEmpty()) {
                Text("Nenhum evento registrado ainda.", modifier = Modifier.padding(14.dp), color = Color(0xFFAAA2B7), fontSize = 11.sp)
            } else {
                Column(Modifier.padding(12.dp)) {
                    logs.take(30).forEach { line ->
                        Text(line, fontSize = 9.sp, color = Color(0xFFD3CCDC), modifier = Modifier.padding(vertical = 3.dp))
                        Divider(color = Color(0xFF39313F))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("O Bloxium consulta apenas informações públicas do pacote instalado. Ele não lê o logcat de outros apps, não acessa pastas privadas do Roblox, não modifica o APK e não injeta código.", color = Color(0xFFAAA2B7), fontSize = 10.sp, lineHeight = 15.sp)
    }
}

private fun bloxiumTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 10.sp, color = Color(0xFFAAA2B7), modifier = Modifier.weight(1f))
        Text(value, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EmptyState(palette: AppPalette, title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = palette.panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(7.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, fontSize = 10.sp, color = Color(0xFFAAA2B7))
        }
    }
}

private fun detectRoblox(context: Context): RobloxInfo {
    val manager = context.packageManager
    return try {
        val info = if (Build.VERSION.SDK_INT >= 33) {
            manager.getPackageInfo("com.roblox.client", PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            manager.getPackageInfo("com.roblox.client", 0)
        }
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toString() else info.versionCode.toString()
        val installer = runCatching {
            if (Build.VERSION.SDK_INT >= 30) {
                manager.getInstallSourceInfo("com.roblox.client").installingPackageName ?: "Não informado"
            } else {
                @Suppress("DEPRECATION")
                manager.getInstallerPackageName("com.roblox.client") ?: "Não informado"
            }
        }.getOrDefault("Não informado")
        RobloxInfo(
            installed = true,
            version = info.versionName ?: "Desconhecida",
            versionCode = code,
            firstInstallTime = info.firstInstallTime,
            lastUpdateTime = info.lastUpdateTime,
            installer = installer,
            detail = "Roblox instalado e visível para o Android."
        )
    } catch (_: PackageManager.NameNotFoundException) {
        RobloxInfo(false, "—", "—", 0L, 0L, "—", "Pacote do Roblox não encontrado.")
    } catch (error: Exception) {
        RobloxInfo(false, "—", "—", 0L, 0L, "—", "Não foi possível consultar o pacote: " + (error.message ?: "erro"))
    }
}

private fun formatTimestamp(value: Long): String {
    if (value <= 0L) return "—"
    return java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        .format(java.util.Date(value))
}

private fun validateFlagSet(flag: FlagEntry, allFlags: List<FlagEntry>): FlagValidation {
    val base = FlagValidator.validate(flag.name, flag.value)
    if (!base.valid) return base
    val duplicate = allFlags.any { it.id != flag.id && it.enabled && it.name.equals(flag.name, ignoreCase = true) }
    return if (duplicate) {
        FlagValidation("CONFLICT", "Existe outra FastFlag ativa com o mesmo nome.")
    } else {
        base
    }
}
