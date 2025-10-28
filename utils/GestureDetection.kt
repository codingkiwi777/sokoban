package com.example.sokoban.utils

import androidx.compose.ui.geometry.Offset
import com.example.sokoban.models.Direction
import kotlin.math.abs

object GestureDetection {

    private const val SWIPE_THRESHOLD = 50f

    fun detectSwipeDirection(dragAmount: Offset): Direction? {
        val absX = abs(dragAmount.x)
        val absY = abs(dragAmount.y)

        if (absX < SWIPE_THRESHOLD && absY < SWIPE_THRESHOLD) {
            return null
        }

        return if (absX > absY) {
            if (dragAmount.x > 0) Direction.RIGHT else Direction.LEFT
        } else {
            if (dragAmount.y > 0) Direction.DOWN else Direction.UP
        }
    }
}
