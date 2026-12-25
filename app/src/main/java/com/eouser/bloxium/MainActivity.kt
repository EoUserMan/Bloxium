package com.eouser.bloxium

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF100D16)
private val Panel = Color(0xFF1B1723)
private val PanelSoft = Color(0xFF241E2E)
private val Purple = Color(0xFF9B6DFF)
private val PurpleLight = Color(0xFFC7AEFF)
private val Muted = Color(0xFFAAA2B7)
private val Good = Color(0xFF65D6A0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BloxiumApp() }
    }
}

private enum class Destination(val label: String, val icon: ImageVector) {
    Home("Início", Icons.Filled.Dashboard),
    Flags("FastFlags", Icons.Filled.Bolt),
    Customize("Personalizar", Icons.Filled.Palette),
    Profiles("Perfis", Icons.Filled.Folder),
    More("Sistema", Icons.Filled.Settings)
}

@Composable
private fun BloxiumApp() {
    var selected by remember { mutableIntStateOf(0) }
    var selectedTheme by remember { mutableIntStateOf(0) }
    val flags = remember {
        mutableStateListOf(
            "FFlagDebugGraphics" to false,
            "FFlagExampleSetting" to true,
            "DFIntExampleQuality" to false
        )
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Purple,
        onPrimary = Color.White,
        secondary = PurpleLight,
        background = Ink,
        surface = Panel,
        onSurface = Color.White
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    when (Destination.entries[selected]) {
                        Destination.Home -> HomeScreen(onNavigate = { selected = it })
                        Destination.Flags -> FlagsScreen(flags = flags)
                        Destination.Customize -> CustomizeScreen(
                            selectedTheme = selectedTheme,
                            onThemeSelected = { selectedTheme = it }
                        )
                        Destination.Profiles -> ProfilesScreen()
                        Destination.More -> SystemScreen()
                    }
                }
                NavigationBar(
                    containerColor = Color(0xFF17131E),
                    contentColor = PurpleLight
                ) {
                    Destination.entries.forEachIndexed { index, destination ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, fontSize = 13.sp, color = Muted)
    }
}

@Composable
private fun HomeScreen(onNavigate: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Purple),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Memory, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("BLOXIUM", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                    Text("ANDROID COMPANION", fontSize = 9.sp, color = Muted, letterSpacing = 1.5.sp)
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(36.dp).clip(CircleShape).background(PanelSoft), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Info, contentDescription = "Informações", tint = PurpleLight)
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2040)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("SEU ROBLOX, DO SEU JEITO", color = PurpleLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(9.dp))
                    Text("Tudo organizado.
Do seu jeito.", fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    Text("Gerencie seus perfis e preferências em um só lugar.", color = Color(0xFFD1C8DF), fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, tint = Good, modifier = Modifier.size(16.dp), contentDescription = null)
                        Spacer(Modifier.width(7.dp))
                        Text("Companion independente", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
        item {
            Text("VISÃO GERAL", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Versão", "0.1.0", "Prévia", Modifier.weight(1f))
                StatCard("Perfis", "01", "Local", Modifier.weight(1f))
                StatCard("Flags", "03", "Rascunhos", Modifier.weight(1f))
            }
        }
        item {
            Text("ATALHOS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(2.dp))
            QuickAction(Icons.Filled.Bolt, "Gerenciador de FastFlags", "Validar e organizar configurações", Purple) { onNavigate(1) }
            QuickAction(Icons.Filled.ColorLens, "Personalização", "Temas, cores e aparência", Color(0xFFDB8BFF)) { onNavigate(2) }
            QuickAction(Icons.Filled.Folder, "Meus perfis", "Organize configurações salvas", Color(0xFF7FC9FF)) { onNavigate(3) }
        }
        item {
            Text("As configurações exibidas aqui são locais. A aplicação no Roblox só será indicada quando houver compatibilidade e suporte comprovados.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(7.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = PurpleLight, fontSize = 9.sp)
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(tint.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Muted)
    }
}

@Composable
private fun FlagsScreen(flags: MutableList<Pair<String, Boolean>>) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 26.dp)) {
        PageHeader("FastFlags", "Gerencie e valide seus rascunhos.")
        Card(colors = CardDefaults.cardColors(containerColor = PanelSoft), shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.VerifiedUser, tint = PurpleLight)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Validação antes de aplicar", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("A interface ainda não aplica flags ao Roblox.", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SUAS CONFIGURAÇÕES", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.weight(1f))
            Text("${flags.size} itens", color = PurpleLight, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
        flags.forEachIndexed { index, entry ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.first, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text("Não verificada • Rascunho local", fontSize = 10.sp, color = Muted)
                    }
                    Switch(
                        checked = entry.second,
                        onCheckedChange = { enabled -> flags[index] = entry.first to enabled }
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("O status de compatibilidade será calculado pelo validador real em uma etapa futura. Um formato JSON correto, sozinho, não prova que uma FastFlag é suportada.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun CustomizeScreen(selectedTheme: Int, onThemeSelected: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        PageHeader("Personalização", "Ajuste a aparência do Bloxium.")
        Text("TEMA DO APLICATIVO", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(12.dp))
        val themes = listOf("Violeta", "Meia-noite", "Ametista")
        val colors = listOf(Color(0xFF9B6DFF), Color(0xFF8585A5), Color(0xFFCE78E8))
        themes.forEachIndexed { index, name ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = 9.dp).clip(RoundedCornerShape(16.dp))
                    .background(if (selectedTheme == index) PanelSoft else Panel)
                    .clickable { onThemeSelected(index) }.padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(colors[index]))
                Spacer(Modifier.width(12.dp))
                Text(name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                if (selectedTheme == index) Icon(Icons.Filled.CheckCircle, contentDescription = "Selecionado", tint = PurpleLight)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("OUTRAS OPÇÕES", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(10.dp))
        PreferenceRow("Fundos personalizados", "Escolha uma imagem para o Bloxium", Icons.Filled.ColorLens)
        PreferenceRow("Animações da interface", "Controles visuais do aplicativo", Icons.Filled.Tune)
        Text("Essas opções alteram somente o Bloxium, não a aparência interna do Roblox.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun ProfilesScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        PageHeader("Perfis", "Separe seus conjuntos de preferências.")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Purple.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Folder, contentDescription = null, tint = PurpleLight)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Perfil padrão", fontWeight = FontWeight.SemiBold)
                    Text("Configurações locais", color = Muted, fontSize = 11.sp)
                }
                Text("ATIVO", color = Good, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("A criação, duplicação e exportação de perfis será conectada ao armazenamento local nas próximas etapas.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun SystemScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        PageHeader("Sistema", "Informações e diagnóstico do Bloxium.")
        PreferenceRow("Diagnóstico", "Verificar informações do aplicativo", Icons.Filled.Memory)
        PreferenceRow("Logs", "Registro de eventos do Bloxium", Icons.Filled.Info)
        PreferenceRow("Configurações", "Preferências gerais do companion", Icons.Filled.Settings)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Bloxium 0.1.0", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("Interface inicial • Android", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                Text("O Bloxium é um aplicativo companion independente. Ele não substitui nem modifica o cliente Roblox.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun PreferenceRow(title: String, subtitle: String, icon: ImageVector) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 9.dp).clip(RoundedCornerShape(15.dp))
            .background(Panel).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PurpleLight)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 10.sp, color = Muted)
        }
    }
}
