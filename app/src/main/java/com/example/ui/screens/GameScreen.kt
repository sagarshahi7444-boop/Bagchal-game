package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.GameMode
import com.example.game.Piece
import com.example.game.TurnSide
import com.example.game.WinResult
import com.example.i18n.LocalAppStrings
import com.example.ui.components.BaghChalBoard
import com.example.ui.components.CaptureSlotsRow
import com.example.ui.components.HeritageCard
import com.example.ui.components.HeritageIconButton
import com.example.ui.components.HeritagePrimaryButton
import com.example.ui.components.HeritageSecondaryButton
import com.example.ui.components.PieceMedallion
import com.example.ui.components.TrappedTigersRow
import com.example.ui.theme.LocalHeritagePalette
import com.example.viewmodel.BaghChalUiState
import com.example.viewmodel.BannerEvent
import kotlin.random.Random

@Composable
fun GameScreen(
    uiState: BaghChalUiState,
    onCellClick: (Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onToggleSound: () -> Unit,
    onRequestRestart: () -> Unit,
    onConfirmRestart: () -> Unit,
    onDismissRestart: () -> Unit,
    onRequestNewGame: () -> Unit,
    onConfirmNewGame: () -> Unit,
    onDismissNewGame: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onGoHome: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    // Smart back handling: close pause/confirm dialog first, otherwise pause the game
    BackHandler {
        when {
            uiState.showRestartConfirm -> onDismissRestart()
            uiState.showNewGameConfirm -> onDismissNewGame()
            uiState.isPaused -> onResume()
            uiState.board.isGameOver -> onGoHome()
            else -> onPause()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom)),
            ),
    ) {
        // Subtle warm oil-lamp ambient glow behind board
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.gold.copy(alpha = if (palette.isDark) 0.14f else 0.18f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            val isWide = maxWidth >= 680.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    // Left/Center Board Stage
                    Box(
                        modifier = Modifier
                            .weight(1.18f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        BaghChalBoard(
                            board = uiState.board,
                            selectedIndex = uiState.selectedIndex,
                            legalTargets = uiState.legalTargets,
                            trappedTigers = uiState.trappedTigers,
                            threatenedGoats = uiState.threatenedGoats,
                            hintMove = uiState.hintMove,
                            showMoveGuides = uiState.settings.showMoveGuides,
                            showThreatWarnings = uiState.settings.showThreatWarnings,
                            activeMoveAnim = uiState.activeMoveAnim,
                            captureBurstIndex = uiState.captureBurstIndex,
                            captureBurstId = uiState.captureBurstId,
                            interactive = uiState.isHumanTurn && !uiState.isPaused,
                            onCellClick = onCellClick,
                            modifier = Modifier
                                .fillMaxHeight(0.95f)
                                .padding(4.dp),
                        )
                        TransientEventBanner(
                            event = uiState.bannerEvent,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 14.dp),
                        )
                    }

                    // Right Tactical Side Panel
                    Column(
                        modifier = Modifier
                            .weight(0.82f)
                            .widthIn(max = 380.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        GameTopHud(
                            uiState = uiState,
                            onPause = onPause,
                            onToggleSound = onToggleSound,
                            onOpenSettings = onOpenSettings,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayerSidePanel(uiState = uiState, side = TurnSide.TIGER)
                            TurnGuidanceBar(uiState = uiState)
                            PlayerSidePanel(uiState = uiState, side = TurnSide.GOAT)
                        }

                        ActionStrip(
                            uiState = uiState,
                            onUndo = onUndo,
                            onHint = onHint,
                            onNewGame = onRequestNewGame,
                            onRestart = onRequestRestart,
                        )
                    }
                }
            } else {
                // Classic Portrait Phone Layout
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    GameTopHud(
                        uiState = uiState,
                        onPause = onPause,
                        onToggleSound = onToggleSound,
                        onOpenSettings = onOpenSettings,
                    )

                    // Top Player Banner (Tigers)
                    PlayerSidePanel(
                        uiState = uiState,
                        side = TurnSide.TIGER,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                    )

                    // Board Center Stage with floating event banner
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        BaghChalBoard(
                            board = uiState.board,
                            selectedIndex = uiState.selectedIndex,
                            legalTargets = uiState.legalTargets,
                            trappedTigers = uiState.trappedTigers,
                            threatenedGoats = uiState.threatenedGoats,
                            hintMove = uiState.hintMove,
                            showMoveGuides = uiState.settings.showMoveGuides,
                            showThreatWarnings = uiState.settings.showThreatWarnings,
                            activeMoveAnim = uiState.activeMoveAnim,
                            captureBurstIndex = uiState.captureBurstIndex,
                            captureBurstId = uiState.captureBurstId,
                            interactive = uiState.isHumanTurn && !uiState.isPaused,
                            onCellClick = onCellClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 460.dp)
                                .padding(vertical = 4.dp),
                        )

                        TransientEventBanner(
                            event = uiState.bannerEvent,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 14.dp),
                        )
                    }

                    // Turn Guidance Strip
                    TurnGuidanceBar(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                    )

                    Spacer(Modifier.height(8.dp))

                    // Bottom Player Banner (Goats)
                    PlayerSidePanel(
                        uiState = uiState,
                        side = TurnSide.GOAT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                    )

                    Spacer(Modifier.height(10.dp))

                    // Bottom Tactical Action Strip
                    ActionStrip(
                        uiState = uiState,
                        onUndo = onUndo,
                        onHint = onHint,
                        onNewGame = onRequestNewGame,
                        onRestart = onRequestRestart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                    )
                }
            }
        }

        // Pause Modal
        if (uiState.isPaused && !uiState.showSettings && !uiState.showHowToPlay &&
            !uiState.showRestartConfirm && !uiState.showNewGameConfirm
        ) {
            PauseOverlay(
                onResume = onResume,
                onRestart = onRequestRestart,
                onNewGame = onRequestNewGame,
                onSettings = onOpenSettings,
                onHowToPlay = onOpenHowToPlay,
                onHome = onGoHome,
            )
        }

        // Victory / Draw Celebration Modal
        if (uiState.board.isGameOver && !uiState.showRestartConfirm && !uiState.showNewGameConfirm) {
            VictoryOverlay(
                uiState = uiState,
                onPlayAgain = onConfirmRestart,
                onChangeSetup = onConfirmNewGameSetupSafe(onRequestNewGame),
                onHome = onGoHome,
            )
        }

        // Confirmation Dialogs
        if (uiState.showRestartConfirm) {
            HeritageConfirmDialog(
                title = strings.restartConfirmTitle,
                message = strings.restartConfirmMessage,
                confirmText = strings.restart,
                onConfirm = onConfirmRestart,
                onDismiss = onDismissRestart,
            )
        }

        if (uiState.showNewGameConfirm) {
            HeritageConfirmDialog(
                title = strings.newGameConfirmTitle,
                message = strings.newGameConfirmMessage,
                confirmText = strings.newGame,
                onConfirm = onConfirmNewGame,
                onDismiss = onDismissNewGame,
            )
        }
    }
}

