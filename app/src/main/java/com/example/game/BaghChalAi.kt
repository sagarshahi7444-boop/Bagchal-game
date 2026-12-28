package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Intelligent on-device Alpha-Beta Minimax AI for Bagh Chal with:
 * - Zobrist transposition table
 * - Capture / tactical move ordering
 * - Phase-aware Nepali Bagh Chal positional evaluation
 * - Three balanced difficulties: Easy, Medium, and Hard (Master)
 */
object BaghChalAi {
    private const val EMPTY: Byte = 0
    private const val TIGER: Byte = 1
    private const val GOAT: Byte = 2

    private const val SCORE_TIGER_WIN = 1_000_000
    private const val SCORE_GOAT_WIN = -1_000_000
    private const val TT_EXACT: Byte = 0
    private const val TT_LOWER: Byte = 1
    private const val TT_UPPER: Byte = 2
    private const val TT_MAX_SIZE = 120_000

    private class TTEntry(
        val depth: Int,
        val score: Int,
        val flag: Byte,
        val bestFrom: Int,
        val bestTo: Int,
    )

    private class RawMove(
        val from: Int,
        val to: Int,
        val captured: Int,
        val orderScore: Int,
    )

    // Precomputed centrality bonus (center (2,2) and diamond nodes are very strong in Bagh Chal).
    private val centerBonus = intArrayOf(
        8, 3, 7, 3, 8,
        3, 6, 5, 6, 3,
        7, 5, 10, 5, 7,
        3, 6, 5, 6, 3,
        8, 3, 7, 3, 8,
    )

    // Edge/corner safety bonus for goats during placement (edges reduce immediate jump vectors).
    private val goatSafetyBonus = intArrayOf(
        6, 5, 6, 5, 6,
        5, 2, 3, 2, 5,
        6, 3, 4, 3, 6,
        5, 2, 3, 2, 5,
        6, 5, 6, 5, 6,
    )

    private class SearchContext(
        val rng: Random,
        val deadlineNanos: Long,
        var nodesSearched: Int = 0,
        var timedOut: Boolean = false,
        val tt: HashMap<Long, TTEntry> = HashMap(32_768),
    )

    /**
     * Selects the best move for [state] at the requested [difficulty].
     * Always executes deterministically fast and returns null only when no legal move exists.
     */
    fun chooseMove(
        state: BoardState,
        difficulty: Difficulty,
        randomSeed: Long = System.nanoTime(),
    ): Move? {
        val legalMoves = BaghChalRules.generateLegalMoves(state)
        if (legalMoves.isEmpty()) return null
        if (legalMoves.size == 1) return legalMoves.first()

        val rng = Random(randomSeed)
        val board = ByteArray(BoardGraph.CELLS) { state.cells[it].code }
        val turnTiger = state.turn == TurnSide.TIGER

        return when (difficulty) {
            Difficulty.EASY -> pickEasyMove(board, turnTiger, state.goatsToPlace, state.goatsCaptured, legalMoves, rng)
            Difficulty.MEDIUM -> searchIterative(
                board = board,
                turnTiger = turnTiger,
                goatsToPlace = state.goatsToPlace,
                goatsCaptured = state.goatsCaptured,
                maxDepth = if (state.goatsToPlace > 0) 3 else 4,
                timeBudgetMs = 380L,
                noiseRange = 22,
                rng = rng,
                positionCounts = state.positionCounts,
                side = state.turn,
            )
            Difficulty.HARD -> searchIterative(
                board = board,
                turnTiger = turnTiger,
                goatsToPlace = state.goatsToPlace,
                goatsCaptured = state.goatsCaptured,
                maxDepth = if (state.goatsToPlace > 0) 5 else 6,
                timeBudgetMs = 950L,
                noiseRange = 0,
                rng = rng,
                positionCounts = state.positionCounts,
                side = state.turn,
            )
        }
    }

    /** Fast move suggestion used by the Hint button. */
    fun suggestHint(state: BoardState): Move? =
        chooseMove(state, Difficulty.HARD)

