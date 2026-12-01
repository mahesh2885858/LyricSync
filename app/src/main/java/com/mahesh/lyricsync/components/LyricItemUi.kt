package com.mahesh.lyricsync.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mahesh.lyricsync.R
import com.mahesh.lyricsync.screens.LyricItem
import java.util.UUID


@Composable
fun LyricItemUi(item: LyricItem, getTimeStamp: (UUID) -> Unit, deleteLyric: (UUID) -> Unit,error: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp).then(if(error) Modifier.border(2.dp,Color.Red.copy(0.5f), RoundedCornerShape(8.dp)) else Modifier)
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
            Column(
                modifier = Modifier
                    .fillMaxHeight()
            ) {
                IconButton(
                    onClick = {
                        expanded = !expanded
                    }, modifier = Modifier
                        .alpha(0.8f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.more_vert),
                        contentDescription = "sync time",
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = {
                                expanded = false
                                deleteLyric(item.id)
                            }
                        )
//                        DropdownMenuItem(
//                            text = { Text("") },
//                            onClick = { /* Do something... */ }
//                        )
                    }
                }

                IconButton(
                    onClick = {
                        getTimeStamp(item.id)
                    }, modifier = Modifier
                        .alpha(0.8f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_time),
                        contentDescription = "sync time",
                    )
                }
            }
        }
    }
}