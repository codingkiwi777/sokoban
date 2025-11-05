package com.example.sokoban.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sokoban.ScoreManager
import com.example.sokoban.logic.GameLogic
import com.example.sokoban.models.Direction
import com.example.sokoban.screens.components.GameLevelCanvas
import com.example.sokoban.utils.GestureDetection
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    levelData: List<Int>,
    width: Int,
    height: Int,
    currentLevel: Int,
    totalLevels: Int,
    onBackToMenu: () -> Unit = {},
    onNextLevel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var gameState by remember(levelData) {
        mutableStateOf(GameLogic.createInitialGameState(levelData, width, height))
    }
    var cumulativeDrag by remember(levelData) { mutableStateOf(Offset.Zero) }
    var startTime by remember(levelData) { mutableLongStateOf(System.currentTimeMillis()) }
    var elapsedTime by remember(levelData) { mutableLongStateOf(0L) }
    var isLevelComplete by remember(levelData) { mutableStateOf(false) }

    // update time for every second
    LaunchedEffect(levelData) {
        while (true) {
            delay(1000)
            elapsedTime = (System.currentTimeMillis() - startTime) / 1000
        }
    }

    fun handleMove(direction: Direction) {
        val newState = GameLogic.movePlayer(gameState, direction)
        if (newState != null) {
            gameState = newState

            if (GameLogic.checkWin(newState)) {
                val finalTime = (System.currentTimeMillis() - startTime) / 1000

                // save the score (moves and time)
                ScoreManager.saveScore(
                    context = context,
                    levelIndex = currentLevel - 1,
                    moves = newState.moves,
                    time = finalTime
                )

                isLevelComplete = true
            }
        }
    }

    fun restartGame() {
        gameState = GameLogic.createInitialGameState(levelData, width, height)
        startTime = System.currentTimeMillis()
        elapsedTime = 0L
        isLevelComplete = false
    }

    // automatic transition to next level
    LaunchedEffect(isLevelComplete) {
        if (isLevelComplete) {
            delay(1000)
            if (currentLevel < totalLevels) {
                onNextLevel()
            } else {
                onBackToMenu()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // game canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            GameLevelCanvas(
                levelData = gameState.levelData,
                width = width,
                height = height,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(levelData) {
                        detectDragGestures(
                            onDragStart = {
                                cumulativeDrag = Offset.Zero
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                cumulativeDrag += dragAmount

                                val direction = GestureDetection.detectSwipeDirection(cumulativeDrag)
                                if (direction != null) {
                                    handleMove(direction)
                                    cumulativeDrag = Offset.Zero
                                }
                            },
                            onDragEnd = {
                                cumulativeDrag = Offset.Zero
                            }
                        )
                    }
            )
        }

        // displaying of score, moves and time
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // first line: moves a time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Moves", style = MaterialTheme.typography.labelMedium)
                    Text("${gameState.moves}", style = MaterialTheme.typography.headlineSmall)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Time", style = MaterialTheme.typography.labelMedium)
                    Text(formatTime(elapsedTime), style = MaterialTheme.typography.headlineSmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // second line: best moves a best time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Best Moves", style = MaterialTheme.typography.labelMedium)
                    val bestScore = ScoreManager.getBestScore(context, currentLevel - 1)
                    Text(
                        bestScore?.moves?.toString() ?: "-",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Best Time", style = MaterialTheme.typography.labelMedium)
                    val bestScore = ScoreManager.getBestScore(context, currentLevel - 1)
                    Text(
                        if (bestScore != null) formatTime(bestScore.time) else "-",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = { restartGame() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9C27B0)
                )
            ) {
                Text("Restart")
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = { onBackToMenu() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9C27B0)
                )
            ) {
                Text("Menu")
            }
        }
    }
}

// formats time to MM:SS
@SuppressLint("DefaultLocale")
private fun formatTime(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
