package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.AppLanguage
import com.example.data.AppPreferencesRepository
import com.example.data.UserSettings
import com.example.data.VisualTheme
import com.example.game.BaghChalAi
import com.example.game.BaghChalRules
import com.example.game.BoardState
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.Move
import com.example.game.Piece
import com.example.game.TurnSide
import com.example.game.WinResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    HOME,
    GAME,
}

enum class BannerEvent {
    GOAT_CAPTURED,
    TIGER_TRAPPED,
    DANGER_WARNING,
}

data class ActiveMoveAnimation(
    val id: Long,
    val move: Move,
    val piece: Piece,
)

data class BaghChalUiState(
    val screen: AppScreen = AppScreen.HOME,
    val settings: UserSettings = UserSettings(),
    val board: BoardState = BoardState.initial(),
    val gameMode: GameMode = GameMode.PLAYER_VS_AI,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val humanSide: TurnSide = TurnSide.GOAT,
    val hasActiveMatch: Boolean = false,
    val undoStack: List<BoardState> = emptyList(),
    val selectedIndex: Int? = null,
    val legalTargets: Map<Int, Move> = emptyMap(),
    val trappedTigers: Set<Int> = emptySet(),
    val threatenedGoats: Set<Int> = emptySet(),
    val hintMove: Move? = null,
    val isAiThinking: Boolean = false,
    val isPaused: Boolean = false,
    val showSetupSheet: Boolean = false,
    val showSettings: Boolean = false,
    val showHowToPlay: Boolean = false,
    val showRestartConfirm: Boolean = false,
    val showNewGameConfirm: Boolean = false,
    val showResetStatsConfirm: Boolean = false,
    val setupMode: GameMode = GameMode.PLAYER_VS_AI,
    val setupDifficulty: Difficulty = Difficulty.MEDIUM,
    val setupSide: TurnSide = TurnSide.GOAT,
    val elapsedSeconds: Int = 0,
    val activeMoveAnim: ActiveMoveAnimation? = null,
    val captureBurstIndex: Int? = null,
    val captureBurstId: Long = 0L,
    val bannerEvent: BannerEvent? = null,
    val bannerId: Long = 0L,
    val recordedMatchOutcome: Boolean = false,
) {
    val isHumanTurn: Boolean
        get() = when {
            board.isGameOver -> false
            gameMode == GameMode.PLAYER_VS_PLAYER -> true
            else -> board.turn == humanSide
        }

    val canUndo: Boolean
        get() = undoStack.isNotEmpty() && !isAiThinking && !board.isGameOver

    val canHint: Boolean
        get() = isHumanTurn && !isAiThinking && !board.isGameOver && !isPaused
}

class BaghChalViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = AppPreferencesRepository(application)
    private val soundManager = SoundEffectsManager(application)

    private val _uiState = MutableStateFlow(BaghChalUiState())
    val uiState: StateFlow<BaghChalUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var timerJob: Job? = null
    private var bannerJob: Job? = null
    private var animCounter = 0L
    private var initializedDefaults = false

    init {
        viewModelScope.launch {
            preferences.settingsFlow.collect { loaded ->
                soundManager.soundEnabled = loaded.soundEnabled
                soundManager.hapticsEnabled = loaded.hapticsEnabled
                _uiState.update { current ->
                    if (!initializedDefaults) {
                        initializedDefaults = true
                        current.copy(
                            settings = loaded,
                            gameMode = loaded.preferredMode,
                            difficulty = loaded.preferredDifficulty,
                            humanSide = loaded.preferredHumanSide,
                            setupMode = loaded.preferredMode,
                            setupDifficulty = loaded.preferredDifficulty,
                            setupSide = loaded.preferredHumanSide,
                        )
                    } else {
                        current.copy(settings = loaded)
                    }
                }
            }
        }
        startClockLoop()
    }

    private fun startClockLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { s ->
                    val shouldTick = s.screen == AppScreen.GAME &&
                        !s.isPaused &&
                        !s.showSettings &&
                        !s.showHowToPlay &&
                        !s.board.isGameOver
                    if (shouldTick) s.copy(elapsedSeconds = s.elapsedSeconds + 1) else s
                }
            }
        }
    }

    // ---- Navigation & Overlays ----

    fun openSetup(mode: GameMode) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update {
            it.copy(
                showSetupSheet = true,
                setupMode = mode,
                setupDifficulty = it.settings.preferredDifficulty,
                setupSide = it.settings.preferredHumanSide,
            )
        }
    }

    fun dismissSetup() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(showSetupSheet = false) }
    }

    fun updateSetupDifficulty(difficulty: Difficulty) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(setupDifficulty = difficulty) }
    }

    fun updateSetupSide(side: TurnSide) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(setupSide = side) }
    }

    fun startConfiguredMatch() {
        val snapshot = _uiState.value
        val mode = snapshot.setupMode
        val diff = snapshot.setupDifficulty
        val side = snapshot.setupSide
        viewModelScope.launch {
            preferences.setMatchDefaults(mode, diff, side)
        }
        startNewMatch(mode, diff, side)
    }

    fun startQuickPvP() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch {
            val s = _uiState.value
            preferences.setMatchDefaults(GameMode.PLAYER_VS_PLAYER, s.difficulty, s.humanSide)
        }
        startNewMatch(GameMode.PLAYER_VS_PLAYER, _uiState.value.difficulty, TurnSide.GOAT)
    }

    fun resumeExistingMatch() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update {
            it.copy(
                screen = AppScreen.GAME,
                isPaused = false,
                showSetupSheet = false,
                showSettings = false,
                showHowToPlay = false,
            )
        }
        maybeScheduleAiTurn()
    }

    fun startNewMatch(mode: GameMode, difficulty: Difficulty, humanSide: TurnSide) {
        aiJob?.cancel()
        bannerJob?.cancel()
        soundManager.play(SoundEffectsManager.Effect.PLACE_GOAT)

        val freshBoard = BoardState.initial()
        _uiState.update {
            it.copy(
                screen = AppScreen.GAME,
                board = freshBoard,
                gameMode = mode,
                difficulty = difficulty,
                humanSide = humanSide,
                hasActiveMatch = true,
                undoStack = emptyList(),
                selectedIndex = null,
                legalTargets = emptyMap(),
                trappedTigers = emptySet(),
                threatenedGoats = emptySet(),
                hintMove = null,
                isAiThinking = false,
                isPaused = false,
                showSetupSheet = false,
                showSettings = false,
                showHowToPlay = false,
                showRestartConfirm = false,
                showNewGameConfirm = false,
                elapsedSeconds = 0,
                activeMoveAnim = null,
                captureBurstIndex = null,
                bannerEvent = null,
                recordedMatchOutcome = false,
            )
        }
        maybeScheduleAiTurn()
    }

    fun pauseGame() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        aiJob?.cancel()
        _uiState.update { it.copy(isPaused = true, isAiThinking = false) }
    }

    fun resumeGame() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(isPaused = false) }
        maybeScheduleAiTurn()
    }

    fun goHome() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        aiJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                isPaused = false,
                isAiThinking = false,
                showRestartConfirm = false,
                showNewGameConfirm = false,
                showSetupSheet = false,
            )
        }
    }

    fun requestRestart() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        if (_uiState.value.board.moveCount == 0 || _uiState.value.board.isGameOver) {
            confirmRestart()
        } else {
            _uiState.update { it.copy(showRestartConfirm = true) }
        }
    }

    fun dismissRestartConfirm() {
        _uiState.update { it.copy(showRestartConfirm = false) }
    }

    fun confirmRestart() {
        val s = _uiState.value
        startNewMatch(s.gameMode, s.difficulty, s.humanSide)
    }

    fun requestNewGameFromMatch() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        if (_uiState.value.board.moveCount == 0 || _uiState.value.board.isGameOver) {
            confirmNewGameSetup()
        } else {
            _uiState.update { it.copy(showNewGameConfirm = true) }
        }
    }

    fun dismissNewGameConfirm() {
        _uiState.update { it.copy(showNewGameConfirm = false) }
    }

    fun confirmNewGameSetup() {
        aiJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                isPaused = false,
                isAiThinking = false,
                showNewGameConfirm = false,
                showSetupSheet = true,
                setupMode = it.gameMode,
                setupDifficulty = it.difficulty,
                setupSide = it.humanSide,
            )
        }
    }

    fun openSettings() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(showSettings = true) }
    }

    fun closeSettings() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(showSettings = false) }
    }

    fun openHowToPlay() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(showHowToPlay = true) }
    }

    fun closeHowToPlay() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(showHowToPlay = false) }
    }

    fun requestResetStats() {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(showResetStatsConfirm = true) }
    }

    fun dismissResetStats() {
        _uiState.update { it.copy(showResetStatsConfirm = false) }
    }

    fun confirmResetStats() {
        soundManager.play(SoundEffectsManager.Effect.UNDO)
        viewModelScope.launch { preferences.resetStats() }
        _uiState.update { it.copy(showResetStatsConfirm = false) }
    }

    // ---- Preferences ----

    fun toggleLanguage() {
        val next = if (_uiState.value.settings.language == AppLanguage.ENGLISH) {
            AppLanguage.NEPALI
        } else {
            AppLanguage.ENGLISH
        }
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setLanguage(language) }
    }

    fun setVisualTheme(theme: VisualTheme) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setVisualTheme(theme) }
    }

    fun toggleSound() {
        val next = !_uiState.value.settings.soundEnabled
        soundManager.soundEnabled = next
        if (next) soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setSoundEnabled(next) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundManager.soundEnabled = enabled
        if (enabled) soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        soundManager.hapticsEnabled = enabled
        if (enabled) soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setHapticsEnabled(enabled) }
    }

    fun setShowMoveGuides(enabled: Boolean) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setShowMoveGuides(enabled) }
    }

    fun setShowThreatWarnings(enabled: Boolean) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        viewModelScope.launch { preferences.setShowThreatWarnings(enabled) }
    }

    fun setDefaultDifficulty(difficulty: Difficulty) {
        soundManager.play(SoundEffectsManager.Effect.TAP)
        _uiState.update { it.copy(setupDifficulty = difficulty) }
        viewModelScope.launch {
            val s = _uiState.value.settings
            preferences.setMatchDefaults(s.preferredMode, difficulty, s.preferredHumanSide)
        }
    }

    // ---- Gameplay Interactions ----

    fun onCellTapped(index: Int) {
        val s = _uiState.value
        if (s.screen != AppScreen.GAME || s.isPaused || s.showSettings || s.showHowToPlay) return
        if (!s.isHumanTurn || s.isAiThinking || s.board.isGameOver) return
        if (index !in 0 until 25) return

        val board = s.board
        val tappedPiece = board.pieceAt(index)

        // Phase 1 Goat placement: tap any empty intersection
        if (board.turn == TurnSide.GOAT && board.isPlacementPhase) {
            if (tappedPiece == Piece.EMPTY) {
                executeMove(Move(from = -1, to = index, captured = -1, side = TurnSide.GOAT))
            }
            return
        }

        // Check if tapping a valid destination for the currently selected piece
        val destMove = s.legalTargets[index]
        if (destMove != null) {
            executeMove(destMove)
            return
        }

        // Select own piece (Tiger or Movement-phase Goat)
        val isSelectable = (board.turn == TurnSide.TIGER && tappedPiece == Piece.TIGER) ||
            (board.turn == TurnSide.GOAT && !board.isPlacementPhase && tappedPiece == Piece.GOAT)

        if (isSelectable) {
            if (s.selectedIndex == index) {
                // Deselect
                _uiState.update { it.copy(selectedIndex = null, legalTargets = emptyMap()) }
                soundManager.play(SoundEffectsManager.Effect.TAP)
            } else {
                val moves = BaghChalRules.legalMovesFrom(board, index)
                val targetMap = moves.associateBy { it.to }
                soundManager.play(SoundEffectsManager.Effect.TAP)
                _uiState.update {
                    it.copy(
                        selectedIndex = index,
                        legalTargets = targetMap,
                    )
                }
            }
        } else {
            // Clear selection if tapping elsewhere
            if (s.selectedIndex != null) {
                _uiState.update { it.copy(selectedIndex = null, legalTargets = emptyMap()) }
            }
        }
    }

    fun undoMove() {
        val s = _uiState.value
        if (!s.canUndo) return

        aiJob?.cancel()
        val stack = s.undoStack.toMutableList()
        if (stack.isEmpty()) return

        // In PvAI, roll back both the AI's response and the player's last move if possible
        val restored: BoardState = if (s.gameMode == GameMode.PLAYER_VS_AI && stack.size >= 2 && s.board.turn == s.humanSide) {
            stack.removeAt(stack.lastIndex)
            stack.removeAt(stack.lastIndex)
        } else {
            var popped = stack.removeAt(stack.lastIndex)
            while (s.gameMode == GameMode.PLAYER_VS_AI && popped.turn != s.humanSide && stack.isNotEmpty()) {
                popped = stack.removeAt(stack.lastIndex)
            }
            popped
        }

        soundManager.play(SoundEffectsManager.Effect.UNDO)
        val trapped = BaghChalRules.getTrappedTigerIndices(restored)
        val threatened = BaghChalRules.getThreatenedGoatIndices(restored)
        _uiState.update {
            it.copy(
                board = restored,
                undoStack = stack,
                selectedIndex = null,
                legalTargets = emptyMap(),
                trappedTigers = trapped,
                threatenedGoats = threatened,
                hintMove = null,
                isAiThinking = false,
                activeMoveAnim = null,
                captureBurstIndex = null,
                bannerEvent = null,
                recordedMatchOutcome = false,
            )
        }
        maybeScheduleAiTurn()
    }

    fun requestHint() {
        val s = _uiState.value
        if (!s.canHint) return
        soundManager.play(SoundEffectsManager.Effect.HINT)

        val snapshot = s.board
        viewModelScope.launch {
            val move = withContext(Dispatchers.Default) {
                BaghChalAi.suggestHint(snapshot)
            }
            if (move != null && _uiState.value.board.moveCount == snapshot.moveCount) {
                val legalMap = if (!move.isPlacement) {
                    BaghChalRules.legalMovesFrom(snapshot, move.from).associateBy { it.to }
                } else {
                    emptyMap()
                }
                _uiState.update {
                    it.copy(
                        hintMove = move,
                        selectedIndex = if (!move.isPlacement) move.from else null,
                        legalTargets = legalMap,
                    )
                }
            }
        }
    }

    private fun executeMove(move: Move) {
        val currentState = _uiState.value
        val prevBoard = currentState.board
        val prevTrapped = currentState.trappedTigers
        val movingPiece = if (move.side == TurnSide.TIGER) Piece.TIGER else Piece.GOAT
        val nextBoard = BaghChalRules.applyMove(prevBoard, move)
        val nextTrapped = BaghChalRules.getTrappedTigerIndices(nextBoard)
        val nextThreatened = BaghChalRules.getThreatenedGoatIndices(nextBoard)
        val newlyTrapped = (nextTrapped - prevTrapped).isNotEmpty()
        val animId = ++animCounter

        // Play crisp contextual audio
        when {
            nextBoard.winResult == WinResult.TIGERS_WIN_CAPTURES || nextBoard.winResult == WinResult.TIGERS_WIN_STALEMATE -> {
                soundManager.play(SoundEffectsManager.Effect.VICTORY_TIGER)
            }
            nextBoard.winResult == WinResult.GOATS_WIN_TRAPPED -> {
                soundManager.play(SoundEffectsManager.Effect.VICTORY_GOAT)
            }
            nextBoard.winResult == WinResult.DRAW_REPETITION -> {
                soundManager.play(SoundEffectsManager.Effect.DRAW)
            }
            move.isCapture -> {
                soundManager.play(SoundEffectsManager.Effect.CAPTURE_GOAT)
            }
            newlyTrapped -> {
                soundManager.play(SoundEffectsManager.Effect.TIGER_TRAPPED)
            }
            move.isPlacement -> {
                soundManager.play(SoundEffectsManager.Effect.PLACE_GOAT)
            }
            else -> {
                soundManager.play(SoundEffectsManager.Effect.MOVE_PIECE)
            }
        }

        val banner = when {
            nextBoard.isGameOver -> null
            move.isCapture -> BannerEvent.GOAT_CAPTURED
            newlyTrapped -> BannerEvent.TIGER_TRAPPED
            else -> null
        }

        _uiState.update {
            it.copy(
                board = nextBoard,
                undoStack = it.undoStack + prevBoard,
                selectedIndex = null,
                legalTargets = emptyMap(),
                trappedTigers = nextTrapped,
                threatenedGoats = nextThreatened,
                hintMove = null,
                isAiThinking = false,
                activeMoveAnim = ActiveMoveAnimation(animId, move, movingPiece),
                captureBurstIndex = if (move.isCapture) move.captured else null,
                captureBurstId = if (move.isCapture) animId else it.captureBurstId,
                bannerEvent = banner,
                bannerId = if (banner != null) animId else it.bannerId,
            )
        }

        if (banner != null) {
            bannerJob?.cancel()
            bannerJob = viewModelScope.launch {
                delay(1600L)
                _uiState.update { cur ->
                    if (cur.bannerId == animId) cur.copy(bannerEvent = null) else cur
                }
            }
        }

        if (nextBoard.isGameOver && !currentState.recordedMatchOutcome) {
            _uiState.update { it.copy(recordedMatchOutcome = true) }
            val tigerWon = nextBoard.winResult == WinResult.TIGERS_WIN_CAPTURES ||
                nextBoard.winResult == WinResult.TIGERS_WIN_STALEMATE
            val goatWon = nextBoard.winResult == WinResult.GOATS_WIN_TRAPPED
            val isDraw = nextBoard.winResult == WinResult.DRAW_REPETITION
            viewModelScope.launch {
                preferences.recordMatchResult(
                    tigerWon = tigerWon,
                    goatWon = goatWon,
                    isDraw = isDraw,
                    captures = nextBoard.goatsCaptured,
                )
            }
        } else {
            maybeScheduleAiTurn()
        }
    }

    private fun maybeScheduleAiTurn() {
        val s = _uiState.value
        if (s.screen != AppScreen.GAME || s.isPaused || s.board.isGameOver) return
        if (s.gameMode != GameMode.PLAYER_VS_AI) return
        if (s.board.turn == s.humanSide) return

        aiJob?.cancel()
        val snapshot = s.board
        val diff = s.difficulty

        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiThinking = true) }
            val startedAt = System.currentTimeMillis()
            val chosen = withContext(Dispatchers.Default) {
                BaghChalAi.chooseMove(snapshot, diff)
            }
            val elapsed = System.currentTimeMillis() - startedAt
            val minThinkMs = when (diff) {
                Difficulty.EASY -> 460L
                Difficulty.MEDIUM -> 420L
                Difficulty.HARD -> 320L
            }
            if (elapsed < minThinkMs) delay(minThinkMs - elapsed)

            val latest = _uiState.value
            if (chosen != null && !latest.isPaused && latest.screen == AppScreen.GAME &&
                latest.board.moveCount == snapshot.moveCount && !latest.board.isGameOver
            ) {
                executeMove(chosen)
            } else {
                _uiState.update { it.copy(isAiThinking = false) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        aiJob?.cancel()
        timerJob?.cancel()
        bannerJob?.cancel()
        soundManager.release()
    }
}
