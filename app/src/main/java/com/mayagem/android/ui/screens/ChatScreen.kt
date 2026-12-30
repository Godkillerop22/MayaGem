package com.mayagem.android.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.data.ai.ChatMessage
import com.mayagem.android.data.ai.GeminiClient
import com.mayagem.android.data.memory.YaadEntry
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.features.mcp.McpToolInfo
import com.mayagem.android.features.skills.SkillDefinition
import com.mayagem.android.services.MayaForegroundService
import com.mayagem.android.ui.components.MayaTopBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuTextField
import com.mayagem.android.ui.theme.MayaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    settings: MayaSettingsState,
    memories: List<YaadEntry>,
    activeSkills: List<SkillDefinition>,
    mcpTools: List<McpToolInfo>,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gemini = remember { GeminiClient() }
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                role = "maya",
                text = "Namaste ${settings.callByName}! ${settings.helperEmoji} Main MayaGem hoon. Bolo kya kaam hai?"
            )
        )
    }
    var input by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MayaColors.NeuBg)
    ) {
        MayaTopBar(title = "Maya Chat", onBack = onBack, onBellClick = onOpenSettings)

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BadgeChip("Skills: ${activeSkills.size}")
            BadgeChip("MCP: ${mcpTools.size}")
            BadgeChip("Yaadein: ${memories.size}")
            if (settings.subAgentsEnabled) BadgeChip("Sub-agents ON")
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    if (isUser) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp))
                                .background(Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd)))
                                .padding(14.dp)
                        ) {
                            Text(msg.text, color = Color.White, fontSize = 14.sp)
                        }
                    } else {
                        NeuCard(
                            modifier = Modifier.widthIn(max = 300.dp),
                            cornerRadius = 20.dp
                        ) {
                            Text(msg.text, color = MayaColors.TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.clickable { MayaForegroundService.speak(context, msg.text) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MayaColors.BlueEnd, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Suno", color = MayaColors.BlueEnd, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            if (isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MayaColors.BlueEnd)
                        Spacer(Modifier.width(8.dp))
                        Text("Maya soch rahi hai...", color = MayaColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeuTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = "Maya se kuch bhi poochho...",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(MayaColors.BlueStart, MayaColors.BlueEnd)))
                    .clickable(enabled = !isSending && input.isNotBlank()) {
                        val prompt = input.trim()
                        input = ""
                        messages.add(ChatMessage(role = "user", text = prompt))
                        isSending = true
                        scope.launch {
                            val reply = gemini.generateReply(prompt, messages.toList(), settings, memories, activeSkills, mcpTools)
                            if (settings.realisticTypingEnabled && reply.length > 20) {
                                val msgId = java.util.UUID.randomUUID().toString()
                                messages.add(ChatMessage(id = msgId, role = "maya", text = ""))
                                var built = ""
                                for (chunk in reply.chunked(6)) {
                                    built += chunk
                                    val idx = messages.indexOfFirst { it.id == msgId }
                                    if (idx >= 0) messages[idx] = messages[idx].copy(text = built)
                                    delay(settings.typingDelayMs.toLong().coerceIn(10L, 60L))
                                }
                            } else {
                                messages.add(ChatMessage(role = "maya", text = reply))
                            }
                            isSending = false
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun BadgeChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MayaColors.NeuCard)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, fontSize = 11.sp, color = MayaColors.BlueEnd, fontWeight = FontWeight.SemiBold)
    }
}
