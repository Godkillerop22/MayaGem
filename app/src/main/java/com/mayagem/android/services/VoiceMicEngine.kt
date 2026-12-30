package com.mayagem.android.services

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class VoiceMicState(
    val isListening: Boolean = false,
    val isWakeWordMode: Boolean = false,
    val partialText: String = "",
    val finalResult: String? = null,
    val replyText: String? = null,
    val error: String? = null,
    val rmsDb: Float = 0f
)

class VoiceMicEngine(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var wakeLoopActive = false
    private var fallbackTried = false

    private val _state = MutableStateFlow(VoiceMicState())
    val state: StateFlow<VoiceMicState> = _state.asStateFlow()

    fun startListening(languageTag: String = "en-IN", wakeMode: Boolean = false) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = _state.value.copy(error = "Speech recognition is device par available nahi hai.")
            return
        }
        fallbackTried = false
        startInternal(languageTag, wakeMode)
    }

    private fun startInternal(languageTag: String?, wakeMode: Boolean) {
        mainHandler.post {
            destroyRecognizer()
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = sr
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(
                        isListening = !wakeMode,
                        isWakeWordMode = wakeMode,
                        partialText = if (wakeMode) "" else "Sun rahi hoon...",
                        error = null
                    )
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    _state.value = _state.value.copy(rmsDb = rmsdB)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    if (!wakeMode) _state.value = _state.value.copy(isListening = false)
                }

                override fun onError(error: Int) {
                    // Error 12 = ERROR_LANGUAGE_NOT_SUPPORTED, Error 13 = ERROR_LANGUAGE_UNAVAILABLE
                    if ((error == 12 || error == 13) && !fallbackTried) {
                        fallbackTried = true
                        startInternal(null, wakeMode)
                        return
                    }
                    if (wakeMode && wakeLoopActive) {
                        mainHandler.postDelayed({ if (wakeLoopActive) startInternal(languageTag, true) }, 900)
                        return
                    }
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Awaaz samajh nahi aayi, phir se bolo."
                        SpeechRecognizer.ERROR_AUDIO -> "Mic audio error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission allow karo."
                        SpeechRecognizer.ERROR_NETWORK -> "Network error — internet check karo."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Mic busy hai, 1 second baad try karo."
                        12, 13 -> "Speech language support issue — default language use ho rahi hai."
                        else -> "Voice error ($error)"
                    }
                    _state.value = _state.value.copy(isListening = false, error = msg)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty().trim()
                    if (wakeMode) {
                        val lower = best.lowercase()
                        val hasWake = lower.contains("hey maya") || lower.contains("hi maya") ||
                            lower.contains("हे माया") || lower.contains("माया") || lower == "maya"
                        if (hasWake) {
                            val afterWake = best
                                .replace(Regex("(?i)hey maya|hi maya|maya|हे माया|माया"), "")
                                .trim()
                            if (afterWake.length >= 3) {
                                _state.value = _state.value.copy(
                                    isListening = false,
                                    isWakeWordMode = false,
                                    partialText = afterWake,
                                    finalResult = afterWake
                                )
                            } else {
                                // Wake word heard alone -> switch to active command listening!
                                MayaForegroundService.speak(context, "Haan?")
                                mainHandler.postDelayed({ startInternal("en-IN", false) }, 450)
                            }
                        } else if (wakeLoopActive) {
                            mainHandler.postDelayed({ if (wakeLoopActive) startInternal(languageTag, true) }, 400)
                        }
                    } else {
                        _state.value = _state.value.copy(
                            isListening = false,
                            partialText = best,
                            finalResult = best.ifBlank { null }
                        )
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (!wakeMode && partial.isNotBlank()) {
                        _state.value = _state.value.copy(partialText = partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                if (!languageTag.isNullOrBlank()) {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                } else {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                }
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            sr.startListening(intent)
        }
    }

    fun setWakeWordEnabled(enabled: Boolean) {
        wakeLoopActive = enabled
        if (enabled && !_state.value.isListening) {
            startInternal("en-IN", true)
        } else if (!enabled && _state.value.isWakeWordMode) {
            stopListening()
        }
    }

    fun setAssistantReply(reply: String) {
        _state.value = _state.value.copy(replyText = reply, isListening = false)
    }

    fun stopListening() {
        mainHandler.post {
            destroyRecognizer()
            _state.value = _state.value.copy(isListening = false, isWakeWordMode = false)
        }
    }

    fun clearOverlay() {
        _state.value = VoiceMicState(isWakeWordMode = wakeLoopActive)
        if (wakeLoopActive) {
            mainHandler.postDelayed({ if (wakeLoopActive && !_state.value.isListening) startInternal("en-IN", true) }, 500)
        }
    }

    private fun destroyRecognizer() {
        runCatching {
            recognizer?.stopListening()
            recognizer?.destroy()
        }
        recognizer = null
    }
}
