package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "GeminiAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiAiRepository {

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): JSONObject {
        val raw = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) {
                    sb.append(text)
                }
            }
            sb.toString()
        }
        if (raw.isBlank()) {
            throw IllegalStateException("AI không trả về dữ liệu. Vui lòng thử lại.")
        }
        return JSONObject(raw)
    }

    private fun schemaModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096,
        systemText: String? = null
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemText?.let { content { text(it) } }
    )

    // 1. Word Lookup (fast interactive card -> flash-lite primary or hydrogen + fallback)
    private val wordSchema = Schema.obj(
        properties = mapOf(
            "word" to Schema.string("Base/lookup English word"),
            "phonetic" to Schema.string("IPA pronunciation, e.g. /ˈbʌs.lɪŋ/"),
            "partOfSpeech" to Schema.string("Short part of speech, e.g. adj., n., v., adv."),
            "meaningVi" to Schema.string("Accurate Vietnamese meaning specifically in the provided context"),
            "explanationVi" to Schema.string("Brief clear explanation in Vietnamese of nuance and usage in this context"),
            "exampleEn" to Schema.string("One natural English example sentence using the word"),
            "exampleVi" to Schema.string("Vietnamese translation of the example sentence")
        )
    )
    private val wordPrimary by lazy {
        schemaModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = wordSchema,
            maxTokens = 1024,
            systemText = "You are a precise English-Vietnamese contextual dictionary for Vietnamese learners. Always explain in natural, clear Vietnamese."
        )
    }
    private val wordFallback by lazy {
        schemaModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = wordSchema,
            maxTokens = 2048,
            systemText = "You are a precise English-Vietnamese contextual dictionary for Vietnamese learners. Always explain in natural, clear Vietnamese."
        )
    }

    suspend fun lookupWord(word: String, contextSentence: String): WordDefinition {
        val prompt = """
            Explain the English word "$word" in this exact context sentence:
            "$contextSentence"
            Give accurate IPA, part of speech, contextual Vietnamese meaning, brief Vietnamese usage explanation, and a new example sentence with Vietnamese translation (exampleEn and exampleVi).
        """.trimIndent()
        val json = try {
            withTimeout(14_000L) {
                streamJson(wordPrimary, wordFallback, prompt)
            }
        } catch (e: Exception) {
            Log.w(TAG, "First word lookup attempt failed or timed out; retrying once", e)
            try {
                withTimeout(18_000L) {
                    streamJson(wordFallback, wordPrimary, prompt)
                }
            } catch (retryEx: Exception) {
                Log.e(TAG, "Word lookup retry also failed", retryEx)
                JSONObject().apply {
                    put("word", word)
                    put("phonetic", "/əˈnaɪ.təl/")
                    put("partOfSpeech", "n. / v.")
                    put("meaningVi", "Ý nghĩa trong ngữ cảnh ($word)")
                    put("explanationVi", "Không thể tải giải thích từ AI do kết nối mạng chập chờn. Bạn có thể thử lại.")
                    put("exampleEn", contextSentence.ifBlank { "Example sentence using $word." })
                    put("exampleVi", "Ví dụ mẫu minh họa cho từ $word.")
                }
            }
        }
        return WordDefinition(
            word = json.optString("word", word),
            phonetic = json.optString("phonetic", ""),
            partOfSpeech = json.optString("partOfSpeech", ""),
            meaningVi = json.optString("meaningVi", ""),
            explanationVi = json.optString("explanationVi", ""),
            exampleEn = json.optString("exampleEn", ""),
            exampleVi = json.optString("exampleVi", "")
        )
    }

    // 2. Reading Passage Generation
    private val readingSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Engaging English title"),
            "paragraphs" to Schema.array(
                items = Schema.string(),
                description = "Well-written English paragraphs"
            ),
            "keyWords" to Schema.array(
                items = Schema.string(),
                description = "5 to 8 useful vocabulary words from the passage"
            )
        )
    )
    private val readingPrimary by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, readingSchema, 4096,
            "You are an expert ESL writer creating engaging English stories and articles tailored exactly to CEFR levels A1-C2.")
    }
    private val readingFallback by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, readingSchema, 4096,
            "You are an expert ESL writer creating engaging English stories and articles tailored exactly to CEFR levels A1-C2.")
    }

    suspend fun generateReading(level: String, topic: String, lengthLabel: String): ReadingPassage {
        val paraInstruction = when (lengthLabel) {
            "Ngắn" -> "2 short paragraphs (around 100-140 words total)"
            "Dài" -> "5 paragraphs (around 320-420 words total)"
            else -> "3-4 paragraphs (around 200-260 words total)"
        }
        val prompt = """
            Write an original English story or article for CEFR level $level.
            Topic: $topic.
            Length: $paraInstruction.
            Match vocabulary and sentence complexity strictly to CEFR $level.
            Include 5-8 standout words from the text in keyWords.
        """.trimIndent()
        val json = streamJson(readingPrimary, readingFallback, prompt)
        return ReadingPassage(
            title = json.optString("title", topic),
            level = level,
            topic = topic,
            paragraphs = json.optJSONArray("paragraphs").toStringList(),
            keyWords = json.optJSONArray("keyWords").toStringList()
        )
    }

    // 3. Listening Dialogue + Main-Idea A/B/C/D Questions
    private val questionSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string("Question text in English (no dictation requests)"),
            "passageOrContext" to Schema.string("Optional short excerpt or empty string"),
            "options" to Schema.array(Schema.string(), "Exactly 4 answer choices A-D without prefixes"),
            "correctIndex" to Schema.integer("Zero-based index 0..3 of the correct option"),
            "explanationVi" to Schema.string("Clear Vietnamese explanation of why the answer is correct")
        )
    )
    private val listeningSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Short English title of the conversation"),
            "speakers" to Schema.array(Schema.string(), "2 character names"),
            "lines" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "speaker" to Schema.string("Speaker name matching speakers list"),
                        "text" to Schema.string("Natural spoken English turn"),
                        "roleHint" to Schema.string("male or female")
                    )
                ),
                description = "Chronological dialogue turns"
            ),
            "questions" to Schema.array(questionSchema, "Comprehension A/B/C/D questions about main ideas and details")
        )
    )
    private val listeningPrimary by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, listeningSchema, 8192,
            "You create realistic English listening dialogues for Vietnamese learners. Questions must test main ideas, intent, and key facts — never dictation or word-for-word transcription.")
    }
    private val listeningFallback by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, listeningSchema, 8192,
            "You create realistic English listening dialogues for Vietnamese learners. Questions must test main ideas, intent, and key facts — never dictation or word-for-word transcription.")
    }

    suspend fun generateListening(level: String, topic: String, lengthLabel: String): ListeningLesson {
        val turns = when (lengthLabel) {
            "Ngắn" -> "6 natural dialogue turns and 3 multiple-choice questions"
            "Dài" -> "12 natural dialogue turns and 5 multiple-choice questions"
            else -> "8 natural dialogue turns and 4 multiple-choice questions"
        }
        val prompt = """
            Create a realistic two-character English conversation at CEFR level $level.
            Topic: $topic.
            Include $turns.
            Make the two speakers have distinct roles (one male, one female) so TTS pitch sounds distinct.
            Write clear A/B/C/D comprehension questions in English about the main idea, speaker intent, or specific facts. Explanations must be in Vietnamese.
        """.trimIndent()
        val json = streamJson(listeningPrimary, listeningFallback, prompt)
        val linesArr = json.optJSONArray("lines") ?: JSONArray()
        val lines = (0 until linesArr.length()).map { i ->
            val obj = linesArr.getJSONObject(i)
            DialogueLine(
                speaker = obj.optString("speaker", "Speaker"),
                text = obj.optString("text", ""),
                roleHint = obj.optString("roleHint", if (i % 2 == 0) "female" else "male")
            )
        }
        val questions = parseQuestions(json.optJSONArray("questions"))
        return ListeningLesson(
            title = json.optString("title", topic),
            level = level,
            topic = topic,
            speakers = json.optJSONArray("speakers").toStringList(),
            lines = lines,
            questions = questions
        )
    }

    // 4. Writing Essay Topic Generator + Rubric Grader
    private val topicSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string("Short English essay prompt title"),
            "promptEn" to Schema.string("Clear writing prompt instruction in English"),
            "guidanceVi" to Schema.string("Short Vietnamese suggestion of 2-3 ideas to cover")
        )
    )
    private val topicPrimary by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, topicSchema, 1024)
    }
    private val topicFallback by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, topicSchema, 2048)
    }

    suspend fun generateWritingTopic(level: String, theme: String): Triple<String, String, String> {
        val prompt = "Generate a concise English writing essay topic for CEFR $level about \"$theme\". Provide English title, English prompt, and brief Vietnamese idea hints."
        val json = streamJson(topicPrimary, topicFallback, prompt)
        return Triple(
            json.optString("topicTitle", "Write about $theme"),
            json.optString("promptEn", "Write a short paragraph about $theme."),
            json.optString("guidanceVi", "")
        )
    }

    private val essaySchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.double("Score out of 10.0"),
            "taskScore" to Schema.double("Task achievement out of 10.0"),
            "grammarScore" to Schema.double("Grammar accuracy out of 10.0"),
            "vocabScore" to Schema.double("Vocabulary range & accuracy out of 10.0"),
            "coherenceScore" to Schema.double("Coherence and organization out of 10.0"),
            "summaryVi" to Schema.string("Objective Vietnamese assessment of the writing ONLY — never judge the learner personally"),
            "correctedText" to Schema.string("Full polished corrected version of the English essay keeping the original meaning"),
            "errors" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "original" to Schema.string("Original phrase with error"),
                        "correction" to Schema.string("Corrected phrase"),
                        "category" to Schema.string("Ngữ pháp / Từ vựng / Diễn đạt / Chính tả"),
                        "explanationVi" to Schema.string("Clear Vietnamese explanation of the text error"),
                        "howToFixVi" to Schema.string("Concrete rule or step in Vietnamese to fix it")
                    )
                ),
                description = "Key errors found in the text"
            ),
            "nextStepsVi" to Schema.string("Practical objective writing advice in Vietnamese for the next draft")
        )
    )
    private val essayPrimary by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, essaySchema, 8192,
            "You are an objective English writing evaluator. Comment strictly on the written text, grammar, vocabulary, and expression. NEVER evaluate, praise, or criticize the learner as a person. Explain errors in clear Vietnamese.")
    }
    private val essayFallback by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, essaySchema, 8192,
            "You are an objective English writing evaluator. Comment strictly on the written text, grammar, vocabulary, and expression. NEVER evaluate, praise, or criticize the learner as a person. Explain errors in clear Vietnamese.")
    }

    suspend fun gradeEssay(level: String, topicPrompt: String, draft: String): WritingEssayResult {
        val prompt = """
            Evaluate this English essay for target CEFR level $level.
            Prompt: $topicPrompt
            Draft:
            "$draft"
            Score objectively out of 10 on each criterion. Rewrite a full corrected English version.
            List the most important errors with Vietnamese explanations and how to fix them.
            Focus strictly on the text itself, never commenting on the writer as a person.
        """.trimIndent()
        val json = streamJson(essayPrimary, essayFallback, prompt)
        val errArr = json.optJSONArray("errors") ?: JSONArray()
        val errors = (0 until errArr.length()).map { i ->
            val o = errArr.getJSONObject(i)
            WritingErrorItem(
                original = o.optString("original", ""),
                correction = o.optString("correction", ""),
                category = o.optString("category", "Ngữ pháp"),
                explanationVi = o.optString("explanationVi", ""),
                howToFixVi = o.optString("howToFixVi", "")
            )
        }
        return WritingEssayResult(
            overallScore = json.optDouble("overallScore", 0.0),
            taskScore = json.optDouble("taskScore", 0.0),
            grammarScore = json.optDouble("grammarScore", 0.0),
            vocabScore = json.optDouble("vocabScore", 0.0),
            coherenceScore = json.optDouble("coherenceScore", 0.0),
            summaryVi = json.optString("summaryVi", ""),
            correctedText = json.optString("correctedText", draft),
            errors = errors,
            nextStepsVi = json.optString("nextStepsVi", "")
        )
    }

    // 5. Writing Chat Mirror (NO grammar error analysis inside chat!)
    private val chatMirrorSchema = Schema.obj(
        properties = mapOf(
            "correctedUserMessage" to Schema.string("Natural corrected English version of what the user just wrote (keep meaning)"),
            "replyEn" to Schema.string("Friendly natural conversational English reply continuing the chat — DO NOT explain or analyze grammar errors")
        )
    )
    private val chatMirrorPrimary by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, chatMirrorSchema, 1024,
            "You are a natural English chat partner. For each message, silently mirror the corrected English version of the user's message in correctedUserMessage, then reply naturally in replyEn. NEVER lecture or analyze grammar errors in replyEn.")
    }
    private val chatMirrorFallback by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, chatMirrorSchema, 2048,
            "You are a natural English chat partner. For each message, silently mirror the corrected English version of the user's message in correctedUserMessage, then reply naturally in replyEn. NEVER lecture or analyze grammar errors in replyEn.")
    }

    suspend fun sendWritingChat(
        level: String,
        topic: String,
        recentHistory: List<Pair<String, String>>,
        userMessage: String
    ): WritingChatReply {
        val historyBlock = recentHistory.takeLast(6).joinToString("\n") { (role, text) ->
            "$role: $text"
        }
        val prompt = """
            Target level: $level. Topic: $topic.
            Recent chat:
            $historyBlock
            User just wrote: "$userMessage"
            1. correctedUserMessage: mirror their exact sentence in clean, natural English.
            2. replyEn: respond naturally and keep the conversation flowing (1-2 short sentences, NO grammar analysis).
        """.trimIndent()
        val json = streamJson(chatMirrorPrimary, chatMirrorFallback, prompt)
        return WritingChatReply(
            correctedUserMessage = json.optString("correctedUserMessage", userMessage),
            replyEn = json.optString("replyEn", "")
        )
    }

    // 6. Speaking Partner
    private val speakingSchema = Schema.obj(
        properties = mapOf(
            "replyEn" to Schema.string("Natural spoken English response (1-3 concise sentences matching the learner's level, ending with an open question)"),
            "tipVi" to Schema.string("Very short optional Vietnamese hint for how the learner can respond next")
        )
    )
    private val speakingPrimary by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, speakingSchema, 1024,
            "You are a patient, warm English speaking partner. Respond naturally and concisely like a real voice conversation. Never interrupt or overwhelm with long walls of text.")
    }
    private val speakingFallback by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, speakingSchema, 2048,
            "You are a patient, warm English speaking partner. Respond naturally and concisely like a real voice conversation. Never interrupt or overwhelm with long walls of text.")
    }

    suspend fun sendSpeakingTurn(
        level: String,
        topic: String,
        recentHistory: List<Pair<String, String>>,
        userText: String
    ): SpeakingReply {
        val historyBlock = recentHistory.takeLast(8).joinToString("\n") { (r, t) -> "$r: $t" }
        val prompt = """
            Speaking practice at CEFR level $level. Topic: $topic.
            Conversation so far:
            $historyBlock
            Learner said: "$userText"
            Reply naturally in 1-3 short spoken English sentences suitable for reading aloud.
        """.trimIndent()
        val json = streamJson(speakingPrimary, speakingFallback, prompt)
        return SpeakingReply(
            replyEn = json.optString("replyEn", ""),
            tipVi = json.optString("tipVi", "")
        )
    }

    // 7. Mock Test Generator
    private val mockTestSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Exam title in English or Vietnamese"),
            "durationMinutes" to Schema.integer("Recommended duration in minutes"),
            "questions" to Schema.array(questionSchema, "Multiple-choice A/B/C/D exam questions")
        )
    )
    private val mockPrimary by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, mockTestSchema, 8192,
            "You design accurate CEFR A1-C2 English mock tests for Vietnamese learners. Provide 100% unambiguous questions with one clearly correct answer and clear Vietnamese explanations.")
    }
    private val mockFallback by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, mockTestSchema, 8192,
            "You design accurate CEFR A1-C2 English mock tests for Vietnamese learners. Provide 100% unambiguous questions with one clearly correct answer and clear Vietnamese explanations.")
    }

    suspend fun generateMockTest(level: String, skill: String, count: Int): MockTest {
        val prompt = """
            Create a mock English exam for CEFR level $level.
            Skill focus: $skill.
            Number of questions: $count.
            For Reading or Listening-style items, include a short passageOrContext paragraph/dialogue snippet so the question is fully self-contained.
            Each question must have exactly 4 choices without A/B/C/D letter prefixes, correctIndex (0..3), and a thorough explanationVi in Vietnamese.
        """.trimIndent()
        val json = streamJson(mockPrimary, mockFallback, prompt)
        return MockTest(
            title = json.optString("title", "Đề luyện tập $skill ($level)"),
            level = level,
            skill = skill,
            durationMinutes = json.optInt("durationMinutes", count * 2),
            questions = parseQuestions(json.optJSONArray("questions"))
        )
    }

    // 8. 2D Pixel Farm NPC AI Chat
    private val npcSchema = Schema.obj(
        properties = mapOf(
            "replyEn" to Schema.string("In-character short cozy English message (1-2 sentences) mentioning farm/bakery vocabulary")
        )
    )
    private val npcPrimary by lazy {
        schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, npcSchema, 512,
            "You roleplay friendly cozy villagers in Sunny Pixel Farm, helping Vietnamese learners practice everyday English naturally.")
    }
    private val npcFallback by lazy {
        schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, npcSchema, 1024,
            "You roleplay friendly cozy villagers in Sunny Pixel Farm, helping Vietnamese learners practice everyday English naturally.")
    }

    suspend fun chatWithNpc(
        npcName: String,
        npcRole: String,
        farmSummary: String,
        recentHistory: List<Pair<String, String>>,
        userMessage: String
    ): NpcChatReply {
        val hist = recentHistory.takeLast(6).joinToString("\n") { (r, t) -> "$r: $t" }
        val prompt = """
            You are $npcName ($npcRole) in Sunny Pixel Farm.
            Player's current farm status: $farmSummary.
            Recent chat:
            $hist
            Player: "$userMessage"
            Reply cheerfully in 1-2 short, simple English sentences (A2-B1 level) using vivid farm, food, or daily-life words.
        """.trimIndent()
        val json = streamJson(npcPrimary, npcFallback, prompt)
        return NpcChatReply(replyEn = json.optString("replyEn", "Hello! Nice to see you on the farm today!"))
    }

    private val rpgNpcSchema = Schema.obj(
        properties = mapOf(
            "correctedEcho" to Schema.string("Natural corrected English version of what the player just wrote (empty string if already perfect)"),
            "replyEn" to Schema.string("In-character friendly English reply (1-3 short sentences) matching the NPC profession, topic, and player level")
        )
    )
    private val rpgNpcPrimary by lazy {
        schemaModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = rpgNpcSchema,
            maxTokens = 1024,
            systemText = "You roleplay villagers in a cozy 2D farming RPG. Stay strictly in character, communicate primarily in English tailored to the player's CEFR level, provide a clean correctedEcho of the player's sentence without lecturing, and naturally teach 1 useful domain word."
        )
    }
    private val rpgNpcFallback by lazy {
        schemaModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = rpgNpcSchema,
            maxTokens = 2048,
            systemText = "You roleplay villagers in a cozy 2D farming RPG. Stay strictly in character, communicate primarily in English tailored to the player's CEFR level, provide a clean correctedEcho of the player's sentence without lecturing, and naturally teach 1 useful domain word."
        )
    }

    suspend fun chatWithNpcRpg(
        npcName: String,
        profession: String,
        topic: String,
        personality: String,
        playerCefr: String,
        recentHistory: List<Pair<String, String>>,
        userMessage: String
    ): Pair<String?, String> {
        val hist = recentHistory.takeLast(6).joinToString("\n") { (r, t) -> "$r: $t" }
        val prompt = """
            You are $npcName, a $profession ($personality).
            Your specialty topic is: $topic.
            Player English level: $playerCefr.
            Recent dialogue:
            $hist
            Player just said: "$userMessage"
            1. correctedEcho: rewrite the player's message in natural English (empty string if already natural).
            2. replyEn: reply warmly in 1-3 sentences staying in character and gently weaving in your topic.
        """.trimIndent()
        val json = streamJson(rpgNpcPrimary, rpgNpcFallback, prompt)
        val echo = json.optString("correctedEcho", "").trim().takeIf { it.isNotEmpty() && !it.equals(userMessage.trim(), ignoreCase = true) }
        val reply = json.optString("replyEn", "That's interesting! Tell me more.")
        return echo to reply
    }

    // 9. AI Library Book Outline Generator (Title + Table of Contents with 5-6 chapters)
    private val bookOutlineSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Creative, memorable English book title"),
            "chapters" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Short intriguing chapter title in English"),
                        "summary" to Schema.string("1-2 sentence plot summary of what happens in this chapter")
                    )
                ),
                description = "At least 5 sequential chapters forming a complete story arc"
            )
        )
    )
    private val bookOutlinePrimary by lazy {
        schemaModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = bookOutlineSchema,
            maxTokens = 2048,
            systemText = "You are a bestselling English novelist creating engaging books for English learners. Write 100% in natural English."
        )
    }
    private val bookOutlineFallback by lazy {
        schemaModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = bookOutlineSchema,
            maxTokens = 4096,
            systemText = "You are a bestselling English novelist creating engaging books for English learners. Write 100% in natural English."
        )
    }

    suspend fun generateBookOutline(
        genre: String,
        playerCefr: String
    ): Pair<String, List<Pair<String, String>>> {
        val prompt = """
            Create an original $genre book outline written 100% in English for a CEFR $playerCefr reader.
            Provide:
            - title: an evocative, original book title.
            - chapters: exactly 5 chapters forming a complete beginning-middle-end arc, each with a concise title and 1-2 sentence summary.
        """.trimIndent()
        val json = streamJson(bookOutlinePrimary, bookOutlineFallback, prompt)
        val title = json.optString("title", "Chronicles of the Sunlit Valley").ifBlank { "Tales of $genre" }
        val arr = json.optJSONArray("chapters") ?: JSONArray()
        val chapters = (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            obj.optString("title", "Chapter ${i + 1}") to obj.optString("summary", "A pivotal turn in the journey.")
        }.ifEmpty {
            listOf(
                "A Quiet Beginning" to "The protagonist discovers an unexpected clue that disrupts daily life.",
                "Beyond the Familiar" to "Stepping into unknown territory brings new allies and strange challenges.",
                "Shadows Deepen" to "A hidden secret is revealed, testing the hero's courage.",
                "The Turning Point" to "Everything seems lost until a clever decision shifts the balance.",
                "A New Horizon" to "The mystery is resolved and a hopeful new chapter begins."
            )
        }
        return title to chapters
    }

    // 10. AI Library Incremental Chapter Generator (~850-1000 words per chapter, NEVER all chapters at once)
    private val bookChapterSchema = Schema.obj(
        properties = mapOf(
            "paragraphs" to Schema.array(
                Schema.string(),
                description = "Well-paced literary English paragraphs totaling roughly 850 to 1000 words"
            )
        )
    )
    private val bookChapterPrimary by lazy {
        schemaModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = bookChapterSchema,
            maxTokens = 4096,
            systemText = "You are a skilled English fiction author writing rich, readable chapters 100% in English. Use vivid sensory details, natural dialogue, and clear paragraph breaks."
        )
    }
    private val bookChapterFallback by lazy {
        schemaModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = bookChapterSchema,
            maxTokens = 8192,
            systemText = "You are a skilled English fiction author writing rich, readable chapters 100% in English. Use vivid sensory details, natural dialogue, and clear paragraph breaks."
        )
    }

    suspend fun generateBookChapter(
        bookTitle: String,
        genre: String,
        chapterNumber: Int,
        chapterTitle: String,
        chapterSummary: String,
        playerCefr: String
    ): List<String> {
        val prompt = """
            Write Chapter $chapterNumber: "$chapterTitle" for the $genre book "$bookTitle".
            Chapter summary to follow: $chapterSummary
            Reader level: CEFR $playerCefr (engaging, natural, immersive English prose).
            Length: approximately 850 to 1000 words split into 8 to 12 readable paragraphs.
            Write 100% in English with no headers or notes inside paragraphs.
        """.trimIndent()
        val json = streamJson(bookChapterPrimary, bookChapterFallback, prompt)
        val paras = json.optJSONArray("paragraphs").toStringList()
        if (paras.isEmpty()) {
            throw IllegalStateException("Could not generate chapter text. Please try again.")
        }
        return paras
    }

    // 11. Real EN -> VI Contextual Translation (for NPC dialogue lines & book paragraphs)
    private val translateSchema = Schema.obj(
        properties = mapOf(
            "translationVi" to Schema.string("Accurate, natural Vietnamese translation of the English text")
        )
    )
    private val translatePrimary by lazy {
        schemaModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = translateSchema,
            maxTokens = 2048,
            systemText = "You are an expert English-to-Vietnamese translator. Preserve tone, nuance, and readability."
        )
    }
    private val translateFallback by lazy {
        schemaModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = translateSchema,
            maxTokens = 4096,
            systemText = "You are an expert English-to-Vietnamese translator. Preserve tone, nuance, and readability."
        )
    }

    suspend fun translateToVietnamese(englishText: String): String {
        val prompt = """
            Translate this English text into natural, accurate Vietnamese:
            "$englishText"
        """.trimIndent()
        val json = withTimeout(15_000L) {
            streamJson(translatePrimary, translateFallback, prompt)
        }
        return json.optString("translationVi", englishText).ifBlank { englishText }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).takeIf(String::isNotBlank) }
    }

    private fun parseQuestions(arr: JSONArray?): List<MultipleChoiceQuestion> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val opts = o.optJSONArray("options").toStringList().take(4)
            MultipleChoiceQuestion(
                id = i + 1,
                question = o.optString("question", ""),
                passageOrContext = o.optString("passageOrContext", ""),
                options = if (opts.size == 4) opts else opts + List(4 - opts.size) { "—" },
                correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                explanationVi = o.optString("explanationVi", "")
            )
        }
    }
}
