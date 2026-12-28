package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.game.Difficulty
import com.example.game.Piece
import com.example.game.TurnSide
import com.example.i18n.LocalAppStrings
import com.example.ui.components.HeritageCard
import com.example.ui.components.HeritageIconButton
import com.example.ui.components.HeritagePrimaryButton
import com.example.ui.components.HeritageSecondaryButton
import com.example.ui.components.LanguageSwitchPill
import com.example.ui.components.PieceMedallion
import com.example.ui.theme.LocalHeritagePalette
import com.example.viewmodel.BaghChalUiState

@Composable
fun HomeScreen(
    uiState: BaghChalUiState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onPlayVsAi: () -> Unit,
    onPlayVsPlayer: () -> Unit,
    onResumeMatch: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissSetup: () -> Unit,
    onSetupDifficultyChanged: (Difficulty) -> Unit,
    onSetupSideChanged: (TurnSide) -> Unit,
    onStartConfiguredMatch: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_bg) else null
    val logoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_logo_medallion) else null

    val infinite = rememberInfiniteTransition(label = "hero_glow")
    val glowScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_scale",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric Nepali Himalayan Dusk Artwork
        AsyncImage(
            model = R.drawable.img_hero_bg,
            contentDescription = null,
            placeholder = heroPreview,
            error = heroPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Theme-adaptive vignette scrim so typography pops crisply in both Night and Parchment themes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (palette.isDark) {
                        Brush.verticalGradient(
                            0.0f to Color(0xCC120905),
                            0.42f to Color(0x881A0E08),
                            0.78f to Color(0xB8140A06),
                            1.0f to Color(0xE8100805),
                        )
                    } else {
                        Brush.verticalGradient(
                            0.0f to Color(0xDFF6EDE0),
                            0.45f to Color(0xBBF4E9D6),
                            0.80f to Color(0xD8EBD8BC),
                            1.0f to Color(0xECE5D1B0),
                        )
                    },
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Language Switcher & Settings / Rules icons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LanguageSwitchPill(
                    language = uiState.settings.language,
                    onSelect = onLanguageSelected,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeritageIconButton(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = strings.howToPlay,
                        onClick = onOpenHowToPlay,
                        modifier = Modifier.testTag("home_rules_button"),
                    )
                    HeritageIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = strings.settingsCd,
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Spacer(Modifier.height(10.dp))

                // Glowing Royal Tiger Medallion Logo
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(168.dp)
                            .scale(glowScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(palette.goldBright.copy(alpha = 0.34f), Color.Transparent),
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .shadow(20.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
                            .clip(CircleShape)
                            .border(2.5.dp, palette.goldBright, CircleShape)
                            .background(Color(0xFF190A05)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            model = R.drawable.img_logo_medallion,
                            contentDescription = strings.appLogoCd,
                            placeholder = logoPreview,
                            error = logoPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Regal Bilingual Title Block
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = if (uiState.settings.language == AppLanguage.NEPALI) 44.sp else 36.sp),
                    color = if (palette.isDark) palette.goldBright else palette.crimson,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.5.sp,
                    ),
                    color = palette.textPrimary.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(0.8f),
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = palette.gold.copy(alpha = 0.45f),
                    )
                    Text(
                        text = "  ✦  ",
                        color = palette.goldBright,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = palette.gold.copy(alpha = 0.45f),
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = strings.heritageTagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(28.dp))

                // Main Action Buttons
                if (uiState.hasActiveMatch && !uiState.board.isGameOver) {
                    HeritagePrimaryButton(
                        text = strings.resumeGame,
                        icon = Icons.Rounded.PlayArrow,
                        isGoldAccent = true,
                        onClick = onResumeMatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("resume_match_button"),
                    )
                    Spacer(Modifier.height(12.dp))
                }

                HeritagePrimaryButton(
                    text = strings.playVsAi,
                    subtitle = strings.playVsAiSub,
                    icon = Icons.Rounded.Psychology,
                    onClick = onPlayVsAi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_vs_ai_button"),
                )

                Spacer(Modifier.height(12.dp))

                HeritageSecondaryButton(
                    text = strings.playVsPlayer,
                    subtitle = strings.playVsPlayerSub,
                    icon = Icons.Rounded.Groups,
                    onClick = onPlayVsPlayer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_vs_player_button"),
                )

                Spacer(Modifier.height(20.dp))

                // Compact Lifetime Stats Card
                HeritageCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MiniStatItem(
                            value = strings.fmt(uiState.settings.gamesPlayed),
                            label = strings.gamesPlayed,
                            accent = palette.goldBright,
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(palette.borderSubtle),
                        )
                        MiniStatItem(
                            value = strings.fmt(uiState.settings.tigerWins),
                            label = strings.tigerWinsLabel,
                            accent = palette.crimsonBright,
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(palette.borderSubtle),
                        )
                        MiniStatItem(
                            value = strings.fmt(uiState.settings.goatWins),
                            label = strings.goatWinsLabel,
                            accent = palette.jade,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }

        // Match Setup Modal (Side & Difficulty selection for Player vs AI)
        if (uiState.showSetupSheet) {
            BackHandler(onBack = onDismissSetup)
            MatchSetupModal(
                selectedSide = uiState.setupSide,
                selectedDifficulty = uiState.setupDifficulty,
                onSelectSide = onSetupSideChanged,
                onSelectDifficulty = onSetupDifficultyChanged,
                onStart = onStartConfiguredMatch,
                onDismiss = onDismissSetup,
            )
        }
    }
}

