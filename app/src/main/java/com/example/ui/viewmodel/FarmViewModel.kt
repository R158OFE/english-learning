package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiAiRepository
import com.example.data.farm.FarmAnimal
import com.example.data.farm.FarmCatalog
import com.example.data.farm.FarmPlot
import com.example.data.farm.HarvestVocabToast
import com.example.data.farm.NpcDef
import com.example.data.local.FarmStateEntity
import com.example.data.local.LocalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class FarmUiState(
    val coins: Int = 260,
    val xp: Int = 0,
    val level: Int = 1,
    val plots: List<FarmPlot> = emptyList(),
    val animals: List<FarmAnimal> = emptyList(),
    val inventory: Map<String, Int> = emptyMap(),
    val selectedCropId: String = "wheat",
    val activeToast: HarvestVocabToast? = null,
    val statusNotice: String? = null,
    val nowMs: Long = System.currentTimeMillis()
)

class FarmViewModel(private val localRepo: LocalRepository) : ViewModel() {
    private val ai = GeminiAiRepository()

    private val _uiState = MutableStateFlow(FarmUiState())
    val uiState: StateFlow<FarmUiState> = _uiState.asStateFlow()

    val selectedNpc = MutableStateFlow(FarmCatalog.npcs.first())
    private val _npcHistories = MutableStateFlow<Map<String, List<ChatTurn>>>(
        FarmCatalog.npcs.associate { it.id to listOf(ChatTurn(isUser = false, text = it.greetingEn)) }
    )
    val npcHistories: StateFlow<Map<String, List<ChatTurn>>> = _npcHistories.asStateFlow()
    val isNpcSending = MutableStateFlow(false)
    val npcError = MutableStateFlow<String?>(null)

    private var toastDismissJob: Job? = null

