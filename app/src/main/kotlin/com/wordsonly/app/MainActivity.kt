package com.wordsonly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wordsonly.app.ui.AppScreen
import com.wordsonly.app.ui.GameScreen
import com.wordsonly.app.ui.HomeScreen
import com.wordsonly.app.ui.SettingsScreen
import com.wordsonly.app.ui.StatsScreen
import com.wordsonly.app.ui.WordsViewModel
import com.wordsonly.app.ui.stringsFor
import com.wordsonly.app.ui.theme.WordsOnlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WordsOnlyApp()
        }
    }
}

@Composable
private fun WordsOnlyApp(viewModel: WordsViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val hasSavedGame by viewModel.hasSavedGame.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()

    val strings = stringsFor(settings.uiLanguage)

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackground()
                Lifecycle.Event.ON_START -> viewModel.onAppForeground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = screen != AppScreen.HOME) {
        viewModel.navigateBack()
    }

    WordsOnlyTheme(appTheme = settings.theme) {
        when (screen) {
            AppScreen.HOME -> HomeScreen(
                strings = strings,
                defaultPuzzleLanguage = settings.puzzleLanguage,
                hasSavedGame = hasSavedGame,
                isGenerating = isGenerating,
                onContinueGame = { viewModel.continueSavedGame() },
                onStartNewGame = { diff, cat, lang -> viewModel.startNewGame(diff, cat, lang) },
                onOpenStats = { viewModel.navigateTo(AppScreen.STATS) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
            )

            AppScreen.GAME -> {
                val activeGame = gameState
                if (activeGame != null) {
                    GameScreen(
                        state = activeGame,
                        settings = settings,
                        strings = strings,
                        onBack = { viewModel.navigateBack() },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        onTogglePause = { viewModel.togglePause() },
                        onRequestHint = { viewModel.requestHint() },
                        onRestart = { viewModel.restartCurrentBoard() },
                        onNextPuzzle = {
                            viewModel.startNewGame(
                                difficulty = activeGame.board.difficulty,
                                category = activeGame.board.category,
                                language = activeGame.board.language
                            )
                        },
                        onSubmitSelection = { start, end -> viewModel.submitSelection(start, end) }
                    )
                }
            }

            AppScreen.SETTINGS -> SettingsScreen(
                settings = settings,
                strings = strings,
                onBack = { viewModel.navigateBack() },
                onUpdateSettings = { viewModel.updateSettings(it) }
            )

            AppScreen.STATS -> StatsScreen(
                stats = stats,
                strings = strings,
                onBack = { viewModel.navigateBack() },
                onResetStats = { viewModel.resetStats() }
            )
        }
    }
}
