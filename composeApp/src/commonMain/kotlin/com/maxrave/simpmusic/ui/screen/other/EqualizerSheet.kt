package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.maxrave.simpmusic.expect.audio.rememberAudioEffects
import com.maxrave.simpmusic.ui.theme.typo

private val Green = Color(0xFF1ED760)
private val CardBg = Color(0xFF181818)
private val Bg = Color(0xFF121212)
private val SubText = Color(0xFFB3B3B3)

private fun freqLabel(hz: Int): String = if (hz >= 1000) "${hz / 1000}kHz" else "${hz}Hz"

private fun dbLabel(mdB: Int): String {
    val db = mdB / 100 // integer dB for display
    return if (db > 0) "+$db dB" else "$db dB"
}

@Composable
fun EqualizerSheet(
    audioSessionId: Int,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val fx = rememberAudioEffects(audioSessionId)

        var bassOn by remember { mutableStateOf(fx.isBassBoostEnabled()) }
        var bassStrength by remember { mutableStateOf(fx.getBassStrength().toFloat()) }
        var eqOn by remember { mutableStateOf(fx.isEqEnabled()) }
        var surroundOn by remember { mutableStateOf(fx.isSurroundEnabled()) }
        var surroundStrength by remember { mutableStateOf(fx.getSurroundStrength().toFloat()) }
        val bandLevels = remember {
            mutableStateListOf<Float>().apply {
                fx.bands.forEach { add(fx.getBandLevelMdB(it.index).toFloat()) }
            }
        }

        Box(Modifier.fillMaxSize().background(Bg)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Equalizer & Bass", style = typo().titleLarge, color = Color.White)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Text("✕", color = Color.White, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.size(8.dp))

                if (!fx.available) {
                    InfoCard("▶  Play a song first, then reopen this screen — the equalizer attaches to the music that's playing.")
                    Spacer(Modifier.size(12.dp))
                }

                // ---- Extra Bass ----
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("🔊  Extra Bass", style = typo().titleMedium, color = Color.White)
                                Text("Adds low-end punch without burying vocals.", style = typo().bodySmall, color = SubText)
                            }
                            Switch(
                                checked = bassOn,
                                onCheckedChange = {
                                    bassOn = it
                                    if (it && bassStrength <= 0f) bassStrength = 400f
                                    fx.setBassStrength(bassStrength.toInt())
                                    fx.setBassBoostEnabled(it)
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = Green, checkedThumbColor = Color.Black),
                            )
                        }
                        if (bassOn) {
                            Spacer(Modifier.size(10.dp))
                            Text("Strength: ${(bassStrength / 10).toInt()}%", style = typo().bodyMedium, color = Color.White)
                            Slider(
                                value = bassStrength,
                                onValueChange = {
                                    bassStrength = it
                                    fx.setBassStrength(it.toInt())
                                },
                                valueRange = 0f..1000f,
                                colors = SliderDefaults.colors(thumbColor = Green, activeTrackColor = Green),
                            )
                            val warn = bassStrength > 700f
                            Text(
                                if (warn) "⚠ Above 70% can sound muddy on most earphones." else "Sweet spot: 30–50%. Bass you feel, not boom that ruins the mix.",
                                style = typo().bodySmall,
                                color = if (warn) Color(0xFFFFB4AB) else SubText,
                            )
                        }
                    }
                }

                Spacer(Modifier.size(12.dp))

                // ---- Surround Sound (3D) ----
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("🎧  Surround Sound (3D)", style = typo().titleMedium, color = Color.White)
                                Text("Virtual surround — feel the music around you. Best with headphones.", style = typo().bodySmall, color = SubText)
                            }
                            Switch(
                                checked = surroundOn,
                                onCheckedChange = {
                                    surroundOn = it
                                    if (it && surroundStrength <= 0f) surroundStrength = 600f
                                    fx.setSurroundStrength(surroundStrength.toInt())
                                    fx.setSurroundEnabled(it)
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = Green, checkedThumbColor = Color.Black),
                            )
                        }
                        if (surroundOn) {
                            Spacer(Modifier.size(10.dp))
                            Text("Width: ${(surroundStrength / 10).toInt()}%", style = typo().bodyMedium, color = Color.White)
                            Slider(
                                value = surroundStrength,
                                onValueChange = {
                                    surroundStrength = it
                                    fx.setSurroundStrength(it.toInt())
                                },
                                valueRange = 0f..1000f,
                                colors = SliderDefaults.colors(thumbColor = Green, activeTrackColor = Green),
                            )
                            if (!fx.surroundSupported) {
                                Text("Your device reports limited support — the effect may be subtle.", style = typo().bodySmall, color = SubText)
                            }
                        }
                    }
                }

                Spacer(Modifier.size(12.dp))

                // ---- Equalizer ----
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Equalizer", style = typo().titleMedium, color = Color.White)
                                Text(
                                    if (fx.numberOfBands > 0) "${fx.numberOfBands}-band · ${dbLabel(fx.minLevelMdB)} to ${dbLabel(fx.maxLevelMdB)}" else "Not available",
                                    style = typo().bodySmall,
                                    color = SubText,
                                )
                            }
                            Switch(
                                checked = eqOn,
                                onCheckedChange = { eqOn = it; fx.setEqEnabled(it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = Green, checkedThumbColor = Color.Black),
                            )
                        }
                        if (eqOn && fx.numberOfBands > 0) {
                            Spacer(Modifier.size(8.dp))
                            fx.bands.forEach { band ->
                                val level = bandLevels.getOrElse(band.index) { 0f }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(freqLabel(band.centerFreqHz), style = typo().bodySmall, color = Color.White, modifier = Modifier.width(56.dp))
                                    Slider(
                                        value = level,
                                        onValueChange = { v ->
                                            bandLevels[band.index] = v
                                            fx.setBandLevelMdB(band.index, v.toInt())
                                        },
                                        valueRange = fx.minLevelMdB.toFloat()..fx.maxLevelMdB.toFloat(),
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(thumbColor = Green, activeTrackColor = Green),
                                    )
                                    Text(dbLabel(level.toInt()), style = typo().bodySmall, color = SubText, modifier = Modifier.width(52.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.size(12.dp))
                GuideCard()
                Spacer(Modifier.size(12.dp))
                DolbyNote()
                Spacer(Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun InfoCard(text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2A1E)), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text, style = typo().bodyMedium, color = Color.White, modifier = Modifier.padding(14.dp))
    }
}

