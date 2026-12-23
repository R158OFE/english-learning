package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InteractiveTappableText
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmCream
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.PixelSun
import com.example.ui.theme.PixelSunBorder
import com.example.ui.theme.PixelSunText
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

// Real AI translation is passed via onTranslateText callbacks.

@Composable
fun RpgVocabRewardCard(
    entry: RpgVocabEntry,
    saved: Boolean,
    isReview: Boolean,
    onSpeak: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = FarmCream,
        border = BorderStroke(2.dp, PixelSunBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .widthIn(max = 360.dp)
            .testTag("rpg_vocab_reward_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = PixelSun, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = if (isReview) "REVIEW (SRS)" else entry.topic,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = PixelSunText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(color = TealSoft, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = "${entry.level} · ${entry.partOfSpeech}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TealPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = FarmBorder, modifier = Modifier.size(16.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.word,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    color = FarmBorder
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = entry.phonetic,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = TextSecondary
                )
                IconButton(onClick = { onSpeak(entry.word) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Pronounce", tint = SkySecondary, modifier = Modifier.size(18.dp))
                }
            }
            Text(text = entry.meaningVi, style = MaterialTheme.typography.titleSmall, color = TealPrimary)
            Text(text = entry.definitionEn, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
            Text(text = "\"${entry.exampleEn}\"", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = TextPrimary, maxLines = 2)
            if (entry.exampleVi.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(text = entry.exampleVi, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 2)
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onSave,
                enabled = !saved,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 12.dp),
                modifier = Modifier.fillMaxWidth().height(36.dp)
            ) {
                Icon(if (saved) Icons.Default.Check else Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (saved) "Saved to Vocab Bank" else "Save to Vocab Bank", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun RpgWorldMapOverlay(
    world: RpgWorldSnapshot,
    onClose: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(320.dp)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WORLD MAP (Pinch to zoom / drag)",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = PixelFontFamily, fontSize = 11.sp),
                        color = FarmBorder
                    )
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close Map", tint = FarmBorder)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF4F9438))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 3f)
                                offset += pan
                            }
                        }
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    ) {
                        val sx = size.width / RpgWorldData.WORLD_W
                        val sy = size.height / RpgWorldData.WORLD_H
                        // River & ponds
                        drawRect(Color(0xFF28B5B5), Offset(21 * sx, 0f), Size(2 * sx, size.height))
                        drawRect(Color(0xFF28B5B5), Offset(7 * sx, 14 * sy), Size(3 * sx, 3 * sy))
                        drawRect(Color(0xFF28B5B5), Offset(7 * sx, 19 * sy), Size(3 * sx, 3 * sy))
                        // Stone roads
                        drawRect(Color(0xFFD6CEB8), Offset(3 * sx, 12 * sy), Size(35 * sx, 2 * sy))
                        drawRect(Color(0xFFD6CEB8), Offset(21 * sx, 20 * sy), Size(18 * sx, 2 * sy))
                        // Crop fields
                        drawRect(Color(0xFF7A4B2A), Offset(3 * sx, 14 * sy), Size(3 * sx, 8 * sy))
                        drawRect(Color(0xFF7A4B2A), Offset(10 * sx, 14 * sy), Size(8 * sx, 8 * sy))
                        // Expansion zone highlight
                        drawRect(
                            if (world.expansionUnlocked) Color(0xFF86EFAC).copy(alpha = 0.5f) else Color(0xFFEF4444).copy(alpha = 0.3f),
                            Offset(35.5f * sx, 21 * sy), Size(9 * sx, 7 * sy)
                        )
                        // Buildings
                        RpgWorldData.buildings.forEach { b ->
                            drawRect(Color(b.roofColor), Offset(b.tx * sx, b.ty * sy), Size(b.w * sx, b.h * sy))
                        }
                        // NPCs
                        world.npcs.filter { it.scene == SceneId.WORLD }.forEach { n ->
                            drawCircle(Color(0xFF38BDF8), 5f, Offset(n.x * sx, n.y * sy))
                        }
                        // Player
                        drawCircle(Color(0xFFFEF08A), 7f, Offset(world.playerX * sx, world.playerY * sy))
                        drawCircle(Color(0xFFDC2626), 3.5f, Offset(world.playerX * sx, world.playerY * sy))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Yellow: You · Blue: NPC · Brown: Crops · Pink: Expansion (${if (world.expansionUnlocked) "Unlocked" else "${RpgWorldData.EXPANSION_COST} Coins"})",
                    style = MaterialTheme.typography.labelSmall,
                    color = FarmBorder
                )
            }
        }
    }
}

