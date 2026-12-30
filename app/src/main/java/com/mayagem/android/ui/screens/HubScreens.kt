package com.mayagem.android.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mayagem.android.data.ai.GeminiClient
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.features.craft.CraftAnythingManager
import com.mayagem.android.features.craft.CraftedApp
import com.mayagem.android.features.mcp.McpManager
import com.mayagem.android.features.rea.AppDeepDetails
import com.mayagem.android.features.rea.AppInspectionSummary
import com.mayagem.android.features.rea.ReaInspector
import com.mayagem.android.features.skills.SkillsManager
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CraftAnythingScreen(
    craftManager: CraftAnythingManager,
    settings: MayaSettingsState,
    onBack: () -> Unit
) {
    val apps by craftManager.apps.collectAsState()
    val scope = rememberCoroutineScope()
    val gemini = remember { GeminiClient() }
    var prompt by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var crafting by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf<CraftedApp?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(
            title = if (activeApp != null) activeApp!!.title else "Craft Anything",
            onBack = { if (activeApp != null) activeApp = null else onBack() }
        )

        if (activeApp != null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        this.settings.javaScriptEnabled = true
                        webViewClient = WebViewClient()
                        loadDataWithBaseURL(null, activeApp!!.htmlContent, "text/html", "utf-8", null)
                    }
                },
                update = { wv ->
                    wv.loadDataWithBaseURL(null, activeApp!!.htmlContent, "text/html", "utf-8", null)
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    NeuCard {
                        NeuSectionHeader(Icons.Rounded.AutoAwesome, "Naya Mini-App Craft Karo", "HTML/CSS/JS sandbox jo turant run hota hai")
                        Spacer(Modifier.height(12.dp))
                        NeuTextField(title, { title = it }, "App ka naam (e.g. Expense Tracker)")
                        Spacer(Modifier.height(8.dp))
                        NeuTextField(prompt, { prompt = it }, "Kya banana hai describe karo...", singleLine = false)
                        Spacer(Modifier.height(12.dp))
                        NeuPillButton(
                            text = if (crafting) "Craft ho raha hai..." else "Craft & Run",
                            onClick = {
                                if (!crafting && prompt.isNotBlank()) {
                                    crafting = true
                                    scope.launch {
                                        val html = gemini.craftHtmlApp(prompt, settings.geminiApiKey, settings.geminiModel)
                                        val saved = craftManager.saveApp(title.ifBlank { "Crafted App" }, prompt, html)
                                        activeApp = saved
                                        crafting = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                items(apps, key = { it.id }) { app ->
                    NeuCard(onClick = { activeApp = app }) {
                        Text(app.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MayaColors.TextPrimary)
                        Text(app.prompt, fontSize = 12.sp, color = MayaColors.TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeuPillButton("Open", onClick = { activeApp = app })
                            NeuPillButton("Delete", onClick = { craftManager.deleteApp(app.id) }, primary = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun McpHubScreen(mcpManager: McpManager, onBack: () -> Unit) {
    val servers by mcpManager.servers.collectAsState()
    val tools by mcpManager.tools.collectAsState()
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(title = "MCP Hub", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Hub, "Add MCP Server", "HTTP JSON-RPC / Local Device MCP")
                    Spacer(Modifier.height(10.dp))
                    NeuTextField(name, { name = it }, "Server name (e.g. github-mcp)")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(url, { url = it }, "https://your-mcp-endpoint/rpc")
                    Spacer(Modifier.height(10.dp))
                    NeuPillButton("Add Server", onClick = {
                        if (name.isNotBlank() && url.isNotBlank()) {
                            mcpManager.addServer(name, url)
                            name = ""
                            url = ""
                        }
                    })
                    if (statusBanner.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        InfoDotBanner(statusBanner)
                    }
                }
            }
            items(servers, key = { it.id }) { srv ->
                NeuCard {
                    NeuToggleRow(srv.name, "${srv.endpointUrl} • ${srv.status}", srv.enabled) {
                        mcpManager.toggleServer(srv.id)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuPillButton("Discover Tools", onClick = {
                            scope.launch { statusBanner = mcpManager.discoverRemoteTools(srv) }
                        })
                        if (!srv.isBuiltIn) {
                            NeuPillButton("Remove", onClick = { mcpManager.removeServer(srv.id) }, primary = false)
                        }
                    }
                }
            }
            item {
                NeuCard {
                    Text("Discovered Tools (${tools.size})", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    tools.forEach { t ->
                        NeuInsetBox(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("${t.serverName} / ${t.name}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MayaColors.BlueEnd)
                            Text(t.description, fontSize = 12.sp, color = MayaColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SkillsScreen(skillsManager: SkillsManager, onBack: () -> Unit) {
    val skills by skillsManager.skills.collectAsState()
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var inst by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(title = "Skills Engine", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Extension, "Nayi Skill Add Karo", "SKILL.md instructions jo Maya ke prompt me judti hain")
                    Spacer(Modifier.height(10.dp))
                    NeuTextField(name, { name = it }, "Skill slug (e.g. youtube-summarizer)")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(desc, { desc = it }, "Short description")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(inst, { inst = it }, "Skill instructions", singleLine = false)
                    Spacer(Modifier.height(10.dp))
                    NeuPillButton("Save Skill", onClick = {
                        if (name.isNotBlank() && inst.isNotBlank()) {
                            skillsManager.addSkill(name, desc, inst)
                            name = ""; desc = ""; inst = ""
                        }
                    })
                }
            }
            items(skills, key = { it.id }) { skill ->
                NeuCard {
                    NeuToggleRow(skill.name, skill.description, skill.enabled) {
                        skillsManager.toggleSkill(skill.id)
                    }
                    NeuInsetBox {
                        Text(skill.instructions, fontSize = 12.sp, color = MayaColors.TextSecondary)
                    }
                    if (!skill.isBuiltIn) {
                        Spacer(Modifier.height(8.dp))
                        NeuPillButton("Delete", onClick = { skillsManager.deleteSkill(skill.id) }, primary = false)
                    }
                }
            }
        }
    }
}

@Composable
fun ReaInspectorScreen(rea: ReaInspector, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<AppInspectionSummary>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<AppDeepDetails?>(null) }

    LaunchedEffect(Unit) {
        apps = rea.listInstalledApps(includeSystem = false)
    }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(
            title = selected?.summary?.appName ?: "REA Inspector",
            onBack = { if (selected != null) selected = null else onBack() }
        )

        if (selected != null) {
            val d = selected!!
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    NeuCard {
                        Text(d.summary.packageName, fontWeight = FontWeight.Bold, color = MayaColors.BlueEnd)
                        Text("Version: ${d.summary.versionName} • TargetSDK: ${d.summary.targetSdk} • ${"%.1f".format(d.summary.apkSizeMb)} MB", fontSize = 12.sp, color = MayaColors.TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text("APK: ${d.apkPath}", fontSize = 11.sp, color = MayaColors.TextSecondary)
                    }
                }
                item {
                    NeuCard {
                        Text("Permissions (${d.permissions.size})", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        d.permissions.take(25).forEach { p ->
                            Text("• $p", fontSize = 11.5.sp, color = MayaColors.TextSecondary)
                        }
                    }
                }
                item {
                    NeuCard {
                        Text("Exported Components", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                        Text("Activities: ${d.exportedActivities.size} | Services: ${d.exportedServices.size} | Receivers: ${d.exportedReceivers.size}", fontSize = 12.sp, color = MayaColors.BlueEnd)
                        Spacer(Modifier.height(6.dp))
                        (d.exportedActivities + d.exportedServices + d.exportedReceivers).take(20).forEach { c ->
                            Text("• $c", fontSize = 11.5.sp, color = MayaColors.TextSecondary)
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                NeuTextField(search, { search = it }, "Package ya app search karo...")
                Spacer(Modifier.height(10.dp))
            }
            val filtered = apps.filter {
                search.isBlank() || it.appName.contains(search, true) || it.packageName.contains(search, true)
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    NeuCard(onClick = { scope.launch { selected = rea.inspectPackage(app.packageName) } }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icons.Rounded.Security
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appName, fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                                Text(app.packageName, fontSize = 12.sp, color = MayaColors.TextSecondary)
                            }
                            Text("${"%.1f".format(app.apkSizeMb)} MB", fontSize = 12.sp, color = MayaColors.BlueEnd, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
