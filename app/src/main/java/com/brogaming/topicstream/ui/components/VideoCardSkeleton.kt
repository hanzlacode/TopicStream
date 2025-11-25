package com.brogaming.topicstream.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun VideoCardSkeleton() {
    val backgroundColor = MaterialTheme.colorScheme.surfaceVariant
    val placeholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Thumbnail placeholder
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(backgroundColor, RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Title placeholder
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(20.dp)
                    .background(placeholderColor, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Channel placeholder
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(16.dp)
                    .background(placeholderColor, RoundedCornerShape(4.dp))
            )
        }
    }
}


@Composable
fun ShimmerBox(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(4.dp)) {
    val transition = rememberInfiniteTransition()
    val xShimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing)
        )
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color.LightGray.copy(0.6f), Color.LightGray.copy(0.3f), Color.LightGray.copy(0.6f)),
        start = Offset(xShimmer, 0f),
        end = Offset(xShimmer + 300f, 300f)
    )

    Box(modifier = modifier.background(shimmerBrush, shape))
}