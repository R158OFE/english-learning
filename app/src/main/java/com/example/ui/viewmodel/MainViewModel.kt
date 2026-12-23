package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TtsSpeaker
import com.example.data.ai.AsyncUiState
import com.example.data.ai.GeminiAiRepository
import com.example.data.ai.WordDefinition
import com.example.data.local.AppDatabase
import com.example.data.local.ExamHistoryEntity
import com.example.data.local.LocalRepository
import com.example.data.local.VocabEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LookupSheetState(
    val isVisible: Boolean = false,
    val selectedWord: String = "",
    val contextSentence: String = "",
    val source: String = "",
    val isSaved: Boolean = false,
    val definitionState: AsyncUiState<WordDefinition> = AsyncUiState.Idle
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val localRepo = LocalRepository(AppDatabase.getInstance(application))
    val aiRepo = GeminiAiRepository()
    val ttsSpeaker = TtsSpeaker(application)

    val allVocab: StateFlow<List<VocabEntity>> = localRepo.allVocab
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vocabCount: StateFlow<Int> = localRepo.vocabCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val examHistory: StateFlow<List<ExamHistoryEntity>> = localRepo.examHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _lookupState = MutableStateFlow(LookupSheetState())
    val lookupState: StateFlow<LookupSheetState> = _lookupState.asStateFlow()

    fun openWordLookup(rawWord: String, contextSentence: String, source: String) {
        val clean = rawWord.trim().trim { !it.isLetterOrDigit() && it != '\'' && it != '-' }
        if (clean.isBlank()) return

        _lookupState.value = LookupSheetState(
            isVisible = true,
            selectedWord = clean,
            contextSentence = contextSentence.ifBlank { clean },
            source = source,
            isSaved = false,
            definitionState = AsyncUiState.Loading
        )

        viewModelScope.launch {
            val saved = localRepo.isWordSaved(clean)
            _lookupState.value = _lookupState.value.copy(isSaved = saved)
            try {
                val def = aiRepo.lookupWord(clean, contextSentence.ifBlank { clean })
                _lookupState.value = _lookupState.value.copy(
                    definitionState = AsyncUiState.Success(def)
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "Word lookup timed out", e)
                _lookupState.value = _lookupState.value.copy(
                    definitionState = AsyncUiState.Error("Hết thời gian chờ AI. Vui lòng thử lại.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Word lookup failed", e)
                _lookupState.value = _lookupState.value.copy(
                    definitionState = AsyncUiState.Error(
                        e.localizedMessage ?: "Không tra được từ lúc này. Kiểm tra kết nối mạng và thử lại."
                    )
                )
            }
        }
    }

    fun retryWordLookup() {
        val cur = _lookupState.value
        if (cur.selectedWord.isNotBlank()) {
            openWordLookup(cur.selectedWord, cur.contextSentence, cur.source)
        }
    }

    fun closeWordLookup() {
        _lookupState.value = _lookupState.value.copy(isVisible = false)
    }

    fun saveCurrentLookupWord() {
        val cur = _lookupState.value
        val def = (cur.definitionState as? AsyncUiState.Success)?.data ?: return
        viewModelScope.launch {
            localRepo.saveVocab(
                word = def.word.ifBlank { cur.selectedWord },
                phonetic = def.phonetic,
                partOfSpeech = def.partOfSpeech,
                meaningVi = def.meaningVi,
                explanationVi = def.explanationVi,
                exampleEn = def.exampleEn,
                exampleVi = def.exampleVi,
                contextSentence = cur.contextSentence,
                source = cur.source
            )
            _lookupState.value = _lookupState.value.copy(isSaved = true)
        }
    }

    fun saveQuickFarmVocab(
        word: String,
        partOfSpeech: String,
        meaningVi: String,
        exampleEn: String,
        exampleVi: String,
        source: String,
        phonetic: String = "",
        explanationVi: String = "Từ vựng thu hoạch từ nông trại 2D RPG."
    ) {
        viewModelScope.launch {
            localRepo.saveVocab(
                word = word,
                phonetic = phonetic,
                partOfSpeech = partOfSpeech,
                meaningVi = meaningVi,
                explanationVi = explanationVi,
                exampleEn = exampleEn,
                exampleVi = exampleVi,
                contextSentence = exampleEn,
                source = source
            )
        }
    }

    fun toggleMastered(item: VocabEntity) {
        viewModelScope.launch {
            localRepo.setVocabMastered(item.id, !item.mastered)
        }
    }

    fun deleteVocab(id: Long) {
        viewModelScope.launch {
            localRepo.deleteVocab(id)
        }
    }

    fun speak(text: String) {
        ttsSpeaker.speakWordOrSentence(text)
    }

    override fun onCleared() {
        super.onCleared()
        ttsSpeaker.release()
    }
}
