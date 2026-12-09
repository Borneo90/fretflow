package com.fretflow.guitar.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fretflow.guitar.data.curriculum.ChordLibrary
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.GuitarTuning
import com.fretflow.guitar.ui.theme.FretFlowColors
import com.fretflow.guitar.ui.theme.FretFlowTheme
import kotlin.math.roundToInt

/**
 * High-contrast, arm's-length legible horizontal guitar fretboard.
 *
 * Conventions:
 * - Horizontal orientation: Nut on the left (right-handed) or right (left-handed).
 * - Top string = String 1 (High e, thinnest); Bottom string = String 6 (Low E, thickest).
 * - Supports auto-zoom (frets 1..5) and expandable Full Neck (frets 1..12) with horizontal scroll.
 * - Tapping any string triggers [onStringTap] for string-by-string feedback.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveFretboard(
    state: FretboardState,
    modifier: Modifier = Modifier,
    showNoteNames: Boolean = false,
    onToggleNoteNames: ((Boolean) -> Unit)? = null,
    fullNeckMode: Boolean = false,
    onToggleFullNeck: ((Boolean) -> Unit)? = null,
    leftHanded: Boolean = false,
    highlightedString: Int? = null,
    compact: Boolean = false,
    showControls: Boolean = true,
    showLegend: Boolean = true,
    onStringTap: ((stringNumber: Int, fret: Int, noteName: String) -> Unit)? = null
) {
    val hasAnchors = remember(state) { state.markers.any { it.isAnchor } }
    val hasIntervals = remember(state) { state.markers.any { !it.intervalLabel.isNullOrBlank() } }
    var showIntervals by remember(state) { mutableStateOf(false) }
    val fretCount = if (fullNeckMode) 12 else (state.recommendedEndFret - state.recommendedStartFret + 1).coerceAtLeast(5)
    val startFret = if (fullNeckMode) 1 else state.recommendedStartFret

    val infiniteTransition = rememberInfiniteTransition(label = "anchorPulse")
    val anchorPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "anchorRingScale"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = FretFlowColors.Surface,
        border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 14.dp)
        ) {
            // Header row: Chord badge + quick display toggles
            if (showControls) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = FretFlowColors.AccentAmberContainer,
                            border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = state.chordSymbol,
                                style = MaterialTheme.typography.titleMedium,
                                color = FretFlowColors.AccentAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = state.chordName,
                                style = MaterialTheme.typography.titleMedium,
                                color = FretFlowColors.TextPrimary
                            )
                            if (!state.nashvilleNumber.isNullOrBlank()) {
                                Text(
                                    text = "Function: ${state.nashvilleNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FretFlowColors.AccentSky
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (hasIntervals) {
                            FilterChip(
                                selected = showIntervals,
                                onClick = { showIntervals = !showIntervals },
                                label = {
                                    Text(
                                        text = if (showIntervals) "R-3-5" else "1-2-3",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FretFlowColors.AccentAmberContainer,
                                    selectedLabelColor = FretFlowColors.AccentAmber,
                                    containerColor = FretFlowColors.SurfaceElevated,
                                    labelColor = FretFlowColors.TextSecondary
                                )
                            )
                        }
                        if (onToggleNoteNames != null) {
                            FilterChip(
                                selected = showNoteNames,
                                onClick = { onToggleNoteNames(!showNoteNames) },
                                label = {
                                    Text(
                                        text = if (showNoteNames) "Notes: ON" else "Notes",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FretFlowColors.AccentSkyContainer,
                                    selectedLabelColor = FretFlowColors.AccentSky,
                                    containerColor = FretFlowColors.SurfaceElevated,
                                    labelColor = FretFlowColors.TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = showNoteNames,
                                    borderColor = FretFlowColors.BorderSubtle,
                                    selectedBorderColor = FretFlowColors.AccentSky
                                )
                            )
                        }
                        if (onToggleFullNeck != null) {
                            FilterChip(
                                selected = fullNeckMode,
                                onClick = { onToggleFullNeck(!fullNeckMode) },
                                label = {
                                    Text(
                                        text = if (fullNeckMode) "12 Frets" else "Zoom",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FretFlowColors.AccentEmeraldContainer,
                                    selectedLabelColor = FretFlowColors.AccentEmerald,
                                    containerColor = FretFlowColors.SurfaceElevated,
                                    labelColor = FretFlowColors.TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = fullNeckMode,
                                    borderColor = FretFlowColors.BorderSubtle,
                                    selectedBorderColor = FretFlowColors.AccentEmerald
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Horizontal Fretboard Canvas (scrollable in 12-fret full-neck mode)
            val boardHeight: Dp = if (compact) 172.dp else 218.dp
            val scrollState = rememberScrollState()

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val canvasWidth = if (fullNeckMode) {
                    maxOf(maxWidth, 760.dp)
                } else {
                    maxWidth
                }

                Box(
                    modifier = if (fullNeckMode) {
                        Modifier.horizontalScroll(scrollState)
                    } else {
                        Modifier
                    }
                ) {
                    HorizontalFretboardCanvas(
                        state = state,
                        startFret = startFret,
                        fretCount = fretCount,
                        showNoteNames = showNoteNames,
                        showIntervals = showIntervals,
                        leftHanded = leftHanded,
                        highlightedString = highlightedString,
                        anchorPulse = anchorPulse,
                        compact = compact,
                        onStringTap = onStringTap,
                        modifier = Modifier
                            .width(canvasWidth)
                            .height(boardHeight)
                    )
                }
            }

            if (fullNeckMode) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Swipe fretboard horizontally to inspect all 12 frets • Tap any string to preview",
                    style = MaterialTheme.typography.labelMedium,
                    color = FretFlowColors.TextMuted
                )
            }

            // Compact Finger Color & Anchor Legend
            if (showLegend) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val activeFingers = state.markers.map { it.finger }.distinct().sorted()
                    val legendFingers = activeFingers.ifEmpty { listOf(1, 2, 3, 4) }
                    legendFingers.forEach { finger ->
                        FingerLegendPill(finger = finger)
                    }
                    if (hasAnchors) {
                        AnchorLegendPill()
                    }
                }
            }
        }
    }
}

@Composable
private fun HorizontalFretboardCanvas(
    state: FretboardState,
    startFret: Int,
    fretCount: Int,
    showNoteNames: Boolean,
    showIntervals: Boolean,
    leftHanded: Boolean,
    highlightedString: Int?,
    anchorPulse: Float,
    compact: Boolean,
    onStringTap: ((stringNumber: Int, fret: Int, noteName: String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val openMarkerStyle = TextStyle(
        fontSize = if (compact) 12.sp else 13.sp,
        fontWeight = FontWeight.Bold
    )
    val fingerNumberStyle = TextStyle(
        fontSize = if (compact) 12.sp else 14.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF0A0E14)
    )
    val noteChipStyle = TextStyle(
        fontSize = if (compact) 9.sp else 10.sp,
        fontWeight = FontWeight.Bold,
        color = FretFlowColors.TextPrimary
    )
    val fretNumberStyle = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = FretFlowColors.TextSecondary
    )

    val topPaddingPx = with(density) { 14.dp.toPx() }
    val bottomPaddingPx = with(density) { 26.dp.toPx() }
    val openColWidthPx = with(density) { 46.dp.toPx() }
    val edgePaddingPx = with(density) { 10.dp.toPx() }
    val nutWidthPx = with(density) { 8.dp.toPx() }
    val dotRadiusPx = with(density) { if (compact) 11.5.dp.toPx() else 14.dp.toPx() }

    Canvas(
        modifier = modifier.pointerInput(state, onStringTap) {
            if (onStringTap == null) return@pointerInput
            detectTapGestures { offset ->
                val boardHeight = size.height - topPaddingPx - bottomPaddingPx
                if (boardHeight <= 0f) return@detectTapGestures
                val stringSpacing = boardHeight / 5f
                val tappedIndex = ((offset.y - topPaddingPx) / stringSpacing)
                    .roundToInt()
                    .coerceIn(0, 5)
                // Row 0 = String 1 (High e), Row 5 = String 6 (Low E)
                val stringNumber = tappedIndex + 1
                if (stringNumber in state.mutedStrings) return@detectTapGestures
                val fret = state.fretForString(stringNumber)
                val note = state.noteForString(stringNumber) ?: GuitarTuning.openNoteLabel(stringNumber)
                onStringTap(stringNumber, fret, note)
            }
        }
    ) {
        val boardTop = topPaddingPx
        val boardBottom = size.height - bottomPaddingPx
        val boardHeight = (boardBottom - boardTop).coerceAtLeast(1f)
        val stringSpacing = boardHeight / 5f

        val neckLeft = if (leftHanded) edgePaddingPx else openColWidthPx
        val neckRight = if (leftHanded) size.width - openColWidthPx else size.width - edgePaddingPx
        val neckWidth = (neckRight - neckLeft).coerceAtLeast(1f)
        val fretWidth = neckWidth / fretCount

        // 1. Rosewood fretboard body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(FretFlowColors.WoodMid, FretFlowColors.WoodDark, FretFlowColors.WoodMid)
            ),
            topLeft = Offset(neckLeft, boardTop - 8f),
            size = Size(neckWidth, boardHeight + 16f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Subtle wooden border
        drawRoundRect(
            color = FretFlowColors.BorderSubtle.copy(alpha = 0.7f),
            topLeft = Offset(neckLeft, boardTop - 8f),
            size = Size(neckWidth, boardHeight + 16f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 2f)
        )

        fun fretCenterX(fret: Int): Float {
            val offsetIndex = fret - startFret
            return if (!leftHanded) {
                neckLeft + (offsetIndex + 0.5f) * fretWidth
            } else {
                neckRight - (offsetIndex + 0.5f) * fretWidth
            }
        }

        fun fretWireX(indexFromZero: Int): Float {
            return if (!leftHanded) {
                neckLeft + indexFromZero * fretWidth
            } else {
                neckRight - indexFromZero * fretWidth
            }
        }

        // 2. Pearl fretboard inlays (frets 3, 5, 7, 9, and double dot at 12)
        val singleInlays = setOf(3, 5, 7, 9)
        for (i in 0 until fretCount) {
            val fretNum = startFret + i
            val cx = fretCenterX(fretNum)
            if (fretNum in singleInlays) {
                drawCircle(
                    color = FretFlowColors.InlayPearl,
                    radius = if (compact) 5.5f else 7f,
                    center = Offset(cx, boardTop + boardHeight / 2f)
                )
            } else if (fretNum == 12) {
                drawCircle(
                    color = FretFlowColors.InlayPearl,
                    radius = if (compact) 5f else 6.5f,
                    center = Offset(cx, boardTop + stringSpacing * 1.5f)
                )
                drawCircle(
                    color = FretFlowColors.InlayPearl,
                    radius = if (compact) 5f else 6.5f,
                    center = Offset(cx, boardTop + stringSpacing * 3.5f)
                )
            }
        }

        // 3. Fret wires + ivory nut
        for (i in 0..fretCount) {
            val x = fretWireX(i)
            if (i == 0 && startFret == 1) {
                val nutX = if (!leftHanded) x else x - nutWidthPx
                drawRect(
                    color = FretFlowColors.NutIvory,
                    topLeft = Offset(nutX, boardTop - 8f),
                    size = Size(nutWidthPx, boardHeight + 16f)
                )
            } else {
                drawLine(
                    color = FretFlowColors.FretWire.copy(alpha = 0.65f),
                    start = Offset(x, boardTop - 7f),
                    end = Offset(x, boardBottom + 7f),
                    strokeWidth = 2.6f
                )
            }
        }

        // 4. Fret numbers underneath
        for (i in 0 until fretCount) {
            val fretNum = startFret + i
            val cx = fretCenterX(fretNum)
            val measured = textMeasurer.measure(fretNum.toString(), style = fretNumberStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    cx - measured.size.width / 2f,
                    boardBottom + 10f
                )
            )
        }

        // 5. Guitar strings (Row 0 = String 1 High e -> Row 5 = String 6 Low E)
        val openColCenterX = if (!leftHanded) openColWidthPx * 0.56f else size.width - openColWidthPx * 0.56f
        val strumArrowX = if (!leftHanded) openColWidthPx * 0.16f else size.width - openColWidthPx * 0.16f

        // Subtle Strum Zone Arrow showing exact ringing string span (e.g., strings 5 -> 1 on Am/C)
        val activeRows = (0..5).filter { (it + 1) !in state.mutedStrings }
        if (activeRows.size >= 2) {
            val lowestStringRow = activeRows.max() // Thickest active string (bottom)
            val highestStringRow = activeRows.min() // Thinnest active string (top)
            val startY = boardTop + lowestStringRow * stringSpacing + 4f
            val endY = boardTop + highestStringRow * stringSpacing - 4f
            val arrowColor = FretFlowColors.AccentAmber.copy(alpha = 0.75f)

            drawLine(
                color = arrowColor,
                start = Offset(strumArrowX, startY),
                end = Offset(strumArrowX, endY),
                strokeWidth = 2.4f
            )
            // Start dot on lowest active string ("Start strum here")
            drawCircle(
                color = arrowColor,
                radius = 3.5f,
                center = Offset(strumArrowX, startY)
            )
            // Upward arrowhead toward High e (standard down-strum sweeps Low E -> High e)
            drawLine(
                color = arrowColor,
                start = Offset(strumArrowX, endY),
                end = Offset(strumArrowX - 4.5f, endY + 6.5f),
                strokeWidth = 2.4f
            )
            drawLine(
                color = arrowColor,
                start = Offset(strumArrowX, endY),
                end = Offset(strumArrowX + 4.5f, endY + 6.5f),
                strokeWidth = 2.4f
            )
        }

        for (row in 0..5) {
            val stringNumber = row + 1
            val y = boardTop + row * stringSpacing
            val isMuted = stringNumber in state.mutedStrings
            val isHighlighted = highlightedString == stringNumber
            val thickness = 1.8f + row * 0.65f

            if (isHighlighted && !isMuted) {
                drawLine(
                    color = FretFlowColors.StringActiveGlow.copy(alpha = 0.45f),
                    start = Offset(neckLeft, y),
                    end = Offset(neckRight, y),
                    strokeWidth = thickness + 10f
                )
            }

            drawLine(
                color = when {
                    isHighlighted && !isMuted -> FretFlowColors.StringActiveGlow
                    isMuted -> FretFlowColors.TextMuted.copy(alpha = 0.35f)
                    else -> FretFlowColors.StringBronze.copy(alpha = 0.85f)
                },
                start = Offset(neckLeft, y),
                end = Offset(neckRight, y),
                strokeWidth = thickness
            )

            // Open (O) / Muted (X) indicator + optional open note name
            val indicatorCenterX = openColCenterX
            val isOpen = stringNumber in state.openStrings

            if (isMuted) {
                val xText = textMeasurer.measure(
                    "X",
                    style = openMarkerStyle.copy(color = FretFlowColors.AccentCoral)
                )
                drawText(
                    textLayoutResult = xText,
                    topLeft = Offset(
                        indicatorCenterX - xText.size.width / 2f,
                        y - xText.size.height / 2f
                    )
                )
            } else if (isOpen) {
                val label = if (showNoteNames) GuitarTuning.openNoteLabel(stringNumber) else "O"
                val ringColor = if (isHighlighted) FretFlowColors.StringActiveGlow else FretFlowColors.OpenStringGray
                drawCircle(
                    color = ringColor.copy(alpha = 0.22f),
                    radius = if (compact) 10.5f else 12.5f,
                    center = Offset(indicatorCenterX, y)
                )
                drawCircle(
                    color = ringColor,
                    radius = if (compact) 10.5f else 12.5f,
                    center = Offset(indicatorCenterX, y),
                    style = Stroke(width = 2.2f)
                )
                val oText = textMeasurer.measure(
                    label,
                    style = openMarkerStyle.copy(
                        fontSize = if (compact) 10.sp else 11.sp,
                        color = ringColor
                    )
                )
                drawText(
                    textLayoutResult = oText,
                    topLeft = Offset(
                        indicatorCenterX - oText.size.width / 2f,
                        y - oText.size.height / 2f
                    )
                )
            } else {
                // Fretted string — show subtle string letter for orientation
                val tuningLabel = if (stringNumber == 1) "e" else GuitarTuning.openNoteLabel(stringNumber)
                val sText = textMeasurer.measure(
                    tuningLabel,
                    style = fretNumberStyle.copy(color = FretFlowColors.TextMuted)
                )
                drawText(
                    textLayoutResult = sText,
                    topLeft = Offset(
                        indicatorCenterX - sText.size.width / 2f,
                        y - sText.size.height / 2f
                    )
                )
            }
        }

        // 5b. Barre Bars (drawn cleanly under individual finger dots)
        state.barres.forEach { barre ->
            if (barre.fret < startFret || barre.fret >= startFret + fretCount) return@forEach
            val loString = minOf(barre.fromString, barre.toString).coerceIn(1, 6)
            val hiString = maxOf(barre.fromString, barre.toString).coerceIn(1, 6)
            val cx = fretCenterX(barre.fret)
            val topY = boardTop + (loString - 1) * stringSpacing - dotRadiusPx * 0.92f
            val bottomY = boardTop + (hiString - 1) * stringSpacing + dotRadiusPx * 0.92f
            val barColor = FretFlowColors.fingerColor(barre.finger)
            val barHalfW = dotRadiusPx * 0.78f

            drawRoundRect(
                color = barColor.copy(alpha = 0.92f),
                topLeft = Offset(cx - barHalfW, topY),
                size = Size(barHalfW * 2f, bottomY - topY),
                cornerRadius = CornerRadius(barHalfW, barHalfW)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(cx - barHalfW, topY),
                size = Size(barHalfW * 2f, bottomY - topY),
                cornerRadius = CornerRadius(barHalfW, barHalfW),
                style = Stroke(width = 2f)
            )

            // Centered finger label on the barre bar
            val barreLabel = textMeasurer.measure(
                barre.finger.toString(),
                style = fingerNumberStyle.copy(color = FretFlowColors.fingerOnColor(barre.finger))
            )
            drawText(
                textLayoutResult = barreLabel,
                topLeft = Offset(
                    cx - barreLabel.size.width / 2f,
                    ((topY + bottomY) / 2f) - barreLabel.size.height / 2f
                )
            )
        }

        // 6. Finger Dots + Anchor Halos + Optional Note/Interval Badges
        state.markers.forEach { marker ->
            if (marker.fret < startFret || marker.fret >= startFret + fretCount) return@forEach
            val row = (marker.stringNumber - 1).coerceIn(0, 5)
            val cx = fretCenterX(marker.fret)
            val cy = boardTop + row * stringSpacing
            val dotColor = FretFlowColors.fingerColor(marker.finger)

            // Pulsing Mint-Teal Halo for Anchor Fingers (stands out clearly on Yellow/Pink/Blue/Orange)
            if (marker.isAnchor) {
                drawCircle(
                    color = FretFlowColors.AnchorHalo.copy(alpha = 0.28f),
                    radius = dotRadiusPx * (anchorPulse + 0.22f),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = FretFlowColors.AnchorHalo,
                    radius = dotRadiusPx * anchorPulse,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.4f)
                )
            }

            // Solid high-contrast finger circle (root notes get a crisp double border when Intervals are on)
            drawCircle(
                color = dotColor,
                radius = dotRadiusPx,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = if (showIntervals && marker.isRoot) FretFlowColors.AnchorHalo else Color.White.copy(alpha = 0.85f),
                radius = dotRadiusPx,
                center = Offset(cx, cy),
                style = Stroke(width = if (showIntervals && marker.isRoot) 3.4f else 2f)
            )

            // Centered Finger Number (1-4) OR Interval Label (R, 3, b3, 5, b7)
            val centerText = if (showIntervals && !marker.intervalLabel.isNullOrBlank()) {
                marker.intervalLabel
            } else {
                marker.finger.toString()
            }
            val fingerText = textMeasurer.measure(
                centerText,
                style = fingerNumberStyle.copy(
                    fontSize = if (centerText.length > 1) (if (compact) 10.sp else 11.sp) else fingerNumberStyle.fontSize,
                    color = FretFlowColors.fingerOnColor(marker.finger)
                )
            )
            drawText(
                textLayoutResult = fingerText,
                topLeft = Offset(
                    cx - fingerText.size.width / 2f,
                    cy - fingerText.size.height / 2f
                )
            )

            // Toggleable Note Name pill cleanly tucked to the top-right of the finger dot
            if (showNoteNames) {
                val noteMeasured = textMeasurer.measure(marker.noteName, style = noteChipStyle)
                val pillW = noteMeasured.size.width + 10f
                val pillH = noteMeasured.size.height + 4f
                val pillLeft = cx + dotRadiusPx * 0.55f
                val pillTop = cy - dotRadiusPx - pillH * 0.35f
                drawRoundRect(
                    color = FretFlowColors.Background.copy(alpha = 0.94f),
                    topLeft = Offset(pillLeft, pillTop),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = dotColor.copy(alpha = 0.8f),
                    topLeft = Offset(pillLeft, pillTop),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 1.5f)
                )
                drawText(
                    textLayoutResult = noteMeasured,
                    topLeft = Offset(pillLeft + 5f, pillTop + 2f)
                )
            }
        }
    }
}

@Composable
private fun FingerLegendPill(finger: Int) {
    val color = FretFlowColors.fingerColor(finger)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(FretFlowColors.SurfaceElevated, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = finger.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FretFlowColors.fingerOnColor(finger)
            )
        }
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = FretFlowColors.fingerName(finger),
            style = MaterialTheme.typography.labelMedium,
            color = FretFlowColors.TextSecondary
        )
    }
}

@Composable
private fun AnchorLegendPill() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(FretFlowColors.AccentEmeraldContainer.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
            .border(1.dp, FretFlowColors.AnchorHalo, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .border(2.dp, FretFlowColors.AnchorHalo, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Anchor (Keep Planted)",
            style = MaterialTheme.typography.labelMedium,
            color = FretFlowColors.AnchorHalo
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1117, widthDp = 412)
@Composable
fun InteractiveFretboardPreview() {
    FretFlowTheme {
        var showNotes by remember { mutableStateOf(true) }
        var fullNeck by remember { mutableStateOf(false) }
        Box(modifier = Modifier.padding(16.dp)) {
            InteractiveFretboard(
                state = ChordLibrary.cMajorAnchoredFromAm,
                showNoteNames = showNotes,
                onToggleNoteNames = { showNotes = it },
                fullNeckMode = fullNeck,
                onToggleFullNeck = { fullNeck = it }
            )
        }
    }
}
