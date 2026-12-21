package com.picpocket.app.hardware

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Lightweight zero-permission audio parking-sensor chimes for eyes-free leveling
 * (high overhead flatlays, propped-up selfies, and low architectural shots).
 */
class ParkingSensorTone {

    private var toneGen: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 42)
    }.getOrNull()

    private var lastTickMs = 0L

    fun pingProximity(alignmentPct: Float) {
        val now = System.currentTimeMillis()
        // Faster pulse as phone gets closer to dead-level (450ms down to 170ms)
        val intervalMs = (480L - (alignmentPct.coerceIn(0f, 1f) * 290f).toLong()).coerceAtLeast(180L)
        if (now - lastTickMs < intervalMs) return
        lastTickMs = now
        val tone = if (alignmentPct > 0.85f) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP
        runCatching { toneGen?.startTone(tone, 55) }
    }

    fun chimeLocked() {
        val now = System.currentTimeMillis()
        if (now - lastTickMs < 900L) return
        lastTickMs = now
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 110) }
    }

    fun chimeCountdownTick(isFinal: Boolean) {
        val tone = if (isFinal) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP
        runCatching { toneGen?.startTone(tone, if (isFinal) 140 else 80) }
    }

    fun release() {
        runCatching { toneGen?.release() }
        toneGen = null
    }
}
