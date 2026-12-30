package com.mayagem.android.data.ai

import com.mayagem.android.data.memory.YaadEntry
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.features.mcp.McpToolInfo
import com.mayagem.android.features.skills.SkillDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class ChatAttachment(
    val name: String,
    val mimeType: String,
    val base64Data: String? = null,
    val textContent: String? = null
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: String, // "user" or "maya"
    val text: String,
    val attachmentName: String? = null,
    val toolUsed: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

class GeminiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun generateReply(
        userPrompt: String,
        history: List<ChatMessage>,
        settings: MayaSettingsState,
        memories: List<YaadEntry>,
        activeSkills: List<SkillDefinition>,
        mcpTools: List<McpToolInfo>,
        attachment: ChatAttachment? = null
    ): String = withContext(Dispatchers.IO) {
        val apiKey = settings.geminiApiKey.trim()
        if (apiKey.isEmpty()) {
            return@withContext buildOfflineSmartReply(userPrompt, settings, activeSkills, mcpTools, attachment)
        }

        val systemPrompt = buildString {
            appendLine("Tu MayaGem hai (${settings.activeChehra}), ek smart Hinglish Android AI assistant.")
            appendLine("User ka naam: ${settings.callByName}. Tone: helpful, natural Hinglish, concise aur action-oriented.")
            if (memories.isNotEmpty()) {
                appendLine("\n[Yaadein / User Memory]:")
                memories.take(10).forEach { appendLine("- ${it.title}: ${it.content}") }
            }
            if (activeSkills.isNotEmpty()) {
                appendLine("\n[Active Skills]:")
                activeSkills.forEach { appendLine("- ${it.name}: ${it.instructions}") }
            }
            if (mcpTools.isNotEmpty()) {
                appendLine("\n[Available MCP Tools]:")
                mcpTools.take(15).forEach { appendLine("- ${it.serverName}/${it.name}: ${it.description}") }
            }
        }

        val finalUserText = buildString {
            append(userPrompt)
            if (attachment?.textContent != null) {
                appendLine("\n\n[Attached File: ${attachment.name}]")
                append(attachment.textContent.take(8000))
            }
        }

        val contentsArray = buildJsonObject {
            putJsonObject("system_instruction") {
                putJsonArray("parts") {
                    addJsonObject { put("text", systemPrompt) }
                }
            }
            putJsonArray("contents") {
                history.takeLast(10).forEach { msg ->
                    addJsonObject {
                        put("role", if (msg.role == "user") "user" else "model")
                        putJsonArray("parts") {
                            addJsonObject { put("text", msg.text) }
                        }
                    }
                }
                addJsonObject {
                    put("role", "user")
                    putJsonArray("parts") {
                        addJsonObject { put("text", finalUserText) }
                        if (attachment?.base64Data != null) {
                            addJsonObject {
                                putJsonObject("inline_data") {
                                    put("mime_type", attachment.mimeType)
                                    put("data", attachment.base64Data)
                                }
                            }
                        }
                    }
                }
            }
        }

        val model = settings.geminiModel.ifBlank { "gemini-2.5-flash" }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val body = contentsArray.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(url).post(body).build()

        runCatching {
            client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@use "Gemini API error (${resp.code}): ${raw.take(220)}"
                }
                val root = json.parseToJsonElement(raw).jsonObject
                val candidates: JsonArray? = root["candidates"]?.jsonArray
                val text = candidates?.firstOrNull()?.jsonObject
                    ?.get("content")?.jsonObject
                    ?.get("parts")?.jsonArray
                    ?.firstOrNull()?.jsonObject
                    ?.get("text")?.jsonPrimitive?.content
                text ?: "Response khali aaya. API key ya model check karo."
            }
        }.getOrElse { e ->
            "Network error: ${e.message ?: "Unknown"}"
        }
    }

    suspend fun craftHtmlApp(prompt: String, apiKey: String, model: String): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext defaultCraftedHtml(prompt)
        }
        val sys = "You are Craft Anything inside MayaGem. Output ONLY a complete, self-contained single-file HTML5 document with inline CSS and JS that fulfills the user request. You can call window.MayaBridge?.speak(text) or window.MayaBridge?.toast(text) for native Android TTS/Toast. No markdown fences, no explanation."
        val payload = buildJsonObject {
            putJsonObject("system_instruction") {
                putJsonArray("parts") { addJsonObject { put("text", sys) } }
            }
            putJsonArray("contents") {
                addJsonObject {
                    put("role", "user")
                    putJsonArray("parts") { addJsonObject { put("text", prompt) } }
                }
            }
        }
        val m = model.ifBlank { "gemini-2.5-flash" }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$m:generateContent?key=${apiKey.trim()}"
        val req = Request.Builder().url(url)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        runCatching {
            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) return@use defaultCraftedHtml(prompt)
                val root = json.parseToJsonElement(raw).jsonObject
                val text = root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
                    ?.get("content")?.jsonObject?.get("parts")?.jsonArray
                    ?.firstOrNull()?.jsonObject?.get("text")?.jsonPrimitive?.content
                text?.removePrefix("```html")?.removePrefix("```")?.removeSuffix("```")?.trim()
                    ?: defaultCraftedHtml(prompt)
            }
        }.getOrElse { defaultCraftedHtml(prompt) }
    }

    private fun buildOfflineSmartReply(
        prompt: String,
        settings: MayaSettingsState,
        skills: List<SkillDefinition>,
        mcpTools: List<McpToolInfo>,
        attachment: ChatAttachment?
    ): String {
        return buildString {
            appendLine("Hey ${settings.callByName}! Abhi Gemini API key set nahi hai, isliye local mode active hai.")
            appendLine("Tip: 'torch on', 'youtube lofi', 'open settings', 'screen padho' jaise commands bina API key ke bhi chalte hain!")
            if (attachment != null) appendLine("Attached: ${attachment.name}")
            appendLine("Active Skills: ${skills.size} | MCP Tools: ${mcpTools.size}")
            append("Settings -> Personal & Gemini Key me key daalo to full AI + Multimodal Vision live ho jayega.")
        }
    }

    private fun defaultCraftedHtml(title: String): String = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          body { font-family: system-ui, sans-serif; background: #E8EEF5; color: #1E293B; margin: 0; padding: 20px; }
          .card { background: #E8EEF5; border-radius: 22px; padding: 20px; box-shadow: 8px 8px 16px #C8D2E0, -8px -8px 16px #FFFFFF; }
          h2 { margin-top: 0; color: #2563EB; }
          button { background: linear-gradient(135deg,#3B82F6,#2563EB); color: #fff; border: none; border-radius: 14px; padding: 12px 18px; font-weight: 600; cursor: pointer; }
        </style>
        </head>
        <body>
          <div class="card">
            <h2>Crafted Mini-App</h2>
            <p>Prompt: <strong>$title</strong></p>
            <p id="status">Ready in MayaGem WebView Sandbox.</p>
            <button onclick="document.getElementById('status').innerText='Executed at ' + new Date().toLocaleTimeString(); window.MayaBridge && window.MayaBridge.speak('Crafted app action complete');">Test + Speak</button>
          </div>
        </body>
        </html>
    """.trimIndent()
}
