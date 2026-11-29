package com.mahesh.lyricsync.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mahesh.lyricsync.R
import com.mahesh.lyricsync.screens.LyricItem
import java.util.UUID

@Composable
fun LyricItemUi(item: LyricItem, getTimeStamp: (UUID) -> Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp, 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(item.positionLabel, modifier = Modifier.alpha(0.5f))
            Text(item.text, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .width(30.dp)
            ) {
                IconButton(onClick = {
                    getTimeStamp(item.id)
                }, modifier = Modifier.fillMaxSize().alpha(0.8f)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_time),
                        contentDescription = "sync time",
                    )
                }
            }
        }
    }
}