package com.mayagem.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.services.MayaForegroundService
import com.mayagem.android.services.VoiceGuardianEngine
import com.mayagem.android.ui.components.InfoDotBanner
import com.mayagem.android.ui.components.MayaTopBar
import com.mayagem.android.ui.components.NeuCard
import com.mayagem.android.ui.components.NeuPillButton
import com.mayagem.android.ui.components.NeuSectionHeader
import com.mayagem.android.ui.components.NeuTextField
import com.mayagem.android.ui.components.NeuToggleRow
import com.mayagem.android.ui.theme.MayaColors
import kotlinx.coroutines.launch

@Composable
fun VoiceEngineScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Voice engine", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.RecordVoiceOver, "Voice Mode", settings.voiceEngineMode)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("On-Device", "Cloud", "On-Device + Cloud").forEach { m ->
                            NeuPillButton(
                                m,
                                onClick = { onUpdate { it.copy(voiceEngineMode = m) } },
                                primary = settings.voiceEngineMode == m,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("Wake word ('Hey Maya')", "Screen off ya idle me bhi suno", settings.wakeWordEnabled) { v ->
                        onUpdate { it.copy(wakeWordEnabled = v) }
                    }
                    NeuToggleRow("Barge-in (AEC3)", "Maya bol rahi ho tab bhi beech me tok sako", settings.bargeInAecEnabled) { v ->
                        onUpdate { it.copy(bargeInAecEnabled = v) }
                    }
                }
            }
            item {
                NeuCard {
                    Text("TTS Speed: ${"%.2f".format(settings.ttsSpeed)}x", fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
                    Slider(value = settings.ttsSpeed, onValueChange = { v -> onUpdate { it.copy(ttsSpeed = v) } }, valueRange = 0.6f..1.6f)
                    Text("TTS Pitch: ${"%.2f".format(settings.ttsPitch)}", fontWeight = FontWeight.SemiBold, color = MayaColors.TextPrimary)
                    Slider(value = settings.ttsPitch, onValueChange = { v -> onUpdate { it.copy(ttsPitch = v) } }, valueRange = 0.6f..1.5f)
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton("Awaaz Test Karo", onClick = {
                        MayaForegroundService.speak(context, "Namaste ${settings.callByName}, meri awaaz bilkul clear hai.")
                    }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun VoiceGuardianScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var statusMsg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Voice Guardian", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.VerifiedUser, "Voice Guardian", "Recognition model: ${settings.voiceGuardianModel}")
                    Spacer(Modifier.height(10.dp))
                    InfoDotBanner(
                        if (settings.ownerVoiceEnrolled) "Owner ki awaaz enrolled hai (${settings.ownerVoiceSignature})."
                        else "Abhi tak koi awaaz save nahi hui. Neeche se owner ki awaaz record karo."
                    )
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow(
                        "Voice Guardian ON",
                        "Sirf owner ki awaaz pe sensitive actions allow honge",
                        settings.voiceGuardianEnabled
                    ) { v -> onUpdate { it.copy(voiceGuardianEnabled = v) } }
                    Spacer(Modifier.height(10.dp))
                    NeuPillButton(
                        text = if (busy) "Listening..." else "+ Owner ki awaaz record karo",
                        onClick = {
                            if (!busy) {
                                busy = true
                                statusMsg = "2.5 second tak kuch bolo..."
                                scope.launch {
                                    val res = VoiceGuardianEngine.recordVoiceSignature()
                                    if (res.success) {
                                        onUpdate { it.copy(ownerVoiceEnrolled = true, ownerVoiceSignature = res.signature) }
                                    }
                                    statusMsg = res.message
                                    busy = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    NeuPillButton(
                        text = "Meri awaaz test karo",
                        primary = false,
                        onClick = {
                            if (!busy) {
                                busy = true
                                statusMsg = "Test ke liye bolo..."
                                scope.launch {
                                    val res = VoiceGuardianEngine.recordVoiceSignature()
                                    statusMsg = if (!res.success) res.message
                                    else if (VoiceGuardianEngine.compareSignatures(settings.ownerVoiceSignature, res.signature))
                                        "Match! Ye owner ki awaaz hai."
                                    else "Mismatch! Awaaz alag lag rahi hai."
                                    busy = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (statusMsg.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        InfoDotBanner(statusMsg)
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("App Lock & Privacy", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Lock, "Screen lock & App Lock", "Pattern aur PIN security")
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("App Lock ON", "MayaGem kholne par PIN/Pattern maange", settings.appLockEnabled) { v ->
                        onUpdate { it.copy(appLockEnabled = v) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PIN", "Pattern").forEach { t ->
                            NeuPillButton(
                                t,
                                onClick = { onUpdate { it.copy(lockType = t) } },
                                primary = settings.lockType == t,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    NeuTextField(
                        settings.lockPinOrPattern,
                        { v -> onUpdate { it.copy(lockPinOrPattern = v) } },
                        "4-digit PIN ya Pattern sequence (e.g. 1234)"
                    )
                }
            }
            item {
                NeuCard {
                    Text("Touch Guard", fontWeight = FontWeight.Bold, color = MayaColors.TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    NeuToggleRow(
                        "Touch Guard ON",
                        "Pocket / accidental touches block karo jab Maya active ho",
                        settings.touchGuardEnabled
                    ) { v -> onUpdate { it.copy(touchGuardEnabled = v) } }
                }
            }
        }
    }
}

@Composable
fun SosKhoyaScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("SOS & Khoya phone", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.Sos, "Emergency SOS", "Emergency contact ko turant alert")
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("Emergency SOS ON", null, settings.emergencySosEnabled) { v ->
                        onUpdate { it.copy(emergencySosEnabled = v) }
                    }
                    NeuTextField(settings.sosContactNumber, { v -> onUpdate { it.copy(sosContactNumber = v) } }, "SOS Phone Number")
                }
            }
            item {
                NeuCard {
                    NeuSectionHeader(Icons.Rounded.PhoneAndroid, "Khoya phone dhundo", "Awaaz ya trigger se full volume ring")
                    Spacer(Modifier.height(10.dp))
                    NeuToggleRow("Khoya phone dhundo ON", null, settings.khoyaPhoneEnabled) { v ->
                        onUpdate { it.copy(khoyaPhoneEnabled = v) }
                    }
                    NeuTextField(settings.khoyaTriggerPhrase, { v -> onUpdate { it.copy(khoyaTriggerPhrase = v) } }, "Trigger phrase")
                    Spacer(Modifier.height(10.dp))
                    NeuPillButton("Test Ring Alert", onClick = {
                        MayaForegroundService.speak(context, "Main yahan hoon ${settings.callByName}! Phone yahan rakha hai.")
                    }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun SecretSettingsScreen(
    settings: MayaSettingsState,
    onUpdate: ((MayaSettingsState) -> MayaSettingsState) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MayaColors.NeuBg)) {
        MayaTopBar("Secret settings", onBack = onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NeuCard {
                InfoDotBanner("Hidden vault aur developer diagnostics sirf power users ke liye.", isWarning = true)
                Spacer(Modifier.height(10.dp))
                NeuToggleRow("Secret Vault Mode", "Private chats aur memories hide rakho", settings.secretVaultEnabled) { v ->
                    onUpdate { it.copy(secretVaultEnabled = v) }
                }
                NeuToggleRow("Developer Debug Logs", "Verbose MCP, Skills & Accessibility logs", settings.developerDebugLogs) { v ->
                    onUpdate { it.copy(developerDebugLogs = v) }
                }
            }
        }
    }
}
