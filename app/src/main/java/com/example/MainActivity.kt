package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BiciidArabicWordmark
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.QuizMode
import com.example.ui.components.TopCornerProfileButton
import com.example.ui.components.WordBreakdownSheet
import com.example.ui.screens.DialogueListScreen
import com.example.ui.screens.DialoguePlayerScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LevelsScreen
import com.example.ui.screens.NotebookScreen
import com.example.ui.screens.PhrasebookScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProfileEditSheet
import com.example.ui.screens.ProfileOnboardingScreen
import com.example.ui.screens.QuizSessionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SoundLabScreen
import com.example.ui.screens.WordMatchGameScreen
import com.example.ui.theme.BaroLiibiyaTheme
import com.example.ui.theme.calligraphicArabicStyle
import com.example.viewmodel.LearningViewModel

object Routes {
    const val HOME = "home"
    const val LEVELS = "levels"
    const val PRACTICE = "practice"
    const val PHRASEBOOK = "phrasebook"
    const val SETTINGS = "settings"
    const val SOUND_LAB = "sound_lab"
    const val DIALOGUES = "dialogues"
    const val NOTEBOOK = "notebook"
    const val WORD_MATCH = "word_match/{levelFilter}"
    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val DIALOGUE_PLAYER = "dialogue/{dialogueId}"
    const val FLASHCARDS = "flashcards/{levelFilter}"
    const val QUIZ = "quiz/{mode}/{levelFilter}"

    fun lesson(lessonId: String) = "lesson/$lessonId"
    fun dialogue(dialogueId: String) = "dialogue/$dialogueId"
    fun flashcards(levelFilter: Int?) = "flashcards/${levelFilter ?: -1}"
    fun wordMatch(levelFilter: Int?) = "word_match/${levelFilter ?: -1}"
    fun quiz(mode: QuizMode, levelFilter: Int?) = "quiz/${mode.name}/${levelFilter ?: -1}"
}

