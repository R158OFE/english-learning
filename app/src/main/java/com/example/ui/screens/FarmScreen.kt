package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.farm.FarmAnimal
import com.example.data.farm.FarmCatalog
import com.example.data.farm.FarmPlot
import com.example.data.farm.HarvestVocabToast
import com.example.ui.components.InteractiveTappableText
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmCream
import com.example.ui.theme.FarmEarth
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.FarmGrassLight
import com.example.ui.theme.FarmGrassMid
import com.example.ui.theme.FarmMeadow
import com.example.ui.theme.FarmSkyBottom
import com.example.ui.theme.FarmSkyTop
import com.example.ui.theme.FarmSoil
import com.example.ui.theme.FarmWood
import com.example.ui.theme.FarmWoodLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.PixelSun
import com.example.ui.theme.PixelSunBorder
import com.example.ui.theme.PixelSunText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FarmUiState
import com.example.ui.viewmodel.FarmViewModel

@Composable
fun FarmScreen(
    viewModel: FarmViewModel,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onQuickSaveToast: (HarvestVocabToast) -> Unit,
    onExit: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedNpc by viewModel.selectedNpc.collectAsStateWithLifecycle()
    val npcHistories by viewModel.npcHistories.collectAsStateWithLifecycle()
    val isNpcSending by viewModel.isNpcSending.collectAsStateWithLifecycle()
    val npcError by viewModel.npcError.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) } // 0 Farm, 1 Bag, 2 Craft, 3 Shop, 4 NPCs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(FarmSkyTop, FarmSkyBottom, FarmMeadow))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pixel Farm HUD Header
            Surface(
                color = FarmCream,
                border = BorderStroke(2.dp, FarmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onExit, modifier = Modifier.testTag("farm_exit_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Thoát nông trại", tint = FarmBorder)
                    }
                    Surface(
                        color = PixelSun,
                        border = BorderStroke(1.5.dp, FarmBorder),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "${state.coins} XU",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = FarmBorder,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "SUNNY FARM",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PixelFontFamily,
                            color = FarmGrass,
                            fontSize = 12.sp
                        )
                    )
                    Surface(
                        color = FarmGrassLight,
                        border = BorderStroke(1.5.dp, FarmBorder),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = "Lv.${state.level}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PixelFontFamily,
                                color = FarmBorder,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Sub-tab Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (subTab) {
                    0 -> FarmPlayTab(state, viewModel)
                    1 -> FarmBagTab(state, viewModel)
                    2 -> FarmCraftTab(state, viewModel)
                    3 -> FarmShopTab(state, viewModel)
                    4 -> FarmNpcTab(
                        selectedNpcId = selectedNpc.id,
                        histories = npcHistories,
                        isSending = isNpcSending,
                        error = npcError,
                        activeWord = activeWord,
                        onSelectNpc = { viewModel.selectedNpc.value = it },
                        onSend = { msg -> viewModel.sendNpcMessage(selectedNpc, msg) },
                        onWordTap = onWordTap
                    )
                }

                // Non-blocking auto-dismissing Vocab Harvest Toast (3.5s) from PDF spec!
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activeToast != null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    state.activeToast?.let { toast ->
                        Surface(
                            color = PixelSun,
                            border = BorderStroke(2.dp, FarmBorder),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 520.dp)
                                .clickable {
                                    if (!toast.saved) {
                                        onQuickSaveToast(toast)
                                        viewModel.markToastSaved()
                                    }
                                }
                                .testTag("farm_vocab_toast")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "\"${toast.word}\" (${toast.partOfSpeech}) = ${toast.meaningVi}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = PixelSunText
                                        )
                                    )
                                    Text(
                                        text = "${toast.detail} · ${if (toast.saved) "Đã lưu vào kho từ!" else "Chạm để lưu từ (không dừng game)"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FarmBorder
                                    )
                                }
                                Icon(
                                    imageVector = if (toast.saved) Icons.Default.Check else Icons.Default.BookmarkAdd,
                                    contentDescription = "Lưu từ vựng",
                                    tint = if (toast.saved) FarmGrass else FarmBorder
                                )
                            }
                        }
                    }
                }

                // Inline status notice
                state.statusNotice?.let { notice ->
                    if (state.activeToast == null) {
                        Surface(
                            color = FarmCream,
                            border = BorderStroke(2.dp, FarmBorder),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        ) {
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.labelMedium,
                                color = FarmBorder,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Pixel Farm Bottom Bar
            Surface(
                color = FarmWoodLight,
                border = BorderStroke(2.dp, FarmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FarmNavBtn("Farm", Icons.Default.Yard, subTab == 0) { subTab = 0 }
                    FarmNavBtn("Bag", Icons.Default.Inventory2, subTab == 1) { subTab = 1 }
                    FarmNavBtn("Craft", Icons.Default.LocalDining, subTab == 2) { subTab = 2 }
                    FarmNavBtn("Shop", Icons.Default.Storefront, subTab == 3) { subTab = 3 }
                    FarmNavBtn("NPCs", Icons.Default.People, subTab == 4) { subTab = 4 }
                }
            }
        }
    }
}

