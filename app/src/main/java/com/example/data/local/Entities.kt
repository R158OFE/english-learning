package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_vocab")
data class VocabEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val normalizedWord: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaningVi: String,
    val explanationVi: String,
    val exampleEn: String,
    val exampleVi: String,
    val contextSentence: String,
    val source: String,
    val savedAt: Long = System.currentTimeMillis(),
    val mastered: Boolean = false
)

@Entity(tableName = "exam_history")
data class ExamHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val level: String,
    val skill: String,
    val score: Int,
    val totalQuestions: Int,
    val durationSeconds: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val wrongQuestionsJson: String
)

@Entity(tableName = "farm_state")
data class FarmStateEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 260,
    val xp: Int = 0,
    val level: Int = 1,
    val plotsJson: String,
    val animalsJson: String,
    val inventoryJson: String
)
