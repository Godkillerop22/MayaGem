package com.mayagem.android.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.services.MayaAccessibilityService
import com.mayagem.android.services.MayaNotificationListener
import com.mayagem.android.ui.components.InfoDotBanner
import com.mayagem.android.ui.components.MayaTopBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuPillButton
import com.mayagem.android.ui.components.NeuSectionHeader
import com.mayagem.android.ui.components.NeuTextField
import com.mayagem.android.ui.components.NeuToggleRow
import com.mayagem.android.ui.theme.MayaColors

@Composable
fun EventTriggersScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Event triggers", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Campaign, "Announcements", "Phone me kuch hota hai to Maya khud bata deti hai")
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow(
                        "Event announcements",
                        "Master switch — off matlab wo inme se kuch bhi kabhi nahi batayegi",
                        settings.eventAnnouncementsMaster
                    ) { v -> onUpdate { it.copy(eventAnnouncementsMaster = v) } }
                    NeuToggleRow(
                        "Maya so rahi ho tab bhi bole",
                        "Jab koi session live nahi, tab phone ki apni awaaz use karti hai.",
                        settings.speakWhenSleeping
                    ) { v -> onUpdate { it.copy(speakWhenSleeping = v) } }
                    NeuToggleRow(
                        "Silent pe bhi bole",
                        "Silent mode aur Do Not Disturb ko ignore karo.",
                        settings.speakOnSilentDnd
                    ) { v -> onUpdate { it.copy(speakOnSilentDnd = v) } }
                    Spacer(Modifier.height(8.dp))
                    InfoDotBanner("Ye sirf ye badalta hai ki Maya kya bolti hai. Yahan se phone ki koi setting nahi badalti.")
                }
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Bluetooth, "Headphones aur Bluetooth")
                    Spacer(Modifier.height(8.dp))
                    NeuToggleRow("Headphones lage", null, settings.announceHeadphonesPlug) { v -> onUpdate { it.copy(announceHeadphonesPlug = v) } }
                    NeuToggleRow("Headphones nikle", null, settings.announceHeadphonesUnplug) { v -> onUpdate { it.copy(announceHeadphonesUnplug = v) } }
                    NeuToggleRow("Bluetooth device connect hua", null, settings.announceBtConnect) { v -> onUpdate { it.copy(announceBtConnect = v) } }
                    NeuToggleRow("Bluetooth device disconnect hua", null, settings.announceBtDisconnect) { v -> onUpdate { it.copy(announceBtDisconnect = v) } }
                }
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Wifi, "Network")
                    Spacer(Modifier.height(8.dp))
                    NeuToggleRow("Wi-Fi connect hua", "Default me off", settings.announceWifiConnect) { v -> onUpdate { it.copy(announceWifiConnect = v) } }
                    NeuToggleRow("Wi-Fi chala gaya", "Default me off", settings.announceWifiDisconnect) { v -> onUpdate { it.copy(announceWifiDisconnect = v) } }
                    NeuToggleRow("Airplane mode on", null, settings.announceAirplaneOn) { v -> onUpdate { it.copy(announceAirplaneOn = v) } }
                    NeuToggleRow("Airplane mode off", null, settings.announceAirplaneOff) { v -> onUpdate { it.copy(announceAirplaneOff = v) } }
                }
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.BatteryChargingFull, "Power aur battery")
                    Spacer(Modifier.height(8.dp))
                    NeuToggleRow("Charger laga", null, settings.announceChargerPlug) { v -> onUpdate { it.copy(announceChargerPlug = v) } }
                    NeuToggleRow("Charger nikla", null, settings.announceChargerUnplug) { v -> onUpdate { it.copy(announceChargerUnplug = v) } }
                    NeuToggleRow("Battery full", null, settings.announceBatteryFull) { v -> onUpdate { it.copy(announceBatteryFull = v) } }
                    NeuToggleRow("Battery low (20%)", "Har discharge me ek baar", settings.announceBatteryLow20) { v -> onUpdate { it.copy(announceBatteryLow20 = v) } }
                    NeuToggleRow("Battery critical (10%)", "Har discharge me ek baar", settings.announceBatteryCritical10) { v -> onUpdate { it.copy(announceBatteryCritical10 = v) } }
                    NeuToggleRow("Battery saver on", null, settings.announceBatterySaverOn) { v -> onUpdate { it.copy(announceBatterySaverOn = v) } }
                    NeuToggleRow("Battery saver off", null, settings.announceBatterySaverOff) { v -> onUpdate { it.copy(announceBatterySaverOff = v) } }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun SocialMediaScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Social media", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Share, "Tumhara handle", "Posters ke neeche likha jata hai")
                    Spacer(Modifier.height(8.dp))
                    InfoDotBanner("Ise khaali chhodo to posters pe koi watermark nahi aayega.")
                    Spacer(Modifier.height(8.dp))
                    NeuTextField(settings.socialHandle, { v -> onUpdate { it.copy(socialHandle = v) } }, "@tumhara_naam")
                }
            }
            item {
                NeuCard {
                    Text("Posts kahan jayenge", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeuPillButton(
                            "Instagram",
                            onClick = { onUpdate { it.copy(defaultSocialPlatform = "Instagram") } },
                            primary = settings.defaultSocialPlatform == "Instagram",
                            modifier = Modifier.weight(1f)
                        )
                        NeuPillButton(
                            "Facebook",
                            onClick = { onUpdate { it.copy(defaultSocialPlatform = "Facebook") } },
                            primary = settings.defaultSocialPlatform == "Facebook",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Caption ka andaaz", fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.captionStyle, { v -> onUpdate { it.copy(captionStyle = v) } }, "jaise funny, seedha simple")
                }
            }
            item {
                NeuCard {
                    InfoDotBanner("Har subah Maya tumhare interests par ek 9:16 quote poster banati hai.")
                    Spacer(Modifier.height(8.dp))
                    NeuToggleRow("Daily story", if (settings.dailyStoryEnabled) "On" else "Off", settings.dailyStoryEnabled) { v ->
                        onUpdate { it.copy(dailyStoryEnabled = v) }
                    }
                    NeuToggleRow(
                        "Auto-post (Mere liye post kar do)",
                        "Bina puche publish — daily story aur scheduled posts",
                        settings.socialAutoPost
                    ) { v -> onUpdate { it.copy(socialAutoPost = v) } }
                }
            }
        }
    }
}

