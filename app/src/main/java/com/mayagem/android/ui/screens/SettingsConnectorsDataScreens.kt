package com.mayagem.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.data.ai.GeminiModelCatalog
import com.mayagem.android.data.ai.GeminiModelDiscovery
import com.mayagem.android.data.backup.BackupManager
import com.mayagem.android.data.memory.YaadeinStore
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.data.prefs.ReportFormat
import com.mayagem.android.ui.components.InfoDotBanner
import com.mayagem.android.ui.components.MayaTopBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuInsetBox
import com.mayagem.android.ui.components.NeuPillButton
import com.mayagem.android.ui.components.NeuSectionHeader
import com.mayagem.android.ui.components.NeuTextField
import com.mayagem.android.ui.components.NeuToggleRow
import com.mayagem.android.ui.theme.MayaColors
import kotlinx.coroutines.launch

@Composable
fun PersonalGeminiScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var catalog by remember { mutableStateOf<GeminiModelCatalog?>(null) }
    var loadingModels by remember { mutableStateOf(false) }
    var modelSearch by remember { mutableStateOf("") }

    val quickModels = listOf(
        "gemini-omni-1.2-flash",
        "gemini-4-hydrogen",
        "gemini-3.8-flash",
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash",
        "gemini-2.0-flash"
    )

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Personal & Gemini key", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Key, "Gemini API Key", "AI Chat, Vision aur Craft Anything ke liye")
                    Spacer(Modifier.height(10.dp))
                    NeuTextField(settings.geminiApiKey, { v -> onUpdate { it.copy(geminiApiKey = v) } }, "AIzaSy...")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(settings.geminiModel, { v -> onUpdate { it.copy(geminiModel = v) } }, "gemini-3.5-flash-lite")
                    Spacer(Modifier.height(8.dp))
                    InfoDotBanner("Saved Model: ${settings.geminiModel}")
                    Spacer(Modifier.height(10.dp))
                    NeuPillButton(
                        text = if (loadingModels) "Models fetch ho rahe hain..." else "Fetch All Available Gemini Models",
                        onClick = {
                            if (!loadingModels) {
                                loadingModels = true
                                scope.launch {
                                    catalog = GeminiModelDiscovery.fetchCatalog(settings.geminiApiKey, forceRefresh = true)
                                    loadingModels = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (catalog?.error != null) {
                        Spacer(Modifier.height(8.dp))
                        InfoDotBanner(catalog!!.error!!, isWarning = true)
                    }
                    val allAvailable = catalog?.chatModels?.takeIf { it.isNotEmpty() } ?: quickModels
                    val filteredModels = allAvailable.filter {
                        modelSearch.isBlank() || it.contains(modelSearch, ignoreCase = true)
                    }
                    Spacer(Modifier.height(10.dp))
                    NeuTextField(modelSearch, { modelSearch = it }, "Model search karo (e.g. omni, 3.5, flash)...")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (catalog != null && catalog!!.chatModels.isNotEmpty())
                            "Available Chat Models (${allAvailable.size}) • Live (${catalog!!.liveModels.size}) • Image (${catalog!!.imageModels.size})"
                        else "Recommended Gemini Models (tap to save):",
                        fontSize = 12.sp,
                        color = MayaColors.TextSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    filteredModels.forEach { m ->
                        NeuPillButton(
                            text = if (settings.geminiModel == m) "✓ $m (Saved)" else m,
                            primary = settings.geminiModel == m,
                            onClick = { onUpdate { it.copy(geminiModel = m) } },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        )
                    }
                }
            }
            item {
                NeuCard {
                    Text("Music & YouTube", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(settings.musicProvider, { v -> onUpdate { it.copy(musicProvider = v) } }, "YouTube Music / Spotify")
                    NeuToggleRow("YouTube Integration", "Voice se YouTube search & play", settings.youtubeIntegration) { v ->
                        onUpdate { it.copy(youtubeIntegration = v) }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun ThemeAppearanceScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Theme & Appearance", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Palette, "Color Palette & Mode")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Sky Neumorphic", "Cosmic Blue", "Soft Lavender").forEach { p ->
                            NeuPillButton(
                                p,
                                onClick = { onUpdate { it.copy(themePalette = p) } },
                                primary = settings.themePalette == p,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("Dark Mode", "Cosmic dark theme", settings.darkMode) { v -> onUpdate { it.copy(darkMode = v) } }
                    NeuToggleRow("Reduce Motion", "Animations kam karo", settings.reduceMotion) { v -> onUpdate { it.copy(reduceMotion = v) } }
                    Spacer(Modifier.height(8.dp))
                    Text("Helper emoji", fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
                    NeuTextField(settings.helperEmoji, { v -> onUpdate { it.copy(helperEmoji = v) } }, "✨")
                }
            }
        }
    }
}

@Composable
fun ChehreScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val faces = listOf("Maya Classic", "Dostana Hinglish", "Pro Coder", "Calm Mentor")
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Chehre", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(faces) { f ->
                NeuCard(onClick = { onUpdate { it.copy(activeChehra = f) } }) {
                    NeuSectionHeader(Icons.Rounded.Face, f, if (settings.activeChehra == f) "Active Chehra" else "Tap to select")
                }
            }
        }
    }
}

