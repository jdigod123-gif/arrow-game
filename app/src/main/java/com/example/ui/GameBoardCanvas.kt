package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ArrowPiece
import com.example.game.ArrowSkinId
import com.example.game.Direction
import com.example.game.GameOutcome
import com.example.game.GameThemeId
import com.example.ui.theme.ArrowEscapePalette
import com.example.ui.theme.LocalArrowPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameBoardCanvas(
    state: GameUiState,
    onArrowTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArrowPalette.current
    val currentState by rememberUpdatedState(state)
    val currentOnArrowTap by rememberUpdatedState(onArrowTap)

    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    var frameNanos by remember { mutableLongStateOf(System.nanoTime()) }
    var victoryStartNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state.boardResetToken) {
        zoom = 1f
        panOffset = Offset.Zero
        victoryStartNanos = 0L
    }

    LaunchedEffect(state.outcome) {
        if (state.outcome == GameOutcome.WON) {
            victoryStartNanos = System.nanoTime()
        }
    }

    val needsAnimationLoop = state.exitingArrows.isNotEmpty() ||
        state.blockedAnim != null ||
        state.hintArrowId != null ||
        state.floatingCallouts.isNotEmpty() ||
        state.burstParticles.isNotEmpty() ||
        state.confettiPieces.isNotEmpty() ||
        state.comboCount >= 5

    LaunchedEffect(needsAnimationLoop) {
        if (!needsAnimationLoop) {
            frameNanos = System.nanoTime()
            return@LaunchedEffect
        }
        while (true) {
            withFrameNanos { now ->
                frameNanos = now
            }
        }
    }

    val paperSpecks = remember {
        val rng = Random(4207)
        List(95) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.6f + rng.nextFloat() * 1.1f)
        }
    }

    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_board_canvas")
                .pointerInput(state.boardResetToken) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val firstDown = awaitFirstDown(requireUnconsumed = false)
                        val downPos = firstDown.position
                        var moved = false
                        var multiTouched = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val activePointers = event.changes.filter { it.pressed }
                            if (activePointers.isEmpty()) {
                                if (!moved && !multiTouched) {
                                    val hitId = hitTestArrow(
                                        tapPosition = downPos,
                                        canvasSize = canvasSize,
                                        cols = currentState.level.cols,
                                        rows = currentState.level.rows,
                                        arrows = currentState.activeArrows,
                                        zoom = zoom,
                                        panOffset = panOffset
                                    )
                                    if (hitId != null) {
                                        currentOnArrowTap(hitId)
                                    }
                                }
                                break
                            }

                            if (activePointers.size >= 2) {
                                multiTouched = true
                                moved = true
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                zoom = (zoom * zoomChange).coerceIn(0.8f, 5.5f)
                                val maxPanX = canvasSize.width * 0.62f * zoom
                                val maxPanY = canvasSize.height * 0.62f * zoom
                                panOffset = Offset(
                                    x = (panOffset.x + panChange.x).coerceIn(-maxPanX, maxPanX),
                                    y = (panOffset.y + panChange.y).coerceIn(-maxPanY, maxPanY)
                                )
                                event.changes.forEach { it.consume() }
                            } else {
                                val change = activePointers.first()
                                val totalDrag = (change.position - downPos).getDistance()
                                if (totalDrag > touchSlop) {
                                    moved = true
                                }
                                if (moved) {
                                    val delta = change.position - change.previousPosition
                                    val maxPanX = canvasSize.width * 0.62f * zoom
                                    val maxPanY = canvasSize.height * 0.62f * zoom
                                    panOffset = Offset(
                                        x = (panOffset.x + delta.x).coerceIn(-maxPanX, maxPanX),
                                        y = (panOffset.y + delta.y).coerceIn(-maxPanY, maxPanY)
                                    )
                                    change.consume()
                                }
                            }
                        }
                    }
                }
        ) {
            canvasSize = size
            val now = frameNanos
            val cols = state.level.cols
            val rows = state.level.rows

            // 1. Clean Seamless Theme Background (no round circles in between)
            drawThemeBackground(
                palette = palette,
                paperSpecks = paperSpecks,
                comboCount = state.comboCount,
                timeNanos = now
            )

            // 2. Responsive centered grid transform (generous framing for dense 13x13..24x24 boards)
            val metrics = computeBoardMetrics(size, cols, rows, zoom, panOffset)
            val cellSize = metrics.cellSize
            val skin = state.progress.activeSkin

            // 3. Draw exiting arrows (snake-like path-following off-screen slide + sleek trail)
            for (exiting in state.exitingArrows) {
                val elapsedSec = ((now - exiting.startTimeNanos) / 1_000_000_000.0).toFloat()
                if (elapsedSec in 0f..0.72f) {
                    drawExitingArrow(
                        arrow = exiting.arrow,
                        elapsedSec = elapsedSec,
                        metrics = metrics,
                        canvasSize = size,
                        palette = palette,
                        skin = skin
                    )
                }
            }

            // 4. Draw active arrows (crisp razor-sharp 90-degree architectural lines matching references!)
            val blocked = state.blockedAnim
            val markedBlocked = state.markedBlockedArrowIds
            var deferredHintArrow: ArrowPiece? = null

            for (arrow in state.activeArrows) {
                val isBlockedTarget = blocked != null && blocked.arrowId == arrow.id
                val isHintTarget = state.hintArrowId == arrow.id

                if (isHintTarget) {
                    deferredHintArrow = arrow
                    continue
                }

                if (isBlockedTarget && blocked != null) {
                    val elapsedSec = ((now - blocked.startTimeNanos) / 1_000_000_000.0).toFloat()
                        .coerceAtLeast(0f)
                    drawBlockedArrow(
                        arrow = arrow,
                        elapsedSec = elapsedSec,
                        impactCells = blocked.impactDistanceCells,
                        metrics = metrics,
                        palette = palette,
                        skin = skin
                    )
                } else {
                    val baseColor = if (arrow.id in markedBlocked) {
                        palette.blockedCrimson
                    } else {
                        palette.arrowColors[arrow.colorVariant % palette.arrowColors.size]
                    }
                    val pts = buildStraightArrowPolyline(arrow, metrics)
                    drawStyledArrow(
                        points = pts,
                        headDirection = arrow.direction,
                        color = baseColor,
                        cellSize = cellSize,
                        skin = skin,
                        alpha = 1f,
                        isDarkTheme = palette.isDark
                    )
                }
            }

            // Draw hinted arrow on top with signature electric-blue hollow-core outline (like Reference Image 1!)
            if (deferredHintArrow != null) {
                val pulse = 0.5f + 0.5f * sin((now / 1_000_000.0) * 0.018).toFloat()
                drawReferenceHintArrow(
                    arrow = deferredHintArrow,
                    pulse = pulse,
                    metrics = metrics,
                    hintColor = palette.hintElectricBlue,
                    innerColor = if (palette.isDark) palette.canvasBgStart else Color.White
                )
            }

            // 5. Burst particles
            for (p in state.burstParticles) {
                val ageMs = (now - p.createdAtNanos) / 1_000_000f
                if (ageMs in 0f..p.lifetimeMs) {
                    val t = ageMs / p.lifetimeMs
                    val inv = 1f - t
                    val px = metrics.gridToScreen(
                        p.startX + p.vx * (ageMs / 1000f),
                        p.startY + p.vy * (ageMs / 1000f)
                    )
                    drawCircle(
                        color = Color(p.colorArgb.toInt()).copy(alpha = inv * inv),
                        radius = p.radius * (0.4f + 0.6f * inv),
                        center = px
                    )
                }
            }

            // 6. Floating "+10" and streak micro-badges
            for (callout in state.floatingCallouts) {
                val ageMs = (now - callout.createdAtNanos) / 1_000_000f
                val maxMs = if (callout.isComboBadge) 1050f else 750f
                if (ageMs in 0f..maxMs) {
                    val t = (ageMs / maxMs).coerceIn(0f, 1f)
                    val risePx = (if (callout.isComboBadge) 54.dp.toPx() else 36.dp.toPx()) * (1f - (1f - t) * (1f - t))
                    val alpha = if (t < 0.2f) t / 0.2f else ((1f - t) / 0.8f).coerceIn(0f, 1f)
                    val pos = metrics.gridToScreen(callout.gridX, callout.gridY) - Offset(0f, risePx)

                    if (callout.isComboBadge) {
                        val pillW = (callout.text.length * 8.5f + 24f).dp.toPx()
                        val pillH = 25.dp.toPx()
                        drawRoundRect(
                            color = palette.comboGlow.copy(alpha = alpha * 0.92f),
                            topLeft = Offset(pos.x - pillW / 2f, pos.y - pillH / 2f),
                            size = Size(pillW, pillH),
                            cornerRadius = CornerRadius(pillH / 2f, pillH / 2f)
                        )
                        textPaint.color = Color.White.copy(alpha = alpha).toArgb()
                        textPaint.textSize = 11.5.dp.toPx()
                        drawContext.canvas.nativeCanvas.drawText(
                            callout.text,
                            pos.x,
                            pos.y + 4.dp.toPx(),
                            textPaint
                        )
                    } else {
                        textPaint.color = palette.onSurface.copy(alpha = alpha).toArgb()
                        textPaint.textSize = 12.5.dp.toPx()
                        drawContext.canvas.nativeCanvas.drawText(
                            callout.text,
                            pos.x,
                            pos.y,
                            textPaint
                        )
                    }
                }
            }

            // 7. Celebratory 60fps confetti wave on victory
            if (state.confettiPieces.isNotEmpty() && victoryStartNanos > 0L) {
                val sec = ((now - victoryStartNanos) / 1_000_000_000.0).toFloat().coerceAtLeast(0f)
                if (sec < 5.0f) {
                    val fadeOut = if (sec > 3.6f) ((5.0f - sec) / 1.4f).coerceIn(0f, 1f) else 1f
                    for (c in state.confettiPieces) {
                        val cy = (c.startYFraction + c.speedY * sec) * size.height
                        if (cy in -40f..(size.height + 40f)) {
                            val cx = (c.xFraction + sin(sec * 3f + c.phase) * 0.035f + c.driftX * sec) * size.width
                            val rot = c.rotationSpeed * sec
                            val w = c.widthDp.dp.toPx()
                            val h = c.heightDp.dp.toPx()
                            rotate(degrees = rot, pivot = Offset(cx, cy)) {
                                drawRoundRect(
                                    color = Color(c.colorArgb.toInt()).copy(alpha = fadeOut),
                                    topLeft = Offset(cx - w / 2f, cy - h / 2f),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                        }
                    }
                }
            }
        }

        val isTransformed = abs(zoom - 1f) > 0.06f || panOffset.getDistance() > 28f
        AnimatedVisibility(
            visible = isTransformed,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.hudSurfaceElevated)
                    .border(1.dp, palette.hudBorder, CircleShape)
                    .clickable {
                        zoom = 1f
                        panOffset = Offset.Zero
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("recenter_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = stringResource(R.string.cd_recenter),
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Center",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onSurface
                )
            }
        }
    }
}

