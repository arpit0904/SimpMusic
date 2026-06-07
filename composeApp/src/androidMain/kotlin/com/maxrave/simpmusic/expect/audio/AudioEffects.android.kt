package com.maxrave.simpmusic.expect.audio

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAudioEffects(audioSessionId: Int): AudioEffectsController {
    val context = LocalContext.current.applicationContext
    return remember(audioSessionId) { AndroidAudioEffects.bind(context, audioSessionId) }
}

/** Effects live in a process-wide holder so they stay attached while music plays, across screens/tracks. */
private object Holder {
    var equalizer: Equalizer? = null
    var bassBoost: BassBoost? = null
    var virtualizer: Virtualizer? = null
    var sessionId: Int = 0
}

class AndroidAudioEffects private constructor(
    private val prefs: SharedPreferences,
) : AudioEffectsController {
    override var available: Boolean = false
        private set
    override var numberOfBands: Int = 0
        private set
    override var minLevelMdB: Int = -1500
        private set
    override var maxLevelMdB: Int = 1500
        private set
    override var bands: List<EqBandInfo> = emptyList()
        private set
    override var presetNames: List<String> = emptyList()
        private set
    override var surroundSupported: Boolean = false
        private set

    companion object {
        private const val PREFS = "audiva_eq"
        fun bind(context: Context, sessionId: Int): AndroidAudioEffects {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return AndroidAudioEffects(prefs).also { it.attach(sessionId) }
        }
    }

    private fun attach(sessionId: Int) {
        if (sessionId == 0) {
            available = false
            return
        }
        try {
            if (Holder.equalizer == null || Holder.sessionId != sessionId) {
                runCatching { Holder.equalizer?.release() }
                runCatching { Holder.bassBoost?.release() }
                runCatching { Holder.virtualizer?.release() }
                Holder.equalizer = Equalizer(1000, sessionId)
                Holder.bassBoost = BassBoost(1000, sessionId)
                Holder.virtualizer = Virtualizer(1000, sessionId)
                Holder.sessionId = sessionId
                restore()
            }
            val eq = Holder.equalizer!!
            numberOfBands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            minLevelMdB = range[0].toInt()
            maxLevelMdB = range[1].toInt()
            bands = (0 until numberOfBands).map { EqBandInfo(it, eq.getCenterFreq(it.toShort()) / 1000) }
            presetNames = (0 until eq.numberOfPresets.toInt()).map { eq.getPresetName(it.toShort()) }
            surroundSupported = runCatching { Holder.virtualizer?.strengthSupported == true }.getOrDefault(false)
            available = true
        } catch (t: Throwable) {
            available = false
        }
    }

    private fun restore() {
        val eq = Holder.equalizer ?: return
        val bb = Holder.bassBoost ?: return
        runCatching {
            eq.enabled = prefs.getBoolean("eq_on", false)
            for (i in 0 until eq.numberOfBands.toInt()) {
                val saved = prefs.getInt("band_$i", Int.MIN_VALUE)
                if (saved != Int.MIN_VALUE) eq.setBandLevel(i.toShort(), saved.toShort())
            }
        }
        runCatching {
            if (bb.strengthSupported) bb.setStrength(prefs.getInt("bass_strength", 400).coerceIn(0, 1000).toShort())
            bb.enabled = prefs.getBoolean("bass_on", false)
        }
        Holder.virtualizer?.let { vz ->
            runCatching {
                if (vz.strengthSupported) vz.setStrength(prefs.getInt("surround_strength", 600).coerceIn(0, 1000).toShort())
                vz.enabled = prefs.getBoolean("surround_on", false)
            }
        }
    }

    override fun isEqEnabled(): Boolean = runCatching { Holder.equalizer?.enabled == true }.getOrDefault(false)

    override fun setEqEnabled(enabled: Boolean) {
        runCatching { Holder.equalizer?.enabled = enabled }
        prefs.edit().putBoolean("eq_on", enabled).apply()
    }

    override fun getBandLevelMdB(index: Int): Int =
        runCatching { Holder.equalizer!!.getBandLevel(index.toShort()).toInt() }.getOrDefault(0)

    override fun setBandLevelMdB(index: Int, mdB: Int) {
        runCatching { Holder.equalizer?.setBandLevel(index.toShort(), mdB.toShort()) }
        prefs.edit().putInt("band_$index", mdB).apply()
    }

    override fun usePreset(index: Int) {
        val eq = Holder.equalizer ?: return
        runCatching { eq.usePreset(index.toShort()) }
        val e = prefs.edit()
        runCatching {
            for (i in 0 until eq.numberOfBands.toInt()) e.putInt("band_$i", eq.getBandLevel(i.toShort()).toInt())
        }
        e.apply()
    }

    override fun isBassBoostEnabled(): Boolean = runCatching { Holder.bassBoost?.enabled == true }.getOrDefault(false)

    override fun setBassBoostEnabled(enabled: Boolean) {
        runCatching { Holder.bassBoost?.enabled = enabled }
        prefs.edit().putBoolean("bass_on", enabled).apply()
    }

    override fun getBassStrength(): Int =
        runCatching { Holder.bassBoost!!.roundedStrength.toInt() }.getOrDefault(prefs.getInt("bass_strength", 400))

    override fun setBassStrength(perMille: Int) {
        val v = perMille.coerceIn(0, 1000)
        runCatching { if (Holder.bassBoost?.strengthSupported == true) Holder.bassBoost?.setStrength(v.toShort()) }
        prefs.edit().putInt("bass_strength", v).apply()
    }

    override fun isSurroundEnabled(): Boolean = runCatching { Holder.virtualizer?.enabled == true }.getOrDefault(false)

    override fun setSurroundEnabled(enabled: Boolean) {
        runCatching { Holder.virtualizer?.enabled = enabled }
        prefs.edit().putBoolean("surround_on", enabled).apply()
    }

    override fun getSurroundStrength(): Int =
        runCatching { Holder.virtualizer!!.roundedStrength.toInt() }.getOrDefault(prefs.getInt("surround_strength", 600))

    override fun setSurroundStrength(perMille: Int) {
        val v = perMille.coerceIn(0, 1000)
        runCatching { if (Holder.virtualizer?.strengthSupported == true) Holder.virtualizer?.setStrength(v.toShort()) }
        prefs.edit().putInt("surround_strength", v).apply()
    }
}