@Composable
fun YaadeinScreen(yaadeinStore: YaadeinStore, onBack: () -> Unit) {
    val memories by yaadeinStore.memories.collectAsState()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Yaadein", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Psychology, "Nayi Yaad Save Karo", "Maya inhe har chat me yaad rakhti hai")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(title, { title = it }, "Title (e.g. Mera kaam)")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(content, { content = it }, "Details...", singleLine = false)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("+ Yaad Add Karo", onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            yaadeinStore.add(title, content)
                            title = ""; content = ""
                        }
                    })
                }
            }
            items(memories, key = { it.id }) { m ->
                NeuCard {
                    Text(m.title, fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Text(m.content, fontSize = 13.sp, color = MayaColors.TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("Delete", onClick = { yaadeinStore.delete(m.id) }, primary = false)
                }
            }
        }
    }
}

@Composable
fun SubAgentsTypingScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Sub-agents & Typing", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.SmartToy, "Sub-agents", "Parallel task delegation")
                NeuToggleRow("Sub-agents ON", "Complex kaam background agents me baanto", settings.subAgentsEnabled) { v ->
                    onUpdate { it.copy(subAgentsEnabled = v) }
                }
            }
            NeuCard {
                Text("Realistic typing", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                NeuToggleRow("Realistic typing ON", "Chat me human-like typing effect dikhao", settings.realisticTypingEnabled) { v ->
                    onUpdate { it.copy(realisticTypingEnabled = v) }
                }
            }
        }
    }
}

@Composable
fun GroupsReportsScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    var groupInput by remember { mutableStateOf("") }
    var fmtName by remember { mutableStateOf("") }
    var fmtTemplate by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Groups aur reports", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Group, "Tumhare WhatsApp groups", "Wo chats jinhe Maya group maane")
                    Spacer(Modifier.height(8.dp))
                    InfoDotBanner("Maya group me kabhi kuch post nahi karti jab tak pehle exact message padh ke na sunaye aur haan na mile. Ye OFF nahi ho sakta.", isWarning = true)
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(groupInput, { groupInput = it }, "WhatsApp group ka exact naam")
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("+ Add karo", onClick = {
                        if (groupInput.isNotBlank()) {
                            onUpdate { it.copy(whatsappGroups = it.whatsappGroups + groupInput.trim()) }
                            groupInput = ""
                        }
                    })
                    settings.whatsappGroups.forEach { g ->
                        Text("• $g", fontSize = 13.sp, color = MayaColors.TextPrimary, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            item {
                NeuCard {
                    Text("Report formats (${settings.reportFormats.size}/20 saved)", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(fmtName, { fmtName = it }, "Format name")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(fmtTemplate, { fmtTemplate = it }, "Template with {curly braces}", singleLine = false)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("+ Naya format", onClick = {
                        if (fmtName.isNotBlank() && fmtTemplate.isNotBlank()) {
                            val rf = ReportFormat(java.util.UUID.randomUUID().toString(), fmtName.trim(), fmtTemplate.trim())
                            onUpdate { it.copy(reportFormats = it.reportFormats + rf) }
                            fmtName = ""; fmtTemplate = ""
                        }
                    })
                    Spacer(Modifier.height(8.dp))
                    settings.reportFormats.forEach { rf ->
                        NeuInsetBox(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(rf.name, fontWeight = FontWeight.SemiBold, color = MayaColors.BlueEnd)
                            Text(rf.template, fontSize = 12.sp, color = MayaColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConnectorsScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Connectors", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                InfoDotBanner("Connector ki credentials isi phone pe encrypted rehti hain. Maya inhe kahin nahi bhejti.")
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Hub, "Google Drive", "Files you create or pick")
                    Spacer(Modifier.height(6.dp))
                    NeuToggleRow("Google Drive Connected", null, settings.googleDriveConnected) { v ->
                        onUpdate { it.copy(googleDriveConnected = v) }
                    }
                }
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Hub, "GitHub", "Repos, issues and files")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(settings.githubToken, { v -> onUpdate { it.copy(githubToken = v) } }, "GitHub PAT (ghp_...)")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(settings.githubDefaultRepo, { v -> onUpdate { it.copy(githubDefaultRepo = v) } }, "username/repo")
                }
            }
            item {
                NeuCard {
                    Text("Cloud & Productivity Tokens", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(settings.vercelToken, { v -> onUpdate { it.copy(vercelToken = v) } }, "Vercel Token (Put a site online)")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.notionToken, { v -> onUpdate { it.copy(notionToken = v) } }, "Notion Integration Secret")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.telegramBotToken, { v -> onUpdate { it.copy(telegramBotToken = v) } }, "Telegram Bot Token")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.todoistToken, { v -> onUpdate { it.copy(todoistToken = v) } }, "Todoist API Token")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.gitlabToken, { v -> onUpdate { it.copy(gitlabToken = v) } }, "GitLab Personal Token")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.linearToken, { v -> onUpdate { it.copy(linearToken = v) } }, "Linear API Key")
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun EmailMessagesScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Email & Messages", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.Mail, "Email & Messaging")
                NeuToggleRow("Email Connector", null, settings.emailConnectorEnabled) { v -> onUpdate { it.copy(emailConnectorEnabled = v) } }
                NeuTextField(settings.emailAddress, { v -> onUpdate { it.copy(emailAddress = v) } }, "tumhara@email.com")
                Spacer(Modifier.height(8.dp))
                NeuToggleRow("WhatsApp auto-read", null, settings.whatsappAutoRead) { v -> onUpdate { it.copy(whatsappAutoRead = v) } }
                NeuToggleRow("SMS auto-read", null, settings.smsAutoRead) { v -> onUpdate { it.copy(smsAutoRead = v) } }
            }
        }
    }
}

