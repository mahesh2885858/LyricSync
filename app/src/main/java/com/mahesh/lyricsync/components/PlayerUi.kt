package com.mahesh.lyricsync.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.exoplayer.ExoPlayer
import coil3.compose.AsyncImage
import com.mahesh.lyricsync.R
import com.mahesh.lyricsync.audioViewModel.AudioFileModel

@Composable
fun PlayerUI(
    modifier: Modifier,
    audio: AudioFileModel?,
    player: ExoPlayer,
    isPlaying: Boolean,
    currentPos:Long
) {
    val rotation = remember { Animatable(0f) }


    val formatTimestampToLabel={timestamp:Long->
        val totalSeconds=timestamp/1000
        val minutes=totalSeconds/60
        val remainingSeconds=totalSeconds%60
        if(timestamp<=0){
         "00:00"
        }else{

        "%02d:%02d".format(minutes,remainingSeconds)
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                rotation.animateTo(
                    targetValue = rotation.value + 360f,
                    animationSpec = tween(
                        durationMillis = 5_000,
                        easing = LinearEasing
                    )
                )
            }
        }
    }

    val onIconPress = {
        if (isPlaying) {
            player.pause()
        } else {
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
            Column(
                modifier = modifier
                    .width(60.dp)
                    .height(70.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (audio !== null && audio.albumCover !== null) {

                    AsyncImage(
                        model = audio.albumCover,
                        contentDescription = "Image album cover",
                        modifier = modifier
                            .width(50.dp).height(50.dp)
                            .clip(CircleShape)
                            .graphicsLayer(rotationZ = rotation.value)
                    )
                    Text(
                        text = "${formatTimestampToLabel(currentPos)}/${formatTimestampToLabel(player.duration)}",
                        fontSize = 10.sp
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    Text(
                        (audio?.name ?: "Something").substringBeforeLast("."),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee()
                    )
                }
                Row(
                    modifier = modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround

                    ) {
                    IconButton(
                        modifier = modifier.size(24.dp),
                        onClick = { player.seekBack() }

                    ) {
                        Icon(
                            painter = painterResource( R.drawable.fast_rewind),
                            contentDescription = "Play/pause"

                        )
                    }
                    IconButton(
                        modifier = modifier.size(24.dp),
                        onClick = { onIconPress() }
                    ) {
                        Icon(
                            painter = painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                            contentDescription = "Play/pause"

                        )
                    }
                    IconButton(
                        modifier = modifier.size(24.dp),
                        onClick = { player.seekForward() }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.fast_forward),
                            contentDescription = "Play/pause"

                        )
                    }
                }
            }
        }

    }
}