@Composable
private fun GuideCard() {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("How to use it", style = typo().titleMedium, color = Color.White)
            guideLine("60 Hz", "Sub-bass — power & rumble. Boost a little for more thump.")
            guideLine("150–250 Hz", "Bass & warmth. Too much here = muddy / boomy.")
            guideLine("400–800 Hz", "Body. Cut slightly if it sounds boxy.")
            guideLine("1–2 kHz", "Vocals & instrument presence.")
            guideLine("3–5 kHz", "Clarity & attack. Too much = harsh/fatiguing.")
            guideLine("8–16 kHz", "Air & sparkle. Too much = hissy 's' sounds.")
            Spacer(Modifier.size(6.dp))
            Text("Safe limits", style = typo().titleMedium, color = Green)
            Text(
                "• Boost gently: stay within +3 to +6 dB per band.\n" +
                    "• Prefer cutting bands you don't want over boosting everything.\n" +
                    "• If you push a band hard, lower the overall volume to avoid clipping/distortion.\n" +
                    "• For more bass, use the Extra Bass slider rather than maxing 60–150 Hz — it sounds cleaner.",
                style = typo().bodySmall,
                color = SubText,
            )
        }
    }
}

@Composable
private fun DolbyNote() {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("🎶  Dolby Atmos", style = typo().titleMedium, color = Color.White)
            Text(
                "Dolby Atmos lives in your phone's system, not the app — but it processes everything Audiva plays. " +
                    "Turn it on in Phone Settings → Sound → Dolby Atmos and it applies to Audiva automatically.",
                style = typo().bodySmall,
                color = SubText,
            )
        }
    }
}

@Composable
private fun guideLine(band: String, what: String) {
    Row {
        Text(band, style = typo().bodySmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.width(96.dp))
        Text(what, style = typo().bodySmall, color = SubText, modifier = Modifier.weight(1f))
    }
}
