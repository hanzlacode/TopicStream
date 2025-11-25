package com.brogaming.topicstream.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.brogaming.topicstream.data.model.VideoEntity
import kotlin.math.roundToInt

@Composable
fun SmallVideoRow(
    video: VideoEntity,
    onClick: (String) -> Unit,
//    onDelete: (VideoEntity) -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }

    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = tween(200),
        label = "swipe"
    )

    val deleteThreshold = -200f

    Box(
        modifier = Modifier
            .fillMaxWidth().padding(2.dp)
//            .pointerInput(video.videoId) {
//                detectHorizontalDragGestures(
//                    onHorizontalDrag = { change, dragAmount ->
//                        change.consume()
//
//                        // allow only left swiping
//                        val newValue = offsetX + dragAmount
//                        if (newValue <= 0) offsetX = newValue
//                    },
//                    onDragEnd = {
//                        if (offsetX < deleteThreshold) {
//                            offsetX = -1000f
//                            onDelete(video)
//                        } else {
//                            offsetX = 0f
//                        }
//                    }
//                )
//            }
    ) {
        // Background delete area
        if (animatedOffsetX < 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Red),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(end = 20.dp)
                )
            }
        }

        // Foreground content
        Row(
            modifier = Modifier
                .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
                .fillMaxWidth()
                .clickable { onClick(video.videoId) }
//                .padding(6.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(video.thumbnailUrl),
                contentDescription = null,
                modifier = Modifier
                    .width(150.dp)
                    .height(90.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(video.title, fontWeight = FontWeight.SemiBold, maxLines = 2)
                video.channelName?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
                video.uploadDate?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