private fun onConfirmNewGameSetupSafe(action: () -> Unit): () -> Unit = action

@Composable
private fun GameTopHud(
    uiState: BaghChalUiState,
    onPause: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        HeritageIconButton(
            icon = Icons.Rounded.Pause,
            contentDescription = strings.pauseCd,
            onClick = onPause,
            modifier = Modifier.testTag("game_pause_button"),
        )

        // Center Match Info Pill (Mode / Difficulty + Clock + Moves)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surfaceGlass,
            border = BorderStroke(1.dp, palette.borderBrass.copy(alpha = 0.65f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (uiState.gameMode == GameMode.PLAYER_VS_AI) {
                        strings.difficultyLabel(uiState.difficulty)
                    } else {
                        "PvP"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.goldBright,
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(palette.borderSubtle),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = strings.fmtClock(uiState.elapsedSeconds),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary,
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(palette.borderSubtle),
                )
                Text(
                    text = "${strings.moves} ${strings.fmt(uiState.board.moveCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HeritageIconButton(
                icon = if (uiState.settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = strings.soundToggleCd,
                onClick = onToggleSound,
                modifier = Modifier.testTag("game_sound_toggle"),
            )
            HeritageIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = strings.settingsCd,
                onClick = onOpenSettings,
                modifier = Modifier.testTag("game_settings_button"),
            )
        }
    }
}

