package com.mayagem.android.features.automation

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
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
        AppAlias(
            listOf("youtube", "यूट्यूब", "युटुब", "यूटुब", "यू ट्यूब", "yt"),
            listOf("com.google.android.youtube"),
            "https://www.youtube.com",
            "YouTube"
        ),
        AppAlias(
            listOf("instagram", "insta", "इंस्टाग्राम", "इंस्टा", "इंस्ट्राग्राम"),
            listOf("com.instagram.android", "com.instagram.lite"),
            "https://www.instagram.com",
            "Instagram"
        ),
        AppAlias(
            listOf("whatsapp", "व्हाट्सएप", "वाट्सएप", "व्हाट्सऐप", "वॉट्सऐप"),
            listOf("com.whatsapp", "com.whatsapp.w4b"),
            null,
            "WhatsApp"
        ),
        AppAlias(
            listOf("facebook", "fb", "फेसबुक", "फैसबुक"),
            listOf("com.facebook.katana", "com.facebook.lite"),
            "https://m.facebook.com",
            "Facebook"
        ),
        AppAlias(
            listOf("chrome", "क्रोम", "browser", "ब्राउज़र", "ब्राउजर"),
            listOf("com.android.chrome"),
            "https://www.google.com",
            "Chrome"
        ),
        AppAlias(listOf("spotify", "स्पॉटिफाई"), listOf("com.spotify.music"), null, "Spotify"),
        AppAlias(listOf("telegram", "टेलीग्राम"), listOf("org.telegram.messenger"), null, "Telegram"),
        AppAlias(listOf("maps", "map", "मैप", "मैप्स"), listOf("com.google.android.apps.maps"), null, "Google Maps"),
        AppAlias(listOf("gmail", "जीमेल"), listOf("com.google.android.gm"), null, "Gmail"),
        AppAlias(listOf("play store", "playstore", "प्ले स्टोर"), listOf("com.android.vending"), null, "Play Store")
    )

    private val openVerbs = listOf("open", "launch", "start", "kholo", "khol", "chalao", "chalu", "खोलो", "खोल", "चलाओ", "चालू", "ओपन")

    fun tryExecuteLocalCommand(
        context: Context,
        rawInput: String,
        automationManager: AutomationManager? = null
    ): CommandActionResult? {
        val text = rawInput.trim()
        val lower = text.lowercase()

        // 0. Check Custom Automation Rules first
        automationManager?.matchAndExecute(text)?.let { msg ->
            return CommandActionResult(true, msg)
        }

        // 1. Torch / Flashlight
        if (lower.contains("torch on") || lower.contains("flashlight on") || lower.contains("light on") ||
            lower.contains("फ्लैशलाइट ऑन") || lower.contains("टॉर्च ऑन") || lower.contains("टॉर्च जलाओ")) {
            return toggleTorch(context, true)
        }
        if (lower.contains("torch off") || lower.contains("flashlight off") || lower.contains("light off") ||
            lower.contains("फ्लैशलाइट ऑफ") || lower.contains("टॉर्च ऑफ") || lower.contains("टॉर्च बंद")) {
            return toggleTorch(context, false)
        }

        // 2. Accessibility Screen Controls (Next reel/short, Scroll, Back, Home, Tap, Type)
        val acc = MayaAccessibilityService.instance
        if (lower.contains("next reel") || lower.contains("next short") || lower.contains("अगला रील") || lower.contains("आगे बढ़ाओ") || lower.contains("swipe up")) {
            if (acc != null) {
                acc.swipeUpNextReel()
                return CommandActionResult(true, "Agli reel/short par ja rahi hoon.")
            }
            return CommandActionResult(true, "Swipe ke liye Accessibility ON karo.", "settings/accessibility")
        }
        if (lower.contains("previous") || lower.contains("पिछला") || lower.contains("swipe down")) {
            if (acc != null) {
                acc.swipeDownPrev()
                return CommandActionResult(true, "Pichhli video par ja rahi hoon.")
            }
        }
        if (lower == "back" || lower == "वापस जाओ" || lower == "पीछे जाओ") {
            if (acc != null) {
                acc.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                return CommandActionResult(true, "Back kar diya.")
            }
        }
        if (lower == "home" || lower == "होम स्क्रीन") {
            if (acc != null) {
                acc.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
                return CommandActionResult(true, "Home screen par aa gayi.")
            }
        }
        if (lower.startsWith("tap ") || lower.startsWith("click ") || lower.startsWith("टैप ")) {
            val target = text.substringAfter(" ").trim()
            if (acc != null && target.isNotBlank()) {
                val ok = acc.clickNodeByText(target)
                return CommandActionResult(true, if (ok) "'$target' par tap kar diya." else "'$target' screen par nahi mila.")
            }
        }
        if (lower.startsWith("type ") || lower.startsWith("लिखो ")) {
            val toType = text.substringAfter(" ").trim()
            if (acc != null && toType.isNotBlank()) {
                val ok = acc.setTextInEditable(toType)
                return CommandActionResult(true, if (ok) "'$toType' type kar diya." else "Koi text box open nahi mila.")
            }
        }

        // 3. Screen reading
        if (lower.contains("screen padho") || lower.contains("read screen") || lower.contains("screen pe kya") ||
            lower.contains("स्क्रीन पढ़ो") || lower.contains("स्क्रीन पर क्या")) {
            return if (acc == null) {
                CommandActionResult(true, "Accessibility Service band hai. Settings -> Accessibility me 'MayaGem Automation' ON karo.", "settings/accessibility")
            } else {
                val nodes = acc.dumpVisibleText().take(20)
                val summary = if (nodes.isEmpty()) "Screen par koi readable text nahi mila."
                else "Screen par ye dikh raha hai:\n" + nodes.joinToString(" • ")
                CommandActionResult(true, summary)
            }
        }

        // 4. YouTube Shorts direct
        if (lower.contains("shorts") || lower.contains("शॉर्ट्स")) {
            val yt = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            if (yt != null) {
                yt.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                launchSafely(context, yt)
                Handler(Looper.getMainLooper()).postDelayed({
                    MayaAccessibilityService.instance?.let { svc ->
                        if (!svc.clickNodeByText("Shorts")) svc.clickNodeByResourceIdContains("shorts")
                    }
                }, 1500L)
                return CommandActionResult(true, "YouTube Shorts khol rahi hoon!")
            } else {
                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts")).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                launchSafely(context, web)
                return CommandActionResult(true, "YouTube Shorts browser me khol rahi hoon!")
            }
        }

        // 5. Instagram Reels / Messages direct
        if (lower.contains("reels") || lower.contains("रील्स") || lower.contains("रील")) {
            val ig = context.packageManager.getLaunchIntentForPackage("com.instagram.android")
            if (ig != null) {
                ig.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                launchSafely(context, ig)
                Handler(Looper.getMainLooper()).postDelayed({
                    MayaAccessibilityService.instance?.let { svc ->
                        if (!svc.clickNodeByText("Reels")) svc.clickNodeByResourceIdContains("clips_tab")
                    }
                }, 1600L)
                return CommandActionResult(true, "Instagram Reels khol rahi hoon!")
            }
        }

        // 6. Camera
        if ((lower.contains("camera") || lower.contains("कैमरा")) && openVerbs.any { lower.contains(it) }) {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            if (launchSafely(context, intent)) return CommandActionResult(true, "Camera khol rahi hoon.")
        }

        // 7. Browser URL / Search
        if (lower.startsWith("search ") || lower.startsWith("google ") || lower.contains("गूगल करो")) {
            val q = text.replace(Regex("(?i)search|google|गूगल|करो"), " ").trim()
            if (q.isNotBlank()) {
                val url = "https://www.google.com/search?q=" + URLEncoder.encode(q, "UTF-8")
                launchSafely(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                return CommandActionResult(true, "Google par '$q' search kar rahi hoon.")
            }
        }

        // 8. YouTube search
        if ((lower.contains("youtube") || lower.contains("यूट्यूब") || lower.contains("युटुब")) &&
            (lower.contains("play") || lower.contains("search") || lower.contains("chalao") || lower.contains("चलाओ") || lower.contains("ढूंढो"))) {
            val query = text
                .replace(Regex("(?i)youtube|यूट्यूब|युटुब|यू ट्यूब|play|search|chalao|kholo|par|pe|on|चलाओ|खोलो|पर|सर्च|करो"), " ")
                .trim()
            if (query.isNotBlank()) {
                val encoded = URLEncoder.encode(query, "UTF-8")
                launchSafely(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                return CommandActionResult(true, "YouTube par '$query' chala rahi hoon.")
            }
        }

        // 9. Call number
        if (lower.startsWith("call ") || lower.contains("कॉल करो")) {
            val digits = text.filter { it.isDigit() || it == '+' }
            if (digits.length >= 3) {
                launchSafely(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                return CommandActionResult(true, "$digits par dialer khol rahi hoon.")
            }
        }

        // 10. Set Alarm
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

        // 11. Internal MayaGem screens & Known Apps + Installed Apps
        if (openVerbs.any { lower.contains(it) } || knownApps.any { alias -> alias.keywords.any { lower.contains(it) } }) {
            if (lower.contains("automation") || lower.contains("ऑटोमेशन")) return CommandActionResult(true, "Automation Hub khol rahi hoon.", "hub/automation")
            if (lower.contains("maya settings") || lower == "settings" || lower == "सेटिंग्स खोलो") return CommandActionResult(true, "Settings khol rahi hoon.", "settings")
            if (lower.contains("craft") || lower.contains("क्राफ्ट")) return CommandActionResult(true, "Craft Anything Studio khol rahi hoon.", "hub/craft")
            if (lower.contains("mcp")) return CommandActionResult(true, "MCP Hub khol rahi hoon.", "hub/mcp")
            if (lower.contains("skill") || lower.contains("स्किल")) return CommandActionResult(true, "Skills Engine khol rahi hoon.", "hub/skills")
            if (lower.contains("rea") || lower.contains("scan")) return CommandActionResult(true, "REA Inspector khol rahi hoon.", "hub/rea")
            if (lower.contains("game") || lower.contains("गेम")) return CommandActionResult(true, "Games with Maya khol rahi hoon.", "maya/games")
            if (lower.contains("study") || lower.contains("पढ़ाई")) return CommandActionResult(true, "Study Mode khol rahi hoon.", "maya/study")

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
                    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(matchedAlias.fallbackUrl)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    if (launchSafely(context, webIntent)) {
                        return CommandActionResult(true, "${matchedAlias.displayName} browser me khol rahi hoon!")
                    }
                }
                return CommandActionResult(true, "${matchedAlias.displayName} is phone me install nahi mila.")
            }

            val cleaned = openVerbs.fold(lower) { accStr, v -> accStr.replace(v, " ") }.trim()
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
