package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

object RpgRenderer {

    private val grassBase = Color(0xFF569D3E)
    private val grassAlt = Color(0xFF4F9438)
    private val tallGrass = Color(0xFF7CB342)
    private val soilDry = Color(0xFF7A4B2A)
    private val soilWet = Color(0xFF523018)
    private val sandColor = Color(0xFFD7B56D)
    private val waterMain = Color(0xFF28B5B5)
    private val waterDeep = Color(0xFF1F9A9E)
    private val waterRipple = Color(0xFF8BE8E5)
    private val bridgeWood = Color(0xFFB46A31)
    private val bridgeDark = Color(0xFF75421B)
    private val cobbleBase = Color(0xFFD6CEB8)
    private val cobbleShade = Color(0xFFACA38B)
    private val fenceWood = Color(0xFFC27D32)
    private val fenceDark = Color(0xFF6B3F14)

    fun drawGameFrame(
        scope: DrawScope,
        world: RpgWorldSnapshot,
        butterflies: List<Butterfly>,
        zoomScale: Float,
        tileset: RpgTileset? = null
    ) {
        with(scope) {
            val t = RpgWorldData.TILE_PX * zoomScale
            val camX = world.playerX * t - size.width / 2f
            val camY = world.playerY * t - size.height / 2f

            if (world.scene == SceneId.WORLD) {
                drawWorldScene(world, butterflies, t, camX, camY, tileset)
            } else {
                drawInteriorScene(world, t, camX, camY)
            }

            // Day & Night ambient overlay
            val overlay = dayNightTint(world.dayTimeSec)
            if (overlay.alpha > 0.01f) {
                drawRect(color = overlay, size = size)
            }
        }
    }

    private fun dayNightTint(daySec: Float): Color {
        // 0..720 cycle: 120..440 bright day, 440..560 golden sunset, 560..720 & 0..80 cozy night
        return when {
            daySec in 120f..440f -> Color.Transparent
            daySec in 440f..560f -> {
                val p = (daySec - 440f) / 120f
                Color(0xFFEA580C).copy(alpha = sin(p * 3.14f) * 0.16f)
            }
            daySec > 560f -> {
                val p = ((daySec - 560f) / 160f).coerceIn(0f, 1f)
                Color(0xFF1E1B4B).copy(alpha = 0.08f + p * 0.28f)
            }
            daySec < 80f -> {
                val p = 1f - (daySec / 80f)
                Color(0xFF1E1B4B).copy(alpha = 0.08f + p * 0.25f)
            }
            else -> {
                val p = (daySec - 80f) / 40f
                Color(0xFFFEF08A).copy(alpha = (1f - p) * 0.09f)
            }
        }
    }

