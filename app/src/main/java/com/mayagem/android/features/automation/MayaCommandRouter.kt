package com.mayagem.android.features.automation

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import com.mayagem.android.services.MayaAccessibilityService
import java.net.URLEncoder

data class CommandActionResult(
    val handled: Boolean,
    val reply: String,
    val navigateTo: String? = null
)

object MayaCommandRouter {

    private data class AppAlias(
        val keywords: List<String>,
        val packageNames: List<String>,
        val fallbackUrl: String? = null,
        val displayName: String
    )

    private val knownApps = listOf(
        AppAlias(listOf("youtube", "यूट्यूब", "यू ट्यूब", "yt"), listOf("com.google.android.youtube"), "https://www.youtube.com", "YouTube"),
        AppAlias(listOf("instagram", "insta", "इंस्टाग्राम", "इंस्टा"), listOf("com.instagram.android"), "https://www.instagram.com", "Instagram"),
        AppAlias(listOf("whatsapp", "व्हाट्सएप", "वाट्सएप", "व्हाट्सऐप"), listOf("com.whatsapp", "com.whatsapp.w4b"), null, "WhatsApp"),
        AppAlias(listOf("chrome", "क्रोम", "browser", "ब्राउज़र"), listOf("com.android.chrome"), "https://www.google.com", "Chrome"),
        AppAlias(listOf("spotify", "स्पॉटिफाई"), listOf("com.spotify.music"), null, "Spotify"),
        AppAlias(listOf("telegram", "टेलीग्राम"), listOf("org.telegram.messenger"), null, "Telegram"),
        AppAlias(listOf("maps", "map", "मैप", "मैप्स"), listOf("com.google.android.apps.maps"), null, "Google Maps"),
        AppAlias(listOf("gmail", "जीमेल"), listOf("com.google.android.gm"), null, "Gmail"),
        AppAlias(listOf("play store", "playstore", "प्ले स्टोर"), listOf("com.android.vending"), null, "Play Store"),
        AppAlias(listOf("facebook", "fb", "फेसबुक"), listOf("com.facebook.katana"), "https://m.facebook.com", "Facebook")
    )

    private val openVerbs = listOf("open", "launch", "start", "kholo", "khol", "chalao", "chalu", "खोलो", "खोल", "चलाओ", "चालू", "ओपन")

    fun tryExecuteLocalCommand(context: Context, rawInput: String): CommandActionResult? {
        val text = rawInput.trim()
        val lower = text.lowercase()

        // Torch / Flashlight (English + Hinglish + Hindi)
        if (lower.contains("torch on") || lower.contains("flashlight on") || lower.contains("light on") ||
            lower.contains("फ्लैशलाइट ऑन") || lower.contains("टॉर्च ऑन") || lower.contains("टॉर्च जलाओ")) {
            return toggleTorch(context, true)
        }
        if (lower.contains("torch off") || lower.contains("flashlight off") || lower.contains("light off") ||
            lower.contains("फ्लैशलाइट ऑफ") || lower.contains("टॉर्च ऑफ") || lower.contains("टॉर्च बंद")) {
            return toggleTorch(context, false)
        }

        // Screen reading via AccessibilityService
        if (lower.contains("screen padho") || lower.contains("read screen") || lower.contains("screen pe kya") ||
            lower.contains("स्क्रीन पढ़ो") || lower.contains("स्क्रीन पर क्या")) {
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

        // Camera
        if ((lower.contains("camera") || lower.contains("कैमरा")) && openVerbs.any { lower.contains(it) }) {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return if (launchSafely(context, intent)) {
                CommandActionResult(true, "Camera khol rahi hoon.")
            } else {
                CommandActionResult(true, "Camera app open nahi ho paya.")
            }
        }

        // Phone Settings
        if ((lower.contains("phone settings") || lower.contains("फोन की सेटिंग")) && openVerbs.any { lower.contains(it) }) {
            val intent = Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            launchSafely(context, intent)
            return CommandActionResult(true, "Phone Settings khol rahi hoon.")
        }

        // YouTube search (e.g. "youtube par arijit singh chalao", "play lofi on youtube")
        if ((lower.contains("youtube") || lower.contains("यूट्यूब")) &&
            (lower.contains("play") || lower.contains("search") || lower.contains("chalao") || lower.contains("चलाओ") || lower.contains("ढूंढो"))) {
            val query = text
                .replace(Regex("(?i)youtube|यूट्यूब|यू ट्यूब|play|search|chalao|kholo|par|pe|on|चलाओ|खोलो|पर|सर्च|करो"), " ")
                .trim()
            if (query.isNotBlank()) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchSafely(context, intent)
                return CommandActionResult(true, "YouTube par '$query' chala rahi hoon.")
            }
        }

        // Call number
        if (lower.startsWith("call ") || lower.contains("कॉल करो")) {
            val digits = text.filter { it.isDigit() || it == '+' }
            if (digits.length >= 3) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchSafely(context, intent)
                return CommandActionResult(true, "$digits par dialer khol rahi hoon.")
            }
        }

