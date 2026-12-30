package com.mayagem.android

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mayagem.android.data.ai.GeminiClient
import com.mayagem.android.data.backup.BackupManager
import com.mayagem.android.data.memory.YaadeinStore
import com.mayagem.android.data.prefs.MayaPreferences
import com.mayagem.android.data.prefs.MayaSettingsState
import com.mayagem.android.features.automation.AutomationManager
import com.mayagem.android.features.automation.MayaCommandRouter
import com.mayagem.android.features.craft.CraftAnythingManager
import com.mayagem.android.features.mcp.McpManager
import com.mayagem.android.features.rea.ReaInspector
import com.mayagem.android.features.skills.SkillsManager
import com.mayagem.android.services.MayaForegroundService
import com.mayagem.android.services.VoiceMicEngine
import com.mayagem.android.ui.components.MayaDrawerContent
import com.mayagem.android.ui.components.VoiceListeningOverlay
import com.mayagem.android.ui.screens.AboutLanguageScreen
import com.mayagem.android.ui.screens.AccessibilityScreen
import com.mayagem.android.ui.screens.AdvancedScreen
import com.mayagem.android.ui.screens.AppLockScreen
import com.mayagem.android.ui.screens.AutomationHubScreen
import com.mayagem.android.ui.screens.BackupRestoreScreen
import com.mayagem.android.ui.screens.BatterySaverScreen
import com.mayagem.android.ui.screens.BehaviourScreen
import com.mayagem.android.ui.screens.ChatScreen
import com.mayagem.android.ui.screens.ChehreScreen
import com.mayagem.android.ui.screens.ConnectorsScreen
import com.mayagem.android.ui.screens.CraftAnythingScreen
import com.mayagem.android.ui.screens.DrivingModeScreen
import com.mayagem.android.ui.screens.EmailMessagesScreen
import com.mayagem.android.ui.screens.EventTriggersScreen
import com.mayagem.android.ui.screens.FaceLockWatchmanScreen
import com.mayagem.android.ui.screens.GameZoneScreen
import com.mayagem.android.ui.screens.GroupsReportsScreen
import com.mayagem.android.ui.screens.HomeScreen
import com.mayagem.android.ui.screens.MayaRulesScreen
import com.mayagem.android.ui.screens.McpHubScreen
import com.mayagem.android.ui.screens.NotificationsScreen
import com.mayagem.android.ui.screens.OnboardingScreen
import com.mayagem.android.ui.screens.OptionalApisScreen
import com.mayagem.android.ui.screens.PatternCalibratorScreen
import com.mayagem.android.ui.screens.PcPhoneRelayScreen
import com.mayagem.android.ui.screens.PermissionsScreen
import com.mayagem.android.ui.screens.PersonaScreen
import com.mayagem.android.ui.screens.PersonalGeminiScreen
import com.mayagem.android.ui.screens.PrivacyPolicyScreen
import com.mayagem.android.ui.screens.ReaInspectorScreen
import com.mayagem.android.ui.screens.SecretSettingsScreen
import com.mayagem.android.ui.screens.SettingsHubScreen
import com.mayagem.android.ui.screens.SkillsScreen
import com.mayagem.android.ui.screens.SocialMediaScreen
import com.mayagem.android.ui.screens.SosKhoyaScreen
import com.mayagem.android.ui.screens.SplashScreen
import com.mayagem.android.ui.screens.StudyModeScreen
import com.mayagem.android.ui.screens.SubAgentsTypingScreen
import com.mayagem.android.ui.screens.ThemeAppearanceScreen
import com.mayagem.android.ui.screens.VoiceEngineScreen
import com.mayagem.android.ui.screens.VoiceGuardianScreen
import com.mayagem.android.ui.screens.YaadeinScreen
import com.mayagem.android.ui.theme.MayaGemTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val perms = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }
        permLauncher.launch(perms.toTypedArray())

        val svcIntent = Intent(this, MayaForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(svcIntent)
        } else {
            startService(svcIntent)
        }

        setContent {
            MayaGemAppRoot()
        }
    }
}

