package com.example.sokoban

import android.content.Context

data class LevelData(
    val grid: IntArray,
    val width: Int,
    val height: Int
)

object LevelParser {
    // reads all levels from data.txt
    fun loadLevelsFromAssets(context: Context): List<LevelData> {
        val levelsList = mutableListOf<LevelData>()

        try {
            val fileContent = context.assets.open("data.txt")
                .bufferedReader()
                .use { it.readText() }

            // normalize the rows (windows uses \r\n, unix \n)
            val normalizedContent = fileContent.replace("\r\n", "\n")

            // split data.txt by empty lines (1 or more).
            val levels = normalizedContent.split(Regex("\n\n+"))

            for (levelText in levels) {
                if (levelText.trim().isEmpty()) continue

                // ignore lines starting with "Level".
                val lines = levelText.lines().filter { line ->
                    val trimmed = line.trim()
                    trimmed.isNotEmpty() && !trimmed.matches(Regex("Level \\d+"))
                }

                if (lines.isEmpty()) continue

                val levelData = parseLevel(lines)
                if (levelData != null) {
                    levelsList.add(levelData)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return levelsList
    }

    private fun parseLevel(lines: List<String>): LevelData? {
        // find out real size of the given level
        val height = lines.size
        val width = lines.maxOfOrNull { it.length } ?: return null

        val grid = IntArray(width * height) // empty grid

        for ((y, line) in lines.withIndex()) {
            for ((x, char) in line.withIndex()) {
                val index = y * width + x

                // set the tile according to the symbol
                grid[index] = when (char) {
                    '#' -> 1  // WALL
                    '$' -> 2  // BOX
                    '.' -> 3  // GOAL
                    '@' -> 4  // HERO
                    '+' -> 4  // HERO
                    '*' -> 5  // BOX_ON_GOAL
                    else -> 0
                }
            }
        }
        return LevelData(grid, width, height)
    }
}
