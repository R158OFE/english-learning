package com.example.game

enum class FacingDir { DOWN, UP, LEFT, RIGHT }

enum class SceneId {
    WORLD,
    PLAYER_HOUSE,
    TECH_HOUSE,
    LAB,
    LIBRARY,
    COUNSELING,
    RESTAURANT
}

enum class ToolKind(val labelEn: String, val iconTag: String) {
    HOE("Hoe", "hoe"),
    WATER("Water", "water"),
    SEED("Plant", "seed"),
    SCYTHE("Harvest", "scythe")
}

enum class CropKind(
    val id: String,
    val labelEn: String,
    val seedCost: Int,
    val sellValue: Int,
    val growSeconds: Int
) {
    WHEAT("wheat", "Wheat", 10, 26, 12),
    CARROT("carrot", "Carrot", 14, 34, 15),
    TOMATO("tomato", "Tomato", 20, 48, 18),
    EGGPLANT("eggplant", "Eggplant", 24, 56, 20),
    CABBAGE("cabbage", "Cabbage", 18, 42, 16)
}

enum class TileType {
    GRASS,
    TALL_GRASS,
    DIRT_SOIL,
    ROAD_STONE,
    WATER,
    BRIDGE,
    SAND_BANK,
    FOREST_FLOOR,
    INTERIOR_WOOD,
    INTERIOR_TILE,
    WALL_STONE,
    WALL_WOOD,
    GLASS_WALL
}

data class SoilState(
    val tx: Int,
    val ty: Int,
    val tilled: Boolean = false,
    val watered: Boolean = false,
    val cropId: String = "",
    val stage: Int = 0, // 0 empty, 1 sprout, 2 growing, 3 mature
    val progressSec: Float = 0f
)

data class AnimalActor(
    val id: String,
    val kind: String, // hen, duck, pig, sheep, buffalo
    val labelEn: String,
    val tx: Float,
    val ty: Float,
    val homeX: Float,
    val homeY: Float,
    val fed: Boolean = false,
    val ready: Boolean = true,
    val timerSec: Float = 0f,
    val wanderDir: Float = 1f,
    val wanderPhase: Float = 0f
)

data class NpcDefinition(
    val id: String,
    val name: String,
    val profession: String,
    val locationName: String,
    val topic: String,
    val personality: String,
    val hairColorHex: Long,
    val shirtColorHex: Long,
    val pantsColorHex: Long,
    val homeScene: SceneId,
    val outdoorsWaypoints: List<Pair<Float, Float>>,
    val indoorSpot: Pair<Float, Float>,
    val greetingEn: String,
    val isFixedIndoor: Boolean = false,
    val isBookseller: Boolean = false
)

data class NpcActor(
    val def: NpcDefinition,
    val scene: SceneId,
    val x: Float,
    val y: Float,
    val facing: FacingDir = FacingDir.DOWN,
    val moving: Boolean = false,
    val animTime: Float = 0f,
    val waypointIdx: Int = 0,
    val waitTimer: Float = 0f,
    val relationship: Int = 0
)

data class BuildingDef(
    val id: String,
    val nameEn: String,
    val tx: Int,
    val ty: Int,
    val w: Int,
    val h: Int,
    val roofColor: Long,
    val wallColor: Long,
    val doorTx: Int,
    val doorTy: Int,
    val targetScene: SceneId,
    val hasGreenhouse: Boolean = false,
    val signIcon: String = ""
)

data class WorldTree(
    val tx: Float,
    val ty: Float,
    val style: Int // 0 lush green round, 1 golden autumn pine, 2 berry bush, 3 dark pine
)

data class WorldFlower(
    val tx: Float,
    val ty: Float,
    val colorHex: Long
)

data class FenceSegment(
    val tx: Int,
    val ty: Int
)

data class InteractTarget(
    val kind: InteractKind,
    val labelEn: String,
    val tx: Float,
    val ty: Float,
    val refId: String = ""
)

enum class InteractKind {
    HARVEST,
    PLANT,
    WATER,
    TILL,
    TALK_NPC,
    ENTER_DOOR,
    EXIT_DOOR,
    OPEN_CHEST,
    OPEN_BOOKSHELF,
    FEED_ANIMAL,
    COOK,
    SHOP,
    UNLOCK_EXPANSION,
    MAILBOX
}

data class QuestState(
    val id: String,
    val titleEn: String,
    val targetCount: Int,
    val progress: Int = 0,
    val rewardCoins: Int = 100,
    val rewardXp: Int = 50,
    val completed: Boolean = false
)

data class FloatingParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val colorHex: Long,
    val sizePx: Float
)

data class Butterfly(
    var x: Float,
    var y: Float,
    var phase: Float,
    val colorHex: Long
)

data class NpcChatEntry(
    val isUser: Boolean,
    val text: String,
    val correctedEcho: String? = null
)

data class RpgWorldSnapshot(
    val scene: SceneId = SceneId.WORLD,
    val playerX: Float = 15.5f,
    val playerY: Float = 13.5f,
    val facing: FacingDir = FacingDir.DOWN,
    val moving: Boolean = false,
    val animTime: Float = 0f,
    val toolSwingTime: Float = 0f,
    val activeTool: ToolKind = ToolKind.WATER,
    val selectedSeed: String = CropKind.WHEAT.id,
    val toolLevel: Int = 1,
    val coins: Int = 260,
    val xp: Int = 0,
    val level: Int = 1,
    val dayTimeSec: Float = 260f, // 0..720 cycle (morning -> noon -> sunset -> night)
    val dayCount: Int = 1,
    val lastTaxDay: Int = 0,
    val expansionUnlocked: Boolean = false,
    val joystickSensitivity: Float = 1.0f,
    val inventory: Map<String, Int> = emptyMap(),
    val soilTiles: Map<String, SoilState> = emptyMap(),
    val animals: List<AnimalActor> = emptyList(),
    val npcs: List<NpcActor> = emptyList(),
    val activeQuestIndex: Int = 0,
    val quests: List<QuestState> = emptyList(),
    val activeTarget: InteractTarget? = null,
    val vocabCard: RpgVocabEntry? = null,
    val vocabCardSaved: Boolean = false,
    val vocabCardIsReview: Boolean = false,
    val vocabMoveSec: Float = 0f,
    val vocabProgress: Map<String, VocabReviewProgress> = emptyMap(),
    val recentVocabIds: List<String> = emptyList(),
    val toastText: String? = null,
    val particles: List<FloatingParticle> = emptyList()
)
