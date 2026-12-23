package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmCream
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.PixelSun
import com.example.ui.theme.TextPrimary

/**
 * Interactive drag-and-resize overlay for customizing Virtual Joystick
 * and Action Buttons positions and sizes directly over the game screen.
 */
@Composable
fun RpgControlsEditorOverlay(
    initialConfig: ControlLayoutConfig,
    onSave: (ControlLayoutConfig) -> Unit,
    onCancel: () -> Unit
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
    ) {
        // Top compact editor panel with sliders + Reset / Save
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp, start = 14.dp, end = 14.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.OpenWith, contentDescription = null, tint = FarmBorder, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Customize Controls",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = FarmBorder
                    )
                }
                Text(
                    text = "Drag the Joystick or Buttons below to move them. Use sliders to resize.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Joystick Size: ${draft.joystickSizeDp.toInt()} dp",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = FarmBorder
                )
                Slider(
                    value = draft.joystickSizeDp,
                    onValueChange = { draft = draft.copy(joystickSizeDp = it).clamped() },
                    valueRange = RpgConfig.MIN_JOYSTICK_SIZE_DP..RpgConfig.MAX_JOYSTICK_SIZE_DP
                )

                Text(
                    text = "Buttons Size: ${String.format("%.2f", draft.buttonsScale)}x",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = FarmBorder
                )
                Slider(
                    value = draft.buttonsScale,
                    onValueChange = { draft = draft.copy(buttonsScale = it).clamped() },
                    valueRange = RpgConfig.MIN_BUTTONS_SCALE..RpgConfig.MAX_BUTTONS_SCALE
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { draft = ControlLayoutConfig() },
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onSave(draft.clamped()) },
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("controls_editor_save_button")
                    ) {
                        Text("Save", color = Color.White)
                    }
                }
            }
        }

        // Draggable Virtual Joystick Preview
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = draft.joystickOffsetX.dp, bottom = draft.joystickOffsetY.dp)
                .size(draft.joystickSizeDp.dp)
                .border(2.dp, PixelSun, CircleShape)
                .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val dxDp = with(density) { dragAmount.x.toDp().value }
                        val dyDp = with(density) { dragAmount.y.toDp().value }
                        draft = draft.copy(
                            joystickOffsetX = draft.joystickOffsetX + dxDp,
                            joystickOffsetY = draft.joystickOffsetY - dyDp
                        ).clamped()
                    }
                }
                .testTag("controls_editor_joystick"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size((draft.joystickSizeDp * 0.42f).dp)
                    .background(PixelSun.copy(alpha = 0.85f), CircleShape)
                    .border(2.dp, Color(0xFF451A03), CircleShape)
            )
            Text(
                text = "DRAG",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = Color(0xFF451A03)
            )
        }

        // Draggable Action Buttons Cluster Preview (Vertical Stack)
        val scale = draft.buttonsScale
        val fabDp = (48f * scale).dp
        val toolDp = (58f * scale).dp
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = draft.buttonsOffsetX.dp, bottom = draft.buttonsOffsetY.dp)
                .border(2.dp, PixelSun, RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .padding(8.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val dxDp = with(density) { dragAmount.x.toDp().value }
                        val dyDp = with(density) { dragAmount.y.toDp().value }
                        draft = draft.copy(
                            buttonsOffsetX = draft.buttonsOffsetX - dxDp,
                            buttonsOffsetY = draft.buttonsOffsetY - dyDp
                        ).clamped()
                    }
                }
                .testTag("controls_editor_buttons"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((6f * scale).dp)
        ) {
            Surface(
                color = PixelSun,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, Color(0xFF451A03))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = Color(0xFF451A03), modifier = Modifier.size(14.dp))
                    Text("Action", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color(0xFF451A03))
                }
            }
            PreviewCircle(Icons.Default.Inventory2, "Bag", fabDp, Color.Black.copy(alpha = 0.65f))
            PreviewCircle(Icons.Default.Map, "Map", fabDp, Color.Black.copy(alpha = 0.65f))
            PreviewCircle(Icons.Default.Build, "Tool", toolDp, Color(0xFF0F766E))
        }
    }
}

@Composable
private fun PreviewCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    sizeDp: androidx.compose.ui.unit.Dp,
    bg: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = bg,
            border = BorderStroke(1.5.dp, Color.White),
            shape = CircleShape,
            modifier = Modifier.size(sizeDp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(sizeDp * 0.44f))
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White)
    }
}
