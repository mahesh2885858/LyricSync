package com.mahesh.lyricsync.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mahesh.lyricsync.screens.LyricItem
import java.util.UUID

@Composable
fun ManualLyricsEditor(onClose: () -> Unit, updateLyrics: (List<LyricItem>) -> Boolean) {
    val lyrics = remember { mutableStateOf("") }

    val onDone = {
        val list = lyrics.value
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { LyricItem(UUID.randomUUID(), it, 0, positionLabel = "[00:00.00]") }
            .toList()
        updateLyrics(list)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp,0.dp)
            .imePadding()
            .background(color = Color.Transparent, shape = RoundedCornerShape(4.dp))

    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Button(onClick = { onClose() }) {
                Text("Cancel")
            }

            Button(onClick = {
                onDone()
                onClose()
            }) {
                Text("Done")
            }


        }
        TextField(
            value = lyrics.value,
            onValueChange = { text -> lyrics.value = text },
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(4.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

    }
}
