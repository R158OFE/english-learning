package com.example.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiAiRepository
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
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import java.io.File
import java.util.UUID

class RpgFarmViewModel(private val localRepo: LocalRepository) : ViewModel() {
    private val ai = GeminiAiRepository()

    private val _world = MutableStateFlow(createDefaultWorld())
    val world: StateFlow<RpgWorldSnapshot> = _world.asStateFlow()

    val activeNpcDialog = MutableStateFlow<NpcDefinition?>(null)
    val npcChats = MutableStateFlow<Map<String, List<NpcChatEntry>>>(
        RpgWorldData.npcDefs.associate { it.id to listOf(NpcChatEntry(false, it.greetingEn)) }
    )
    val isNpcThinking = MutableStateFlow(false)
    val npcError = MutableStateFlow<String?>(null)

    val showInventory = MutableStateFlow(false)
    val showShop = MutableStateFlow(false)
    val showWorldMap = MutableStateFlow(false)
    val showCookSheet = MutableStateFlow(false)
    val showSettings = MutableStateFlow(false)
    val showTutorial = MutableStateFlow(true)
    val showBookshelf = MutableStateFlow(false)
    val showControlsEditor = MutableStateFlow(false)

    val controlLayout = MutableStateFlow(ControlLayoutConfig())

    private val _ownedBooks = MutableStateFlow<List<OwnedBook>>(emptyList())
    val ownedBooks: StateFlow<List<OwnedBook>> = _ownedBooks.asStateFlow()
    val activeBookId = MutableStateFlow<String?>(null)

    val isGeneratingBook = MutableStateFlow(false)
    val bookGenStatus = MutableStateFlow<String?>(null)
    val bookGenError = MutableStateFlow<String?>(null)
    val isLoadingChapter = MutableStateFlow(false)
    val chapterError = MutableStateFlow<String?>(null)

    private var booksFile: File? = null

    // Joystick input vector (-1..1, -1..1) set directly from multitouch pointer handler
    @Volatile var joyX: Float = 0f
    @Volatile var joyY: Float = 0f

    val butterflies: List<Butterfly> = listOf(
        Butterfly(16.5f, 16.8f, 0f, 0xFFFEF08A),
        Butterfly(18.2f, 19.6f, 2.1f, 0xFFFEF08A),
        Butterfly(12.2f, 15.5f, 4.0f, 0xFFF9A8D4),
        Butterfly(27.0f, 11.2f, 1.3f, 0xFFBAE6FD)
    )

    private var saveTimer = 0f
    private var toastJob: Job? = null
    private var vocabAutoDismissJob: Job? = null

    init {
        viewModelScope.launch {
            loadFromDb()
        }
    }

    private fun createDefaultWorld(): RpgWorldSnapshot {
        val npcs = RpgWorldData.npcDefs.map { def ->
            if (def.isFixedIndoor) {
                NpcActor(
                    def = def,
                    scene = def.homeScene,
                    x = def.indoorSpot.first,
                    y = def.indoorSpot.second,
                    facing = FacingDir.DOWN
                )
            } else {
                val start = def.outdoorsWaypoints.firstOrNull() ?: (28f to 12f)
                NpcActor(def = def, scene = SceneId.WORLD, x = start.first, y = start.second)
            }
        }
        return RpgWorldSnapshot(
            scene = SceneId.WORLD,
            playerX = 15.6f,
            playerY = 17.5f,
            facing = FacingDir.LEFT,
            activeTool = ToolKind.WATER,
            selectedSeed = CropKind.CARROT.id,
            coins = 280,
            inventory = mapOf(
                "seed_wheat" to 6,
                "seed_carrot" to 5,
                "seed_tomato" to 3,
                "seed_eggplant" to 2,
                "seed_cabbage" to 3,
                "feed" to 6,
                "wheat" to 2,
                "tomato" to 1,
                "egg" to 1
            ),
            soilTiles = RpgWorldData.buildInitialSoil(),
            animals = RpgWorldData.buildInitialAnimals(),
            npcs = npcs,
            quests = RpgWorldData.buildInitialQuests()
        )
    }

