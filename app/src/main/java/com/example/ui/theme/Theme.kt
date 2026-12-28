package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AppLanguage
import com.example.data.VisualTheme
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor

@Immutable
data class HeritagePalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val surfaceGlass: Color,
    val surfaceStrong: Color,
    val borderBrass: Color,
    val borderSubtle: Color,
    val gold: Color,
    val goldBright: Color,
    val crimson: Color,
    val crimsonBright: Color,
    val jade: Color,
    val amber: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val boardFrameOuter: Color,
    val boardFrameInner: Color,
    val boardLine: Color,
    val boardLineShadow: Color,
    val boardRosette: Color,
    val boardWoodOverlay: Color,
    val tigerHalo: Color,
    val goatHalo: Color,
    val scrim: Color,
)

private val NightPalette = HeritagePalette(
    isDark = true,
    backgroundTop = Color(0xFF1F130D),
    backgroundBottom = WalnutObsidian,
    surfaceGlass = Color(0xD9231610),
    surfaceStrong = RosewoodElevated,
    borderBrass = Color(0x88D8A84E),
    borderSubtle = RosewoodBorder,
    gold = TempleBrass,
    goldBright = TempleBrassBright,
    crimson = SindoorRed,
    crimsonBright = SindoorRedBright,
    jade = EmeraldJadeBright,
    amber = AmberWarning,
    textPrimary = SoftWarmWhite,
    textSecondary = SoftMutedTaupe,
    boardFrameOuter = MahoganyFrameDark,
    boardFrameInner = MahoganyFrameLight,
    boardLine = BrassInlayLine,
    boardLineShadow = BrassInlayShadow,
    boardRosette = TempleBrassBright,
    boardWoodOverlay = Color(0x281A0C06),
    tigerHalo = TempleBrassBright,
    goatHalo = HimalayanIvory,
    scrim = ScrimDark,
)

private val ParchmentPalette = HeritagePalette(
    isDark = false,
    backgroundTop = Color(0xFFF6EDE0),
    backgroundBottom = Color(0xFFE5D4B7),
    surfaceGlass = Color(0xEBFAF4EA),
    surfaceStrong = ParchmentSoft,
    borderBrass = Color(0xAAB8862D),
    borderSubtle = Color(0xFFCBB28D),
    gold = Color(0xFFA9771E),
    goldBright = Color(0xFFD69F34),
    crimson = SindoorRed,
    crimsonBright = SindoorRedBright,
    jade = EmeraldJade,
    amber = Color(0xFFC87D14),
    textPrimary = ParchmentInk,
    textSecondary = ParchmentMuted,
    boardFrameOuter = Color(0xFF422212),
    boardFrameInner = Color(0xFF703E22),
    boardLine = Color(0xFFF7DA90),
    boardLineShadow = Color(0xFF2B1306),
    boardRosette = Color(0xFFFCE4A4),
    boardWoodOverlay = Color(0x16FFFFFF),
    tigerHalo = Color(0xFFE5AA39),
    goatHalo = Color(0xFF3E6C8E),
    scrim = Color(0xB821130C),
)

private val NightColorScheme = darkColorScheme(
    primary = TempleBrass,
    onPrimary = WalnutObsidian,
    primaryContainer = Color(0xFF4A3313),
    onPrimaryContainer = TempleBrassBright,
    secondary = SindoorRed,
    onSecondary = SoftWarmWhite,
    secondaryContainer = SindoorRedDeep,
    onSecondaryContainer = Color(0xFFFFD8D4),
    tertiary = EmeraldJadeBright,
    onTertiary = WalnutObsidian,
    background = WalnutObsidian,
    onBackground = SoftWarmWhite,
    surface = RosewoodSurface,
    onSurface = SoftWarmWhite,
    surfaceVariant = RosewoodElevated,
    onSurfaceVariant = SoftMutedTaupe,
    outline = RosewoodBorder,
)

private val ParchmentColorScheme = lightColorScheme(
    primary = Color(0xFF9F6E1B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3DFAF),
    onPrimaryContainer = Color(0xFF3B2606),
    secondary = SindoorRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8D6D3),
    onSecondaryContainer = Color(0xFF5D130E),
    tertiary = EmeraldJade,
    onTertiary = Color.White,
    background = ParchmentCream,
    onBackground = ParchmentInk,
    surface = ParchmentSoft,
    onSurface = ParchmentInk,
    surfaceVariant = Color(0xFFEDE1CB),
    onSurfaceVariant = ParchmentMuted,
    outline = Color(0xFFCBB28D),
)

val LocalHeritagePalette = staticCompositionLocalOf { NightPalette }

@Composable
fun BaghChalTheme(
    language: AppLanguage = AppLanguage.ENGLISH,
    visualTheme: VisualTheme = VisualTheme.HERITAGE_NIGHT,
    content: @Composable () -> Unit,
) {
    val palette = if (visualTheme == VisualTheme.HERITAGE_NIGHT) NightPalette else ParchmentPalette
    val colorScheme = if (visualTheme == VisualTheme.HERITAGE_NIGHT) NightColorScheme else ParchmentColorScheme
    val strings = stringsFor(language)
    val typography = buildAppTypography(language)

    CompositionLocalProvider(
        LocalHeritagePalette provides palette,
        LocalAppStrings provides strings,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
