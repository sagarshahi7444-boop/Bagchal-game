package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VisualTheme
import com.example.game.GameMode
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayOverlay
import com.example.ui.screens.SettingsOverlay
import com.example.ui.theme.BaghChalTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.BaghChalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val viewModel: BaghChalViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = uiState.settings.visualTheme == VisualTheme.HERITAGE_NIGHT

            // Keep system bar icon contrast synced with Heritage Night vs Royal Parchment theme
            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            BaghChalTheme(
                language = uiState.settings.language,
                visualTheme = uiState.settings.visualTheme,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = uiState.screen,
                        transitionSpec = {
                            fadeIn(tween(260)) togetherWith fadeOut(tween(220))
                        },
                        label = "screen_transition",
                    ) { screen ->
                        when (screen) {
                            AppScreen.HOME -> HomeScreen(
                                uiState = uiState,
                                onLanguageSelected = viewModel::setLanguage,
                                onPlayVsAi = { viewModel.openSetup(GameMode.PLAYER_VS_AI) },
                                onPlayVsPlayer = viewModel::startQuickPvP,
                                onResumeMatch = viewModel::resumeExistingMatch,
                                onOpenHowToPlay = viewModel::openHowToPlay,
                                onOpenSettings = viewModel::openSettings,
                                onDismissSetup = viewModel::dismissSetup,
                                onSetupDifficultyChanged = viewModel::updateSetupDifficulty,
                                onSetupSideChanged = viewModel::updateSetupSide,
                                onStartConfiguredMatch = viewModel::startConfiguredMatch,
                            )

                            AppScreen.GAME -> GameScreen(
                                uiState = uiState,
                                onCellClick = viewModel::onCellTapped,
                                onUndo = viewModel::undoMove,
                                onHint = viewModel::requestHint,
                                onPause = viewModel::pauseGame,
                                onResume = viewModel::resumeGame,
                                onToggleSound = viewModel::toggleSound,
                                onRequestRestart = viewModel::requestRestart,
                                onConfirmRestart = viewModel::confirmRestart,
                                onDismissRestart = viewModel::dismissRestartConfirm,
                                onRequestNewGame = viewModel::requestNewGameFromMatch,
                                onConfirmNewGame = viewModel::confirmNewGameSetup,
                                onDismissNewGame = viewModel::dismissNewGameConfirm,
                                onOpenSettings = viewModel::openSettings,
                                onOpenHowToPlay = viewModel::openHowToPlay,
                                onGoHome = viewModel::goHome,
                            )
                        }
                    }

                    if (uiState.showHowToPlay) {
                        HowToPlayOverlay(onClose = viewModel::closeHowToPlay)
                    }

                    if (uiState.showSettings) {
                        SettingsOverlay(
                            settings = uiState.settings,
                            showResetConfirm = uiState.showResetStatsConfirm,
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectTheme = viewModel::setVisualTheme,
                            onToggleSound = viewModel::setSoundEnabled,
                            onToggleHaptics = viewModel::setHapticsEnabled,
                            onToggleMoveGuides = viewModel::setShowMoveGuides,
                            onToggleThreatWarnings = viewModel::setShowThreatWarnings,
                            onSelectDefaultDifficulty = viewModel::setDefaultDifficulty,
                            onRequestResetStats = viewModel::requestResetStats,
                            onConfirmResetStats = viewModel::confirmResetStats,
                            onDismissResetStats = viewModel::dismissResetStats,
                            onClose = viewModel::closeSettings,
                        )
                    }
                }
            }
        }
    }
}
