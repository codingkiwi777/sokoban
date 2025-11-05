package com.example.sokoban

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

data class LevelScore(
    val moves: Int,
    val time: Long
)

object ScoreManager {
    private const val PREFS_NAME = "sokoban_scores"
    private const val MOVES_PREFIX = "level_moves_"
    private const val TIME_PREFIX = "level_time_"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // saves score for level (only if its better than the best one)
    fun saveScore(context: Context, levelIndex: Int, moves: Int, time: Long) {
        val prefs = getPrefs(context)
        val movesKey = "$MOVES_PREFIX$levelIndex"
        val timeKey = "$TIME_PREFIX$levelIndex"

        val currentBestMoves = prefs.getInt(movesKey, Int.MAX_VALUE)

        if (moves < currentBestMoves) {
            prefs.edit {
                putInt(movesKey, moves)
                    .putLong(timeKey, time)
            }
        }
    }

    // loads best score for level (null = no score)
    fun getBestScore(context: Context, levelIndex: Int): LevelScore? {
        val prefs = getPrefs(context)

        val movesKey = "$MOVES_PREFIX$levelIndex"
        val timeKey = "$TIME_PREFIX$levelIndex"

        val moves = prefs.getInt(movesKey, Int.MAX_VALUE)
        val time = prefs.getLong(timeKey, 0L)

        return if (moves == Int.MAX_VALUE) null else LevelScore(moves, time)
    }
}
