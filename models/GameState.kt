package com.example.sokoban.models

data class GameState(
    val levelData: List<Int>,
    val playerX: Int,
    val playerY: Int,
    val goals: List<Pair<Int, Int>>
)
