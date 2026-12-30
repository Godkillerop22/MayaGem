package com.mayagem.android.features.skills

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
data class SkillDefinition(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val instructions: String,
    val enabled: Boolean = true,
    val isBuiltIn: Boolean = false
)

class SkillsManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val file: File get() = File(context.filesDir, "maya_skills.json")

    private val _skills = MutableStateFlow<List<SkillDefinition>>(emptyList())
    val skills: StateFlow<List<SkillDefinition>> = _skills.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val loaded = if (file.exists()) {
            runCatching { json.decodeFromString<List<SkillDefinition>>(file.readText()) }.getOrNull()
        } else null

        _skills.value = loaded ?: listOf(
            SkillDefinition(
                id = "skill_whatsapp_guard",
                name = "whatsapp-group-guard",
                description = "WhatsApp group me bhejne se pehle message padh ke sunana aur haan lena.",
                instructions = "Never send a WhatsApp group message without reading the exact text back and getting explicit confirmation.",
                enabled = true,
                isBuiltIn = true
            ),
            SkillDefinition(
                id = "skill_report_formatter",
                name = "report-template-filler",
                description = "Saved {curly brace} report formats ko user values se fill karna.",
                instructions = "Ask user for each {placeholder} in the selected ReportFormat, fill template, preview before sending.",
                enabled = true,
                isBuiltIn = true
            ),
            SkillDefinition(
                id = "skill_social_story",
                name = "daily-story-poster",
                description = "User ke interests se 9:16 quote poster aur social caption banana.",
                instructions = "Generate a crisp Hinglish/English quote matching user's captionStyle and interests for 9:16 story.",
                enabled = true,
                isBuiltIn = true
            ),
            SkillDefinition(
                id = "skill_rea_auditor",
                name = "rea-app-auditor",
                description = "Installed Android apps ke permissions aur exported components audit karna.",
                instructions = "Analyze PackageManager metadata for dangerous permissions and exported services/activities.",
                enabled = true,
                isBuiltIn = true
            )
        )
        save()
    }

    fun toggleSkill(id: String) {
        _skills.value = _skills.value.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
        save()
    }

    fun addSkill(name: String, description: String, instructions: String) {
        _skills.value = listOf(
            SkillDefinition(
                name = name.trim(),
                description = description.trim(),
                instructions = instructions.trim()
            )
        ) + _skills.value
        save()
    }

    fun deleteSkill(id: String) {
        _skills.value = _skills.value.filterNot { it.id == id && !it.isBuiltIn }
        save()
    }

    private fun save() {
        runCatching { file.writeText(json.encodeToString(_skills.value)) }
    }
}
