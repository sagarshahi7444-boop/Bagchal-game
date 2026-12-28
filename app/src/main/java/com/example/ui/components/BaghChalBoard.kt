package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.BoardGraph
import com.example.game.BoardState
import com.example.game.Move
import com.example.game.Piece
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.LocalHeritagePalette
import com.example.viewmodel.ActiveMoveAnimation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive traditional 5×5 Nepali Bagh Chal board rendered on carved teak wood
 * with inlaid brass Alquerque lines, lotus rosettes, smooth sliding/jumping piece animations,
 * capture bursts, hint beacons, threat rings, and trapped-tiger badges.
 */
@Composable
fun BaghChalBoard(
    board: BoardState,
    selectedIndex: Int?,
    legalTargets: Map<Int, Move>,
    trappedTigers: Set<Int>,
    threatenedGoats: Set<Int>,
    hintMove: Move?,
    showMoveGuides: Boolean,
    showThreatWarnings: Boolean,
    activeMoveAnim: ActiveMoveAnimation?,
    captureBurstIndex: Int?,
    captureBurstId: Long,
    interactive: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHeritagePalette.current
    val strings = LocalAppStrings.current
    val woodPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_board_wood) else null

    val infinite = rememberInfiniteTransition(label = "board_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val rotatePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hint_rot",
    )

    // Slide / jump animation progress for the most recent move
    val moveProgress = remember { Animatable(1f) }
    LaunchedEffect(activeMoveAnim?.id) {
        if (activeMoveAnim != null) {
            moveProgress.snapTo(0f)
            val duration = if (activeMoveAnim.move.isCapture) 380 else if (activeMoveAnim.move.isPlacement) 260 else 250
            moveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
            )
        }
    }

    // Capture ember burst animation
    val burstProgress = remember { Animatable(1f) }
    LaunchedEffect(captureBurstId) {
        if (captureBurstIndex != null && captureBurstId > 0L) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("bagh_chal_board")
            .semantics { contentDescription = strings.boardCd }
            .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black, spotColor = Color.Black)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(palette.boardFrameInner, palette.boardFrameOuter, palette.boardFrameInner),
                ),
            )
            .border(2.dp, palette.gold.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
            .padding(11.dp),
    ) {
        // Decorative inner brass bevel trim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .border(1.2.dp, palette.goldBright.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        ) {
            // Generated carved Nepali teak wood grain slab
            AsyncImage(
                model = R.drawable.img_board_wood,
                contentDescription = null,
                placeholder = woodPreview,
                error = woodPreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Warm varnish vignette overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Transparent, palette.boardWoodOverlay, Color(0x55120803)),
                        ),
                    ),
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
            ) {
                val boardSide = maxWidth
                val density = LocalDensity.current
                val boardPx = with(density) { boardSide.toPx() }
                val insetRatio = 0.095f
                val gridOriginPx = boardPx * insetRatio
                val gridSpanPx = boardPx * (1f - insetRatio * 2f)
                val stepPx = gridSpanPx / (BoardGraph.SIZE - 1)
                val pieceDp = (boardSide * 0.165f).coerceIn(36.dp, 72.dp)
                val piecePx = with(density) { pieceDp.toPx() }

                fun centerOf(index: Int): Offset {
                    val r = BoardGraph.rowOf(index)
                    val c = BoardGraph.colOf(index)
                    return Offset(
                        x = gridOriginPx + c * stepPx,
                        y = gridOriginPx + r * stepPx,
                    )
                }

                // 1) Inlaid brass board lines, rosettes, last move, capture arcs & particles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lineWidth = (stepPx * 0.048f).coerceIn(2.6f, 6.5f)
                    val shadowWidth = lineWidth + 3.2f

                    // Subtle recessed groove shadow
                    for ((u, v) in BoardGraph.edges) {
                        val p1 = centerOf(u)
                        val p2 = centerOf(v)
                        drawLine(
                            color = palette.boardLineShadow.copy(alpha = 0.65f),
                            start = p1 + Offset(1.5f, 2f),
                            end = p2 + Offset(1.5f, 2f),
                            strokeWidth = shadowWidth,
                            cap = StrokeCap.Round,
                        )
                    }

                    // Burnished brass inlaid lines
                    for ((u, v) in BoardGraph.edges) {
                        val p1 = centerOf(u)
                        val p2 = centerOf(v)
                        drawLine(
                            color = palette.boardLine.copy(alpha = 0.88f),
                            start = p1,
                            end = p2,
                            strokeWidth = lineWidth,
                            cap = StrokeCap.Round,
                        )
                    }

                    // Outer inlaid double border frame
                    val tl = centerOf(0)
                    val br = centerOf(24)
                    val pad = stepPx * 0.18f
                    drawRoundRect(
                        color = palette.boardLine.copy(alpha = 0.35f),
                        topLeft = Offset(tl.x - pad, tl.y - pad),
                        size = androidx.compose.ui.geometry.Size(br.x - tl.x + pad * 2, br.y - tl.y + pad * 2),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f),
                        style = Stroke(width = 1.8f),
                    )

                    // Intersection brass medallions & strategic lotus rosettes
                    for (idx in 0 until BoardGraph.CELLS) {
                        val center = centerOf(idx)
                        val isRosette = idx in BoardGraph.rosetteIndices
                        if (isRosette) {
                            val outerR = stepPx * 0.155f
                            val petals = 8
                            for (p in 0 until petals) {
                                val ang = (p * 2.0 * PI) / petals
                                val petalCenter = Offset(
                                    x = center.x + (cos(ang) * outerR * 0.72f).toFloat(),
                                    y = center.y + (sin(ang) * outerR * 0.72f).toFloat(),
                                )
                                drawCircle(
                                    color = palette.boardRosette.copy(alpha = 0.32f),
                                    radius = outerR * 0.32f,
                                    center = petalCenter,
                                )
                            }
                            drawCircle(
                                color = palette.boardRosette.copy(alpha = 0.65f),
                                radius = stepPx * 0.105f,
                                center = center,
                                style = Stroke(width = 2.0f),
                            )
                        }
                        drawCircle(
                            color = palette.boardLineShadow.copy(alpha = 0.65f),
                            radius = stepPx * 0.068f,
                            center = center,
                        )
                        drawCircle(
                            color = palette.boardLine.copy(alpha = 0.92f),
                            radius = stepPx * 0.048f,
                            center = center,
                        )
                    }

                    // Last move highlight trail
                    val last = board.lastMove
                    if (last != null) {
                        val toCenter = centerOf(last.to)
                        if (!last.isPlacement) {
                            val fromCenter = centerOf(last.from)
                            drawLine(
                                color = palette.goldBright.copy(alpha = 0.55f),
                                start = fromCenter,
                                end = toCenter,
                                strokeWidth = lineWidth * 1.9f,
                                cap = StrokeCap.Round,
                            )
                            drawCircle(
                                color = palette.goldBright.copy(alpha = 0.35f),
                                radius = stepPx * 0.18f,
                                center = fromCenter,
                                style = Stroke(width = 2.5f),
                            )
                        }
                        drawCircle(
                            color = palette.goldBright.copy(alpha = 0.42f),
                            radius = stepPx * 0.34f,
                            center = toCenter,
                            style = Stroke(width = 3.0f),
                        )
                    }

                    // Hint arc beacon
                    if (hintMove != null) {
                        val toCenter = centerOf(hintMove.to)
                        if (!hintMove.isPlacement) {
                            val fromCenter = centerOf(hintMove.from)
                            drawLine(
                                color = palette.jade.copy(alpha = 0.78f * pulse),
                                start = fromCenter,
                                end = toCenter,
                                strokeWidth = 6f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), -rotatePhase / 4f),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(
                                color = palette.jade.copy(alpha = 0.65f * pulse),
                                radius = stepPx * 0.37f,
                                center = fromCenter,
                                style = Stroke(width = 4f),
                            )
                        }
                        drawCircle(
                            color = palette.jade.copy(alpha = 0.25f * pulse),
                            radius = stepPx * 0.32f,
                            center = toCenter,
                        )
                        drawCircle(
                            color = palette.jade.copy(alpha = 0.9f * pulse),
                            radius = stepPx * 0.24f,
                            center = toCenter,
                            style = Stroke(width = 4f),
                        )
                    }

                    // Capture jump arcs when a tiger with capture moves is selected
                    if (showMoveGuides && selectedIndex != null) {
                        val selCenter = centerOf(selectedIndex)
                        legalTargets.values.forEach { move ->
                            if (move.isCapture) {
                                val targetCenter = centerOf(move.to)
                                val mid = Offset(
                                    x = (selCenter.x + targetCenter.x) / 2f,
                                    y = (selCenter.y + targetCenter.y) / 2f - stepPx * 0.28f,
                                )
                                val arc = Path().apply {
                                    moveTo(selCenter.x, selCenter.y)
                                    quadraticTo(mid.x, mid.y, targetCenter.x, targetCenter.y)
                                }
                                drawPath(
                                    path = arc,
                                    color = palette.crimsonBright.copy(alpha = 0.85f * pulse),
                                    style = Stroke(
                                        width = 5f,
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                                    ),
                                )
                            }
                        }
                    }

                    // Threatened goat subtle warning rings
                    if (showThreatWarnings && !board.isGameOver) {
                        threatenedGoats.forEach { idx ->
                            val c = centerOf(idx)
                            drawCircle(
                                color = palette.crimsonBright.copy(alpha = 0.58f * pulse),
                                radius = stepPx * 0.365f,
                                center = c,
                                style = Stroke(width = 3.5f),
                            )
                        }
                    }

                    // Selected piece glowing brass ring
                    if (selectedIndex != null) {
                        val sc = centerOf(selectedIndex)
                        drawCircle(
                            color = palette.goldBright.copy(alpha = 0.28f * pulse),
                            radius = stepPx * 0.44f,
                            center = sc,
                        )
                        drawCircle(
                            color = palette.goldBright,
                            radius = stepPx * 0.39f,
                            center = sc,
                            style = Stroke(width = 4.5f),
                        )
                    }

                    // Valid destination markers
                    if (showMoveGuides) {
                        legalTargets.forEach { (destIdx, move) ->
                            val c = centerOf(destIdx)
                            if (move.isCapture) {
                                drawCircle(
                                    color = palette.crimsonBright.copy(alpha = 0.32f * pulse),
                                    radius = stepPx * 0.25f,
                                    center = c,
                                )
                                drawCircle(
                                    color = palette.crimsonBright.copy(alpha = 0.95f),
                                    radius = stepPx * 0.14f,
                                    center = c,
                                )
                                drawCircle(
                                    color = Color(0xFFFFE5BE),
                                    radius = stepPx * 0.06f,
                                    center = c,
                                )
                            } else {
                                drawCircle(
                                    color = palette.jade.copy(alpha = 0.28f * pulse),
                                    radius = stepPx * 0.22f,
                                    center = c,
                                )
                                drawCircle(
                                    color = palette.jade.copy(alpha = 0.95f),
                                    radius = stepPx * 0.11f,
                                    center = c,
                                )
                            }
                        }
                    }

                    // Capture ember burst particles
                    val bp = burstProgress.value
                    if (captureBurstIndex != null && bp < 1f) {
                        val origin = centerOf(captureBurstIndex)
                        val ringRadius = stepPx * (0.18f + bp * 0.55f)
                        drawCircle(
                            color = palette.crimsonBright.copy(alpha = (1f - bp) * 0.85f),
                            radius = ringRadius,
                            center = origin,
                            style = Stroke(width = (1f - bp) * 8f),
                        )
                        val sparkCount = 10
                        for (i in 0 until sparkCount) {
                            val angle = (i * 2.0 * PI) / sparkCount + 0.3
                            val dist = stepPx * (0.12f + bp * 0.58f)
                            val sparkPos = Offset(
                                x = origin.x + (cos(angle) * dist).toFloat(),
                                y = origin.y + (sin(angle) * dist).toFloat(),
                            )
                            val col = if (i % 2 == 0) palette.goldBright else palette.crimsonBright
                            drawCircle(
                                color = col.copy(alpha = (1f - bp).coerceIn(0f, 1f)),
                                radius = (1f - bp) * 7f + 2f,
                                center = sparkPos,
                            )
                        }
                    }
                }

                // 2) Static pieces (skipping the destination currently mid-flight in animation)
                val animatingMove = activeMoveAnim?.takeIf { moveProgress.value < 0.999f }
                for (idx in 0 until BoardGraph.CELLS) {
                    val piece = board.pieceAt(idx)
                    if (piece == Piece.EMPTY) continue
                    if (animatingMove != null && animatingMove.move.to == idx) continue

                    val center = centerOf(idx)
                    val isSelected = selectedIndex == idx
                    val isTrapped = piece == Piece.TIGER && idx in trappedTigers
                    val isThreatened = showThreatWarnings && !board.isGameOver && piece == Piece.GOAT && idx in threatenedGoats

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (center.x - piecePx / 2f).roundToInt(),
                                    y = (center.y - piecePx / 2f).roundToInt(),
                                )
                            }
                            .size(pieceDp)
                            .scale(if (isSelected) 1.09f else 1.0f),
                        contentAlignment = Alignment.Center,
                    ) {
                        PieceMedallion(
                            piece = piece,
                            size = pieceDp,
                            contentDescription = if (piece == Piece.TIGER) strings.tiger else strings.goat,
                            ringColor = when {
                                isSelected -> palette.goldBright
                                isTrapped -> palette.jade
                                isThreatened -> palette.crimsonBright
                                piece == Piece.TIGER -> palette.goldBright
                                else -> Color(0xFFEBDDC0)
                            },
                            ringWidth = if (isSelected || isTrapped || isThreatened) 3.dp else 1.8.dp,
                        )
                        if (isTrapped) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF172C24))
                                    .border(1.dp, palette.jade, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = strings.trapped,
                                    tint = palette.jade,
                                    modifier = Modifier.size(10.dp),
                                )
                            }
                        }
                    }
                }

                // 3) Mid-flight animated piece (smooth slide / parabolic jump / placement drop-in)
                if (animatingMove != null) {
                    val t = moveProgress.value
                    val toCenter = centerOf(animatingMove.move.to)
                    val pos: Offset
                    val flightScale: Float
                    val flightAlpha: Float

                    if (animatingMove.move.isPlacement) {
                        pos = toCenter
                        flightScale = 1.38f - 0.38f * t
                        flightAlpha = (0.3f + 0.7f * t).coerceIn(0f, 1f)
                    } else {
                        val fromCenter = centerOf(animatingMove.move.from)
                        val arcHeight = if (animatingMove.move.isCapture) stepPx * 0.42f else stepPx * 0.14f
                        val lift = sin(t * PI).toFloat()
                        pos = Offset(
                            x = fromCenter.x + (toCenter.x - fromCenter.x) * t,
                            y = fromCenter.y + (toCenter.y - fromCenter.y) * t - lift * arcHeight,
                        )
                        flightScale = 1f + lift * if (animatingMove.move.isCapture) 0.24f else 0.12f
                        flightAlpha = 1f
                    }

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (pos.x - piecePx / 2f).roundToInt(),
                                    y = (pos.y - piecePx / 2f).roundToInt(),
                                )
                            }
                            .size(pieceDp)
                            .scale(flightScale)
                            .alpha(flightAlpha),
                        contentAlignment = Alignment.Center,
                    ) {
                        PieceMedallion(
                            piece = animatingMove.piece,
                            size = pieceDp,
                            contentDescription = null,
                            ringColor = if (animatingMove.move.isCapture) palette.crimsonBright else palette.goldBright,
                            ringWidth = 2.6.dp,
                            elevated = true,
                        )
                    }
                }

                // 4) Responsive invisible touch targets spanning every intersection cleanly
                val hitSideDp = (boardSide / 5f).coerceAtLeast(48.dp)
                val hitPx = with(density) { hitSideDp.toPx() }
                for (idx in 0 until BoardGraph.CELLS) {
                    val center = centerOf(idx)
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (center.x - hitPx / 2f).roundToInt(),
                                    y = (center.y - hitPx / 2f).roundToInt(),
                                )
                            }
                            .size(hitSideDp)
                            .testTag("board_cell_$idx")
                            .clickable(
                                enabled = interactive,
                                indication = null,
                                interactionSource = remember(idx) { MutableInteractionSource() },
                                onClick = { onCellClick(idx) },
                            ),
                    )
                }
            }
        }
    }
}
