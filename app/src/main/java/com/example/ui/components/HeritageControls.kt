package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.game.Piece
import com.example.ui.theme.LocalHeritagePalette

@Composable
fun PieceMedallion(
    piece: Piece,
    size: Dp,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    ringColor: Color? = null,
    ringWidth: Dp = 2.dp,
    elevated: Boolean = true,
) {
    val palette = LocalHeritagePalette.current
    val drawableRes = if (piece == Piece.TIGER) R.drawable.img_tiger_emblem else R.drawable.img_goat_emblem
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val borderColor = ringColor ?: if (piece == Piece.TIGER) palette.goldBright else Color(0xFFE7D8BC)

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (elevated) {
                    Modifier.shadow(
                        elevation = (size.value * 0.14f).dp.coerceIn(3.dp, 12.dp),
                        shape = CircleShape,
                        clip = false,
                        ambientColor = Color.Black,
                        spotColor = Color.Black,
                    )
                } else Modifier,
            )
            .clip(CircleShape)
            .border(ringWidth, borderColor, CircleShape)
            .background(if (piece == Piece.TIGER) Color(0xFF28150D) else Color(0xFFF3E8D3)),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun LanguageSwitchPill(
    language: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceGlass,
        border = BorderStroke(1.dp, palette.borderBrass),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            LanguageChipOption(
                label = "EN",
                selected = language == AppLanguage.ENGLISH,
                onClick = { onSelect(AppLanguage.ENGLISH) },
                testTag = "lang_en_button",
            )
            LanguageChipOption(
                label = "ने",
                selected = language == AppLanguage.NEPALI,
                onClick = { onSelect(AppLanguage.NEPALI) },
                testTag = "lang_ne_button",
            )
        }
    }
}

@Composable
private fun LanguageChipOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = LocalHeritagePalette.current
    val bgBrush = if (selected) {
        Brush.horizontalGradient(listOf(palette.crimson, palette.crimsonBright))
    } else {
        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    Box(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .clickable(onClick = onClick)
            .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color(0xFFFFF8EC) else palette.textSecondary,
        )
    }
}

@Composable
fun HeritagePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    isGoldAccent: Boolean = false,
    enabled: Boolean = true,
) {
    val palette = LocalHeritagePalette.current
    val shape = RoundedCornerShape(18.dp)
    val gradient = when {
        !enabled -> Brush.horizontalGradient(listOf(palette.surfaceStrong, palette.surfaceStrong))
        isGoldAccent -> Brush.horizontalGradient(listOf(Color(0xFFB57C1E), palette.goldBright, Color(0xFFB57C1E)))
        else -> Brush.horizontalGradient(listOf(Color(0xFF8E1B16), palette.crimsonBright, Color(0xFF9F221C)))
    }
    val contentColor = when {
        !enabled -> palette.textSecondary
        isGoldAccent -> Color(0xFF1F120A)
        else -> Color(0xFFFFF6E8)
    }
    val strokeColor = if (isGoldAccent) Color(0xFFFFE59E) else palette.gold.copy(alpha = 0.72f)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .shadow(if (enabled) 10.dp else 0.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(gradient)
            .border(1.2.dp, if (enabled) strokeColor else palette.borderSubtle, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(12.dp))
            }
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = if (subtitle != null) Alignment.Start else Alignment.CenterHorizontally,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
fun HeritageSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    val palette = LocalHeritagePalette.current
    val shape = RoundedCornerShape(18.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 54.dp)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = palette.surfaceGlass,
        border = BorderStroke(1.dp, if (enabled) palette.borderBrass else palette.borderSubtle),
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) palette.goldBright else palette.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
            }
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = if (subtitle != null) Alignment.Start else Alignment.CenterHorizontally,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (enabled) palette.textPrimary else palette.textSecondary,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun HeritageCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    Surface(
        modifier = modifier,
        shape = shape,
        color = palette.surfaceGlass,
        border = BorderStroke(1.dp, borderColor ?: palette.borderBrass.copy(alpha = 0.65f)),
        tonalElevation = 4.dp,
    ) {
        content()
    }
}

@Composable
fun CaptureSlotsRow(
    capturedCount: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(5) { idx ->
            val filled = idx < capturedCount
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (filled) palette.crimsonBright else Color.Black.copy(alpha = 0.25f),
                    )
                    .border(
                        width = 1.dp,
                        color = if (filled) palette.goldBright else palette.borderSubtle,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (filled) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFEBC2)),
                    )
                }
            }
        }
    }
}

@Composable
fun TrappedTigersRow(
    trappedCount: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(4) { idx ->
            val trapped = idx < trappedCount
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(
                        if (trapped) palette.jade.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.22f),
                    )
                    .border(
                        width = 1.dp,
                        color = if (trapped) palette.jade else palette.gold.copy(alpha = 0.55f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (trapped) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.jade,
                        modifier = Modifier.size(10.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(palette.goldBright),
                    )
                }
            }
        }
    }
}

@Composable
fun HeritageIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    active: Boolean = false,
) {
    val palette = LocalHeritagePalette.current
    Surface(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (active) palette.crimson.copy(alpha = 0.85f) else palette.surfaceGlass,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) palette.goldBright else palette.borderBrass.copy(alpha = 0.7f),
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint ?: if (active) Color(0xFFFFF5E0) else palette.goldBright,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
