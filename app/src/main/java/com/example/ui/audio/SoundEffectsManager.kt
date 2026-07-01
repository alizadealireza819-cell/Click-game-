package com.example.ui.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundEffectsManager {
    private var toneGenerator: ToneGenerator? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (e: Exception) {
            Log.e("SoundEffectsManager", "Failed to initialize ToneGenerator", e)
        }
    }

    fun playClick() {
        scope.launch {
            try {
                // Short retro high click
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 50)
            } catch (e: Exception) {
                // Fail-silent
            }
        }
    }

    fun playUpgrade() {
        scope.launch {
            try {
                // Pleasant rising chime
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 80)
                delay(90)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
            } catch (e: Exception) {
                // Fail-silent
            }
        }
    }

    fun playPowerUp() {
        scope.launch {
            try {
                // High frequency hyper-charge sound sequence
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
            } catch (e: Exception) {
                // Fail-silent
            }
        }
    }

    fun playAchievement() {
        scope.launch {
            try {
                // Legendary multi-step fanfare chime
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 250)
            } catch (e: Exception) {
                // Fail-silent
            }
        }
    }
}