    fun stepFrame(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        val cur = _world.value

        val dialogPaused = activeNpcDialog.value != null || showInventory.value ||
            showShop.value || showWorldMap.value || showCookSheet.value || showSettings.value ||
            showBookshelf.value || showControlsEditor.value || activeBookId.value != null

        var px = cur.playerX
        var py = cur.playerY
        var facing = cur.facing
        var moving = false
        var animTime = cur.animTime
        var toolSwing = (cur.toolSwingTime - dt).coerceAtLeast(0f)

        if (!dialogPaused) {
            val mag = hypot(joyX, joyY)
            if (mag > 0.08f) {
                moving = true
                val speed = 4.3f * cur.joystickSensitivity.coerceIn(0.6f, 1.5f) * mag.coerceAtMost(1f)
                val nx = joyX / mag
                val ny = joyY / mag
                val dx = nx * speed * dt
                val dy = ny * speed * dt

                facing = if (abs(nx) > abs(ny)) {
                    if (nx > 0) FacingDir.RIGHT else FacingDir.LEFT
                } else {
                    if (ny > 0) FacingDir.DOWN else FacingDir.UP
                }

                // Sliding collision check on X and Y independently
                if (canWalkTo(px + dx, py, cur.scene, cur.expansionUnlocked)) px += dx
                if (canWalkTo(px, py + dy, cur.scene, cur.expansionUnlocked)) py += dy
                animTime += dt * (4f + mag * 3.5f)
            } else {
                animTime += dt * 1.2f // gentle idle breathe
            }
        }

        // Day/night clock (720s full cycle)
        val newDayTime = (cur.dayTimeSec + dt * 1.6f)
        val wrappedTime = if (newDayTime >= 720f) newDayTime - 720f else newDayTime
        val newDayCount = if (newDayTime >= 720f) cur.dayCount + 1 else cur.dayCount
        val isNight = wrappedTime > 560f || wrappedTime < 80f

        // Periodic Tax System (every TAX_INTERVAL_DAYS days, 5% if coins > TAX_FREE_THRESHOLD)
        var taxCoins = cur.coins
        var updatedLastTaxDay = cur.lastTaxDay
        if (newDayCount > 0 && newDayCount % RpgConfig.TAX_INTERVAL_DAYS == 0 && newDayCount != cur.lastTaxDay) {
            updatedLastTaxDay = newDayCount
            if (taxCoins > RpgConfig.TAX_FREE_THRESHOLD) {
                val taxAmount = (taxCoins * RpgConfig.TAX_RATE).toInt().coerceAtLeast(1)
                taxCoins -= taxAmount
                showToast("Tax Notice (Day $newDayCount): -$taxAmount Coins (5% village tax)")
            } else {
                showToast("Tax Notice (Day $newDayCount): Exempt (Coins ≤ ${RpgConfig.TAX_FREE_THRESHOLD})")
            }
        }

        // Update crop growth
        var soilChanged = false
        val newSoil = if (dt > 0f) {
            cur.soilTiles.mapValues { (_, tile) ->
                if (tile.cropId.isNotEmpty() && tile.stage < 3) {
                    val crop = CropKind.entries.firstOrNull { it.id == tile.cropId }
                    if (crop != null) {
                        val mult = if (tile.watered) 1.85f else 0.7f
                        val nextProg = tile.progressSec + dt * mult
                        val ratio = nextProg / crop.growSeconds.toFloat()
                        val nextStage = when {
                            ratio >= 1f -> 3
                            ratio >= 0.55f -> 2
                            else -> 1
                        }
                        if (nextStage != tile.stage) soilChanged = true
                        tile.copy(progressSec = nextProg, stage = nextStage)
                    } else tile
                } else tile
            }
        } else cur.soilTiles

        // Update NPC routines (move along waypoints outdoors or stay indoors at night!)
        val newNpcs = cur.npcs.map { npc ->
            if (npc.def.isFixedIndoor) {
                // Fixed indoor NPC (e.g., Arthur the Bookseller inside the Library) never leaves!
                return@map npc.copy(
                    scene = npc.def.homeScene,
                    x = npc.def.indoorSpot.first,
                    y = npc.def.indoorSpot.second,
                    facing = FacingDir.DOWN,
                    moving = false,
                    animTime = npc.animTime + dt
                )
            }
            if (npc.def.id == "oliver") {
                // Oliver stays near his marketplace stall during the day
                return@map npc.copy(scene = SceneId.WORLD, moving = false, animTime = npc.animTime + dt)
            }
            val desiredScene = if (isNight && npc.def.homeScene != SceneId.WORLD) npc.def.homeScene else SceneId.WORLD
            if (desiredScene != npc.scene) {
                if (desiredScene == SceneId.WORLD) {
                    val wp = npc.def.outdoorsWaypoints.first()
                    npc.copy(scene = SceneId.WORLD, x = wp.first, y = wp.second, moving = false)
                } else {
                    npc.copy(scene = desiredScene, x = npc.def.indoorSpot.first, y = npc.def.indoorSpot.second, moving = false)
                }
            } else if (npc.scene == SceneId.WORLD && npc.def.outdoorsWaypoints.size >= 2) {
                if (npc.waitTimer > 0f) {
                    npc.copy(waitTimer = npc.waitTimer - dt, moving = false, animTime = npc.animTime + dt)
                } else {
                    val target = npc.def.outdoorsWaypoints[npc.waypointIdx % npc.def.outdoorsWaypoints.size]
                    val dx = target.first - npc.x
                    val dy = target.second - npc.y
                    val dist = hypot(dx, dy)
                    if (dist < 0.15f) {
                        npc.copy(
                            waypointIdx = (npc.waypointIdx + 1) % npc.def.outdoorsWaypoints.size,
                            waitTimer = 2.8f + (npc.def.id.hashCode() and 3) * 0.6f,
                            moving = false
                        )
                    } else {
                        val sp = 1.15f * dt
                        val dir = if (abs(dx) > abs(dy)) {
                            if (dx > 0) FacingDir.RIGHT else FacingDir.LEFT
                        } else {
                            if (dy > 0) FacingDir.DOWN else FacingDir.UP
                        }
                        npc.copy(
                            x = npc.x + (dx / dist) * sp,
                            y = npc.y + (dy / dist) * sp,
                            facing = dir,
                            moving = true,
                            animTime = npc.animTime + dt * 4.5f
                        )
                    }
                }
            } else {
                npc.copy(moving = false, animTime = npc.animTime + dt)
            }
        }

        // Update animals wandering in pen
        val newAnimals = cur.animals.map { a ->
            val phase = a.wanderPhase + dt * 0.9f
            val wx = a.homeX + sin(phase * 0.7f) * 0.55f
            val wy = a.homeY + cos(phase * 0.5f) * 0.35f
            val timer = if (a.fed && !a.ready) a.timerSec + dt else a.timerSec
            val ready = a.ready || (a.fed && timer >= 12f)
            a.copy(tx = wx, ty = wy, wanderPhase = phase, timerSec = timer, ready = ready)
        }

        // Update butterflies
        butterflies.forEach { b ->
            b.phase += dt * 1.4f
            b.x += cos(b.phase * 0.8f) * dt * 0.35f
            b.y += sin(b.phase * 1.6f) * dt * 0.25f
        }

        // Update particles
        val newParticles = cur.particles.mapNotNull { p ->
            val life = p.life - dt
            if (life <= 0f) null
            else p.copy(x = p.x + p.vx * dt, y = p.y + p.vy * dt, vy = p.vy + 1.2f * dt, life = life)
        }

        var vocabCard = cur.vocabCard
        var vocabMoveSec = cur.vocabMoveSec
        if (vocabCard != null) {
            if (moving) {
                vocabMoveSec += dt
                if (vocabMoveSec >= 1.0f) {
                    vocabCard = null
                    vocabMoveSec = 0f
                }
            } else {
                vocabMoveSec = 0f
            }
        }

        val updated = cur.copy(
            playerX = px,
            playerY = py,
            facing = facing,
            moving = moving,
            animTime = animTime,
            toolSwingTime = toolSwing,
            coins = taxCoins,
            dayTimeSec = wrappedTime,
            dayCount = newDayCount,
            lastTaxDay = updatedLastTaxDay,
            soilTiles = newSoil,
            npcs = newNpcs,
            animals = newAnimals,
            particles = newParticles,
            vocabCard = vocabCard,
            vocabMoveSec = vocabMoveSec
        )

        val target = computeActiveTarget(updated)
        _world.value = updated.copy(activeTarget = target)

        saveTimer += dt
        if (saveTimer >= 5.0f || soilChanged) {
            saveTimer = 0f
            persistAsync()
        }
    }

