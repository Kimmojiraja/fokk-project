package com.adshield.app.engine

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Process
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Local, on-device beat detector for ondwave Halo.
 *
 * Reads short PCM frames from the microphone, finds loud onsets (drum hits, claps,
 * strums) and estimates the tempo from those onsets with [HaloBeatTracker].
 * Audio is only analysed in memory. Nothing is recorded, stored, logged or sent anywhere.
 */
class HaloMicBeatDetector {

    interface Listener {
        /** Called on a background thread, roughly 20 times a second. */
        fun onMicBeat(level: Float, bpm: Float, confidence: Float, onset: Boolean)
    }

    @Volatile
    var listener: Listener? = null

    private val running = AtomicBoolean(false)
    private var worker: Thread? = null
    private val tracker = HaloBeatTracker()
    private var audioRecord: AudioRecord? = null

    val isRunning: Boolean get() = running.get()

    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        if (running.get()) return true
        val record = openRecord() ?: return false
        audioRecord = record
        tracker.clear()
        running.set(true)
        val t = Thread({ readLoop(record) }, "HaloMicBeat")
        t.isDaemon = true
        worker = t
        try {
            t.start()
        } catch (_: Throwable) {
            running.set(false)
            audioRecord = null
            runCatching { record.release() }
            return false
        }
        return true
    }

    fun stop() {
        running.set(false)
        val r = audioRecord
        audioRecord = null
        runCatching { r?.stop() }
        val t = worker
        worker = null
        if (t != null && t !== Thread.currentThread()) {
            try {
                t.join(300)
            } catch (_: InterruptedException) {
            }
        }
        runCatching { r?.release() }
    }

    @SuppressLint("MissingPermission")
    private fun openRecord(): AudioRecord? {
        val sampleRate = 22050
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return null
        val bufSize = maxOf(minBuf * 2, sampleRate / 5)
        val sources = intArrayOf(
            MediaRecorder.AudioSource.UNPROCESSED,
            MediaRecorder.AudioSource.MIC
        )
        for (source in sources) {
            val record = try {
                AudioRecord(
                    source,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufSize
                )
            } catch (_: Throwable) {
                null
            } ?: continue
            if (record.state == AudioRecord.STATE_INITIALIZED) return record
            runCatching { record.release() }
        }
        return null
    }

    private fun readLoop(record: AudioRecord) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        val frame = 1024 // about 46 ms at 22 kHz
        val pcm = ShortArray(frame)
        var envelope = 0f
        var lastOnsetMs = 0L
        try {
            record.startRecording()
            while (running.get()) {
                val n = record.read(pcm, 0, frame)
                if (n <= 0) {
                    if (n == AudioRecord.ERROR_INVALID_OPERATION || n == AudioRecord.ERROR_BAD_VALUE) break
                    continue
                }
                var sum = 0f
                var i = 0
                while (i < n) {
                    val s = pcm[i] / 32768f
                    sum += s * s
                    i++
                }
                val rms = sqrt(sum / n)
                val level = (rms * 5f).coerceIn(0f, 1f)
                val now = SystemClock.uptimeMillis()
                val flux = maxOf(0f, rms - envelope)
                envelope = envelope * 0.80f + rms * 0.20f
                // A hit needs a real sound in the room: quiet noise must not pulse the glow.
                val onset = flux > 0.045f && rms > 0.02f && now - lastOnsetMs > 200L
                if (onset) lastOnsetMs = now
                tracker.push(min(1f, flux * 8f), now)
                listener?.onMicBeat(level, tracker.bpm, tracker.confidence, onset)
            }
        } catch (_: Throwable) {
            // Fall through to cleanup.
        } finally {
            running.set(false)
            runCatching { record.stop() }
        }
    }
}
