package com.mayagem.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.services.MayaAccessibilityService
import com.mayagem.android.ui.components.CosmicOrbCanvas
import com.mayagem.android.ui.components.MayaBottomBar
import com.mayagem.android.ui.theme.MayaColors

@Composable
fun HomeScreen(
    settings: MayaSettingsState,
    mcpCount: Int,
    skillsCount: Int,
    isListening: Boolean,
    onMicClick: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenChat: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCraft: () -> Unit,
    onOpenMcp: () -> Unit,
    onOpenSkills: () -> Unit,
    onOpenRea: () -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MayaColors.CosmicBgTop, MayaColors.CosmicBgBottom)))
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MAYA", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                    Text("${settings.helperEmoji} ${settings.activeChehra} • ${settings.callByName}", color = MayaColors.CosmicCyan, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White)
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clickable(onClick = onMicClick),
                contentAlignment = Alignment.Center
            ) {
                CosmicOrbCanvas(modifier = Modifier.fillMaxSize(), isSpeaking = isListening)
            }

            Text(
                text = "Orb ya neeche Mic par tap karo — bolo ya poochho",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 13.sp
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusPill(
                    label = if (MayaAccessibilityService.isRunning()) "Accessibility ON" else "Accessibility OFF",
                    active = MayaAccessibilityService.isRunning(),
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    label = if (settings.eventAnnouncementsMaster) "Events ON" else "Events OFF",
                    active = settings.eventAnnouncementsMaster,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    label = if (settings.voiceGuardianEnabled) "Guardian ON" else "Guardian OFF",
                    active = settings.voiceGuardianEnabled,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("Maya Chat", "Text, Mic & Files", Icons.Rounded.Chat, Modifier.weight(1f), onOpenChat)
                ActionTile("Craft Anything", "AI Mini-Apps", Icons.Rounded.AutoAwesome, Modifier.weight(1f), onOpenCraft)
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("MCP Hub", "$mcpCount servers", Icons.Rounded.Hub, Modifier.weight(1f), onOpenMcp)
                ActionTile("Skills", "$skillsCount active", Icons.Rounded.Extension, Modifier.weight(1f), onOpenSkills)
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("REA Inspector", "APK & Device", Icons.Rounded.Security, Modifier.weight(1f), onOpenRea)
                ActionTile("All Settings", "86-Screen Suite", Icons.Rounded.Build, Modifier.weight(1f), onOpenSettings)
            }
        }

        MayaBottomBar(
            currentRoute = "home",
            isListening = isListening,
            onNavigate = onNavigate,
            onMicClick = onMicClick
        )
    }
}

@Composable
private fun StatusPill(label: String, active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) MayaColors.CosmicCyan.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (active) MayaColors.CosmicCyan.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) MayaColors.CosmicCyan else Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF121C36))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MayaColors.CosmicCyan, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
    }
}
