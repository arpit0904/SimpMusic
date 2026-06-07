package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.baseline_pause_24
import simpmusic.composeapp.generated.resources.baseline_play_arrow_24

@Composable
fun RippleIconButton(
    resId: DrawableResource,
    modifier: Modifier = Modifier,
    fillMaxSize: Boolean = false,
    tint: Color = Color.White,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            painterResource(resId),
            null,
            tint = tint,
            modifier = if (fillMaxSize) Modifier.fillMaxSize().padding(4.dp) else Modifier,
        )
    }
}

@Composable
fun PlayPauseButton(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    filledGreen: Boolean = false,
    onClick: () -> Unit,
) {
    val res =
        if (!isPlaying) {
            Res.drawable.baseline_play_arrow_24
        } else {
            Res.drawable.baseline_pause_24
        }
    if (filledGreen) {
        // Spotify-style: solid green circle with a black icon
        Box(
            modifier =
                modifier
                    .clip(CircleShape)
                    .background(Color(0xFF1ED760))
                    .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(res),
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.fillMaxSize(0.55f),
            )
        }
    } else {
        RippleIconButton(
            res,
            modifier = modifier,
            onClick = onClick,
        )
    }
}
