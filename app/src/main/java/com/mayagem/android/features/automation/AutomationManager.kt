package com.mayagem.android.features.automation

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.mayagem.android.services.MayaAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class CustomAutomationRule(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val triggerPhrase: String,
    val appTarget: String, // "YouTube", "Instagram", "WhatsApp", "Facebook", "Browser", "Current Screen"
    val actionType: String, // "OPEN_AND_CLICK", "SWIPE_UP", "SWIPE_DOWN", "TYPE_AND_SEND", "OPEN_URL"
    val actionParam: String,
    val enabled: Boolean = true
)

class AutomationManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val file: File get() = File(context.filesDir, "custom_automations.json")
    private val handler = Handler(Looper.getMainLooper())

    private val _rules = MutableStateFlow<List<CustomAutomationRule>>(emptyList())
    val rules: StateFlow<List<CustomAutomationRule>> = _rules.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val loaded = if (file.exists()) {
            runCatching { json.decodeFromString<List<CustomAutomationRule>>(file.readText()) }.getOrNull()
        } else null

        _rules.value = loaded ?: listOf(
            CustomAutomationRule(
                id = "auto_yt_shorts",
                name = "YouTube Shorts Chalao",
                triggerPhrase = "youtube shorts",
                appTarget = "YouTube",
                actionType = "OPEN_AND_CLICK",
                actionParam = "Shorts"
            ),
            CustomAutomationRule(
                id = "auto_ig_reels",
                name = "Instagram Reels Kholo",
                triggerPhrase = "instagram reels",
                appTarget = "Instagram",
                actionType = "OPEN_AND_CLICK",
                actionParam = "Reels"
            ),
            CustomAutomationRule(
                id = "auto_fb_watch",
                name = "Facebook Reels/Video",
                triggerPhrase = "facebook reels",
                appTarget = "Facebook",
                actionType = "OPEN_AND_CLICK",
                actionParam = "Reels"
            ),
            CustomAutomationRule(
                id = "auto_wa_chats",
                name = "WhatsApp Kholo",
                triggerPhrase = "whatsapp open",
                appTarget = "WhatsApp",
                actionType = "OPEN_AND_CLICK",
                actionParam = ""
            )
        )
        save()
    }

    fun addRule(name: String, trigger: String, app: String, actionType: String, param: String) {
        val r = CustomAutomationRule(
            name = name.trim(),
            triggerPhrase = trigger.trim().lowercase(),
            appTarget = app,
            actionType = actionType,
            actionParam = param.trim()
        )
        _rules.value = listOf(r) + _rules.value
        save()
    }

    fun toggleRule(id: String) {
        _rules.value = _rules.value.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
        save()
    }

    fun deleteRule(id: String) {
        _rules.value = _rules.value.filterNot { it.id == id }
        save()
    }

    fun matchAndExecute(rawInput: String): String? {
        val lower = rawInput.trim().lowercase()
        val matched = _rules.value.firstOrNull {
            it.enabled && it.triggerPhrase.isNotBlank() && lower.contains(it.triggerPhrase)
        } ?: return null
        return executeRule(matched)
    }

    fun executeRule(rule: CustomAutomationRule): String {
        val pkg = when (rule.appTarget) {
            "YouTube" -> "com.google.android.youtube"
            "Instagram" -> "com.instagram.android"
            "WhatsApp" -> "com.whatsapp"
            "Facebook" -> "com.facebook.katana"
            "Browser" -> "com.android.chrome"
            else -> null
        }

        if (rule.actionType == "OPEN_URL" && rule.actionParam.isNotBlank()) {
            val url = if (rule.actionParam.startsWith("http")) rule.actionParam else "https://${rule.actionParam}"
            val i = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            runCatching { context.startActivity(i) }
            return "Browser me ${rule.actionParam} khol rahi hoon."
        }

        if (pkg != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(launch) }
            }
        }

        val acc = MayaAccessibilityService.instance
        if (acc == null && rule.actionType != "OPEN_URL") {
            return "${rule.appTarget} khola, lekin screen automation ke liye Accessibility ON karo."
        }

        handler.postDelayed({
            val svc = MayaAccessibilityService.instance ?: return@postDelayed
            when (rule.actionType) {
                "OPEN_AND_CLICK" -> {
                    if (rule.actionParam.isNotBlank()) {
                        svc.clickNodeByText(rule.actionParam)
                    }
                }
                "SWIPE_UP" -> svc.swipeUpNextReel()
                "SWIPE_DOWN" -> svc.swipeDownPrev()
                "TYPE_AND_SEND" -> {
                    if (rule.actionParam.isNotBlank()) {
                        svc.setTextInEditable(rule.actionParam)
                        handler.postDelayed({ svc.clickNodeByText("Send") }, 350)
                    }
                }
                "BACK" -> svc.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            }
        }, if (pkg != null) 1400L else 200L)

        return "Automation '${rule.name}' chala rahi hoon!"
    }

    private fun save() {
        runCatching { file.writeText(json.encodeToString(_rules.value)) }
    }
}
