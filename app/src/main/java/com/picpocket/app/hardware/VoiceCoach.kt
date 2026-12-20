package com.picpocket.app.hardware

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Hands-free on-device Android TTS coach with smart debouncing so cues stay crisp
 * and never talk over each other when styling food, outfits, or portraits.
 */
class VoiceCoach(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var lastSpokenText = ""
    private var lastSpokenMs = 0L

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
                tts?.setSpeechRate(1.04f)
                ready = true
            }
        }
    }

    fun speak(message: String, force: Boolean = false) {
        if (!ready || message.isBlank()) return
        val now = System.currentTimeMillis()
        if (!force && (message == lastSpokenText && now - lastSpokenMs < 6_000L)) return
        if (!force && now - lastSpokenMs < 2_800L) return

        lastSpokenText = message
        lastSpokenMs = now
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "picpocket_cue_$now")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