        // Set Alarm
        if (lower.contains("alarm") || lower.contains("अलार्म")) {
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
                launchSafely(context, intent)
                return CommandActionResult(true, "$hour:${"%02d".format(min)} ka alarm set kar rahi hoon.")
            }
        }

        // Internal MayaGem screens & Known Apps + Installed Apps (any word order!)
        if (openVerbs.any { lower.contains(it) } || knownApps.any { alias -> alias.keywords.any { lower.contains(it) } }) {
            // Internal routes
            if (lower.contains("maya settings") || lower == "settings" || lower == "सेटिंग्स खोलो") {
                return CommandActionResult(true, "Settings khol rahi hoon.", "settings")
            }
            if (lower.contains("craft") || lower.contains("क्राफ्ट")) {
                return CommandActionResult(true, "Craft Anything Studio khol rahi hoon.", "hub/craft")
            }
            if (lower.contains("mcp")) return CommandActionResult(true, "MCP Hub khol rahi hoon.", "hub/mcp")
            if (lower.contains("skill") || lower.contains("स्किल")) return CommandActionResult(true, "Skills Engine khol rahi hoon.", "hub/skills")
            if (lower.contains("rea") || lower.contains("scan")) return CommandActionResult(true, "REA Inspector khol rahi hoon.", "hub/rea")
            if (lower.contains("game") || lower.contains("गेम")) return CommandActionResult(true, "Games with Maya khol rahi hoon.", "maya/games")
            if (lower.contains("study") || lower.contains("पढ़ाई")) return CommandActionResult(true, "Study Mode khol rahi hoon.", "maya/study")

            // Known apps via alias + fallback URL
            val matchedAlias = knownApps.firstOrNull { alias -> alias.keywords.any { lower.contains(it) } }
            if (matchedAlias != null) {
                for (pkg in matchedAlias.packageNames) {
                    val launch = context.packageManager.getLaunchIntentForPackage(pkg)
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        if (launchSafely(context, launch)) {
                            return CommandActionResult(true, "${matchedAlias.displayName} khol rahi hoon!")
                        }
                    }
                }
                if (matchedAlias.fallbackUrl != null) {
                    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(matchedAlias.fallbackUrl)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (launchSafely(context, webIntent)) {
                        return CommandActionResult(true, "${matchedAlias.displayName} browser me khol rahi hoon!")
                    }
                }
                return CommandActionResult(true, "${matchedAlias.displayName} is phone me install nahi mila.")
            }

            // Generic installed app search
            val cleaned = openVerbs.fold(lower) { acc, v -> acc.replace(v, " ") }.trim()
            if (cleaned.length >= 2) {
                val pm = context.packageManager
                val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getInstalledApplications(0)
                }
                val match = apps.firstOrNull {
                    pm.getApplicationLabel(it).toString().lowercase().contains(cleaned)
                }
                if (match != null) {
                    val launch = pm.getLaunchIntentForPackage(match.packageName)
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        if (launchSafely(context, launch)) {
                            return CommandActionResult(true, "${pm.getApplicationLabel(match)} khol rahi hoon!")
                        }
                    }
                }
            }
        }

        return null
    }

    private fun launchSafely(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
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
