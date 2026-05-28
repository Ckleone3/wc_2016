package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

class SpeechRecognizerHelper(
    private val context: Context,
    private val onStateChanged: (SpeechState) -> Unit,
    private val onResult: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    sealed class SpeechState {
        object Idle : SpeechState()
        object Listening : SpeechState()
        class Recording(val rmsDb: Float) : SpeechState()
        object Processing : SpeechState()
        class Error(val message: String) : SpeechState()
    }

    init {
        mainHandler.post {
            try {
                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                        setRecognitionListener(object : RecognitionListener {
                            override fun onReadyForSpeech(params: Bundle?) {
                                onStateChanged(SpeechState.Listening)
                            }

                            override fun onBeginningOfSpeech() {
                                onStateChanged(SpeechState.Recording(0f))
                            }

                            override fun onRmsChanged(rmsdB: Float) {
                                // rmsdB can be used for animating visual soundwaves
                                onStateChanged(SpeechState.Recording(rmsdB))
                            }

                            override fun onBufferReceived(buffer: ByteArray?) {}

                            override fun onEndOfSpeech() {
                                onStateChanged(SpeechState.Processing)
                            }

                            override fun onError(error: Int) {
                                val errorMsg = when (error) {
                                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                                    SpeechRecognizer.ERROR_CLIENT -> "Client-side error."
                                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissions missing."
                                    SpeechRecognizer.ERROR_NETWORK -> "Network issue."
                                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timed out."
                                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized."
                                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy."
                                    SpeechRecognizer.ERROR_SERVER -> "Server-side error."
                                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Timeout. No speech detected."
                                    else -> "Speech recognizer error: $error"
                                }
                                Log.e("SpeechRecognizerHelper", "Recognizer error: $errorMsg")
                                onStateChanged(SpeechState.Error(errorMsg))
                            }

                            override fun onResults(results: Bundle?) {
                                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                val recognizedText = matches?.firstOrNull()
                                if (!recognizedText.isNullOrEmpty()) {
                                    onResult(recognizedText)
                                } else {
                                    onStateChanged(SpeechState.Error("No text recognized. Try speaking slower."))
                                }
                                onStateChanged(SpeechState.Idle)
                            }

                            override fun onPartialResults(partialResults: Bundle?) {}

                            override fun onEvent(eventType: Int, params: Bundle?) {}
                        })
                    }
                } else {
                    onStateChanged(SpeechState.Error("Speech recognizer is not supported on this device."))
                }
            } catch (e: Exception) {
                Log.e("SpeechRecognizerHelper", "Init failure", e)
                onStateChanged(SpeechState.Error("Failed to init Speech Engine: ${e.message}"))
            }
        }
    }

    fun startListening() {
        mainHandler.post {
            try {
                if (speechRecognizer == null) {
                    onStateChanged(SpeechState.Error("Speech recognition is unavailable."))
                    return@post
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                speechRecognizer?.startListening(intent)
                onStateChanged(SpeechState.Listening)
            } catch (e: Exception) {
                Log.e("SpeechRecognizerHelper", "Start failure", e)
                onStateChanged(SpeechState.Error(e.message ?: "Could not start audio listener."))
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (e: Exception) {
                Log.e("SpeechRecognizerHelper", "Stop failure", e)
            }
        }
    }

    fun destroy() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (e: Exception) {
                Log.e("SpeechRecognizerHelper", "Destroy failure", e)
            }
        }
    }
}