    private fun canWalkTo(x: Float, y: Float, scene: SceneId, expanded: Boolean): Boolean {
        val r = 0.28f
        val checks = listOf(
            x - r to y - r,
            x + r to y - r,
            x - r to y + r,
            x + r to y + r
        )
        return checks.all { (cx, cy) ->
            !RpgWorldData.isSolid(cx.toInt(), cy.toInt(), scene, expanded)
        }
    }

    private fun computeActiveTarget(s: RpgWorldSnapshot): InteractTarget? {
        val px = s.playerX
        val py = s.playerY

        if (s.scene != SceneId.WORLD) {
            // Exit door at bottom center (5.5, 6.8)
            if (hypot(px - 5.5f, py - 6.7f) < 1.25f) {
                return InteractTarget(InteractKind.EXIT_DOOR, "Exit", 5.5f, 6.8f)
            }
            // Indoor NPC (prioritize fixed bookseller across the counter with slightly wider reach!)
            s.npcs.filter { it.scene == s.scene }
                .minByOrNull { hypot(px - it.x, py - it.y) }
                ?.let { npc ->
                    val reach = if (npc.def.isBookseller) 2.45f else 1.85f
                    if (hypot(px - npc.x, py - npc.y) < reach) {
                        val lbl = if (npc.def.isBookseller) "Talk / Buy Books (${npc.def.name})" else "Talk (${npc.def.name})"
                        return InteractTarget(InteractKind.TALK_NPC, lbl, npc.x, npc.y, npc.def.id)
                    }
                }
            // Restaurant cooking station
            if (s.scene == SceneId.RESTAURANT && hypot(px - 3.0f, py - 3.2f) < 1.5f) {
                return InteractTarget(InteractKind.COOK, "Cook", 3.0f, 3.0f)
            }
            // Player house bookshelf (for purchased AI books!)
            if (s.scene == SceneId.PLAYER_HOUSE) {
                val bx = RpgConfig.BOOKSHELF_TX + 0.67f
                val by = RpgConfig.BOOKSHELF_TY + 0.8f
                if (hypot(px - bx, py - by) < 1.65f) {
                    return InteractTarget(InteractKind.OPEN_BOOKSHELF, "Open Bookshelf", bx, RpgConfig.BOOKSHELF_TY + 0.4f)
                }
                // Player house storage chest
                if (hypot(px - 8.2f, py - 3.0f) < 1.5f) {
                    return InteractTarget(InteractKind.OPEN_CHEST, "Open Chest", 8.2f, 3.0f)
                }
            }
            return null
        }

        // 1. Nearby NPCs outdoors
        s.npcs.filter { it.scene == SceneId.WORLD }
            .minByOrNull { hypot(px - it.x, py - it.y) }
            ?.takeIf { hypot(px - it.x, py - it.y) < 1.65f }
            ?.let { npc ->
                return InteractTarget(InteractKind.TALK_NPC, "Talk (${npc.def.name})", npc.x, npc.y, npc.def.id)
            }

        // 2. Building doors
        for (b in RpgWorldData.buildings) {
            val dx = b.doorTx + 0.5f
            val dy = b.doorTy + 0.85f
            if (hypot(px - dx, py - dy) < 1.35f) {
                return InteractTarget(InteractKind.ENTER_DOOR, "Enter ${b.nameEn.substringBefore(" (")}", dx, dy, b.targetScene.name)
            }
        }

        // 3. Marketplace stall
        if (hypot(px - RpgWorldData.MARKET_STALL_TX, py - RpgWorldData.MARKET_STALL_TY) < 1.6f) {
            return InteractTarget(InteractKind.SHOP, "Shop", RpgWorldData.MARKET_STALL_TX, RpgWorldData.MARKET_STALL_TY)
        }

        // 4. Outdoor cooking station near restaurant
        if (hypot(px - RpgWorldData.COOK_OUTDOOR_TX, py - RpgWorldData.COOK_OUTDOOR_TY) < 1.45f) {
            return InteractTarget(InteractKind.COOK, "Cook", RpgWorldData.COOK_OUTDOOR_TX, RpgWorldData.COOK_OUTDOOR_TY)
        }

        // 5. Expansion barrier sign
        if (!s.expansionUnlocked && hypot(px - RpgWorldData.EXPANSION_SIGN_TX, py - RpgWorldData.EXPANSION_SIGN_TY) < 1.8f) {
            return InteractTarget(InteractKind.UNLOCK_EXPANSION, "Expand Land (${RpgWorldData.EXPANSION_COST} Coins)", RpgWorldData.EXPANSION_SIGN_TX, RpgWorldData.EXPANSION_SIGN_TY)
        }

        // 6. Outdoor chest & mailbox
        if (hypot(px - RpgWorldData.CHEST_TX, py - RpgWorldData.CHEST_TY) < 1.3f) {
            return InteractTarget(InteractKind.OPEN_CHEST, "Open Chest", RpgWorldData.CHEST_TX, RpgWorldData.CHEST_TY)
        }
        if (hypot(px - RpgWorldData.MAILBOX_TX, py - RpgWorldData.MAILBOX_TY) < 1.25f) {
            return InteractTarget(InteractKind.MAILBOX, "Mailbox", RpgWorldData.MAILBOX_TX, RpgWorldData.MAILBOX_TY)
        }

        // 7. Animals
        s.animals.minByOrNull { hypot(px - it.tx, py - it.ty) }
            ?.takeIf { hypot(px - it.tx, py - it.ty) < 1.45f }
            ?.let { a ->
                val lbl = if (a.ready) "Harvest (${a.labelEn})" else "Feed (${a.labelEn})"
                return InteractTarget(InteractKind.FEED_ANIMAL, lbl, a.tx, a.ty, a.id)
            }

        // 8. Closest farm soil tile under or around player feet (px, py)
        s.soilTiles.values
            .minByOrNull { soil -> hypot(px - (soil.tx + 0.5f), py - (soil.ty + 0.5f)) }
            ?.takeIf { soil -> hypot(px - (soil.tx + 0.5f), py - (soil.ty + 0.5f)) < 1.15f }
            ?.let { soil ->
                val key = "${soil.tx},${soil.ty}"
                return when {
                    soil.cropId.isNotEmpty() && soil.stage >= 3 ->
                        InteractTarget(InteractKind.HARVEST, "Thu hoạch", soil.tx + 0.5f, soil.ty + 0.5f, key)
                    soil.cropId.isNotEmpty() && !soil.watered ->
                        InteractTarget(InteractKind.WATER, "Tưới nước", soil.tx + 0.5f, soil.ty + 0.5f, key)
                    soil.tilled && soil.cropId.isEmpty() ->
                        InteractTarget(InteractKind.PLANT, "Gieo hạt", soil.tx + 0.5f, soil.ty + 0.5f, key)
                    !soil.tilled ->
                        InteractTarget(InteractKind.TILL, "Cuốc đất", soil.tx + 0.5f, soil.ty + 0.5f, key)
                    else ->
                        InteractTarget(InteractKind.WATER, "Tưới nước", soil.tx + 0.5f, soil.ty + 0.5f, key)
                }
            }
        return null
    }

    fun triggerInteract() {
        val cur = _world.value
        val target = cur.activeTarget ?: return
        when (target.kind) {
            InteractKind.HARVEST -> harvestSoil(target.refId)
            InteractKind.WATER -> waterSoil(target.refId)
            InteractKind.PLANT -> plantSoil(target.refId)
            InteractKind.TILL -> tillSoil(target.refId)
            InteractKind.TALK_NPC -> {
                val def = RpgWorldData.npcDefs.firstOrNull { it.id == target.refId } ?: return
                activeNpcDialog.value = def
                advanceQuest("q_talk", 1)
                bumpRelationship(def.id, 1)
            }
            InteractKind.ENTER_DOOR -> {
                val dest = runCatching { SceneId.valueOf(target.refId) }.getOrNull() ?: return
                _world.value = cur.copy(scene = dest, playerX = 5.5f, playerY = 6.0f, facing = FacingDir.UP)
                persistAsync()
            }
            InteractKind.EXIT_DOOR -> {
                val b = RpgWorldData.buildings.firstOrNull { it.targetScene == cur.scene }
                val ex = (b?.doorTx?.toFloat() ?: 15f) + 0.5f
                val ey = (b?.doorTy?.toFloat() ?: 10f) + 1.4f
                _world.value = cur.copy(scene = SceneId.WORLD, playerX = ex, playerY = ey, facing = FacingDir.DOWN)
                persistAsync()
            }
            InteractKind.SHOP -> showShop.value = true
            InteractKind.OPEN_CHEST -> showInventory.value = true
            InteractKind.OPEN_BOOKSHELF -> showBookshelf.value = true
            InteractKind.COOK -> showCookSheet.value = true
            InteractKind.FEED_ANIMAL -> interactAnimal(target.refId)
            InteractKind.UNLOCK_EXPANSION -> unlockExpansion()
            InteractKind.MAILBOX -> showToast("Village Mail: Visit Arthur inside the Library to buy books, then read them at your home Bookshelf!")
        }
    }

    fun useActiveTool() {
        val cur = _world.value
        _world.value = cur.copy(toolSwingTime = 0.25f)
        val px = cur.playerX
        val py = cur.playerY
        val tx = (px + when (cur.facing) { FacingDir.LEFT -> -0.75f; FacingDir.RIGHT -> 0.75f; else -> 0f }).toInt()
        val ty = (py + when (cur.facing) { FacingDir.UP -> -0.75f; FacingDir.DOWN -> 0.75f; else -> 0f }).toInt()
        val key = "$tx,$ty"
        if (cur.soilTiles.containsKey(key)) {
            when (cur.activeTool) {
                ToolKind.HOE -> tillSoil(key)
                ToolKind.WATER -> waterSoil(key)
                ToolKind.SEED -> plantSoil(key)
                ToolKind.SCYTHE -> harvestSoil(key)
            }
        } else {
            spawnBurst(px, py, 0xFFBAE6FD, 5)
        }
    }

    fun cycleTool() {
        val vals = ToolKind.entries
        val next = vals[(vals.indexOf(_world.value.activeTool) + 1) % vals.size]
        _world.value = _world.value.copy(activeTool = next)
    }

    fun selectSeed(seedId: String) {
        _world.value = _world.value.copy(selectedSeed = seedId, activeTool = ToolKind.SEED)
    }

    fun setJoystickSensitivity(value: Float) {
        _world.value = _world.value.copy(joystickSensitivity = value.coerceIn(0.6f, 1.5f))
        persistAsync()
    }

    private fun tillSoil(key: String) {
        val cur = _world.value
        val s = cur.soilTiles[key] ?: return
        val updated = cur.soilTiles + (key to s.copy(tilled = true))
        _world.value = cur.copy(soilTiles = updated, toolSwingTime = 0.25f)
        spawnBurst(s.tx + 0.5f, s.ty + 0.5f, 0xFF92400E, 6)
    }

    private fun waterSoil(key: String) {
        val cur = _world.value
        val s = cur.soilTiles[key] ?: return
        val updated = cur.soilTiles + (key to s.copy(watered = true, progressSec = s.progressSec + 1.5f))
        _world.value = cur.copy(soilTiles = updated, toolSwingTime = 0.28f)
        spawnBurst(s.tx + 0.5f, s.ty + 0.5f, 0xFF38BDF8, 10)
        advanceQuest("q_water", 1)
    }

    private fun plantSoil(key: String) {
        val cur = _world.value
        val s = cur.soilTiles[key] ?: return
        val tile = RpgWorldData.tileGrid.getOrNull(s.ty)?.getOrNull(s.tx)
        if (tile != TileType.DIRT_SOIL) {
            showToast("Crops can only be planted on designated soil tiles!")
            return
        }
        if (s.cropId.isNotEmpty()) return
        val seedKey = "seed_${cur.selectedSeed}"
        val have = cur.inventory[seedKey] ?: 0
        if (have <= 0) {
            showToast("Out of seeds! Visit Oliver at the market to buy more.")
            return
        }
        val inv = cur.inventory.toMutableMap()
        inv[seedKey] = have - 1
        val updated = cur.soilTiles + (key to s.copy(tilled = true, cropId = cur.selectedSeed, stage = 1, progressSec = 0f))
        _world.value = cur.copy(soilTiles = updated, inventory = inv, toolSwingTime = 0.22f)
        spawnBurst(s.tx + 0.5f, s.ty + 0.5f, 0xFF4ADE80, 6)
    }

    private fun harvestSoil(key: String) {
        val cur = _world.value
        val s = cur.soilTiles[key] ?: return
        if (s.cropId.isEmpty() || s.stage < 3) return
        val crop = CropKind.entries.firstOrNull { it.id == s.cropId } ?: return
        val inv = cur.inventory.toMutableMap()
        inv[crop.id] = (inv[crop.id] ?: 0) + 1
        val updated = cur.soilTiles + (key to s.copy(cropId = "", stage = 0, progressSec = 0f, watered = false))

        // Pick next diverse vocabulary word with SRS!
        val now = System.currentTimeMillis()
        val word = FarmVocabDeck.pickNextWord(cur.vocabProgress, cur.recentVocabIds, now)
        val isReview = (cur.vocabProgress[word.id]?.seenCount ?: 0) > 0
        val newProg = cur.vocabProgress + (word.id to FarmVocabDeck.advanceSrs(cur.vocabProgress[word.id], now))
        val newRecent = (cur.recentVocabIds + word.id).takeLast(14)

        val bonusCoins = crop.sellValue + (cur.toolLevel - 1) * 8
        val newXp = cur.xp + 20
        val newLvl = (newXp / 120) + 1

        _world.value = cur.copy(
            soilTiles = updated,
            inventory = inv,
            coins = cur.coins + bonusCoins,
            xp = newXp,
            level = newLvl,
            toolSwingTime = 0.25f,
            vocabCard = word,
            vocabCardSaved = false,
            vocabCardIsReview = isReview,
            vocabProgress = newProg,
            recentVocabIds = newRecent
        )
        spawnBurst(s.tx + 0.5f, s.ty + 0.5f, 0xFFFEF08A, 12)
        advanceQuest("q_harvest", 1)
        showToast("+${bonusCoins} Coins · +1 ${crop.labelEn}")

        vocabAutoDismissJob?.cancel()
        vocabAutoDismissJob = viewModelScope.launch {
            delay(8500L)
            if (_world.value.vocabCard?.id == word.id) {
                _world.value = _world.value.copy(vocabCard = null)
            }
        }
        persistAsync()
    }

    fun markVocabCardSaved() {
        _world.value = _world.value.copy(vocabCardSaved = true)
    }

    fun dismissVocabCard() {
        vocabAutoDismissJob?.cancel()
        _world.value = _world.value.copy(vocabCard = null)
    }

    private fun interactAnimal(id: String) {
        val cur = _world.value
        val a = cur.animals.firstOrNull { it.id == id } ?: return
        if (a.ready) {
            val prod = when (a.kind) { "hen", "duck" -> "egg"; "pig" -> "pork"; else -> "wool" }
            val inv = cur.inventory.toMutableMap()
            inv[prod] = (inv[prod] ?: 0) + 1
            val updated = cur.animals.map { if (it.id == id) it.copy(ready = false, fed = false, timerSec = 0f) else it }
            _world.value = cur.copy(animals = updated, inventory = inv, coins = cur.coins + 28, xp = cur.xp + 15)
            spawnBurst(a.tx, a.ty, 0xFFFDE047, 8)
            showToast("Harvested from ${a.labelEn}! (+28 Coins)")
        } else {
            val feed = cur.inventory["feed"] ?: 0
            if (feed <= 0) {
                showToast("Out of animal feed! Buy more at the market.")
                return
            }
            val inv = cur.inventory.toMutableMap()
            inv["feed"] = feed - 1
            val updated = cur.animals.map { if (it.id == id) it.copy(fed = true, timerSec = 0f) else it }
            _world.value = cur.copy(animals = updated, inventory = inv, xp = cur.xp + 8)
            spawnBurst(a.tx, a.ty, 0xFF86EFAC, 7)
            showToast("Fed ${a.labelEn}!")
        }
        persistAsync()
    }

    private fun unlockExpansion() {
        val cur = _world.value
        if (cur.coins < RpgWorldData.EXPANSION_COST) {
            showToast("Need ${RpgWorldData.EXPANSION_COST} Coins to unlock East Expansion!")
            return
        }
        _world.value = cur.copy(
            coins = cur.coins - RpgWorldData.EXPANSION_COST,
            expansionUnlocked = true,
            xp = cur.xp + 60
        )
        advanceQuest("q_expand", 1)
        showToast("Unlocked East Expansion! (+60 XP)")
        persistAsync()
    }

    fun buySeed(crop: CropKind, qty: Int = 3) {
        val cur = _world.value
        val cost = crop.seedCost * qty
        if (cur.coins < cost) {
            showToast("Not enough Coins! Need $cost Coins.")
            return
        }
        val inv = cur.inventory.toMutableMap()
        val key = "seed_${crop.id}"
        inv[key] = (inv[key] ?: 0) + qty
        _world.value = cur.copy(coins = cur.coins - cost, inventory = inv)
        showToast("Purchased +$qty ${crop.labelEn} seeds")
        persistAsync()
    }

    fun buyFeed() {
        val cur = _world.value
        if (cur.coins < 24) {
            showToast("Not enough Coins for feed.")
            return
        }
        val inv = cur.inventory.toMutableMap()
        inv["feed"] = (inv["feed"] ?: 0) + 4
        _world.value = cur.copy(coins = cur.coins - 24, inventory = inv)
        showToast("Purchased +4 feed packs!")
        persistAsync()
    }

    fun upgradeTool() {
        val cur = _world.value
        val cost = cur.toolLevel * 120
        if (cur.coins < cost) {
            showToast("Need $cost Coins to upgrade tools!")
            return
        }
        _world.value = cur.copy(coins = cur.coins - cost, toolLevel = cur.toolLevel + 1, xp = cur.xp + 40)
        showToast("Upgraded tools to Lv.${cur.toolLevel + 1}! (+8 Coins per harvest)")
        persistAsync()
    }

    fun sellCrop(itemId: String, unitPrice: Int) {
        val cur = _world.value
        val qty = cur.inventory[itemId] ?: 0
        if (qty <= 0) return
        val inv = cur.inventory.toMutableMap()
        inv[itemId] = qty - 1
        _world.value = cur.copy(coins = cur.coins + unitPrice, inventory = inv)
        showToast("Sold item (+$unitPrice Coins)")
        persistAsync()
    }

    fun cookDish(dishName: String, ingredients: Map<String, Int>, sellValue: Int) {
        val cur = _world.value
        val ok = ingredients.all { (k, need) -> (cur.inventory[k] ?: 0) >= need }
        if (!ok) {
            showToast("Not enough ingredients to cook $dishName!")
            return
        }
        val inv = cur.inventory.toMutableMap()
        ingredients.forEach { (k, need) -> inv[k] = (inv[k] ?: 0) - need }
        _world.value = cur.copy(coins = cur.coins + sellValue, xp = cur.xp + 35, inventory = inv)
        showToast("Cooked $dishName successfully! (+$sellValue Coins · +35 XP)")
        persistAsync()
    }

    fun sendNpcMessage(npc: NpcDefinition, message: String) {
        val clean = message.trim()
        if (clean.isBlank() || isNpcThinking.value) return
        npcError.value = null
        val curList = npcChats.value[npc.id].orEmpty() + NpcChatEntry(true, clean)
        npcChats.value = npcChats.value + (npc.id to curList)
        isNpcThinking.value = true

        val cefr = when (_world.value.level) {
            1 -> "A2"
            2, 3 -> "B1"
            4, 5 -> "B2"
            else -> "C1"
        }
        val historyPairs = curList.map { (if (it.isUser) "Player" else npc.name) to it.text }
        viewModelScope.launch {
            try {
                val (echo, reply) = ai.chatWithNpcRpg(
                    npcName = npc.name,
                    profession = npc.profession,
                    topic = npc.topic,
                    personality = npc.personality,
                    playerCefr = cefr,
                    recentHistory = historyPairs,
                    userMessage = clean
                )
                val updated = npcChats.value[npc.id].orEmpty() + NpcChatEntry(false, reply, echo)
                npcChats.value = npcChats.value + (npc.id to updated)
                bumpRelationship(npc.id, 1)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RpgFarmVM", "NPC chat failed", e)
                npcError.value = e.localizedMessage ?: "NPC temporarily unavailable."
            } finally {
                isNpcThinking.value = false
            }
        }
    }

    fun attachContext(context: android.content.Context) {
        if (booksFile == null) {
            booksFile = File(context.applicationContext.filesDir, "owned_books.json")
            loadBooksFromFile()
        }
        controlLayout.value = ControlLayoutPrefs.load(context)
    }

    fun saveControlLayout(context: android.content.Context, layout: ControlLayoutConfig) {
        val clamped = layout.clamped()
        controlLayout.value = clamped
        ControlLayoutPrefs.save(context, clamped)
        showControlsEditor.value = false
        showToast("Controls layout saved!")
    }

    suspend fun translateText(englishText: String): String {
        return try {
            ai.translateToVietnamese(englishText)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("RpgFarmVM", "Translation failed", e)
            "Could not translate right now. Please try again."
        }
    }

    fun buyBook(genre: String) {
        val cur = _world.value
        if (isGeneratingBook.value) return
        if (cur.coins < RpgConfig.BOOK_PRICE) {
            bookGenError.value = "Not enough Coins"
            showToast("Not enough Coins")
            return
        }
        bookGenError.value = null
        isGeneratingBook.value = true
        bookGenStatus.value = "Creating book title & table of contents..."

        // Deduct fixed price upfront upon validated purchase
        _world.value = cur.copy(coins = cur.coins - RpgConfig.BOOK_PRICE)
        persistAsync()

        val cefr = when (_world.value.level) {
            1 -> "A2"
            2, 3 -> "B1"
            4, 5 -> "B2"
            else -> "C1"
        }

        viewModelScope.launch {
            try {
                val (title, outline) = ai.generateBookOutline(genre = genre, playerCefr = cefr)
                val first = outline.first()
                bookGenStatus.value = "Writing Chapter 1: \"${first.first}\"..."
                val ch1Paragraphs = ai.generateBookChapter(
                    bookTitle = title,
                    genre = genre,
                    chapterNumber = 1,
                    chapterTitle = first.first,
                    chapterSummary = first.second,
                    playerCefr = cefr
                )
                val chapters = outline.mapIndexed { idx, (chTitle, chSummary) ->
                    BookChapter(
                        number = idx + 1,
                        title = chTitle,
                        summary = chSummary,
                        paragraphs = if (idx == 0) ch1Paragraphs else emptyList()
                    )
                }
                val newBook = OwnedBook(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    genre = genre,
                    level = cefr,
                    purchasedAtMs = System.currentTimeMillis(),
                    chapters = chapters,
                    currentChapterIndex = 0
                )
                _ownedBooks.value = listOf(newBook) + _ownedBooks.value
                saveBooksToFile()
                bookGenStatus.value = null
                showToast("Bought \"$title\"! Saved to your home Bookshelf.")
                // Open the newly bought book right away for immediate delight!
                activeNpcDialog.value = null
                activeBookId.value = newBook.id
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RpgFarmVM", "Book generation failed", e)
                // Refund coins if AI generation failed completely
                _world.value = _world.value.copy(coins = _world.value.coins + RpgConfig.BOOK_PRICE)
                persistAsync()
                bookGenError.value = "Could not create book right now (${e.localizedMessage ?: "network error"}). Your ${RpgConfig.BOOK_PRICE} Coins were refunded."
                bookGenStatus.value = null
            } finally {
                isGeneratingBook.value = false
            }
        }
    }

    fun openBookFromShelf(book: OwnedBook) {
        showBookshelf.value = false
        chapterError.value = null
        activeBookId.value = book.id
    }

    fun selectBookChapter(bookId: String, chapterIndex: Int) {
        val books = _ownedBooks.value
        val book = books.firstOrNull { it.id == bookId } ?: return
        val clampedIdx = chapterIndex.coerceIn(0, book.chapters.lastIndex)
        val chapter = book.chapters[clampedIdx]

        // Immediately save bookmark
        val bookmarked = book.copy(currentChapterIndex = clampedIdx)
        _ownedBooks.value = books.map { if (it.id == bookId) bookmarked else it }
        saveBooksToFile()
        chapterError.value = null

        if (chapter.isGenerated) return

        // Generate this chapter on demand and cache locally!
        isLoadingChapter.value = true
        viewModelScope.launch {
            try {
                val paragraphs = ai.generateBookChapter(
                    bookTitle = book.title,
                    genre = book.genre,
                    chapterNumber = chapter.number,
                    chapterTitle = chapter.title,
                    chapterSummary = chapter.summary,
                    playerCefr = book.level
                )
                _ownedBooks.value = _ownedBooks.value.map { b ->
                    if (b.id != bookId) b
                    else b.copy(
                        chapters = b.chapters.mapIndexed { idx, ch ->
                            if (idx == clampedIdx) ch.copy(paragraphs = paragraphs) else ch
                        }
                    )
                }
                saveBooksToFile()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RpgFarmVM", "Chapter generation failed", e)
                chapterError.value = "Failed to load Chapter ${chapter.number}. Please check your connection and try again."
            } finally {
                isLoadingChapter.value = false
            }
        }
    }

    fun translateBookParagraph(bookId: String, chapterIndex: Int, paragraphIndex: Int, text: String) {
        viewModelScope.launch {
            val vi = translateText(text)
            _ownedBooks.value = _ownedBooks.value.map { b ->
                if (b.id != bookId) b
                else b.copy(
                    chapters = b.chapters.mapIndexed { cIdx, ch ->
                        if (cIdx != chapterIndex) ch
                        else ch.copy(paragraphTranslations = ch.paragraphTranslations + (paragraphIndex to vi))
                    }
                )
            }
            saveBooksToFile()
        }
    }

    private fun saveBooksToFile() {
        val file = booksFile ?: return
        try {
            val arr = JSONArray()
            _ownedBooks.value.forEach { b ->
                val chArr = JSONArray()
                b.chapters.forEach { ch ->
                    val pArr = JSONArray().apply { ch.paragraphs.forEach { put(it) } }
                    val tObj = JSONObject().apply {
                        ch.paragraphTranslations.forEach { (k, v) -> put(k.toString(), v) }
                    }
                    chArr.put(JSONObject().apply {
                        put("num", ch.number)
                        put("title", ch.title)
                        put("summary", ch.summary)
                        put("paras", pArr)
                        put("trans", tObj)
                    })
                }
                arr.put(JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("genre", b.genre)
                    put("level", b.level)
                    put("ts", b.purchasedAtMs)
                    put("cur", b.currentChapterIndex)
                    put("chapters", chArr)
                })
            }
            file.writeText(arr.toString())
        } catch (e: Exception) {
            Log.w("RpgFarmVM", "Failed saving owned books", e)
        }
    }

