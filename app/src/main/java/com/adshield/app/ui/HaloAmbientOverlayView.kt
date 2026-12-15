package com.adshield.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import com.adshield.app.engine.FokkHaloEngine
import com.adshield.app.engine.HaloEdgePalette
import com.adshield.app.engine.HaloPresetMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Hardware-friendly ambient edge glow overlay for ondwave Halo.
 * Strictly non-interactive (passes all touches through to underlying video/webview)
 * and pauses animation immediately when invisible or detached.
 */
class HaloAmbientOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var presetMode: HaloPresetMode = HaloPresetMode.CINEMA_SYNC
    private var intensity: Float = 0.78f
    private var thicknessScale: Float = 0.95f
    private var speedScale: Float = 1.0f
    private var isPlayingMedia: Boolean = false
    private var isCompactPortraitMode: Boolean = false

    private var currentPalette: HaloEdgePalette = FokkHaloEngine.DEFAULT_SPECTRUM_PALETTE
    private var targetPalette: HaloEdgePalette = FokkHaloEngine.DEFAULT_SPECTRUM_PALETTE
    private var lastFrameMs: Long = 0L
    private var phaseRad: Float = 0f

    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var animRunning = false

    private val frameTick = object : Runnable {
        override fun run() {
            if (!animRunning || visibility != VISIBLE || !isAttachedToWindow) {
                animRunning = false
                return
            }
            stepSimulation()
            invalidate()
            postOnAnimation(this)
        }
    }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun applyConfig(
        mode: HaloPresetMode,
        intensity: Float,
        thickness: Float,
        speed: Float,
        compactPortrait: Boolean = false
    ) {
        this.presetMode = mode
        this.intensity = intensity.coerceIn(0.20f, 1.0f)
        this.thicknessScale = thickness.coerceIn(0.45f, 1.50f)
        this.speedScale = speed.coerceIn(0.35f, 1.80f)
        this.isCompactPortraitMode = compactPortrait
        invalidate()
    }

    fun setMediaPlaying(playing: Boolean) {
        if (this.isPlayingMedia == playing) return
        this.isPlayingMedia = playing
        if (visibility == VISIBLE) invalidate()
    }

    fun updateTargetPalette(palette: HaloEdgePalette, snapImmediately: Boolean = false) {
        this.targetPalette = palette
        if (snapImmediately) {
            this.currentPalette = palette
        }
        if (visibility == VISIBLE) {
            ensureAnimating()
            invalidate()
        }
    }

    fun startGlow() {
        visibility = VISIBLE
        lastFrameMs = SystemClock.uptimeMillis()
        ensureAnimating()
        invalidate()
    }

    fun stopGlow() {
        animRunning = false
        removeCallbacks(frameTick)
        visibility = GONE
    }

    private fun ensureAnimating() {
        if (!animRunning && visibility == VISIBLE && isAttachedToWindow) {
            animRunning = true
            lastFrameMs = SystemClock.uptimeMillis()
            postOnAnimation(frameTick)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (visibility == VISIBLE) ensureAnimating()
    }

    override fun onDetachedFromWindow() {
        animRunning = false
        removeCallbacks(frameTick)
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == VISIBLE && isAttachedToWindow) {
            ensureAnimating()
        } else {
            animRunning = false
            removeCallbacks(frameTick)
        }
    }

    private fun stepSimulation() {
        val now = SystemClock.uptimeMillis()
        val dtSec = ((now - lastFrameMs).coerceIn(4L, 64L)) / 1000f
        lastFrameMs = now

        val rate = when (presetMode) {
            HaloPresetMode.CINEMA_SYNC -> 0.14f
            HaloPresetMode.MUSIC_PULSE -> 0.16f
            else -> 0.12f
        }
        currentPalette = HaloEdgePalette(
            top = FokkHaloEngine.lerpColor(currentPalette.top, targetPalette.top, rate),
            right = FokkHaloEngine.lerpColor(currentPalette.right, targetPalette.right, rate),
            bottom = FokkHaloEngine.lerpColor(currentPalette.bottom, targetPalette.bottom, rate),
            left = FokkHaloEngine.lerpColor(currentPalette.left, targetPalette.left, rate),
            accent = FokkHaloEngine.lerpColor(currentPalette.accent, targetPalette.accent, rate)
        )

        val playBoost = if (isPlayingMedia) 1.0f else 0.35f
        val angularVel = when (presetMode) {
            HaloPresetMode.MUSIC_PULSE -> 2.4f
            HaloPresetMode.SPECTRUM_DRIFT -> 1.3f
            HaloPresetMode.CINEMA_SYNC -> 0.8f
            HaloPresetMode.THEATER_WARM -> 0.45f
            HaloPresetMode.CUSTOM_DUOTONE -> 1.1f
        } * speedScale * playBoost
        phaseRad = (phaseRad + angularVel * dtSec) % (2f * PI.toFloat())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 8f || h <= 8f) return

        // Spectrum Drift gently rotates vibrant ambient colors automatically
        val drawPalette = if (presetMode == HaloPresetMode.SPECTRUM_DRIFT) {
            val w1 = (sin(phaseRad.toDouble()).toFloat() * 0.5f + 0.5f)
            val w2 = (cos((phaseRad * 0.75f).toDouble()).toFloat() * 0.5f + 0.5f)
            HaloEdgePalette(
                top = FokkHaloEngine.lerpColor(0xFF14B8A6.toInt(), 0xFF818CF8.toInt(), w1),
                right = FokkHaloEngine.lerpColor(0xFF38BDF8.toInt(), 0xFFEC4899.toInt(), w2),
                bottom = FokkHaloEngine.lerpColor(0xFF6366F1.toInt(), 0xFFF59E0B.toInt(), 1f - w1),
                left = FokkHaloEngine.lerpColor(0xFF34D399.toInt(), 0xFF0EA5E9.toInt(), 1f - w2),
                accent = FokkHaloEngine.lerpColor(0xFF2DD4BF.toInt(), 0xFFA855F7.toInt(), w1)
            )
        } else {
            currentPalette
        }

        val pulseFactor = when {
            presetMode == HaloPresetMode.MUSIC_PULSE && isPlayingMedia ->
                0.86f + 0.14f * ((sin(phaseRad * 2.0) * 0.65 + sin(phaseRad * 3.5) * 0.35).toFloat() * 0.5f + 0.5f)
            isPlayingMedia ->
                0.93f + 0.07f * (sin(phaseRad.toDouble()).toFloat() * 0.5f + 0.5f)
            else -> 0.85f
        }

        val baseDepth = min(w, h) * (if (isCompactPortraitMode) 0.085f else 0.135f) * thicknessScale
        val alphaScale = intensity * pulseFactor * (if (isCompactPortraitMode) 0.72f else 1.0f)
        val primaryAlpha = (145f * alphaScale).toInt().coerceIn(18, 195)
        val midAlpha = (primaryAlpha * 0.42f).toInt()

        // Top inward glow
        edgePaint.shader = LinearGradient(
            0f, 0f, 0f, baseDepth,
            intArrayOf(
                FokkHaloEngine.withAlpha(drawPalette.top, primaryAlpha),
                FokkHaloEngine.withAlpha(drawPalette.top, midAlpha),
                0x00000000
            ),
            floatArrayOf(0f, 0.42f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, baseDepth, edgePaint)

        // Bottom inward glow
        edgePaint.shader = LinearGradient(
            0f, h, 0f, h - baseDepth,
            intArrayOf(
                FokkHaloEngine.withAlpha(drawPalette.bottom, primaryAlpha),
                FokkHaloEngine.withAlpha(drawPalette.bottom, midAlpha),
                0x00000000
            ),
            floatArrayOf(0f, 0.42f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h - baseDepth, w, h, edgePaint)

        // Left inward glow
        edgePaint.shader = LinearGradient(
            0f, 0f, baseDepth, 0f,
            intArrayOf(
                FokkHaloEngine.withAlpha(drawPalette.left, primaryAlpha),
                FokkHaloEngine.withAlpha(drawPalette.left, midAlpha),
                0x00000000
            ),
            floatArrayOf(0f, 0.42f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, baseDepth, h, edgePaint)

        // Right inward glow
        edgePaint.shader = LinearGradient(
            w, 0f, w - baseDepth, 0f,
            intArrayOf(
                FokkHaloEngine.withAlpha(drawPalette.right, primaryAlpha),
                FokkHaloEngine.withAlpha(drawPalette.right, midAlpha),
                0x00000000
            ),
            floatArrayOf(0f, 0.42f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(w - baseDepth, 0f, w, h, edgePaint)

        // Subtle atmospheric corner blooms for organic cinema wrapping
        val cornerRadius = baseDepth * 1.45f
        val cornerAlpha = (primaryAlpha * 0.48f).toInt().coerceIn(8, 110)
        fun drawCornerBloom(cx: Float, cy: Float, col: Int) {
            cornerPaint.shader = RadialGradient(
                cx, cy, cornerRadius,
                intArrayOf(FokkHaloEngine.withAlpha(col, cornerAlpha), 0x00000000),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, cornerRadius, cornerPaint)
        }
        drawCornerBloom(0f, 0f, FokkHaloEngine.lerpColor(drawPalette.top, drawPalette.left, 0.5f))
        drawCornerBloom(w, 0f, FokkHaloEngine.lerpColor(drawPalette.top, drawPalette.right, 0.5f))
        drawCornerBloom(0f, h, FokkHaloEngine.lerpColor(drawPalette.bottom, drawPalette.left, 0.5f))
        drawCornerBloom(w, h, FokkHaloEngine.lerpColor(drawPalette.bottom, drawPalette.right, 0.5f))
    }
}
