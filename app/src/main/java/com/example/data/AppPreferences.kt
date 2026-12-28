package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.TurnSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.baghChalDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bagh_chal_preferences",
)

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    NEPALI("ne");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class VisualTheme(val id: String) {
    HERITAGE_NIGHT("heritage_night"),
    ROYAL_PARCHMENT("royal_parchment");

    companion object {
        fun fromId(id: String?): VisualTheme =
            entries.firstOrNull { it.id == id } ?: HERITAGE_NIGHT
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val visualTheme: VisualTheme = VisualTheme.HERITAGE_NIGHT,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showMoveGuides: Boolean = true,
    val showThreatWarnings: Boolean = true,
    val preferredMode: GameMode = GameMode.PLAYER_VS_AI,
    val preferredDifficulty: Difficulty = Difficulty.MEDIUM,
    val preferredHumanSide: TurnSide = TurnSide.GOAT,
    val gamesPlayed: Int = 0,
    val tigerWins: Int = 0,
    val goatWins: Int = 0,
    val draws: Int = 0,
    val totalCaptures: Int = 0,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("visual_theme")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val MOVE_GUIDES = booleanPreferencesKey("show_move_guides")
        val THREAT_WARNINGS = booleanPreferencesKey("show_threat_warnings")
        val PREFERRED_MODE = stringPreferencesKey("preferred_mode")
        val PREFERRED_DIFFICULTY = stringPreferencesKey("preferred_difficulty")
        val PREFERRED_SIDE = stringPreferencesKey("preferred_side")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val TIGER_WINS = intPreferencesKey("tiger_wins")
        val GOAT_WINS = intPreferencesKey("goat_wins")
        val DRAWS = intPreferencesKey("draws")
        val TOTAL_CAPTURES = intPreferencesKey("total_captures")
    }

    val settingsFlow: Flow<UserSettings> = context.baghChalDataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            visualTheme = VisualTheme.fromId(prefs[Keys.THEME]),
            soundEnabled = prefs[Keys.SOUND] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            showMoveGuides = prefs[Keys.MOVE_GUIDES] ?: true,
            showThreatWarnings = prefs[Keys.THREAT_WARNINGS] ?: true,
            preferredMode = prefs[Keys.PREFERRED_MODE]
                ?.let { runCatching { GameMode.valueOf(it) }.getOrNull() }
                ?: GameMode.PLAYER_VS_AI,
            preferredDifficulty = prefs[Keys.PREFERRED_DIFFICULTY]
                ?.let { runCatching { Difficulty.valueOf(it) }.getOrNull() }
                ?: Difficulty.MEDIUM,
            preferredHumanSide = prefs[Keys.PREFERRED_SIDE]
                ?.let { runCatching { TurnSide.valueOf(it) }.getOrNull() }
                ?: TurnSide.GOAT,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            tigerWins = prefs[Keys.TIGER_WINS] ?: 0,
            goatWins = prefs[Keys.GOAT_WINS] ?: 0,
            draws = prefs[Keys.DRAWS] ?: 0,
            totalCaptures = prefs[Keys.TOTAL_CAPTURES] ?: 0,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.baghChalDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setVisualTheme(theme: VisualTheme) {
        context.baghChalDataStore.edit { it[Keys.THEME] = theme.id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.baghChalDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.baghChalDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setShowMoveGuides(enabled: Boolean) {
        context.baghChalDataStore.edit { it[Keys.MOVE_GUIDES] = enabled }
    }

    suspend fun setShowThreatWarnings(enabled: Boolean) {
        context.baghChalDataStore.edit { it[Keys.THREAT_WARNINGS] = enabled }
    }

    suspend fun setMatchDefaults(mode: GameMode, difficulty: Difficulty, humanSide: TurnSide) {
        context.baghChalDataStore.edit {
            it[Keys.PREFERRED_MODE] = mode.name
            it[Keys.PREFERRED_DIFFICULTY] = difficulty.name
            it[Keys.PREFERRED_SIDE] = humanSide.name
        }
    }

    suspend fun recordMatchResult(tigerWon: Boolean, goatWon: Boolean, isDraw: Boolean, captures: Int) {
        context.baghChalDataStore.edit { prefs ->
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            if (tigerWon) prefs[Keys.TIGER_WINS] = (prefs[Keys.TIGER_WINS] ?: 0) + 1
            if (goatWon) prefs[Keys.GOAT_WINS] = (prefs[Keys.GOAT_WINS] ?: 0) + 1
            if (isDraw) prefs[Keys.DRAWS] = (prefs[Keys.DRAWS] ?: 0) + 1
            prefs[Keys.TOTAL_CAPTURES] = (prefs[Keys.TOTAL_CAPTURES] ?: 0) + captures
        }
    }

    suspend fun resetStats() {
        context.baghChalDataStore.edit { prefs ->
            prefs[Keys.GAMES_PLAYED] = 0
            prefs[Keys.TIGER_WINS] = 0
            prefs[Keys.GOAT_WINS] = 0
            prefs[Keys.DRAWS] = 0
            prefs[Keys.TOTAL_CAPTURES] = 0
        }
    }
}