    private fun pickEasyMove(
        board: ByteArray,
        turnTiger: Boolean,
        goatsToPlace: Int,
        goatsCaptured: Int,
        legalMoves: List<Move>,
        rng: Random,
    ): Move {
        // 35% chance of playful imperfect move, otherwise 1-ply smart pick
        if (rng.nextInt(100) < 35) {
            val captures = legalMoves.filter { it.isCapture }
            return if (captures.isNotEmpty() && rng.nextInt(100) < 60) {
                captures.random(rng)
            } else {
                legalMoves.random(rng)
            }
        }

        val scored = legalMoves.map { m ->
            val savedTo = board[m.to]
            val savedCap = if (m.captured >= 0) board[m.captured] else EMPTY
            if (m.from >= 0) board[m.from] = EMPTY
            board[m.to] = if (turnTiger) TIGER else GOAT
            if (m.captured >= 0) board[m.captured] = EMPTY

            val nextGoatsToPlace = if (m.isPlacement) goatsToPlace - 1 else goatsToPlace
            val nextCaptured = if (m.isCapture) goatsCaptured + 1 else goatsCaptured
            val score = evaluate(board, nextGoatsToPlace, nextCaptured) + rng.nextInt(-95, 96)

            // undo
            board[m.to] = savedTo
            if (m.from >= 0) board[m.from] = if (turnTiger) TIGER else GOAT
            if (m.captured >= 0) board[m.captured] = savedCap

            m to score
        }

        return if (turnTiger) {
            scored.maxByOrNull { it.second }!!.first
        } else {
            scored.minByOrNull { it.second }!!.first
        }
    }

    private fun searchIterative(
        board: ByteArray,
        turnTiger: Boolean,
        goatsToPlace: Int,
        goatsCaptured: Int,
        maxDepth: Int,
        timeBudgetMs: Long,
        noiseRange: Int,
        rng: Random,
        positionCounts: Map<Long, Int>,
        side: TurnSide,
    ): Move {
        val ctx = SearchContext(
            rng = rng,
            deadlineNanos = System.nanoTime() + timeBudgetMs * 1_000_000L,
        )

        val rootMoves = generateRawMoves(board, turnTiger, goatsToPlace, -1, -1)
        var bestMove: RawMove = rootMoves.first()

        for (depth in 1..maxDepth) {
            if (System.nanoTime() >= ctx.deadlineNanos) break
            var iterBestMove: RawMove? = null
            var iterBestScore = if (turnTiger) Int.MIN_VALUE / 2 else Int.MAX_VALUE / 2
            var alpha = Int.MIN_VALUE / 2
            var beta = Int.MAX_VALUE / 2

            // Put previous iteration's best move first for maximal pruning
            val ordered = rootMoves.sortedByDescending {
                val prevBonus = if (it.from == bestMove.from && it.to == bestMove.to) 100_000 else 0
                it.orderScore + prevBonus
            }

            for (m in ordered) {
                val prevFrom = if (m.from >= 0) board[m.from] else EMPTY
                val prevCap = if (m.captured >= 0) board[m.captured] else EMPTY
                if (m.from >= 0) board[m.from] = EMPTY
                board[m.to] = if (turnTiger) TIGER else GOAT
                if (m.captured >= 0) board[m.captured] = EMPTY

                val nextGoats = if (m.from == -1) goatsToPlace - 1 else goatsToPlace
                val nextCaps = if (m.captured >= 0) goatsCaptured + 1 else goatsCaptured
                val childHash = BaghChalRules.computeZobristHashRaw(board, !turnTiger, nextGoats, nextCaps)
                val repetitionPenalty = if ((positionCounts[childHash] ?: 0) >= 2) {
                    if (turnTiger) -140 else 140
                } else 0

                val baseScore = alphaBeta(
                    board = board,
                    turnTiger = !turnTiger,
                    goatsToPlace = nextGoats,
                    goatsCaptured = nextCaps,
                    depth = depth - 1,
                    alphaInit = alpha,
                    betaInit = beta,
                    ply = 1,
                    ctx = ctx,
                )
                val score = baseScore + repetitionPenalty + if (noiseRange > 0) rng.nextInt(-noiseRange, noiseRange + 1) else 0

                // Undo
                board[m.to] = EMPTY
                if (m.from >= 0) board[m.from] = prevFrom
                if (m.captured >= 0) board[m.captured] = prevCap

                if (ctx.timedOut) break

                if (turnTiger) {
                    if (score > iterBestScore) {
                        iterBestScore = score
                        iterBestMove = m
                    }
                    alpha = max(alpha, iterBestScore)
                } else {
                    if (score < iterBestScore) {
                        iterBestScore = score
                        iterBestMove = m
                    }
                    beta = min(beta, iterBestScore)
                }
            }

            if (!ctx.timedOut && iterBestMove != null) {
                bestMove = iterBestMove
                // Early exit on forced win found
                if (turnTiger && iterBestScore >= SCORE_TIGER_WIN - 100) break
                if (!turnTiger && iterBestScore <= SCORE_GOAT_WIN + 100) break
            }
        }

        return Move(
            from = bestMove.from,
            to = bestMove.to,
            captured = bestMove.captured,
            side = side,
        )
    }