private data class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelTabs = listOf(
    TopLevelTab(Routes.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopLevelTab(Routes.LEVELS, R.string.nav_levels, Icons.Rounded.School, Icons.Outlined.School, "nav_levels"),
    TopLevelTab(Routes.PRACTICE, R.string.nav_practice, Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_practice"),
    TopLevelTab(Routes.PHRASEBOOK, R.string.nav_phrasebook, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_phrasebook"),
    TopLevelTab(Routes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

private val topLevelTabRoutes: Set<String> = topLevelTabs.map { it.route }.toSet()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: LearningViewModel = viewModel()
            val progressState by vm.state.collectAsStateWithLifecycle()

            BaroLiibiyaTheme(
                themeMode = progressState.preferences.themeMode,
                accentPalette = progressState.preferences.accentPalette
            ) {
                if (!progressState.profile.isOnboarded) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        ProfileOnboardingScreen(
                            initialProfile = progressState.profile,
                            onComplete = { vm.saveProfile(it) }
                        )
                    }
                } else {
                    BiciidMainApp(viewModel = vm)
                }
            }
        }
        window.decorView.post {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                            } else {
                                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                            }
                    }
                }
                applyImmersiveStickyMode()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        runCatching { applyImmersiveStickyMode() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            runCatching { applyImmersiveStickyMode() }
        }
    }

    private fun applyImmersiveStickyMode() {
        val decor = window.decorView
        val controller = WindowCompat.getInsetsController(window, decor)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun BiciidMainApp(viewModel: LearningViewModel) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()
    val activeLocaleLabel by viewModel.activeLocaleLabel.collectAsStateWithLifecycle()
    val speakingId by viewModel.speakingId.collectAsStateWithLifecycle()
    val lastTtsError by viewModel.lastTtsError.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val breakdownPhrase by viewModel.selectedBreakdownPhrase.collectAsStateWithLifecycle()

    var showProfileSheet by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        val message = snackbarMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelTabRoutes

    var showHeaderName by remember { mutableStateOf(false) }
    LaunchedEffect(showTopLevelNav, state.profile.name) {
        if (!showTopLevelNav) {
            showHeaderName = false
        } else if (state.profile.name.isNotBlank()) {
            // Show briefly once on app entry or when returning from a lesson/sub-screen, then hide.
            showHeaderName = true
            delay(3_000L)
            showHeaderName = false
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.displayCutout.union(WindowInsets.ime),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    // Persistent Top Brand Header with Bold Biciid + 3D Arabic Wordmark + Fixed Profile Avatar
                    if (showTopLevelNav) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Biciid",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-0.5).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1
                                        )
                                        BiciidArabicWordmark(
                                            height = 26.dp,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .padding(start = 8.dp)
                                    ) {
                                        AnimatedVisibility(
                                            visible = showHeaderName && state.profile.name.isNotBlank(),
                                            enter = fadeIn(tween(240)) + expandHorizontally(
                                                animationSpec = tween(240),
                                                expandFrom = Alignment.End
                                            ),
                                            exit = fadeOut(tween(350)) + shrinkHorizontally(
                                                animationSpec = tween(350),
                                                shrinkTowards = Alignment.End
                                            ),
                                            modifier = Modifier.weight(1f, fill = false)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                modifier = Modifier
                                                    .padding(end = 4.dp)
                                                    .widthIn(max = 112.dp)
                                            ) {
                                                Text(
                                                    text = state.profile.name.trim(),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        TopCornerProfileButton(
                                            profile = state.profile,
                                            onClick = { showProfileSheet = true }
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    state = state,
                                    ttsStatus = ttsStatus,
                                    speakingId = speakingId,
                                    nextLessonId = viewModel.getNextRecommendedLessonId(),
                                    onContinueLesson = { id -> navController.navigate(Routes.lesson(id)) },
                                    onOpenSoundLab = { navController.navigate(Routes.SOUND_LAB) },
                                    onOpenFlashcards = { navController.navigate(Routes.flashcards(null)) },
                                    onOpenDialogues = { navController.navigate(Routes.DIALOGUES) },
                                    onOpenQuiz = { navController.navigate(Routes.quiz(QuizMode.MULTIPLE_CHOICE, null)) },
                                    onOpenMatchGame = { navController.navigate(Routes.wordMatch(null)) },
                                    onOpenNotebook = { navController.navigate(Routes.NOTEBOOK) },
                                    onOpenSettings = { navigateTab(Routes.SETTINGS) },
                                    onSpeakPhrase = { phrase, key, slow ->
                                        viewModel.speakArabic(phrase.arabicPlain, key, slow)
                                    },
                                    onOpenBreakdown = { viewModel.openBreakdown(it) }
                                )
                            }

                            composable(Routes.LEVELS) {
                                LevelsScreen(
                                    state = state,
                                    speakingId = speakingId,
                                    isLevelUnlocked = { viewModel.isLevelUnlocked(it) },
                                    getLevelProgress = { viewModel.getLevelProgress(it) },
                                    onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                                    onOpenSoundLab = { navController.navigate(Routes.SOUND_LAB) },
                                    onOpenNotebook = { navController.navigate(Routes.NOTEBOOK) },
                                    onSpeakWord = { word, key -> viewModel.speakArabic(word, key, slowMode = true) },
                                    onAddNote = { ar, tr, so -> viewModel.addCustomNote(ar, tr, so) }
                                )
                            }

                            composable(Routes.PRACTICE) {
                                PracticeHubScreen(
                                    state = state,
                                    onOpenFlashcards = { lvl -> navController.navigate(Routes.flashcards(lvl)) },
                                    onOpenDialogues = { navController.navigate(Routes.DIALOGUES) },
                                    onOpenMatchGame = { lvl -> navController.navigate(Routes.wordMatch(lvl)) },
                                    onOpenNotebook = { navController.navigate(Routes.NOTEBOOK) },
                                    onStartQuiz = { mode, lvl -> navController.navigate(Routes.quiz(mode, lvl)) }
                                )
                            }

                            composable(Routes.PHRASEBOOK) {
                                PhrasebookScreen(
                                    state = state,
                                    speakingId = speakingId,
                                    onSpeakPhrase = { phrase, key, slow ->
                                        viewModel.speakArabic(phrase.arabicPlain, key, slow)
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onOpenBreakdown = { viewModel.openBreakdown(it) },
                                    onSaveToNote = { phrase ->
                                        viewModel.addCustomNote(phrase.arabicTashkeel, phrase.transliteration, phrase.somali)
                                    }
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    state = state,
                                    ttsStatus = ttsStatus,
                                    activeLocaleLabel = activeLocaleLabel,
                                    lastTtsError = lastTtsError,
                                    onThemeModeChange = { viewModel.updateThemeMode(it) },
                                    onAccentPaletteChange = { viewModel.updateAccentPalette(it) },
                                    onToggleTashkeel = { viewModel.setShowTashkeel(it) },
                                    onToggleTranslit = { viewModel.setShowTransliteration(it) },
                                    onToggleSomali = { viewModel.setShowSomaliTranslation(it) },
                                    onToggleNotes = { viewModel.setShowTeacherNotes(it) },
                                    onArabicScaleChange = { viewModel.setArabicTextScale(it) },
                                    onTtsRateChange = { viewModel.setTtsSpeechRate(it) },
                                    onTtsPitchChange = { viewModel.setTtsPitch(it) },
                                    onDailyGoalChange = { viewModel.setDailyGoal(it) },
                                    onFreeExploreChange = { viewModel.setFreeExplore(it) },
                                    onTestVoice = { viewModel.testVoice() },
                                    onResetProgress = { viewModel.resetProgress() }
                                )
                            }

                            composable(
                                route = Routes.LESSON_DETAIL,
                                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                            ) { entry ->
                                val lessonId = entry.arguments?.getString("lessonId") ?: return@composable
                                LessonDetailScreen(
                                    lessonId = lessonId,
                                    state = state,
                                    speakingId = speakingId,
                                    onBack = { navController.popBackStack() },
                                    onSpeakPhrase = { phrase, key, slow ->
                                        viewModel.speakArabic(phrase.arabicPlain, key, slow)
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onOpenBreakdown = { viewModel.openBreakdown(it) },
                                    onToggleTashkeel = { viewModel.setShowTashkeel(it) },
                                    onToggleTranslit = { viewModel.setShowTransliteration(it) },
                                    onToggleSomali = { viewModel.setShowSomaliTranslation(it) },
                                    onToggleNotes = { viewModel.setShowTeacherNotes(it) },
                                    onCompleteLesson = { id, count ->
                                        viewModel.completeLesson(id, count)
                                    },
                                    onSaveToNote = { phrase ->
                                        viewModel.addCustomNote(phrase.arabicTashkeel, phrase.transliteration, phrase.somali)
                                    }
                                )
                            }

                            composable(Routes.SOUND_LAB) {
                                SoundLabScreen(
                                    arabicScale = state.preferences.arabicTextScale,
                                    speakingId = speakingId,
                                    onVisited = { viewModel.markSoundLabVisited() },
                                    onSpeakArabic = { text, key, slow -> viewModel.speakArabic(text, key, slow) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.DIALOGUES) {
                                DialogueListScreen(
                                    state = state,
                                    onOpenDialogue = { id -> navController.navigate(Routes.dialogue(id)) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.NOTEBOOK) {
                                NotebookScreen(
                                    notes = state.customNotes,
                                    arabicScale = state.preferences.arabicTextScale,
                                    onAddNote = { ar, tr, so -> viewModel.addCustomNote(ar, tr, so) },
                                    onDeleteNote = { viewModel.deleteCustomNote(it) },
                                    onSpeakArabic = { text, key, slow -> viewModel.speakArabic(text, key, slow) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.WORD_MATCH,
                                arguments = listOf(navArgument("levelFilter") { type = NavType.IntType })
                            ) { entry ->
                                val raw = entry.arguments?.getInt("levelFilter") ?: -1
                                val levelFilter = if (raw > 0) raw else null
                                WordMatchGameScreen(
                                    levelFilter = levelFilter,
                                    arabicScale = state.preferences.arabicTextScale,
                                    onSpeakPhrase = { phrase, key, slow ->
                                        viewModel.speakArabic(phrase.arabicPlain, key, slow)
                                    },
                                    onWin = { mistakes -> viewModel.recordMatchGameWin(mistakes) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.DIALOGUE_PLAYER,
                                arguments = listOf(navArgument("dialogueId") { type = NavType.StringType })
                            ) { entry ->
                                val dialogueId = entry.arguments?.getString("dialogueId") ?: return@composable
                                DialoguePlayerScreen(
                                    dialogueId = dialogueId,
                                    state = state,
                                    speakingId = speakingId,
                                    onSpeakArabic = { text, key, slow -> viewModel.speakArabic(text, key, slow) },
                                    onCompleteDialogue = { viewModel.completeDialogue(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.FLASHCARDS,
                                arguments = listOf(navArgument("levelFilter") { type = NavType.IntType })
                            ) { entry ->
                                val raw = entry.arguments?.getInt("levelFilter") ?: -1
                                val levelFilter = if (raw > 0) raw else null
                                FlashcardsScreen(
                                    levelFilter = levelFilter,
                                    state = state,
                                    speakingId = speakingId,
                                    onSpeakPhrase = { phrase, key, slow ->
                                        viewModel.speakArabic(phrase.arabicPlain, key, slow)
                                    },
                                    onRateCard = { id, mastery -> viewModel.rateFlashcard(id, mastery) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.QUIZ,
                                arguments = listOf(
                                    navArgument("mode") { type = NavType.StringType },
                                    navArgument("levelFilter") { type = NavType.IntType }
                                )
                            ) { entry ->
                                val modeName = entry.arguments?.getString("mode") ?: QuizMode.MULTIPLE_CHOICE.name
                                val mode = QuizMode.entries.firstOrNull { it.name == modeName } ?: QuizMode.MULTIPLE_CHOICE
                                val raw = entry.arguments?.getInt("levelFilter") ?: -1
                                val levelFilter = if (raw > 0) raw else null
                                QuizSessionScreen(
                                    mode = mode,
                                    levelFilter = levelFilter,
                                    arabicScale = state.preferences.arabicTextScale,
                                    onSpeakPhrase = { phrase, key, slow ->
                                        viewModel.speakArabic(phrase.arabicPlain, key, slow)
                                    },
                                    onFinishQuiz = { m, lvl, pct, correct ->
                                        viewModel.recordQuizResult(m, lvl, pct, correct)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showProfileSheet) {
            ProfileEditSheet(
                state = state,
                onSaveProfile = { updated ->
                    viewModel.saveProfile(updated)
                    showProfileSheet = false
                },
                onDismiss = { showProfileSheet = false }
            )
        }

        breakdownPhrase?.let { phrase ->
            WordBreakdownSheet(
                phrase = phrase,
                arabicScale = state.preferences.arabicTextScale,
                speakingId = speakingId,
                onSpeakWord = { word, key -> viewModel.speakArabic(word, key, slowMode = true) },
                onSavePhraseNote = {
                    viewModel.addCustomNote(phrase.arabicTashkeel, phrase.transliteration, phrase.somali)
                    viewModel.closeBreakdown()
                },
                onDismiss = { viewModel.closeBreakdown() }
            )
        }
    }
}
