package com.brogaming.topicstream.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.brogaming.topicstream.ui.components.VideoCard
import com.brogaming.topicstream.ui.components.VideoCardSkeleton
import com.brogaming.topicstream.ui.viewmodel.ViewModel

//import com.brogaming.topicstream.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: ViewModel = hiltViewModel()
) {
    val videos by viewModel.videos.collectAsState()

    // Load videos from local DB or assets
    LaunchedEffect(Unit) {
        viewModel.loadVideos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Topic Stream", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium) },
                actions = {
                    // You can enable search button later
                     IconButton(onClick = { navController.navigate("search") }) {
                         Icon(Icons.Default.Search, contentDescription = "Search")
                     }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (videos.isNotEmpty()) {
                items(videos) { video ->
                    VideoCard(navController,video, modifier = Modifier)
                }
            } else {
                items(6) {
                    VideoCardSkeleton()
                }
            }
        }
    }
}
