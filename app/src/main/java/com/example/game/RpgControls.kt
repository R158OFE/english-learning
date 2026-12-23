package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.PixelSun
import kotlin.math.hypot

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    sizeDp: Float = RpgConfig.DEFAULT_JOYSTICK_SIZE_DP,
    onDirectionChanged: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .pointerInput(sizeDp) {
                val maxRadius = size.width / 2f * 0.68f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    fun updateFrom(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadius && dist > 0f) {
                            Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                        } else delta
                        knobOffset = clamped
                        onDirectionChanged(clamped.x / maxRadius, clamped.y / maxRadius)
                    }
                    updateFrom(down.position)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null) {
                            if (change.pressed) {
                                updateFrom(change.position)
                                change.consume()
                            } else {
                                break
                            }
                        } else break
                    } while (true)
                    knobOffset = Offset.Zero
                    onDirectionChanged(0f, 0f)
                }
            }
            .testTag("rpg_virtual_joystick")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.width / 2f - 4f
            drawCircle(Color.Black.copy(alpha = 0.28f), outerR, center)
            drawCircle(Color.White.copy(alpha = 0.45f), outerR, center, style = Stroke(3f))
            // Subtle compass ticks
            drawCircle(Color.White.copy(alpha = 0.35f), 4f, Offset(center.x, center.y - outerR + 12f))
            drawCircle(Color.White.copy(alpha = 0.35f), 4f, Offset(center.x, center.y + outerR - 12f))
            drawCircle(Color.White.copy(alpha = 0.35f), 4f, Offset(center.x - outerR + 12f, center.y))
            drawCircle(Color.White.copy(alpha = 0.35f), 4f, Offset(center.x + outerR - 12f, center.y))

            val knobPos = center + knobOffset
            drawCircle(Color(0xFFFEF08A).copy(alpha = 0.85f), outerR * 0.42f, knobPos)
            drawCircle(Color(0xFF451A03), outerR * 0.42f, knobPos, style = Stroke(3f))
        }
    }
}

@Composable
fun ActionButtonsCluster(
    activeTarget: InteractTarget?,
    activeTool: ToolKind,
    scale: Float = RpgConfig.DEFAULT_BUTTONS_SCALE,
    onInteract: () -> Unit,
    onUseTool: () -> Unit,
    onCycleTool: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = scale.coerceIn(RpgConfig.MIN_BUTTONS_SCALE, RpgConfig.MAX_BUTTONS_SCALE)
    val fabSize = (48f * s).dp
    val toolSize = (58f * s).dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy((8f * s).dp)
    ) {
        // Dynamic contextual Interact pill button appears cleanly when in interaction zone
        if (activeTarget != null) {
            Surface(
                color = PixelSun,
                border = BorderStroke(2.dp, Color(0xFF451A03)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .clickable(onClick = onInteract)
                    .testTag("rpg_interact_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = (12f * s).dp, vertical = (9f * s).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.TouchApp,
                        contentDescription = activeTarget.labelEn,
                        tint = Color(0xFF451A03),
                        modifier = Modifier.size((20f * s).dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = activeTarget.labelEn,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (13f * s).sp
                        ),
                        color = Color(0xFF451A03),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Vertical stack of action buttons (Bag, Map, Tool) for ergonomic portrait thumb reach
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((8f * s).dp)
        ) {
            SmallActionFab(
                label = "Bag",
                sizeDp = fabSize,
                fontScale = s,
                onClick = onOpenInventory,
                testTag = "rpg_inventory_button"
            ) {
                Icon(Icons.Default.Inventory2, contentDescription = "Inventory", tint = Color.White, modifier = Modifier.size(fabSize * 0.44f))
            }
            SmallActionFab(
                label = "Map",
                sizeDp = fabSize,
                fontScale = s,
                onClick = onOpenMap,
                testTag = "rpg_map_button"
            ) {
                Icon(Icons.Default.Map, contentDescription = "World Map", tint = Color.White, modifier = Modifier.size(fabSize * 0.44f))
            }
            // Tool button (tap = use, pill = cycle tool)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = Color(0xFF0F766E).copy(alpha = 0.92f),
                    border = BorderStroke(2.dp, Color.White),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(toolSize)
                        .clickable(onClick = onUseTool)
                        .testTag("rpg_tool_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Build, contentDescription = "Use Tool", tint = Color.White, modifier = Modifier.size(toolSize * 0.42f))
                    }
                }
                Spacer(Modifier.height(3.dp))
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .clickable(onClick = onCycleTool)
                        .testTag("rpg_cycle_tool_button")
                ) {
                    Text(
                        text = "${activeTool.labelEn} ↻",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = (10f * s).sp),
                        color = PixelSun,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallActionFab(
    label: String,
    sizeDp: androidx.compose.ui.unit.Dp,
    fontScale: Float,
    onClick: () -> Unit,
    testTag: String,
    icon: @Composable () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = Color.Black.copy(alpha = 0.62f),
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.88f)),
            shape = CircleShape,
            modifier = Modifier
                .size(sizeDp)
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) { icon() }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = (10f * fontScale).sp, fontWeight = FontWeight.SemiBold),
            color = Color.White
        )
    }
}

@Composable
fun RpgMiniMap(
    world: RpgWorldSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF14532D).copy(alpha = 0.88f),
        border = BorderStroke(2.dp, Color(0xFF451A03)),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
            .size(width = 96.dp, height = 68.dp)
            .clickable(onClick = onClick)
            .testTag("rpg_minimap")
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val sx = size.width / RpgWorldData.WORLD_W
            val sy = size.height / RpgWorldData.WORLD_H
            // River strip
            drawRect(Color(0xFF28B5B5), Offset(21 * sx, 0f), Size(2 * sx, size.height))
            // Roads
            drawRect(Color(0xFFD6CEB8), Offset(3 * sx, 12 * sy), Size(35 * sx, 2 * sy))
            // Soil fields
            drawRect(Color(0xFF7A4B2A), Offset(10 * sx, 14 * sy), Size(8 * sx, 8 * sy))
            // Buildings
            RpgWorldData.buildings.forEach { b ->
                drawRect(Color(b.roofColor), Offset(b.tx * sx, b.ty * sy), Size(b.w * sx, b.h * sy))
            }
            // NPC dots
            world.npcs.filter { it.scene == SceneId.WORLD }.forEach { n ->
                drawCircle(Color(0xFF38BDF8), 2.5f, Offset(n.x * sx, n.y * sy))
            }
            // Player blinking dot
            drawCircle(Color(0xFFFEF08A), 4f, Offset(world.playerX * sx, world.playerY * sy))
            drawCircle(Color(0xFFDC2626), 2f, Offset(world.playerX * sx, world.playerY * sy))
        }
    }
}

@Composable
fun RpgHudBadge(text: String, bg: Color, textColor: Color) {
    Surface(
        color = bg,
        border = BorderStroke(1.5.dp, Color(0xFF451A03)),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = PixelFontFamily,
                fontSize = 10.sp,
                color = textColor
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
