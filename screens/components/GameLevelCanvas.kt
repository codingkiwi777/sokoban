package com.example.sokoban.screens.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.sokoban.R
import com.example.sokoban.logic.GameLogic
import kotlin.math.roundToInt

@Composable
fun GameLevelCanvas(
    levelData: List<Int>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tiles = remember {
        arrayOf(
            BitmapFactory.decodeResource(context.resources, R.drawable.empty).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, R.drawable.wall).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, R.drawable.box).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, R.drawable.goal).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, R.drawable.hero).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, R.drawable.boxok).asImageBitmap()
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val tileWidthPx = size.width / GameLogic.LEVEL_WIDTH
        val tileHeightPx = size.height / GameLogic.LEVEL_HEIGHT
        val tileSize = minOf(tileWidthPx, tileHeightPx)

        for (y in 0 until GameLogic.LEVEL_HEIGHT) {
            for (x in 0 until GameLogic.LEVEL_WIDTH) {
                val tileIndex = levelData[y * GameLogic.LEVEL_WIDTH + x]
                val img: ImageBitmap = tiles[tileIndex.coerceIn(0, tiles.lastIndex)]

                drawImage(
                    image = img,
                    dstOffset = IntOffset(
                        x = (x * tileSize).roundToInt(),
                        y = (y * tileSize).roundToInt()
                    ),
                    dstSize = IntSize(
                        width = tileSize.roundToInt(),
                        height = tileSize.roundToInt()
                    )
                )
            }
        }
    }
}
