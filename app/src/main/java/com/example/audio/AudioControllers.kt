package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.ai.DialogueLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsSpeaker(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ready = false

    private val _isAvailable = MutableStateFlow(true)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeTurnIndex = MutableStateFlow(-1)
    val activeTurnIndex: StateFlow<Int> = _activeTurnIndex.asStateFlow()

    private var speed: Float = 1.0f
    private var dialogueQueue: List<DialogueLine> = emptyList()
    private var currentQueueIndex = 0
    private var playingDialogue = false
    private var paused = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val langResult = tts?.setLanguage(Locale.US)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.ENGLISH)
            }
            ready = true
            _isAvailable.value = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    if (playingDialogue && !paused && utteranceId?.startsWith("turn_") == true) {
                        val nextIdx = currentQueueIndex + 1
                        if (nextIdx < dialogueQueue.size) {
                            currentQueueIndex = nextIdx
                            speakDialogueTurn(nextIdx)
                        } else {
                            playingDialogue = false
                            _isSpeaking.value = false
                            _activeTurnIndex.value = -1
                        }
                    } else {
                        _isSpeaking.value = false
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    playingDialogue = false
                }
            })
        } else {
            ready = false
            _isAvailable.value = false
            Log.w("TtsSpeaker", "TextToSpeech init failed with status=$status")
        }
    }

    fun setSpeed(rate: Float) {
        speed = rate.coerceIn(0.6f, 1.8f)
        tts?.setSpeechRate(speed)
    }

    fun speakWordOrSentence(text: String) {
        if (!ready || text.isBlank()) return
        playingDialogue = false
        paused = false
        _activeTurnIndex.value = -1
        tts?.setPitch(1.0f)
        tts?.setSpeechRate(speed)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "single_${System.currentTimeMillis()}")
    }

    fun startDialogue(lines: List<DialogueLine>, startIndex: Int = 0) {
        if (!ready || lines.isEmpty()) return
        dialogueQueue = lines
        currentQueueIndex = startIndex.coerceIn(0, lines.lastIndex)
        playingDialogue = true
        paused = false
        speakDialogueTurn(currentQueueIndex)
    }

    fun pauseDialogue() {
        paused = true
        playingDialogue = false
        tts?.stop()
        _isSpeaking.value = false
    }

    fun resumeDialogue() {
        if (dialogueQueue.isEmpty()) return
        paused = false
        playingDialogue = true
        val resumeIdx = _activeTurnIndex.value.coerceIn(0, dialogueQueue.lastIndex)
        currentQueueIndex = resumeIdx
        speakDialogueTurn(resumeIdx)
    }

    fun replayDialogue() {
        if (dialogueQueue.isEmpty()) return
        startDialogue(dialogueQueue, 0)
    }

    fun stop() {
        playingDialogue = false
        paused = false
        _isSpeaking.value = false
        _activeTurnIndex.value = -1
        tts?.stop()
    }

    private fun speakDialogueTurn(index: Int) {
        val line = dialogueQueue.getOrNull(index) ?: return
        _activeTurnIndex.value = index
        val pitch = if (line.roleHint.lowercase().contains("male") && !line.roleHint.lowercase().contains("female")) 0.88f else 1.08f
        tts?.setPitch(pitch)
        tts?.setSpeechRate(speed)
        tts?.speak(line.text, TextToSpeech.QUEUE_FLUSH, null, "turn_$index")
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

class SpeechInputHelper(
    context: Context,
    private val onPartialText: (String) -> Unit,
    private val onFinalText: (String) -> Unit,
    private val onError: (String) -> Unit,
    private val onListeningChanged: (Boolean) -> Unit
) {
    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null

    val isRecognitionAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening() {
        if (!isRecognitionAvailable) {
            onError("Thiết bị không hỗ trợ nhận dạng giọng nói trực tiếp. Bạn có thể gõ tin nhắn bên dưới.")
            onListeningChanged(false)
            return
        }
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) = onListeningChanged(true)
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onError(error: Int) {
                        onListeningChanged(false)
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "Chưa nghe rõ câu nói. Bạn hãy thử nói lại hoặc nhập chữ nhé."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Hết thời gian chờ giọng nói."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Chưa được cấp quyền micro."
                            SpeechRecognizer.ERROR_AUDIO -> "Không truy cập được micro trên thiết bị."
                            else -> "Nhận dạng giọng nói tạm gián đoạn. Bạn có thể nhập chữ."
                        }
                        onError(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        onListeningChanged(false)
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!text.isNullOrBlank()) {
                            onFinalText(text)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!text.isNullOrBlank()) onPartialText(text)
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
            }
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            Log.e("SpeechInputHelper", "Failed starting recognizer", e)
            onListeningChanged(false)
            onError("Không mở được micro. Hãy dùng ô nhập chữ bên dưới.")
        }
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
        onListeningChanged(false)
    }

    fun release() {
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }
}