    private fun loadBooksFromFile() {
        val file = booksFile ?: return
        if (!file.exists()) return
        try {
            val arr = JSONArray(file.readText())
            val list = mutableListOf<OwnedBook>()
            for (i in 0 until arr.length()) {
                val bo = arr.getJSONObject(i)
                val chArr = bo.optJSONArray("chapters") ?: JSONArray()
                val chapters = mutableListOf<BookChapter>()
                for (j in 0 until chArr.length()) {
                    val co = chArr.getJSONObject(j)
                    val pArr = co.optJSONArray("paras") ?: JSONArray()
                    val paras = (0 until pArr.length()).mapNotNull { pArr.optString(it).takeIf(String::isNotBlank) }
                    val tObj = co.optJSONObject("trans")
                    val trans = mutableMapOf<Int, String>()
                    tObj?.keys()?.forEach { k -> k.toIntOrNull()?.let { idx -> trans[idx] = tObj.optString(k) } }
                    chapters.add(
                        BookChapter(
                            number = co.optInt("num", j + 1),
                            title = co.optString("title", "Chapter ${j + 1}"),
                            summary = co.optString("summary", ""),
                            paragraphs = paras,
                            paragraphTranslations = trans
                        )
                    )
                }
                list.add(
                    OwnedBook(
                        id = bo.getString("id"),
                        title = bo.getString("title"),
                        genre = bo.getString("genre"),
                        level = bo.optString("level", "B1"),
                        purchasedAtMs = bo.optLong("ts", 0L),
                        chapters = chapters,
                        currentChapterIndex = bo.optInt("cur", 0)
                    )
                )
            }
            _ownedBooks.value = list
        } catch (e: Exception) {
            Log.w("RpgFarmVM", "Failed loading owned books", e)
        }
    }