@Composable
private fun FarmNavBtn(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) FarmGrass else Color.Transparent,
        border = if (selected) BorderStroke(1.5.dp, FarmBorder) else null,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag("farm_tab_${label.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) SurfaceWhite else FarmBorder, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PixelFontFamily,
                    fontSize = 9.sp,
                    color = if (selected) SurfaceWhite else FarmBorder
                )
            )
        }
    }
}

@Composable
private fun FarmPlayTab(state: FarmUiState, viewModel: FarmViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Seed selector strip
            Text(
                text = "CHỌN HẠT GIỐNG:",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = PixelFontFamily, color = FarmBorder)
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FarmCatalog.crops.forEach { crop ->
                    val selected = state.selectedCropId == crop.id
                    Surface(
                        color = if (selected) PixelSun else FarmCream,
                        border = BorderStroke(2.dp, if (selected) FarmGrass else FarmBorder),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.clickable { viewModel.selectSeed(crop.id) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = crop.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FarmBorder
                            )
                            Text(
                                text = "${crop.seedCost} xu · ${crop.growSeconds}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = FarmGrass
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "RUỘNG CÂY & VƯỜN QUẢ (Chạm ô đất để trồng / thu hoạch):",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = PixelFontFamily, color = FarmBorder)
            )
            Spacer(Modifier.height(6.dp))
            // 2 rows of 4 pixel plots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.plots.chunked(4).forEach { rowPlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPlots.forEach { plot ->
                            PixelPlotTile(
                                plot = plot,
                                nowMs = state.nowMs,
                                onClick = { viewModel.onTapPlot(plot.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHUỒNG VẬT NUÔI:",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = PixelFontFamily, color = FarmBorder)
                )
                Text(
                    text = "Thức ăn: ${state.inventory["feed"] ?: 0}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = FarmEarth)
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.animals.forEach { animal ->
                    PixelAnimalTile(
                        animal = animal,
                        nowMs = state.nowMs,
                        onClick = { viewModel.onTapAnimal(animal.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PixelPlotTile(
    plot: FarmPlot,
    nowMs: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val crop = FarmCatalog.cropById(plot.cropId)
    val elapsed = if (plot.plantedAt > 0) (nowMs - plot.plantedAt) / 1000L else 0L
    val ready = crop != null && elapsed >= crop.growSeconds
    val remain = if (crop != null) (crop.growSeconds - elapsed).coerceAtLeast(0) else 0

    Surface(
        color = when {
            !plot.unlocked -> FarmMeadow.copy(alpha = 0.7f)
            ready -> PixelSun
            else -> FarmEarth
        },
        border = BorderStroke(2.dp, FarmBorder),
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick)
            .testTag("farm_plot_${plot.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!plot.unlocked) {
                Text("+MỞ", style = MaterialTheme.typography.labelMedium.copy(fontFamily = PixelFontFamily, color = FarmGrass, fontSize = 10.sp))
                Text("80 xu", style = MaterialTheme.typography.labelSmall, color = FarmBorder)
            } else if (crop == null) {
                Text("Đất trống", style = MaterialTheme.typography.labelSmall, color = FarmWoodLight, textAlign = TextAlign.Center)
                Text("Trồng", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PixelSun)
            } else {
                PixelCropSprite(cropId = crop.id, isReady = ready, modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (ready) "THU!" else "${remain}s",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PixelFontFamily,
                        fontSize = 9.sp,
                        color = if (ready) FarmGrass else PixelSun
                    )
                )
            }
        }
    }
}

@Composable
private fun PixelCropSprite(cropId: String, isReady: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = size.width / 8f
        if (!isReady) {
            drawRect(color = FarmGrassMid, topLeft = Offset(3 * u, 4 * u), size = Size(2 * u, 3 * u))
            drawRect(color = FarmGrassLight, topLeft = Offset(2 * u, 3 * u), size = Size(2 * u, u))
            drawRect(color = FarmGrassLight, topLeft = Offset(4 * u, 2 * u), size = Size(2 * u, u))
        } else {
            val main = when (cropId) {
                "wheat" -> Color(0xFFFACC15)
                "corn" -> Color(0xFFEAB308)
                "pumpkin" -> Color(0xFFEA580C)
                "chili" -> Color(0xFFDC2626)
                else -> Color(0xFFEF4444)
            }
            val leaf = FarmGrass
            drawRect(color = leaf, topLeft = Offset(3 * u, 5 * u), size = Size(2 * u, 2.5f * u))
            drawRect(color = main, topLeft = Offset(2 * u, 2 * u), size = Size(4 * u, 3.5f * u))
            drawRect(color = Color.White.copy(alpha = 0.45f), topLeft = Offset(2.5f * u, 2.5f * u), size = Size(u, u))
        }
    }
}

@Composable
private fun PixelAnimalTile(animal: FarmAnimal, nowMs: Long, onClick: () -> Unit) {
    val def = FarmCatalog.animalById(animal.id) ?: return
    val elapsed = if (animal.fedAt > 0) (nowMs - animal.fedAt) / 1000L else 0L
    val ready = animal.unlocked && animal.fedAt > 0 && elapsed >= def.readySeconds
    val needsFeed = animal.unlocked && animal.fedAt == 0L

    Surface(
        color = when {
            !animal.unlocked -> FarmMeadow
            ready -> PixelSun
            needsFeed -> FarmCream
            else -> FarmGrassLight.copy(alpha = 0.7f)
        },
        border = BorderStroke(2.dp, FarmBorder),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .width(96.dp)
            .height(98.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PixelAnimalSprite(animal.id, Modifier.size(36.dp))
            Spacer(Modifier.height(4.dp))
            Text(def.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = FarmBorder)
            val statusText = when {
                !animal.unlocked -> "${def.unlockCost} xu"
                ready -> "THU!"
                needsFeed -> "Cho ăn"
                else -> "${(def.readySeconds - elapsed).coerceAtLeast(0)}s"
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = if (ready) PixelFontFamily else MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 9.sp,
                    color = if (ready) FarmGrass else FarmEarth
                )
            )
        }
    }
}

@Composable
private fun PixelAnimalSprite(id: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = size.width / 8f
        val body = when (id) {
            "hen" -> Color(0xFFFFFFFF)
            "duck" -> Color(0xFFFDE047)
            "pig" -> Color(0xFFF9A8D4)
            "buffalo" -> Color(0xFF475569)
            else -> Color(0xFFF1F5F9)
        }
        drawRect(color = FarmBorder, topLeft = Offset(u, 2 * u), size = Size(6 * u, 4 * u))
        drawRect(color = body, topLeft = Offset(1.5f * u, 2.5f * u), size = Size(5 * u, 3 * u))
        drawRect(color = FarmBorder, topLeft = Offset(2.5f * u, 3.2f * u), size = Size(0.8f * u, 0.8f * u))
        drawRect(color = FarmBorder, topLeft = Offset(4.7f * u, 3.2f * u), size = Size(0.8f * u, 0.8f * u))
        if (id == "hen" || id == "duck") {
            drawRect(color = Color(0xFFEA580C), topLeft = Offset(3.5f * u, 4.2f * u), size = Size(u, 0.8f * u))
        }
        drawRect(color = FarmSoil, topLeft = Offset(2 * u, 6 * u), size = Size(u, u))
        drawRect(color = FarmSoil, topLeft = Offset(5 * u, 6 * u), size = Size(u, u))
    }
}

@Composable
private fun FarmBagTab(state: FarmUiState, viewModel: FarmViewModel) {
    val items = state.inventory.filter { it.value > 0 }.toList()
    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "TÚI ĐỒ NÔNG TRẠI",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = PixelFontFamily, color = FarmBorder)
            )
        }
        if (items.isEmpty()) {
            item { Text("Túi đồ trống. Hãy thu hoạch cây hoặc vật nuôi!", color = FarmBorder) }
        } else {
            items(items) { (id, qty) ->
                Surface(
                    color = FarmCream,
                    border = BorderStroke(2.dp, FarmBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = FarmCatalog.itemLabelsVi[id] ?: id,
                                style = MaterialTheme.typography.titleSmall,
                                color = FarmBorder
                            )
                            Text("Số lượng: x$qty", style = MaterialTheme.typography.bodySmall, color = FarmGrass)
                        }
                        if (id != "feed") {
                            Button(
                                onClick = { viewModel.sellItem(id, 20) },
                                colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("Bán (+20 xu)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmCraftTab(state: FarmUiState, viewModel: FarmViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "TIỆM BÁNH & CHẾ BIẾN",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = PixelFontFamily, color = FarmBorder)
            )
        }
        items(FarmCatalog.recipes) { recipe ->
            val canCraft = recipe.ingredients.all { (k, need) -> (state.inventory[k] ?: 0) >= need }
            val ingText = recipe.ingredients.entries.joinToString(" + ") { (k, need) ->
                "${FarmCatalog.itemLabelsVi[k] ?: k} (${state.inventory[k] ?: 0}/$need)"
            }
            Surface(
                color = FarmCream,
                border = BorderStroke(2.dp, FarmBorder),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(recipe.label, style = MaterialTheme.typography.titleMedium, color = FarmBorder)
                        Text("Cần: $ingText", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Giá trị: +${recipe.sellValue} xu", style = MaterialTheme.typography.labelMedium, color = FarmGrass)
                    }
                    Button(
                        onClick = { viewModel.craftRecipe(recipe.id) },
                        enabled = canCraft,
                        colors = ButtonDefaults.buttonColors(containerColor = FarmEarth),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("Nấu")
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmShopTab(state: FarmUiState, viewModel: FarmViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "CỬA HÀNG NÔNG TRẠI",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = PixelFontFamily, color = FarmBorder)
            )
        }
        item {
            Surface(
                color = FarmCream,
                border = BorderStroke(2.dp, FarmBorder),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gói 3 bao thức ăn chăn nuôi", style = MaterialTheme.typography.titleSmall, color = FarmBorder)
                        Text("Hiện có: ${state.inventory["feed"] ?: 0} bao", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { viewModel.buyFeed(3, 25) },
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("25 xu")
                    }
                }
            }
        }
        item {
            Text(
                text = "Mẹo: Chạm vào ô đất khóa (80 xu) hoặc chuồng vật nuôi ở tab Farm để mở rộng trang trại!",
                style = MaterialTheme.typography.bodySmall,
                color = FarmBorder
            )
        }
    }
}

@Composable
private fun FarmNpcTab(
    selectedNpcId: String,
    histories: Map<String, List<com.example.ui.viewmodel.ChatTurn>>,
    isSending: Boolean,
    error: String?,
    activeWord: String?,
    onSelectNpc: (com.example.data.farm.NpcDef) -> Unit,
    onSend: (String) -> Unit,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit
) {
    val activeNpc = FarmCatalog.npcs.firstOrNull { it.id == selectedNpcId } ?: FarmCatalog.npcs.first()
    val messages = histories[activeNpc.id].orEmpty()
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // NPC Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FarmCatalog.npcs.forEach { npc ->
                val chosen = npc.id == activeNpc.id
                Surface(
                    color = if (chosen) PixelSun else FarmCream,
                    border = BorderStroke(2.dp, if (chosen) FarmGrass else FarmBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable { onSelectNpc(npc) }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(npc.name, style = MaterialTheme.typography.labelLarge, color = FarmBorder)
                        Text(npc.role, style = MaterialTheme.typography.labelSmall, color = FarmGrass)
                    }
                }
            }
        }

        Text(
            text = "Chạm vào bất kỳ từ nào trong lời thoại NPC để tra nghĩa & lưu vào kho từ chung!",
            style = MaterialTheme.typography.labelSmall,
            color = FarmBorder,
            modifier = Modifier.padding(horizontal = 14.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) FarmGrass else FarmCream,
                        border = BorderStroke(2.dp, FarmBorder),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            if (msg.isUser) {
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = SurfaceWhite)
                            } else {
                                Text(activeNpc.name, style = MaterialTheme.typography.labelSmall, color = FarmEarth)
                                InteractiveTappableText(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    activeWord = activeWord,
                                    onWordTap = { w, ctx -> onWordTap(w, ctx, "Farm NPC · ${activeNpc.name}") }
                                )
                            }
                        }
                    }
                }
            }
            if (isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = FarmGrass)
                        Spacer(Modifier.width(8.dp))
                        Text("${activeNpc.name} đang viết...", style = MaterialTheme.typography.bodySmall, color = FarmBorder)
                    }
                }
            }
            if (error != null) {
                item { Text(error, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
            }
        }

        Surface(
            color = FarmCream,
            border = BorderStroke(2.dp, FarmBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Trò chuyện tiếng Anh...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            val txt = draft
                            draft = ""
                            onSend(txt)
                        }
                    },
                    enabled = !isSending
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gửi cho NPC", tint = FarmGrass)
                }
            }
        }
    }
}