private data class BoardMetrics(
    val cellSize: Float,
    val originX: Float,
    val originY: Float
) {
    fun gridToScreen(gx: Float, gy: Float): Offset =
        Offset(originX + gx * cellSize, originY + gy * cellSize)

    fun screenToGrid(pos: Offset): Offset =
        Offset((pos.x - originX) / cellSize, (pos.y - originY) / cellSize)
}

private fun computeBoardMetrics(
    canvasSize: Size,
    cols: Int,
    rows: Int,
    zoom: Float,
    panOffset: Offset
): BoardMetrics {
    if (canvasSize.width <= 0f || canvasSize.height <= 0f) {
        return BoardMetrics(42f, 0f, 0f)
    }
    val horizontalPad = 0.94f
    val verticalPad = 0.76f
    val baseCell = min(
        (canvasSize.width * horizontalPad) / cols.coerceAtLeast(1),
        (canvasSize.height * verticalPad) / rows.coerceAtLeast(1)
    ).coerceIn(7f, 72f)

    val cellSize = baseCell * zoom
    val boardW = cols * cellSize
    val boardH = rows * cellSize
    val originX = (canvasSize.width - boardW) / 2f + panOffset.x
    val originY = (canvasSize.height - boardH) / 2f + panOffset.y
    return BoardMetrics(cellSize, originX, originY)
}

