package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.BarudokoUiState
import com.example.game.BarudokoViewModel
import com.example.game.CellState
import com.example.game.LevelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BarudokoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createReadyViewModel(): BarudokoViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("barudoko-v1", Context.MODE_PRIVATE).edit().clear().commit()
        val vm = BarudokoViewModel(LevelRepository(context))
        val deadline = System.currentTimeMillis() + 5000L
        while (vm.uiState.value.puzzle == null && System.currentTimeMillis() < deadline) {
            testDispatcher.scheduler.runCurrent()
            Thread.sleep(15)
        }
        assertTrue("Puzzle should have loaded", vm.uiState.value.puzzle != null)
        return vm
    }

    @Test
    fun `double tapping wrong block on empty board causes fault`() {
        val vm = createReadyViewModel()
        val puzzle = vm.uiState.value.puzzle!!
        val solCol = puzzle.solution[0]
        val wrongCol = if (solCol == 0) 1 else 0

        vm.onCellTap(0, wrongCol)
        vm.onCellTap(0, wrongCol)

        val state = vm.uiState.value
        assertEquals(BarudokoUiState.MAX_HEARTS - 1, state.hearts)
        assertEquals(CellState.EMPTY, state.grid[wrongCol])
        assertTrue(wrongCol in state.badCells)
    }

    @Test
    fun `double tapping correct block places chestnut with sparkle`() {
        val vm = createReadyViewModel()
        val puzzle = vm.uiState.value.puzzle!!
        val solCol = puzzle.solution[0]

        vm.onCellTap(0, solCol)
        vm.onCellTap(0, solCol)

        val state = vm.uiState.value
        assertEquals(BarudokoUiState.MAX_HEARTS, state.hearts)
        assertEquals(CellState.NUT, state.grid[solCol])
        assertEquals(solCol, state.sparkleCell)
    }

    @Test
    fun `swipe marks multiple cells as X and single undo reverts entire swipe`() {
        val vm = createReadyViewModel()
        val n = vm.uiState.value.boardSize

        vm.onSwipeStep(0, 0, 0, 1)
        vm.onSwipeStep(0, 0, 0, 2)
        vm.onSwipeEnd()

        assertEquals(CellState.MARK, vm.uiState.value.grid[0])
        assertEquals(CellState.MARK, vm.uiState.value.grid[1])
        assertEquals(CellState.MARK, vm.uiState.value.grid[2])
        assertEquals(1, vm.uiState.value.history.size)

        vm.onUndo()
        assertEquals(CellState.EMPTY, vm.uiState.value.grid[0])
        assertEquals(CellState.EMPTY, vm.uiState.value.grid[1])
        assertEquals(CellState.EMPTY, vm.uiState.value.grid[2])
        assertTrue(n >= 8)
    }
}
