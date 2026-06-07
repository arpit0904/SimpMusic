package com.maxrave.simpmusic.expect.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberAudioEffects(audioSessionId: Int): AudioEffectsController = remember { NoopAudioEffects }

private object NoopAudioEffects : AudioEffectsController {
    override val available: Boolean = false
    override val numberOfBands: Int = 0
    override val minLevelMdB: Int = -1500
    override val maxLevelMdB: Int = 1500
    override val bands: List<EqBandInfo> = emptyList()
    override val presetNames: List<String> = emptyList()

    override fun isEqEnabled(): Boolean = false
    override fun setEqEnabled(enabled: Boolean) {}
    override fun getBandLevelMdB(index: Int): Int = 0
    override fun setBandLevelMdB(index: Int, mdB: Int) {}
    override fun usePreset(index: Int) {}
    override fun isBassBoostEnabled(): Boolean = false
    override fun setBassBoostEnabled(enabled: Boolean) {}
    override fun getBassStrength(): Int = 0
    override fun setBassStrength(perMille: Int) {}

    override val surroundSupported: Boolean = false
    override fun isSurroundEnabled(): Boolean = false
    override fun setSurroundEnabled(enabled: Boolean) {}
    override fun getSurroundStrength(): Int = 0
    override fun setSurroundStrength(perMille: Int) {}
}
