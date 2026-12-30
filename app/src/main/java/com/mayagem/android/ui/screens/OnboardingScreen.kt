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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.ui.components.CosmicOrbCanvas
import com.mayagem.android.ui.theme.MayaColors

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MayaColors.CosmicBgTop, MayaColors.CosmicBgBottom)))
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chhodo",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 15.sp,
                modifier = Modifier.clickable { onFinish() }.padding(8.dp)
            )
            Text(
                text = "${page + 1} / 4",
                color = MayaColors.CosmicCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clickable { if (page < 3) page++ else onFinish() },
                contentAlignment = Alignment.Center
            ) {
                CosmicOrbCanvas(modifier = Modifier.fillMaxSize(), isSpeaking = page == 1)

                if (page == 2) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            CapabilityChip(Icons.Rounded.Call, "Call")
                            CapabilityChip(Icons.Rounded.Chat, "WhatsApp")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            CapabilityChip(Icons.Rounded.PlayArrow, "YouTube")
                            CapabilityChip(Icons.Rounded.TouchApp, "Phone chalana")
                            CapabilityChip(Icons.Rounded.Alarm, "Alarm")
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            val title = when (page) {
                0 -> "Roshni ko chhuo"
                1 -> "Tum"
                2 -> "Sab kuch ek awaaz me"
                else -> "MayaGem"
            }
            val desc = when (page) {
                0 -> "Neural mesh ko tap karo — apni personal AI assistant jagao."
                1 -> "Jo tumhare phone, kaam aur yaadon ko samajhti hai."
                2 -> "Call, WhatsApp, YouTube, MCP, Skills, Craft Anything aur REA — sab ready."
                else -> "Chalo shuru karte hain."
            }

            Text(
                text = title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = desc,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == page) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (idx == page) MayaColors.CosmicGold else Color.White.copy(alpha = 0.3f))
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd)))
                    .clickable { if (page < 3) page++ else onFinish() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (page < 3) "Aage badho" else "MayaGem Shuru Karo",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CapabilityChip(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFF0F1D3A).copy(alpha = 0.85f))
                .border(1.dp, MayaColors.CosmicCyan.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MayaColors.CosmicCyan, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 11.sp)
    }
}
