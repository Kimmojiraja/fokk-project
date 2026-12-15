package com.adshield.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import com.adshield.app.engine.FokkHaloEngine
import com.adshield.app.engine.HaloBeatTracker
import com.adshield.app.engine.HaloEdgePalette
import com.adshield.app.engine.HaloPresetMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Hardware-friendly ambient edge glow overlay for ondwave Halo.
 * Strictly non-interactive (passes all touches through to underlying video/webview)
 * and pauses animation immediately when invisible or detached.
 *
 * Runs on a frame-rate independent simulation: colors ease toward the live palette in
 * milliseconds (not seconds), beat pulse and scene-change energy punch the glow, and
 * explicit beat hints call [triggerPulse] so the lighting reacts with the song.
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
    private var lastDrawMs: Long = 0L
    private var comfortStartMs: Long = 0L
    private var comfortFactor: Float = 1f
    private var beatPunchScale: Float = 0.45f
    private var phaseRad: Float = 0f
    private var beatPhase: Float = 0f
    private var transientEnergy: Float = 0f
    private var lyricPulse: Float = 0f
    private val beatTracker = HaloBeatTracker()
    private var manualBpm = 0f
    private var manualLocked = false
    private val tapTimes = LongArray(8)
    private var tapCount = 0
    @Volatile private var micBeatEnabled = false
    @Volatile private var micBeatBpm = 0f
    @Volatile private var micBeatConfidence = 0f
    @Volatile private var micBeatLevel = 0f
    @Volatile private var micOnsetAtMs = 0L

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private var animRunning = false

    private val frameTick = object : Runnable {
        override fun run() {
            if (!animRunning || visibility != VISIBLE || !isAttachedToWindow) {
                animRunning = false
                return
            }
            // ~30 fps is enough for soft ambient light and halves GPU work versus 60 fps.
            val now = SystemClock.uptimeMillis()
            if (now - lastDrawMs < 30L) {
                postOnAnimation(this)
                return
            }
            lastDrawMs = now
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
        if (playing) {
            comfortStartMs = SystemClock.uptimeMillis()
            beatTracker.clear()
        }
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

    /**
     * Soft accent pulse used on seek events and explicit beat hints.
     */
    fun triggerPulse(strength: Float = 1f) {
        lyricPulse = max(lyricPulse, strength.coerceIn(0.15f, 1f))
        if (visibility == VISIBLE) {
            ensureAnimating()
            invalidate()
        }
    }

    /**
     * Records one user tap on the beat. Returns the locked tempo once 4 or more taps
     * give a steady interval, or 0 while the app is still collecting taps.
     */
    fun tapBeat(): Float {
        val now = SystemClock.uptimeMillis()
        if (tapCount > 0) {
            val last = tapTimes[(tapCount - 1) % tapTimes.size]
            if (now - last > 2_500L) tapCount = 0
        }
        tapTimes[tapCount % tapTimes.size] = now
        tapCount++
        if (tapCount < 4) return 0f
        val n = min(tapCount, tapTimes.size)
        val first = tapTimes[(tapCount - n) % tapTimes.size]
        val last = tapTimes[(tapCount - 1) % tapTimes.size]
        val avgMs = (last - first).toFloat() / (n - 1).toFloat()
        if (avgMs < 250f || avgMs > 1_500f) return 0f
        var bpm = 60_000f / avgMs
        while (bpm > 180f) bpm /= 2f
        while (bpm < 60f) bpm *= 2f
        manualBpm = bpm
        manualLocked = true
        beatPhase = 0f
        lyricPulse = max(lyricPulse, 0.55f)
        if (visibility == VISIBLE) {
            ensureAnimating()
            invalidate()
        }
        return bpm
    }

    /** Applies a saved tap tempo. A value outside 60..180 BPM clears the lock. */
    fun applyTempoLock(bpm: Float) {
        if (bpm in 60f..180f) {
            manualBpm = bpm
            manualLocked = true
        } else {
            manualBpm = 0f
            manualLocked = false
            tapCount = 0
        }
        if (visibility == VISIBLE) invalidate()
    }

    fun isTempoLocked(): Boolean = manualLocked

    /**
     * Called from the microphone beat thread. Only writes a few plain fields, so no locking is needed.
     */
    fun feedMicBeat(level: Float, bpm: Float, confidence: Float, onset: Boolean) {
        micBeatLevel = level
        micBeatBpm = bpm
        micBeatConfidence = confidence
        if (onset) micOnsetAtMs = SystemClock.uptimeMillis()
    }

    /** Turns the microphone beat source on or off. Off clears its state. */
    fun setMicBeatActive(active: Boolean) {
        micBeatEnabled = active
        if (!active) {
            micBeatBpm = 0f
            micBeatConfidence = 0f
            micBeatLevel = 0f
            micOnsetAtMs = 0L
        }
    }

    fun startGlow() {
        if (visibility != VISIBLE) comfortStartMs = SystemClock.uptimeMillis()
        visibility = VISIBLE
        lastFrameMs = SystemClock.uptimeMillis()
        lastDrawMs = lastFrameMs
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

        val responseSec = when (presetMode) {
            HaloPresetMode.CINEMA_SYNC -> 0.045f
            HaloPresetMode.MUSIC_PULSE -> 0.075f
            HaloPresetMode.SPECTRUM_DRIFT -> 0.12f
            HaloPresetMode.THEATER_WARM -> 0.18f
            HaloPresetMode.CUSTOM_DUOTONE -> 0.10f
        }

        // A big jump between the current glow and the incoming frame palette means a scene cut or flash.
        val dist = FokkHaloEngine.paletteDistance(currentPalette, targetPalette)
        if (dist > 0.16f) {
            transientEnergy = max(transientEnergy, (dist * 1.5f).coerceAtMost(1f))
        }
        if (isPlayingMedia) {
            beatTracker.push(dist, now)
        } else if (beatTracker.bpm != 0f || beatTracker.confidence != 0f) {
            beatTracker.clear()
        }

        currentPalette = HaloEdgePalette(
            top = FokkHaloEngine.smoothColor(currentPalette.top, targetPalette.top, dtSec, responseSec),
            right = FokkHaloEngine.smoothColor(currentPalette.right, targetPalette.right, dtSec, responseSec),
            bottom = FokkHaloEngine.smoothColor(currentPalette.bottom, targetPalette.bottom, dtSec, responseSec),
            left = FokkHaloEngine.smoothColor(currentPalette.left, targetPalette.left, dtSec, responseSec),
            accent = FokkHaloEngine.smoothColor(currentPalette.accent, targetPalette.accent, dtSec, responseSec)
        )

        transientEnergy *= exp(-dtSec / 0.20f)
        lyricPulse *= exp(-dtSec / 0.16f)
        if (transientEnergy < 0.002f) transientEnergy = 0f
        if (lyricPulse < 0.002f) lyricPulse = 0f

        val playBoost = if (isPlayingMedia) 1.0f else 0.32f
        val angularVel = when (presetMode) {
            HaloPresetMode.MUSIC_PULSE -> 2.4f
            HaloPresetMode.SPECTRUM_DRIFT -> 1.3f
            HaloPresetMode.CINEMA_SYNC -> 0.9f
            HaloPresetMode.THEATER_WARM -> 0.45f
            HaloPresetMode.CUSTOM_DUOTONE -> 1.1f
        } * speedScale * playBoost
        phaseRad = (phaseRad + angularVel * dtSec) % (2f * PI.toFloat())

        val baseBpm = when (presetMode) {
            HaloPresetMode.MUSIC_PULSE -> 104f
            HaloPresetMode.CINEMA_SYNC -> 96f
            else -> 88f
        }
        val trackedBpm = beatTracker.bpm
        val useManualBeat = manualLocked && manualBpm in 60f..180f
        val micBpm = micBeatBpm
        val useMicBeat = !useManualBeat && micBeatEnabled && isPlayingMedia &&
            micBeatLevel > 0.015f && micBeatConfidence >= 0.18f && micBpm in 60f..180f
        val useTrackedBeat = !useManualBeat && !useMicBeat && isPlayingMedia &&
            beatTracker.confidence >= 0.22f && trackedBpm in 60f..170f
        val bpm = (if (useManualBeat) manualBpm else if (useMicBeat) micBpm else if (useTrackedBeat) trackedBpm else baseBpm) * speedScale
        beatPhase = (beatPhase + (bpm / 60f) * dtSec * playBoost) % 1f
        val micHitNow = useMicBeat && micOnsetAtMs > 0L &&
            SystemClock.uptimeMillis() - micOnsetAtMs < 90L
        if (micHitNow) micOnsetAtMs = 0L
        if (micHitNow || (beatTracker.consumeOnset() && useTrackedBeat)) {
            // Snap the pulse to a real detected hit so the beat lands on the action.
            beatPhase = 0f
        }
        beatPunchScale = if (useManualBeat || useMicBeat || useTrackedBeat) 1f else 0.45f

        // Auto-comfort: after a minute of glow, ease brightness down slowly to rest the eyes.
        val visibleFor = (now - comfortStartMs).coerceAtLeast(0L)
        comfortFactor = if (visibleFor <= 60_000L) {
            1f
        } else {
            val t = ((visibleFor - 60_000L) / 120_000f).coerceIn(0f, 1f)
            1f - 0.32f * t * t * (3f - 2f * t)
        }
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

        // Sharp-attack beat punch (decays across the beat), scaled by the user's speed setting
        val beatPunch = when (presetMode) {
            HaloPresetMode.MUSIC_PULSE -> {
                val p = 1f - beatPhase
                p * p * p
            }
            HaloPresetMode.CINEMA_SYNC -> {
                val p = 1f - beatPhase
                p * p * 0.45f
            }
            HaloPresetMode.CUSTOM_DUOTONE -> {
                val p = 1f - beatPhase
                p * p * 0.6f
            }
            else -> 0f
        }
        val liveEnergy = (transientEnergy * 0.85f + lyricPulse).coerceIn(0f, 1.2f)
        val breath = if (isPlayingMedia) 0.93f + 0.07f * sin(phaseRad.toDouble()).toFloat() else 0.80f
        val scaledBeat = beatPunch * beatPunchScale
        val pulseFactor = (breath + scaledBeat * 0.20f + liveEnergy * 0.34f).coerceIn(0.65f, 1.8f)

        val baseDepth = min(w, h) * (if (isCompactPortraitMode) 0.09f else 0.14f) *
            thicknessScale * (1f + 0.22f * scaledBeat + 0.30f * liveEnergy) * (0.85f + 0.15f * comfortFactor)
        val alphaScale = intensity * pulseFactor * comfortFactor * (if (isCompactPortraitMode) 0.78f else 1.0f)
        val primaryAlpha = (150f * alphaScale).toInt().coerceIn(20, 220)

        drawEdgeBands(canvas, w, h, baseDepth, drawPalette, primaryAlpha)

        // Thin luminous rim line along the very edge (crisp neon border)
        val rimAlpha = (primaryAlpha * 0.85f + 40f * liveEnergy).toInt().coerceIn(20, 255)
        val rimThickness = (context.resources.displayMetrics.density * 1.6f).coerceAtLeast(1f)
        fillPaint.color = FokkHaloEngine.withAlpha(
            FokkHaloEngine.lerpColor(drawPalette.accent, 0xFFFFFFFF.toInt(), 0.35f),
            rimAlpha
        )
        canvas.drawRect(0f, 0f, w, rimThickness, fillPaint)
        canvas.drawRect(0f, h - rimThickness, w, h, fillPaint)
        canvas.drawRect(0f, 0f, rimThickness, h, fillPaint)
        canvas.drawRect(w - rimThickness, 0f, w, h, fillPaint)

        drawCornerBlooms(canvas, w, h, baseDepth, drawPalette, primaryAlpha, liveEnergy)
    }

    /** Banded inward falloff: no per-frame gradient objects, very cheap on the GPU. */
    private fun drawEdgeBands(
        canvas: Canvas,
        w: Float,
        h: Float,
        depth: Float,
        palette: HaloEdgePalette,
        maxAlpha: Int
    ) {
        val bands = 8
        val bandH = (depth / bands).coerceAtLeast(0.5f)
        for (i in 0 until bands) {
            val t = i.toFloat() / (bands - 1).toFloat()
            val falloff = (1f - t) * (1f - t)
            val a = (maxAlpha * falloff).toInt()
            if (a <= 0) continue
            val start = i * bandH
            val end = (i + 1) * bandH
            fillPaint.color = FokkHaloEngine.withAlpha(palette.top, a)
            canvas.drawRect(0f, start, w, end, fillPaint)
            fillPaint.color = FokkHaloEngine.withAlpha(palette.bottom, a)
            canvas.drawRect(0f, h - end, w, h - start, fillPaint)
            fillPaint.color = FokkHaloEngine.withAlpha(palette.left, a)
            canvas.drawRect(start, 0f, end, h, fillPaint)
            fillPaint.color = FokkHaloEngine.withAlpha(palette.right, a)
            canvas.drawRect(w - end, 0f, w - start, h, fillPaint)
        }
    }

    private fun drawCornerBlooms(
        canvas: Canvas,
        w: Float,
        h: Float,
        depth: Float,
        palette: HaloEdgePalette,
        primaryAlpha: Int,
        liveEnergy: Float
    ) {
        val cornerRadius = depth * 1.6f
        val cornerAlpha = (primaryAlpha * (0.45f + 0.25f * liveEnergy)).toInt().coerceIn(8, 140)
        fun bloom(cx: Float, cy: Float, col: Int) {
            if (cornerRadius <= 1f) return
            glowPaint.shader = RadialGradient(
                cx, cy, cornerRadius,
                intArrayOf(FokkHaloEngine.withAlpha(col, cornerAlpha), 0x00000000),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, cornerRadius, glowPaint)
        }
        bloom(0f, 0f, FokkHaloEngine.lerpColor(palette.top, palette.left, 0.5f))
        bloom(w, 0f, FokkHaloEngine.lerpColor(palette.top, palette.right, 0.5f))
        bloom(0f, h, FokkHaloEngine.lerpColor(palette.bottom, palette.left, 0.5f))
        bloom(w, h, FokkHaloEngine.lerpColor(palette.bottom, palette.right, 0.5f))
    }

}