@Composable
fun MayaGemAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prefs = remember { MayaPreferences(context) }
    val yaadein = remember { YaadeinStore(context) }
    val mcpManager = remember { McpManager(context) }
    val skillsManager = remember { SkillsManager(context) }
    val craftManager = remember { CraftAnythingManager(context) }
    val reaInspector = remember { ReaInspector(context) }
    val automationManager = remember { AutomationManager(context) }
    val backupManager = remember { BackupManager(prefs, yaadein) }
    val voiceMic = remember { VoiceMicEngine(context) }
    val gemini = remember { GeminiClient() }

    val settings by prefs.settingsFlow.collectAsState(initial = MayaSettingsState())
    val memories by yaadein.memories.collectAsState()
    val mcpServers by mcpManager.servers.collectAsState()
    val mcpTools by mcpManager.tools.collectAsState()
    val skills by skillsManager.skills.collectAsState()
    val micState by voiceMic.state.collectAsState()

    var pendingVoicePrompt by remember { mutableStateOf<String?>(null) }
    var lastVoiceQuery by remember { mutableStateOf("") }

    val updateSettings: ((MayaSettingsState) -> MayaSettingsState) -> Unit = { transform ->
        scope.launch { prefs.update(transform) }
    }

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: "splash"

    val toggleMic: () -> Unit = {
        if (micState.isListening) {
            voiceMic.stopListening()
        } else {
            voiceMic.startListening("en-IN", wakeMode = false)
        }
    }

    LaunchedEffect(settings.wakeWordEnabled, settings.onboardingCompleted) {
        if (settings.onboardingCompleted) {
            voiceMic.setWakeWordEnabled(settings.wakeWordEnabled)
        }
    }

    LaunchedEffect(micState.finalResult) {
        val res = micState.finalResult
        if (!res.isNullOrBlank()) {
            lastVoiceQuery = res
            // If user is already inside ChatScreen, send to Chat; otherwise run separately in Voice Assistant!
            if (currentRoute == "chat") {
                pendingVoicePrompt = res
                voiceMic.clearOverlay()
            } else {
                val local = MayaCommandRouter.tryExecuteLocalCommand(context, res, automationManager)
                if (local != null && local.handled) {
                    voiceMic.setAssistantReply(local.reply)
                    MayaForegroundService.speak(context, local.reply)
                    if (local.navigateTo != null) {
                        navController.navigate(local.navigateTo) { launchSingleTop = true }
                    }
                } else {
                    voiceMic.setAssistantReply("Soch rahi hoon...")
                    val reply = gemini.generateReply(
                        userPrompt = res,
                        history = emptyList(),
                        settings = settings,
                        memories = memories,
                        activeSkills = skills.filter { it.enabled },
                        mcpTools = mcpTools
                    )
                    voiceMic.setAssistantReply(reply)
                    MayaForegroundService.speak(context, reply.take(300))
                }
            }
        }
    }

    MayaGemTheme(darkTheme = settings.darkMode) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = currentRoute != "splash" && currentRoute != "onboarding",
            drawerContent = {
                ModalDrawerSheet {
                    MayaDrawerContent(
                        currentRoute = currentRoute,
                        persona = settings.persona,
                        onNavigate = { route ->
                            scope.launch { drawerState.close() }
                            navController.navigate(route) { launchSingleTop = true }
                        }
                    )
                }
            }
        ) {
            Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onFinished = {
                                    val dest = if (settings.onboardingCompleted) "home" else "onboarding"
                                    navController.navigate(dest) {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("onboarding") {
                            OnboardingScreen(
                                onFinish = {
                                    updateSettings { it.copy(onboardingCompleted = true) }
                                    navController.navigate("home") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("home") {
                            HomeScreen(
                                settings = settings,
                                mcpCount = mcpServers.count { it.enabled },
                                skillsCount = skills.count { it.enabled },
                                isListening = micState.isListening,
                                onMicClick = toggleMic,
                                onNavigate = { r -> navController.navigate(r) { launchSingleTop = true } },
                                onOpenChat = { navController.navigate("chat") },
                                onOpenSettings = { navController.navigate("settings") },
                                onOpenCraft = { navController.navigate("hub/craft") },
                                onOpenMcp = { navController.navigate("hub/mcp") },
                                onOpenSkills = { navController.navigate("hub/skills") },
                                onOpenRea = { navController.navigate("hub/rea") }
                            )
                        }

                        composable("chat") {
                            ChatScreen(
                                settings = settings,
                                memories = memories,
                                activeSkills = skills.filter { it.enabled },
                                mcpTools = mcpTools,
                                isListening = micState.isListening,
                                voicePromptToSend = pendingVoicePrompt,
                                onVoicePromptConsumed = { pendingVoicePrompt = null },
                                onMicClick = toggleMic,
                                onNavigate = { r -> navController.navigate(r) { launchSingleTop = true } },
                                onOpenSettings = { navController.navigate("settings") },
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenEventTriggers = { navController.navigate("settings/event_triggers") }
                            )
                        }

                        composable("hub/craft") {
                            CraftAnythingScreen(craftManager, settings) { navController.popBackStack() }
                        }
                        composable("hub/automation") {
                            AutomationHubScreen(automationManager) { navController.popBackStack() }
                        }
                        composable("hub/mcp") {
                            McpHubScreen(mcpManager) { navController.popBackStack() }
                        }
                        composable("hub/skills") {
                            SkillsScreen(skillsManager) { navController.popBackStack() }
                        }
                        composable("hub/rea") {
                            ReaInspectorScreen(
                                rea = reaInspector,
                                onAskMayaAudit = { summary ->
                                    pendingVoicePrompt = summary
                                    navController.navigate("chat") { launchSingleTop = true }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            SettingsHubScreen(
                                onBack = { navController.popBackStack() },
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        composable("maya/persona") { PersonaScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/games") { GameZoneScreen { navController.popBackStack() } }
                        composable("maya/study") { StudyModeScreen { navController.popBackStack() } }
                        composable("maya/driving") { DrivingModeScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/facelock") { FaceLockWatchmanScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/pattern") { PatternCalibratorScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/rules") { MayaRulesScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/pc_relay") { PcPhoneRelayScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/about") { AboutLanguageScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("maya/privacy") { PrivacyPolicyScreen { navController.popBackStack() } }

                        composable("settings/personal") { PersonalGeminiScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/theme") { ThemeAppearanceScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/chehre") { ChehreScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/behaviour") { BehaviourScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/voice_engine") { VoiceEngineScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/voice_guardian") { VoiceGuardianScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/event_triggers") { EventTriggersScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/social_media") { SocialMediaScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/yaadein") { YaadeinScreen(yaadein) { navController.popBackStack() } }
                        composable("settings/sub_agents") { SubAgentsTypingScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/groups_reports") { GroupsReportsScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/connectors") { ConnectorsScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/email_messages") { EmailMessagesScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/optional_apis") { OptionalApisScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/notifications") { NotificationsScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/accessibility") { AccessibilityScreen { navController.popBackStack() } }
                        composable("settings/permissions") { PermissionsScreen { navController.popBackStack() } }
                        composable("settings/app_lock") { AppLockScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/sos_khoya") { SosKhoyaScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/secret") { SecretSettingsScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/battery_saver") { BatterySaverScreen(settings, updateSettings) { navController.popBackStack() } }
                        composable("settings/backup_restore") { BackupRestoreScreen(backupManager) { navController.popBackStack() } }
                        composable("settings/advanced") { AdvancedScreen({ r -> navController.navigate(r) }) { navController.popBackStack() } }
                    }

                    if (micState.isListening || micState.error != null || !micState.replyText.isNullOrBlank()) {
                        Box(modifier = Modifier.align(Alignment.Center)) {
                            VoiceListeningOverlay(
                                partialText = micState.partialText,
                                replyText = micState.replyText,
                                errorText = micState.error,
                                isListening = micState.isListening,
                                onStop = { voiceMic.stopListening() },
                                onMicAgain = { voiceMic.startListening("en-IN", wakeMode = false) },
                                onOpenInChat = {
                                    if (lastVoiceQuery.isNotBlank()) pendingVoicePrompt = lastVoiceQuery
                                    voiceMic.clearOverlay()
                                    navController.navigate("chat") { launchSingleTop = true }
                                },
                                onDismiss = { voiceMic.clearOverlay() }
                            )
                        }
                    }
                }
            }
        }
    }
}
