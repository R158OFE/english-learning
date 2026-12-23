package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AsyncUiState
import com.example.data.ai.GeminiAiRepository
import com.example.data.ai.ListeningLesson
import com.example.data.ai.MockTest
import com.example.data.ai.MultipleChoiceQuestion
import com.example.data.ai.ReadingPassage
import com.example.data.ai.WritingEssayResult
import com.example.data.local.ExamHistoryEntity
import com.example.data.local.LocalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class ChatTurn(
    val isUser: Boolean,
    val text: String,
    val correctedEcho: String? = null,
    val tipVi: String? = null
)

class ReadingViewModel : ViewModel() {
    private val ai = GeminiAiRepository()

    val level = MutableStateFlow("B1")
    val topic = MutableStateFlow("Ẩm thực & Chợ sáng")
    val length = MutableStateFlow("Vừa")

    private val _state = MutableStateFlow<AsyncUiState<ReadingPassage>>(AsyncUiState.Idle)
    val state: StateFlow<AsyncUiState<ReadingPassage>> = _state.asStateFlow()

    fun generate() {
        val lvl = level.value
        val tp = topic.value.ifBlank { "Đời sống hàng ngày" }
        val len = length.value
        _state.value = AsyncUiState.Loading
        viewModelScope.launch {
            try {
                _state.value = AsyncUiState.Success(ai.generateReading(lvl, tp, len))
            } catch (e: TimeoutCancellationException) {
                Log.e("ReadingVM", "Timed out", e)
                _state.value = AsyncUiState.Error("Hết thời gian chờ AI. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ReadingVM", "Failed", e)
                _state.value = AsyncUiState.Error(e.localizedMessage ?: "Không tạo được bài đọc.")
            }
        }
    }
}

class ListeningViewModel : ViewModel() {
    private val ai = GeminiAiRepository()

    val level = MutableStateFlow("B1")
    val topic = MutableStateFlow("Du lịch & Khách sạn")
    val length = MutableStateFlow("Vừa")
    val showSubtitles = MutableStateFlow(true)
    val speed = MutableStateFlow(1.0f)

    private val _state = MutableStateFlow<AsyncUiState<ListeningLesson>>(AsyncUiState.Idle)
    val state: StateFlow<AsyncUiState<ListeningLesson>> = _state.asStateFlow()

    private val _selectedAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val selectedAnswers: StateFlow<Map<Int, Int>> = _selectedAnswers.asStateFlow()

    private val _submitted = MutableStateFlow(false)
    val submitted: StateFlow<Boolean> = _submitted.asStateFlow()

    fun generate() {
        _state.value = AsyncUiState.Loading
        _selectedAnswers.value = emptyMap()
        _submitted.value = false
        val lvl = level.value
        val tp = topic.value.ifBlank { "Đời sống hàng ngày" }
        val len = length.value
        viewModelScope.launch {
            try {
                _state.value = AsyncUiState.Success(ai.generateListening(lvl, tp, len))
            } catch (e: TimeoutCancellationException) {
                Log.e("ListeningVM", "Timed out", e)
                _state.value = AsyncUiState.Error("Hết thời gian chờ AI. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ListeningVM", "Failed", e)
                _state.value = AsyncUiState.Error(e.localizedMessage ?: "Không tạo được bài nghe.")
            }
        }
    }

    fun selectAnswer(questionId: Int, optionIndex: Int) {
        if (_submitted.value) return
        _selectedAnswers.value = _selectedAnswers.value + (questionId to optionIndex)
    }

    fun submitQuiz() {
        _submitted.value = true
    }
}

class SpeakingViewModel : ViewModel() {
    private val ai = GeminiAiRepository()

    val level = MutableStateFlow("B1")
    val topic = MutableStateFlow("Đời sống hàng ngày")
    val sessionActive = MutableStateFlow(false)
    val isSending = MutableStateFlow(false)
    val errorText = MutableStateFlow<String?>(null)

    private val _transcript = MutableStateFlow<List<ChatTurn>>(emptyList())
    val transcript: StateFlow<List<ChatTurn>> = _transcript.asStateFlow()

    fun startSession(onSpeakAi: (String) -> Unit) {
        sessionActive.value = true
        errorText.value = null
        val starter = "Hi! I'm your English speaking partner. Let's talk about ${topic.value} at level ${level.value}. How is your day going?"
        _transcript.value = listOf(ChatTurn(isUser = false, text = starter))
        onSpeakAi(starter)
    }