@Composable
private fun MiniStatItem(
    value: String,
    label: String,
    accent: Color,
) {
    val palette = LocalHeritagePalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = accent,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun MatchSetupModal(
    selectedSide: TurnSide,
    selectedDifficulty: Difficulty,
    onSelectSide: (TurnSide) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.scrim)
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(26.dp),
            color = palette.surfaceStrong,
            border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.78f)),
            shadowElevation = 20.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.selectMode,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.goldBright,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = palette.textSecondary,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = strings.chooseYourSide,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SideSelectionCard(
                        piece = Piece.GOAT,
                        title = strings.goats,
                        goal = strings.goatGoalShort,
                        selected = selectedSide == TurnSide.GOAT,
                        onClick = { onSelectSide(TurnSide.GOAT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_side_goat"),
                    )
                    SideSelectionCard(
                        piece = Piece.TIGER,
                        title = strings.tigers,
                        goal = strings.tigerGoalShort,
                        selected = selectedSide == TurnSide.TIGER,
                        onClick = { onSelectSide(TurnSide.TIGER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_side_tiger"),
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = strings.difficulty,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )

                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { diff ->
                        val isSelected = selectedDifficulty == diff
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_difficulty_${diff.name.lowercase()}")
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectDifficulty(diff) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) palette.crimson.copy(alpha = 0.24f) else palette.surfaceGlass,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) palette.goldBright else palette.borderSubtle,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.difficultyLabel(diff),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) palette.goldBright else palette.textPrimary,
                                    )
                                    Text(
                                        text = strings.difficultyDesc(diff),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.dp,
                                            color = if (isSelected) palette.goldBright else palette.textSecondary,
                                            shape = CircleShape,
                                        )
                                        .background(if (isSelected) palette.goldBright else Color.Transparent),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                HeritagePrimaryButton(
                    text = strings.startMatch,
                    icon = Icons.Rounded.PlayArrow,
                    isGoldAccent = true,
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_configured_match_button"),
                )
            }
        }
    }
}

@Composable
private fun SideSelectionCard(
    piece: Piece,
    title: String,
    goal: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) palette.crimson.copy(alpha = 0.24f) else palette.surfaceGlass,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) palette.goldBright else palette.borderSubtle,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PieceMedallion(
                piece = piece,
                size = 56.dp,
                contentDescription = title,
                ringColor = if (selected) palette.goldBright else null,
                ringWidth = if (selected) 2.5.dp else 1.6.dp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) palette.goldBright else palette.textPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = goal,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
