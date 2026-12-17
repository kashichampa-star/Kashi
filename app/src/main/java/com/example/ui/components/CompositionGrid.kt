package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
fun CompositionGrid(
    gridColor: Color = Color(0x38FFFFFF),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Vertical lines (rule of thirds)
        val col1 = w / 3f
        val col2 = (w * 2f) / 3f
        drawLine(
            color = gridColor,
            start = Offset(col1, 0f),
            end = Offset(col1, h),
            strokeWidth = 1.2f
        )
        drawLine(
            color = gridColor,
            start = Offset(col2, 0f),
            end = Offset(col2, h),
            strokeWidth = 1.2f
        )

        // Horizontal lines (rule of thirds)
        val row1 = h / 3f
        val row2 = (h * 2f) / 3f
        drawLine(
            color = gridColor,
            start = Offset(0f, row1),
            end = Offset(w, row1),
            strokeWidth = 1.2f
        )
        drawLine(
            color = gridColor,
            start = Offset(0f, row2),
            end = Offset(w, row2),
            strokeWidth = 1.2f
        )
    }
}
