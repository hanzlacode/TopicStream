package com.brogaming.topicstream.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.brogaming.topicstream.data.model.VideoEntity
import com.brogaming.topicstream.ui.viewmodel.ViewModel

//import com.brogaming.topicstream.data.api.YouTubeVideoItem
//import com.brogaming.topicstream.ui.screens.formatTimeAgo

@Composable
fun VideoCard(navController:NavHostController,video: VideoEntity,modifier: Modifier) {
    var expanded by remember { mutableStateOf(false) }
val viewModel: ViewModel = hiltViewModel()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate("videoPlayer/${video.videoId}")
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box {
                Image(
                    painter = rememberAsyncImagePainter(video.thumbnailUrl),
                    contentDescription = video.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.align(Alignment.BottomEnd)) {
                    IconButton(
                        onClick = { expanded = true },
                        modifier = Modifier
//                        .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                CircleShape
                            )
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(
                        expanded = expanded,
//                    modifier = Modifier.align(Alignment.BottomEnd),
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(text = { Text("Add to Watchlist") }, onClick = { viewModel.saveWatchLater(video.videoId); expanded = false })
                        DropdownMenuItem(text = { Text("Add to Favorites") }, onClick = { viewModel.saveFavorite(video.videoId); expanded = false })
                        DropdownMenuItem(text = { Text("Share") }, onClick = { expanded = false })
                        DropdownMenuItem(text = { Text("Report") }, onClick = { expanded = false })
                    }
                }
            }

            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = rememberAsyncImagePainter("https://www.gstatic.com/youtube/img/branding/favicon/favicon_48x48.png"),
                    contentDescription = "Channel",
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(2.dp))
//                    Text(
//                        text = "${video.snippet.channelTitle} • ${formatTimeAgo(video.snippet.publishedAt)}",
//                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
//                    )
                }
            }
        }
    }
}