private fun hitTestArrow(
    tapPosition: Offset,
    canvasSize: Size,
    cols: Int,
    rows: Int,
    arrows: List<ArrowPiece>,
    zoom: Float,
    panOffset: Offset
): Int? {
    if (arrows.isEmpty() || canvasSize.width <= 0f) return null
    val metrics = computeBoardMetrics(canvasSize, cols, rows, zoom, panOffset)
    val gridTap = metrics.screenToGrid(tapPosition)

    var bestId: Int? = null
    // Precise threshold so closely packed parallel lanes pick the exact arrow tapped
    var bestDist = 0.56f

    for (arrow in arrows) {
        val cells = arrow.cells
        if (cells.isEmpty()) continue
        var minArrowDist = Float.MAX_VALUE

        for (i in 0 until cells.lastIndex) {
            val ax = cells[i].col + 0.5f
            val ay = cells[i].row + 0.5f
            val bx = cells[i + 1].col + 0.5f
            val by = cells[i + 1].row + 0.5f
            val d = pointToSegmentDistance(gridTap.x, gridTap.y, ax, ay, bx, by)
            if (d < minArrowDist) minArrowDist = d
        }
        val hx = arrow.head.col + 0.5f
        val hy = arrow.head.row + 0.5f
        val tipDist = pointToSegmentDistance(
            gridTap.x,
            gridTap.y,
            hx,
            hy,
            hx + arrow.direction.dx * 0.36f,
            hy + arrow.direction.dy * 0.36f
        )
        if (tipDist < minArrowDist) minArrowDist = tipDist

        if (minArrowDist < bestDist) {
            bestDist = minArrowDist
            bestId = arrow.id
        }
    }
    return bestId
}

