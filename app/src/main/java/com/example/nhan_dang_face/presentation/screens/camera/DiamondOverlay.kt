package com.example.nhan_dang_face.presentation.screens.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun DiamondOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Kích thước elip chiếm 60% màn hình theo chiều ngang và dọc
        val ellipseWidth = canvasWidth * 0.8f
        val ellipseHeight = canvasHeight * 0.6f

        val left = (canvasWidth - ellipseWidth) / 2
        val top = (canvasHeight - ellipseHeight) / 2
        val right = left + ellipseWidth
        val bottom = top + ellipseHeight

        drawOval(
            color = Color.White.copy(alpha = 0.7f),
            topLeft = androidx.compose.ui.geometry.Offset(left, top),
            size = androidx.compose.ui.geometry.Size(ellipseWidth, ellipseHeight),
            style = Stroke(width = 4.dp.toPx())
        )
    }
}
