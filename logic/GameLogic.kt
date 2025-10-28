package com.example.sokoban.logic

import com.example.sokoban.models.Direction
import com.example.sokoban.models.GameState

object GameLogic {
    const val LEVEL_WIDTH = 10
    const val LEVEL_HEIGHT = 10

    const val EMPTY = 0
    const val WALL = 1
    const val BOX = 2
    const val GOAL = 3
    const val HERO = 4
    const val BOX_ON_GOAL = 5

    fun createInitialGameState(levelData: List<Int>): GameState {
        var playerX = 0
        var playerY = 0
        val goals = mutableListOf<Pair<Int, Int>>()

        for (y in 0 until LEVEL_HEIGHT) {
            for (x in 0 until LEVEL_WIDTH) {
                val index = y * LEVEL_WIDTH + x
                when (levelData[index]) {
                    HERO -> {
                        playerX = x
                        playerY = y
                    }
                    GOAL -> {
                        goals.add(Pair(x, y))
                    }
                }
            }
        }

        return GameState(
            levelData = levelData,
            playerX = playerX,
            playerY = playerY,
            goals = goals
        )
    }

    fun coordsToIndex(x: Int, y: Int): Int {
        return y * LEVEL_WIDTH + x
    }

    fun getTileAt(levelData: List<Int>, x: Int, y: Int): Int {
        if (x < 0 || x >= LEVEL_WIDTH || y < 0 || y >= LEVEL_HEIGHT) {
            return WALL
        }
        return levelData[coordsToIndex(x, y)]
    }

    fun movePlayer(state: GameState, direction: Direction): GameState? {
        val newX = when (direction) {
            Direction.LEFT -> state.playerX - 1
            Direction.RIGHT -> state.playerX + 1
            else -> state.playerX
        }

        val newY = when (direction) {
            Direction.UP -> state.playerY - 1
            Direction.DOWN -> state.playerY + 1
            else -> state.playerY
        }

        val targetTile = getTileAt(state.levelData, newX, newY)

        // cant move into walls
        if (targetTile == WALL) {
            return null
        }

        // check if theres a box
        if (targetTile == BOX || targetTile == BOX_ON_GOAL) {
            // calculate boxs new position
            val boxNewX = newX + (newX - state.playerX)
            val boxNewY = newY + (newY - state.playerY)

            val boxTargetTile = getTileAt(state.levelData, boxNewX, boxNewY)

            // cant push box into wall or another box
            if (boxTargetTile == WALL || boxTargetTile == BOX || boxTargetTile == BOX_ON_GOAL) {
                return null
            }

            // push the box:
            val newLevelData = state.levelData.toMutableList()

            // #1 remove player from old position
            val oldPlayerIndex = coordsToIndex(state.playerX, state.playerY)
            val wasPlayerOnGoal = state.goals.contains(Pair(state.playerX, state.playerY))
            newLevelData[oldPlayerIndex] = if (wasPlayerOnGoal) GOAL else EMPTY

            // #2 move player to box position
            val playerNewIndex = coordsToIndex(newX, newY)
            newLevelData[playerNewIndex] = HERO

            // #3 move box to new position
            val boxNewIndex = coordsToIndex(boxNewX, boxNewY)
            val isBoxOnGoal = state.goals.contains(Pair(boxNewX, boxNewY))
            newLevelData[boxNewIndex] = if (isBoxOnGoal) BOX_ON_GOAL else BOX

            return state.copy(
                levelData = newLevelData,
                playerX = newX,
                playerY = newY
            )
        }

        // normal move without box
        val newLevelData = state.levelData.toMutableList()

        val oldIndex = coordsToIndex(state.playerX, state.playerY)
        val wasOnGoal = state.goals.contains(Pair(state.playerX, state.playerY))
        newLevelData[oldIndex] = if (wasOnGoal) GOAL else EMPTY

        val newIndex = coordsToIndex(newX, newY)
        newLevelData[newIndex] = HERO

        return state.copy(
            levelData = newLevelData,
            playerX = newX,
            playerY = newY
        )
    }

    fun checkWin(state: GameState): Boolean {
        for (goal in state.goals) {
            val tileAtGoal = getTileAt(state.levelData, goal.first, goal.second)
            if (tileAtGoal != BOX_ON_GOAL) {
                return false
            }
        }
        return true
    }
}
