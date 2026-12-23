package com.example.game

object RpgWorldData {
    const val WORLD_W = 48
    const val WORLD_H = 34
    const val TILE_PX = 48f // crisp virtual pixel tile size in world space

    // Expansion zone gated on east side (x >= 35, y in 16..28)
    const val EXPANSION_COST = 220

    val buildings: List<BuildingDef> = listOf(
        // Player's Cozy Farmhouse + attached Glass Greenhouse (inspired by reference image!)
        BuildingDef(
            id = "player_house", nameEn = "House & Greenhouse",
            tx = 11, ty = 6, w = 6, h = 4,
            roofColor = 0xFFB45309, wallColor = 0xFFD97706,
            doorTx = 12, doorTy = 9, targetScene = SceneId.PLAYER_HOUSE,
            hasGreenhouse = true, signIcon = "flower"
        ),
        // Alex's Technology House
        BuildingDef(
            id = "tech_house", nameEn = "Tech House (Alex)",
            tx = 26, ty = 5, w = 5, h = 4,
            roofColor = 0xFF0369A1, wallColor = 0xFFE2E8F0,
            doorTx = 28, doorTy = 8, targetScene = SceneId.TECH_HOUSE,
            signIcon = "chip"
        ),
        // Luna's Science Laboratory
        BuildingDef(
            id = "lab", nameEn = "Science Lab (Luna)",
            tx = 34, ty = 5, w = 5, h = 4,
            roofColor = 0xFF0F766E, wallColor = 0xFFF1F5F9,
            doorTx = 36, doorTy = 8, targetScene = SceneId.LAB,
            signIcon = "flask"
        ),
        // Emma's Village Library
        BuildingDef(
            id = "library", nameEn = "Library (Emma)",
            tx = 25, ty = 15, w = 6, h = 4,
            roofColor = 0xFF7C2D12, wallColor = 0xFFFEF3C7,
            doorTx = 27, doorTy = 18, targetScene = SceneId.LIBRARY,
            signIcon = "book"
        ),
        // Noah's Counseling House
        BuildingDef(
            id = "counseling", nameEn = "Counseling House (Noah)",
            tx = 34, ty = 15, w = 5, h = 4,
            roofColor = 0xFF4F46E5, wallColor = 0xFFEDE9FE,
            doorTx = 36, doorTy = 18, targetScene = SceneId.COUNSELING,
            signIcon = "heart"
        ),
        // Mia's Restaurant
        BuildingDef(
            id = "restaurant", nameEn = "Restaurant (Mia)",
            tx = 26, ty = 24, w = 6, h = 4,
            roofColor = 0xFFDC2626, wallColor = 0xFFFFFBEB,
            doorTx = 28, doorTy = 27, targetScene = SceneId.RESTAURANT,
            signIcon = "chef"
        )
    )

    // Marketplace stall interactive spot (Oliver)
    const val MARKET_STALL_TX = 29f
    const val MARKET_STALL_TY = 12.2f

    // Player outdoor mailbox & chest
    const val MAILBOX_TX = 19.3f
    const val MAILBOX_TY = 9.4f
    const val CHEST_TX = 11.4f
    const val CHEST_TY = 10.4f

    // Expansion gate sign
    const val EXPANSION_SIGN_TX = 35.5f
    const val EXPANSION_SIGN_TY = 22.5f

    // Cooking station inside Restaurant + campfire outdoors
    const val COOK_OUTDOOR_TX = 24.5f
    const val COOK_OUTDOOR_TY = 26.5f

