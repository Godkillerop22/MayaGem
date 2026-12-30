package com.mayagem.android.data.memory

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class YaadEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String = "General",
    val createdAt: Long = System.currentTimeMillis()
)

class YaadeinStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val file: File get() = File(context.filesDir, "yaadein_memories.json")

    private val _memories = MutableStateFlow<List<YaadEntry>>(emptyList())
    val memories: StateFlow<List<YaadEntry>> = _memories.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (!file.exists()) {
            _memories.value = listOf(
                YaadEntry(
                    title = "MayaGem Identity",
                    content = "Main MayaGem hoon — personal AI assistant jo phone automation, MCP, Skills, Craft Anything aur REA ke saath kaam karti hai.",
                    category = "System"
                )
            )
            save()
            return
        }
        runCatching {
            _memories.value = json.decodeFromString<List<YaadEntry>>(file.readText())
        }
    }

    fun add(title: String, content: String, category: String = "Personal") {
        val entry = YaadEntry(title = title.trim(), content = content.trim(), category = category)
        _memories.value = listOf(entry) + _memories.value
        save()
    }

    fun delete(id: String) {
        _memories.value = _memories.value.filterNot { it.id == id }
        save()
    }

    fun search(query: String): List<YaadEntry> {
        if (query.isBlank()) return _memories.value
        val q = query.lowercase()
        return _memories.value.filter {
            it.title.lowercase().contains(q) ||
                it.content.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    fun exportJson(): String = json.encodeToString(_memories.value)

    fun importJson(raw: String): Boolean = runCatching {
        val list = json.decodeFromString<List<YaadEntry>>(raw)
        _memories.value = list
        save()
        true
    }.getOrElse { false }

    private fun save() {
        runCatching {
            file.writeText(json.encodeToString(_memories.value))
        }
    }
}