    fun sendUserSpeech(text: String, onSpeakAi: (String) -> Unit) {
        val clean = text.trim()
        if (clean.isBlank() || isSending.value) return
        errorText.value = null
        if (!sessionActive.value) sessionActive.value = true
        _transcript.value = _transcript.value + ChatTurn(isUser = true, text = clean)
        isSending.value = true
        val history = _transcript.value.map { (if (it.isUser) "Learner" else "AI") to it.text }
        val lvl = level.value
        val tp = topic.value

        viewModelScope.launch {
            try {
                val reply = ai.sendSpeakingTurn(lvl, tp, history, clean)
                _transcript.value = _transcript.value + ChatTurn(
                    isUser = false,
                    text = reply.replyEn,
                    tipVi = reply.tipVi.takeIf(String::isNotBlank)
                )
                onSpeakAi(reply.replyEn)
            } catch (e: TimeoutCancellationException) {
                Log.e("SpeakingVM", "Timed out", e)
                errorText.value = "AI phản hồi quá lâu. Vui lòng thử lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SpeakingVM", "Failed", e)
                errorText.value = e.localizedMessage ?: "Không gửi được lời thoại."
            } finally {
                isSending.value = false
            }
        }
    }

    fun endSession() {
        sessionActive.value = false
    }

    fun clearError() {
        errorText.value = null
    }
}

class WritingViewModel : ViewModel() {
    private val ai = GeminiAiRepository()

    val level = MutableStateFlow("B1")
    val topicTheme = MutableStateFlow("Thói quen hàng ngày")

    val essayTitle = MutableStateFlow("Describe Your Daily Routine")
    val essayPrompt = MutableStateFlow("Write a short paragraph describing your typical weekday and one habit you want to improve.")
    val essayGuidance = MutableStateFlow("Gợi ý: buổi sáng bạn làm gì, công việc/học tập ra sao, buổi tối thư giãn thế nào.")
    val essayDraft = MutableStateFlow("")
    val isLoadingTopic = MutableStateFlow(false)

    private val _essayResult = MutableStateFlow<AsyncUiState<WritingEssayResult>>(AsyncUiState.Idle)
    val essayResult: StateFlow<AsyncUiState<WritingEssayResult>> = _essayResult.asStateFlow()

    // Chat Mirror state
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatTurn(
                isUser = false,
                text = "Hey! Write me anything in English. I will gently mirror a natural corrected version and keep our chat going!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatTurn>> = _chatMessages.asStateFlow()
    val isChatSending = MutableStateFlow(false)
    val chatError = MutableStateFlow<String?>(null)

    fun generateTopic() {
        isLoadingTopic.value = true
        val lvl = level.value
        val theme = topicTheme.value.ifBlank { "Đời sống hàng ngày" }
        viewModelScope.launch {
            try {
                val (t, p, g) = ai.generateWritingTopic(lvl, theme)
                essayTitle.value = t
                essayPrompt.value = p
                essayGuidance.value = g
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WritingVM", "Topic gen failed", e)
                _essayResult.value = AsyncUiState.Error(e.localizedMessage ?: "Không tạo được đề bài.")
            } finally {
                isLoadingTopic.value = false
            }
        }
    }

    fun submitEssay() {
        val draft = essayDraft.value.trim()
        if (draft.length < 10) {
            _essayResult.value = AsyncUiState.Error("Vui lòng viết ít nhất 10 ký tự trước khi nộp bài.")
            return
        }
        _essayResult.value = AsyncUiState.Loading
        val lvl = level.value
        val p = essayPrompt.value
        viewModelScope.launch {
            try {
                _essayResult.value = AsyncUiState.Success(ai.gradeEssay(lvl, p, draft))
            } catch (e: TimeoutCancellationException) {
                Log.e("WritingVM", "Grade timed out", e)
                _essayResult.value = AsyncUiState.Error("Chấm bài quá thời gian chờ. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WritingVM", "Grade failed", e)
                _essayResult.value = AsyncUiState.Error(e.localizedMessage ?: "Không chấm được bài viết.")
            }
        }
    }

    fun sendChatMessage(input: String) {
        val clean = input.trim()
        if (clean.isBlank() || isChatSending.value) return
        chatError.value = null
        val userTurn = ChatTurn(isUser = true, text = clean)
        _chatMessages.value = _chatMessages.value + userTurn
        isChatSending.value = true
        val history = _chatMessages.value.map { (if (it.isUser) "User" else "AI") to it.text }
        val lvl = level.value
        val tp = topicTheme.value

        viewModelScope.launch {
            try {
                val res = ai.sendWritingChat(lvl, tp, history, clean)
                _chatMessages.value = _chatMessages.value + ChatTurn(
                    isUser = false,
                    text = res.replyEn,
                    correctedEcho = res.correctedUserMessage
                )
            } catch (e: TimeoutCancellationException) {
                chatError.value = "Hết thời gian chờ AI. Vui lòng gửi lại."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WritingVM", "Chat mirror failed", e)
                chatError.value = e.localizedMessage ?: "Không gửi được tin nhắn."
            } finally {
                isChatSending.value = false
            }
        }
    }
}

class MockTestViewModel(private val localRepo: LocalRepository) : ViewModel() {
    private val ai = GeminiAiRepository()