    val npcDefs: List<NpcDefinition> = listOf(
        NpcDefinition(
            id = "alex", name = "Alex", profession = "Programmer",
            locationName = "Technology House", topic = "IT, Coding & AI",
            personality = "curious, upbeat software engineer who loves clean code and AI tools",
            hairColorHex = 0xFF1E293B, shirtColorHex = 0xFF0284C7, pantsColorHex = 0xFF334155,
            homeScene = SceneId.TECH_HOUSE,
            outdoorsWaypoints = listOf(28.5f to 10.5f, 30.5f to 11.5f, 25.5f to 12.5f),
            indoorSpot = 5.5f to 3.5f,
            greetingEn = "Hey! I'm Alex. Want to chat about coding, apps, or AI today?"
        ),
        NpcDefinition(
            id = "luna", name = "Luna", profession = "Scientist",
            locationName = "Laboratory", topic = "Science, Physics, Chemistry & Biology",
            personality = "enthusiastic scientist who explains nature clearly with fun facts",
            hairColorHex = 0xFF7C3AED, shirtColorHex = 0xFF0F766E, pantsColorHex = 0xFF1E293B,
            homeScene = SceneId.LAB,
            outdoorsWaypoints = listOf(36.5f to 10.5f, 33.5f to 12.0f, 36.5f to 12.5f),
            indoorSpot = 5.5f to 3.5f,
            greetingEn = "Welcome! I'm Luna. Curious how sunlight, plants, or stars work?"
        ),
        NpcDefinition(
            id = "oliver", name = "Oliver", profession = "Merchant",
            locationName = "Marketplace", topic = "Business, Economics & Marketing",
            personality = "friendly village merchant who enjoys fair trade and smart business tips",
            hairColorHex = 0xFF92400E, shirtColorHex = 0xFFD97706, pantsColorHex = 0xFF451A03,
            homeScene = SceneId.PLAYER_HOUSE,
            outdoorsWaypoints = listOf(29.0f to 13.0f, 31.0f to 13.0f, 27.5f to 13.0f),
            indoorSpot = 5.5f to 3.5f,
            greetingEn = "Good day! Looking to buy fresh seeds, upgrade tools, or talk business?"
        ),
        NpcDefinition(
            id = "emma", name = "Emma", profession = "Librarian",
            locationName = "Library", topic = "Literature, History & Grammar",
            personality = "warm, articulate librarian who gently models elegant English",
            hairColorHex = 0xFFFACC15, shirtColorHex = 0xFF2563EB, pantsColorHex = 0xFF7C2D12,
            homeScene = SceneId.LIBRARY,
            outdoorsWaypoints = listOf(12.8f to 10.6f, 27.5f to 20.5f, 23.5f to 20.5f),
            indoorSpot = 2.8f to 3.8f,
            greetingEn = "Hello! I'm Emma. Would you like a story idea or grammar chat?"
        ),
        NpcDefinition(
            id = RpgConfig.LIBRARY_BOOKSELLER_ID,
            name = "Arthur",
            profession = "Bookseller",
            locationName = "Library Bookshop",
            topic = "Books, Stories & Creative Writing",
            personality = "warm, witty old bookseller who recommends thrilling books and gently polishes your English phrasing",
            hairColorHex = 0xFFE2E8F0,
            shirtColorHex = 0xFF7F1D1D,
            pantsColorHex = 0xFF1E293B,
            homeScene = SceneId.LIBRARY,
            outdoorsWaypoints = emptyList(),
            indoorSpot = 5.5f to 3.0f,
            greetingEn = "Welcome to the Village Bookshop! Would you like to chat or buy a brand-new book?",
            isFixedIndoor = true,
            isBookseller = true
        ),
        NpcDefinition(
            id = "noah", name = "Noah", profession = "Psychologist",
            locationName = "Counseling House", topic = "Psychology, Communication & Habits",
            personality = "calm, empathetic listener who talks about mindset and habits",
            hairColorHex = 0xFF475569, shirtColorHex = 0xFF4F46E5, pantsColorHex = 0xFF1E293B,
            homeScene = SceneId.COUNSELING,
            outdoorsWaypoints = listOf(36.0f to 20.2f, 32.5f to 21.0f, 34.0f to 20.2f),
            indoorSpot = 5.5f to 3.5f,
            greetingEn = "Hi friend, I'm Noah. How are you feeling and learning today?"
        ),
        NpcDefinition(
            id = "mia", name = "Mia", profession = "Chef",
            locationName = "Restaurant", topic = "Food, Culture & Daily Life",
            personality = "cheerful chef passionate about recipes and warm hospitality",
            hairColorHex = 0xFF991B1B, shirtColorHex = 0xFFDC2626, pantsColorHex = 0xFF334155,
            homeScene = SceneId.RESTAURANT,
            outdoorsWaypoints = listOf(28.5f to 29.0f, 24.5f to 27.5f, 30.0f to 29.0f),
            indoorSpot = 5.5f to 3.5f,
            greetingEn = "Welcome to my kitchen! Bring fresh crops and let's cook something cozy."
        )
    )

