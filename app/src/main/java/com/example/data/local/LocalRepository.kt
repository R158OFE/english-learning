package com.example.data.local

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class LocalRepository(private val db: AppDatabase) {
    private val vocabDao = db.vocabDao()
    private val examDao = db.examHistoryDao()
    private val farmDao = db.farmDao()

    val allVocab: Flow<List<VocabEntity>> = vocabDao.getAllVocab()
    val vocabCount: Flow<Int> = vocabDao.getVocabCount()
    val examHistory: Flow<List<ExamHistoryEntity>> = examDao.getAllHistory()
    val farmState: Flow<FarmStateEntity?> = farmDao.observeFarmState()

    suspend fun saveVocab(
        word: String,
        phonetic: String,
        partOfSpeech: String,
        meaningVi: String,
        explanationVi: String,
        exampleEn: String,
        exampleVi: String,
        contextSentence: String,
        source: String
    ): Long {
        val cleanWord = word.trim()
        val normalized = cleanWord.lowercase()
        val existing = vocabDao.findByNormalizedWord(normalized)
        if (existing != null) {
            return vocabDao.insertVocab(
                existing.copy(
                    phonetic = phonetic.ifBlank { existing.phonetic },
                    partOfSpeech = partOfSpeech.ifBlank { existing.partOfSpeech },
                    meaningVi = meaningVi,
                    explanationVi = explanationVi,
                    exampleEn = exampleEn,
                    exampleVi = exampleVi,
                    contextSentence = contextSentence.ifBlank { existing.contextSentence },
                    source = source,
                    savedAt = System.currentTimeMillis()
                )
            )
        }
        return vocabDao.insertVocab(
            VocabEntity(
                word = cleanWord,
                normalizedWord = normalized,
                phonetic = phonetic,
                partOfSpeech = partOfSpeech,
                meaningVi = meaningVi,
                explanationVi = explanationVi,
                exampleEn = exampleEn,
                exampleVi = exampleVi,
                contextSentence = contextSentence,
                source = source
            )
        )
    }

    suspend fun isWordSaved(word: String): Boolean {
        return vocabDao.findByNormalizedWord(word.trim().lowercase()) != null
    }

    suspend fun setVocabMastered(id: Long, mastered: Boolean) {
        vocabDao.setMastered(id, mastered)
    }

    suspend fun deleteVocab(id: Long) {
        vocabDao.deleteById(id)
    }

    suspend fun saveExamHistory(entity: ExamHistoryEntity): Long {
        return examDao.insertHistory(entity)
    }

    suspend fun deleteExamHistory(id: Long) {
        examDao.deleteById(id)
    }

    suspend fun getOrCreateFarmState(): FarmStateEntity {
        val existing = farmDao.getFarmState()
        if (existing != null) return existing
        val initial = createStarterFarmState()
        farmDao.saveFarmState(initial)
        return initial
    }

    suspend fun getFarmStateById(id: Int): FarmStateEntity? {
        return farmDao.getFarmStateById(id)
    }

    suspend fun saveFarmState(state: FarmStateEntity) {
        farmDao.saveFarmState(state)
    }

    private fun createStarterFarmState(): FarmStateEntity {
        val plots = JSONArray().apply {
            // 8 plots total: first 4 unlocked (2 pre-planted ready/growing so the farm feels alive!)
            put(plotJson(0, unlocked = true, cropId = "wheat", plantedAt = System.currentTimeMillis() - 60_000L))
            put(plotJson(1, unlocked = true, cropId = "corn", plantedAt = System.currentTimeMillis() - 60_000L))
            put(plotJson(2, unlocked = true, cropId = "", plantedAt = 0L))
            put(plotJson(3, unlocked = true, cropId = "", plantedAt = 0L))
            put(plotJson(4, unlocked = false, cropId = "", plantedAt = 0L))
            put(plotJson(5, unlocked = false, cropId = "", plantedAt = 0L))
            put(plotJson(6, unlocked = false, cropId = "", plantedAt = 0L))
            put(plotJson(7, unlocked = false, cropId = "", plantedAt = 0L))
        }
        val animals = JSONArray().apply {
            put(animalJson("hen", unlocked = true, fedAt = System.currentTimeMillis() - 60_000L))
            put(animalJson("duck", unlocked = false, fedAt = 0L))
            put(animalJson("pig", unlocked = false, fedAt = 0L))
            put(animalJson("buffalo", unlocked = false, fedAt = 0L))
            put(animalJson("sheep", unlocked = false, fedAt = 0L))
        }
        val inventory = JSONObject().apply {
            put("wheat", 2)
            put("corn", 1)
            put("pumpkin", 0)
            put("chili", 0)
            put("fruit", 1)
            put("egg", 1)
            put("milk", 0)
            put("pork", 0)
            put("wool", 0)
            put("bread", 0)
            put("pizza", 0)
            put("hamburger", 0)
            put("feed", 3)
        }
        return FarmStateEntity(
            id = 1,
            coins = 260,
            xp = 0,
            level = 1,
            plotsJson = plots.toString(),
            animalsJson = animals.toString(),
            inventoryJson = inventory.toString()
        )
    }

    private fun plotJson(id: Int, unlocked: Boolean, cropId: String, plantedAt: Long): JSONObject =
        JSONObject().apply {
            put("id", id)
            put("unlocked", unlocked)
            put("cropId", cropId)
            put("plantedAt", plantedAt)
        }

    private fun animalJson(id: String, unlocked: Boolean, fedAt: Long): JSONObject =
        JSONObject().apply {
            put("id", id)
            put("unlocked", unlocked)
            put("fedAt", fedAt)
        }
}
