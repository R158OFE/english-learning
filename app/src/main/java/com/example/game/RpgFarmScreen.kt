package com.example.game

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.LocalTapFeedback
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.PixelSun

@Composable
fun RpgFarmScreen(
    viewModel: RpgFarmViewModel,
    soundEnabled: Boolean = true,
    hapticEnabled: Boolean = true,
    bgmEnabled: Boolean = true,
    bgmVolume: Float = RpgConfig.DEFAULT_BGM_VOLUME,
    onToggleSound: () -> Unit = {},
    onToggleHaptic: () -> Unit = {},
    onToggleBgm: () -> Unit = {},
    onChangeBgmVolume: (Float) -> Unit = {},
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onSaveVocabReward: (RpgVocabEntry) -> Unit,
    onSpeak: (String) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val tileset = remember(context) { RpgTileset.load(context) }
    LaunchedEffect(context) {
        viewModel.attachContext(context)
    }
    val activity = context as? Activity
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tapFeedback = LocalTapFeedback.current

    // Portrait orientation for casual mobile play + keep screen awake while playing the open-world RPG
    DisposableEffect(activity, view) {
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        val window = activity?.window
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevBehavior = insetsController?.systemBarsBehavior
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            viewModel.persistAsync()
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
            if (prevBehavior != null) {
                insetsController.systemBarsBehavior = prevBehavior
            }
            activity?.requestedOrientation = prevOrientation
        }
    }

    // Persist farm progress immediately when the user switches apps or locks the screen
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.joyX = 0f
                viewModel.joyY = 0f
                viewModel.persistAsync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 60 FPS frame-locked game loop (equivalent of requestAnimationFrame)
    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                val dt = if (lastNs == 0L) 0.016f else (frameNs - lastNs) / 1_000_000_000f
                lastNs = frameNs
                viewModel.stepFrame(dt)
            }
        }
    }

    val world by viewModel.world.collectAsStateWithLifecycle()
    val activeNpc by viewModel.activeNpcDialog.collectAsStateWithLifecycle()
    val npcChats by viewModel.npcChats.collectAsStateWithLifecycle()
    val isNpcThinking by viewModel.isNpcThinking.collectAsStateWithLifecycle()
    val npcError by viewModel.npcError.collectAsStateWithLifecycle()
    val showInventory by viewModel.showInventory.collectAsStateWithLifecycle()
    val showShop by viewModel.showShop.collectAsStateWithLifecycle()
    val showMap by viewModel.showWorldMap.collectAsStateWithLifecycle()
    val showCook by viewModel.showCookSheet.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val showTutorial by viewModel.showTutorial.collectAsStateWithLifecycle()
    val showBookshelf by viewModel.showBookshelf.collectAsStateWithLifecycle()
    val showControlsEditor by viewModel.showControlsEditor.collectAsStateWithLifecycle()
    val controlLayout by viewModel.controlLayout.collectAsStateWithLifecycle()
    val ownedBooks by viewModel.ownedBooks.collectAsStateWithLifecycle()
    val activeBookId by viewModel.activeBookId.collectAsStateWithLifecycle()
    val isGeneratingBook by viewModel.isGeneratingBook.collectAsStateWithLifecycle()
    val bookGenStatus by viewModel.bookGenStatus.collectAsStateWithLifecycle()
    val bookGenError by viewModel.bookGenError.collectAsStateWithLifecycle()
    val isLoadingChapter by viewModel.isLoadingChapter.collectAsStateWithLifecycle()
    val chapterError by viewModel.chapterError.collectAsStateWithLifecycle()

    val anyOverlayOpen = showTutorial || activeNpc != null || showInventory || showShop ||
        showMap || showCook || showSettings || showBookshelf || showControlsEditor ||
        activeBookId != null

    LaunchedEffect(anyOverlayOpen) {
        if (anyOverlayOpen) {
            viewModel.joyX = 0f
            viewModel.joyY = 0f
        }
    }

    // Android hardware/gesture back closes the topmost overlay before leaving the farm
    BackHandler {
        when {
            showControlsEditor -> viewModel.showControlsEditor.value = false
            activeBookId != null -> viewModel.activeBookId.value = null
            showBookshelf -> viewModel.showBookshelf.value = false
            showTutorial -> viewModel.showTutorial.value = false
            activeNpc != null -> viewModel.activeNpcDialog.value = null
            showSettings -> viewModel.showSettings.value = false
            showCook -> viewModel.showCookSheet.value = false
            showShop -> viewModel.showShop.value = false
            showInventory -> viewModel.showInventory.value = false
            showMap -> viewModel.showWorldMap.value = false
            world.vocabCard != null -> viewModel.dismissVocabCard()
            else -> onExit()
        }
    }

    val activeQuest = world.quests.getOrNull(world.activeQuestIndex)
    val dayHour = ((world.dayTimeSec / 720f) * 24f).toInt().coerceIn(0, 23)

    var zoomScale by remember { mutableFloatStateOf(1.1f) }
    var zoomOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14532D))
    ) {
        // Real-time 2D pixel-art open-world Canvas with bounded zoom and pan
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (zoomScale * zoom).coerceIn(RpgConfig.ZOOM_MIN, RpgConfig.ZOOM_MAX)
                        zoomScale = nextScale
                        val maxPanX = ((size.width * (nextScale - 1f)) / 2f).coerceAtLeast(0f)
                        val maxPanY = ((size.height * (nextScale - 1f)) / 2f).coerceAtLeast(0f)
                        zoomOffset = Offset(
                            x = (zoomOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                            y = (zoomOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                        )
                    }
                }
                .graphicsLayer(
                    scaleX = zoomScale,
                    scaleY = zoomScale,
                    translationX = zoomOffset.x,
                    translationY = zoomOffset.y
                )
        ) {
            val baseZoom = (size.width / 400f).coerceIn(0.9f, 1.4f)
            RpgRenderer.drawGameFrame(this, world, viewModel.butterflies, baseZoom, tileset)
        }

        // Top HUD bar: non-overlapping stats/quest on the left, Settings button + Minimap on the top-right
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left side: Exit + Level, Coins + Day/Time, Quest
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        IconButton(onClick = onExit, modifier = Modifier.testTag("rpg_exit_button")) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Exit",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    RpgHudBadge("Lv.${world.level} (${world.xp % 120}/120)", Color(0xFF0F766E), Color.White)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    RpgHudBadge("${world.coins} Coins", PixelSun, Color(0xFF451A03))
                    RpgHudBadge("Day ${world.dayCount} · ${String.format("%02d:00", dayHour)}", Color(0xFF1E293B).copy(alpha = 0.88f), Color.White)
                }
                if (activeQuest != null && !activeQuest.completed) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.66f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, PixelSun.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = "Quest: ${activeQuest.titleEn} (${activeQuest.progress}/${activeQuest.targetCount})",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = PixelSun,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Right side: Settings button prominently in the top-right corner, Minimap cleanly below it
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color(0xFF1E293B).copy(alpha = 0.88f),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, PixelSun),
                    modifier = Modifier.size(40.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.showSettings.value = true },
                        modifier = Modifier.testTag("rpg_settings_button")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = PixelSun,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                RpgMiniMap(
                    world = world,
                    onClick = { viewModel.showWorldMap.value = true }
                )
            }
        }

        // Compact non-blocking harvest Vocabulary Card popup (below top HUD & minimap)
        AnimatedVisibility(
            visible = world.vocabCard != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 128.dp, start = 16.dp, end = 16.dp)
        ) {
            world.vocabCard?.let { card ->
                RpgVocabRewardCard(
                    entry = card,
                    saved = world.vocabCardSaved,
                    isReview = world.vocabCardIsReview,
                    onSpeak = onSpeak,
                    onSave = {
                        tapFeedback?.successTick()
                        onSaveVocabReward(card)
                        viewModel.markVocabCardSaved()
                    },
                    onClose = viewModel::dismissVocabCard
                )
            }
        }

        // Brief gameplay toast (coins, upgrades, quest completed)
        world.toastText?.let { msg ->
            Surface(
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = PixelSun,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Hide touch controls automatically when any dialog, shop, reader, or editor is open
        if (!anyOverlayOpen) {
            // Bottom-Left Transparent Virtual Joystick (Multitouch, user-customizable position & size)
            VirtualJoystick(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = controlLayout.joystickOffsetX.dp, bottom = controlLayout.joystickOffsetY.dp),
                sizeDp = controlLayout.joystickSizeDp,
                onDirectionChanged = { x, y ->
                    viewModel.joyX = x
                    viewModel.joyY = y
                }
            )

            // Bottom-Right Vertical Dynamic Action Buttons (Multitouch, user-customizable position & scale)
            ActionButtonsCluster(
                activeTarget = world.activeTarget,
                activeTool = world.activeTool,
                scale = controlLayout.buttonsScale,
                onInteract = viewModel::triggerInteract,
                onUseTool = viewModel::useActiveTool,
                onCycleTool = viewModel::cycleTool,
                onOpenInventory = { viewModel.showInventory.value = true },
                onOpenMap = { viewModel.showWorldMap.value = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = controlLayout.buttonsOffsetX.dp, bottom = controlLayout.buttonsOffsetY.dp)
            )
        }

        // Interactive Overlays
        if (showMap) {
            RpgWorldMapOverlay(world = world, onClose = { viewModel.showWorldMap.value = false })
        }
        if (showInventory) {
            RpgInventoryOverlay(
                world = world,
                onSelectSeed = viewModel::selectSeed,
                onSellItem = viewModel::sellCrop,
                onClose = { viewModel.showInventory.value = false }
            )
        }
        if (showShop) {
            RpgShopMenu(
                world = world,
                onBuySeed = viewModel::buySeed,
                onBuyFeed = viewModel::buyFeed,
                onUpgradeTool = viewModel::upgradeTool,
                onClose = { viewModel.showShop.value = false }
            )
        }
        if (showTutorial) {
            RpgTutorialOverlay(
                onDismiss = { viewModel.showTutorial.value = false }
            )
        }
        if (showCook) {
            RpgCookOverlay(
                world = world,
                onCook = viewModel::cookDish,
                onClose = { viewModel.showCookSheet.value = false }
            )
        }
        if (showSettings) {
            RpgSettingsOverlay(
                sensitivity = world.joystickSensitivity,
                soundEnabled = soundEnabled,
                hapticEnabled = hapticEnabled,
                bgmEnabled = bgmEnabled,
                bgmVolume = bgmVolume,
                onChangeSensitivity = viewModel::setJoystickSensitivity,
                onToggleSound = onToggleSound,
                onToggleHaptic = onToggleHaptic,
                onToggleBgm = onToggleBgm,
                onChangeBgmVolume = onChangeBgmVolume,
                onOpenControlsEditor = {
                    viewModel.showSettings.value = false
                    viewModel.showControlsEditor.value = true
                },
                onClose = { viewModel.showSettings.value = false }
            )
        }
        if (showControlsEditor) {
            RpgControlsEditorOverlay(
                initialConfig = controlLayout,
                onSave = { updated -> viewModel.saveControlLayout(context, updated) },
                onCancel = { viewModel.showControlsEditor.value = false }
            )
        }
        if (showBookshelf) {
            RpgBookshelfOverlay(
                books = ownedBooks,
                onOpenBook = viewModel::openBookFromShelf,
                onClose = { viewModel.showBookshelf.value = false }
            )
        }
        activeNpc?.let { npc ->
            val actor = world.npcs.firstOrNull { it.def.id == npc.id }
            when {
                npc.isBookseller -> {
                    RpgBooksellerDialogOverlay(
                        npc = npc,
                        messages = npcChats[npc.id].orEmpty(),
                        isThinking = isNpcThinking,
                        error = npcError,
                        relationship = actor?.relationship ?: 0,
                        coins = world.coins,
                        isGeneratingBook = isGeneratingBook,
                        bookGenStatus = bookGenStatus,
                        bookGenError = bookGenError,
                        onWordTap = onWordTap,
                        onTranslateText = viewModel::translateText,
                        onSendChat = { msg -> viewModel.sendNpcMessage(npc, msg) },
                        onBuyBook = viewModel::buyBook,
                        onClose = { viewModel.activeNpcDialog.value = null }
                    )
                }
                npc.id == "oliver" -> {
                    RpgOliverDialogOverlay(
                        npc = npc,
                        messages = npcChats[npc.id].orEmpty(),
                        isThinking = isNpcThinking,
                        error = npcError,
                        relationship = actor?.relationship ?: 0,
                        world = world,
                        onWordTap = onWordTap,
                        onTranslateText = viewModel::translateText,
                        onSend = { msg -> viewModel.sendNpcMessage(npc, msg) },
                        onBuySeed = viewModel::buySeed,
                        onBuyFeed = viewModel::buyFeed,
                        onUpgradeTool = viewModel::upgradeTool,
                        onClose = { viewModel.activeNpcDialog.value = null }
                    )
                }
                else -> {
                    RpgNpcDialogOverlay(
                        npc = npc,
                        messages = npcChats[npc.id].orEmpty(),
                        isThinking = isNpcThinking,
                        error = npcError,
                        relationship = actor?.relationship ?: 0,
                        onWordTap = onWordTap,
                        onTranslateText = viewModel::translateText,
                        onSend = { msg -> viewModel.sendNpcMessage(npc, msg) },
                        onClose = { viewModel.activeNpcDialog.value = null }
                    )
                }
            }
        }
        activeBookId?.let { bookId ->
            ownedBooks.firstOrNull { it.id == bookId }?.let { book ->
                RpgBookReaderOverlay(
                    book = book,
                    isLoadingChapter = isLoadingChapter,
                    chapterError = chapterError,
                    onSelectChapter = { idx -> viewModel.selectBookChapter(book.id, idx) },
                    onTranslateParagraph = { cIdx, pIdx, text ->
                        viewModel.translateBookParagraph(book.id, cIdx, pIdx, text)
                    },
                    onWordTap = onWordTap,
                    onClose = {
                        viewModel.activeBookId.value = null
                        viewModel.showBookshelf.value = true
                    }
                )
            }
        }
    }
}