    val trees: List<WorldTree> = listOf(
        // Farm decorative trees (matching reference!)
        WorldTree(5.5f, 6.5f, 0),
        WorldTree(8.5f, 15.5f, 1),  // golden autumn pine beside upper pond
        WorldTree(8.5f, 20.2f, 1),  // golden autumn pine beside lower pond
        WorldTree(11.5f, 24.0f, 0),
        WorldTree(17.5f, 24.0f, 0),
        // Berry bushes
        WorldTree(2.5f, 8.5f, 2),
        WorldTree(3.5f, 24.5f, 2),
        // Forest border (West & North)
        WorldTree(1.8f, 2.5f, 3), WorldTree(4.5f, 2.2f, 0), WorldTree(7.5f, 2.5f, 3),
        WorldTree(11.0f, 2.0f, 1), WorldTree(15.0f, 2.2f, 0), WorldTree(19.0f, 2.5f, 3),
        WorldTree(2.0f, 14.5f, 3), WorldTree(2.0f, 18.5f, 0), WorldTree(2.2f, 22.0f, 3),
        WorldTree(4.0f, 28.5f, 3), WorldTree(7.5f, 29.5f, 0), WorldTree(11.0f, 30.5f, 1),
        WorldTree(15.5f, 30.5f, 3), WorldTree(20.0f, 30.5f, 0),
        // Village & East forest / expansion trees
        WorldTree(41.5f, 6.5f, 0), WorldTree(43.5f, 9.5f, 3),
        WorldTree(41.5f, 27.5f, 1), WorldTree(44.0f, 24.0f, 0),
        WorldTree(39.0f, 30.0f, 3), WorldTree(43.0f, 30.5f, 1)
    )

    val flowers: List<WorldFlower> = listOf(
        WorldFlower(9.8f, 10.2f, 0xFFFFFFFF), WorldFlower(10.3f, 10.7f, 0xFFFEF08A),
        WorldFlower(14.5f, 11.1f, 0xFFFFFFFF), WorldFlower(15.2f, 11.4f, 0xFF93C5FD),
        WorldFlower(17.8f, 10.8f, 0xFFFFFFFF), WorldFlower(18.2f, 11.2f, 0xFFC084FC),
        WorldFlower(24.0f, 9.5f, 0xFFFEF08A), WorldFlower(25.2f, 21.8f, 0xFFFCA5A5),
        WorldFlower(31.5f, 20.8f, 0xFFFFFFFF), WorldFlower(32.8f, 28.2f, 0xFFC084FC),
        WorldFlower(39.5f, 19.5f, 0xFFFEF08A), WorldFlower(40.2f, 21.0f, 0xFFFCA5A5)
    )

    // Precompute wooden fence segments around farm & animal pens
    val fences: Set<Pair<Int, Int>> = buildSet {
        // West/South farm edge
        for (x in 3..19) {
            if (x != 12 && x != 13) add(x to 23)
        }
        // East farm edge (except road openings at y=12..13 and y=20..21)
        for (y in 9..23) {
            if (y != 12 && y != 13 && y != 20 && y != 21) add(20 to y)
        }
        // Animal pen enclosure (south-west meadow: x=4..10, y=25..29)
        for (x in 4..10) {
            if (x != 7) add(x to 25)
            add(x to 29)
        }
        for (y in 25..29) {
            add(4 to y)
            add(10 to y)
        }
    }

    val tileGrid: Array<Array<TileType>> = Array(WORLD_H) { y ->
        Array(WORLD_W) { x ->
            when {
                // River running vertically separating farm (west) & village (east)
                x in 21..22 && y in 1..WORLD_H - 2 -> {
                    if (y in 12..13 || y in 20..21 || y in 27..28) TileType.BRIDGE else TileType.WATER
                }
                // Two cozy farm ponds (matching reference!)
                x in 7..9 && (y in 14..16 || y in 19..21) -> TileType.WATER
                // Sand border around ponds
                x in 6..10 && (y in 13..17 || y in 18..22) && !(x in 7..9 && (y in 14..16 || y in 19..21)) -> TileType.SAND_BANK
                // Cobble stone roads connecting everything seamlessly
                y in 12..13 && x in 3..38 -> TileType.ROAD_STONE
                y in 20..21 && x in 21..39 -> TileType.ROAD_STONE
                y in 27..28 && x in 21..33 -> TileType.ROAD_STONE
                x == 14 && y in 12..22 -> TileType.ROAD_STONE
                x == 19 && y in 12..22 -> TileType.ROAD_STONE
                x in 24..25 && y in 9..28 -> TileType.ROAD_STONE
                x == 33 && y in 9..28 -> TileType.ROAD_STONE
                // Rich tilled crop soil fields (West patch, Middle patch, East golden wheat patch!)
                x in 3..5 && y in 14..21 -> TileType.DIRT_SOIL
                x in 10..13 && y in 14..21 -> TileType.DIRT_SOIL
                x in 15..18 && y in 14..21 -> TileType.DIRT_SOIL
                // Expansion meadow grass accent
                x in 36..44 && y in 21..27 -> TileType.TALL_GRASS
                // Forest border perimeter
                x <= 1 || x >= WORLD_W - 2 || y <= 1 || y >= WORLD_H - 2 -> TileType.FOREST_FLOOR
                // Subtle tall grass patches
                (x in 3..7 && y in 8..11) && (x + y) % 2 == 0 -> TileType.TALL_GRASS
                else -> TileType.GRASS
            }
        }
    }

