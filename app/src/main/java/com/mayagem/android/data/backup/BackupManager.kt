package com.mayagem.android.data.backup

import com.mayagem.android.data.memory.YaadeinStore
import com.mayagem.android.data.prefs.MayaPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class MayaBackupBundle(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val settingsJson: String,
    val yaadeinJson: String
)

class BackupManager(
    private val prefs: MayaPreferences,
    private val yaadeinStore: YaadeinStore
) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    suspend fun createBackup(): String {
        val bundle = MayaBackupBundle(
            settingsJson = prefs.exportJson(),
            yaadeinJson = yaadeinStore.exportJson()
        )
        return json.encodeToString(bundle)
    }

    suspend fun restoreBackup(rawBundle: String): Boolean {
        return runCatching {
            val bundle = json.decodeFromString<MayaBackupBundle>(rawBundle)
            val sOk = prefs.importJson(bundle.settingsJson)
            val yOk = yaadeinStore.importJson(bundle.yaadeinJson)
            sOk && yOk
        }.getOrElse { false }
    }
}
