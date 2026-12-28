package com.example.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

enum class GameHapticEvent {
    TAP_MARK,
    PLACE_NUT,
    ERROR,
    HINT,
    WIN,
    LOSE,
}

class BarudokoViewModel(
    private val repository: LevelRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        BarudokoUiState(
            level = repository.loadLevel(),
            darkThemeOverride = repository.loadDarkThemeOverride(),
            isBusy = true,
        ),
    )
    val uiState: StateFlow<BarudokoUiState> = _uiState.asStateFlow()

    private val _haptics = MutableSharedFlow<GameHapticEvent>(extraBufferCapacity = 8)
    val haptics: SharedFlow<GameHapticEvent> = _haptics.asSharedFlow()

    private var timerJob: Job? = null
    private var overlayJob: Job? = null
    private var badFlashJob: Job? = null
    private var hintFlashJob: Job? = null
    private var sparkleFlashJob: Job? = null
    private var startTimeMs: Long = 0L
    private var gameSessionId: Int = 0

    private var lastTapCell: Int = -1
    private var lastTapTimeMs: Long = 0L
    private var lastTapPushed: Boolean = false
    private var lastTapSession: Int = -1

    // Swipe-for-X batch tracking
    private var swipeTargetState: CellState? = null
    private var swipeChanges: MutableList<CellChange>? = null
    private val swipeVisited = HashSet<Int>()

    init {
        loadLevel(_uiState.value.level)
    }

    fun toggleTheme(currentlyDark: Boolean) {
        val next = !currentlyDark
        repository.saveDarkThemeOverride(next)
        _uiState.update { it.copy(darkThemeOverride = next) }
    }

    /**
     * Begins a drag/swipe gesture to paint or erase X marks across multiple cells.
     * Starting on EMPTY paints MARK; starting on MARK erases back to EMPTY.
     * Placed chestnuts are never touched by a swipe.
     */
    fun onSwipeStep(startRow: Int, startCol: Int, curRow: Int, curCol: Int) {
        val state = _uiState.value
        val puzzle = state.puzzle ?: return
        if (state.isBusy || state.outcome != GameOutcome.PLAYING) return

        val n = puzzle.size
        if (startRow !in 0 until n || startCol !in 0 until n) return
        if (curRow !in 0 until n || curCol !in 0 until n) return

        ensureTimerStarted()
        resetLastTap()

        if (swipeTargetState == null) {
            val startIdx = startRow * n + startCol
            val startState = state.grid[startIdx]
            // Decide whether this swipe paints X or erases X
            swipeTargetState = if (startState == CellState.MARK) CellState.EMPTY else CellState.MARK
            swipeChanges = mutableListOf()
            swipeVisited.clear()
            applySwipeCell(startRow, startCol)
        }
        applySwipeCell(curRow, curCol)
    }

    fun onSwipeEnd() {
        val batch = swipeChanges
        swipeTargetState = null
        swipeChanges = null
        swipeVisited.clear()

        if (!batch.isNullOrEmpty()) {
            _uiState.update {
                it.copy(history = it.history + HistoryMove(changes = batch))
            }
        }
    }

    private fun applySwipeCell(row: Int, col: Int) {
        val target = swipeTargetState ?: return
        val state = _uiState.value
        val puzzle = state.puzzle ?: return
        val n = puzzle.size
        val idx = row * n + col
        if (idx in swipeVisited) return
        swipeVisited.add(idx)

        val current = state.grid[idx]
        if (current == CellState.NUT || current == target) return

        val updated = state.grid.toMutableList()
        updated[idx] = target
        swipeChanges?.add(CellChange(row = row, col = col, prev = current))
        _uiState.update { it.copy(grid = updated) }
        _haptics.tryEmit(GameHapticEvent.TAP_MARK)
    }

    fun onCellTap(row: Int, col: Int) {
        val state = _uiState.value
        val puzzle = state.puzzle ?: return
        if (state.isBusy || state.outcome != GameOutcome.PLAYING) return

        ensureTimerStarted()
        val n = puzzle.size
        val idx = row * n + col
        val now = SystemClock.elapsedRealtime()

        if (lastTapSession == gameSessionId &&
            lastTapCell == idx &&
            now - lastTapTimeMs < BarudokoUiState.DOUBLE_TAP_WINDOW_MS
        ) {
            // Second tap of a double tap: roll back the first tap's action, then place/remove chestnut.
            if (lastTapPushed && state.history.isNotEmpty()) {
                val popped = state.history.last()
                val restoredGrid = state.grid.toMutableList()
                for (change in popped.changes) {
                    restoredGrid[change.row * n + change.col] = change.prev
                }
                _uiState.update {
                    it.copy(
                        grid = restoredGrid,
                        history = state.history.dropLast(1),
                    )
                }
            }
            resetLastTap()
            placeNut(row, col)
            return
        }

        // Single tap: toggle X mark (or lift chestnut back to empty).
        val current = state.grid[idx]
        val next = if (current == CellState.EMPTY) CellState.MARK else CellState.EMPTY
        applyCellChange(row, col, next)
        _haptics.tryEmit(GameHapticEvent.TAP_MARK)
        lastTapCell = idx
        lastTapTimeMs = now
        lastTapPushed = true
        lastTapSession = gameSessionId
    }

    fun onUndo() {
        val state = _uiState.value
        val puzzle = state.puzzle ?: return
        if (!state.canUndo) return

        val lastMove = state.history.last()
        val updated = state.grid.toMutableList()
        for (change in lastMove.changes) {
            updated[change.row * puzzle.size + change.col] = change.prev
        }
        resetLastTap()
        _uiState.update {
            it.copy(
                grid = updated,
                history = it.history.dropLast(1),
            )
        }
        _haptics.tryEmit(GameHapticEvent.TAP_MARK)
    }

    fun onHint() {
        val state = _uiState.value
        val puzzle = state.puzzle ?: return
        if (!state.canHint) return

        ensureTimerStarted()
        resetLastTap()
        val n = puzzle.size

        // First remove any chestnut placed in a wrong column for its row.
        for (r in 0 until n) {
            for (c in 0 until n) {
                val idx = r * n + c
                if (state.grid[idx] == CellState.NUT && puzzle.solution[r] != c) {
                    applyCellChange(r, c, CellState.EMPTY, consumeHint = true)
                    flashHint(setOf(idx))
                    _haptics.tryEmit(GameHapticEvent.HINT)
                    return
                }
            }
        }

        // Otherwise place the solution chestnut in the first row that has none.
        for (r in 0 until n) {
            var hasNut = false
            for (c in 0 until n) {
                if (state.grid[r * n + c] == CellState.NUT) {
                    hasNut = true
                    break
                }
            }
            if (!hasNut) {
                val targetCol = puzzle.solution[r]
                val targetIdx = r * n + targetCol
                applyCellChange(r, targetCol, CellState.NUT, consumeHint = true)
                flashHint(setOf(targetIdx))
                triggerSparkle(targetIdx)
                _haptics.tryEmit(GameHapticEvent.HINT)
                if (_uiState.value.pieceCount == n) {
                    triggerWin()
                }
                return
            }
        }
    }

    fun onRestart() {
        val puzzle = _uiState.value.puzzle ?: return
        startPuzzle(puzzle, _uiState.value.level)
    }

    fun onNextLevel() {
        val nextLevel = _uiState.value.level + 1
        repository.saveLevel(nextLevel)
        loadLevel(nextLevel)
    }

    private fun loadLevel(level: Int) {
        stopTimer()
        cancelTransientJobs()
        resetLastTap()
        onSwipeEnd()
        _uiState.update {
            it.copy(
                level = level,
                isBusy = true,
                showEndOverlay = false,
                outcome = GameOutcome.PLAYING,
            )
        }
        viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) {
                BarudokoGenerator.generateForLevel(level)
            }
            startPuzzle(puzzle, level)
        }
    }

    private fun startPuzzle(puzzle: BarudokoPuzzle, level: Int) {
        stopTimer()
        cancelTransientJobs()
        resetLastTap()
        onSwipeEnd()
        gameSessionId++
        startTimeMs = 0L
        _uiState.update {
            it.copy(
                level = level,
                puzzle = puzzle,
                grid = List(puzzle.size * puzzle.size) { CellState.EMPTY },
                hearts = BarudokoUiState.MAX_HEARTS,
                hints = BarudokoUiState.MAX_HINTS,
                history = emptyList(),
                elapsedMs = 0L,
                isBusy = false,
                outcome = GameOutcome.PLAYING,
                showEndOverlay = false,
                badCells = emptySet(),
                hintCells = emptySet(),
                shakeCell = -1,
                sparkleCell = -1,
            )
        }
    }

    private fun placeNut(row: Int, col: Int) {
        val state = _uiState.value
        val puzzle = state.puzzle ?: return
        val n = puzzle.size
        val idx = row * n + col

        if (state.grid[idx] == CellState.NUT) {
            applyCellChange(row, col, CellState.EMPTY)
            _haptics.tryEmit(GameHapticEvent.TAP_MARK)
            return
        }

        // Fault when double-tapping a wrong block (not the solution cell) OR any rule conflict.
        val isWrongBlock = puzzle.solution[row] != col
        val conflicts = findConflicts(row, col, state.grid, puzzle)
        if (isWrongBlock || conflicts.isNotEmpty()) {
            val newHearts = (state.hearts - 1).coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    hearts = newHearts,
                    badCells = conflicts + idx,
                    shakeCell = idx,
                    shakeTrigger = it.shakeTrigger + 1,
                    lastHeartLostTrigger = it.lastHeartLostTrigger + 1,
                )
            }
            _haptics.tryEmit(GameHapticEvent.ERROR)
            badFlashJob?.cancel()
            badFlashJob = viewModelScope.launch {
                delay(850L)
                _uiState.update { it.copy(badCells = emptySet(), shakeCell = -1) }
            }
            if (newHearts <= 0) {
                triggerLose()
            }
            return
        }

        applyCellChange(row, col, CellState.NUT)
        triggerSparkle(idx)
        _haptics.tryEmit(GameHapticEvent.PLACE_NUT)
        if (_uiState.value.pieceCount == n) {
            triggerWin()
        }
    }

    private fun triggerSparkle(idx: Int) {
        _uiState.update {
            it.copy(
                sparkleCell = idx,
                sparkleTrigger = it.sparkleTrigger + 1,
            )
        }
        sparkleFlashJob?.cancel()
        sparkleFlashJob = viewModelScope.launch {
            delay(650L)
            _uiState.update { it.copy(sparkleCell = -1) }
        }
    }

    private fun applyCellChange(
        row: Int,
        col: Int,
        next: CellState,
        consumeHint: Boolean = false,
    ) {
        _uiState.update { state ->
            val puzzle = state.puzzle ?: return@update state
            val idx = row * puzzle.size + col
            val prev = state.grid[idx]
            val updatedGrid = state.grid.toMutableList()
            updatedGrid[idx] = next
            state.copy(
                grid = updatedGrid,
                history = state.history + HistoryMove(changes = listOf(CellChange(row, col, prev))),
                hints = if (consumeHint) (state.hints - 1).coerceAtLeast(0) else state.hints,
            )
        }
    }

    private fun findConflicts(
        row: Int,
        col: Int,
        grid: List<CellState>,
        puzzle: BarudokoPuzzle,
    ): Set<Int> {
        val n = puzzle.size
        val targetReg = puzzle.regions[row * n + col]
        val bad = HashSet<Int>()
        for (rr in 0 until n) {
            for (cc in 0 until n) {
                val otherIdx = rr * n + cc
                if (grid[otherIdx] != CellState.NUT) continue
                val sameRow = rr == row
                val sameCol = cc == col
                val sameReg = puzzle.regions[otherIdx] == targetReg
                val touching = abs(rr - row) <= 1 && abs(cc - col) <= 1
                if (sameRow || sameCol || sameReg || touching) {
                    bad.add(otherIdx)
                }
            }
        }
        return bad
    }

    private fun flashHint(indices: Set<Int>) {
        _uiState.update { it.copy(hintCells = indices) }
        hintFlashJob?.cancel()
        hintFlashJob = viewModelScope.launch {
            delay(900L)
            _uiState.update { it.copy(hintCells = emptySet()) }
        }
    }

    private fun triggerWin() {
        val finalElapsed = if (startTimeMs > 0L) SystemClock.elapsedRealtime() - startTimeMs else 0L
        stopTimer()
        _uiState.update {
            it.copy(
                outcome = GameOutcome.WON,
                elapsedMs = finalElapsed,
            )
        }
        _haptics.tryEmit(GameHapticEvent.WIN)
        overlayJob?.cancel()
        overlayJob = viewModelScope.launch {
            delay(500L)
            _uiState.update { it.copy(showEndOverlay = true) }
        }
    }

    private fun triggerLose() {
        val finalElapsed = if (startTimeMs > 0L) SystemClock.elapsedRealtime() - startTimeMs else 0L
        stopTimer()
        _uiState.update {
            it.copy(
                outcome = GameOutcome.LOST,
                elapsedMs = finalElapsed,
            )
        }
        _haptics.tryEmit(GameHapticEvent.LOSE)
        overlayJob?.cancel()
        overlayJob = viewModelScope.launch {
            delay(550L)
            _uiState.update { it.copy(showEndOverlay = true) }
        }
    }

    private fun ensureTimerStarted() {
        if (startTimeMs > 0L) return
        startTimeMs = SystemClock.elapsedRealtime()
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(500L)
                if (startTimeMs > 0L && _uiState.value.outcome == GameOutcome.PLAYING) {
                    val elapsed = SystemClock.elapsedRealtime() - startTimeMs
                    _uiState.update { it.copy(elapsedMs = elapsed) }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun cancelTransientJobs() {
        overlayJob?.cancel()
        overlayJob = null
        badFlashJob?.cancel()
        badFlashJob = null
        hintFlashJob?.cancel()
        hintFlashJob = null
        sparkleFlashJob?.cancel()
        sparkleFlashJob = null
    }

    private fun resetLastTap() {
        lastTapCell = -1
        lastTapTimeMs = 0L
        lastTapPushed = false
        lastTapSession = -1
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        cancelTransientJobs()
    }

    class Factory(private val repository: LevelRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BarudokoViewModel(repository) as T
        }
    }
}

fun formatElapsedTime(elapsedMs: Long): String {
    val totalSeconds = (elapsedMs / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val minText = if (minutes < 10) "0$minutes" else minutes.toString()
    val secText = if (seconds < 10) "0$seconds" else seconds.toString()
    return "$minText:$secText"
}