@Composable
fun OptionalApisScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Optional", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.AutoAwesome, "Maps, Web Search & Image Gen")
                Spacer(Modifier.height(8.dp))
                NeuTextField(settings.mapsApiKey, { v -> onUpdate { it.copy(mapsApiKey = v) } }, "Google Maps / Places API key")
                NeuToggleRow("Web search", "Live web info", settings.webSearchEnabled) { v -> onUpdate { it.copy(webSearchEnabled = v) } }
                NeuToggleRow("Image generation", "9:16 posters & images", settings.imageGenEnabled) { v -> onUpdate { it.copy(imageGenEnabled = v) } }
            }
        }
    }
}

@Composable
fun BatterySaverScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Battery saver", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.BatteryChargingFull, "Power Profile", settings.batterySaverMode)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Performance", "Balanced", "Ultra Saver").forEach { m ->
                        NeuPillButton(
                            m,
                            onClick = { onUpdate { it.copy(batterySaverMode = m) } },
                            primary = settings.batterySaverMode == m,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                NeuToggleRow("Low battery par wake word pause karo", null, settings.pauseWakeInLowBattery) { v ->
                    onUpdate { it.copy(pauseWakeInLowBattery = v) }
                }
            }
        }
    }
}

@Composable
fun BackupRestoreScreen(backupManager: BackupManager, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var jsonText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Backup aur Restore", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Backup, "JSON Backup & Restore")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuPillButton("Export Backup", onClick = {
                            scope.launch {
                                jsonText = backupManager.createBackup()
                                status = "Backup JSON generated (${jsonText.length} chars)"
                            }
                        }, modifier = Modifier.weight(1f))
                        NeuPillButton("Restore JSON", onClick = {
                            scope.launch {
                                val ok = backupManager.restoreBackup(jsonText)
                                status = if (ok) "Restore successful!" else "Invalid backup JSON"
                            }
                        }, primary = false, modifier = Modifier.weight(1f))
                    }
                    if (status.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        InfoDotBanner(status)
                    }
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(jsonText, { jsonText = it }, "Backup JSON yahan paste ya export karo...", singleLine = false)
                }
            }
        }
    }
}

@Composable
fun AdvancedScreen(onNavigate: (String) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Advanced", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NeuCard {
                Text("AntiGem Developer Engines", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                Spacer(Modifier.height(10.dp))
                NeuPillButton("Open MCP Hub", onClick = { onNavigate("hub/mcp") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeuPillButton("Open Skills Engine", onClick = { onNavigate("hub/skills") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeuPillButton("Open Craft Anything", onClick = { onNavigate("hub/craft") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeuPillButton("Open REA Inspector", onClick = { onNavigate("hub/rea") }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
