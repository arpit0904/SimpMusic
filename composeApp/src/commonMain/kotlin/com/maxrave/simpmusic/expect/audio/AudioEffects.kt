package com.maxrave.simpmusic.expect.audio

import androidx.compose.runtime.Composable

/** One equalizer band exposed by the device. */
data class EqBandInfo(
    val index: Int,
    val centerFreqHz: Int,
)

/**
 * Platform controller for the in-app Equalizer + Bass Boost (Audiva "professional EQ").
 * Backed by the device audio engine (android.media.audiofx) on Android; no-op on desktop.
 */
interface AudioEffectsController {
    /** True only when a valid audio session was found and effects attached (i.e. something is/was playing). */
    val available: Boolean
    val numberOfBands: Int
    val minLevelMdB: Int // millibels, e.g. -1500 (= -15 dB)
    val maxLevelMdB: Int // millibels, e.g.  1500 (= +15 dB)
    val bands: List<EqBandInfo>
    val presetNames: List<String>

    fun isEqEnabled(): Boolean
    fun setEqEnabled(enabled: Boolean)
    fun getBandLevelMdB(index: Int): Int
    fun setBandLevelMdB(index: Int, mdB: Int)
    fun usePreset(index: Int)

    fun isBassBoostEnabled(): Boolean
    fun setBassBoostEnabled(enabled: Boolean)
    fun getBassStrength(): Int // 0..1000
    fun setBassStrength(perMille: Int)

    // Virtual surround / 3D spatialization (best on headphones)
    val surroundSupported: Boolean
    fun isSurroundEnabled(): Boolean
    fun setSurroundEnabled(enabled: Boolean)
    fun getSurroundStrength(): Int // 0..1000
    fun setSurroundStrength(perMille: Int)
}

@Composable
expect fun rememberAudioEffects(audioSessionId: Int): AudioEffectsController