private fun pointToSegmentDistance(
    px: Float,
    py: Float,
    ax: Float,
    ay: Float,
    bx: Float,
    by: Float
): Float {
    val dx = bx - ax
    val dy = by - ay
    val lenSq = dx * dx + dy * dy
    if (lenSq < 1e-6f) return hypot(px - ax, py - ay)
    val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
    val projX = ax + t * dx
    val projY = ay + t * dy
    return hypot(px - projX, py - projY)
}

/**
 * Builds a strictly orthogonal, razor-straight polyline where:
 * - Every segment is 100% horizontal or vertical.
 * - Tail is crisply inset along the first segment so collinear tails never visually merge.
 * - Head extends straight along [arrow.direction] to +0.36 * cellSize inside the head cell.
 */
private fun buildStraightArrowPolyline(
    arrow: ArrowPiece,
    metrics: BoardMetrics,
    offset: Offset = Offset.Zero
): List<Offset> {
    val raw = arrow.cells.map { cell ->
        metrics.gridToScreen(cell.col + 0.5f, cell.row + 0.5f) + offset
    }.toMutableList()

    if (raw.size >= 2) {
        // Uniform tail inset along first orthogonal segment for clean separation between adjacent arrows
        val p0 = raw[0]
        val p1 = raw[1]
        val vx = p1.x - p0.x
        val vy = p1.y - p0.y
        val len = hypot(vx, vy)
        if (len > 1f) {
            val tailTrim = metrics.cellSize * 0.14f
            raw[0] = Offset(p0.x + (vx / len) * tailTrim, p0.y + (vy / len) * tailTrim)
        }

        // Extend head cleanly along arrow.direction (strictly collinear with neck -> head!)
        val headCellCenter = raw.last()
        val prevCell = arrow.cells[arrow.cells.lastIndex - 1]
        val headCell = arrow.cells.last()
        val incomingDx = headCell.col - prevCell.col
        val incomingDy = headCell.row - prevCell.row
        val tipLead = metrics.cellSize * 0.36f
        val headTip = Offset(
            headCellCenter.x + arrow.direction.dx * tipLead,
            headCellCenter.y + arrow.direction.dy * tipLead
        )

        if (incomingDx == arrow.direction.dx && incomingDy == arrow.direction.dy) {
            raw[raw.lastIndex] = headTip
        } else {
            raw.add(headTip)
        }
    }
    return raw
}

private fun DrawScope.drawThemeBackground(
    palette: ArrowEscapePalette,
    paperSpecks: List<Triple<Float, Float, Float>>,
    comboCount: Int,
    timeNanos: Long
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.canvasBgStart, palette.canvasBgEnd)
        )
    )

    if (palette.id == GameThemeId.WARM_PAPER || palette.id == GameThemeId.MATCHA_ZEN) {
        for ((fx, fy, r) in paperSpecks) {
            drawCircle(
                color = palette.canvasGrainColor,
                radius = r,
                center = Offset(fx * size.width, fy * size.height)
            )
        }
    }

    if (comboCount >= 5) {
        val pulse = 0.55f + 0.45f * sin((timeNanos / 1_000_000.0) * 0.012).toFloat()
        drawRect(
            brush = Brush.sweepGradient(
                colors = listOf(
                    palette.comboGlow.copy(alpha = 0.20f * pulse),
                    palette.secondaryAccent.copy(alpha = 0.20f * pulse),
                    palette.primaryAccent.copy(alpha = 0.16f * pulse),
                    palette.comboGlow.copy(alpha = 0.20f * pulse)
                )
            ),
            style = Stroke(width = 5.dp.toPx())
        )
    }
}

