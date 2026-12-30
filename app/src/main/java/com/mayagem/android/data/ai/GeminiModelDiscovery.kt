package com.mayagem.android.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class GeminiModelCatalog(
    val chatModels: List<String> = emptyList(),
    val liveModels: List<String> = emptyList(),
    val imageModels: List<String> = emptyList(),
    val ttsModels: List<String> = emptyList(),
    val allModels: List<String> = emptyList(),
    val error: String? = null
)

object GeminiModelDiscovery {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val preferredOrder = listOf(
        "gemini-4-hydrogen",
        "gemini-3.8-flash",
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash",
        "gemini-2.5-flash-lite",
        "gemini-2.0-flash"
    )

    private val specializedRegex = Regex("tts|image|embedding|robotics|computer-use|native-audio|live|deep-research|audio-dialog|music|video")

    @Volatile
    private var cachedKey: String = ""
    @Volatile
    private var cachedCatalog: GeminiModelCatalog? = null

    suspend fun fetchCatalog(apiKey: String, forceRefresh: Boolean = false): GeminiModelCatalog =
        withContext(Dispatchers.IO) {
            val key = apiKey.trim()
            if (key.isEmpty()) {
                return@withContext GeminiModelCatalog(error = "API key khali hai")
            }
            if (!forceRefresh && key == cachedKey && cachedCatalog != null && cachedCatalog!!.chatModels.isNotEmpty()) {
                return@withContext cachedCatalog!!
            }

            val chat = mutableListOf<String>()
            val live = mutableListOf<String>()
            val all = mutableListOf<String>()
            var pageToken = ""
            var pages = 0

            runCatching {
                do {
                    val next = if (pageToken.isEmpty()) "" else "&pageToken=" + URLEncoder.encode(pageToken, "UTF-8")
                    val url = "https://generativelanguage.googleapis.com/v1beta/models?pageSize=1000$next"
                    val req = Request.Builder()
                        .url(url)
                        .addHeader("x-goog-api-key", key)
                        .get()
                        .build()

                    client.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) {
                            return@withContext GeminiModelCatalog(error = "HTTP ${resp.code}: ${body.take(160)}")
                        }
                        val obj = json.parseToJsonElement(body).jsonObject
                        val arr = obj["models"] as? JsonArray
                        arr?.forEach { el ->
                            val entry = el as? JsonObject ?: return@forEach
                            val id = (entry["name"] as? JsonPrimitive)?.contentOrNull?.removePrefix("models/") ?: return@forEach
                            if (!id.startsWith("gemini-")) return@forEach
                            val methods = (entry["supportedGenerationMethods"] as? JsonArray)
                                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                                .orEmpty()
                            all.add(id)
                            if ("bidiGenerateContent" in methods) live.add(id)
                            if ("generateContent" in methods) chat.add(id)
                        }
                        pageToken = obj["nextPageToken"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        pages++
                    }
                } while (pageToken.isNotEmpty() && pages < 5)

                val rankedChat = chat.filterNot { specializedRegex.containsMatchIn(it) }
                    .distinct()
                    .sortedWith(
                        compareBy<String> { preferredOrder.indexOf(it).let { idx -> if (idx < 0) Int.MAX_VALUE else idx } }
                            .thenBy { "flash" !in it }
                            .thenBy { "preview" in it }
                            .thenByDescending { it }
                    )

                val catalog = GeminiModelCatalog(
                    chatModels = rankedChat,
                    liveModels = live.distinct(),
                    imageModels = chat.filter { "image" in it }.distinct(),
                    ttsModels = chat.filter { "tts" in it }.distinct(),
                    allModels = all.distinct()
                )
                cachedKey = key
                cachedCatalog = catalog
                catalog
            }.getOrElse { e ->
                GeminiModelCatalog(error = e.message ?: "Model discovery failed")
            }
        }
}