    private fun bumpRelationship(npcId: String, amount: Int) {
        val cur = _world.value
        _world.value = cur.copy(
            npcs = cur.npcs.map {
                if (it.def.id == npcId) it.copy(relationship = it.relationship + amount) else it
            }
        )
    }

    private fun advanceQuest(questId: String, delta: Int) {
        val cur = _world.value
        var rewardCoins = 0
        var rewardXp = 0
        var doneTitle: String? = null
        val updated = cur.quests.map { q ->
            if (q.id == questId && !q.completed) {
                val np = (q.progress + delta).coerceAtMost(q.targetCount)
                if (np >= q.targetCount) {
                    rewardCoins += q.rewardCoins
                    rewardXp += q.rewardXp
                    doneTitle = q.titleEn
                    q.copy(progress = np, completed = true)
                } else q.copy(progress = np)
            } else q
        }
        val nextIdx = updated.indexOfFirst { !it.completed }.takeIf { it >= 0 } ?: 0
        _world.value = cur.copy(
            quests = updated,
            activeQuestIndex = nextIdx,
            coins = cur.coins + rewardCoins,
            xp = cur.xp + rewardXp,
            level = ((cur.xp + rewardXp) / 120) + 1
        )
        doneTitle?.let { showToast("Quest completed: $it (+$rewardCoins Coins!)") }
    }

