package com.mayagem.android.features.automation

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import com.mayagem.android.services.MayaAccessibilityService
import java.net.URLEncoder

data class CommandActionResult(
    val handled: Boolean,
    val reply: String,
    val navigateTo: String? = null
)

object MayaCommandRouter {

    fun tryExecuteLocalCommand(context: Context, rawInput: String): CommandActionResult? {
        val text = rawInput.trim()
        val lower = text.lowercase()

        // Torch / Flashlight
        if (lower.contains("torch on") || lower.contains("flashlight on") || lower.contains("light on")) {
            return toggleTorch(context, true)
        }
        if (lower.contains("torch off") || lower.contains("flashlight off") || lower.contains("light off")) {
            return toggleTorch(context, false)
        }

        // Screen reading via AccessibilityService
        if (lower.contains("screen padho") || lower.contains("read screen") || lower.contains("screen pe kya hai")) {
            val acc = MayaAccessibilityService.instance
            return if (acc == null) {
                CommandActionResult(
                    handled = true,
                    reply = "Accessibility Service band hai. Settings -> Accessibility me 'MayaGem Automation' ON karo.",
                    navigateTo = "settings/accessibility"
                )
            } else {
                val nodes = acc.dumpVisibleText().take(20)
                val summary = if (nodes.isEmpty()) "Screen par koi readable text nahi mila."
                else "Screen par ye dikh raha hai:\n" + nodes.joinToString(" • ")
                CommandActionResult(handled = true, reply = summary)
            }
        }

        // Open YouTube search
        if (lower.startsWith("youtube ") || lower.startsWith("play ")) {
            val query = text.substringAfter(" ").trim()
            if (query.isNotBlank()) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(intent) }
                return CommandActionResult(true, "YouTube par '$query' khol rahi hoon.")
            }
        }

        // Call number
        if (lower.startsWith("call ")) {
            val target = text.removePrefix("call ").removePrefix("Call ").trim()
            val digits = target.filter { it.isDigit() || it == '+' }
            if (digits.length >= 3) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(intent) }
                return CommandActionResult(true, "$digits par dialer khol rahi hoon.")
            }
        }

        // Set Alarm
        if (lower.startsWith("alarm ")) {
            val nums = Regex("\\d+").findAll(lower).map { it.value.toInt() }.toList()
            if (nums.isNotEmpty()) {
                val hour = nums[0].coerceIn(0, 23)
                val min = nums.getOrElse(1) { 0 }.coerceIn(0, 59)
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, hour)
                    putExtra(AlarmClock.EXTRA_MINUTES, min)
                    putExtra(AlarmClock.EXTRA_MESSAGE, "MayaGem Alarm")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(intent) }
                return CommandActionResult(true, "$hour:${"%02d".format(min)} ka alarm set kar rahi hoon.")
            }
        }

        // Open installed app by name
        if (lower.startsWith("open ") || lower.startsWith("kholo ")) {
            val appQuery = text.substringAfter(" ").trim().lowercase()
            if (appQuery == "settings") return CommandActionResult(true, "Settings khol rahi hoon.", "settings")
            if (appQuery == "craft" || appQuery == "craft anything") return CommandActionResult(true, "Craft Anything Studio khol rahi hoon.", "hub/craft")
            if (appQuery == "mcp") return CommandActionResult(true, "MCP Hub khol rahi hoon.", "hub/mcp")
            if (appQuery == "skills") return CommandActionResult(true, "Skills Engine khol rahi hoon.", "hub/skills")
            if (appQuery == "rea" || appQuery == "scan") return CommandActionResult(true, "REA Inspector khol rahi hoon.", "hub/rea")

            val pm = context.packageManager
            val installed = pm.getInstalledApplications(0)
            val match = installed.firstOrNull {
                pm.getApplicationLabel(it).toString().lowercase().contains(appQuery)
            }
            if (match != null) {
                val launch = pm.getLaunchIntentForPackage(match.packageName)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launch)
                    return CommandActionResult(true, "${pm.getApplicationLabel(match)} khol rahi hoon.")
                }
            }
        }

        return null
    }

    private fun toggleTorch(context: Context, enable: Boolean): CommandActionResult {
        return runCatching {
            val cm = context.getSystemService(CameraManager::class.java)
            val camId = cm?.cameraIdList?.firstOrNull()
            if (camId != null) {
                cm.setTorchMode(camId, enable)
                CommandActionResult(true, if (enable) "Flashlight ON kar di." else "Flashlight OFF kar di.")
            } else {
                CommandActionResult(true, "Camera flash hardware nahi mila.")
            }
        }.getOrElse {
            CommandActionResult(true, "Flashlight toggle error: ${it.message}")
        }
    }
}
