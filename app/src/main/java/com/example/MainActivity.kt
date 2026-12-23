package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Yard
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.LocalTapFeedback
import com.example.audio.LofiMusicPlayer
import com.example.audio.TapFeedbackController
import com.example.data.local.LocalRepository
import com.example.game.RpgFarmScreen
import com.example.game.RpgFarmViewModel
import com.example.ui.components.WordLookupBottomSheet
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ListeningScreen
import com.example.ui.screens.MockTestScreen
import com.example.ui.screens.ReadingScreen
import com.example.ui.screens.SkillsHubScreen
import com.example.ui.screens.SpeakingScreen
import com.example.ui.screens.VocabScreen
import com.example.ui.screens.WritingScreen
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.EnglishStudioTheme
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ListeningViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MockTestViewModel
import com.example.ui.viewmodel.ReadingViewModel
import com.example.ui.viewmodel.SpeakingViewModel
import com.example.ui.viewmodel.WritingViewModel

object Routes {
    const val HOME = "home"
    const val SKILLS = "skills"
    const val VOCAB = "vocab"
    const val FARM = "farm"
    const val GRAMMAR = "grammar"
    const val MOCK_TEST = "mock_test"
    const val READING = "reading"
    const val LISTENING = "listening"
    const val SPEAKING = "speaking"
    const val WRITING = "writing"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomNavTab(Routes.HOME, "Trang chủ", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavTab(Routes.SKILLS, "Kỹ năng", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_skills"),
    BottomNavTab(Routes.VOCAB, "Từ vựng", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_vocab"),
    BottomNavTab(Routes.FARM, "Nông trại", Icons.Filled.Yard, Icons.Outlined.Yard, "nav_farm")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Transition seamlessly from cold-start splash theme to main light theme
        setTheme(R.style.Theme_EnglishStudio)
        super.onCreate(savedInstanceState)

        // REQUIRED: Initialize App Check with launch intent before setContent / ViewModels / Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            EnglishStudioTheme {
                EnglishStudioApp()
            }
        }
    }
}

