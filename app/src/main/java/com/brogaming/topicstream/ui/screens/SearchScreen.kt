package com.brogaming.topicstream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import coil.compose.rememberAsyncImagePainter
//import com.brogaming.topicstream.ui.viewmodel.SearchViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.brogaming.topicstream.data.model.VideoEntity
import com.brogaming.topicstream.ui.components.SmallVideoRow
import com.brogaming.topicstream.ui.components.VideoCard
import com.brogaming.topicstream.ui.viewmodel.SearchViewModel
import kotlinx.coroutines.launch

//import com.brogaming.topicstream.data.model.Video

@Composable
fun SearchScreen(navController: NavHostController, vm: SearchViewModel = hiltViewModel()) {

    val videos by vm.videos.collectAsState()
    val isLoading by vm.isLoading.collectAsState()

    var query by remember { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val coroutine = rememberCoroutineScope()

    LaunchedEffect(Unit) { vm.loadVideos() }

    Column(modifier = Modifier.fillMaxSize()) {

        TextField(
            value = query,
            onValueChange = {
                query = it
                if (it.isEmpty()) vm.resetSearch()
            },
            placeholder = { Text("Search videos...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focus.clearFocus()
                    coroutine.launch { vm.search(query) }
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxSize()) {

            when {
                isLoading -> SkeletonList()

                videos.isEmpty() -> EmptyState()

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    items(videos) { video ->
                        SmallVideoRow(
                            video,
                            onClick = { navController.navigate("videoPlayer/${video.videoId}") },
                        ) { /* Navigate */ }
                    }
                }
            }
        }

    }
}

@Composable
private fun EmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No results found", color = Color.Gray)
    }
}

@Composable
fun SkeletonList() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        items(6) {
            VideoCardSkeleton()
        }
    }
}

@Composable
fun VideoCardSkeleton() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray.copy(alpha = 0.3f)))
    }
}