private fun DrawScope.drawExitingArrow(
    arrow: ArrowPiece,
    elapsedSec: Float,
    metrics: BoardMetrics,
    canvasSize: Size,
    palette: ArrowEscapePalette,
    skin: ArrowSkinId
) {
    val basePts = buildStraightArrowPolyline(arrow, metrics)
    if (basePts.size < 2) return

    val totalBodyLen = polylineLength(basePts)
    val escapeDist = canvasSize.maxDimension + totalBodyLen + metrics.cellSize * 3f
    val head = basePts.last()
    val exitEnd = Offset(
        head.x + arrow.direction.dx * escapeDist,
        head.y + arrow.direction.dy * escapeDist
    )
    val extendedPath = basePts + exitEnd

    val travelDist = (elapsedSec * 11f + elapsedSec * elapsedSec * 52f) * metrics.cellSize
    val activeSlice = slicePolyline(extendedPath, travelDist, travelDist + totalBodyLen)
    if (activeSlice.size < 2) return

    val baseColor = palette.arrowColors[arrow.colorVariant % palette.arrowColors.size]
    val fadeAlpha = 1f - ((elapsedSec - 0.34f) / 0.30f).coerceIn(0f, 1f)

    // Sleek fading motion trail behind the tail
    val trailStart = (travelDist - metrics.cellSize * 2.2f).coerceAtLeast(0f)
    val trailSlice = slicePolyline(extendedPath, trailStart, travelDist)
    if (trailSlice.size >= 2) {
        val trailPath = buildPath(trailSlice)
        drawPath(
            path = trailPath,
            color = baseColor.copy(alpha = 0.18f * fadeAlpha),
            style = Stroke(
                width = (metrics.cellSize * 0.12f).coerceIn(1.5f, 4.2f),
                cap = StrokeCap.Butt,
                join = StrokeJoin.Miter,
                miter = 6f
            )
        )
    }

    drawStyledArrow(
        points = activeSlice,
        headDirection = arrow.direction,
        color = baseColor,
        cellSize = metrics.cellSize,
        skin = skin,
        alpha = fadeAlpha,
        isDarkTheme = palette.isDark
    )
}

private fun DrawScope.drawBlockedArrow(
    arrow: ArrowPiece,
    elapsedSec: Float,
    impactCells: Float,
    metrics: BoardMetrics,
    palette: ArrowEscapePalette,
    skin: ArrowSkinId
) {
    val lurchPhase = (elapsedSec / 0.12f).coerceIn(0f, 1f)
    val returnPhase = ((elapsedSec - 0.12f) / 0.26f).coerceIn(0f, 1f)
    val lurchFrac = if (elapsedSec < 0.12f) {
        sin(lurchPhase * (PI.toFloat() / 2f))
    } else {
        (1f - returnPhase) * (1f - returnPhase)
    }
    val lurchPx = lurchFrac * impactCells.coerceAtMost(0.48f) * metrics.cellSize
    val shakePx = if (elapsedSec > 0.08f) {
        val st = elapsedSec - 0.08f
        sin(st * 64f) * exp(-st * 9.5f) * 4.dp.toPx()
    } else {
        0f
    }

    val offset = Offset(
        x = arrow.direction.dx * lurchPx + shakePx,
        y = arrow.direction.dy * lurchPx
    )
    val pts = buildStraightArrowPolyline(arrow, metrics, offset)

    // Keep vibrant crimson red through collision & transition cleanly to persistent red marked state!
    drawStyledArrow(
        points = pts,
        headDirection = arrow.direction,
        color = palette.blockedCrimson,
        cellSize = metrics.cellSize,
        skin = skin,
        alpha = 1f,
        isDarkTheme = palette.isDark
    )
}

