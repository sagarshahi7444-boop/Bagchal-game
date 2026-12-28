package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.UserSettings
import com.example.data.VisualTheme
import com.example.game.Difficulty
import com.example.i18n.LocalAppStrings
import com.example.ui.components.HeritageCard
import com.example.ui.components.HeritageSecondaryButton
import com.example.ui.theme.LocalHeritagePalette

@Composable
fun SettingsOverlay(
    settings: UserSettings,
    showResetConfirm: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (VisualTheme) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleMoveGuides: (Boolean) -> Unit,
    onToggleThreatWarnings: (Boolean) -> Unit,
    onSelectDefaultDifficulty: (Difficulty) -> Unit,
    onRequestResetStats: () -> Unit,
    onConfirmResetStats: () -> Unit,
    onDismissResetStats: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    BackHandler {
        if (showResetConfirm) onDismissResetStats() else onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.scrim)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(28.dp),
            color = palette.surfaceStrong,
            border = BorderStroke(1.5.dp, palette.gold.copy(alpha = 0.8f)),
            shadowElevation = 24.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 10.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.settings,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.goldBright,
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("settings_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = palette.textSecondary,
                        )
                    }
                }

                HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.6f))

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Language selector
                    SectionLabel(icon = Icons.Rounded.Language, label = strings.languageSetting)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SegmentedChoiceCard(
                            label = strings.languageEnglish,
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_lang_en"),
                        )
                        SegmentedChoiceCard(
                            label = strings.languageNepali,
                            selected = settings.language == AppLanguage.NEPALI,
                            onClick = { onSelectLanguage(AppLanguage.NEPALI) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_lang_ne"),
                        )
                    }

                    // Theme selector
                    SectionLabel(icon = Icons.Rounded.Palette, label = strings.visualTheme)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SegmentedChoiceCard(
                            label = strings.themeNight,
                            selected = settings.visualTheme == VisualTheme.HERITAGE_NIGHT,
                            onClick = { onSelectTheme(VisualTheme.HERITAGE_NIGHT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_theme_night"),
                        )
                        SegmentedChoiceCard(
                            label = strings.themeParchment,
                            selected = settings.visualTheme == VisualTheme.ROYAL_PARCHMENT,
                            onClick = { onSelectTheme(VisualTheme.ROYAL_PARCHMENT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_theme_parchment"),
                        )
                    }

                    // Audio, Haptics & Visual Guides Toggles
                    HeritageCard(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                            SettingsToggleRow(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                title = strings.soundEffects,
                                subtitle = strings.soundEffectsSub,
                                checked = settings.soundEnabled,
                                onCheckedChange = onToggleSound,
                                testTag = "settings_sound_switch",
                            )
                            HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.5f))
                            SettingsToggleRow(
                                icon = Icons.Rounded.Vibration,
                                title = strings.hapticFeedback,
                                subtitle = strings.hapticFeedbackSub,
                                checked = settings.hapticsEnabled,
                                onCheckedChange = onToggleHaptics,
                                testTag = "settings_haptics_switch",
                            )
                            HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.5f))
                            SettingsToggleRow(
                                icon = Icons.Rounded.Explore,
                                title = strings.moveGuides,
                                subtitle = strings.moveGuidesSub,
                                checked = settings.showMoveGuides,
                                onCheckedChange = onToggleMoveGuides,
                                testTag = "settings_guides_switch",
                            )
                            HorizontalDivider(color = palette.borderSubtle.copy(alpha = 0.5f))
                            SettingsToggleRow(
                                icon = Icons.Rounded.WarningAmber,
                                title = strings.threatWarnings,
                                subtitle = strings.threatWarningsSub,
                                checked = settings.showThreatWarnings,
                                onCheckedChange = onToggleThreatWarnings,
                                testTag = "settings_threats_switch",
                            )
                        }
                    }

                    // Default AI Difficulty
                    Text(
                        text = strings.defaultDifficulty,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldBright,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Difficulty.entries.forEach { diff ->
                            SegmentedChoiceCard(
                                label = strings.difficultyLabel(diff),
                                selected = settings.preferredDifficulty == diff,
                                onClick = { onSelectDefaultDifficulty(diff) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_diff_${diff.name.lowercase()}"),
                            )
                        }
                    }

                    // Lifetime Stats Block
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.lifetimeStats,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldBright,
                    )
                    HeritageCard(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                StatBadge(strings.fmt(settings.gamesPlayed), strings.gamesPlayed, palette.goldBright)
                                StatBadge(strings.fmt(settings.tigerWins), strings.tigerWinsLabel, palette.crimsonBright)
                                StatBadge(strings.fmt(settings.goatWins), strings.goatWinsLabel, palette.jade)
                                StatBadge(strings.fmt(settings.draws), strings.drawsLabel, palette.textSecondary)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "${strings.totalCapturesLabel}: ${strings.fmt(settings.totalCaptures)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            )
                            Spacer(Modifier.height(10.dp))
                            HeritageSecondaryButton(
                                text = strings.resetStats,
                                icon = Icons.Rounded.DeleteOutline,
                                onClick = onRequestResetStats,
                                enabled = settings.gamesPlayed > 0,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_reset_stats_button"),
                            )
                        }
                    }
                }
            }
        }

        if (showResetConfirm) {
            HeritageConfirmDialog(
                title = strings.resetStatsConfirmTitle,
                message = strings.resetStatsConfirmMessage,
                confirmText = strings.confirm,
                onConfirm = onConfirmResetStats,
                onDismiss = onDismissResetStats,
            )
        }
    }
}

@Composable
private fun SectionLabel(icon: ImageVector, label: String) {
    val palette = LocalHeritagePalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.goldBright,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = palette.goldBright,
        )
    }
}

@Composable
private fun SegmentedChoiceCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.crimson.copy(alpha = 0.85f) else palette.surfaceGlass,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.goldBright else palette.borderSubtle,
        ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) Color(0xFFFFF8EC) else palette.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val palette = LocalHeritagePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.goldBright,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFFFF6E4),
                checkedTrackColor = palette.crimsonBright,
                checkedBorderColor = palette.goldBright,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.surfaceStrong,
                uncheckedBorderColor = palette.borderSubtle,
            ),
        )
    }
}

@Composable
private fun StatBadge(value: String, label: String, color: Color) {
    val palette = LocalHeritagePalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
        )
    }
}