    private fun spawnBurst(wx: Float, wy: Float, colorHex: Long, count: Int) {
        val added = List(count) {
            val angle = Random.nextFloat() * 6.283f
            val sp = 0.6f + Random.nextFloat() * 1.4f
            FloatingParticle(
                x = wx,
                y = wy,
                vx = cos(angle) * sp,
                vy = sin(angle) * sp - 1.1f,
                life = 0.45f + Random.nextFloat() * 0.25f,
                maxLife = 0.7f,
                colorHex = colorHex,
                sizePx = 5f + Random.nextFloat() * 4f
            )
        }
        _world.value = _world.value.copy(particles = (_world.value.particles + added).takeLast(48))
    }

    private fun showToast(text: String) {
        toastJob?.cancel()
        _world.value = _world.value.copy(toastText = text)
        toastJob = viewModelScope.launch {
            delay(2800L)
            if (_world.value.toastText == text) {
                _world.value = _world.value.copy(toastText = null)
            }
        }
    }

    fun persistAsync() {
        val s = _world.value
        val soilArr = JSONArray().apply {
            s.soilTiles.values.forEach { t ->
                put(JSONObject().apply {
                    put("tx", t.tx); put("ty", t.ty)
                    put("tilled", t.tilled); put("watered", t.watered)
                    put("cropId", t.cropId); put("stage", t.stage); put("prog", t.progressSec.toDouble())
                })
            }
        }
        val meta = JSONObject().apply {
            put("scene", s.scene.name)
            put("px", s.playerX.toDouble())
            put("py", s.playerY.toDouble())
            put("toolLevel", s.toolLevel)
            put("expanded", s.expansionUnlocked)
            put("dayCount", s.dayCount)
            put("lastTaxDay", s.lastTaxDay)
            put("dayTime", s.dayTimeSec.toDouble())
            put("sens", s.joystickSensitivity.toDouble())
            put("inv", JSONObject().apply { s.inventory.forEach { (k, v) -> put(k, v) } })
            put("quests", JSONArray().apply {
                s.quests.forEach { q ->
                    put(JSONObject().apply {
                        put("id", q.id); put("prog", q.progress); put("done", q.completed)
                    })
                }
            })
            put("rels", JSONObject().apply {
                s.npcs.forEach { put(it.def.id, it.relationship) }
            })
            put("srs", JSONObject().apply {
                s.vocabProgress.forEach { (k, v) ->
                    put(k, JSONObject().apply {
                        put("c", v.seenCount); put("i", v.intervalMs); put("n", v.nextReviewAt)
                    })
                }
            })
        }
        viewModelScope.launch {
            localRepo.saveFarmState(
                FarmStateEntity(
                    id = 2,
                    coins = s.coins,
                    xp = s.xp,
                    level = s.level,
                    plotsJson = soilArr.toString(),
                    animalsJson = "[]",
                    inventoryJson = meta.toString()
                )
            )
        }
    }

