package com.fretflow.guitar.cast

import android.app.Presentation
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import android.view.View
import com.fretflow.guitar.data.model.FretboardState
import com.fretflow.guitar.data.model.GuitarTuning

/**
 * Phase 3A: Native Android Presentation API manager.
 * Automatically detects HDMI cables, Samsung Smart View, or LG OLED Screen Share (Miracast)
 * secondary displays and renders a clean 10-foot living-room Performance View on the TV
 * while the phone remains an independent touch controller.
 */
class SecondaryTvDisplayManager(
    private val context: Context,
    private val onConnectionChanged: (Boolean) -> Unit
) {
    private val displayManager =
        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private var activePresentation: FretFlowTvPresentation? = null
    private var latestState: TvPresentationState = TvPresentationState()

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshSecondaryDisplay()
        override fun onDisplayRemoved(displayId: Int) = refreshSecondaryDisplay()
        override fun onDisplayChanged(displayId: Int) = refreshSecondaryDisplay()
    }

    fun start() {
        displayManager.registerDisplayListener(displayListener, null)
        refreshSecondaryDisplay()
    }

    fun updateState(state: TvPresentationState) {
        latestState = state
        activePresentation?.updateState(state)
    }

    fun stop() {
        runCatching { displayManager.unregisterDisplayListener(displayListener) }
        dismissPresentation()
    }

    private fun refreshSecondaryDisplay() {
        val presentationDisplays =
            displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        val targetDisplay = presentationDisplays.firstOrNull()

        if (targetDisplay == null) {
            dismissPresentation()
            onConnectionChanged(false)
            return
        }

        if (activePresentation?.display?.displayId == targetDisplay.displayId) {
            onConnectionChanged(true)
            return
        }

        dismissPresentation()
        runCatching {
            val presentation = FretFlowTvPresentation(context, targetDisplay)
            presentation.show()
            presentation.updateState(latestState)
            activePresentation = presentation
            onConnectionChanged(true)
        }.onFailure {
            onConnectionChanged(false)
        }
    }

    private fun dismissPresentation() {
        runCatching { activePresentation?.dismiss() }
        activePresentation = null
    }
}

private class FretFlowTvPresentation(
    outerContext: Context,
    display: Display
) : Presentation(outerContext, display) {

    private lateinit var tvCanvasView: TvPerformanceCanvasView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tvCanvasView = TvPerformanceCanvasView(context)
        setContentView(tvCanvasView)
    }

    fun updateState(state: TvPresentationState) {
        if (::tvCanvasView.isInitialized) {
            tvCanvasView.renderState(state)
        }
    }
}

/**
 * Pure OLED-black high-contrast 10-foot living-room canvas view for native TV Presentations.
 * Matches Yousician finger colors (1 Yellow, 2 Pink, 3 Blue, 4 Orange, Open Gray, Teal Anchor).
 */
private class TvPerformanceCanvasView(context: Context) : View(context) {

