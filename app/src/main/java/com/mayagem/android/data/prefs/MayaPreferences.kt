package com.mayagem.android.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.mayaDataStore by preferencesDataStore(name = "mayagem_settings")

@Serializable
data class ReportFormat(
    val id: String,
    val name: String,
    val template: String
)

@Serializable
data class MayaSettingsState(
    // Onboarding
    val onboardingCompleted: Boolean = false,

    // Persona, Language & Energy (maya.zip.zip)
    val persona: String = "Maya",
    val appLanguage: String = "Hinglish",
    val appearanceMode: String = "Orb", // "Orb" or "3D character"
    val energyPoints: Int = 1,
    val currentMood: String = "Badhiya",

    // Theme, Appearance & Chehre (034, 039, 041, 043-049, 059, 061)
    val themePalette: String = "Sky Neumorphic",
    val darkMode: Boolean = false,
    val orbStyle: String = "Cosmic Neural",
    val helperEmoji: String = "✨",
    val activeChehra: String = "Maya Classic",
    val fontScale: Float = 1.0f,
    val reduceMotion: Boolean = false,

    // Behaviour (050-054)
    val overlayPosition: String = "Bottom Edge",
    val callByName: String = "Dost",
    val startOnBoot: Boolean = true,
    val terminalEnabled: Boolean = true,
    val tapSendEnabled: Boolean = false,

    // Personal & Optional APIs (005, 009, 011, 018, 052, 056, 060)
    val geminiApiKey: String = "",
    val geminiModel: String = "gemini-3.5-flash-lite",
    val musicProvider: String = "YouTube Music",
    val youtubeIntegration: Boolean = true,
    val mapsApiKey: String = "",
    val webSearchEnabled: Boolean = true,
    val imageGenEnabled: Boolean = true,

    // Voice Engine & Voice Guardian (055, 062, 063, 066)
    val voiceEngineMode: String = "On-Device + Cloud",
    val wakeWordEnabled: Boolean = true,
    val bargeInAecEnabled: Boolean = true,
    val ttsSpeed: Float = 1.05f,
    val ttsPitch: Float = 1.0f,
    val voiceGuardianEnabled: Boolean = false,
    val voiceGuardianModel: String = "Powerful (26 MB)",
    val ownerVoiceEnrolled: Boolean = false,
    val ownerVoiceSignature: String = "",

    // Event Triggers (001-003, 006)
    val eventAnnouncementsMaster: Boolean = true,
    val speakWhenSleeping: Boolean = true,
    val speakOnSilentDnd: Boolean = false,
    val announceHeadphonesPlug: Boolean = true,
    val announceHeadphonesUnplug: Boolean = true,
    val announceBtConnect: Boolean = true,
    val announceBtDisconnect: Boolean = true,
    val announceWifiConnect: Boolean = false,
    val announceWifiDisconnect: Boolean = false,
    val announceAirplaneOn: Boolean = true,
    val announceAirplaneOff: Boolean = true,
    val announceChargerPlug: Boolean = true,
    val announceChargerUnplug: Boolean = true,
    val announceBatteryFull: Boolean = true,
    val announceBatteryLow20: Boolean = true,
    val announceBatteryCritical10: Boolean = true,
    val announceBatterySaverOn: Boolean = false,
    val announceBatterySaverOff: Boolean = false,

    // Social Media (004, 010, 085, 086)
    val socialHandle: String = "",
    val defaultSocialPlatform: String = "Instagram",
    val captionStyle: String = "Seedha simple, relatable",
    val dailyStoryEnabled: Boolean = false,
    val socialAutoPost: Boolean = false,

    // Notifications & Battery Saver (013, 015, 040)
    val readNotificationsAloud: Boolean = false,
    val smartSummaryNotifications: Boolean = true,
    val batterySaverMode: String = "Balanced",
    val pauseWakeInLowBattery: Boolean = true,

    // Security, Lock, SOS, Khoya Phone, Secret (020, 064, 065, 067-071, 073, 075)
    val appLockEnabled: Boolean = false,
    val lockType: String = "PIN",
    val lockPinOrPattern: String = "",
    val faceLockGraceMinutes: Int = 1,
    val captureFailedPhoto: Boolean = true,
    val autoDisableTouchGuardOnOwner: Boolean = true,
    val readPatternFromLockScreen: Boolean = true,
    val patternGridYOffset: Float = 0.55f,
    val patternGridSize: Float = 0.65f,
    val patternDrawSpeedMs: Int = 150,
    val touchGuardEnabled: Boolean = false,
    val emergencySosEnabled: Boolean = false,
    val sosContactNumber: String = "",
    val khoyaPhoneEnabled: Boolean = false,
    val khoyaTriggerPhrase: String = "Maya phone kahan hai",
    val secretVaultEnabled: Boolean = false,
    val developerDebugLogs: Boolean = false,

    // Driving Mode & Calls (maya.zip.zip)
    val announceIncomingCalls: Boolean = true,
    val answerOnSpeaker: Boolean = false,
    val dialOnSpeaker: Boolean = true,
    val drivingModeEnabled: Boolean = false,
    val drivingAutoReplyTemplate: String = "{name} abhi drive kar rahe hain, isliye call nahi utha paye. Free hote hi call back karenge. - Maya (auto reply)",

    // Maya Rules & PC Relay
    val mayaRules: String = "1. WhatsApp group me bhejne se pehle hamesha confirm karo.\n2. Hinglish me short aur clear jawab do.\n3. Bina permission koi payment ya delete action mat karo.",
    val pcRelayUrl: String = "",
    val pcRelayPairingCode: String = "",

    // Connectors Extra
    val googleDriveConnected: Boolean = false,
    val vercelToken: String = "",
    val notionToken: String = "",
    val telegramBotToken: String = "",
    val todoistToken: String = "",
    val gitlabToken: String = "",
    val linearToken: String = "",

    // Sub-agents & Typing (057, 072)
    val subAgentsEnabled: Boolean = true,
    val maxParallelSubAgents: Int = 3,
    val realisticTypingEnabled: Boolean = true,
    val typingDelayMs: Int = 25,

    // Connectors, Email, Messages, Groups & Reports (008, 012, 014, 016, 017, 076, 078, 080, 082, 084)
    val githubToken: String = "",
    val githubDefaultRepo: String = "",
    val emailConnectorEnabled: Boolean = false,
    val emailAddress: String = "",
    val whatsappAutoRead: Boolean = true,
    val smsAutoRead: Boolean = false,
    val whatsappGroups: List<String> = emptyList(),
    val reportFormats: List<ReportFormat> = listOf(
        ReportFormat(
            id = "daily_standup",
            name = "Daily Work Update",
            template = "Date: {date}\nDone: {tasks}\nNext: {next}"
        )
    )
)

