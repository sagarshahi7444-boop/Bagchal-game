package com.example.game

import kotlin.random.Random

/**
 * Pure, deterministic rules engine for traditional Nepali Bagh Chal (बाघचाल).
 */
object BaghChalRules {
    private const val REPETITION_LIMIT = 3

    // Deterministic Zobrist keys for fast hashing & transposition table lookup.
    private val zobristPiece: Array<LongArray>
    private val zobristTurnTiger: Long
    private val zobristGoatsToPlace: LongArray
    private val zobristCaptured: LongArray

    init {
        val rng = Random(0xBA64C4A1L)
        zobristPiece = Array(BoardGraph.CELLS) {
            LongArray(3) { rng.nextLong() }
        }
        zobristTurnTiger = rng.nextLong()
        zobristGoatsToPlace = LongArray(BoardGraph.TOTAL_GOATS + 1) { rng.nextLong() }
        zobristCaptured = LongArray(BoardGraph.CAPTURES_TO_WIN + 1) { rng.nextLong() }
    }

    fun computeZobristHash(state: BoardState): Long {
        var h = 0L
        for (i in 0 until BoardGraph.CELLS) {
            val p = state.cells[i]
            if (p != Piece.EMPTY) {
                h = h xor zobristPiece[i][p.code.toInt()]
            }
        }
        if (state.turn == TurnSide.TIGER) h = h xor zobristTurnTiger
        h = h xor zobristGoatsToPlace[state.goatsToPlace.coerceIn(0, BoardGraph.TOTAL_GOATS)]
        h = h xor zobristCaptured[state.goatsCaptured.coerceIn(0, BoardGraph.CAPTURES_TO_WIN)]
        return h
    }

    fun computeZobristHashRaw(
        board: ByteArray,
        turnTiger: Boolean,
        goatsToPlace: Int,
        goatsCaptured: Int,
    ): Long {
        var h = 0L
        for (i in 0 until BoardGraph.CELLS) {
            val code = board[i].toInt()
            if (code != 0) {
                h = h xor zobristPiece[i][code]
            }
        }
        if (turnTiger) h = h xor zobristTurnTiger
        h = h xor zobristGoatsToPlace[goatsToPlace.coerceIn(0, BoardGraph.TOTAL_GOATS)]
        h = h xor zobristCaptured[goatsCaptured.coerceIn(0, BoardGraph.CAPTURES_TO_WIN)]
        return h
    }

    /** Generates all legal moves for the current side to move. */
    fun generateLegalMoves(state: BoardState): List<Move> {
        if (state.isGameOver) return emptyList()
        return when (state.turn) {
            TurnSide.GOAT -> generateGoatMoves(state)
            TurnSide.TIGER -> generateTigerMoves(state)
        }
    }

    fun generateGoatMoves(state: BoardState): List<Move> {
        val moves = mutableListOf<Move>()
        if (state.goatsToPlace > 0) {
            for (i in 0 until BoardGraph.CELLS) {
                if (state.cells[i] == Piece.EMPTY) {
                    moves.add(Move(from = -1, to = i, captured = -1, side = TurnSide.GOAT))
                }
            }
        } else {
            for (i in 0 until BoardGraph.CELLS) {
                if (state.cells[i] == Piece.GOAT) {
                    for (adj in BoardGraph.neighbors[i]) {
                        if (state.cells[adj] == Piece.EMPTY) {
                            moves.add(Move(from = i, to = adj, captured = -1, side = TurnSide.GOAT))
                        }
                    }
                }
            }
        }
        return moves
    }

    fun generateTigerMoves(state: BoardState): List<Move> {
        val moves = mutableListOf<Move>()
        for (i in 0 until BoardGraph.CELLS) {
            if (state.cells[i] == Piece.TIGER) {
                // Captures
                for (jump in BoardGraph.jumps[i]) {
                    if (state.cells[jump.over] == Piece.GOAT && state.cells[jump.to] == Piece.EMPTY) {
                        moves.add(Move(from = i, to = jump.to, captured = jump.over, side = TurnSide.TIGER))
                    }
                }
                // Simple moves
                for (adj in BoardGraph.neighbors[i]) {
                    if (state.cells[adj] == Piece.EMPTY) {
                        moves.add(Move(from = i, to = adj, captured = -1, side = TurnSide.TIGER))
                    }
                }
            }
        }
        return moves
    }

    /** Returns all legal moves for a specific piece on the board. */
    fun legalMovesFrom(state: BoardState, fromIndex: Int): List<Move> {
        if (state.isGameOver || fromIndex !in 0 until BoardGraph.CELLS) return emptyList()
        val piece = state.cells[fromIndex]
        return when {
            state.turn == TurnSide.TIGER && piece == Piece.TIGER -> buildList {
                for (jump in BoardGraph.jumps[fromIndex]) {
                    if (state.cells[jump.over] == Piece.GOAT && state.cells[jump.to] == Piece.EMPTY) {
                        add(Move(from = fromIndex, to = jump.to, captured = jump.over, side = TurnSide.TIGER))
                    }
                }
                for (adj in BoardGraph.neighbors[fromIndex]) {
                    if (state.cells[adj] == Piece.EMPTY) {
                        add(Move(from = fromIndex, to = adj, captured = -1, side = TurnSide.TIGER))
                    }
                }
            }
            state.turn == TurnSide.GOAT && !state.isPlacementPhase && piece == Piece.GOAT -> buildList {
                for (adj in BoardGraph.neighbors[fromIndex]) {
                    if (state.cells[adj] == Piece.EMPTY) {
                        add(Move(from = fromIndex, to = adj, captured = -1, side = TurnSide.GOAT))
                    }
                }
            }
            else -> emptyList()
        }
    }

