package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BackgroundScene
import com.example.ui.theme.ThemeMode

const val BOARD_SIZE = 8

data class CellInfo(
    val countryIndex: Int,
    val colOffset: Int,
    val rowOffset: Int,
    val blockCols: Int,
    val blockRows: Int,
    val pieceId: Int
)

data class Piece(
    val id: Int,
    val countryIndex: Int,
    val cells: List<Pair<Int, Int>>,
    val cols: Int,
    val rows: Int
)

enum class PowerUpType(val key: String) {
    BOMB("bomb"),
    SWAP("swap"),
    UNDO("undo")
}

data class PowerUpCounts(
    val bomb: Int = 1,
    val swap: Int = 1,
    val undo: Int = 1
) {
    fun get(type: PowerUpType): Int = when (type) {
        PowerUpType.BOMB -> bomb
        PowerUpType.SWAP -> swap
        PowerUpType.UNDO -> undo
    }

    fun add(type: PowerUpType, delta: Int): PowerUpCounts = when (type) {
        PowerUpType.BOMB -> copy(bomb = (bomb + delta).coerceAtLeast(0))
        PowerUpType.SWAP -> copy(swap = (swap + delta).coerceAtLeast(0))
        PowerUpType.UNDO -> copy(undo = (undo + delta).coerceAtLeast(0))
    }
}

data class GameSnapshot(
    val board: List<List<CellInfo?>>,
    val tray: List<Piece?>,
    val score: Int,
    val combo: Int,
    val miss: Int
)

data class ClearCellAnim(
    val row: Int,
    val col: Int,
    val cell: CellInfo,
    val delaySec: Float,
    val id: Long
)

data class ParticleSeed(
    val row: Int,
    val col: Int,
    val color: Color,
    val delaySec: Float,
    val angle: Float,
    val speed: Float,
    val size: Float,
    val id: Long
)

data class FlashAnim(
    val row: Int,
    val col: Int,
    val id: Long
)

data class ToastMessage(
    val title: String,
    val subtitle: String = "",
    val id: Long = System.nanoTime()
)

enum class QuizType { FLAG, CAPITAL, COUNTRY, CONTINENT, CURRENCY }

data class QuizQuestion(
    val type: QuizType,
    val countryIndex: Int,
    val answerIndex: Int,
    val answerString: String = "",
    val optionsInt: List<Int> = emptyList(),
    val optionsString: List<String> = emptyList()
)

data class QuizState(
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val alreadyPlayed: Boolean = false,
    val completed: Boolean = false,
    val selectedOptionIdx: Int? = null,
    val feedback: String = "",
    val rewardLabels: List<String> = emptyList()
)

data class AchievementDef(
    val id: String,
    val type: String,
    val target: Int = 0
)

val ACHIEVEMENTS = listOf(
    AchievementDef("sc1", "score", 500),
    AchievementDef("sc2", "score", 2000),
    AchievementDef("sc3", "score", 5000),
    AchievementDef("cb1", "combo", 3),
    AchievementDef("cb2", "combo", 6),
    AchievementDef("ln1", "lines", 50),
    AchievementDef("ln2", "lines", 250),
    AchievementDef("pa1", "pass", 10),
    AchievementDef("pa2", "pass", 50),
    AchievementDef("pa3", "pass", 193),
    AchievementDef("st1", "streak", 3),
    AchievementDef("st2", "streak", 7),
    AchievementDef("pf", "perfect"),
    AchievementDef("qz", "quiz"),
    AchievementDef("gm", "games", 10),
    AchievementDef("sh", "share")
)

enum class AppScreen { SPLASH, HOME, GAME }

enum class ActiveModal {
    NONE,
    PAUSE,
    SETTINGS,
    HOW_TO_PLAY,
    PASSPORT,
    GAME_OVER,
    ACHIEVEMENTS,
    SHARE,
    CONSENT,
    PRIVACY,
    QUIZ,
    AD
}

data class AdPrompt(
    val tag: String,
    val title: String,
    val note: String,
    val seconds: Int,
    val isRewarded: Boolean,
    val onResult: (Boolean) -> Unit
)

data class GameSettings(
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val scene: BackgroundScene = BackgroundScene.SPACE,
    val lang: String = "en"
)

data class GameUiState(
    val screen: AppScreen = AppScreen.SPLASH,
    val modal: ActiveModal = ActiveModal.NONE,
    val privacyReturnModal: ActiveModal = ActiveModal.SETTINGS,
    val settingsReturnModal: ActiveModal = ActiveModal.NONE,
    val settings: GameSettings = GameSettings(),
    val board: List<List<CellInfo?>> = List(BOARD_SIZE) { List(BOARD_SIZE) { null } },
    val tray: List<Piece?> = listOf(null, null, null),
    val score: Int = 0,
    val bestScore: Int = 0,
    val dailyBestScore: Int = 0,
    val combo: Int = 0,
    val comboGraceLeft: Int = 0,
    val level: Int = 1,
    val isDailyMode: Boolean = false,
    val isGameOver: Boolean = false,
    val isRevived: Boolean = false,
    val canResume: Boolean = false,
    val canUndo: Boolean = false,
    val bombMode: Boolean = false,
    val powerUps: PowerUpCounts = PowerUpCounts(),
    val lastFactCountry: Int = -1,
    val lastFactFresh: Boolean = false,
    val unlockedPassport: Set<Int> = emptySet(),
    val unlockedAchievements: Set<String> = emptySet(),
    val totalGames: Int = 0,
    val totalLines: Int = 0,
    val streakDays: Int = 0,
    val dailyQuizResult: Int? = null,
    val quizState: QuizState? = null,
    val toast: ToastMessage? = null,
    val startBannerId: Long = 0L,
    val boardShakeId: Long = 0L,
    val showDragHint: Boolean = false,
    val trayAnimKey: Long = 0L,
    val clearAnims: List<ClearCellAnim> = emptyList(),
    val particles: List<ParticleSeed> = emptyList(),
    val flashes: List<FlashAnim> = emptyList(),
    val adPrompt: AdPrompt? = null,
    val isNewBestOnGameOver: Boolean = false,
    val consentGiven: String? = null
)

class Mulberry32(seed: Int) {
    private var a: Int = seed
    fun nextFloat(): Float {
        a = a + 0x6D2B79F5
        var t = a
        t = imul(t xor (t ushr 15), 1 or t)
        t = t xor (t + imul(t xor (t ushr 7), 61 or t))
        val res = (t xor (t ushr 14)).toLong() and 0xFFFFFFFFL
        return res.toFloat() / 4294967296f
    }

    fun nextInt(bound: Int): Int = (nextFloat() * bound).toInt().coerceIn(0, bound - 1)

    private fun imul(x: Int, y: Int): Int = (x.toLong() * y.toLong()).toInt()
}
