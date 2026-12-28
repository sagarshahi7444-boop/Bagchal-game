package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.ui.components.HeritageCard
import com.example.ui.components.HeritagePrimaryButton
import com.example.ui.theme.LocalHeritagePalette

@Composable
fun HowToPlayOverlay(
    onClose: () -> Unit,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current

    BackHandler(onBack = onClose)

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 10.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.howToPlay,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.goldBright,
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("rules_close_button"),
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
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RuleSectionCard(title = strings.ruleIntroTitle, body = strings.ruleIntroBody)

                    RuleSectionCard(title = strings.ruleSetupTitle, body = strings.ruleSetupBody) {
                        MiniSetupDiagram(modifier = Modifier.size(104.dp))
                    }

                    RuleSectionCard(title = strings.rulePlacementTitle, body = strings.rulePlacementBody)

                    RuleSectionCard(title = strings.ruleCaptureTitle, body = strings.ruleCaptureBody) {
                        MiniCaptureDiagram(modifier = Modifier.size(width = 148.dp, height = 74.dp))
                    }

                    RuleSectionCard(title = strings.ruleWinTitle, body = strings.ruleWinBody)

                    HeritageCard(
                        shape = RoundedCornerShape(18.dp),
                        borderColor = palette.jade.copy(alpha = 0.6f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = strings.ruleTipsTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.jade,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.ruleTipsBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    HeritagePrimaryButton(
                        text = strings.close,
                        isGoldAccent = true,
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleSectionCard(
    title: String,
    body: String,
    diagram: (@Composable () -> Unit)? = null,
) {
    val palette = LocalHeritagePalette.current
    HeritageCard(shape = RoundedCornerShape(18.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.goldBright,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                )
            }
            if (diagram != null) diagram()
        }
    }
}

@Composable
private fun MiniSetupDiagram(modifier: Modifier = Modifier) {
    val palette = LocalHeritagePalette.current
    Canvas(modifier = modifier) {
        val pad = 12f
        val span = size.width - pad * 2
        val step = span / 4f
        val lineCol = palette.gold.copy(alpha = 0.72f)
        for (i in 0..4) {
            drawLine(lineCol, Offset(pad, pad + i * step), Offset(pad + span, pad + i * step), 2.2f)
            drawLine(lineCol, Offset(pad + i * step, pad), Offset(pad + i * step, pad + span), 2.2f)
        }
        drawLine(lineCol, Offset(pad, pad), Offset(pad + span, pad + span), 2.2f)
        drawLine(lineCol, Offset(pad + span, pad), Offset(pad, pad + span), 2.2f)
        val mid = pad + span / 2f
        drawLine(lineCol, Offset(mid, pad), Offset(pad, mid), 2f)
        drawLine(lineCol, Offset(pad, mid), Offset(mid, pad + span), 2f)
        drawLine(lineCol, Offset(mid, pad + span), Offset(pad + span, mid), 2f)
        drawLine(lineCol, Offset(pad + span, mid), Offset(mid, pad), 2f)

        val corners = listOf(
            Offset(pad, pad),
            Offset(pad + span, pad),
            Offset(pad, pad + span),
            Offset(pad + span, pad + span),
        )
        corners.forEach {
            drawCircle(palette.crimsonBright, 9f, it)
            drawCircle(palette.goldBright, 9f, it, style = Stroke(2f))
        }
    }
}

@Composable
private fun MiniCaptureDiagram(modifier: Modifier = Modifier) {
    val palette = LocalHeritagePalette.current
    Canvas(modifier = modifier) {
        val y = size.height * 0.66f
        val x1 = size.width * 0.14f
        val x2 = size.width * 0.50f
        val x3 = size.width * 0.86f
        drawLine(palette.gold.copy(alpha = 0.75f), Offset(x1, y), Offset(x3, y), 3f, StrokeCap.Round)

        // Jump arc
        val arc = Path().apply {
            moveTo(x1, y)
            quadraticTo(x2, size.height * 0.08f, x3, y)
        }
        drawPath(
            arc,
            palette.crimsonBright,
            style = Stroke(3.5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
        )
        // Tiger start
        drawCircle(palette.crimsonBright, 12f, Offset(x1, y))
        drawCircle(palette.goldBright, 12f, Offset(x1, y), style = Stroke(2.2f))
        // Goat jumped
        drawCircle(Color(0xFFF3E8D3), 11f, Offset(x2, y))
        drawCircle(palette.crimsonBright, 14f, Offset(x2, y), style = Stroke(2f))
        // Landing empty target
        drawCircle(palette.jade.copy(alpha = 0.35f), 11f, Offset(x3, y))
        drawCircle(palette.jade, 6f, Offset(x3, y))
    }
}