@Composable
private fun PlayerSidePanel(
    uiState: BaghChalUiState,
    side: TurnSide,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current
    val isActive = uiState.board.turn == side && !uiState.board.isGameOver
    val isTiger = side == TurnSide.TIGER
    val ownerBadge = when {
        uiState.gameMode == GameMode.PLAYER_VS_PLAYER -> if (isTiger) strings.player2Label else strings.player1Label
        uiState.humanSide == side -> strings.youLabel
        else -> strings.aiLabel
    }

    val pulseInf = rememberInfiniteTransition(label = "turn_glow_$side")
    val glowAlpha by pulseInf.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_a",
    )

    HeritageCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        borderColor = if (isActive) {
            if (isTiger) palette.crimsonBright.copy(alpha = glowAlpha) else palette.goldBright.copy(alpha = glowAlpha)
        } else {
            palette.borderSubtle
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isActive) {
                        if (isTiger) palette.crimson.copy(alpha = 0.16f) else palette.gold.copy(alpha = 0.14f)
                    } else {
                        Color.Transparent
                    },
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                PieceMedallion(
                    piece = if (isTiger) Piece.TIGER else Piece.GOAT,
                    size = 44.dp,
                    contentDescription = strings.sideLabel(side),
                    ringColor = if (isActive) palette.goldBright else palette.borderSubtle,
                    ringWidth = if (isActive) 2.5.dp else 1.5.dp,
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.sideLabel(side),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isActive) palette.goldBright else palette.textPrimary,
                            maxLines = 1,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isActive) palette.crimson.copy(alpha = 0.85f) else palette.surfaceStrong,
                        ) {
                            Text(
                                text = ownerBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isActive) Color(0xFFFFF5E2) else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    if (isTiger) {
                        Text(
                            text = "${strings.trapped}: ${strings.tigersTrappedRatio(uiState.trappedTigers.size)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    } else {
                        Text(
                            text = if (uiState.board.isPlacementPhase) {
                                "${strings.goatsLeft}: ${strings.fmt(uiState.board.goatsToPlace)}  •  ${strings.phasePlacement}"
                            } else {
                                strings.phaseMovement
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (isTiger) {
                    Text(
                        text = "${strings.captured} ${strings.goatsCapturedRatio(uiState.board.goatsCaptured)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (uiState.board.goatsCaptured > 0) palette.crimsonBright else palette.textSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    CaptureSlotsRow(capturedCount = uiState.board.goatsCaptured)
                } else {
                    Text(
                        text = strings.trapped,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (uiState.trappedTigers.isNotEmpty()) palette.jade else palette.textSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    TrappedTigersRow(trappedCount = uiState.trappedTigers.size)
                }
            }
        }
    }
}

@Composable
private fun TurnGuidanceBar(
    uiState: BaghChalUiState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    val turnHeadline = when {
        uiState.isAiThinking -> strings.aiThinking
        uiState.board.turn == TurnSide.GOAT -> strings.goatsTurn
        else -> strings.tigersTurn
    }
    val guidanceText = when {
        uiState.isAiThinking -> "${strings.sideLabel(uiState.board.turn)} • ${strings.aiThinking}"
        uiState.selectedIndex != null -> strings.chooseDestination
        uiState.board.turn == TurnSide.GOAT && uiState.board.isPlacementPhase -> strings.tapToPlaceGoat
        uiState.board.turn == TurnSide.GOAT -> strings.selectGoatToMove
        else -> strings.selectTigerToMove
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceGlass,
        border = BorderStroke(1.dp, palette.borderBrass.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (uiState.isAiThinking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = palette.goldBright,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (uiState.board.turn == TurnSide.TIGER) palette.crimsonBright else palette.goldBright,
                        ),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = if (uiState.isAiThinking) guidanceText else "$turnHeadline — $guidanceText",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActionStrip(
    uiState: BaghChalUiState,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onNewGame: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val strings = LocalAppStrings.current
        ActionChipButton(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = strings.undo,
            enabled = uiState.canUndo,
            onClick = onUndo,
            modifier = Modifier
                .weight(1f)
                .testTag("action_undo_button"),
        )
        ActionChipButton(
            icon = Icons.Rounded.Lightbulb,
            label = strings.hint,
            enabled = uiState.canHint,
            onClick = onHint,
            modifier = Modifier
                .weight(1f)
                .testTag("action_hint_button"),
        )
        ActionChipButton(
            icon = Icons.Rounded.Refresh,
            label = strings.restart,
            enabled = true,
            onClick = onRestart,
            modifier = Modifier
                .weight(1f)
                .testTag("action_restart_button"),
        )
        ActionChipButton(
            icon = Icons.Rounded.AddCircleOutline,
            label = strings.newGame,
            enabled = true,
            onClick = onNewGame,
            modifier = Modifier
                .weight(1f)
                .testTag("action_new_game_button"),
        )
    }
}

@Composable
private fun ActionChipButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceGlass,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) palette.borderBrass.copy(alpha = 0.72f) else palette.borderSubtle.copy(alpha = 0.45f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) palette.goldBright else palette.textSecondary.copy(alpha = 0.45f),
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.45f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransientEventBanner(
    event: BannerEvent?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(180)) + slideInVertically { -it / 2 } + scaleIn(initialScale = 0.85f),
        exit = fadeOut(tween(240)) + slideOutVertically { -it / 2 },
        modifier = modifier,
    ) {
        if (event != null) {
            val (text, bg, stroke) = when (event) {
                BannerEvent.GOAT_CAPTURED -> Triple(strings.captureAlertBanner, palette.crimson, palette.goldBright)
                BannerEvent.TIGER_TRAPPED -> Triple(strings.tigerTrappedBanner, Color(0xFF1E5240), palette.jade)
                BannerEvent.DANGER_WARNING -> Triple(strings.dangerWarningBanner, palette.amber, palette.goldBright)
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = bg.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, stroke),
                shadowElevation = 10.dp,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFF8EC),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNewGame: () -> Unit,
    onSettings: () -> Unit,
    onHowToPlay: () -> Unit,
    onHome: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.scrim)
            .clickable(enabled = false, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 380.dp),
            shape = RoundedCornerShape(28.dp),
            color = palette.surfaceStrong,
            border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.85f)),
            shadowElevation = 24.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = strings.pausedTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.goldBright,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.pausedSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )

                Spacer(Modifier.height(22.dp))

                HeritagePrimaryButton(
                    text = strings.resume,
                    icon = Icons.Rounded.PlayArrow,
                    isGoldAccent = true,
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_resume_button"),
                )
                Spacer(Modifier.height(10.dp))
                HeritageSecondaryButton(
                    text = strings.restart,
                    icon = Icons.Rounded.Refresh,
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_restart_button"),
                )
                Spacer(Modifier.height(10.dp))
                HeritageSecondaryButton(
                    text = strings.newGame,
                    icon = Icons.Rounded.SwapHoriz,
                    onClick = onNewGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_new_game_button"),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeritageSecondaryButton(
                        text = strings.howToPlay,
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        onClick = onHowToPlay,
                        modifier = Modifier.weight(1f),
                    )
                    HeritageSecondaryButton(
                        text = strings.settings,
                        icon = Icons.Rounded.Settings,
                        onClick = onSettings,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                HeritageSecondaryButton(
                    text = strings.home,
                    icon = Icons.Rounded.Home,
                    onClick = onHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pause_home_button"),
                )
            }
        }
    }
}

