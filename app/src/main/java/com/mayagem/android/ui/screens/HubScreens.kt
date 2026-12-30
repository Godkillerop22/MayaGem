package com.mayagem.android.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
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
import com.mayagem.android.services.MayaForegroundService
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
    val context = LocalContext.current
    val apps by craftManager.apps.collectAsState()
    val scope = rememberCoroutineScope()
    val gemini = remember { GeminiClient() }
    var prompt by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var crafting by remember { mutableStateOf(false) }
    var activeApp by remember { mutableStateOf<CraftedApp?>(null) }

    val quickTemplates = listOf(
        "Expense Tracker" to "Neumorphic daily expense tracker with add/delete and total balance",
        "Habit Tracker" to "7-day habit streak tracker with checkmarks and motivational score",
        "Scientific Calc" to "Sleek neumorphic scientific calculator with history",
        "Markdown Notes" to "Quick offline markdown note taker with live preview"
    )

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
                        this.settings.domStorageEnabled = true
                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun speak(text: String) {
                                MayaForegroundService.speak(context, text)
                            }
                            @JavascriptInterface
                            fun toast(msg: String) {
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }, "MayaBridge")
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
                        NeuSectionHeader(Icons.Rounded.AutoAwesome, "Naya Mini-App Craft Karo", "HTML/CSS/JS + Native MayaBridge (TTS & Toast)")
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickTemplates.forEach { (tName, tPrompt) ->
                                NeuPillButton(tName, primary = false, onClick = {
                                    title = tName
                                    prompt = tPrompt
                                })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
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
    var storeStatus by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(title = "MAYA Skills", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Extension, "Installed skills", "${skills.count { it.enabled }}/${skills.size} — jo skills ON hain wo Maya ke context me jaati hain")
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
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Hub, "Skill store", "github.com/HunterisLive-1/mobile-maya-skills")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuPillButton("Install Termux Skill", primary = false, onClick = {
                            skillsManager.addSkill("termux-shell", "Run Termux CLI tasks safely", "Suggest exact Termux commands and verify before running.")
                            storeStatus = "termux-shell installed!"
                        })
                        NeuPillButton("Refresh", onClick = {
                            storeStatus = "Local Skill Store synced (${skills.size} skills available)."
                        })
                    }
                    if (storeStatus.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        InfoDotBanner(storeStatus)
                    }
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
fun ReaInspectorScreen(
    rea: ReaInspector,
    onAskMayaAudit: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<AppInspectionSummary>>(emptyList()) }
    var includeSystem by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<AppDeepDetails?>(null) }

    LaunchedEffect(includeSystem) {
        apps = rea.listInstalledApps(includeSystem = includeSystem)
    }

    val dangerousPerms = setOf(
        "RECORD_AUDIO", "CAMERA", "ACCESS_FINE_LOCATION", "READ_SMS",
        "READ_CONTACTS", "SYSTEM_ALERT_WINDOW", "BIND_ACCESSIBILITY_SERVICE"
    )

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(
            title = selected?.summary?.appName ?: "REA Inspector",
            onBack = { if (selected != null) selected = null else onBack() }
        )

        if (selected != null) {
            val d = selected!!
            val riskyCount = d.permissions.count { p -> dangerousPerms.any { p.endsWith(it) } }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    NeuCard {
                        Text(d.summary.packageName, fontWeight = FontWeight.Bold, color = MayaColors.BlueEnd)
                        Text("Version: ${d.summary.versionName} • TargetSDK: ${d.summary.targetSdk} • ${"%.1f".format(d.summary.apkSizeMb)} MB", fontSize = 12.sp, color = MayaColors.TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        InfoDotBanner("High-risk permissions detected: $riskyCount", isWarning = riskyCount > 2)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeuPillButton("Launch", onClick = {
                                val intent = context.packageManager.getLaunchIntentForPackage(d.summary.packageName)
                                if (intent != null) context.startActivity(intent)
                            })
                            NeuPillButton("App Info", primary = false, onClick = {
                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${d.summary.packageName}")))
                            })
                            NeuPillButton("AI Audit", primary = false, onClick = {
                                val summary = "REA Audit for ${d.summary.appName} (${d.summary.packageName}): v${d.summary.versionName}, targetSdk ${d.summary.targetSdk}, riskyPerms=$riskyCount, exportedActivities=${d.exportedActivities.size}, exportedServices=${d.exportedServices.size}. Top perms: ${d.permissions.take(10).joinToString()}"
                                onAskMayaAudit(summary)
                            })
                        }
                    }
                }
                item {
                    NeuCard {
                        Text("Permissions (${d.permissions.size})", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        d.permissions.take(30).forEach { p ->
                            val isRisky = dangerousPerms.any { p.endsWith(it) }
                            Text(
                                text = (if (isRisky) "⚠ " else "• ") + p,
                                fontSize = 11.5.sp,
                                color = if (isRisky) MayaColors.RedDot else MayaColors.TextSecondary
                            )
                        }
                    }
                }
                item {
                    NeuCard {
                        Text("Exported Components", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                        Text("Activities: ${d.exportedActivities.size} | Services: ${d.exportedServices.size} | Receivers: ${d.exportedReceivers.size}", fontSize = 12.sp, color = MayaColors.BlueEnd)
                        Spacer(Modifier.height(6.dp))
                        (d.exportedActivities + d.exportedServices + d.exportedReceivers).take(25).forEach { c ->
                            Text("• $c", fontSize = 11.5.sp, color = MayaColors.TextSecondary)
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                NeuTextField(search, { search = it }, "Package ya app search karo...")
                NeuToggleRow("System apps bhi dikhao", null, includeSystem) { includeSystem = it }
                Spacer(Modifier.height(6.dp))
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


@Composable
fun AutomationHubScreen(
    automationManager: com.mayagem.android.features.automation.AutomationManager,
    onBack: () -> Unit
) {
    val rules by automationManager.rules.collectAsState()
    var name by remember { mutableStateOf("") }
    var trigger by remember { mutableStateOf("") }
    var appTarget by remember { mutableStateOf("YouTube") }
    var actionType by remember { mutableStateOf("OPEN_AND_CLICK") }
    var param by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(title = "Automation Hub", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.AutoAwesome, "Custom Automation Add Karo", "WhatsApp, Instagram, Facebook, YouTube, Browser")
                    Spacer(Modifier.height(10.dp))
                    NeuTextField(name, { name = it }, "Rule name (e.g. Insta Reels Mode)")
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(trigger, { trigger = it }, "Voice trigger (e.g. reels chalao)")
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("YouTube", "Instagram", "WhatsApp", "Facebook", "Browser").forEach { app ->
                            NeuPillButton(app, primary = appTarget == app, onClick = { appTarget = app })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("OPEN_AND_CLICK", "SWIPE_UP", "TYPE_AND_SEND", "OPEN_URL").forEach { act ->
                            NeuPillButton(act, primary = actionType == act, onClick = { actionType = act })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(param, { param = it }, "Button text / Message / URL (e.g. Shorts)")
                    Spacer(Modifier.height(10.dp))
                    NeuPillButton("+ Add Automation", onClick = {
                        if (name.isNotBlank() && trigger.isNotBlank()) {
                            automationManager.addRule(name, trigger, appTarget, actionType, param)
                            name = ""; trigger = ""; param = ""
                            statusBanner = "Custom automation save ho gaya!"
                        }
                    }, modifier = Modifier.fillMaxWidth())
                    if (statusBanner.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        InfoDotBanner(statusBanner)
                    }
                }
            }
            items(rules, key = { it.id }) { rule ->
                NeuCard {
                    NeuToggleRow(rule.name, "Trigger: \"${rule.triggerPhrase}\" • ${rule.appTarget} (${rule.actionType})", rule.enabled) {
                        automationManager.toggleRule(rule.id)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeuPillButton("Run Now", onClick = { statusBanner = automationManager.executeRule(rule) })
                        NeuPillButton("Delete", primary = false, onClick = { automationManager.deleteRule(rule.id) })
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
