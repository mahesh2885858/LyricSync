package com.mahesh.lyricsync.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import coil3.compose.AsyncImage
import com.mahesh.lyricsync.R
import com.mahesh.lyricsync.audioViewModel.AudioFileModel

@Composable
fun PlayerUI(
    modifier: Modifier,
    audio: AudioFileModel?,
    player: ExoPlayer,
    isPlaying: Boolean
) {
    val transition = rememberInfiniteTransition(label = "circle animation")
    val rotation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val onIconPress={
        if(isPlaying){
            player.pause()
        }else{
            player.play()
        }

    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceBright)
            .navigationBarsPadding()
            .padding(12.dp, 12.dp)
    ) {
        Row(
            modifier = modifier.padding(12.dp, 0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)

        ) {
            Box(
                modifier = modifier
                    .width(50.dp)
                    .height(50.dp)
            ) {
                if (audio !== null && audio.albumCover !== null) {

                    AsyncImage(
                        model = audio.albumCover,
                        contentDescription = "Image album cover",
                        modifier = modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .graphicsLayer(rotationZ = rotation.value)
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box() {
                    Text(
                        audio?.name ?: "Something",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee()
                    )
                }
                Box(
                    modifier = modifier.align(Alignment.CenterHorizontally),

                    ) {
                    IconButton(
                        modifier = modifier.size(24.dp),
                        onClick = {onIconPress()}
                    ) {
                        Icon(
                            painter = painterResource(if(isPlaying)R.drawable.ic_pause else R.drawable.ic_play_arrow),
                            contentDescription = "Play/pause"

                        )
                    }
                }
            }
        }

    }
}