@Composable
private fun VictoryOverlay(
    uiState: BaghChalUiState,
    onPlayAgain: () -> Unit,
    onChangeSetup: () -> Unit,
    onHome: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current
    val winResult = uiState.board.winResult

    val (title, subtitle, winnerPiece) = when (winResult) {
        WinResult.TIGERS_WIN_CAPTURES -> Triple(strings.tigersWinTitle, strings.tigersWinCapturesMsg, Piece.TIGER)
        WinResult.TIGERS_WIN_STALEMATE -> Triple(strings.tigersWinTitle, strings.tigersWinStalemateMsg, Piece.TIGER)
        WinResult.GOATS_WIN_TRAPPED -> Triple(strings.goatsWinTitle, strings.goatsWinTrappedMsg, Piece.GOAT)
        else -> Triple(strings.drawTitle, strings.drawRepetitionMsg, null)
    }

    val confettiProgress = remember { Animatable(0f) }
    LaunchedEffect(winResult) {
        confettiProgress.snapTo(0f)
        confettiProgress.animateTo(1f, tween(2200, easing = FastOutSlowInEasing))
    }

    val embers = remember {
        val rng = Random(77)
        List(28) {
            Triple(rng.nextFloat(), rng.nextFloat() * 0.65f, rng.nextFloat() * 6f + 4f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.scrim),
        contentAlignment = Alignment.Center,
    ) {
        // Golden & crimson celebration confetti embers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = confettiProgress.value
            embers.forEachIndexed { idx, (xFrac, yStart, r) ->
                val x = size.width * xFrac + kotlin.math.sin((p * 6f + idx).toDouble()).toFloat() * 24f
                val y = size.height * (yStart * 0.35f + p * 0.85f)
                val alpha = (1f - p * 0.65f).coerceIn(0f, 0.9f)
                val col = when (idx % 3) {
                    0 -> palette.goldBright
                    1 -> palette.crimsonBright
                    else -> palette.jade
                }
                drawCircle(color = col.copy(alpha = alpha), radius = r, center = Offset(x, y))
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 400.dp),
            shape = RoundedCornerShape(28.dp),
            color = palette.surfaceStrong,
            border = BorderStroke(2.dp, palette.goldBright),
            shadowElevation = 24.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (winnerPiece != null) {
                    PieceMedallion(
                        piece = winnerPiece,
                        size = 86.dp,
                        contentDescription = title,
                        ringColor = palette.goldBright,
                        ringWidth = 3.dp,
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                        PieceMedallion(piece = Piece.TIGER, size = 64.dp, contentDescription = strings.tiger)
                        PieceMedallion(piece = Piece.GOAT, size = 64.dp, contentDescription = strings.goat)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.goldBright,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(18.dp))

                // Match Recap Strip
                HeritageCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        RecapChip(strings.moves, strings.fmt(uiState.board.moveCount))
                        RecapChip(strings.captured, strings.goatsCapturedRatio(uiState.board.goatsCaptured))
                        RecapChip("⏱", strings.fmtClock(uiState.elapsedSeconds))
                    }
                }

                Spacer(Modifier.height(20.dp))

                HeritagePrimaryButton(
                    text = strings.playAgain,
                    icon = Icons.Rounded.Refresh,
                    isGoldAccent = true,
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("victory_play_again_button"),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeritageSecondaryButton(
                        text = strings.changeSetup,
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = onChangeSetup,
                        modifier = Modifier.weight(1f),
                    )
                    HeritageSecondaryButton(
                        text = strings.home,
                        icon = Icons.Rounded.Home,
                        onClick = onHome,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecapChip(label: String, value: String) {
    val palette = LocalHeritagePalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.goldBright,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
        )
    }
}

@Composable
fun HeritageConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.scrim)
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 360.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(24.dp),
            color = palette.surfaceStrong,
            border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.8f)),
            shadowElevation = 20.dp,
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.goldBright,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HeritageSecondaryButton(
                        text = strings.cancel,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    HeritagePrimaryButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_dialog_button"),
                    )
                }
            }
        }
    }
}
