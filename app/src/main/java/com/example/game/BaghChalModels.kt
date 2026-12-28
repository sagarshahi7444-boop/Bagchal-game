package com.example.game

/**
 * Pieces occupying one of the 25 intersections of a Bagh Chal board.
 */
enum class Piece(val code: Byte) {
    EMPTY(0),
    TIGER(1),
    GOAT(2),
}

enum class TurnSide {
    GOAT,
    TIGER;

    fun opposite(): TurnSide = if (this == GOAT) TIGER else GOAT
}

enum class GameMode {
    PLAYER_VS_AI,
    PLAYER_VS_PLAYER,
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
}

enum class WinResult {
    NONE,
    TIGERS_WIN_CAPTURES,
    TIGERS_WIN_STALEMATE,
    GOATS_WIN_TRAPPED,
    DRAW_REPETITION,
}

/**
 * Represents a legal move in Bagh Chal.
 * For goat placement, [from] is -1 and [to] is the target intersection index (0..24).
 * For regular steps, [from] and [to] are adjacent connected intersections and [captured] is -1.
 * For tiger jumps, [captured] is the jumped goat intersection index.
 */
data class Move(
    val from: Int,
    val to: Int,
    val captured: Int = -1,
    val side: TurnSide,
) {
    val isPlacement: Boolean get() = from == -1
    val isCapture: Boolean get() = captured >= 0
}

/**
 * A jump descriptor for fast precomputed capture lookup from a given intersection.
 */
data class JumpEdge(
    val over: Int,
    val to: Int,
)

/**
 * Precomputed traditional 5x5 Bagh Chal (Alquerque) board graph.
 * Indices are row * 5 + col for row, col in 0..4.
 * Diagonals exist exclusively between intersections where (row + col) % 2 == 0.
 */
object BoardGraph {
    const val SIZE = 5
    const val CELLS = SIZE * SIZE
    const val TOTAL_GOATS = 20
    const val CAPTURES_TO_WIN = 5

    val INITIAL_TIGER_CORNERS = intArrayOf(0, 4, 20, 24)

    val neighbors: Array<IntArray> = Array(CELLS) { idx ->
        val r = idx / SIZE
        val c = idx % SIZE
        val list = mutableListOf<Int>()
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr !in 0 until SIZE || nc !in 0 until SIZE) continue
                val isDiag = dr != 0 && dc != 0
                if (isDiag && (r + c) % 2 != 0) continue
                list.add(nr * SIZE + nc)
            }
        }
        list.toIntArray()
    }

    val jumps: Array<Array<JumpEdge>> = Array(CELLS) { idx ->
        val r = idx / SIZE
        val c = idx % SIZE
        val list = mutableListOf<JumpEdge>()
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val isDiag = dr != 0 && dc != 0
                if (isDiag && (r + c) % 2 != 0) continue
                val mr = r + dr
                val mc = c + dc
                val tr = r + dr * 2
                val tc = c + dc * 2
                if (tr in 0 until SIZE && tc in 0 until SIZE) {
                    list.add(JumpEdge(over = mr * SIZE + mc, to = tr * SIZE + tc))
                }
            }
        }
        list.toTypedArray()
    }

    /** Unique undirected edges for rendering inlaid brass board lines cleanly once each. */
    val edges: List<Pair<Int, Int>> = buildList {
        for (u in 0 until CELLS) {
            for (v in neighbors[u]) {
                if (u < v) add(u to v)
            }
        }
    }

    /** Major strategic intersections that carry decorative lotus rosettes on traditional boards. */
    val rosetteIndices = setOf(0, 4, 12, 20, 24)

    fun rowOf(index: Int): Int = index / SIZE
    fun colOf(index: Int): Int = index % SIZE
    fun indexOf(row: Int, col: Int): Int = row * SIZE + col
}

/**
 * Immutable snapshot of a Bagh Chal game state.
 */
data class BoardState(
    val cells: List<Piece>,
    val turn: TurnSide = TurnSide.GOAT,
    val goatsToPlace: Int = BoardGraph.TOTAL_GOATS,
    val goatsCaptured: Int = 0,
    val moveCount: Int = 0,
    val lastMove: Move? = null,
    val winResult: WinResult = WinResult.NONE,
    val positionCounts: Map<Long, Int> = emptyMap(),
) {
    val isPlacementPhase: Boolean get() = goatsToPlace > 0
    val isGameOver: Boolean get() = winResult != WinResult.NONE
    val goatsOnBoard: Int get() = cells.count { it == Piece.GOAT }

    fun pieceAt(index: Int): Piece = cells[index]

    companion object {
        fun initial(): BoardState {
            val cells = MutableList(BoardGraph.CELLS) { Piece.EMPTY }
            for (corner in BoardGraph.INITIAL_TIGER_CORNERS) {
                cells[corner] = Piece.TIGER
            }
            val initialState = BoardState(
                cells = cells,
                turn = TurnSide.GOAT,
                goatsToPlace = BoardGraph.TOTAL_GOATS,
                goatsCaptured = 0,
                moveCount = 0,
                lastMove = null,
                winResult = WinResult.NONE,
            )
            val hash = BaghChalRules.computeZobristHash(initialState)
            return initialState.copy(positionCounts = mapOf(hash to 1))
        }
    }
}