    init {
        viewModelScope.launch {
            val starter = localRepo.getOrCreateFarmState()
            applyEntity(starter)
            localRepo.farmState.collect { entity ->
                if (entity != null) applyEntity(entity)
            }
        }
        // Lightweight ticker so crop/animal timers update live
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.value = _uiState.value.copy(nowMs = System.currentTimeMillis())
            }
        }
    }

    private fun applyEntity(entity: FarmStateEntity) {
        val plotsArr = JSONArray(entity.plotsJson)
        val plots = (0 until plotsArr.length()).map { i ->
            val o = plotsArr.getJSONObject(i)
            FarmPlot(
                id = o.optInt("id", i),
                unlocked = o.optBoolean("unlocked", i < 4),
                cropId = o.optString("cropId", ""),
                plantedAt = o.optLong("plantedAt", 0L)
            )
        }
        val animArr = JSONArray(entity.animalsJson)
        val animals = (0 until animArr.length()).map { i ->
            val o = animArr.getJSONObject(i)
            FarmAnimal(
                id = o.optString("id"),
                unlocked = o.optBoolean("unlocked", false),
                fedAt = o.optLong("fedAt", 0L)
            )
        }
        val invObj = JSONObject(entity.inventoryJson)
        val inv = mutableMapOf<String, Int>()
        invObj.keys().forEach { k -> inv[k] = invObj.optInt(k, 0) }

        _uiState.value = _uiState.value.copy(
            coins = entity.coins,
            xp = entity.xp,
            level = entity.level,
            plots = plots,
            animals = animals,
            inventory = inv
        )
    }

    private fun persist(state: FarmUiState) {
        val plotsJson = JSONArray().apply {
            state.plots.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("unlocked", p.unlocked)
                    put("cropId", p.cropId)
                    put("plantedAt", p.plantedAt)
                })
            }
        }.toString()
        val animJson = JSONArray().apply {
            state.animals.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("unlocked", a.unlocked)
                    put("fedAt", a.fedAt)
                })
            }
        }.toString()
        val invJson = JSONObject().apply {
            state.inventory.forEach { (k, v) -> put(k, v) }
        }.toString()

        val xp = state.xp
        val level = (xp / 100) + 1
        _uiState.value = state.copy(level = level)
        viewModelScope.launch {
            localRepo.saveFarmState(
                FarmStateEntity(
                    id = 1,
                    coins = state.coins,
                    xp = xp,
                    level = level,
                    plotsJson = plotsJson,
                    animalsJson = animJson,
                    inventoryJson = invJson
                )
            )
        }
    }

    fun selectSeed(cropId: String) {
        _uiState.value = _uiState.value.copy(selectedCropId = cropId)
    }

    fun onTapPlot(plotId: Int) {
        val cur = _uiState.value
        val plot = cur.plots.firstOrNull { it.id == plotId } ?: return
        val now = System.currentTimeMillis()

        if (!plot.unlocked) {
            val unlockCost = 80
            if (cur.coins < unlockCost) {
                setNotice("Cần $unlockCost xu để mở thêm ô đất!")
                return
            }
            val newPlots = cur.plots.map { if (it.id == plotId) it.copy(unlocked = true) else it }
            persist(cur.copy(coins = cur.coins - unlockCost, xp = cur.xp + 20, plots = newPlots))
            showVocabToast(
                HarvestVocabToast("farmland", "n.", "đất nông trại", "We expanded our sunny farmland.", "Chúng tôi đã mở rộng đất nông trại.", "Đã mở ô đất mới! (+20 XP)")
            )
            return
        }

        if (plot.cropId.isEmpty()) {
            val seed = FarmCatalog.cropById(cur.selectedCropId) ?: return
            if (cur.coins < seed.seedCost) {
                setNotice("Không đủ xu mua hạt ${seed.label} (${seed.seedCost} xu).")
                return
            }
            val newPlots = cur.plots.map {
                if (it.id == plotId) it.copy(cropId = seed.id, plantedAt = now) else it
            }
            persist(cur.copy(coins = cur.coins - seed.seedCost, xp = cur.xp + 5, plots = newPlots))
            return
        }

        val crop = FarmCatalog.cropById(plot.cropId) ?: return
        val elapsedSec = (now - plot.plantedAt) / 1000L
        if (elapsedSec >= crop.growSeconds) {
            val newPlots = cur.plots.map { if (it.id == plotId) it.copy(cropId = "", plantedAt = 0L) else it }
            val newInv = cur.inventory.toMutableMap()
            newInv[crop.id] = (newInv[crop.id] ?: 0) + 1
            persist(
                cur.copy(
                    coins = cur.coins + crop.sellValue,
                    xp = cur.xp + 15,
                    plots = newPlots,
                    inventory = newInv
                )
            )
            showVocabToast(
                HarvestVocabToast(
                    word = crop.wordEn,
                    partOfSpeech = "n.",
                    meaningVi = crop.meaningVi,
                    exampleEn = crop.exampleEn,
                    exampleVi = crop.exampleVi,
                    detail = "+${crop.sellValue} xu · +1 ${crop.label}"
                )
            )
        } else {
            setNotice("${crop.label} còn ${crop.growSeconds - elapsedSec}s nữa là chín!")
        }
    }

    fun onTapAnimal(animalId: String) {
        val cur = _uiState.value
        val def = FarmCatalog.animalById(animalId) ?: return
        val animal = cur.animals.firstOrNull { it.id == animalId } ?: return
        val now = System.currentTimeMillis()

        if (!animal.unlocked) {
            if (cur.coins < def.unlockCost) {
                setNotice("Cần ${def.unlockCost} xu để nuôi ${def.label}!")
                return
            }
            val newAnimals = cur.animals.map {
                if (it.id == animalId) it.copy(unlocked = true, fedAt = now) else it
            }
            persist(cur.copy(coins = cur.coins - def.unlockCost, xp = cur.xp + 25, animals = newAnimals))
            showVocabToast(
                HarvestVocabToast(def.wordEn, "n.", def.meaningVi, def.exampleEn, def.exampleVi, "Đã mở chuồng ${def.label}!")
            )
            return
        }

        if (animal.fedAt == 0L) {
            val feedCount = cur.inventory["feed"] ?: 0
            if (feedCount <= 0) {
                setNotice("Hết thức ăn chăn nuôi! Hãy mua thêm ở Shop.")
                return
            }
            val newInv = cur.inventory.toMutableMap()
            newInv["feed"] = feedCount - 1
            val newAnimals = cur.animals.map { if (it.id == animalId) it.copy(fedAt = now) else it }
            persist(cur.copy(inventory = newInv, animals = newAnimals, xp = cur.xp + 8))
            return
        }

        val elapsedSec = (now - animal.fedAt) / 1000L
        if (elapsedSec >= def.readySeconds) {
            val newInv = cur.inventory.toMutableMap()
            newInv[def.productId] = (newInv[def.productId] ?: 0) + 1
            val newAnimals = cur.animals.map { if (it.id == animalId) it.copy(fedAt = 0L) else it }
            persist(
                cur.copy(
                    coins = cur.coins + def.sellValue,
                    xp = cur.xp + 18,
                    inventory = newInv,
                    animals = newAnimals
                )
            )
            showVocabToast(
                HarvestVocabToast(def.productWordEn, "n.", def.productNameVi, def.exampleEn, def.exampleVi, "+${def.sellValue} xu · +1 ${def.productNameVi}")
            )
        } else {
            setNotice("${def.label} còn ${def.readySeconds - elapsedSec}s nữa!")
        }
    }

    fun buyFeed(qty: Int = 3, totalCost: Int = 25) {
        val cur = _uiState.value
        if (cur.coins < totalCost) {
            setNotice("Cần $totalCost xu để mua $qty bao thức ăn!")
            return
        }
        val newInv = cur.inventory.toMutableMap()
        newInv["feed"] = (newInv["feed"] ?: 0) + qty
        persist(cur.copy(coins = cur.coins - totalCost, inventory = newInv))
        setNotice("Đã mua +$qty bao thức ăn chăn nuôi!")
    }

    fun craftRecipe(recipeId: String) {
        val cur = _uiState.value
        val recipe = FarmCatalog.recipes.firstOrNull { it.id == recipeId } ?: return
        val canCraft = recipe.ingredients.all { (k, need) -> (cur.inventory[k] ?: 0) >= need }
        if (!canCraft) {
            setNotice("Chưa đủ nguyên liệu để làm ${recipe.label}!")
            return
        }
        val newInv = cur.inventory.toMutableMap()
        recipe.ingredients.forEach { (k, need) -> newInv[k] = (newInv[k] ?: 0) - need }
        newInv[recipe.id] = (newInv[recipe.id] ?: 0) + 1
        persist(cur.copy(coins = cur.coins + recipe.sellValue, xp = cur.xp + 30, inventory = newInv))
        showVocabToast(
            HarvestVocabToast(recipe.wordEn, "n.", recipe.meaningVi, recipe.exampleEn, recipe.exampleVi, "Đã nấu ${recipe.label} · +${recipe.sellValue} xu!")
        )
    }

    fun sellItem(itemId: String, unitPrice: Int) {
        val cur = _uiState.value
        val qty = cur.inventory[itemId] ?: 0
        if (qty <= 0) return
        val newInv = cur.inventory.toMutableMap()
        newInv[itemId] = qty - 1
        persist(cur.copy(coins = cur.coins + unitPrice, inventory = newInv))
        setNotice("Đã bán 1 ${FarmCatalog.itemLabelsVi[itemId] ?: itemId} (+$unitPrice xu)!")
    }

    fun markToastSaved() {
        val t = _uiState.value.activeToast ?: return
        _uiState.value = _uiState.value.copy(activeToast = t.copy(saved = true))
    }

    fun dismissToast() {
        toastDismissJob?.cancel()
        _uiState.value = _uiState.value.copy(activeToast = null)
    }

    private fun showVocabToast(toast: HarvestVocabToast) {
        toastDismissJob?.cancel()
        _uiState.value = _uiState.value.copy(activeToast = toast)
        toastDismissJob = viewModelScope.launch {
            delay(3500L)
            _uiState.value = _uiState.value.copy(activeToast = null)
        }
    }

    private fun setNotice(msg: String) {
        _uiState.value = _uiState.value.copy(statusNotice = msg)
        viewModelScope.launch {
            delay(2500L)
            if (_uiState.value.statusNotice == msg) {
                _uiState.value = _uiState.value.copy(statusNotice = null)
            }
        }
    }

    fun sendNpcMessage(npc: NpcDef, text: String) {
        val clean = text.trim()
        if (clean.isBlank() || isNpcSending.value) return
        npcError.value = null
        val curList = _npcHistories.value[npc.id].orEmpty() + ChatTurn(isUser = true, text = clean)
        _npcHistories.value = _npcHistories.value + (npc.id to curList)
        isNpcSending.value = true

        val cur = _uiState.value
        val farmSummary = "Coins=${cur.coins}, Level=${cur.level}, Wheat=${cur.inventory["wheat"] ?: 0}, Corn=${cur.inventory["corn"] ?: 0}, Eggs=${cur.inventory["egg"] ?: 0}, Bread=${cur.inventory["bread"] ?: 0}"
        val historyPairs = curList.map { (if (it.isUser) "Player" else npc.name) to it.text }

        viewModelScope.launch {
            try {
                val res = ai.chatWithNpc(npc.name, npc.role, farmSummary, historyPairs, clean)
                val updated = _npcHistories.value[npc.id].orEmpty() + ChatTurn(isUser = false, text = res.replyEn)
                _npcHistories.value = _npcHistories.value + (npc.id to updated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FarmVM", "NPC chat failed", e)
                npcError.value = e.localizedMessage ?: "NPC chưa trả lời được lúc này."
            } finally {
                isNpcSending.value = false
            }
        }
    }
}