    private fun alphaBeta(
        board: ByteArray,
        turnTiger: Boolean,
        goatsToPlace: Int,
        goatsCaptured: Int,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        ply: Int,
        ctx: SearchContext,
    ): Int {
        ctx.nodesSearched += 1
        if ((ctx.nodesSearched and 1023) == 0 && System.nanoTime() >= ctx.deadlineNanos) {
            ctx.timedOut = true
            return evaluate(board, goatsToPlace, goatsCaptured)
        }

        // Terminal checks
        if (goatsCaptured >= BoardGraph.CAPTURES_TO_WIN) {
            return SCORE_TIGER_WIN - ply
        }
        val trappedCount = countTrappedTigers(board)
        if (trappedCount == 4) {
            return SCORE_GOAT_WIN + ply
        }

        if (depth <= 0) {
            return evaluate(board, goatsToPlace, goatsCaptured)
        }

        val hash = BaghChalRules.computeZobristHashRaw(board, turnTiger, goatsToPlace, goatsCaptured)
        var alpha = alphaInit
        var beta = betaInit
        var ttFrom = -1
        var ttTo = -1

        val ttEntry = ctx.tt[hash]
        if (ttEntry != null) {
            ttFrom = ttEntry.bestFrom
            ttTo = ttEntry.bestTo
            if (ttEntry.depth >= depth) {
                when (ttEntry.flag) {
                    TT_EXACT -> return ttEntry.score
                    TT_LOWER -> alpha = max(alpha, ttEntry.score)
                    TT_UPPER -> beta = min(beta, ttEntry.score)
                }
                if (alpha >= beta) return ttEntry.score
            }
        }

        val moves = generateRawMoves(board, turnTiger, goatsToPlace, ttFrom, ttTo)
        if (moves.isEmpty()) {
            return if (turnTiger) SCORE_GOAT_WIN + ply else SCORE_TIGER_WIN - ply
        }

        var bestScore = if (turnTiger) Int.MIN_VALUE / 2 else Int.MAX_VALUE / 2
        var bestFrom = moves.first().from
        var bestTo = moves.first().to

        for (m in moves) {
            val prevFrom = if (m.from >= 0) board[m.from] else EMPTY
            val prevCap = if (m.captured >= 0) board[m.captured] else EMPTY
            if (m.from >= 0) board[m.from] = EMPTY
            board[m.to] = if (turnTiger) TIGER else GOAT
            if (m.captured >= 0) board[m.captured] = EMPTY

            val score = alphaBeta(
                board = board,
                turnTiger = !turnTiger,
                goatsToPlace = if (m.from == -1) goatsToPlace - 1 else goatsToPlace,
                goatsCaptured = if (m.captured >= 0) goatsCaptured + 1 else goatsCaptured,
                depth = depth - 1,
                alphaInit = alpha,
                betaInit = beta,
                ply = ply + 1,
                ctx = ctx,
            )

            board[m.to] = EMPTY
            if (m.from >= 0) board[m.from] = prevFrom
            if (m.captured >= 0) board[m.captured] = prevCap

            if (ctx.timedOut) return bestScore

            if (turnTiger) {
                if (score > bestScore) {
                    bestScore = score
                    bestFrom = m.from
                    bestTo = m.to
                }
                if (bestScore > alpha) alpha = bestScore
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestFrom = m.from
                    bestTo = m.to
                }
                if (bestScore < beta) beta = bestScore
            }

            if (alpha >= beta) break
        }

        if (ctx.tt.size < TT_MAX_SIZE) {
            val flag = when {
                bestScore <= alphaInit -> TT_UPPER
                bestScore >= betaInit -> TT_LOWER
                else -> TT_EXACT
            }
            ctx.tt[hash] = TTEntry(depth, bestScore, flag, bestFrom, bestTo)
        }

