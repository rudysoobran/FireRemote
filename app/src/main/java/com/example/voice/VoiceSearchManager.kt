package com.example.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class VoiceSearchUiState(
    val isAvailable: Boolean = true,
    val hasMicPermission: Boolean = false,
    val isListening: Boolean = false,
    val transcript: String = "",
    val rmsNormalized: Float = 0f,
    val errorMessage: String? = null,
)

class VoiceSearchManager(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow(
        VoiceSearchUiState(
            isAvailable = SpeechRecognizer.isRecognitionAvailable(context),
            hasMicPermission = checkMicPermission(),
        )
    )
    val state: StateFlow<VoiceSearchUiState> = _state.asStateFlow()

    fun checkMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED

    fun refreshPermissionAndAvailability() {
        _state.value = _state.value.copy(
            isAvailable = SpeechRecognizer.isRecognitionAvailable(context),
            hasMicPermission = checkMicPermission(),
        )
    }

    fun updateTranscript(text: String) {
        _state.value = _state.value.copy(transcript = text, errorMessage = null)
    }

    fun startListening() {
        val hasPerm = checkMicPermission()
        val available = SpeechRecognizer.isRecognitionAvailable(context)
        _state.value = _state.value.copy(
            hasMicPermission = hasPerm,
            isAvailable = available,
            errorMessage = null,
        )
        if (!hasPerm || !available) return

        mainHandler.post {
            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                        setRecognitionListener(createListener())
                    }
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                _state.value = _state.value.copy(
                    isListening = true,
                    rmsNormalized = 0.1f,
                    errorMessage = null,
                )
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isListening = false,
                    rmsNormalized = 0f,
                    errorMessage = e.localizedMessage ?: "Unable to start microphone.",
                )
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {
                // Ignored
            }
            _state.value = _state.value.copy(
                isListening = false,
                rmsNormalized = 0f,
            )
        }
    }

    fun resetSession() {
        stopListening()
        _state.value = _state.value.copy(
            transcript = "",
            errorMessage = null,
            rmsNormalized = 0f,
        )
    }

    private fun createListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.value = _state.value.copy(isListening = true, errorMessage = null)
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            _state.value = _state.value.copy(rmsNormalized = normalized)
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _state.value = _state.value.copy(isListening = false, rmsNormalized = 0f)
        }

        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Try speaking again."
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap mic to retry."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "Speech recognition requires an active connection."
                else -> "Could not recognize speech (code $error)."
            }
            _state.value = _state.value.copy(
                isListening = false,
                rmsNormalized = 0f,
                errorMessage = message,
            )
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = matches?.firstOrNull().orEmpty()
            _state.value = _state.value.copy(
                isListening = false,
                rmsNormalized = 0f,
                transcript = best.ifBlank { _state.value.transcript },
            )
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
            if (!partial.isNullOrBlank()) {
                _state.value = _state.value.copy(transcript = partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
            } catch (_: Exception) {
                // Ignored
            }
            speechRecognizer = null
        }
    }
}
