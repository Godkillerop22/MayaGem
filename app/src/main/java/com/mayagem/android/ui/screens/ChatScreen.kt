package com.mayagem.android.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.data.ai.ChatAttachment
import com.mayagem.android.data.ai.ChatMessage
import com.mayagem.android.data.ai.GeminiClient
import com.mayagem.android.data.memory.YaadEntry
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.features.automation.MayaCommandRouter
import com.mayagem.android.features.mcp.McpToolInfo
import com.mayagem.android.features.skills.SkillDefinition
import com.mayagem.android.services.MayaForegroundService
import com.mayagem.android.ui.components.MayaBottomBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuCircleButton
import com.mayagem.android.ui.theme.MayaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    settings: MayaSettingsState,
    memories: List<YaadEntry>,
    activeSkills: List<SkillDefinition>,
    mcpTools: List<McpToolInfo>,
    isListening: Boolean,
    voicePromptToSend: String?,
    onVoicePromptConsumed: () -> Unit,
    onMicClick: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDrawer: () -> Unit = onOpenSettings,
    onOpenEventTriggers: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gemini = remember { GeminiClient() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var attachment by remember { mutableStateOf<ChatAttachment?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                var name = "attached_file"
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) name = c.getString(idx)
                }
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    if (mime.startsWith("text/") || name.endsWith(".md") || name.endsWith(".txt") || name.endsWith(".json")) {
                        attachment = ChatAttachment(name = name, mimeType = mime, textContent = bytes.decodeToString())
                    } else {
                        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                        attachment = ChatAttachment(name = name, mimeType = mime, base64Data = b64)
                    }
                }
            }
        }
    }

    fun sendPrompt(rawPrompt: String, speakReply: Boolean = false) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank() && attachment == null) return
        val currentAtt = attachment
        attachment = null
        messages.add(ChatMessage(role = "user", text = prompt.ifBlank { "Attached: ${currentAtt?.name}" }, attachmentName = currentAtt?.name))
        isSending = true

        scope.launch {
            val localCmd = MayaCommandRouter.tryExecuteLocalCommand(context, prompt)
            if (localCmd != null && localCmd.handled) {
                messages.add(ChatMessage(role = "maya", text = localCmd.reply, toolUsed = "LocalRouter"))
                if (speakReply) MayaForegroundService.speak(context, localCmd.reply)
                isSending = false
                if (localCmd.navigateTo != null) onNavigate(localCmd.navigateTo)
                return@launch
            }

            val reply = gemini.generateReply(prompt, messages.toList(), settings, memories, activeSkills, mcpTools, currentAtt)
            if (settings.realisticTypingEnabled && reply.length > 20) {
                val msgId = java.util.UUID.randomUUID().toString()
                messages.add(ChatMessage(id = msgId, role = "maya", text = ""))
                var built = ""
                for (chunk in reply.chunked(8)) {
                    built += chunk
                    val idx = messages.indexOfFirst { it.id == msgId }
                    if (idx >= 0) messages[idx] = messages[idx].copy(text = built)
                    delay(settings.typingDelayMs.toLong().coerceIn(8L, 45L))
                }
            } else {
                messages.add(ChatMessage(role = "maya", text = reply))
            }
            if (speakReply) MayaForegroundService.speak(context, reply.take(300))
            isSending = false
        }
    }

    LaunchedEffect(voicePromptToSend) {
        if (!voicePromptToSend.isNullOrBlank()) {
            val p = voicePromptToSend
            onVoicePromptConsumed()
            sendPrompt(p, speakReply = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MayaColors.NeuBg)
    ) {
        // Top Bar matching 032.jpg & 12-11-25-00.jpg
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NeuCircleButton(icon = Icons.Rounded.Menu, onClick = onOpenDrawer)
            Text(
                text = "Chat",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MayaColors.TextPrimary,
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp)
            )
            NeuCircleButton(icon = Icons.Rounded.Notifications, onClick = onOpenEventTriggers)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "● Maya live hai • ${settings.persona}",
                fontSize = 12.5.sp,
                color = MayaColors.GreenDot,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (messages.isNotEmpty()) {
                    Text(
                        text = "🗑 Clear",
                        fontSize = 12.sp,
                        color = MayaColors.TextSecondary,
                        modifier = Modifier.clickable { messages.clear() }
                    )
                }
                Text(
                    text = "History (${messages.size})",
                    fontSize = 12.sp,
                    color = MayaColors.BlueEnd,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.ChatBubble,
                        contentDescription = null,
                        tint = MayaColors.TextSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Maya se kuchh bhi poochho —\ntext likho, mic se bolo, ya image / PDF / .md file bhejo.",
                        color = MayaColors.TextSecondary,
                        fontSize = 14.5.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp),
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
                                Column {
                                    if (!msg.attachmentName.isNullOrBlank()) {
                                        Text("📎 ${msg.attachmentName}", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    Text(msg.text, color = Color.White, fontSize = 14.sp)
                                }
                            }
                        } else {
                            NeuCard(
                                modifier = Modifier.widthIn(max = 300.dp),
                                cornerRadius = 20.dp
                            ) {
                                if (!msg.toolUsed.isNullOrBlank()) {
                                    Text("⚡ ${msg.toolUsed}", fontSize = 11.sp, color = MayaColors.BlueEnd, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                }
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
        }

        if (attachment != null) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MayaColors.NeuCard)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📎 ${attachment!!.name}", fontSize = 12.sp, color = MayaColors.BlueEnd, modifier = Modifier.weight(1f))
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Remove",
                    tint = MayaColors.TextSecondary,
                    modifier = Modifier.size(16.dp).clickable { attachment = null }
                )
            }
        }

        // Input Pill matching 032.jpg (Paperclip + TextInput + Send)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .shadow(6.dp, RoundedCornerShape(28.dp), ambientColor = MayaColors.NeuShadowDark, spotColor = MayaColors.NeuShadowDark)
                .clip(RoundedCornerShape(28.dp))
                .background(MayaColors.NeuInset.copy(alpha = 0.78f))
                .border(1.dp, MayaColors.NeuShadowLight, RoundedCornerShape(28.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.AttachFile,
                contentDescription = "Attach",
                tint = MayaColors.TextSecondary,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { filePicker.launch(arrayOf("image/*", "application/pdf", "text/*")) }
                    .padding(6.dp)
            )
            Spacer(Modifier.width(6.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (input.isEmpty()) {
                    Text("Maya se kuchh bhi poochho...", color = MayaColors.TextSecondary.copy(alpha = 0.75f), fontSize = 14.sp)
                }
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = TextStyle(color = MayaColors.TextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(MayaColors.BlueEnd),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.width(6.dp))
            NeuCircleButton(
                icon = Icons.AutoMirrored.Rounded.Send,
                size = 38.dp,
                tint = if (input.isNotBlank() || attachment != null) MayaColors.BlueEnd else MayaColors.TextSecondary,
                onClick = {
                    if (!isSending) {
                        val p = input
                        input = ""
                        sendPrompt(p, speakReply = false)
                    }
                }
            )
        }

        MayaBottomBar(
            currentRoute = "chat",
            isListening = isListening,
            onNavigate = onNavigate,
            onMicClick = onMicClick
        )
    }
}
