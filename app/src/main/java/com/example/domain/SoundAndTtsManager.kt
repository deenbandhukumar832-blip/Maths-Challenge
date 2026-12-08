package com.example.domain

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Lightweight audio feedback (synthesized tones via ToneGenerator) and
 * offline-capable Android Text-to-Speech narration in English and Hindi.
 */
class SoundAndTtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = (status == TextToSpeech.SUCCESS)
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_ACK, 120)
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_NACK, 160)
    }

    fun playVictory(enabled: Boolean) {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_BEEP2, 220)
    }

    private fun playTone(tone: Int, durationMs: Int) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            tg.startTone(tone, durationMs)
            tg.release()
        } catch (_: Exception) {
            // Safely ignore on headless/muted devices
        }
    }

    fun speak(text: String, lang: String) {
        val engine = tts ?: return
        if (!ttsReady) return
        try {
            val locale = if (lang == "hi") Locale("hi", "IN") else Locale("en", "IN")
            val result = engine.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.US
            }
            val cleaned = text
                .replace("×", if (lang == "hi") " गुणा " else " times ")
                .replace("÷", if (lang == "hi") " भाग " else " divided by ")
                .replace("−", if (lang == "hi") " घटाव " else " minus ")
                .replace("+", if (lang == "hi") " जोड़ " else " plus ")
                .replace("=", if (lang == "hi") " बराबर " else " equals ")
            engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "mc_tts_${System.currentTimeMillis()}")
        } catch (_: Exception) {
            // Safely ignore TTS issues
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
