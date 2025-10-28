package com.example.sokoban.screens

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.sokoban.logic.GameLogic
import com.example.sokoban.models.Direction
import com.example.sokoban.screens.components.GameLevelCanvas
import com.example.sokoban.utils.GestureDetection

@Composable
fun GameScreen(
    levelData: List<Int>,
    modifier: Modifier = Modifier
) {
    var gameState by remember {
        mutableStateOf(GameLogic.createInitialGameState(levelData))
    }

    var cumulativeDrag by remember { mutableStateOf(Offset.Zero) }
    var showWinDialog by remember { mutableStateOf(false) }

    fun handleMove(direction: Direction) {
        val newState = GameLogic.movePlayer(gameState, direction)
        if (newState != null) {
            gameState = newState

            if (GameLogic.checkWin(newState)) {
                showWinDialog = true
            }
        }
    }

    fun restartGame() {
        gameState = GameLogic.createInitialGameState(levelData)
        showWinDialog = false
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
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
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

        Button(
            onClick = { restartGame() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Restart")
        }

        if (showWinDialog) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("You Win!") },
                text = { Text("All boxes are on goals!") },
                confirmButton = {
                    TextButton(
                        onClick = { restartGame() }
                    ) {
                        Text("Restart")
                    }
                }
            )
        }
    }
}
