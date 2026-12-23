package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Query("SELECT * FROM saved_vocab ORDER BY savedAt DESC")
    fun getAllVocab(): Flow<List<VocabEntity>>

    @Query("SELECT COUNT(*) FROM saved_vocab")
    fun getVocabCount(): Flow<Int>

    @Query("SELECT * FROM saved_vocab WHERE normalizedWord = :normalized LIMIT 1")
    suspend fun findByNormalizedWord(normalized: String): VocabEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocab(entity: VocabEntity): Long

    @Query("UPDATE saved_vocab SET mastered = :mastered WHERE id = :id")
    suspend fun setMastered(id: Long, mastered: Boolean)

    @Query("DELETE FROM saved_vocab WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ExamHistoryDao {
    @Query("SELECT * FROM exam_history ORDER BY createdAt DESC")
    fun getAllHistory(): Flow<List<ExamHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entity: ExamHistoryEntity): Long

    @Query("DELETE FROM exam_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FarmDao {
    @Query("SELECT * FROM farm_state WHERE id = 1")
    fun observeFarmState(): Flow<FarmStateEntity?>

    @Query("SELECT * FROM farm_state WHERE id = 1")
    suspend fun getFarmState(): FarmStateEntity?

    @Query("SELECT * FROM farm_state WHERE id = :id")
    suspend fun getFarmStateById(id: Int): FarmStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFarmState(state: FarmStateEntity)
}