    val level = MutableStateFlow("B1")
    val skill = MutableStateFlow("Tổng hợp")
    val questionCount = MutableStateFlow(5)

    private val _testState = MutableStateFlow<AsyncUiState<MockTest>>(AsyncUiState.Idle)
    val testState: StateFlow<AsyncUiState<MockTest>> = _testState.asStateFlow()

    private val _answers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val answers: StateFlow<Map<Int, Int>> = _answers.asStateFlow()

    private val _submitted = MutableStateFlow(false)
    val submitted: StateFlow<Boolean> = _submitted.asStateFlow()

    private var startedAtMs = 0L

    fun generateTest() {
        _testState.value = AsyncUiState.Loading
        _answers.value = emptyMap()
        _submitted.value = false
        val lvl = level.value
        val sk = skill.value
        val cnt = questionCount.value
        viewModelScope.launch {
            try {
                val test = ai.generateMockTest(lvl, sk, cnt)
                startedAtMs = System.currentTimeMillis()
                _testState.value = AsyncUiState.Success(test)
            } catch (e: TimeoutCancellationException) {
                _testState.value = AsyncUiState.Error("Tạo đề quá thời gian chờ. Vui lòng thử lại.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MockTestVM", "Failed", e)
                _testState.value = AsyncUiState.Error(e.localizedMessage ?: "Không tạo được đề luyện.")
            }
        }
    }

    fun selectAnswer(questionId: Int, optionIndex: Int) {
        if (_submitted.value) return
        _answers.value = _answers.value + (questionId to optionIndex)
    }

    fun submitTest() {
        val test = (_testState.value as? AsyncUiState.Success)?.data ?: return
        if (_submitted.value) return
        _submitted.value = true

        val wrong = test.questions.filter { q -> _answers.value[q.id] != q.correctIndex }
        val score = test.questions.size - wrong.size
        val durationSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).toInt().coerceAtLeast(1)

        viewModelScope.launch {
            localRepo.saveExamHistory(
                ExamHistoryEntity(
                    title = test.title,
                    level = test.level,
                    skill = test.skill,
                    score = score,
                    totalQuestions = test.questions.size,
                    durationSeconds = durationSec,
                    wrongQuestionsJson = serializeQuestions(wrong)
                )
            )
        }
    }

    fun retryWrongFromHistory(entity: ExamHistoryEntity) {
        val wrong = parseQuestionsJson(entity.wrongQuestionsJson)
        if (wrong.isEmpty()) return
        startedAtMs = System.currentTimeMillis()
        _answers.value = emptyMap()
        _submitted.value = false
        _testState.value = AsyncUiState.Success(
            MockTest(
                title = "Ôn câu sai: ${entity.title}",
                level = entity.level,
                skill = entity.skill,
                durationMinutes = wrong.size * 2,
                questions = wrong
            )
        )
    }

    fun clearActiveTest() {
        _testState.value = AsyncUiState.Idle
        _answers.value = emptyMap()
        _submitted.value = false
    }

    fun deleteHistory(id: Long) {
        viewModelScope.launch {
            localRepo.deleteExamHistory(id)
        }
    }

    companion object {
        fun serializeQuestions(list: List<MultipleChoiceQuestion>): String {
            val arr = JSONArray()
            list.forEach { q ->
                arr.put(JSONObject().apply {
                    put("id", q.id)
                    put("question", q.question)
                    put("passageOrContext", q.passageOrContext)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanationVi", q.explanationVi)
                })
            }
            return arr.toString()
        }

        fun parseQuestionsJson(jsonStr: String): List<MultipleChoiceQuestion> {
            return try {
                val arr = JSONArray(jsonStr)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    val optsArr = o.optJSONArray("options") ?: JSONArray()
                    val opts = (0 until optsArr.length()).map { optsArr.optString(it) }
                    MultipleChoiceQuestion(
                        id = o.optInt("id", i + 1),
                        question = o.optString("question", ""),
                        passageOrContext = o.optString("passageOrContext", ""),
                        options = opts,
                        correctIndex = o.optInt("correctIndex", 0),
                        explanationVi = o.optString("explanationVi", "")
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