    fun buildInitialSoil(): Map<String, SoilState> {
        val map = mutableMapOf<String, SoilState>()
        for (y in 0 until WORLD_H) {
            for (x in 0 until WORLD_W) {
                if (tileGrid[y][x] == TileType.DIRT_SOIL) {
                    val key = "$x,$y"
                    when {
                        x in 15..18 && y <= 15 ->
                            map[key] = SoilState(x, y, tilled = true, watered = true, cropId = CropKind.WHEAT.id, stage = 3, progressSec = 12f)
                        x in 15..18 && y == 17 ->
                            map[key] = SoilState(x, y, tilled = true, watered = false, cropId = CropKind.CARROT.id, stage = 2, progressSec = 8f)
                        x in 10..13 && y == 14 ->
                            map[key] = SoilState(x, y, true, true, CropKind.TOMATO.id, 3, 18f)
                        x in 10..13 && y in 15..16 ->
                            map[key] = SoilState(x, y, true, true, CropKind.TOMATO.id, 2, 10f)
                        x in 3..5 && y == 15 ->
                            map[key] = SoilState(x, y, true, true, CropKind.CABBAGE.id, 2, 9f)
                        else ->
                            map[key] = SoilState(x, y, tilled = true)
                    }
                }
            }
        }
        return map
    }

    fun buildInitialAnimals(): List<AnimalActor> = listOf(
        AnimalActor("hen1", "hen", "Hen", 5.5f, 26.8f, 5.5f, 26.8f, fed = false, ready = true),
        AnimalActor("duck1", "duck", "Duck", 7.2f, 26.6f, 7.2f, 26.6f, fed = false, ready = false),
        AnimalActor("pig1", "pig", "Pig", 8.8f, 27.6f, 8.8f, 27.6f, fed = false, ready = true),
        AnimalActor("sheep1", "sheep", "Sheep", 6.2f, 28.1f, 6.2f, 28.1f, fed = false, ready = false)
    )

    fun buildInitialQuests(): List<QuestState> = listOf(
        QuestState("q_harvest", "Harvest 3 mature crops", targetCount = 3, rewardCoins = 80, rewardXp = 45),
        QuestState("q_talk", "Chat with an AI villager", targetCount = 1, rewardCoins = 90, rewardXp = 50),
        QuestState("q_water", "Water 3 soil tiles", targetCount = 3, rewardCoins = 70, rewardXp = 40),
        QuestState("q_expand", "Unlock East Expansion area", targetCount = 1, rewardCoins = 160, rewardXp = 100)
    )

    fun isSolid(tx: Int, ty: Int, scene: SceneId, expansionUnlocked: Boolean): Boolean {
        if (scene != SceneId.WORLD) {
            // Indoor room: 11x8 cozy interior
            return tx <= 0 || tx >= 10 || ty <= 1 || ty >= 7
        }
        if (tx < 1 || tx >= WORLD_W - 1 || ty < 1 || ty >= WORLD_H - 1) return true
        val tile = tileGrid[ty][tx]
        if (tile == TileType.WATER) return true
        if (fences.contains(tx to ty)) return true
        // Expansion barrier (x == 35, y in 20..28) until unlocked
        if (!expansionUnlocked && tx == 35 && ty in 21..27) return true
        // Building footprints (except doorway!)
        for (b in buildings) {
            if (tx in b.tx until (b.tx + b.w) && ty in b.ty until (b.ty + b.h)) {
                if (!(tx == b.doorTx && ty == b.doorTy)) return true
            }
            if (b.hasGreenhouse && tx in (b.tx + b.w) until (b.tx + b.w + 3) && ty in (b.ty + 1) until (b.ty + b.h)) {
                return true
            }
        }
        return false
    }
}
