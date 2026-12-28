package com.example.game

import androidx.compose.runtime.Immutable

enum class CellState {
    EMPTY,
    NUT,
    MARK,
}

@Immutable
data class BarudokoPuzzle(
    val size: Int,
    val regions: List<Int>,
    val solution: List<Int>,
    val unique: Boolean,
)

@Immutable
data class CellChange(
    val row: Int,
    val col: Int,
    val prev: CellState,
)

@Immutable
data class HistoryMove(
    val changes: List<CellChange>,
)

enum class GameOutcome {
    PLAYING,
    WON,
    LOST,
}

@Immutable
data class BarudokoUiState(
    val level: Int = 1,
    val puzzle: BarudokoPuzzle? = null,
    val grid: List<CellState> = emptyList(),
    val hearts: Int = MAX_HEARTS,
    val hints: Int = MAX_HINTS,
    val history: List<HistoryMove> = emptyList(),
    val elapsedMs: Long = 0L,
    val isBusy: Boolean = true,
    val outcome: GameOutcome = GameOutcome.PLAYING,
    val showEndOverlay: Boolean = false,
    val badCells: Set<Int> = emptySet(),
    val hintCells: Set<Int> = emptySet(),
    val shakeCell: Int = -1,
    val shakeTrigger: Int = 0,
    val sparkleCell: Int = -1,
    val sparkleTrigger: Int = 0,
    val lastHeartLostTrigger: Int = 0,
    val darkThemeOverride: Boolean? = null,
) {
    val pieceCount: Int
        get() = grid.count { it == CellState.NUT }

    val boardSize: Int
        get() = puzzle?.size ?: 10

    val canUndo: Boolean
        get() = history.isNotEmpty() && outcome == GameOutcome.PLAYING && !isBusy

    val canHint: Boolean
        get() = hints > 0 && outcome == GameOutcome.PLAYING && !isBusy && puzzle != null

    companion object {
        const val MAX_HEARTS = 3
        const val MAX_HINTS = 3
        const val DOUBLE_TAP_WINDOW_MS = 320L
    }
}