    private suspend fun loadFromDb() {
        try {
            val saved = localRepo.getFarmStateById(2) ?: return
            val meta = JSONObject(saved.inventoryJson)
            val soilArr = JSONArray(saved.plotsJson)
            val soilMap = RpgWorldData.buildInitialSoil().toMutableMap()
            for (i in 0 until soilArr.length()) {
                val o = soilArr.getJSONObject(i)
                val tx = o.getInt("tx")
                val ty = o.getInt("ty")
                soilMap["$tx,$ty"] = SoilState(
                    tx = tx, ty = ty,
                    tilled = o.optBoolean("tilled", true),
                    watered = o.optBoolean("watered", false),
                    cropId = o.optString("cropId", ""),
                    stage = o.optInt("stage", 0),
                    progressSec = o.optDouble("prog", 0.0).toFloat()
                )
            }
            val invObj = meta.optJSONObject("inv")
            val inv = mutableMapOf<String, Int>()
            invObj?.keys()?.forEach { k -> inv[k] = invObj.optInt(k, 0) }
            val qMap = mutableMapOf<String, Pair<Int, Boolean>>()
            val qArr = meta.optJSONArray("quests")
            if (qArr != null) {
                for (i in 0 until qArr.length()) {
                    val qo = qArr.getJSONObject(i)
                    qMap[qo.getString("id")] = qo.optInt("prog") to qo.optBoolean("done")
                }
            }
            val relObj = meta.optJSONObject("rels")
            val srsObj = meta.optJSONObject("srs")
            val srsMap = mutableMapOf<String, VocabReviewProgress>()
            srsObj?.keys()?.forEach { k ->
                val so = srsObj.getJSONObject(k)
                srsMap[k] = VocabReviewProgress(so.optInt("c"), so.optLong("i"), so.optLong("n"))
            }

            val cur = _world.value
            val loadedQuests = cur.quests.map { q ->
                val pair = qMap[q.id]
                if (pair != null) q.copy(progress = pair.first, completed = pair.second) else q
            }
            val loadedNpcs = cur.npcs.map { n ->
                val rel = relObj?.optInt(n.def.id, 0) ?: 0
                if (n.def.isFixedIndoor) {
                    n.copy(
                        scene = n.def.homeScene,
                        x = n.def.indoorSpot.first,
                        y = n.def.indoorSpot.second,
                        facing = FacingDir.DOWN,
                        relationship = rel
                    )
                } else {
                    n.copy(relationship = rel)
                }
            }
            _world.value = cur.copy(
                scene = runCatching { SceneId.valueOf(meta.optString("scene", "WORLD")) }.getOrDefault(SceneId.WORLD),
                playerX = meta.optDouble("px", cur.playerX.toDouble()).toFloat(),
                playerY = meta.optDouble("py", cur.playerY.toDouble()).toFloat(),
                toolLevel = meta.optInt("toolLevel", 1),
                expansionUnlocked = meta.optBoolean("expanded", false),
                dayCount = meta.optInt("dayCount", 1),
                lastTaxDay = meta.optInt("lastTaxDay", 0),
                dayTimeSec = meta.optDouble("dayTime", 260.0).toFloat(),
                joystickSensitivity = meta.optDouble("sens", 1.0).toFloat(),
                coins = saved.coins,
                xp = saved.xp,
                level = saved.level,
                inventory = if (inv.isEmpty()) cur.inventory else inv,
                soilTiles = soilMap,
                quests = loadedQuests,
                activeQuestIndex = loadedQuests.indexOfFirst { !it.completed }.takeIf { it >= 0 } ?: 0,
                npcs = loadedNpcs,
                vocabProgress = srsMap
            )
        } catch (e: Exception) {
            Log.w("RpgFarmVM", "Fresh RPG world initialized", e)
        }
    }
}
