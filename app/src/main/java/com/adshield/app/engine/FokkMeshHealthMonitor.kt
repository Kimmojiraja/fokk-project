package com.adshield.app.engine

import android.util.Log
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.ArrayDeque

/**
 * FokkMeshHealthMonitor — Fokk Mesh Premium Relay Health Tracking
 *
 * Purpose:
 *   Tracks the real-time health of the active Fokk Mesh relay circuit.
 *   Provides a 0–100 health score, rolling success/failure stats, and
 *   automatically triggers circuit rotation when relay degradation is detected.
 *
 * Key Features:
 *   - Rolling window of last 100 relay requests (success vs failure)
 *   - Health score (0–100) exposed for UI display (e.g. shield icon fill level)
 *   - Auto-rotation: if failure rate >30% in a 60-second window, calls
 *     rotateCircuit() on the FokkTunnelEngine to switch relay paths
 *   - Degradation reason label for diagnostics UI
 *   - Per-relay latency histogram (p50, p95) for Premium users
 *   - Thread-safe via AtomicInteger / ArrayDeque with synchronized access
 *
 * Architecture note:
 *   This runs on whatever thread calls recordResult(), which will typically
 *   be the proxy intercept thread inside FokkTunnelEngine. It is intentionally
 *   lightweight (no coroutines, no Android framework deps) so it can be used
 *   in both the VPN service and test environments.
 *
 * @version 1.0
 * @since Fokk Mesh 3.2
 */
