package com.mayagem.android.services

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import com.mayagem.android.MainActivity
import com.mayagem.android.MayaGemApplication
import com.mayagem.android.data.prefs.MayaPreferences
import com.mayagem.android.data.prefs.MayaSettingsState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class MayaForegroundService : Service(), TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var prefs: MayaPreferences
    private var currentSettings = MayaSettingsState()
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var low20Announced = false
    private var critical10Announced = false

    private val eventReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val s = currentSettings
            if (!s.eventAnnouncementsMaster) return

            when (action) {
                Intent.ACTION_POWER_CONNECTED -> {
                    low20Announced = false
                    critical10Announced = false
                    if (s.announceChargerPlug) speakEvent("Charger lag gaya hai, ${s.callByName}.")
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    if (s.announceChargerUnplug) speakEvent("Charger nikal gaya.")
                }
                Intent.ACTION_BATTERY_CHANGED -> {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val pct = if (scale > 0) (level * 100) / scale else -1
                    if (pct >= 100 && status == BatteryManager.BATTERY_STATUS_FULL && s.announceBatteryFull) {
                        speakEvent("Battery 100 percent full ho gayi hai.")
                    } else if (pct in 11..20 && !low20Announced && s.announceBatteryLow20) {
                        low20Announced = true
                        speakEvent("Battery 20 percent se kam ho gayi hai.")
                    } else if (pct in 1..10 && !critical10Announced && s.announceBatteryCritical10) {
                        critical10Announced = true
                        speakEvent("Battery critical 10 percent par hai, charger laga lo.")
                    }
                }
                Intent.ACTION_HEADSET_PLUG -> {
                    val state = intent.getIntExtra("state", -1)
                    if (state == 1 && s.announceHeadphonesPlug) speakEvent("Headphones connect ho gaye.")
                    else if (state == 0 && s.announceHeadphonesUnplug) speakEvent("Headphones nikal gaye.")
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    if (s.announceBtConnect) speakEvent("Bluetooth device connect hua.")
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    if (s.announceBtDisconnect) speakEvent("Bluetooth device disconnect hua.")
                }
                @Suppress("DEPRECATION")
                ConnectivityManager.CONNECTIVITY_ACTION -> {
                    val noConn = intent.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY, false)
                    if (!noConn && s.announceWifiConnect) speakEvent("Network connect ho gaya.")
                    else if (noConn && s.announceWifiDisconnect) speakEvent("Network disconnect ho gaya.")
                }
                Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                    val on = Settings.Global.getInt(contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
                    if (on && s.announceAirplaneOn) speakEvent("Airplane mode on ho gaya.")
                    else if (!on && s.announceAirplaneOff) speakEvent("Airplane mode off ho gaya.")
                }
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    val pm = getSystemService(PowerManager::class.java)
                    val saverOn = pm?.isPowerSaveMode == true
                    if (saverOn && s.announceBatterySaverOn) speakEvent("Battery saver on ho gaya.")
                    else if (!saverOn && s.announceBatterySaverOff) speakEvent("Battery saver off ho gaya.")
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = MayaPreferences(this)
        tts = TextToSpeech(this, this)
        scope.launch {
            prefs.settingsFlow.collectLatest { currentSettings = it }
        }
        registerReceivers()
        startForeground(1001, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val speakText = intent?.getStringExtra(EXTRA_SPEAK_TEXT)
        if (!speakText.isNullOrBlank()) {
            speakEvent(speakText, force = true)
        }
        return START_STICKY
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
            ttsReady = true
        }
    }

    private fun registerReceivers() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_HEADSET_PLUG)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(eventReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(eventReceiver, filter)
        }
    }

    private fun speakEvent(text: String, force: Boolean = false) {
        if (!ttsReady) return
        val s = currentSettings
        if (!force && !s.speakWhenSleeping) return

        val audio = getSystemService(AudioManager::class.java)
        val ringer = audio?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        if (!force && !s.speakOnSilentDnd && ringer != AudioManager.RINGER_MODE_NORMAL) {
            return
        }
        tts?.setSpeechRate(s.ttsSpeed)
        tts?.setPitch(s.ttsPitch)
        tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "maya_${System.currentTimeMillis()}")
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, MayaGemApplication.CHANNEL_CORE)
            .setContentTitle("MayaGem Active")
            .setContentText("Event triggers, Voice Engine & Automation ready")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(eventReceiver) }
        tts?.stop()
        tts?.shutdown()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val EXTRA_SPEAK_TEXT = "speak_text"

        fun speak(context: Context, text: String) {
            val intent = Intent(context, MayaForegroundService::class.java).apply {
                putExtra(EXTRA_SPEAK_TEXT, text)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
