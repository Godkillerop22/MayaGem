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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.ui.components.MayaTopBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuSectionHeader
import com.mayagem.android.ui.components.NeuTextField
import com.mayagem.android.ui.theme.MayaColors

data class SettingsNavItem(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

@Composable
fun SettingsHubScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }

    val itemsList = remember {
        listOf(
            SettingsNavItem("settings/personal", "Personal & Gemini Key", "API key, Music, YouTube", Icons.Rounded.Key),
            SettingsNavItem("maya/persona", "Persona", "Maya, Friday, Venom, Jarvis, Asuka", Icons.Rounded.Face),
            SettingsNavItem("settings/theme", "Theme & Appearance", "Orb vs 3D character, Dark Cosmic, Helper emoji", Icons.Rounded.Palette),
            SettingsNavItem("settings/chehre", "Chehre", "Maya personalities & avatar faces", Icons.Rounded.Face),
            SettingsNavItem("settings/behaviour", "Behaviour", "Screen pe, Naam se bulana, Startup, Terminal", Icons.Rounded.Tune),
            SettingsNavItem("maya/driving", "Calls & Driving Mode", "Incoming calls, Loudspeaker & Auto-reply SMS", Icons.Rounded.PhoneAndroid),
            SettingsNavItem("maya/study", "Study Mode", "Focus timer, Pomodoro breaks & call silence", Icons.Rounded.Psychology),
            SettingsNavItem("maya/games", "Games with Maya", "Ludo, Chess, Saanp, Carrom", Icons.Rounded.Extension),
            SettingsNavItem("settings/voice_engine", "Voice Engine", "TTS speed, pitch, Wake word, Barge-in AEC", Icons.Rounded.RecordVoiceOver),
            SettingsNavItem("settings/voice_guardian", "Voice Guardian", "Owner awaaz enroll & test", Icons.Rounded.VerifiedUser),
            SettingsNavItem("settings/event_triggers", "Event Triggers", "Battery, Charger, Headphones, BT, Network", Icons.Rounded.Campaign),
            SettingsNavItem("settings/social_media", "Social Media", "Handle, Daily story 9:16, Auto-post", Icons.Rounded.Share),
            SettingsNavItem("settings/yaadein", "Yaadein (Memory)", "Maya jo tumhare baare me yaad rakhti hai", Icons.Rounded.Psychology),
            SettingsNavItem("settings/sub_agents", "Sub-agents & Typing", "Parallel agents & Realistic typing", Icons.Rounded.SmartToy),
            SettingsNavItem("settings/groups_reports", "Groups & Report Formats", "WhatsApp group guard & {templates}", Icons.Rounded.Group),
            SettingsNavItem("settings/connectors", "Connectors & Cloud", "Google Drive, GitHub, Vercel, Notion, Telegram, Todoist", Icons.Rounded.Hub),
            SettingsNavItem("settings/email_messages", "Email & Messages", "Email, WhatsApp & SMS reading", Icons.Rounded.Mail),
            SettingsNavItem("settings/optional_apis", "Optional APIs", "Maps/Places, Web Search, Image Gen", Icons.Rounded.AutoAwesome),
            SettingsNavItem("settings/notifications", "Notifications", "Read aloud & smart summary", Icons.Rounded.Notifications),
            SettingsNavItem("settings/accessibility", "Accessibility", "WhatsApp/YouTube control & screen reading", Icons.Rounded.AccessibilityNew),
            SettingsNavItem("settings/permissions", "Permissions", "Mic, Overlay, Battery, Screen capture", Icons.Rounded.Security),
            SettingsNavItem("maya/facelock", "Face Lock aur Watchman", "1/5 min timeout, intruder photo, Touch Guard", Icons.Rounded.Lock),
            SettingsNavItem("maya/pattern", "Pattern aur PIN Calibrator", "3x3 dot grid position, size & speed", Icons.Rounded.Lock),
            SettingsNavItem("settings/app_lock", "App Lock & Privacy", "Screen lock, Pattern, PIN, Touch Guard", Icons.Rounded.Lock),
            SettingsNavItem("settings/sos_khoya", "Emergency SOS & Khoya Phone", "SOS contact & Find lost phone", Icons.Rounded.Sos),
            SettingsNavItem("settings/secret", "Secret Settings", "Hidden vault & developer debug logs", Icons.Rounded.PhoneAndroid),
            SettingsNavItem("maya/rules", "Maya ke rules", "Custom system rules for Maya", Icons.Rounded.Security),
            SettingsNavItem("maya/pc_relay", "PC ⇄ Phone", "Relay bridge pairing", Icons.Rounded.Hub),
            SettingsNavItem("settings/battery_saver", "Battery Saver", "Power profile & low-battery pause", Icons.Rounded.BatteryChargingFull),
            SettingsNavItem("settings/backup_restore", "Backup aur Restore", "Export/Import JSON bundle", Icons.Rounded.Backup),
            SettingsNavItem("maya/about", "About & Language", "Hinglish, English, Hindi, Bengali, Urdu, Nepali", Icons.Rounded.Extension),
            SettingsNavItem("maya/privacy", "Privacy Policy", "On-device privacy guarantees", Icons.Rounded.Security),
            SettingsNavItem("settings/advanced", "Advanced", "Reset, diagnostics & REA/MCP/Skills links", Icons.Rounded.Extension)
        )
    }

    val filtered = itemsList.filter {
        search.isBlank() || it.title.contains(search, true) || it.subtitle.contains(search, true)
    }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar(title = "Settings", onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            NeuTextField(search, { search = it }, "Setting search karo...")
            Spacer(Modifier.height(12.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.route }) { item ->
                NeuCard(onClick = { onNavigate(item.route) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            NeuSectionHeader(item.icon, item.title, item.subtitle)
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MayaColors.TextSecondary
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
