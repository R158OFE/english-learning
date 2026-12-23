package com.example.data.ai

data class WordDefinition(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaningVi: String,
    val explanationVi: String,
    val exampleEn: String,
    val exampleVi: String
)

data class ReadingPassage(
    val title: String,
    val level: String,
    val topic: String,
    val paragraphs: List<String>,
    val keyWords: List<String>
)

data class DialogueLine(
    val speaker: String,
    val text: String,
    val roleHint: String
)

data class MultipleChoiceQuestion(
    val id: Int,
    val question: String,
    val passageOrContext: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanationVi: String
)

data class ListeningLesson(
    val title: String,
    val level: String,
    val topic: String,
    val speakers: List<String>,
    val lines: List<DialogueLine>,
    val questions: List<MultipleChoiceQuestion>
)

data class WritingErrorItem(
    val original: String,
    val correction: String,
    val category: String,
    val explanationVi: String,
    val howToFixVi: String
)

data class WritingEssayResult(
    val overallScore: Double,
    val taskScore: Double,
    val grammarScore: Double,
    val vocabScore: Double,
    val coherenceScore: Double,
    val summaryVi: String,
    val correctedText: String,
    val errors: List<WritingErrorItem>,
    val nextStepsVi: String
)

data class WritingChatReply(
    val correctedUserMessage: String,
    val replyEn: String
)

data class SpeakingReply(
    val replyEn: String,
    val tipVi: String
)

data class MockTest(
    val title: String,
    val level: String,
    val skill: String,
    val durationMinutes: Int,
    val questions: List<MultipleChoiceQuestion>
)

data class NpcChatReply(
    val replyEn: String
)

sealed interface AsyncUiState<out T> {
    data object Idle : AsyncUiState<Nothing>
    data object Loading : AsyncUiState<Nothing>
    data class Success<T>(val data: T) : AsyncUiState<T>
    data class Error(val message: String) : AsyncUiState<Nothing>
}
