package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.game.BOARD_SIZE
import com.example.game.CellInfo
import com.example.game.GameSettings
import com.example.game.Piece
import com.example.game.PowerUpCounts
import com.example.ui.theme.BackgroundScene
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class SavedBoardData(
    val board: List<List<CellInfo?>>,
    val tray: List<Piece?>,
    val score: Int,
    val combo: Int,
    val miss: Int,
    val isDaily: Boolean,
    val isRevived: Boolean,
    val pid: Int,
    val lastFact: Int
)

class GameStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("country_blast_prefs", Context.MODE_PRIVATE)

    fun todayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 10000 +
            (cal.get(Calendar.MONTH) + 1) * 100 +
            cal.get(Calendar.DAY_OF_MONTH)
    }

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis / 86_400_000L
    }

    fun loadSettings(): GameSettings {
        val deviceLang = Locale.getDefault().language.lowercase()
        val defaultLang = if (deviceLang in listOf("en", "hi", "es", "fr")) deviceLang else "en"
        val lang = prefs.getString("cb_lang", defaultLang) ?: defaultLang
        val themeId = prefs.getString("cb_theme", "auto") ?: "auto"
        val sceneId = prefs.getString("cb_scene", "space") ?: "space"
        return GameSettings(
            soundEnabled = prefs.getBoolean("cb_snd", true),
            voiceEnabled = prefs.getBoolean("cb_voice", true),
            vibrationEnabled = prefs.getBoolean("cb_vib", true),
            musicEnabled = prefs.getBoolean("cb_music", true),
            animationsEnabled = prefs.getBoolean("cb_anim", true),
            themeMode = ThemeMode.entries.find { it.id == themeId } ?: ThemeMode.AUTO,
            scene = BackgroundScene.entries.find { it.id == sceneId } ?: BackgroundScene.SPACE,
            lang = if (lang in listOf("en", "hi", "es", "fr")) lang else "en"
        )
    }

    fun saveSettings(s: GameSettings) {
        prefs.edit()
            .putBoolean("cb_snd", s.soundEnabled)
            .putBoolean("cb_voice", s.voiceEnabled)
            .putBoolean("cb_vib", s.vibrationEnabled)
            .putBoolean("cb_music", s.musicEnabled)
            .putBoolean("cb_anim", s.animationsEnabled)
            .putString("cb_theme", s.themeMode.id)
            .putString("cb_scene", s.scene.id)
            .putString("cb_lang", s.lang)
            .apply()
    }

    fun getBest(isDaily: Boolean): Int {
        val key = if (isDaily) "cb_d_${todayKey()}" else "cb_best"
        return prefs.getInt(key, 0)
    }

    fun setBest(isDaily: Boolean, score: Int) {
        val key = if (isDaily) "cb_d_${todayKey()}" else "cb_best"
        prefs.edit().putInt(key, score).apply()
    }

    fun getDailyQuizResult(): Int? {
        val key = "cb_q_${todayKey()}"
        return if (prefs.contains(key)) prefs.getInt(key, 0) else null
    }

    fun setDailyQuizResult(score: Int) {
        prefs.edit().putInt("cb_q_${todayKey()}", score).apply()
    }

    fun loadPowerUps(): PowerUpCounts {
        return PowerUpCounts(
            bomb = prefs.getInt("cb_pw_bomb", 1),
            swap = prefs.getInt("cb_pw_swap", 1),
            undo = prefs.getInt("cb_pw_undo", 1)
        )
    }

    fun savePowerUps(p: PowerUpCounts) {
        prefs.edit()
            .putInt("cb_pw_bomb", p.bomb)
            .putInt("cb_pw_swap", p.swap)
            .putInt("cb_pw_undo", p.undo)
            .apply()
    }

    fun loadPassport(): Set<Int> {
        val raw = prefs.getString("cb_pass", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            val maxIdx = CountryCatalog.countries.size
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.getInt(i)
                    if (v in 0 until maxIdx) add(v)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun savePassport(set: Set<Int>) {
        val arr = JSONArray()
        set.forEach { arr.put(it) }
        prefs.edit().putString("cb_pass", arr.toString()).apply()
    }

    fun getPassportClaimedCount(): Int = prefs.getInt("cb_pass_rw", 0)
    fun setPassportClaimedCount(n: Int) = prefs.edit().putInt("cb_pass_rw", n).apply()

    fun loadAchievements(): Set<String> {
        val raw = prefs.getString("cb_ach", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun saveAchievements(set: Set<String>) {
        val arr = JSONArray()
        set.forEach { arr.put(it) }
        prefs.edit().putString("cb_ach", arr.toString()).apply()
    }

    fun getTotalGames(): Int = prefs.getInt("cb_stat_games", 0)
    fun getTotalLines(): Int = prefs.getInt("cb_stat_lines", 0)
    fun saveStats(games: Int, lines: Int) {
        prefs.edit()
            .putInt("cb_stat_games", games)
            .putInt("cb_stat_lines", lines)
            .apply()
    }

    fun getStreak(): Pair<Int, Long> =
        prefs.getInt("cb_stk_n", 0) to prefs.getLong("cb_stk_last", 0L)

    fun saveStreak(n: Int, lastDay: Long) {
        prefs.edit()
            .putInt("cb_stk_n", n)
            .putLong("cb_stk_last", lastDay)
            .apply()
    }

    fun getLastShareDay(): Int = prefs.getInt("cb_share_d", 0)
    fun setLastShareDay(dayKey: Int) = prefs.edit().putInt("cb_share_d", dayKey).apply()

    fun getConsent(): String? = prefs.getString("cb_consent", null)
    fun setConsent(value: String) = prefs.edit().putString("cb_consent", value).apply()

    fun isHintSeen(): Boolean = prefs.getBoolean("cb_hint", false)
    fun setHintSeen() = prefs.edit().putBoolean("cb_hint", true).apply()

    fun clearSavedGame() {
        prefs.edit().remove("cb_save").apply()
    }

    fun saveGame(data: SavedBoardData) {
        val root = JSONObject()
        val boardArr = JSONArray()
        data.board.forEach { row ->
            val rArr = JSONArray()
            row.forEach { cell ->
                if (cell == null) {
                    rArr.put(JSONObject.NULL)
                } else {
                    rArr.put(
                        JSONObject().apply {
                            put("k", cell.countryIndex)
                            put("c0", cell.colOffset)
                            put("r0", cell.rowOffset)
                            put("bc", cell.blockCols)
                            put("br", cell.blockRows)
                            put("pid", cell.pieceId)
                        }
                    )
                }
            }
            boardArr.put(rArr)
        }
        val trayArr = JSONArray()
        data.tray.forEach { p ->
            if (p == null) {
                trayArr.put(JSONObject.NULL)
            } else {
                val cellsArr = JSONArray()
                p.cells.forEach { (r, c) ->
                    cellsArr.put(JSONArray().put(r).put(c))
                }
                trayArr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("k", p.countryIndex)
                        put("bc", p.cols)
                        put("br", p.rows)
                        put("cells", cellsArr)
                    }
                )
            }
        }
        root.put("board", boardArr)
        root.put("tray", trayArr)
        root.put("score", data.score)
        root.put("combo", data.combo)
        root.put("miss", data.miss)
        root.put("daily", data.isDaily)
        root.put("revived", data.isRevived)
        root.put("pid", data.pid)
        root.put("lf", data.lastFact)
        prefs.edit().putString("cb_save", root.toString()).apply()
    }

    fun loadSavedGame(): SavedBoardData? {
        val raw = prefs.getString("cb_save", null) ?: return null
        return try {
            val root = JSONObject(raw)
            val bArr = root.getJSONArray("board")
            if (bArr.length() != BOARD_SIZE) return null
            val maxIdx = CountryCatalog.countries.size
            val board = List(BOARD_SIZE) { r ->
                val rArr = bArr.getJSONArray(r)
                List(BOARD_SIZE) { c ->
                    if (rArr.isNull(c)) null
                    else {
                        val obj = rArr.getJSONObject(c)
                        val k = obj.getInt("k")
                        CellInfo(
                            countryIndex = if (k in 0 until maxIdx) k else 0,
                            colOffset = obj.getInt("c0"),
                            rowOffset = obj.getInt("r0"),
                            blockCols = obj.getInt("bc"),
                            blockRows = obj.getInt("br"),
                            pieceId = obj.getInt("pid")
                        )
                    }
                }
            }
            val tArr = root.getJSONArray("tray")
            val tray = List(3) { i ->
                if (i >= tArr.length() || tArr.isNull(i)) null
                else {
                    val obj = tArr.getJSONObject(i)
                    val cArr = obj.getJSONArray("cells")
                    val cells = List(cArr.length()) { j ->
                        val pair = cArr.getJSONArray(j)
                        pair.getInt(0) to pair.getInt(1)
                    }
                    val k = obj.getInt("k")
                    Piece(
                        id = obj.getInt("id"),
                        countryIndex = if (k in 0 until maxIdx) k else 0,
                        cells = cells,
                        cols = obj.getInt("bc"),
                        rows = obj.getInt("br")
                    )
                }
            }
            val rawLastFact = root.optInt("lf", -1)
            SavedBoardData(
                board = board,
                tray = tray,
                score = root.optInt("score", 0),
                combo = root.optInt("combo", 0),
                miss = root.optInt("miss", 0),
                isDaily = root.optBoolean("daily", false),
                isRevived = root.optBoolean("revived", false),
                pid = root.optInt("pid", 0),
                lastFact = if (rawLastFact in 0 until maxIdx) rawLastFact else -1
            )
        } catch (_: Exception) {
            null
        }
    }
}