@Composable
fun BehaviourScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Behaviour", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Tune, "Screen pe", "Dusre apps chalate waqt Maya kahan dikhe")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Bottom Edge", "Floating Orb", "Top Pill").forEach { pos ->
                            NeuPillButton(
                                pos,
                                onClick = { onUpdate { it.copy(overlayPosition = pos) } },
                                primary = settings.overlayPosition == pos,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            item {
                NeuCard {
                    Text("Naam se bulana", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    NeuTextField(settings.callByName, { v -> onUpdate { it.copy(callByName = v) } }, "Tumhara naam")
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("Startup (Boot par shuru)", "Phone restart ke baad Maya service chalu rahe", settings.startOnBoot) { v ->
                        onUpdate { it.copy(startOnBoot = v) }
                    }
                    NeuToggleRow("Terminal integration", "Termux / shell commands allow karo", settings.terminalEnabled) { v ->
                        onUpdate { it.copy(terminalEnabled = v) }
                    }
                    NeuToggleRow("Phone se phone file (TapSend)", "NFC / local transfer ready rakho", settings.tapSendEnabled) { v ->
                        onUpdate { it.copy(tapSendEnabled = v) }
                    }
                }
            }
        }
    }
}

@Composable
fun AccessibilityScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val running = MayaAccessibilityService.isRunning()
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Accessibility", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.AccessibilityNew, "MayaGem Automation Service", if (running) "Status: Active" else "Status: Off")
                    Spacer(Modifier.height(10.dp))
                    InfoDotBanner("WhatsApp/YouTube control aur screen reading ke liye Android Accessibility me 'MayaGem Automation' on karo.")
                    Spacer(Modifier.height(12.dp))
                    NeuPillButton("Accessibility Settings Kholo", onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }, modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                NeuCard {
                    Text("BAAR BAAR BAND HO RAHI HAI?", fontWeight = FontWeight.Bold, color = MayaColors.RedDot, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "1. App info me 'Unrestricted battery' select karo.\n2. Recent apps me MayaGem ko lock karo.\n3. Restricted settings allow karo (Android 13+).",
                        fontSize = 13.sp,
                        color = MayaColors.TextSecondary,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val micOk = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    val overlayOk = Settings.canDrawOverlays(context)
    val pm = context.getSystemService(PowerManager::class.java)
    val batteryOk = pm?.isIgnoringBatteryOptimizations(context.packageName) == true

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Permissions", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeuCard {
                    Text("Microphone", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Text(if (micOk) "Allowed" else "Permission chahiye", color = if (micOk) MayaColors.GreenDot else MayaColors.RedDot, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("App Permissions Kholo", onClick = {
                        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
                    })
                }
            }
            item {
                NeuCard {
                    Text("Accessibility service", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Text("For WhatsApp/YouTube control and screen reading.", fontSize = 12.sp, color = MayaColors.TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton(if (MayaAccessibilityService.isRunning()) "Allowed" else "Allow karo", onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    })
                }
            }
            item {
                NeuCard {
                    Text("Battery — optimization nahi", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Text(if (batteryOk) "Chhoot mili" else "Optimization active hai", color = MayaColors.BlueEnd, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("Battery Settings", onClick = {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    })
                }
            }
            item {
                NeuCard {
                    Text("Dusre apps ke upar dikhna", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Text(if (overlayOk) "Allowed" else "Not allowed", color = MayaColors.BlueEnd, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("Overlay Allow Karo", onClick = {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                    })
                }
            }
            item {
                NeuCard {
                    Text("Notification Listener", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Text(if (MayaNotificationListener.isConnected) "Connected" else "Disconnected", color = MayaColors.BlueEnd, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("Notification Access", onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Notifications", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                NeuSectionHeader(Icons.Rounded.Notifications, "Notification Intelligence")
                Spacer(Modifier.height(10.dp))
                NeuToggleRow("Notifications padh ke sunao", "Nayi notification aane par Maya aloud padhegi", settings.readNotificationsAloud) { v ->
                    onUpdate { it.copy(readNotificationsAloud = v) }
                }
                NeuToggleRow("Smart summary", "Spam chhod ke sirf important notifications summarize karo", settings.smartSummaryNotifications) { v ->
                    onUpdate { it.copy(smartSummaryNotifications = v) }
                }
            }
        }
    }
}