/**
 * Draws the signature Smart Hint highlight matching Reference Image 1 (Anchor):
 * a glowing electric-blue outer outline with a crisp bright hollow inner core so the
 * hinted winding path pops cleanly out of even a 24x24 labyrinth!
 */
private fun DrawScope.drawReferenceHintArrow(
    arrow: ArrowPiece,
    pulse: Float,
    metrics: BoardMetrics,
    hintColor: Color,
    innerColor: Color
) {
    val pts = buildStraightArrowPolyline(arrow, metrics)
    if (pts.size < 2) return

    val cellSize = metrics.cellSize
    val baseStroke = (cellSize * 0.175f).coerceIn(1.5f, 4.6f)
    val headLen = (cellSize * 0.40f).coerceIn(4.2f, 13.0f)
    val headHalfW = (cellSize * 0.25f).coerceIn(2.6f, 7.8f)
    val headTip = pts.last()
    val totalLen = polylineLength(pts)
    val shaftTrimLen = (headLen * 0.78f).coerceAtMost(totalLen * 0.45f)
    val shaftPoints = slicePolyline(pts, 0f, (totalLen - shaftTrimLen).coerceAtLeast(0.5f))
    val bodyPath = buildPath(if (shaftPoints.size >= 2) shaftPoints else pts)

    // 1. Soft electric-blue ambient glow
    drawPath(
        path = bodyPath,
        color = hintColor.copy(alpha = 0.18f + 0.18f * pulse),
        style = Stroke(
            width = baseStroke * (3.1f + 0.55f * pulse),
            cap = StrokeCap.Square,
            join = StrokeJoin.Miter,
            miter = 6f
        )
    )
    // 2. Crisp electric-blue outer border
    drawPath(
        path = bodyPath,
        color = hintColor,
        style = Stroke(
            width = baseStroke * 2.15f,
            cap = StrokeCap.Square,
            join = StrokeJoin.Miter,
            miter = 6f
        )
    )
    // 3. Bright hollow inner core (exact Anchor reference look!)
    drawPath(
        path = bodyPath,
        color = innerColor,
        style = Stroke(
            width = baseStroke * 0.85f,
            cap = StrokeCap.Butt,
            join = StrokeJoin.Miter,
            miter = 6f
        )
    )

    // 4. Crisp filled electric-blue arrowhead
    val angleDeg = when (arrow.direction) {
        Direction.RIGHT -> 0f
        Direction.DOWN -> 90f
        Direction.LEFT -> 180f
        Direction.UP -> 270f
    }
    val headPath = Path().apply {
        moveTo(headTip.x, headTip.y)
        lineTo(headTip.x - headLen * 1.12f, headTip.y - headHalfW * 1.18f)
        lineTo(headTip.x - headLen * 0.92f, headTip.y)
        lineTo(headTip.x - headLen * 1.12f, headTip.y + headHalfW * 1.18f)
        close()
    }
    rotate(degrees = angleDeg, pivot = headTip) {
        drawPath(path = headPath, color = hintColor)
    }
}

/**
 * Renders razor-sharp, thin, straight architectural arrows with crisp 90-degree mitered corners
 * and compact filled triangular arrowheads matching the 4 reference puzzles.
 */
