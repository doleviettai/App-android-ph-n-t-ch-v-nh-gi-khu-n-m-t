package com.example.nhan_dang_face.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun CustomPagerIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    indicatorCount: Int = pagerState.pageCount,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = Color.LightGray,
    activeWidth: Dp = 24.dp,
    inactiveWidth: Dp = 8.dp,
    height: Dp = 8.dp,
    spacing: Dp = 8.dp
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        repeat(indicatorCount) { index ->
            val isSelected = pagerState.currentPage == index
            val width = if (isSelected) activeWidth else inactiveWidth
            val color = if (isSelected) activeColor else inactiveColor

            Box(
                modifier = Modifier
                    .width(width)
                    .height(height)
                    .clip(RoundedCornerShape(percent = 50)) // pill shape
                    .background(color)
            )

            if (index < indicatorCount - 1) {
                Spacer(modifier = Modifier.width(spacing))
            }
        }
    }
}