class MayaPreferences(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val stateKey = stringPreferencesKey("maya_settings_json")

    val settingsFlow: Flow<MayaSettingsState> = context.mayaDataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            MayaSettingsState()
        } else {
            runCatching { json.decodeFromString<MayaSettingsState>(raw) }
                .getOrElse { MayaSettingsState() }
        }
    }

    suspend fun update(transform: (MayaSettingsState) -> MayaSettingsState) {
        context.mayaDataStore.edit { prefs ->
            val current = prefs[stateKey]?.let {
                runCatching { json.decodeFromString<MayaSettingsState>(it) }.getOrNull()
            } ?: MayaSettingsState()
            val updated = transform(current)
            prefs[stateKey] = json.encodeToString(updated)
        }
    }

    suspend fun exportJson(): String {
        var exported = ""
        context.mayaDataStore.edit { prefs ->
            val current = prefs[stateKey]?.let {
                runCatching { json.decodeFromString<MayaSettingsState>(it) }.getOrNull()
            } ?: MayaSettingsState()
            exported = json.encodeToString(current)
        }
        return exported
    }

    suspend fun importJson(rawJson: String): Boolean {
        return runCatching {
            val parsed = json.decodeFromString<MayaSettingsState>(rawJson)
            context.mayaDataStore.edit { prefs ->
                prefs[stateKey] = json.encodeToString(parsed)
            }
            true
        }.getOrElse { false }
    }
}