private fun DrawScope.drawStyledArrow(
    points: List<Offset>,
    headDirection: Direction,
    color: Color,
    cellSize: Float,
    skin: ArrowSkinId,
    alpha: Float,
    isDarkTheme: Boolean
) {
    if (points.size < 2) return

    // Slender, crisp architectural line width (~17.5% of cellSize -> ~82.5% crisp open negative space!)
    val strokeWidth = (cellSize * 0.175f).coerceIn(1.5f, 4.6f)

    // Compact, razor-sharp geometric triangle arrowhead scaled cleanly to cellSize
    val headLen = (cellSize * 0.40f).coerceIn(4.2f, 13.0f)
    val headHalfW = (cellSize * 0.25f).coerceIn(2.6f, 7.8f)

    val headTip = points.last()
    val totalLen = polylineLength(points)
    // Terminate shaft cleanly inside the flat base of the arrowhead triangle
    val shaftTrimLen = (headLen * 0.78f).coerceAtMost(totalLen * 0.45f)
    val shaftPoints = slicePolyline(points, 0f, (totalLen - shaftTrimLen).coerceAtLeast(0.5f))
    val bodyPath = buildPath(if (shaftPoints.size >= 2) shaftPoints else points)

    when (skin) {
        ArrowSkinId.CLASSIC -> {
            // Pure crisp architectural ink stroke — sharp 90° miter corners, flat caps, zero shadow blur
            drawPath(
                path = bodyPath,
                color = color.copy(alpha = alpha),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f
                )
            )
        }

        ArrowSkinId.NEON_LASER -> {
            drawPath(
                path = bodyPath,
                color = color.copy(alpha = 0.26f * alpha),
                style = Stroke(
                    width = strokeWidth * 2.2f,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f
                )
            )
            drawPath(
                path = bodyPath,
                color = color.copy(alpha = alpha),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f
                )
            )
            drawPath(
                path = bodyPath,
                color = Color.White.copy(alpha = 0.85f * alpha),
                style = Stroke(
                    width = strokeWidth * 0.34f,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f
                )
            )
        }

        ArrowSkinId.DOTTED -> {
            drawPath(
                path = bodyPath,
                color = color.copy(alpha = 0.22f * alpha),
                style = Stroke(
                    width = strokeWidth * 0.65f,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f
                )
            )
            drawPath(
                path = bodyPath,
                color = color.copy(alpha = alpha),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(strokeWidth * 1.4f, strokeWidth * 1.1f),
                        0f
                    )
                )
            )
        }

        ArrowSkinId.CANDY -> {
            val stripeColor = if (isDarkTheme) Color(0xFFFFF1F2) else Color(0xFFFFFFFF)
            drawPath(
                path = bodyPath,
                color = color.copy(alpha = alpha),
                style = Stroke(
                    width = strokeWidth * 1.25f,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f
                )
            )
            drawPath(
                path = bodyPath,
                color = stripeColor.copy(alpha = 0.62f * alpha),
                style = Stroke(
                    width = strokeWidth * 0.42f,
                    cap = StrokeCap.Butt,
                    join = StrokeJoin.Miter,
                    miter = 6f,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(strokeWidth * 1.3f, strokeWidth * 1.0f),
                        0f
                    )
                )
            )
        }
    }

    // Crisp filled geometric triangular arrowhead aligned flush to headDirection
    val angleDeg = when (headDirection) {
        Direction.RIGHT -> 0f
        Direction.DOWN -> 90f
        Direction.LEFT -> 180f
        Direction.UP -> 270f
    }

    val headPath = Path().apply {
        moveTo(headTip.x, headTip.y)
        lineTo(headTip.x - headLen, headTip.y - headHalfW)
        lineTo(headTip.x - headLen * 0.88f, headTip.y)
        lineTo(headTip.x - headLen, headTip.y + headHalfW)
        close()
    }

    rotate(degrees = angleDeg, pivot = headTip) {
        if (skin == ArrowSkinId.NEON_LASER) {
            drawPath(
                path = headPath,
                color = color.copy(alpha = 0.30f * alpha),
                style = Stroke(width = strokeWidth * 0.9f, join = StrokeJoin.Miter)
            )
        }
        drawPath(
            path = headPath,
            color = color.copy(alpha = alpha)
        )
    }
}

private fun buildPath(points: List<Offset>): Path = Path().apply {
    if (points.isEmpty()) return@apply
    moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) {
        lineTo(points[i].x, points[i].y)
    }
}

private fun polylineLength(points: List<Offset>): Float {
    var total = 0f
    for (i in 0 until points.lastIndex) {
        total += (points[i + 1] - points[i]).getDistance()
    }
    return total
}

private fun slicePolyline(points: List<Offset>, startDist: Float, endDist: Float): List<Offset> {
    if (points.size < 2 || endDist <= startDist) return emptyList()
    val result = ArrayList<Offset>(points.size + 2)
    var acc = 0f
    var started = false

    for (i in 0 until points.lastIndex) {
        val a = points[i]
        val b = points[i + 1]
        val segLen = (b - a).getDistance()
        if (segLen < 1e-4f) continue
        val segEnd = acc + segLen

        if (!started && segEnd >= startDist) {
            val t = ((startDist - acc) / segLen).coerceIn(0f, 1f)
            result.add(Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
            started = true
        }
        if (started) {
            if (segEnd >= endDist) {
                val t = ((endDist - acc) / segLen).coerceIn(0f, 1f)
                result.add(Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
                break
            } else {
                result.add(b)
            }
        }
        acc = segEnd
    }
    return result
}