        return bestScore
    }

    private fun generateRawMoves(
        board: ByteArray,
        turnTiger: Boolean,
        goatsToPlace: Int,
        ttFrom: Int,
        ttTo: Int,
    ): List<RawMove> {
        val list = ArrayList<RawMove>(24)
        if (turnTiger) {
            for (i in 0 until BoardGraph.CELLS) {
                if (board[i] != TIGER) continue
                for (jump in BoardGraph.jumps[i]) {
                    if (board[jump.over] == GOAT && board[jump.to] == EMPTY) {
                        val ttBonus = if (i == ttFrom && jump.to == ttTo) 50_000 else 0
                        list.add(RawMove(i, jump.to, jump.over, 10_000 + centerBonus[jump.to] + ttBonus))
                    }
                }
                for (adj in BoardGraph.neighbors[i]) {
                    if (board[adj] == EMPTY) {
                        val ttBonus = if (i == ttFrom && adj == ttTo) 50_000 else 0
                        list.add(RawMove(i, adj, -1, 100 + centerBonus[adj] * 5 + ttBonus))
                    }
                }
            }
        } else {
            if (goatsToPlace > 0) {
                for (i in 0 until BoardGraph.CELLS) {
                    if (board[i] != EMPTY) continue
                    val ttBonus = if (ttFrom == -1 && i == ttTo) 50_000 else 0
                    val adjacentTigers = countAdjacent(board, i, TIGER)
                    val adjacentGoats = countAdjacent(board, i, GOAT)
                    val blocksCapture = if (isBlockingTigerJump(board, i)) 350 else 0
                    val order = goatSafetyBonus[i] * 8 + adjacentGoats * 18 - adjacentTigers * 14 + blocksCapture + ttBonus
                    list.add(RawMove(-1, i, -1, order))
                }
            } else {
                for (i in 0 until BoardGraph.CELLS) {
                    if (board[i] != GOAT) continue
                    for (adj in BoardGraph.neighbors[i]) {
                        if (board[adj] != EMPTY) continue
                        val ttBonus = if (i == ttFrom && adj == ttTo) 50_000 else 0
                        val blocksCapture = if (isBlockingTigerJump(board, adj)) 300 else 0
                        val order = goatSafetyBonus[adj] * 6 + countAdjacent(board, adj, GOAT) * 14 + blocksCapture + ttBonus
                        list.add(RawMove(i, adj, -1, order))
                    }
                }
            }
        }
        list.sortByDescending { it.orderScore }
        return list
    }

    /**
     * Positive score favors Tigers; negative score favors Goats.
     */
    private fun evaluate(board: ByteArray, goatsToPlace: Int, goatsCaptured: Int): Int {
        var score = 0

        // 1. Material / capture progress (non-linear escalation near 5 captures)
        score += when (goatsCaptured) {
            0 -> 0
            1 -> 950
            2 -> 2_150
            3 -> 3_800
            4 -> 6_200
            else -> SCORE_TIGER_WIN
        }

        // 2. Tiger mobility, trapped tigers, and threatened capture forks
        var tigerMobility = 0
        var trappedTigers = 0
        var immediateCaptures = 0
        var tigerCenter = 0

        for (i in 0 until BoardGraph.CELLS) {
            val piece = board[i]
            if (piece == TIGER) {
                var moves = 0
                for (adj in BoardGraph.neighbors[i]) {
                    if (board[adj] == EMPTY) moves++
                }
                for (jump in BoardGraph.jumps[i]) {
                    if (board[jump.over] == GOAT && board[jump.to] == EMPTY) {
                        moves++
                        immediateCaptures++
                    }
                }
                tigerMobility += moves
                if (moves == 0) trappedTigers++
                tigerCenter += centerBonus[i]
            }
        }

        if (trappedTigers == 4) return SCORE_GOAT_WIN

        score += tigerMobility * 42
        score -= trappedTigers * 360
        if (trappedTigers == 3) score -= 550
        score += immediateCaptures * 240
        // Double/fork capture threats are especially lethal
        if (immediateCaptures >= 2) score += 280
        score += tigerCenter * 8

        // 3. Goat formation strength & safety
        var goatClusters = 0
        var goatSafeEdges = 0
        for (i in 0 until BoardGraph.CELLS) {
            if (board[i] == GOAT) {
                goatClusters += countAdjacent(board, i, GOAT)
                if (goatsToPlace > 0) {
                    goatSafeEdges += goatSafetyBonus[i]
                }
            }
        }
        score -= goatClusters * 11
        if (goatsToPlace > 0) {
            score -= goatSafeEdges * 7
        }

        // Bonus for tigers having open space when goats run out of placement
        if (goatsToPlace == 0 && tigerMobility >= 8) {
            score += 180
        }

        return score
    }

    private fun countTrappedTigers(board: ByteArray): Int {
        var trapped = 0
        for (i in 0 until BoardGraph.CELLS) {
            if (board[i] == TIGER) {
                var canMove = false
                for (adj in BoardGraph.neighbors[i]) {
                    if (board[adj] == EMPTY) {
                        canMove = true
                        break
                    }
                }
                if (!canMove) {
                    for (jump in BoardGraph.jumps[i]) {
                        if (board[jump.over] == GOAT && board[jump.to] == EMPTY) {
                            canMove = true
                            break
                        }
                    }
                }
                if (!canMove) trapped++
            }
        }
        return trapped
    }

    private fun countAdjacent(board: ByteArray, index: Int, target: Byte): Int {
        var count = 0
        for (adj in BoardGraph.neighbors[index]) {
            if (board[adj] == target) count++
        }
        return count
    }

    private fun isBlockingTigerJump(board: ByteArray, index: Int): Boolean {
        // Direct check: is any tiger adjacent to a goat whose landing square is `index`?
        for (t in 0 until BoardGraph.CELLS) {
            if (board[t] != TIGER) continue
            for (jump in BoardGraph.jumps[t]) {
                if (jump.to == index && board[jump.over] == GOAT) return true
            }
        }
        return false
    }
}