class FokkMeshHealthMonitor(
    private val onDegradationDetected: (reason: String) -> Unit = {}
) {

    companion object {
        private const val TAG = "FokkMeshHealth"

        /** Rolling window size for success/failure rate calculation */
        const val ROLLING_WINDOW = 100

        /** Failure rate threshold (0.0–1.0) that triggers auto-rotation */
        const val DEGRADATION_THRESHOLD = 0.30f

        /** Minimum number of requests before we consider failure-rate meaningful */
        const val MIN_SAMPLES_FOR_ROTATION = 10

        /** Time window in ms for rapid-failure detection (60 seconds) */
        const val RAPID_FAILURE_WINDOW_MS = 60_000L

        /** Latency bucket boundaries in ms for the histogram */
        val LATENCY_BUCKETS_MS = intArrayOf(50, 100, 200, 400, 800, 1600, 3200)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Core State
    // ─────────────────────────────────────────────────────────────────────────

    /** Rolling window: true = success, false = failure */
    private val rollingWindow = ArrayDeque<Boolean>(ROLLING_WINDOW)

    private val totalRequests = AtomicInteger(0)
    private val totalFailures = AtomicInteger(0)
    private val totalSuccesses = AtomicInteger(0)

    /** Circuit rotation count triggered by this monitor (auto-rotations only) */
    private val autoRotationCount = AtomicInteger(0)

    /** Timestamp of the last health check / auto-rotation decision */
    @Volatile var lastHealthCheckAt: Long = 0L
        private set

    /** Human-readable reason for the most recent degradation detection */
    @Volatile var degradationReason: String = "No degradation detected"
        private set

    /** Whether the circuit is currently in a degraded state */
    @Volatile var isDegraded: Boolean = false
        private set

    // Rapid-failure window tracking
    private val rapidWindowRequests = ArrayDeque<Pair<Long, Boolean>>() // (timestamp, success)
    private val rapidWindowLock = Any()

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Latency Histogram
    // ─────────────────────────────────────────────────────────────────────────

    /** Latency samples (ms) — capped at 1000 entries, older samples discarded */
    private val latencySamples = ArrayDeque<Long>(1000)
    private val latencyLock = Any()

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Recording Results
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Record the outcome of a single relay request.
     *
     * @param success  true if the relay responded correctly, false if it timed
     *                 out, returned an error, or the response was malformed
     * @param latencyMs round-trip latency for this request in milliseconds;
     *                  pass -1 if not measured (failure case)
     */
    fun recordResult(success: Boolean, latencyMs: Long = -1L) {
        val now = System.currentTimeMillis()

        // Update rolling window
        synchronized(rollingWindow) {
            if (rollingWindow.size >= ROLLING_WINDOW) rollingWindow.poll()
            rollingWindow.add(success)
        }

        // Update counters
        totalRequests.incrementAndGet()
        if (success) totalSuccesses.incrementAndGet() else totalFailures.incrementAndGet()

        // Update latency histogram
        if (latencyMs >= 0) {
            synchronized(latencyLock) {
                if (latencySamples.size >= 1000) latencySamples.poll()
                latencySamples.add(latencyMs)
            }
        }

        // Update rapid-failure window
        synchronized(rapidWindowLock) {
            rapidWindowRequests.add(Pair(now, success))
            // Prune entries older than RAPID_FAILURE_WINDOW_MS
            while (rapidWindowRequests.isNotEmpty() &&
                now - rapidWindowRequests.first().first > RAPID_FAILURE_WINDOW_MS) {
                rapidWindowRequests.poll()
            }
        }

        lastHealthCheckAt = now
        evaluateDegradation()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. Health Score
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns the current health score as an integer 0–100.
     *
     * Scoring logic:
     *   - Start at 100
     *   - Subtract based on rolling failure rate (0–30 points)
     *   - Subtract based on p95 latency penalty (0–30 points)
     *   - Subtract based on rapid-window failure burst (0–40 points)
     *   - Minimum is 0
     *
     * UI usage: render as a shield icon fill percentage, or a coloured ring.
     *   90–100 = green, 60–89 = amber, 30–59 = orange, 0–29 = red
     */
    val healthScore: Int
        get() {
            var score = 100

            // Rolling failure penalty (0–30)
            val rollingFailRate = rollingFailureRate
            score -= (rollingFailRate * 30).toInt().coerceIn(0, 30)

            // p95 latency penalty (0–30)
            val p95 = p95LatencyMs
            score -= when {
                p95 < 0   -> 0   // no data
                p95 < 200 -> 0
                p95 < 400 -> 5
                p95 < 800 -> 15
                p95 < 1600 -> 25
                else      -> 30
            }

            // Rapid-failure burst penalty (0–40)
            val rapidRate = rapidWindowFailureRate
            score -= (rapidRate * 40).toInt().coerceIn(0, 40)

            return score.coerceIn(0, 100)
        }

    /** Health level as a UI-friendly label */
    val healthLabel: String
        get() = when (healthScore) {
            in 90..100 -> "Excellent"
            in 70..89  -> "Good"
            in 50..69  -> "Fair"
            in 30..49  -> "Degraded"
            else       -> "Critical"
        }

    // ─────────────────────────────────────────────────────────────────────────
    // 5. Failure Rate Helpers
    // ─────────────────────────────────────────────────────────────────────────

    /** Failure rate in the rolling 100-request window (0.0–1.0) */
    val rollingFailureRate: Float
        get() = synchronized(rollingWindow) {
            if (rollingWindow.isEmpty()) return@synchronized 0f
            val failures = rollingWindow.count { !it }
            failures.toFloat() / rollingWindow.size.toFloat()
        }

    /** Failure rate in the last 60-second window (0.0–1.0) */
    val rapidWindowFailureRate: Float
        get() = synchronized(rapidWindowLock) {
            if (rapidWindowRequests.isEmpty()) return@synchronized 0f
            val failures = rapidWindowRequests.count { !it.second }
            failures.toFloat() / rapidWindowRequests.size.toFloat()
        }

    // ─────────────────────────────────────────────────────────────────────────
    // 6. Latency Percentiles
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * p50 latency (median) in ms, or -1 if fewer than 5 samples.
     */
    val p50LatencyMs: Long
        get() = latencyPercentile(50)

    /**
     * p95 latency in ms, or -1 if fewer than 5 samples.
     * Values >800ms indicate a struggling relay that the monitor will
     * factor into the health score and potentially rotate.
     */
    val p95LatencyMs: Long
        get() = latencyPercentile(95)

    private fun latencyPercentile(percentile: Int): Long {
        synchronized(latencyLock) {
            if (latencySamples.size < 5) return -1L
            val sorted = latencySamples.toList().sorted()
            val idx = ((percentile / 100.0) * (sorted.size - 1)).toInt()
            return sorted[idx]
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 7. Degradation Detection & Auto-Rotation
    // ─────────────────────────────────────────────────────────────────────────

    private fun evaluateDegradation() {
        val samples = synchronized(rollingWindow) { rollingWindow.size }
        if (samples < MIN_SAMPLES_FOR_ROTATION) return

        val rollingRate = rollingFailureRate
        val rapidRate = rapidWindowFailureRate
        val p95 = p95LatencyMs

        val shouldRotate = when {
            rollingRate > DEGRADATION_THRESHOLD -> {
                degradationReason = "High failure rate: %.0f%% of last $samples requests failed".format(rollingRate * 100)
                isDegraded = true
                true
            }
            rapidRate > DEGRADATION_THRESHOLD -> {
                degradationReason = "Burst failure: %.0f%% failures in last 60s window".format(rapidRate * 100)
                isDegraded = true
                true
            }
            p95 >= 0 && p95 > 2000 -> {
                degradationReason = "High latency: p95 = ${p95}ms (threshold: 2000ms)"
                isDegraded = true
                true
            }
            else -> {
                isDegraded = false
                false
            }
        }

        if (shouldRotate) {
            Log.w(TAG, "Degradation detected — $degradationReason. Triggering auto-rotation.")
            autoRotationCount.incrementAndGet()
            onDegradationDetected(degradationReason)
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 8. Telemetry Export
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns a map of health statistics for display in the Fokk Mesh premium
     * telemetry panel or for logging/analytics.
     */
    fun getTelemetrySummary(): Map<String, String> {
        return mapOf(
            "health_score"        to "$healthScore / 100",
            "health_label"        to healthLabel,
            "is_degraded"         to isDegraded.toString(),
            "degradation_reason"  to degradationReason,
            "total_requests"      to totalRequests.get().toString(),
            "total_successes"     to totalSuccesses.get().toString(),
            "total_failures"      to totalFailures.get().toString(),
            "rolling_fail_rate"   to "%.1f%%".format(rollingFailureRate * 100),
            "rapid_fail_rate"     to "%.1f%%".format(rapidWindowFailureRate * 100),
            "p50_latency_ms"      to if (p50LatencyMs >= 0) "${p50LatencyMs}ms" else "N/A",
            "p95_latency_ms"      to if (p95LatencyMs >= 0) "${p95LatencyMs}ms" else "N/A",
            "auto_rotations"      to autoRotationCount.get().toString(),
            "last_check_at"       to if (lastHealthCheckAt > 0)
                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US)
                    .format(java.util.Date(lastHealthCheckAt))
                else "Never"
        )
    }

    /**
     * Resets all counters and rolling windows. Called when a new circuit is
     * established (manual or auto-rotation) so old relay stats don't pollute
     * the new circuit's health score.
     */
    fun reset() {
        synchronized(rollingWindow) { rollingWindow.clear() }
        synchronized(rapidWindowLock) { rapidWindowRequests.clear() }
        synchronized(latencyLock) { latencySamples.clear() }
        totalRequests.set(0)
        totalFailures.set(0)
        totalSuccesses.set(0)
        isDegraded = false
        degradationReason = "No degradation detected"
        lastHealthCheckAt = 0L
        Log.d(TAG, "Health monitor reset for new circuit.")
    }
}