@Composable
fun RpgNpcDialogOverlay(
    npc: NpcDefinition,
    messages: List<NpcChatEntry>,
    isThinking: Boolean,
    error: String?,
    relationship: Int,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onTranslateText: suspend (String) -> String,
    onSend: (String) -> Unit,
    onClose: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(340.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${npc.name} · ${npc.profession} (Relationship: $relationship ❤)",
                            style = MaterialTheme.typography.titleSmall,
                            color = FarmBorder
                        )
                        Text(
                            text = "Topic: ${npc.topic} · Tap words to lookup",
                            style = MaterialTheme.typography.labelSmall,
                            color = FarmGrass
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = FarmBorder)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(messages) { _, m ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (m.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (m.isUser) FarmGrass else SurfaceWhite,
                                border = BorderStroke(1.dp, if (m.isUser) FarmGrass else BorderSlate),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.widthIn(max = 320.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    if (!m.correctedEcho.isNullOrBlank()) {
                                        Text(
                                            text = "Natural correction: \"${m.correctedEcho}\"",
                                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                            color = TealPrimary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    if (m.isUser) {
                                        Text(m.text, style = MaterialTheme.typography.bodySmall, color = SurfaceWhite)
                                    } else {
                                        var showVi by remember(m.text) { mutableStateOf(false) }
                                        var viText by remember(m.text) { mutableStateOf<String?>(null) }
                                        var loadingVi by remember(m.text) { mutableStateOf(false) }

                                        InteractiveTappableText(
                                            text = if (showVi && viText != null) viText!! else m.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            onWordTap = { w, ctx -> onWordTap(w, ctx, "RPG NPC · ${npc.name}") }
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (showVi) "Vietnamese" else "English",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = TextSecondary
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    if (showVi) {
                                                        showVi = false
                                                    } else if (viText != null) {
                                                        showVi = true
                                                    } else if (!loadingVi) {
                                                        loadingVi = true
                                                        scope.launch {
                                                            viText = onTranslateText(m.text)
                                                            showVi = true
                                                            loadingVi = false
                                                        }
                                                    }
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                if (loadingVi) {
                                                    CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                                } else {
                                                    Text(
                                                        text = if (showVi) "Show English" else "Translate",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (isThinking) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = FarmGrass)
                                Spacer(Modifier.width(8.dp))
                                Text("${npc.name} is thinking...", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (error != null) {
                        item { Text(error, color = ErrorRed, style = MaterialTheme.typography.labelSmall) }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Chat in English...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                val t = draft
                                draft = ""
                                onSend(t)
                            }
                        },
                        enabled = !isThinking,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = FarmGrass)
                    }
                }
            }
        }
    }
}

@Composable
fun RpgInventoryOverlay(
    world: RpgWorldSnapshot,
    onSelectSeed: (String) -> Unit,
    onSellItem: (String, Int) -> Unit,
    onClose: () -> Unit
) {
    val labelMap = mapOf(
        "wheat" to "Wheat", "carrot" to "Carrot", "tomato" to "Tomato",
        "eggplant" to "Eggplant", "cabbage" to "Cabbage", "egg" to "Egg",
        "pork" to "Pork", "wool" to "Wool", "feed" to "Feed"
    )
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.85f).height(300.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("INVENTORY & SEEDS (${world.coins} Coins)", style = MaterialTheme.typography.titleSmall, color = FarmBorder)
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(CropKind.entries) { c ->
                        val qty = world.inventory["seed_${c.id}"] ?: 0
                        val selected = world.selectedSeed == c.id
                        Row(
                            modifier = Modifier.fillMaxWidth().background(if (selected) PixelSun else SurfaceWhite, RoundedCornerShape(6.dp)).padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${c.labelEn} Seeds: x$qty", style = MaterialTheme.typography.bodySmall, color = FarmBorder)
                            OutlinedButton(onClick = { onSelectSeed(c.id); onClose() }) {
                                Text(if (selected) "Selected" else "Select")
                            }
                        }
                    }
                    items(world.inventory.filter { !it.key.startsWith("seed_") && it.value > 0 }.toList()) { (k, v) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().background(SurfaceWhite, RoundedCornerShape(6.dp)).padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${labelMap[k] ?: k}: x$v", style = MaterialTheme.typography.bodySmall, color = FarmBorder)
                            if (k != "feed") {
                                Button(onClick = { onSellItem(k, 32) }, colors = ButtonDefaults.buttonColors(containerColor = FarmGrass)) {
                                    Text("Sell (+32 Coins)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RpgShopOverlay(
    world: RpgWorldSnapshot,
    onBuySeed: (CropKind) -> Unit,
    onBuyFeed: () -> Unit,
    onUpgradeTool: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.85f).height(310.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("OLIVER'S SHOP (${world.coins} Coins)", style = MaterialTheme.typography.titleSmall, color = FarmBorder)
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    item {
                        Row(Modifier.fillMaxWidth().background(PixelSun, RoundedCornerShape(6.dp)).padding(8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text("Upgrade Tool (Lv.${world.toolLevel} → ${world.toolLevel + 1})", style = MaterialTheme.typography.bodySmall, color = FarmBorder)
                            Button(onClick = onUpgradeTool, colors = ButtonDefaults.buttonColors(containerColor = FarmGrass)) {
                                Text("${world.toolLevel * 120} Coins")
                            }
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth().background(SurfaceWhite, RoundedCornerShape(6.dp)).padding(8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text("4x Animal Feed Packs", style = MaterialTheme.typography.bodySmall, color = FarmBorder)
                            Button(onClick = onBuyFeed, colors = ButtonDefaults.buttonColors(containerColor = FarmGrass)) {
                                Text("24 Coins")
                            }
                        }
                    }
                    items(CropKind.entries) { c ->
                        Row(Modifier.fillMaxWidth().background(SurfaceWhite, RoundedCornerShape(6.dp)).padding(8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text("3x ${c.labelEn} Seeds (${c.growSeconds}s)", style = MaterialTheme.typography.bodySmall, color = FarmBorder)
                            Button(onClick = { onBuySeed(c) }, colors = ButtonDefaults.buttonColors(containerColor = FarmGrass)) {
                                Text("${c.seedCost * 3} Coins")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RpgCookOverlay(
    world: RpgWorldSnapshot,
    onCook: (String, Map<String, Int>, Int) -> Unit,
    onClose: () -> Unit
) {
    val recipes = listOf(
        Triple("Warm Bread", mapOf("wheat" to 2), 68),
        Triple("Tomato Soup", mapOf("tomato" to 1, "carrot" to 1), 95),
        Triple("Farm Salad", mapOf("cabbage" to 1, "egg" to 1), 88)
    )
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.8f).height(260.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("MIA'S KITCHEN", style = MaterialTheme.typography.titleSmall, color = FarmBorder)
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }
                recipes.forEach { (name, ing, price) ->
                    val ok = ing.all { (k, need) -> (world.inventory[k] ?: 0) >= need }
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(SurfaceWhite, RoundedCornerShape(6.dp)).padding(8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Column {
                            Text(name, style = MaterialTheme.typography.bodyMedium, color = FarmBorder)
                            Text("Ingredients: ${ing.entries.joinToString { "${it.key} x${it.value}" }}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Button(onClick = { onCook(name, ing, price) }, enabled = ok, colors = ButtonDefaults.buttonColors(containerColor = FarmGrass)) {
                            Text("Cook (+$price Coins)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RpgSettingsOverlay(
    sensitivity: Float,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    bgmEnabled: Boolean,
    bgmVolume: Float,
    onChangeSensitivity: (Float) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptic: () -> Unit,
    onToggleBgm: () -> Unit,
    onChangeBgmVolume: (Float) -> Unit,
    onOpenControlsEditor: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.58f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 380.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(
                        "Settings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = FarmBorder
                    )
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = FarmBorder)
                    }
                }

                HorizontalDivider(color = FarmBorder.copy(alpha = 0.2f))

                // Instrumental Lofi Music Controls
                Row(
                    Modifier.fillMaxWidth(),
                    Arrangement.SpaceBetween,
                    Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                        Text("Lofi Background Music", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                    }
                    Switch(checked = bgmEnabled, onCheckedChange = { onToggleBgm() })
                }
                Column {
                    Text(
                        "Music Volume: ${(bgmVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = bgmVolume,
                        onValueChange = onChangeBgmVolume,
                        enabled = bgmEnabled,
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("settings_bgm_volume_slider")
                    )
                }

                HorizontalDivider(color = FarmBorder.copy(alpha = 0.2f))

                // Sound FX & Haptics
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Gentle Tap Sound", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Switch(checked = soundEnabled, onCheckedChange = { onToggleSound() })
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Gentle Haptic Feedback", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Switch(checked = hapticEnabled, onCheckedChange = { onToggleHaptic() })
                }

                HorizontalDivider(color = FarmBorder.copy(alpha = 0.2f))

                // Joystick Sensitivity
                Column {
                    Text(
                        "Joystick Sensitivity: ${String.format("%.1f", sensitivity)}x",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Slider(
                        value = sensitivity,
                        onValueChange = onChangeSensitivity,
                        valueRange = 0.6f..1.5f
                    )
                }

                // Edit Controls Position & Size Button
                Button(
                    onClick = onOpenControlsEditor,
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_edit_controls_button")
                ) {
                    Icon(Icons.Default.OpenWith, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Customize Controls (Position & Size)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RpgOliverDialogOverlay(
    npc: NpcDefinition,
    messages: List<NpcChatEntry>,
    isThinking: Boolean,
    error: String?,
    relationship: Int,
    world: RpgWorldSnapshot,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onTranslateText: suspend (String) -> String,
    onSend: (String) -> Unit,
    onBuySeed: (CropKind) -> Unit,
    onBuyFeed: () -> Unit,
    onUpgradeTool: () -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Chat, 1: Shop Menu
    var draft by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(390.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${npc.name} · ${npc.profession} (Relationship: $relationship ❤)",
                            style = MaterialTheme.typography.titleSmall,
                            color = FarmBorder
                        )
                        Text(
                            text = "Topic: ${npc.topic} · ${world.coins} Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = FarmGrass
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = FarmBorder)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Tabs: 0 = Chat, 1 = Shop Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopTabButton(title = "1. Chat Box", selected = selectedTab == 0) { selectedTab = 0 }
                    ShopTabButton(title = "2. Shop Menu", selected = selectedTab == 1) { selectedTab = 1 }
                }

                Spacer(Modifier.height(8.dp))

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(messages) { _, m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (m.isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (m.isUser) FarmGrass else SurfaceWhite,
                                    border = BorderStroke(1.dp, if (m.isUser) FarmGrass else BorderSlate),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.widthIn(max = 320.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        if (m.isUser) {
                                            Text(m.text, style = MaterialTheme.typography.bodySmall, color = SurfaceWhite)
                                        } else {
                                            var showVi by remember(m.text) { mutableStateOf(false) }
                                            var viText by remember(m.text) { mutableStateOf<String?>(null) }
                                            var loadingVi by remember(m.text) { mutableStateOf(false) }

                                            InteractiveTappableText(
                                                text = if (showVi && viText != null) viText!! else m.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                onWordTap = { w, ctx -> onWordTap(w, ctx, "RPG NPC · ${npc.name}") }
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (showVi) "Vietnamese" else "English",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    color = TextSecondary
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        if (showVi) {
                                                            showVi = false
                                                        } else if (viText != null) {
                                                            showVi = true
                                                        } else if (!loadingVi) {
                                                            loadingVi = true
                                                            scope.launch {
                                                                viText = onTranslateText(m.text)
                                                                showVi = true
                                                                loadingVi = false
                                                            }
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp)
                                                ) {
                                                    if (loadingVi) {
                                                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                                    } else {
                                                        Text(
                                                            text = if (showVi) "Show English" else "Translate",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (isThinking) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = FarmGrass)
                                    Spacer(Modifier.width(8.dp))
                                    Text("${npc.name} is thinking...", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (error != null) {
                            item { Text(error, color = ErrorRed, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Chat in English with Oliver...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    val t = draft
                                    draft = ""
                                    onSend(t)
                                }
                            },
                            enabled = !isThinking
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = FarmGrass)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(CropKind.entries) { c ->
                            ShopItemRow(
                                title = "3x ${c.labelEn} Seeds",
                                subtitle = "Growth time: ${c.growSeconds}s • High Profit",
                                priceText = "${c.seedCost * 3} Coins",
                                onBuy = { onBuySeed(c) }
                            )
                        }
                        item {
                            ShopItemRow(
                                title = "4x Animal Feed Packs",
                                subtitle = "For Hens, Ducks, Pigs & Sheep",
                                priceText = "24 Coins",
                                onBuy = onBuyFeed
                            )
                        }
                        item {
                            ShopItemRow(
                                title = "Upgrade Tool (Lv.${world.toolLevel} → ${world.toolLevel + 1})",
                                subtitle = "Faster farming speed & efficiency",
                                priceText = "${world.toolLevel * 120} Coins",
                                onBuy = onUpgradeTool
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) FarmGrass else SurfaceWhite,
        border = BorderStroke(1.5.dp, FarmBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .height(34.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else FarmBorder
            )
        }
    }
}

@Composable
private fun ShopItemRow(
    title: String,
    subtitle: String,
    priceText: String,
    onBuy: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, FarmBorder.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = FarmBorder)
                Spacer(Modifier.height(1.dp))
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(priceText, style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
    }
}
