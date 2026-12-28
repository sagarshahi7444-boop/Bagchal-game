package com.example

import com.example.game.BaghChalAi
import com.example.game.BaghChalRules
import com.example.game.BoardGraph
import com.example.game.BoardState
import com.example.game.Difficulty
import com.example.game.Move
import com.example.game.Piece
import com.example.game.TurnSide
import com.example.game.WinResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BaghChalGameTest {

    @Test
    fun initialBoardHasFourCornerTigersAndTwentyGoatsToPlace() {
        val state = BoardState.initial()
        assertEquals(TurnSide.GOAT, state.turn)
        assertEquals(20, state.goatsToPlace)
        assertEquals(0, state.goatsCaptured)
        assertEquals(Piece.TIGER, state.pieceAt(0))
        assertEquals(Piece.TIGER, state.pieceAt(4))
        assertEquals(Piece.TIGER, state.pieceAt(20))
        assertEquals(Piece.TIGER, state.pieceAt(24))
        assertEquals(21, BaghChalRules.generateLegalMoves(state).size)
    }

    @Test
    fun diagonalConnectivityFollowsTraditionalParityRule() {
        // (0,0) corner is even parity -> connects diagonally to (1,1)=6
        assertTrue(BoardGraph.neighbors[0].contains(6))
        // (0,1)=1 is odd parity -> no diagonal edges (only 0, 2, 6)
        assertEquals(setOf(0, 2, 6), BoardGraph.neighbors[1].toSet())
        // Center (2,2)=12 has all 8 neighbors
        assertEquals(8, BoardGraph.neighbors[12].size)
        // Edge midpoint (0,2)=2 has 5 neighbors including diamond diagonals 6 and 8
        assertEquals(setOf(1, 3, 6, 7, 8), BoardGraph.neighbors[2].toSet())
    }

    @Test
    fun tigerCapturesGoatAlongDiagonalJumpAndWinsAtFiveCaptures() {
        val cells = MutableList(25) { Piece.EMPTY }
        cells[0] = Piece.TIGER
        cells[6] = Piece.GOAT // (1,1)
        cells[4] = Piece.TIGER
        cells[20] = Piece.TIGER
        cells[24] = Piece.TIGER

        val state = BoardState(
            cells = cells,
            turn = TurnSide.TIGER,
            goatsToPlace = 10,
            goatsCaptured = 4,
        )
        val moves = BaghChalRules.legalMovesFrom(state, 0)
        val capture = moves.firstOrNull { it.isCapture && it.to == 12 && it.captured == 6 }
        assertNotNull(capture)

        val next = BaghChalRules.applyMove(state, capture!!)
        assertEquals(Piece.EMPTY, next.pieceAt(0))
        assertEquals(Piece.EMPTY, next.pieceAt(6))
        assertEquals(Piece.TIGER, next.pieceAt(12))
        assertEquals(5, next.goatsCaptured)
        assertEquals(WinResult.TIGERS_WIN_CAPTURES, next.winResult)
    }

    @Test
    fun goatsWinWhenAllFourTigersAreCompletelyTrapped() {
        val cells = MutableList(25) { Piece.EMPTY }
        // Place 4 tigers at corners
        cells[0] = Piece.TIGER
        cells[4] = Piece.TIGER
        cells[20] = Piece.TIGER
        cells[24] = Piece.TIGER

        // Surround every corner tiger both at distance 1 and distance 2 along every valid ray
        val blockers = listOf(
            // (0,0) blocked at (0,1),(0,2),(1,0),(2,0),(1,1),(2,2)
            1, 2, 5, 10, 6, 12,
            // (0,4) blocked at (0,3),(0,2),(1,4),(2,4),(1,3),(2,2)
            3, 9, 14, 8,
            // (4,0) blocked at (3,0),(2,0),(4,1),(4,2),(3,1),(2,2)
            15, 21, 22, 16,
            // (4,4) blocked at (3,4),(2,4),(4,3),(4,2),(3,3),(2,2)
            19, 23, 18,
        )
        blockers.forEach { cells[it] = Piece.GOAT }

        // Remove one blocker to make the final winning placement at 1
        cells[1] = Piece.EMPTY
        val preWin = BoardState(cells = cells, turn = TurnSide.GOAT, goatsToPlace = 1, goatsCaptured = 0)
        assertFalse(BaghChalRules.areAllTigersTrapped(preWin.cells))

        val postWin = BaghChalRules.applyMove(preWin, Move(from = -1, to = 1, side = TurnSide.GOAT))
        assertTrue(BaghChalRules.areAllTigersTrapped(postWin.cells))
        assertEquals(WinResult.GOATS_WIN_TRAPPED, postWin.winResult)
    }

    @Test
    fun aiSelectsImmediateWinningCaptureAtAllDifficulties() {
        val cells = MutableList(25) { Piece.EMPTY }
        cells[0] = Piece.TIGER
        cells[4] = Piece.TIGER
        cells[20] = Piece.TIGER
        cells[24] = Piece.TIGER
        cells[6] = Piece.GOAT // immediately capturable by tiger at 0 -> 12

        val state = BoardState(
            cells = cells,
            turn = TurnSide.TIGER,
            goatsToPlace = 10,
            goatsCaptured = 4,
        )
        val mediumMove = BaghChalAi.chooseMove(state, Difficulty.MEDIUM, randomSeed = 1L)
        val hardMove = BaghChalAi.chooseMove(state, Difficulty.HARD, randomSeed = 1L)
        assertNotNull(mediumMove)
        assertNotNull(hardMove)
        assertTrue(mediumMove!!.isCapture)
        assertTrue(hardMove!!.isCapture)
        assertEquals(WinResult.TIGERS_WIN_CAPTURES, BaghChalRules.applyMove(state, hardMove).winResult)
    }

    @Test
    fun aiProducesValidMoveForBothSidesFromInitialState() {
        val start = BoardState.initial()
        val goatMove = BaghChalAi.chooseMove(start, Difficulty.MEDIUM, randomSeed = 42L)
        assertNotNull(goatMove)
        assertTrue(goatMove!!.isPlacement)
        val afterGoat = BaghChalRules.applyMove(start, goatMove)

        val tigerMove = BaghChalAi.chooseMove(afterGoat, Difficulty.MEDIUM, randomSeed = 42L)
        assertNotNull(tigerMove)
        val afterTiger = BaghChalRules.applyMove(afterGoat, tigerMove!!)
        assertEquals(TurnSide.GOAT, afterTiger.turn)
        assertEquals(2, afterTiger.moveCount)
    }
}