@Composable
private fun EnglishStudioApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tapFeedback = remember(context) { TapFeedbackController(context) }
    val lofiPlayer = remember(context) { LofiMusicPlayer(context) }
    DisposableEffect(tapFeedback) {
        onDispose { tapFeedback.release() }
    }
    DisposableEffect(lofiPlayer, lifecycleOwner) {
        lofiPlayer.start()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> lofiPlayer.pause()
                Lifecycle.Event.ON_RESUME -> lofiPlayer.resume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            lofiPlayer.release()
        }
    }
    val soundEnabled by tapFeedback.soundEnabled.collectAsStateWithLifecycle()
    val hapticEnabled by tapFeedback.hapticEnabled.collectAsStateWithLifecycle()
    val bgmEnabled by lofiPlayer.enabled.collectAsStateWithLifecycle()
    val bgmVolume by lofiPlayer.volume.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val mainVm: MainViewModel = viewModel()
    val readingVm: ReadingViewModel = viewModel()
    val listeningVm: ListeningViewModel = viewModel()
    val speakingVm: SpeakingViewModel = viewModel()
    val writingVm: WritingViewModel = viewModel()

    val mockFactory = remember(mainVm.localRepo) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MockTestViewModel(mainVm.localRepo) as T
            }
        }
    }
    val mockVm: MockTestViewModel = viewModel(factory = mockFactory)

    val rpgFactory = remember(mainVm.localRepo) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RpgFarmViewModel(mainVm.localRepo) as T
            }
        }
    }
    val rpgVm: RpgFarmViewModel = viewModel(factory = rpgFactory)

    val allVocab by mainVm.allVocab.collectAsStateWithLifecycle()
    val vocabCount by mainVm.vocabCount.collectAsStateWithLifecycle()
    val examHistory by mainVm.examHistory.collectAsStateWithLifecycle()
    val lookupState by mainVm.lookupState.collectAsStateWithLifecycle()

    val activeWord = if (lookupState.isVisible) lookupState.selectedWord else null
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.SKILLS, Routes.VOCAB)

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalTapFeedback provides tapFeedback) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(tapFeedback) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.any { it.changedToDownIgnoreConsumed() }) {
                                tapFeedback.click()
                            }
                        }
                    }
                }
        ) {
            Scaffold(
                containerColor = CanvasBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceWhite,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    bottomTabs.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { navigateTab(tab.route) },
                            icon = {
                                val iconVec = if (isSelected) tab.selectedIcon else tab.unselectedIcon
                                if (tab.route == Routes.VOCAB && vocabCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = TealPrimary) {
                                                Text(
                                                    text = if (vocabCount > 99) "99+" else vocabCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(iconVec, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(iconVec, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TealPrimary,
                                selectedTextColor = TealPrimary,
                                indicatorColor = TealSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        vocabCount = vocabCount,
                        examCount = examHistory.size,
                        soundEnabled = soundEnabled,
                        hapticEnabled = hapticEnabled,
                        onToggleSound = { tapFeedback.setSoundEnabled(!soundEnabled) },
                        onToggleHaptic = { tapFeedback.setHapticEnabled(!hapticEnabled) },
                        onOpenSkills = { navigateTab(Routes.SKILLS) },
                        onOpenGrammar = { navController.navigate(Routes.GRAMMAR) },
                        onOpenVocab = { navigateTab(Routes.VOCAB) },
                        onOpenMockTest = { navController.navigate(Routes.MOCK_TEST) },
                        onOpenFarm = { navController.navigate(Routes.FARM) }
                    )
                }

                composable(Routes.SKILLS) {
                    SkillsHubScreen(
                        onOpenReading = { navController.navigate(Routes.READING) },
                        onOpenListening = { navController.navigate(Routes.LISTENING) },
                        onOpenSpeaking = { navController.navigate(Routes.SPEAKING) },
                        onOpenWriting = { navController.navigate(Routes.WRITING) }
                    )
                }

                composable(Routes.VOCAB) {
                    VocabScreen(
                        allVocab = allVocab,
                        onSpeak = mainVm::speak,
                        onToggleMastered = mainVm::toggleMastered,
                        onDelete = mainVm::deleteVocab
                    )
                }

                composable(Routes.READING) {
                    ReadingScreen(
                        viewModel = readingVm,
                        activeWord = activeWord,
                        onWordTap = mainVm::openWordLookup,
                        onSpeak = mainVm::speak,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.LISTENING) {
                    ListeningScreen(
                        viewModel = listeningVm,
                        ttsSpeaker = mainVm.ttsSpeaker,
                        activeWord = activeWord,
                        onWordTap = mainVm::openWordLookup,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SPEAKING) {
                    SpeakingScreen(
                        viewModel = speakingVm,
                        activeWord = activeWord,
                        onWordTap = mainVm::openWordLookup,
                        onSpeak = mainVm::speak,
                        onStopSpeak = { mainVm.ttsSpeaker.stop() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.WRITING) {
                    WritingScreen(
                        viewModel = writingVm,
                        activeWord = activeWord,
                        onWordTap = mainVm::openWordLookup,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.GRAMMAR) {
                    GrammarScreen(
                        activeWord = activeWord,
                        onWordTap = mainVm::openWordLookup,
                        onSpeak = mainVm::speak,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.MOCK_TEST) {
                    MockTestScreen(
                        viewModel = mockVm,
                        history = examHistory,
                        activeWord = activeWord,
                        onWordTap = mainVm::openWordLookup,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.FARM) {
                    RpgFarmScreen(
                        viewModel = rpgVm,
                        soundEnabled = soundEnabled,
                        hapticEnabled = hapticEnabled,
                        bgmEnabled = bgmEnabled,
                        bgmVolume = bgmVolume,
                        onToggleSound = { tapFeedback.setSoundEnabled(!soundEnabled) },
                        onToggleHaptic = { tapFeedback.setHapticEnabled(!hapticEnabled) },
                        onToggleBgm = { lofiPlayer.setEnabled(!bgmEnabled) },
                        onChangeBgmVolume = { lofiPlayer.setVolume(it) },
                        onWordTap = mainVm::openWordLookup,
                        onSaveVocabReward = { card ->
                            mainVm.saveQuickFarmVocab(
                                word = card.word,
                                partOfSpeech = card.partOfSpeech,
                                meaningVi = card.meaningVi,
                                exampleEn = card.exampleEn,
                                exampleVi = card.definitionEn,
                                source = "RPG Farm · ${card.topic}",
                                phonetic = card.phonetic,
                                explanationVi = "[${card.level}] ${card.definitionEn}"
                            )
                        },
                        onSpeak = mainVm::speak,
                        onExit = { navController.popBackStack() }
                    )
                }
            }
        }
    }

    // Global Tap-to-Define & Save Bottom Sheet shared across ALL modules
    WordLookupBottomSheet(
        state = lookupState,
        onDismiss = mainVm::closeWordLookup,
        onSpeak = { word ->
            tapFeedback.click()
            mainVm.speak(word)
        },
        onSave = {
            tapFeedback.successTick()
            mainVm.saveCurrentLookupWord()
        },
        onRetry = {
            tapFeedback.click()
            mainVm.retryWordLookup()
        }
    )
        }
    }
}