    private fun DrawScope.drawWorldScene(
        world: RpgWorldSnapshot,
        butterflies: List<Butterfly>,
        t: Float,
        camX: Float,
        camY: Float,
        tileset: RpgTileset?
    ) {
        drawRect(color = grassBase, size = size)

        val startX = floor(camX / t).toInt().coerceAtLeast(0)
        val endX = (floor((camX + size.width) / t).toInt() + 1).coerceAtMost(RpgWorldData.WORLD_W - 1)
        val startY = floor(camY / t).toInt().coerceAtLeast(0)
        val endY = (floor((camY + size.height) / t).toInt() + 1).coerceAtMost(RpgWorldData.WORLD_H - 1)

        val animWave = sin(world.animTime * 1.4f)

        // 1. Ground tiles
        for (y in startY..endY) {
            for (x in startX..endX) {
                val sx = x * t - camX
                val sy = y * t - camY
                val x0 = sx.roundToInt()
                val y0 = sy.roundToInt()
                val x1 = ((x + 1) * t - camX).roundToInt()
                val y1 = ((y + 1) * t - camY).roundToInt()
                val dstW = (x1 - x0).coerceAtLeast(1)
                val dstH = (y1 - y0).coerceAtLeast(1)

                when (RpgWorldData.tileGrid[y][x]) {
                    TileType.GRASS -> {
                        if (tileset != null) {
                            val tileImg = if ((x + y) % 2 == 0) tileset.grassA else tileset.grassB
                            drawPixelTile(tileImg, x0, y0, dstW, dstH)
                        } else {
                            drawRect(if ((x + y) % 2 == 0) grassBase else grassAlt, Offset(sx, sy), Size(t + 1f, t + 1f))
                        }
                    }
                    TileType.TALL_GRASS -> {
                        if (tileset != null) {
                            drawPixelTile(tileset.grassB, x0, y0, dstW, dstH)
                        } else {
                            drawRect(grassAlt, Offset(sx, sy), Size(t + 1f, t + 1f))
                        }
                        for (i in 0..3) {
                            val gx = sx + t * (0.15f + i * 0.22f)
                            drawRect(tallGrass.copy(alpha = 0.65f), Offset(gx, sy + t * 0.2f), Size(t * 0.1f, t * 0.55f))
                        }
                    }
                    TileType.FOREST_FLOOR -> {
                        if (tileset != null) {
                            drawPixelTile(tileset.grassA, x0, y0, dstW, dstH)
                            drawRect(Color(0xFF14532D).copy(alpha = 0.28f), Offset(sx, sy), Size(t + 1f, t + 1f))
                        } else {
                            drawRect(Color(0xFF3E6F30), Offset(sx, sy), Size(t + 1f, t + 1f))
                        }
                    }
                    TileType.SAND_BANK -> {
                        if (tileset != null) {
                            drawPixelTile(tileset.sand, x0, y0, dstW, dstH)
                        } else {
                            drawRect(sandColor, Offset(sx, sy), Size(t + 1f, t + 1f))
                            drawRect(Color(0xFFE7C983), Offset(sx + 2f, sy + 2f), Size(t - 4f, t - 4f))
                        }
                    }
                    TileType.WATER -> {
                        drawRect(waterMain, Offset(sx, sy), Size(t + 1f, t + 1f))
                        drawRect(waterDeep, Offset(sx, sy), Size(t, t * 0.16f))
                        if ((x + y) % 3 == 0) {
                            val rx = sx + t * (0.22f + animWave * 0.08f)
                            drawRect(waterRipple, Offset(rx, sy + t * 0.45f), Size(t * 0.38f, t * 0.08f))
                        }
                        // Lily pad on pond tiles
                        if ((x == 8 && y == 15) || (x == 8 && y == 20)) {
                            drawOval(Color(0xFF4ADE80), Offset(sx + t * 0.25f, sy + t * 0.3f), Size(t * 0.42f, t * 0.32f))
                            drawRect(waterMain, Offset(sx + t * 0.46f, sy + t * 0.44f), Size(t * 0.2f, t * 0.08f))
                        }
                    }
                    TileType.BRIDGE -> {
                        drawRect(waterDeep, Offset(sx, sy), Size(t + 1f, t + 1f))
                        if (tileset != null) {
                            drawPixelTile(tileset.bridge, x0, y0, dstW, dstH)
                        } else {
                            drawRect(bridgeWood, Offset(sx, sy + t * 0.06f), Size(t + 1f, t * 0.88f))
                            for (i in 0..3) {
                                drawRect(bridgeDark, Offset(sx + i * t * 0.25f, sy + t * 0.06f), Size(2f, t * 0.88f))
                            }
                            drawRect(fenceDark, Offset(sx, sy), Size(t + 1f, t * 0.09f))
                            drawRect(fenceDark, Offset(sx, sy + t * 0.91f), Size(t + 1f, t * 0.09f))
                        }
                    }
                    TileType.ROAD_STONE -> {
                        if (tileset != null) {
                            val roadImg = if ((x + y) % 2 == 0) tileset.roadA else tileset.roadB
                            drawPixelTile(roadImg, x0, y0, dstW, dstH)
                        } else {
                            drawRect(grassAlt, Offset(sx, sy), Size(t + 1f, t + 1f))
                            drawCobble(sx + t * 0.08f, sy + t * 0.1f, t * 0.38f, t * 0.32f)
                            drawCobble(sx + t * 0.54f, sy + t * 0.14f, t * 0.36f, t * 0.28f)
                            drawCobble(sx + t * 0.14f, sy + t * 0.56f, t * 0.34f, t * 0.3f)
                            drawCobble(sx + t * 0.56f, sy + t * 0.54f, t * 0.34f, t * 0.32f)
                        }
                    }
                    TileType.DIRT_SOIL -> {
                        val soil = world.soilTiles["$x,$y"]
                        if (tileset != null) {
                            drawPixelTile(tileset.soil, x0, y0, dstW, dstH)
                            if (soil?.watered == true) {
                                // Subtle dark moisture overlay keeps the custom soil texture readable
                                drawRect(Color(0xFF1F1209).copy(alpha = 0.34f), Offset(sx, sy), Size(t + 1f, t + 1f))
                            }
                        } else {
                            drawRect(if (soil?.watered == true) soilWet else soilDry, Offset(sx, sy), Size(t + 1f, t + 1f))
                            if (soil?.tilled == true) {
                                drawRect(
                                    Color(0xFF432613).copy(alpha = 0.25f),
                                    Offset(sx + 4f, sy + t * 0.28f),
                                    Size(t - 8f, t * 0.1f)
                                )
                                drawRect(
                                    Color(0xFF432613).copy(alpha = 0.25f),
                                    Offset(sx + 4f, sy + t * 0.65f),
                                    Size(t - 8f, t * 0.1f)
                                )
                            }
                        }
                    }
                    else -> {
                        if (tileset != null) {
                            drawPixelTile(tileset.grassA, x0, y0, dstW, dstH)
                        } else {
                            drawRect(grassBase, Offset(sx, sy), Size(t + 1f, t + 1f))
                        }
                    }
                }
            }
        }

        // 2. Flowers
        RpgWorldData.flowers.forEach { fl ->
            val fx = fl.tx * t - camX
            val fy = fl.ty * t - camY
            if (fx > -t && fx < size.width + t && fy > -t && fy < size.height + t) {
                drawCircle(Color(fl.colorHex), t * 0.09f, Offset(fx, fy))
                drawCircle(Color(0xFFFACC15), t * 0.04f, Offset(fx, fy))
            }
        }

        // 3. Fences (custom transparent cutout tile Ô 8)
        RpgWorldData.fences.forEach { (fx, fy) ->
            val sx = fx * t - camX
            val sy = fy * t - camY
            if (sx > -t && sx < size.width + t && sy > -t && sy < size.height + t) {
                if (tileset != null) {
                    val x0 = sx.roundToInt()
                    val y0 = sy.roundToInt()
                    val dstW = (((fx + 1) * t - camX).roundToInt() - x0).coerceAtLeast(1)
                    val dstH = (((fy + 1) * t - camY).roundToInt() - y0).coerceAtLeast(1)
                    drawPixelTile(tileset.fence, x0, y0, dstW, dstH)
                } else {
                    drawRect(fenceDark, Offset(sx, sy + t * 0.36f), Size(t, t * 0.26f))
                    drawRect(fenceWood, Offset(sx, sy + t * 0.4f), Size(t, t * 0.18f))
                    drawRect(fenceDark, Offset(sx + t * 0.36f, sy + t * 0.16f), Size(t * 0.28f, t * 0.68f))
                    drawRect(fenceWood, Offset(sx + t * 0.4f, sy + t * 0.2f), Size(t * 0.2f, t * 0.56f))
                }
            }
        }

        // 4. Crops on soil
        world.soilTiles.values.forEach { soil ->
            if (soil.cropId.isNotEmpty()) {
                val sx = soil.tx * t - camX
                val sy = soil.ty * t - camY
                if (sx > -t && sx < size.width + t && sy > -t && sy < size.height + t) {
                    drawCrop(soil, sx, sy, t, animWave)
                }
            }
        }

        // 5. Expansion Barrier / Gate Sign on East Side
        if (!world.expansionUnlocked) {
            for (y in 21..27) {
                val sx = 35 * t - camX
                val sy = y * t - camY
                drawRect(Color(0xFF92400E), Offset(sx + t * 0.15f, sy + t * 0.25f), Size(t * 0.7f, t * 0.45f))
                drawRect(Color(0xFFFDE047), Offset(sx + t * 0.2f, sy + t * 0.35f), Size(t * 0.6f, t * 0.12f))
            }
            val signX = RpgWorldData.EXPANSION_SIGN_TX * t - camX
            val signY = RpgWorldData.EXPANSION_SIGN_TY * t - camY
            drawRect(Color(0xFF78350F), Offset(signX - t * 0.08f, signY), Size(t * 0.16f, t * 0.45f))
            drawRect(Color(0xFFFEF08A), Offset(signX - t * 0.42f, signY - t * 0.36f), Size(t * 0.84f, t * 0.46f))
            drawRect(Color(0xFF451A03), Offset(signX - t * 0.42f, signY - t * 0.36f), Size(t * 0.84f, t * 0.46f), style = Stroke(2f))
        }

        // 6. Marketplace stall, Mailbox, Chest, Outdoor Cooking Pot
        drawMarketStall(RpgWorldData.MARKET_STALL_TX * t - camX, RpgWorldData.MARKET_STALL_TY * t - camY, t)
        drawMailbox(RpgWorldData.MAILBOX_TX * t - camX, RpgWorldData.MAILBOX_TY * t - camY, t)
        drawChest(RpgWorldData.CHEST_TX * t - camX, RpgWorldData.CHEST_TY * t - camY, t)
        drawCookingPot(RpgWorldData.COOK_OUTDOOR_TX * t - camX, RpgWorldData.COOK_OUTDOOR_TY * t - camY, t, animWave)

        // 7. Buildings (Farmhouse + Glass Greenhouse, Tech House, Lab, Library, Counseling, Restaurant)
        RpgWorldData.buildings.forEach { b ->
            drawBuilding(b, t, camX, camY, tileset?.door)
        }

        // 8. Trees
        RpgWorldData.trees.forEach { tr ->
            drawTree(tr, t, camX, camY)
        }

        // 9. Animals
        world.animals.forEach { a ->
            drawAnimal(a, t, camX, camY)
        }

        // 10. Active interaction tile reticle bracket (just like reference image!)
        world.activeTarget?.let { tgt ->
            val rx = floor(tgt.tx) * t - camX
            val ry = floor(tgt.ty) * t - camY
            drawCornerReticle(rx, ry, t)
        }

        // 11. NPCs outdoors
        world.npcs.filter { it.scene == SceneId.WORLD }.forEach { npc ->
            drawCharacter(
                x = npc.x * t - camX,
                y = npc.y * t - camY,
                t = t,
                hair = Color(npc.def.hairColorHex),
                shirt = Color(npc.def.shirtColorHex),
                pants = Color(npc.def.pantsColorHex),
                facing = npc.facing,
                moving = npc.moving,
                animTime = npc.animTime,
                swingTime = 0f,
                tool = ToolKind.WATER
            )
            // Crisp floating exclamation mark "!" quest indicator above Emma / NPCs!
            if (npc.def.id == "emma" || npc.def.id == "alex" || npc.def.id == "mia") {
                val bob = sin(world.animTime * 2.5f + npc.def.id.hashCode()) * 4f
                drawExclamationBubble(npc.x * t - camX, npc.y * t - camY - t * 1.15f + bob, t)
            }
        }

        // 12. Player Character
        drawCharacter(
            x = world.playerX * t - camX,
            y = world.playerY * t - camY,
            t = t,
            hair = Color(0xFF5D3A1A),
            shirt = Color(0xFFEA580C),
            pants = Color(0xFF1D4ED8),
            facing = world.facing,
            moving = world.moving,
            animTime = world.animTime,
            swingTime = world.toolSwingTime,
            tool = world.activeTool
        )

        // 13. Butterflies
        butterflies.forEach { b ->
            val bx = b.x * t - camX
            val by = b.y * t - camY
            val flap = abs(sin(b.phase * 6f))
            drawRect(Color(b.colorHex), Offset(bx - 5f * flap, by - 3f), Size(5f * flap + 2f, 5f))
            drawRect(Color(b.colorHex), Offset(bx + 1f, by - 3f), Size(5f * flap + 2f, 5f))
        }

        // 14. Particles
        world.particles.forEach { p ->
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = Color(p.colorHex).copy(alpha = alpha),
                radius = p.sizePx * (0.5f + alpha * 0.5f),
                center = Offset(p.x * t - camX, p.y * t - camY)
            )
        }
    }

    private fun DrawScope.drawInteriorScene(
        world: RpgWorldSnapshot,
        t: Float,
        camX: Float,
        camY: Float
    ) {
        drawRect(Color(0xFF1E1B4B), size = size)
        val roomW = 11
        val roomH = 8

        val floorCol = when (world.scene) {
            SceneId.LAB, SceneId.TECH_HOUSE -> Color(0xFFE2E8F0)
            SceneId.RESTAURANT -> Color(0xFFFEF3C7)
            else -> Color(0xFFC28E58)
        }
        val wallCol = when (world.scene) {
            SceneId.TECH_HOUSE -> Color(0xFF1E3A8A)
            SceneId.LAB -> Color(0xFF0F766E)
            SceneId.LIBRARY -> Color(0xFF78350F)
            SceneId.COUNSELING -> Color(0xFF4338CA)
            SceneId.RESTAURANT -> Color(0xFF991B1B)
            else -> Color(0xFF92400E)
        }

        for (y in 0 until roomH) {
            for (x in 0 until roomW) {
                val sx = x * t - camX
                val sy = y * t - camY
                if (y <= 1 || x == 0 || x == roomW - 1 || y == roomH - 1) {
                    drawRect(wallCol, Offset(sx, sy), Size(t + 1f, t + 1f))
                } else {
                    drawRect(
                        if ((x + y) % 2 == 0) floorCol else floorCol.copy(alpha = 0.92f),
                        Offset(sx, sy),
                        Size(t + 1f, t + 1f)
                    )
                }
            }
        }
        // Cozy center rug
        drawRoundRect(
            color = Color(0xFF0F766E).copy(alpha = 0.35f),
            topLeft = Offset(3.5f * t - camX, 3.3f * t - camY),
            size = Size(4 * t, 2.2f * t),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Exit doormat
        drawRect(Color(0xFFEA580C), Offset(5 * t - camX, 6.75f * t - camY), Size(t, t * 0.4f))

        // Thematic interior furniture
        if (world.scene == SceneId.RESTAURANT) {
            drawCookingPot(3.0f * t - camX, 3.0f * t - camY, t, sin(world.animTime * 2f))
        }
        if (world.scene == SceneId.LIBRARY) {
            // Tall wooden bookshelves along the north wall of the Library
            drawBookshelf(2.0f * t - camX, 1.85f * t - camY, t * 1.4f, t * 0.95f)
            drawBookshelf(4.2f * t - camX, 1.85f * t - camY, t * 1.4f, t * 0.95f)
            drawBookshelf(6.4f * t - camX, 1.85f * t - camY, t * 1.4f, t * 0.95f)
            drawBookshelf(8.4f * t - camX, 1.85f * t - camY, t * 1.4f, t * 0.95f)
            // Bookshop service counter in front of Arthur
            val counterX = 4.6f * t - camX
            val counterY = 3.25f * t - camY
            drawRoundRect(Color(0xFF451A03), Offset(counterX - 2f, counterY - 2f), Size(t * 1.9f + 4f, t * 0.58f + 4f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF92400E), Offset(counterX, counterY), Size(t * 1.9f, t * 0.54f), CornerRadius(5f, 5f))
            drawRect(Color(0xFFD97706), Offset(counterX + 4f, counterY + 4f), Size(t * 1.9f - 8f, t * 0.18f))
            // Little stacked books on counter
            drawRect(Color(0xFFDC2626), Offset(counterX + t * 0.25f, counterY - t * 0.1f), Size(t * 0.3f, t * 0.18f))
            drawRect(Color(0xFF2563EB), Offset(counterX + t * 0.3f, counterY - t * 0.2f), Size(t * 0.26f, t * 0.14f))
        }
        if (world.scene == SceneId.PLAYER_HOUSE) {
            drawChest(8.2f * t - camX, 3.0f * t - camY, t)
            // Cozy Wooden Bookshelf for purchased AI books!
            drawBookshelf(
                cx = RpgConfig.BOOKSHELF_TX * t - camX,
                cy = RpgConfig.BOOKSHELF_TY * t - camY,
                w = t * 1.35f,
                h = t * 1.05f
            )
            // Subtle warm golden indicator dot above bookshelf
            val bob = sin(world.animTime * 2.5f) * 3f
            drawCircle(
                Color(0xFFFACC15),
                t * 0.12f,
                Offset((RpgConfig.BOOKSHELF_TX + 0.67f) * t - camX, (RpgConfig.BOOKSHELF_TY - 0.18f) * t - camY + bob)
            )
        }

        // Indoor NPCs
        world.npcs.filter { it.scene == world.scene }.forEach { npc ->
            drawCharacter(
                npc.x * t - camX, npc.y * t - camY, t,
                Color(npc.def.hairColorHex), Color(npc.def.shirtColorHex), Color(npc.def.pantsColorHex),
                FacingDir.DOWN, false, npc.animTime, 0f, ToolKind.WATER
            )
            if (npc.def.isBookseller) {
                val bob = sin(world.animTime * 2.6f) * 3.5f
                drawBookBadge(npc.x * t - camX, npc.y * t - camY - t * 1.15f + bob, t)
            } else {
                drawExclamationBubble(npc.x * t - camX, npc.y * t - camY - t * 1.15f, t)
            }
        }

        // Player
        drawCharacter(
            world.playerX * t - camX, world.playerY * t - camY, t,
            Color(0xFF5D3A1A), Color(0xFFEA580C), Color(0xFF1D4ED8),
            world.facing, world.moving, world.animTime, world.toolSwingTime, world.activeTool
        )

        world.activeTarget?.let { tgt ->
            drawCornerReticle(floor(tgt.tx) * t - camX, floor(tgt.ty) * t - camY, t)
        }
    }

    private fun DrawScope.drawBookshelf(cx: Float, cy: Float, w: Float, h: Float) {
        drawRoundRect(Color(0xFF451A03), Offset(cx - 3f, cy - 3f), Size(w + 6f, h + 6f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFF78350F), Offset(cx, cy), Size(w, h), CornerRadius(4f, 4f))
        val colors = listOf(Color(0xFFDC2626), Color(0xFF2563EB), Color(0xFF16A34A), Color(0xFFD97706), Color(0xFF7C3AED), Color(0xFF0D9488))
        val shelfRows = 2
        val rowH = (h - 12f) / shelfRows
        for (r in 0 until shelfRows) {
            val ry = cy + 6f + r * rowH
            drawRect(Color(0xFF291709), Offset(cx + 5f, ry), Size(w - 10f, rowH - 5f))
            val count = 6
            val bw = (w - 16f) / count
            for (i in 0 until count) {
                val bookColor = colors[(i + r * 2) % colors.size]
                val bh = rowH * (if ((i + r) % 2 == 0) 0.72f else 0.6f)
                drawRect(bookColor, Offset(cx + 8f + i * bw, ry + (rowH - 5f) - bh), Size(bw - 2.5f, bh))
            }
        }
    }

    private fun DrawScope.drawBookBadge(cx: Float, cy: Float, t: Float) {
        drawRoundRect(Color.White, Offset(cx - t * 0.22f, cy - t * 0.4f), Size(t * 0.44f, t * 0.36f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFF7F1D1D), Offset(cx - t * 0.18f, cy - t * 0.36f), Size(t * 0.36f, t * 0.28f), CornerRadius(4f, 4f))
        drawRect(Color(0xFFFEF08A), Offset(cx - t * 0.12f, cy - t * 0.3f), Size(t * 0.1f, t * 0.16f))
        drawRect(Color(0xFFFEF08A), Offset(cx + t * 0.02f, cy - t * 0.3f), Size(t * 0.1f, t * 0.16f))
    }

    private fun DrawScope.drawCobble(x: Float, y: Float, w: Float, h: Float) {
        drawRoundRect(cobbleShade, Offset(x, y + 2f), Size(w, h), CornerRadius(6f, 6f))
        drawRoundRect(cobbleBase, Offset(x, y), Size(w, h), CornerRadius(6f, 6f))
    }

    private fun DrawScope.drawCrop(soil: SoilState, sx: Float, sy: Float, t: Float, wave: Float) {
        val sway = if (soil.stage >= 2) wave * 1.5f else 0f
        when (soil.stage) {
            1 -> {
                drawRect(Color(0xFF22C55E), Offset(sx + t * 0.42f, sy + t * 0.48f), Size(t * 0.16f, t * 0.25f))
                drawRect(Color(0xFF86EFAC), Offset(sx + t * 0.34f, sy + t * 0.42f), Size(t * 0.14f, t * 0.12f))
                drawRect(Color(0xFF86EFAC), Offset(sx + t * 0.52f, sy + t * 0.42f), Size(t * 0.14f, t * 0.12f))
            }
            2 -> {
                drawRect(Color(0xFF15803D), Offset(sx + t * 0.38f + sway, sy + t * 0.26f), Size(t * 0.24f, t * 0.48f))
                drawRect(Color(0xFF4ADE80), Offset(sx + t * 0.24f + sway, sy + t * 0.36f), Size(t * 0.52f, t * 0.18f))
            }
            else -> {
                // Mature vibrant crops matching reference!
                when (soil.cropId) {
                    CropKind.WHEAT.id -> {
                        drawRect(Color(0xFFD97706), Offset(sx + t * 0.12f + sway, sy + t * 0.18f), Size(t * 0.76f, t * 0.65f))
                        drawRect(Color(0xFFFACC15), Offset(sx + t * 0.18f + sway, sy + t * 0.08f), Size(t * 0.64f, t * 0.6f))
                        drawRect(Color(0xFFFEF08A), Offset(sx + t * 0.28f + sway, sy + t * 0.12f), Size(t * 0.44f, t * 0.28f))
                    }
                    CropKind.TOMATO.id -> {
                        drawRect(Color(0xFF15803D), Offset(sx + t * 0.28f + sway, sy + t * 0.1f), Size(t * 0.44f, t * 0.72f))
                        drawCircle(Color(0xFFDC2626), t * 0.12f, Offset(sx + t * 0.34f + sway, sy + t * 0.32f))
                        drawCircle(Color(0xFFDC2626), t * 0.12f, Offset(sx + t * 0.64f + sway, sy + t * 0.52f))
                    }
                    CropKind.CARROT.id -> {
                        drawRect(Color(0xFF22C55E), Offset(sx + t * 0.34f, sy + t * 0.26f), Size(t * 0.32f, t * 0.24f))
                        drawRect(Color(0xFFEA580C), Offset(sx + t * 0.36f, sy + t * 0.5f), Size(t * 0.28f, t * 0.28f))
                    }
                    CropKind.EGGPLANT.id -> {
                        drawRect(Color(0xFF15803D), Offset(sx + t * 0.28f + sway, sy + t * 0.14f), Size(t * 0.44f, t * 0.64f))
                        drawOval(Color(0xFF6B21A8), Offset(sx + t * 0.3f + sway, sy + t * 0.36f), Size(t * 0.24f, t * 0.34f))
                    }
                    else -> {
                        drawCircle(Color(0xFF16A34A), t * 0.28f, Offset(sx + t * 0.5f, sy + t * 0.52f))
                        drawCircle(Color(0xFF86EFAC), t * 0.18f, Offset(sx + t * 0.46f, sy + t * 0.48f))
                    }
                }
            }
        }
    }

    private fun DrawScope.drawPixelTile(
        image: ImageBitmap,
        x: Int,
        y: Int,
        w: Int,
        h: Int
    ) {
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(image.width, image.height),
            dstOffset = IntOffset(x, y),
            dstSize = IntSize(w, h),
            filterQuality = FilterQuality.None
        )
    }

    private fun DrawScope.drawBuilding(
        b: BuildingDef,
        t: Float,
        camX: Float,
        camY: Float,
        doorSprite: ImageBitmap?
    ) {
        val sx = b.tx * t - camX
        val sy = b.ty * t - camY
        val bw = b.w * t
        val bh = b.h * t

        // Soft drop shadow
        drawRect(Color.Black.copy(alpha = 0.2f), Offset(sx + 6f, sy + bh - 8f), Size(bw, 16f))
        // Walls
        drawRect(Color(0xFF451A03), Offset(sx - 2f, sy + t * 0.8f), Size(bw + 4f, bh - t * 0.8f + 2f))
        drawRect(Color(b.wallColor), Offset(sx, sy + t * 0.85f), Size(bw, bh - t * 0.85f))
        // Roof
        drawRect(Color(0xFF451A03), Offset(sx - 6f, sy - 4f), Size(bw + 12f, t * 1.15f))
        drawRect(Color(b.roofColor), Offset(sx - 2f, sy), Size(bw + 4f, t * 1.05f))
        // Doorway — custom vertical 16x32 sprite preserving exact 1:2 aspect ratio
        val doorX = b.doorTx * t - camX
        val doorY = b.doorTy * t - camY
        if (doorSprite != null) {
            val doorW = (t * 0.85f).roundToInt().coerceAtLeast(1)
            val doorH = (doorW * 2) // exact 16:32 portrait ratio
            val dx = (doorX + (t - doorW) / 2f).roundToInt()
            val dy = (doorY + t * 0.98f - doorH).roundToInt()
            drawPixelTile(doorSprite, dx, dy, doorW, doorH)
        } else {
            drawRoundRect(
                Color(0xFF291709),
                Offset(doorX + t * 0.1f, doorY - t * 0.2f),
                Size(t * 0.8f, t * 1.1f),
                CornerRadius(t * 0.35f, t * 0.35f)
            )
        }
        // Warm bay windows (shifted slightly right so doors never overlap on narrower buildings)
        drawRect(Color(0xFF38BDF8), Offset(sx + bw * 0.62f, sy + t * 1.7f), Size(bw * 0.28f, t * 1.4f))
        drawRect(Color.White.copy(alpha = 0.55f), Offset(sx + bw * 0.66f, sy + t * 1.85f), Size(bw * 0.08f, t * 1.0f))

        // Attached Glass Greenhouse for Player Farmhouse (exact nod to reference art!)
        if (b.hasGreenhouse) {
            val gx = sx + bw
            val gy = sy + t * 0.7f
            val gw = 3 * t
            val gh = bh - t * 0.7f
            drawRect(Color(0xFF0284C7).copy(alpha = 0.55f), Offset(gx, gy), Size(gw, gh))
            drawRect(Color(0xFF93C5FD).copy(alpha = 0.5f), Offset(gx + 6f, gy + 6f), Size(gw - 12f, gh * 0.4f))
            drawRect(Color(0xFF451A03), Offset(gx, gy), Size(gw, gh), style = Stroke(3f))
            // Potted sunflowers inside greenhouse
            drawCircle(Color(0xFFFACC15), t * 0.18f, Offset(gx + t * 0.6f, gy + gh - t * 0.45f))
            drawCircle(Color(0xFF38BDF8), t * 0.18f, Offset(gx + t * 1.5f, gy + gh - t * 0.45f))
            drawCircle(Color(0xFFFACC15), t * 0.18f, Offset(gx + t * 2.4f, gy + gh - t * 0.45f))
        }
    }

    private fun DrawScope.drawTree(tr: WorldTree, t: Float, camX: Float, camY: Float) {
        val cx = tr.tx * t - camX
        val cy = tr.ty * t - camY
        if (cx < -t * 2 || cx > size.width + t * 2 || cy < -t * 2 || cy > size.height + t * 2) return
        drawOval(Color.Black.copy(alpha = 0.18f), Offset(cx - t * 0.6f, cy + t * 0.25f), Size(t * 1.2f, t * 0.4f))
        // Trunk
        drawRect(Color(0xFF78350F), Offset(cx - t * 0.16f, cy - t * 0.15f), Size(t * 0.32f, t * 0.6f))
        when (tr.style) {
            1 -> { // Golden autumn pine (matching reference!)
                drawRect(Color(0xFFD97706), Offset(cx - t * 0.72f, cy - t * 0.55f), Size(t * 1.44f, t * 0.48f))
                drawRect(Color(0xFFF59E0B), Offset(cx - t * 0.56f, cy - t * 0.98f), Size(t * 1.12f, t * 0.48f))
                drawRect(Color(0xFFFDE68A), Offset(cx - t * 0.32f, cy - t * 1.32f), Size(t * 0.64f, t * 0.4f))
            }
            2 -> { // Berry bush
                drawCircle(Color(0xFF15803D), t * 0.45f, Offset(cx, cy - t * 0.1f))
                drawCircle(Color(0xFFDC2626), t * 0.08f, Offset(cx - t * 0.18f, cy - t * 0.15f))
                drawCircle(Color(0xFFDC2626), t * 0.08f, Offset(cx + t * 0.16f, cy - t * 0.02f))
            }
            3 -> { // Deep forest pine
                drawRect(Color(0xFF14532D), Offset(cx - t * 0.68f, cy - t * 0.6f), Size(t * 1.36f, t * 0.5f))
                drawRect(Color(0xFF166534), Offset(cx - t * 0.48f, cy - t * 1.05f), Size(t * 0.96f, t * 0.48f))
                drawRect(Color(0xFF22C55E), Offset(cx - t * 0.25f, cy - t * 1.4f), Size(t * 0.5f, t * 0.4f))
            }
            else -> { // Lush green round canopy
                drawCircle(Color(0xFF15803D), t * 0.72f, Offset(cx, cy - t * 0.65f))
                drawCircle(Color(0xFF22C55E), t * 0.58f, Offset(cx - t * 0.06f, cy - t * 0.74f))
                drawCircle(Color(0xFF86EFAC), t * 0.28f, Offset(cx - t * 0.18f, cy - t * 0.94f))
            }
        }
    }

    private fun DrawScope.drawAnimal(a: AnimalActor, t: Float, camX: Float, camY: Float) {
        val cx = a.tx * t - camX
        val cy = a.ty * t - camY
        val body = when (a.kind) {
            "hen" -> Color.White
            "duck" -> Color(0xFFFDE047)
            "pig" -> Color(0xFFF9A8D4)
            else -> Color(0xFFF1F5F9)
        }
        drawOval(Color.Black.copy(alpha = 0.2f), Offset(cx - t * 0.28f, cy + t * 0.08f), Size(t * 0.56f, t * 0.2f))
        drawRoundRect(Color(0xFF451A03), Offset(cx - t * 0.3f, cy - t * 0.35f), Size(t * 0.6f, t * 0.48f), CornerRadius(8f, 8f))
        drawRoundRect(body, Offset(cx - t * 0.26f, cy - t * 0.31f), Size(t * 0.52f, t * 0.4f), CornerRadius(6f, 6f))
        drawCircle(Color.Black, 2.5f, Offset(cx - t * 0.1f, cy - t * 0.15f))
        drawCircle(Color.Black, 2.5f, Offset(cx + t * 0.1f, cy - t * 0.15f))
        if (a.ready) {
            drawCircle(Color(0xFFFEF08A), t * 0.11f, Offset(cx, cy - t * 0.52f))
        }
    }

    private fun DrawScope.drawMarketStall(cx: Float, cy: Float, t: Float) {
        drawRect(Color(0xFF78350F), Offset(cx - t * 0.85f, cy - t * 0.2f), Size(t * 1.7f, t * 0.7f))
        // Striped red/white awning
        for (i in 0..3) {
            drawRect(
                if (i % 2 == 0) Color(0xFFDC2626) else Color.White,
                Offset(cx - t * 0.9f + i * t * 0.45f, cy - t * 0.75f),
                Size(t * 0.45f, t * 0.5f)
            )
        }
    }

    private fun DrawScope.drawMailbox(cx: Float, cy: Float, t: Float) {
        drawRect(Color(0xFF78350F), Offset(cx - 4f, cy - t * 0.1f), Size(8f, t * 0.5f))
        drawRect(Color(0xFF92400E), Offset(cx - t * 0.24f, cy - t * 0.42f), Size(t * 0.48f, t * 0.34f))
        drawRect(Color(0xFFDC2626), Offset(cx + t * 0.22f, cy - t * 0.48f), Size(6f, t * 0.22f))
    }

    private fun DrawScope.drawChest(cx: Float, cy: Float, t: Float) {
        drawRect(Color(0xFF451A03), Offset(cx - t * 0.34f, cy - t * 0.26f), Size(t * 0.68f, t * 0.52f))
        drawRect(Color(0xFFD97706), Offset(cx - t * 0.3f, cy - t * 0.22f), Size(t * 0.6f, t * 0.44f))
        drawRect(Color(0xFFFACC15), Offset(cx - 4f, cy - 4f), Size(8f, 10f))
    }

    private fun DrawScope.drawCookingPot(cx: Float, cy: Float, t: Float, wave: Float) {
        drawCircle(Color(0xFF334155), t * 0.36f, Offset(cx, cy))
        drawCircle(Color(0xFFEA580C), t * (0.2f + abs(wave) * 0.05f), Offset(cx, cy))
        drawCircle(Color(0xFFFEF08A), t * 0.12f, Offset(cx, cy))
    }

    private fun DrawScope.drawCharacter(
        x: Float,
        y: Float,
        t: Float,
        hair: Color,
        shirt: Color,
        pants: Color,
        facing: FacingDir,
        moving: Boolean,
        animTime: Float,
        swingTime: Float,
        tool: ToolKind
    ) {
        val bob = if (moving) sin(animTime * 2f) * 3.5f else sin(animTime) * 1.2f
        val legSwing = if (moving) sin(animTime * 2f) * 5f else 0f

        // Shadow
        drawOval(Color.Black.copy(alpha = 0.25f), Offset(x - t * 0.28f, y + t * 0.08f), Size(t * 0.56f, t * 0.22f))
        // Legs
        drawRect(pants, Offset(x - t * 0.19f, y - t * 0.22f + legSwing * 0.5f), Size(t * 0.15f, t * 0.26f))
        drawRect(pants, Offset(x + t * 0.04f, y - t * 0.22f - legSwing * 0.5f), Size(t * 0.15f, t * 0.26f))
        // Shirt torso
        drawRoundRect(Color(0xFF1F1209), Offset(x - t * 0.24f, y - t * 0.56f + bob), Size(t * 0.48f, t * 0.38f), CornerRadius(6f, 6f))
        drawRoundRect(shirt, Offset(x - t * 0.2f, y - t * 0.52f + bob), Size(t * 0.4f, t * 0.3f), CornerRadius(4f, 4f))
        // Head
        drawRoundRect(Color(0xFF1F1209), Offset(x - t * 0.28f, y - t * 1.0f + bob), Size(t * 0.56f, t * 0.48f), CornerRadius(10f, 10f))
        drawRoundRect(Color(0xFFFDE6C4), Offset(x - t * 0.23f, y - t * 0.94f + bob), Size(t * 0.46f, t * 0.38f), CornerRadius(8f, 8f))
        // Hair cap
        drawRoundRect(hair, Offset(x - t * 0.26f, y - t * 1.02f + bob), Size(t * 0.52f, t * 0.24f), CornerRadius(8f, 8f))

        // Eyes based on facing direction
        if (facing != FacingDir.UP) {
            val exShift = when (facing) { FacingDir.LEFT -> -t * 0.06f; FacingDir.RIGHT -> t * 0.06f; else -> 0f }
            drawRect(Color(0xFF1E293B), Offset(x - t * 0.12f + exShift, y - t * 0.72f + bob), Size(4f, 6f))
            drawRect(Color(0xFF1E293B), Offset(x + t * 0.06f + exShift, y - t * 0.72f + bob), Size(4f, 6f))
        }

        // Tool swing visual (watering can / hoe / scythe!)
        if (swingTime > 0f) {
            val dir = when (facing) {
                FacingDir.LEFT -> -1f
                FacingDir.RIGHT -> 1f
                else -> 0.6f
            }
            val toolColor = when (tool) {
                ToolKind.WATER -> Color(0xFF64748B)
                ToolKind.HOE -> Color(0xFFD97706)
                ToolKind.SEED -> Color(0xFFFACC15)
                ToolKind.SCYTHE -> Color(0xFF94A3B8)
            }
            drawRect(toolColor, Offset(x + dir * t * 0.32f, y - t * 0.45f), Size(t * 0.28f, t * 0.22f))
        }
    }

    private fun DrawScope.drawCornerReticle(x: Float, y: Float, t: Float) {
        val len = t * 0.26f
        val stroke = 3.5f
        val c = Color.White
        // Top-left
        drawLine(c, Offset(x, y), Offset(x + len, y), stroke)
        drawLine(c, Offset(x, y), Offset(x, y + len), stroke)
        // Top-right
        drawLine(c, Offset(x + t, y), Offset(x + t - len, y), stroke)
        drawLine(c, Offset(x + t, y), Offset(x + t, y + len), stroke)
        // Bottom-left
        drawLine(c, Offset(x, y + t), Offset(x + len, y + t), stroke)
        drawLine(c, Offset(x, y + t), Offset(x, y + t - len), stroke)
        // Bottom-right
        drawLine(c, Offset(x + t, y + t), Offset(x + t - len, y + t), stroke)
        drawLine(c, Offset(x + t, y + t), Offset(x + t, y + t - len), stroke)
    }

    private fun DrawScope.drawExclamationBubble(cx: Float, cy: Float, t: Float) {
        drawRoundRect(Color.White, Offset(cx - t * 0.14f, cy - t * 0.42f), Size(t * 0.28f, t * 0.48f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFF0284C7), Offset(cx - t * 0.1f, cy - t * 0.38f), Size(t * 0.2f, t * 0.4f), CornerRadius(4f, 4f))
        drawRect(Color.White, Offset(cx - 2.5f, cy - t * 0.3f), Size(5f, t * 0.18f))
        drawRect(Color.White, Offset(cx - 2.5f, cy - t * 0.08f), Size(5f, 5f))
    }
}
