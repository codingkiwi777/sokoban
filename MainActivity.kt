package com.example.sokoban

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.sokoban.screens.GameScreen
import com.example.sokoban.screens.LevelSelectScreen
import com.example.sokoban.ui.theme.SokobanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // load all levels from data.txt
        val levels = LevelParser.loadLevelsFromAssets(this)

        setContent {
            SokobanTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    // state: null = level selection, number = game with that level
                    var selectedLevel by remember { mutableStateOf<Int?>(null) }

                    if (selectedLevel == null) {
                        // display level selection
                        LevelSelectScreen(
                            levels = levels,
                            onLevelSelected = { levelIndex ->
                                selectedLevel = levelIndex
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        // display the game with the selected level
                        val currentLevelData = levels[selectedLevel!!]
                        GameScreen(
                            levelData = currentLevelData.grid.toList(),
                            width = currentLevelData.width,
                            height = currentLevelData.height,
                            currentLevel = selectedLevel!! + 1, // level number (1-based)
                            totalLevels = levels.size,
                            onBackToMenu = {
                                selectedLevel = null
                            },
                            onNextLevel = {
                                // go to next level
                                if (selectedLevel!! + 1 < levels.size) {
                                    selectedLevel = selectedLevel!! + 1
                                } else {
                                    // no more levels, back to menu
                                    selectedLevel = null
                                }
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