    private var state: TvPresentationState = TvPresentationState()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#05070A") }
    private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#131822") }
    private val woodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A1F19") }
    private val nutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5EFE6") }
    private val fretPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8E9AAF")
        strokeWidth = 4f
    }
    private val stringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D6C7B2") }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC")
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
    }
    private val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun renderState(newState: TvPresentationState) {
        state = newState
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Header bar: Lesson title + Headline + Up Next badge
        val pad = w * 0.045f
        titlePaint.textSize = h * 0.055f
        subPaint.textSize = h * 0.032f
        canvas.drawText(state.lessonTitle, pad, h * 0.08f, subPaint)
        canvas.drawText(state.headline, pad, h * 0.145f, titlePaint)

        // Current Chord & Up Next pills on top right
        val chord = state.currentChord
        if (chord != null) {
            accentPaint.textSize = h * 0.095f
            val symbolText = chord.chordSymbol
            val symW = accentPaint.measureText(symbolText)
            canvas.drawText(symbolText, w - pad - symW, h * 0.14f, accentPaint)

            val upcoming = state.upcomingChord
            if (upcoming != null) {
                subPaint.textSize = h * 0.032f
                val nextLabel = "UP NEXT: ${upcoming.chordSymbol}"
                val nw = subPaint.measureText(nextLabel)
                canvas.drawText(nextLabel, w - pad - nw, h * 0.19f, subPaint)
            }
        }

        // Giant Horizontal Fretboard occupying center 56% of TV height
        val boardTop = h * 0.24f
        val boardBottom = h * 0.78f
        val boardLeft = w * 0.10f
        val boardRight = w * 0.94f
        if (chord != null) {
            drawTvFretboard(canvas, chord, boardLeft, boardTop, boardRight, boardBottom)
        }

        // Bottom 4-Beat Pulse Bar + BPM + Coach Tip
        val beatBarY = h * 0.89f
        val beats = state.beatsPerBar.coerceAtLeast(1)
        val dotSpacing = w * 0.06f
        val startX = pad + 20f
        for (b in 1..beats) {
            val isActive = state.isGroovePlaying && b == state.currentBeat
            dotPaint.color = when {
                isActive && state.isCountingIn -> Color.parseColor("#F43F5E")
                isActive && b == 1 -> Color.parseColor("#F59E0B")
                isActive -> Color.parseColor("#38BDF8")
                else -> Color.parseColor("#283347")
            }
            val r = if (isActive) h * 0.028f else h * 0.020f
            canvas.drawCircle(startX + (b - 1) * dotSpacing, beatBarY, r, dotPaint)
        }

        subPaint.textSize = h * 0.032f
        val statusText = when {
            state.isCountingIn -> "COUNT-IN: ${state.countInBeat}   •   ${state.bpm} BPM"
            state.isGroovePlaying -> "GROOVE LIVE   •   ${state.bpm} BPM"
            else -> "FretFlow TV Performance View   •   Slide ${state.slideNumber}/${state.totalSlides}"
        }
        canvas.drawText(statusText, startX + beats * dotSpacing + 24f, beatBarY + h * 0.011f, subPaint)
    }

    private fun drawTvFretboard(
        canvas: Canvas,
        chord: FretboardState,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        val fretCount = (chord.recommendedEndFret - chord.recommendedStartFret + 1).coerceAtLeast(5)
        val neckRect = RectF(left, top, right, bottom)
        canvas.drawRoundRect(neckRect, 24f, 24f, woodPaint)

        val fretW = (right - left) / fretCount
        val stringSpacing = (bottom - top) / 5f

        // Ivory nut only when fret 1 is visible
        if (chord.recommendedStartFret == 1) {
            canvas.drawRect(left, top, left + 16f, bottom, nutPaint)
        } else {
            canvas.drawLine(left, top, left, bottom, fretPaint)
        }

        // Fret wires & fret numbers
        subPaint.textSize = (bottom - top) * 0.075f
        for (i in 1..fretCount) {
            val x = left + i * fretW
            canvas.drawLine(x, top, x, bottom, fretPaint)
        }
        for (i in 0 until fretCount) {
            val cx = left + (i + 0.5f) * fretW
            val label = (chord.recommendedStartFret + i).toString()
            val lw = subPaint.measureText(label)
            canvas.drawText(label, cx - lw / 2f, bottom + (bottom - top) * 0.11f, subPaint)
        }

        // Strings + Open/Muted markers
        for (row in 0..5) {
            val stringNum = row + 1
            val y = top + row * stringSpacing
            val muted = stringNum in chord.mutedStrings
            stringPaint.strokeWidth = 3f + row * 1.4f
            stringPaint.alpha = if (muted) 70 else 220
            canvas.drawLine(left, y, right, y, stringPaint)

            val markerX = left - 46f
            if (muted) {
                dotPaint.color = Color.parseColor("#F43F5E")
                dotPaint.textSize = (bottom - top) * 0.09f
                dotPaint.typeface = Typeface.DEFAULT_BOLD
                canvas.drawText("X", markerX - 14f, y + 14f, dotPaint)
            } else if (stringNum in chord.openStrings) {
                strokePaint.color = Color.parseColor("#CBD5E1")
                strokePaint.strokeWidth = 4f
                canvas.drawCircle(markerX, y, 20f, strokePaint)
                if (state.showNoteNames) {
                    dotPaint.color = Color.parseColor("#CBD5E1")
                    dotPaint.textSize = 22f
                    val n = GuitarTuning.openNoteLabel(stringNum)
                    canvas.drawText(n, markerX - dotPaint.measureText(n) / 2f, y + 8f, dotPaint)
                }
            }
        }

        // Yousician Barre Bars
        val dotRadius = stringSpacing * 0.36f
        chord.barres.forEach { b ->
            val fretOffset = b.fret - chord.recommendedStartFret
            if (fretOffset !in 0 until fretCount) return@forEach
            val lo = minOf(b.fromString, b.toString).coerceIn(1, 6)
            val hi = maxOf(b.fromString, b.toString).coerceIn(1, 6)
            val cx = left + (fretOffset + 0.5f) * fretW
            val topY = top + (lo - 1) * stringSpacing - dotRadius * 0.9f
            val botY = top + (hi - 1) * stringSpacing + dotRadius * 0.9f
            val halfW = dotRadius * 0.78f
            dotPaint.color = when (b.finger) {
                1 -> Color.parseColor("#FACC15")
                2 -> Color.parseColor("#EC4899")
                3 -> Color.parseColor("#3B82F6")
                4 -> Color.parseColor("#F97316")
                else -> Color.parseColor("#FACC15")
            }
            canvas.drawRoundRect(RectF(cx - halfW, topY, cx + halfW, botY), halfW, halfW, dotPaint)
        }

        // Yousician color-coded finger dots + Teal anchor halos
        chord.markers.forEach { m ->
            val fretOffset = m.fret - chord.recommendedStartFret
            if (fretOffset !in 0 until fretCount) return@forEach
            val cx = left + (fretOffset + 0.5f) * fretW
            val cy = top + (m.stringNumber - 1) * stringSpacing

            if (m.isAnchor) {
                strokePaint.color = Color.parseColor("#2DD4BF")
                strokePaint.strokeWidth = 7f
                canvas.drawCircle(cx, cy, dotRadius * 1.24f, strokePaint)
            }

            dotPaint.color = when (m.finger) {
                1 -> Color.parseColor("#FACC15") // Yellow
                2 -> Color.parseColor("#EC4899") // Pink
                3 -> Color.parseColor("#3B82F6") // Blue
                4 -> Color.parseColor("#F97316") // Orange
                else -> Color.parseColor("#FACC15")
            }
            canvas.drawCircle(cx, cy, dotRadius, dotPaint)

            // Finger number inside dot
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (m.finger == 2 || m.finger == 3) Color.WHITE else Color.parseColor("#0A0E14")
                textSize = dotRadius * 1.2f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val textOffset = (numPaint.descent() + numPaint.ascent()) / 2f
            canvas.drawText(m.finger.toString(), cx, cy - textOffset, numPaint)

            if (state.showNoteNames) {
                val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = dotRadius * 0.72f
                    typeface = Typeface.DEFAULT_BOLD
                }
                canvas.drawText(m.noteName, cx + dotRadius + 8f, cy + 8f, notePaint)
            }
        }
    }
}