    /** Returns indices of all tigers that currently have zero legal moves or captures. */
    fun getTrappedTigerIndices(state: BoardState): Set<Int> {
        val trapped = mutableSetOf<Int>()
        for (i in 0 until BoardGraph.CELLS) {
            if (state.cells[i] == Piece.TIGER && !hasTigerMove(state.cells, i)) {
                trapped.add(i)
            }
        }
        return trapped
    }

    fun hasTigerMove(cells: List<Piece>, tigerIndex: Int): Boolean {
        for (adj in BoardGraph.neighbors[tigerIndex]) {
            if (cells[adj] == Piece.EMPTY) return true
        }
        for (jump in BoardGraph.jumps[tigerIndex]) {
            if (cells[jump.over] == Piece.GOAT && cells[jump.to] == Piece.EMPTY) return true
        }
        return false
    }

    fun areAllTigersTrapped(cells: List<Piece>): Boolean {
        for (i in 0 until BoardGraph.CELLS) {
            if (cells[i] == Piece.TIGER && hasTigerMove(cells, i)) return false
        }
        return true
    }

    fun hasAnyGoatMove(cells: List<Piece>, goatsToPlace: Int): Boolean {
        if (goatsToPlace > 0) {
            return cells.any { it == Piece.EMPTY }
        }
        for (i in 0 until BoardGraph.CELLS) {
            if (cells[i] == Piece.GOAT) {
                for (adj in BoardGraph.neighbors[i]) {
                    if (cells[adj] == Piece.EMPTY) return true
                }
            }
        }
        return false
    }

    /**
     * Applies a legal move and returns the next immutable [BoardState] with updated win/draw status.
     */
    fun applyMove(state: BoardState, move: Move): BoardState {
        require(!state.isGameOver) { "Cannot apply move after game over" }
        require(move.side == state.turn) { "Move side ${move.side} does not match turn ${state.turn}" }

        val nextCells = state.cells.toMutableList()
        var nextGoatsToPlace = state.goatsToPlace
        var nextCaptured = state.goatsCaptured

        if (move.isPlacement) {
            require(move.side == TurnSide.GOAT && state.goatsToPlace > 0) { "Invalid placement phase" }
            require(nextCells[move.to] == Piece.EMPTY) { "Target intersection is not empty" }
            nextCells[move.to] = Piece.GOAT
            nextGoatsToPlace -= 1
        } else {
            val movingPiece = nextCells[move.from]
            require(movingPiece != Piece.EMPTY && nextCells[move.to] == Piece.EMPTY) { "Invalid move squares" }
            nextCells[move.from] = Piece.EMPTY
            nextCells[move.to] = movingPiece
            if (move.isCapture) {
                require(nextCells[move.captured] == Piece.GOAT) { "No goat to capture" }
                nextCells[move.captured] = Piece.EMPTY
                nextCaptured += 1
            }
        }

        val nextTurn = state.turn.opposite()
        val draft = BoardState(
            cells = nextCells,
            turn = nextTurn,
            goatsToPlace = nextGoatsToPlace,
            goatsCaptured = nextCaptured,
            moveCount = state.moveCount + 1,
            lastMove = move,
            winResult = WinResult.NONE,
        )
        val hash = computeZobristHash(draft)
        val nextCounts = state.positionCounts.toMutableMap()
        val count = (nextCounts[hash] ?: 0) + 1
        nextCounts[hash] = count

        val winResult = when {
            nextCaptured >= BoardGraph.CAPTURES_TO_WIN -> WinResult.TIGERS_WIN_CAPTURES
            areAllTigersTrapped(nextCells) -> WinResult.GOATS_WIN_TRAPPED
            nextTurn == TurnSide.GOAT && !hasAnyGoatMove(nextCells, nextGoatsToPlace) -> WinResult.TIGERS_WIN_STALEMATE
            count >= REPETITION_LIMIT -> WinResult.DRAW_REPETITION
            else -> WinResult.NONE
        }

        return draft.copy(
            winResult = winResult,
            positionCounts = nextCounts,
        )
    }

    /** Returns intersection indices of goats currently threatened by an immediate tiger jump. */
    fun getThreatenedGoatIndices(state: BoardState): Set<Int> {
        val threatened = mutableSetOf<Int>()
        for (i in 0 until BoardGraph.CELLS) {
            if (state.cells[i] == Piece.TIGER) {
                for (jump in BoardGraph.jumps[i]) {
                    if (state.cells[jump.over] == Piece.GOAT && state.cells[jump.to] == Piece.EMPTY) {
                        threatened.add(jump.over)
                    }
                }
            }
        }
        return threatened
    }
}
