package com.brogaming.topicstream.ui.screens

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
//import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.brogaming.topicstream.data.AppTheme
import com.brogaming.topicstream.data.ThemePreferences
import com.brogaming.topicstream.ui.viewmodel.ViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    prefs: ThemePreferences
) {
    val themeFlow by prefs.themeFlow.collectAsState(initial = AppTheme.SYSTEM)
    val viewModel: ViewModel= hiltViewModel()


    LaunchedEffect(Unit) {
        viewModel.loadToday()
        viewModel.loadWeekly()
        viewModel.loadCategoryBreakdown()
        viewModel.loadSessionsToday()
        viewModel.loadTodayHistory()
    }


    val todayMinutes by viewModel.todayMinutes.collectAsState()
    val weeklyUsage by viewModel.weeklyUsage.collectAsState()
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsState()
    val todaySessions by viewModel.sessionsToday.collectAsState()
    val TodayHistory by viewModel.historyToday.collectAsState()

    Log.d("YouTubePlayer", "Dashboard Screen: $todayMinutes $weeklyUsage $categoryBreakdown")

//    var todayMinutes = viewModel.getDailyUsageByDate()
    val videosToday = 12
//    val focusSessions = 3
//    val weeklyUsage = listOf(30, 45, 20, 60, 90, 75, 50)
//    val categoryBreakdown = listOf(
//        "Study" to 40,
//        "Tech" to 25,
//        "Music" to 15,
//        "Other" to 20
//    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Dashboard", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                actions = {
//                    IconButton(onClick = { /* profile/settings */ }) {
//                        Icon(Icons.Default.Person, contentDescription = "Profile")
//                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Hi there!", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Here's your activity overview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard(title = "Today", value = formatMinutes(todayMinutes), icon = Icons.Default.Today,modifier = Modifier.weight(1f))
                    SummaryCard(title = "Videos", value = "${TodayHistory.size}", icon = Icons.Default.VideoLibrary,modifier = Modifier.weight(1f))
                    SummaryCard(title = "Sessions", value = "${todaySessions.size}", icon = Icons.Default.Timer,modifier = Modifier.weight(1f))
                }
            }

            item {
                ChartsCard(weeklyUsage = weeklyUsage, categoryBreakdown = categoryBreakdown)
            }

            item {
                QuickActionsRow(
                    onWatchLater = { navController.navigate("videos_list/watchlater") },
                    onFavorites = { navController.navigate("videos_list/favorite") },
                    onHistory = { navController.navigate("videos_list/history") }
                )
            }

            item {
                Text(
                    "Recent Sessions",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
            val timeFormatter = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())

            itemsIndexed(todaySessions.reversed()) { index, item ->
                val start = timeFormatter.format(java.util.Date(item.startTime))
                val end = timeFormatter.format(java.util.Date(item.endTime))

                SessionRow(
                    title = "Session #${index + 1}: ${item.category}",
                    detail = "${formatSessionDuration(item.startTime, item.endTime)} • ${start} - ${end}",
                    onClick = { }
                )
            }

        }
    }
}

fun formatSessionDuration(start: Long, end: Long): String {
    val minutes = ((end - start) / 1000 / 60).toInt()
    return "$minutes min"
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )
            }
        }
    }
}

@Composable
fun ChartsCard(weeklyUsage: List<Int>, categoryBreakdown: List<Pair<String, Int>>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Weekly Watch Time",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            WeeklyBarChart(weeklyUsage)

            Text(
                "Category Breakdown",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                categoryBreakdown.forEach { (cat, pct) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "$pct%",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            cat,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyBarChart(data: List<Int>) {
    val maxVal = (data.maxOrNull() ?: 1).toFloat()
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val primaryColor = MaterialTheme.colorScheme.primary

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(horizontal = 4.dp)
    ) {
        data.forEachIndexed { index, value ->
            val heightRatio = value / maxVal
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(modifier = Modifier
                    .width(16.dp)
                    .height((100 * heightRatio).dp)
                ) {
                    drawRoundRect(
                        color = primaryColor,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(days[index], fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun QuickActionsRow(onWatchLater: () -> Unit, onFavorites: () -> Unit, onHistory: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ActionCard(icon = Icons.Default.PlaylistAdd, label = "Watch Later", onClick = onWatchLater,modifier = Modifier.weight(1f))
        ActionCard(icon = Icons.Default.Favorite, label = "Favorites", onClick = onFavorites,modifier = Modifier.weight(1f))
        ActionCard(icon = Icons.Default.History, label = "History", onClick = onHistory,modifier = Modifier.weight(1f))
    }
}

@Composable
fun ActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}


@Composable
fun SessionRow(title: String, detail: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

fun formatMinutes(minutes: Int): String {
    return if (minutes >= 60) {
        "${minutes / 60}h ${minutes % 60}m"
    } else {
        "${minutes}m"
    }
}
