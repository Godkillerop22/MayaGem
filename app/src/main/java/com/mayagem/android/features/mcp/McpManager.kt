package com.mayagem.android.features.mcp

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

@Serializable
data class McpServerConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val endpointUrl: String,
    val enabled: Boolean = true,
    val isBuiltIn: Boolean = false,
    val status: String = "Ready"
)

@Serializable
data class McpToolInfo(
    val serverId: String,
    val serverName: String,
    val name: String,
    val description: String
)

class McpManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val file: File get() = File(context.filesDir, "mcp_servers.json")
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val _servers = MutableStateFlow<List<McpServerConfig>>(emptyList())
    val servers: StateFlow<List<McpServerConfig>> = _servers.asStateFlow()

    private val _tools = MutableStateFlow<List<McpToolInfo>>(emptyList())
    val tools: StateFlow<List<McpToolInfo>> = _tools.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val loaded = if (file.exists()) {
            runCatching { json.decodeFromString<List<McpServerConfig>>(file.readText()) }
                .getOrNull()
        } else null

        _servers.value = loaded ?: listOf(
            McpServerConfig(
                id = "local_device",
                name = "maya-device-mcp",
                endpointUrl = "local://device",
                enabled = true,
                isBuiltIn = true,
                status = "Connected (Built-in)"
            ),
            McpServerConfig(
                id = "local_rea",
                name = "rea-inspector-mcp",
                endpointUrl = "local://rea",
                enabled = true,
                isBuiltIn = true,
                status = "Connected (Built-in)"
            )
        )
        refreshToolsSnapshot()
        save()
    }

    fun addServer(name: String, url: String) {
        val cfg = McpServerConfig(name = name.trim(), endpointUrl = url.trim(), status = "Configured")
        _servers.value = _servers.value + cfg
        save()
    }

    fun toggleServer(id: String) {
        _servers.value = _servers.value.map {
            if (it.id == id) it.copy(enabled = !it.enabled) else it
        }
        refreshToolsSnapshot()
        save()
    }

    fun removeServer(id: String) {
        _servers.value = _servers.value.filterNot { it.id == id && !it.isBuiltIn }
        refreshToolsSnapshot()
        save()
    }

    suspend fun discoverRemoteTools(server: McpServerConfig): String = withContext(Dispatchers.IO) {
        if (server.endpointUrl.startsWith("local://")) {
            refreshToolsSnapshot()
            return@withContext "Built-in MCP server active."
        }
        val rpc = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", 1)
            put("method", "tools/list")
            putJsonObject("params") {}
        }
        val req = Request.Builder()
            .url(server.endpointUrl)
            .post(rpc.toString().toRequestBody("application/json".toMediaType()))
            .build()

        runCatching {
            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    updateStatus(server.id, "HTTP ${resp.code}")
                    return@use "Failed: HTTP ${resp.code}"
                }
                val root = json.parseToJsonElement(raw).jsonObject
                val arr = root["result"]?.jsonObject?.get("tools")?.jsonArray
                val discovered = arr?.mapNotNull { el ->
                    val obj = el.jsonObject
                    val tName = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val tDesc = obj["description"]?.jsonPrimitive?.content ?: "Remote MCP tool"
                    McpToolInfo(server.id, server.name, tName, tDesc)
                }.orEmpty()

                val others = _tools.value.filterNot { it.serverId == server.id }
                _tools.value = others + discovered
                updateStatus(server.id, "Connected (${discovered.size} tools)")
                "Discovered ${discovered.size} tools from ${server.name}"
            }
        }.getOrElse { e ->
            updateStatus(server.id, "Error: ${e.message}")
            "Error: ${e.message}"
        }
    }

    private fun refreshToolsSnapshot() {
        val builtInTools = mutableListOf<McpToolInfo>()
        if (_servers.value.any { it.id == "local_device" && it.enabled }) {
            builtInTools += listOf(
                McpToolInfo("local_device", "maya-device-mcp", "speak_tts", "Speak text aloud using Maya Voice Engine"),
                McpToolInfo("local_device", "maya-device-mcp", "accessibility_tap", "Tap UI node via MayaAccessibilityService"),
                McpToolInfo("local_device", "maya-device-mcp", "read_notifications", "Read active phone notifications"),
                McpToolInfo("local_device", "maya-device-mcp", "trigger_sos", "Send Emergency SOS alert")
            )
        }
        if (_servers.value.any { it.id == "local_rea" && it.enabled }) {
            builtInTools += listOf(
                McpToolInfo("local_rea", "rea-inspector-mcp", "inspect_installed_packages", "List & inspect installed Android APKs"),
                McpToolInfo("local_rea", "rea-inspector-mcp", "inspect_apk_components", "Inspect activities, services & permissions")
            )
        }
        val remote = _tools.value.filterNot { it.serverId == "local_device" || it.serverId == "local_rea" }
        _tools.value = builtInTools + remote
    }

    private fun updateStatus(id: String, status: String) {
        _servers.value = _servers.value.map { if (it.id == id) it.copy(status = status) else it }
        save()
    }

    private fun save() {
        runCatching { file.writeText(json.encodeToString(_servers.value)) }
    }
}
