package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.AppStrings
import com.example.data.CountryCatalog
import com.example.data.CountryTranslations
import com.example.data.GameStorage
import com.example.data.SavedBoardData
import com.example.ui.theme.BackgroundScene
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = GameStorage(application)
    val sound = SoundEngine(application)

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val shapes: List<List<String>> = listOf(
        listOf("#"), listOf("#"),
        listOf("##"), listOf("#", "#"),
        listOf("###"), listOf("#", "#", "#"),
        listOf("####"), listOf("#", "#", "#", "#"),
        listOf("#####"), listOf("#", "#", "#", "#", "#"),
        listOf("##", "##"), listOf("##", "##"),
        listOf("###", "###", "###"), listOf("###", "###"), listOf("##", "##", "##"),
        listOf("##", "#."), listOf("##", ".#"), listOf("#.", "##"), listOf(".#", "##"),
        listOf("#..", "#..", "###"), listOf("..#", "..#", "###"),
        listOf("###", "#..", "#.."), listOf("###", "..#", "..#"),
        listOf("###", ".#."), listOf(".#.", "###"),
        listOf("#.", "##", "#."), listOf(".#", "##", ".#"),
        listOf("##.", ".##"), listOf(".##", "##."),
        listOf("#.", "##", ".#"), listOf(".#", "##", "#.")
    )

    private val passportMilestones = listOf(5, 15, 30, 51, 81, 120, 160, 194)

    private var pieceIdCounter = 0
    private var missCount = 0
    private var prevBestBeforeGame = 0
    private var undoSnapshot: GameSnapshot? = null
    private var dailyPrng: Mulberry32? = null
    private var sessionGamesCount = 0
    private var lastInterstitialMs = 0L
    private var animIdCounter = 1L

    init {
        val settings = storage.loadSettings()
        syncAudioSettings(settings)
        val saved = storage.loadSavedGame()
        val powerUps = storage.loadPowerUps()
        val passport = storage.loadPassport()
        val ach = storage.loadAchievements()
        val games = storage.getTotalGames()
        val lines = storage.getTotalLines()
        val streak = viewStreak()
        val quizRes = storage.getDailyQuizResult()
        val consent = storage.getConsent()

        if (saved != null) {
            pieceIdCounter = maxOf(pieceIdCounter, saved.pid)
            missCount = saved.miss
            if (saved.isDaily) dailyPrng = Mulberry32(storage.todayKey() + saved.score)
            prevBestBeforeGame = storage.getBest(saved.isDaily)
        }

        _state.update {
            it.copy(
                settings = settings,
                board = saved?.board ?: List(BOARD_SIZE) { List(BOARD_SIZE) { null } },
                tray = saved?.tray ?: listOf(null, null, null),
                score = saved?.score ?: 0,
                combo = saved?.combo ?: 0,
                level = 1 + ((saved?.score ?: 0) / 1500),
                isDailyMode = saved?.isDaily ?: false,
                isRevived = saved?.isRevived ?: false,
                canResume = saved != null,
                lastFactCountry = saved?.lastFact ?: -1,
                bestScore = storage.getBest(false),
                dailyBestScore = storage.getBest(true),
                powerUps = powerUps,
                unlockedPassport = passport,
                unlockedAchievements = ach,
                totalGames = games,
                totalLines = lines,
                streakDays = streak,
                dailyQuizResult = quizRes,
                consentGiven = consent ?: "limited"
            )
        }
    }

    private fun nextRandFloat(): Float = dailyPrng?.nextFloat() ?: Random.nextFloat()
    private fun nextRandInt(bound: Int): Int =
        if (bound <= 1) 0 else (nextRandFloat() * bound).toInt().coerceIn(0, bound - 1)

    private fun syncAudioSettings(s: GameSettings) {
        sound.sfxEnabled = s.soundEnabled
        sound.voiceEnabled = s.voiceEnabled
        sound.vibEnabled = s.vibrationEnabled
        sound.musicEnabled = s.musicEnabled
    }

    fun t(key: String, vararg args: Any?): String =
        AppStrings.t(_state.value.settings.lang, key, *args)

    fun upper(text: String): String =
        AppStrings.upper(_state.value.settings.lang, text)

    fun countryName(index: Int): String =
        CountryTranslations.name(_state.value.settings.lang, index)

    fun countryCapital(index: Int): String =
        CountryTranslations.capital(_state.value.settings.lang, index)

    fun countryFact(index: Int): String =
        CountryTranslations.fact(_state.value.settings.lang, index)

    fun onSplashPlayTapped() {
        sound.click()
        sound.startMusic()
        _state.update { it.copy(screen = AppScreen.HOME, modal = ActiveModal.NONE) }
    }

    fun setConsent(choice: String) {
        sound.click()
        storage.setConsent(choice)
        _state.update { it.copy(consentGiven = choice) }
    }

    fun openModal(modal: ActiveModal) {
        sound.click()
        when (modal) {
            ActiveModal.PRIVACY -> _state.update {
                it.copy(
                    privacyReturnModal = if (it.modal == ActiveModal.PAUSE) ActiveModal.PAUSE else ActiveModal.SETTINGS,
                    modal = ActiveModal.PRIVACY
                )
            }
            ActiveModal.SETTINGS -> _state.update {
                it.copy(
                    settingsReturnModal = if (it.modal == ActiveModal.PAUSE) ActiveModal.PAUSE else ActiveModal.NONE,
                    modal = ActiveModal.SETTINGS
                )
            }
            else -> _state.update { it.copy(modal = modal) }
        }
    }

    fun closeModal() {
        sound.click()
        val st = _state.value
        when (st.modal) {
            ActiveModal.PRIVACY -> _state.update { it.copy(modal = st.privacyReturnModal) }
            ActiveModal.SETTINGS -> _state.update {
                it.copy(modal = st.settingsReturnModal, settingsReturnModal = ActiveModal.NONE)
            }
            else -> _state.update { it.copy(modal = ActiveModal.NONE) }
        }
    }

    fun goHome() {
        sound.click()
        _state.update {
            it.copy(
                screen = AppScreen.HOME,
                modal = ActiveModal.NONE,
                bombMode = false,
                showDragHint = false,
                dailyQuizResult = storage.getDailyQuizResult(),
                bestScore = storage.getBest(false),
                dailyBestScore = storage.getBest(true)
            )
        }
    }

    fun resumeSavedGame() {
        sound.click()
        sound.startMusic()
        _state.update {
            it.copy(
                screen = AppScreen.GAME,
                modal = ActiveModal.NONE,
                bombMode = false
            )
        }
    }

    fun startNewGame(daily: Boolean) {
        sound.click()
        sound.startMusic()
        prevBestBeforeGame = storage.getBest(daily)
        dailyPrng = if (daily) Mulberry32(storage.todayKey()) else null
        undoSnapshot = null
        missCount = 0

        val board = MutableList(BOARD_SIZE) { MutableList<CellInfo?>(BOARD_SIZE) { null } }
        if (daily) {
            var placed = 0
            while (placed < 12) {
                val r = nextRandInt(BOARD_SIZE)
                val c = nextRandInt(BOARD_SIZE)
                if (board[r][c] == null) {
                    board[r][c] = CellInfo(
                        countryIndex = nextRandInt(CountryCatalog.countries.size),
                        colOffset = 0,
                        rowOffset = 0,
                        blockCols = 1,
                        blockRows = 1,
                        pieceId = ++pieceIdCounter
                    )
                    placed++
                }
            }
        }

        val initialTray = generateTray(board, score = 0)
        val newGames = _state.value.totalGames + 1
        storage.saveStats(newGames, _state.value.totalLines)

        val streakInfo = touchStreak()
        var currentPowerUps = _state.value.powerUps
        if (streakInfo != null && streakInfo.second.isNotEmpty()) {
            streakInfo.second.forEach { pw -> currentPowerUps = currentPowerUps.add(pw, 1) }
            storage.savePowerUps(currentPowerUps)
        }

        val newId = System.nanoTime()
        _state.update {
            it.copy(
                screen = AppScreen.GAME,
                modal = ActiveModal.NONE,
                board = board.map { row -> row.toList() },
                tray = initialTray,
                score = 0,
                combo = 0,
                level = 1,
                isDailyMode = daily,
                isGameOver = false,
                isRevived = false,
                canResume = true,
                canUndo = false,
                bombMode = false,
                lastFactCountry = -1,
                lastFactFresh = false,
                totalGames = newGames,
                streakDays = streakInfo?.first ?: viewStreak(),
                powerUps = currentPowerUps,
                startBannerId = newId,
                trayAnimKey = newId,
                clearAnims = emptyList(),
                particles = emptyList(),
                flashes = emptyList(),
                isNewBestOnGameOver = false,
                showDragHint = !storage.isHintSeen()
            )
        }

        saveCurrentBoard()
        sound.startFanfare()
        sound.say(t("pStart"), _state.value.settings.lang, heavy = true)
        sound.refill()
        checkAchievements()

        if (streakInfo != null) {
            viewModelScope.launch {
                delay(2800L)
                val rwText = if (streakInfo.second.isNotEmpty()) {
                    t("rewardPass", streakInfo.second.joinToString(", ") { t(it.key) })
                } else ""
                showToast(upper(t("streakToast", streakInfo.first)), rwText)
                sound.power()
            }
        }
    }

    fun restartCurrentGame() {
        startNewGame(_state.value.isDailyMode)
    }

    fun playAgainFromGameOver() {
        sound.click()
        sessionGamesCount++
        val daily = _state.value.isDailyMode
        val now = System.currentTimeMillis()
        if (sessionGamesCount % 3 == 0 && now - lastInterstitialMs > 60_000L) {
            lastInterstitialMs = now
            showAd(
                AdPrompt(
                    tag = t("adTag"),
                    title = t("interTitle"),
                    note = t("interNote"),
                    seconds = 3,
                    isRewarded = false
                ) {
                    startNewGame(daily)
                }
            )
        } else {
            startNewGame(daily)
        }
    }

    fun dismissDragHint() {
        if (_state.value.showDragHint) {
            storage.setHintSeen()
            _state.update { it.copy(showDragHint = false) }
        }
    }

    fun canPlace(
        piece: Piece,
        row: Int,
        col: Int,
        board: List<List<CellInfo?>> = _state.value.board
    ): Boolean {
        for ((pr, pc) in piece.cells) {
            val y = row + pr
            val x = col + pc
            if (y < 0 || x < 0 || y >= BOARD_SIZE || x >= BOARD_SIZE || board[y][x] != null) {
                return false
            }
        }
        return true
    }

    fun canFitAnywhere(
        piece: Piece,
        board: List<List<CellInfo?>> = _state.value.board
    ): Boolean {
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (canPlace(piece, r, c, board)) return true
            }
        }
        return false
    }

    fun previewClearedCells(piece: Piece, row: Int, col: Int): Set<Int> {
        val board = _state.value.board
        if (!canPlace(piece, row, col, board)) return emptySet()
        fun occupied(y: Int, x: Int): Boolean =
            board[y][x] != null || piece.cells.any { (pr, pc) -> row + pr == y && col + pc == x }

        val full = mutableSetOf<Int>()
        for (y in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { x -> occupied(y, x) }) {
                for (x in 0 until BOARD_SIZE) full.add(y * BOARD_SIZE + x)
            }
        }
        for (x in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { y -> occupied(y, x) }) {
                for (y in 0 until BOARD_SIZE) full.add(y * BOARD_SIZE + x)
            }
        }
        return full
    }

    fun placePiece(trayIndex: Int, row: Int, col: Int) {
        val st = _state.value
        if (st.isGameOver) return
        val piece = st.tray.getOrNull(trayIndex) ?: return
        if (!canPlace(piece, row, col, st.board)) return

        dismissDragHint()

        undoSnapshot = GameSnapshot(
            board = st.board.map { it.toList() },
            tray = st.tray.toList(),
            score = st.score,
            combo = st.combo,
            miss = missCount
        )

        val newBoard = st.board.map { it.toMutableList() }
        val newFlashes = mutableListOf<FlashAnim>()
        piece.cells.forEach { (pr, pc) ->
            newBoard[row + pr][col + pc] = CellInfo(
                countryIndex = piece.countryIndex,
                colOffset = pc,
                rowOffset = pr,
                blockCols = piece.cols,
                blockRows = piece.rows,
                pieceId = piece.id
            )
            newFlashes.add(FlashAnim(row + pr, col + pc, animIdCounter++))
        }

        var newScore = st.score + piece.cells.size
        sound.place()
        sound.buzz(14)

        val fullRows = (0 until BOARD_SIZE).filter { y -> newBoard[y].all { it != null } }
        val fullCols = (0 until BOARD_SIZE).filter { x -> (0 until BOARD_SIZE).all { y -> newBoard[y][x] != null } }
        val linesCleared = fullRows.size + fullCols.size

        var newCombo = st.combo
        var newTotalLines = st.totalLines
        var newPassport = st.unlockedPassport
        var newPowerUps = st.powerUps
        var factCountry = st.lastFactCountry
        var factFresh = false
        var shakeId = st.boardShakeId

        val clearAnims = mutableListOf<ClearCellAnim>()
        val particles = mutableListOf<ParticleSeed>()

        if (linesCleared > 0) {
            val clearPositions = mutableSetOf<Pair<Int, Int>>()
            fullRows.forEach { y -> for (x in 0 until BOARD_SIZE) clearPositions.add(y to x) }
            fullCols.forEach { x -> for (y in 0 until BOARD_SIZE) clearPositions.add(y to x) }

            val originR = row + (piece.rows - 1) / 2f
            val originC = col + (piece.cols - 1) / 2f
            val clearedCountryIndices = mutableListOf<Int>()

            clearPositions.forEach { (y, x) ->
                val cell = newBoard[y][x]
                if (cell != null) {
                    clearedCountryIndices.add(cell.countryIndex)
                    val delaySec = hypot((y - originR).toDouble(), (x - originC).toDouble()).toFloat() * 0.045f
                    clearAnims.add(ClearCellAnim(y, x, cell, delaySec, animIdCounter++))
                    val mainCol = CountryCatalog.countries[cell.countryIndex].mainColor
                    repeat(4) {
                        particles.add(
                            ParticleSeed(
                                row = y,
                                col = x,
                                color = mainCol,
                                delaySec = delaySec + 0.10f,
                                angle = Random.nextFloat() * 6.283f,
                                speed = 70f + Random.nextFloat() * 190f,
                                size = 3f + Random.nextFloat() * 4f,
                                id = animIdCounter++
                            )
                        )
                    }
                    newBoard[y][x] = null
                }
            }

            val mult = 1f + 0.5f * newCombo
            val linePts = (linesCleared * linesCleared * 10f * mult).roundToInt()
            newScore += linePts
            newCombo++
            missCount = 0

            val isBoardEmpty = newBoard.all { rList -> rList.all { it == null } }
            val perfectBonus = if (isBoardEmpty) 200 else 0
            newScore += perfectBonus

            val word = t("p${min(linesCleared, 4)}")
            val toastTitle = if (isBoardEmpty) upper(t("perfectBlast")) else upper(word)
            val comboText = if (newCombo > 1) "  ${t("combo", newCombo)}" else ""
            showToast(toastTitle, "+${linePts + perfectBonus}$comboText")

            sound.clear(linesCleared, newCombo)
            sound.buzzPattern(longArrayOf(0, 20, 30, 50))
            if (linesCleared >= 2 || newCombo >= 3) shakeId = System.nanoTime()

            val spokenWord = when {
                isBoardEmpty -> t("pPerfect")
                newCombo > 2 -> t("pCombo")
                else -> word
            }
            sound.say(spokenWord, st.settings.lang, heavy = true)

            newTotalLines += linesCleared
            storage.saveStats(st.totalGames, newTotalLines)

            val freshCountries = clearedCountryIndices.distinct().filter { it !in newPassport }
            if (freshCountries.isNotEmpty()) {
                newPassport = newPassport + freshCountries
                storage.savePassport(newPassport)
                var claimed = storage.getPassportClaimedCount()
                val rewardedPws = mutableListOf<PowerUpType>()
                while (claimed < passportMilestones.size && newPassport.size >= passportMilestones[claimed]) {
                    val pw = PowerUpType.entries.random()
                    newPowerUps = newPowerUps.add(pw, 1)
                    rewardedPws.add(pw)
                    claimed++
                }
                if (rewardedPws.isNotEmpty()) {
                    storage.setPassportClaimedCount(claimed)
                    storage.savePowerUps(newPowerUps)
                    viewModelScope.launch {
                        delay(1100L)
                        showToast(
                            upper(t("passport")),
                            t("rewardPass", rewardedPws.joinToString(", ") { t(it.key) })
                        )
                        sound.power()
                    }
                }
                sound.stamp()
                factCountry = freshCountries.first()
                factFresh = true
            } else if (clearedCountryIndices.isNotEmpty()) {
                factCountry = clearedCountryIndices.random()
                factFresh = false
            }

            if (isBoardEmpty) {
                viewModelScope.launch {
                    delay(1400L)
                    awardAchievement("pf")
                }
            }
        } else {
            missCount++
            if (missCount >= 3) newCombo = 0
        }

        val newTray = st.tray.toMutableList()
        newTray[trayIndex] = null
        val refilled = newTray.all { it == null }
        val finalTray = if (refilled) {
            sound.refill()
            generateTray(newBoard, newScore)
        } else {
            newTray
        }

        val prevBest = storage.getBest(st.isDailyMode)
        if (newScore > prevBest) {
            storage.setBest(st.isDailyMode, newScore)
        }
        val newLevel = 1 + (newScore / 1500)
        if (newLevel > st.level) {
            viewModelScope.launch {
                delay(900L)
                if (!_state.value.isGameOver) {
                    showToast(upper(t("level", newLevel)))
                }
            }
        }
        if (prevBestBeforeGame > 0 && st.score <= prevBestBeforeGame && newScore > prevBestBeforeGame) {
            viewModelScope.launch {
                delay(if (linesCleared > 0) 1050L else 120L)
                if (!_state.value.isGameOver) {
                    showToast(upper(t("newBest")))
                    sound.bestFanfare()
                }
            }
        }

        val boardImmutable = newBoard.map { it.toList() }
        val rem = finalTray.filterNotNull()
        val gameOverNow = rem.isNotEmpty() && rem.none { canFitAnywhere(it, boardImmutable) }

        _state.update {
            it.copy(
                board = boardImmutable,
                tray = finalTray,
                score = newScore,
                bestScore = if (!st.isDailyMode) maxOf(it.bestScore, newScore) else it.bestScore,
                dailyBestScore = if (st.isDailyMode) maxOf(it.dailyBestScore, newScore) else it.dailyBestScore,
                combo = newCombo,
                level = newLevel,
                canUndo = undoSnapshot != null,
                lastFactCountry = factCountry,
                lastFactFresh = factFresh,
                unlockedPassport = newPassport,
                powerUps = newPowerUps,
                totalLines = newTotalLines,
                boardShakeId = shakeId,
                trayAnimKey = if (refilled) System.nanoTime() else it.trayAnimKey,
                clearAnims = clearAnims,
                particles = particles,
                flashes = newFlashes,
                isGameOver = gameOverNow,
                canResume = !gameOverNow
            )
        }

        saveCurrentBoard()
        checkAchievements()

        if (clearAnims.isNotEmpty() || particles.isNotEmpty() || newFlashes.isNotEmpty()) {
            viewModelScope.launch {
                delay(950L)
                _state.update { it.copy(clearAnims = emptyList(), particles = emptyList(), flashes = emptyList()) }
            }
        }

        if (gameOverNow) {
            triggerGameOverSequence()
        }
    }

    private fun triggerGameOverSequence() {
        sound.gameOver()
        sound.say(t("pOver"), _state.value.settings.lang, heavy = true)
        sound.buzzPattern(longArrayOf(0, 60, 40, 120))
        viewModelScope.launch {
            delay(900L)
            val st = _state.value
            val best = storage.getBest(st.isDailyMode)
            val isNb = st.score > 0 && st.score >= best && st.score > prevBestBeforeGame
            if (isNb) sound.bestFanfare()
            _state.update {
                it.copy(
                    modal = ActiveModal.GAME_OVER,
                    isNewBestOnGameOver = isNb
                )
            }
        }
    }

    fun onPowerUpClick(type: PowerUpType) {
        val st = _state.value
        if (st.isGameOver || st.modal != ActiveModal.NONE) return
        val count = st.powerUps.get(type)
        if (count <= 0) {
            showAd(
                AdPrompt(
                    tag = t("rewTag"),
                    title = t("rewTitle"),
                    note = t("rewPower", t(type.key)),
                    seconds = 5,
                    isRewarded = true
                ) { ok ->
                    if (ok) {
                        val updated = _state.value.powerUps.add(type, 1)
                        storage.savePowerUps(updated)
                        sound.power()
                        _state.update { it.copy(powerUps = updated) }
                    }
                }
            )
            return
        }

        when (type) {
            PowerUpType.BOMB -> {
                val nextMode = !st.bombMode
                if (nextMode) showToast(upper(t("tapSpot")), t("tapSpotSub"))
                sound.power()
                _state.update { it.copy(bombMode = nextMode) }
            }
            PowerUpType.SWAP -> {
                val updatedPw = st.powerUps.add(PowerUpType.SWAP, -1)
                storage.savePowerUps(updatedPw)
                val newTray = generateTray(st.board, st.score)
                val rem = newTray.filterNotNull()
                val gameOverNow = rem.isNotEmpty() && rem.none { canFitAnywhere(it, st.board) }
                sound.power()
                sound.refill()
                _state.update {
                    it.copy(
                        powerUps = updatedPw,
                        tray = newTray,
                        trayAnimKey = System.nanoTime(),
                        isGameOver = gameOverNow,
                        canResume = !gameOverNow
                    )
                }
                saveCurrentBoard()
                if (gameOverNow) triggerGameOverSequence()
            }
            PowerUpType.UNDO -> {
                val snap = undoSnapshot
                if (snap == null) {
                    sound.bad()
                    showToast(upper(t("nothingUndo")))
                    return
                }
                undoSnapshot = null
                missCount = snap.miss
                val updatedPw = st.powerUps.add(PowerUpType.UNDO, -1)
                storage.savePowerUps(updatedPw)
                sound.power()
                _state.update {
                    it.copy(
                        board = snap.board,
                        tray = snap.tray,
                        score = snap.score,
                        combo = snap.combo,
                        level = 1 + (snap.score / 1500),
                        powerUps = updatedPw,
                        canUndo = false,
                        isGameOver = false,
                        canResume = true
                    )
                }
                saveCurrentBoard()
            }
        }
    }

    fun onBoardCellTappedForBomb(row: Int, col: Int) {
        val st = _state.value
        if (!st.bombMode || st.isGameOver) return

        undoSnapshot = GameSnapshot(
            board = st.board.map { it.toList() },
            tray = st.tray.toList(),
            score = st.score,
            combo = st.combo,
            miss = missCount
        )

        val newBoard = st.board.map { it.toMutableList() }
        val clearAnims = mutableListOf<ClearCellAnim>()
        val particles = mutableListOf<ParticleSeed>()
        var clearedCount = 0

        for (y in (row - 1).coerceAtLeast(0)..(row + 1).coerceAtMost(BOARD_SIZE - 1)) {
            for (x in (col - 1).coerceAtLeast(0)..(col + 1).coerceAtMost(BOARD_SIZE - 1)) {
                val cell = newBoard[y][x]
                if (cell != null) {
                    clearedCount++
                    val delaySec = hypot((y - row).toDouble(), (x - col).toDouble()).toFloat() * 0.045f
                    clearAnims.add(ClearCellAnim(y, x, cell, delaySec, animIdCounter++))
                    val mainCol = CountryCatalog.countries[cell.countryIndex].mainColor
                    repeat(4) {
                        particles.add(
                            ParticleSeed(
                                row = y,
                                col = x,
                                color = mainCol,
                                delaySec = delaySec + 0.08f,
                                angle = Random.nextFloat() * 6.283f,
                                speed = 80f + Random.nextFloat() * 190f,
                                size = 3f + Random.nextFloat() * 4f,
                                id = animIdCounter++
                            )
                        )
                    }
                    newBoard[y][x] = null
                }
            }
        }

        val updatedPw = st.powerUps.add(PowerUpType.BOMB, -1)
        storage.savePowerUps(updatedPw)
        val newScore = st.score + clearedCount * 2
        val boardImmutable = newBoard.map { it.toList() }
        val rem = st.tray.filterNotNull()
        val gameOverNow = rem.isNotEmpty() && rem.none { canFitAnywhere(it, boardImmutable) }

        sound.bomb()
        sound.buzzPattern(longArrayOf(0, 40, 30, 80))

        _state.update {
            it.copy(
                board = boardImmutable,
                score = newScore,
                bestScore = if (!st.isDailyMode) maxOf(it.bestScore, newScore) else it.bestScore,
                dailyBestScore = if (st.isDailyMode) maxOf(it.dailyBestScore, newScore) else it.dailyBestScore,
                bombMode = false,
                powerUps = updatedPw,
                canUndo = true,
                boardShakeId = System.nanoTime(),
                clearAnims = clearAnims,
                particles = particles,
                isGameOver = gameOverNow,
                canResume = !gameOverNow
            )
        }
        saveCurrentBoard()
        if (clearAnims.isNotEmpty()) {
            viewModelScope.launch {
                delay(900L)
                _state.update { it.copy(clearAnims = emptyList(), particles = emptyList()) }
            }
        }
        if (gameOverNow) triggerGameOverSequence()
    }

    fun requestRevive() {
        sound.click()
        showAd(
            AdPrompt(
                tag = t("rewTag"),
                title = t("rewTitle"),
                note = t("rewContinue"),
                seconds = 5,
                isRewarded = true
            ) { ok ->
                if (!ok) return@AdPrompt
                val st = _state.value
                val newBoard = st.board.map { it.toMutableList() }
                val rows = (0 until BOARD_SIZE).shuffled().take(2)
                val cols = (0 until BOARD_SIZE).shuffled().take(2)
                val clearPos = mutableSetOf<Pair<Int, Int>>()
                rows.forEach { y -> for (x in 0 until BOARD_SIZE) clearPos.add(y to x) }
                cols.forEach { x -> for (y in 0 until BOARD_SIZE) clearPos.add(y to x) }

                val clearAnims = mutableListOf<ClearCellAnim>()
                val particles = mutableListOf<ParticleSeed>()
                clearPos.forEach { (y, x) ->
                    val cell = newBoard[y][x]
                    if (cell != null) {
                        val delaySec = hypot((y - 3.5).toDouble(), (x - 3.5).toDouble()).toFloat() * 0.045f
                        clearAnims.add(ClearCellAnim(y, x, cell, delaySec, animIdCounter++))
                        val mainCol = CountryCatalog.countries[cell.countryIndex].mainColor
                        repeat(3) {
                            particles.add(
                                ParticleSeed(
                                    row = y,
                                    col = x,
                                    color = mainCol,
                                    delaySec = delaySec + 0.08f,
                                    angle = Random.nextFloat() * 6.283f,
                                    speed = 80f + Random.nextFloat() * 190f,
                                    size = 3f + Random.nextFloat() * 4f,
                                    id = animIdCounter++
                                )
                            )
                        }
                        newBoard[y][x] = null
                    }
                }
                val boardImmutable = newBoard.map { it.toList() }
                val rem = st.tray.filterNotNull()
                val newTray = if (rem.none { canFitAnywhere(it, boardImmutable) }) {
                    sound.refill()
                    generateTray(boardImmutable, st.score)
                } else {
                    st.tray
                }

                sound.bomb()
                _state.update {
                    it.copy(
                        board = boardImmutable,
                        tray = newTray,
                        isRevived = true,
                        isGameOver = false,
                        canResume = true,
                        modal = ActiveModal.NONE,
                        boardShakeId = System.nanoTime(),
                        clearAnims = clearAnims,
                        particles = particles
                    )
                }
                saveCurrentBoard()
                viewModelScope.launch {
                    delay(900L)
                    _state.update { it.copy(clearAnims = emptyList(), particles = emptyList()) }
                }
            }
        )
    }

    private fun showAd(prompt: AdPrompt) {
        _state.update { it.copy(adPrompt = prompt, modal = ActiveModal.AD) }
    }

    fun finishAd(rewardGranted: Boolean) {
        val prompt = _state.value.adPrompt
        _state.update { it.copy(adPrompt = null, modal = ActiveModal.NONE) }
        prompt?.onResult?.invoke(rewardGranted)
    }

    /* ---------- Daily Quiz ---------- */

    fun openDailyQuiz() {
        sound.click()
        val doneScore = storage.getDailyQuizResult()
        if (doneScore != null) {
            _state.update {
                it.copy(
                    modal = ActiveModal.QUIZ,
                    quizState = QuizState(
                        questions = emptyList(),
                        correctCount = doneScore,
                        alreadyPlayed = true,
                        completed = true
                    )
                )
            }
        } else {
            val questions = buildDailyQuiz()
            _state.update {
                it.copy(
                    modal = ActiveModal.QUIZ,
                    quizState = QuizState(questions = questions)
                )
            }
        }
    }

    private fun buildDailyQuiz(): List<QuizQuestion> {
        val r = Mulberry32(storage.todayKey() * 7 + 3)
        val used = mutableSetOf<Int>()
        val total = CountryCatalog.countries.size

        fun <T> shuffled(list: List<T>): List<T> {
            val m = list.toMutableList()
            for (i in m.size - 1 downTo 1) {
                val j = r.nextInt(i + 1)
                val tmp = m[i]
                m[i] = m[j]
                m[j] = tmp
            }
            return m
        }

        fun pickCountry(predicate: (Int) -> Boolean = { true }): Int {
            var k: Int
            var guard = 0
            do {
                k = r.nextInt(total)
                guard++
            } while ((k in used || !predicate(k)) && guard < 350)
            used.add(k)
            return k
        }

        val types = shuffled(listOf(QuizType.FLAG, QuizType.CAPITAL, QuizType.COUNTRY, QuizType.CONTINENT, QuizType.CURRENCY))
        return types.map { ty ->
            when (ty) {
                QuizType.CONTINENT -> {
                    val k = pickCountry { CountryCatalog.continentOf.containsKey(CountryCatalog.countries[it].code) }
                    val ans = CountryCatalog.continentOf[CountryCatalog.countries[k].code] ?: 0
                    val opts = linkedSetOf(ans)
                    while (opts.size < 4) opts.add(r.nextInt(6))
                    QuizQuestion(QuizType.CONTINENT, k, ans, optionsInt = shuffled(opts.toList()))
                }
                QuizType.CURRENCY -> {
                    val k = pickCountry { CountryCatalog.currencyOf.containsKey(CountryCatalog.countries[it].code) }
                    val ans = CountryCatalog.currencyOf[CountryCatalog.countries[k].code] ?: ""
                    val opts = linkedSetOf(ans)
                    val allCur = CountryCatalog.allCurrencies
                    while (opts.size < 4 && allCur.isNotEmpty()) {
                        opts.add(allCur[r.nextInt(allCur.size)])
                    }
                    QuizQuestion(QuizType.CURRENCY, k, 0, answerString = ans, optionsString = shuffled(opts.toList()))
                }
                else -> {
                    val k = pickCountry()
                    val opts = linkedSetOf(k)
                    while (opts.size < 4) opts.add(r.nextInt(total))
                    QuizQuestion(ty, k, k, optionsInt = shuffled(opts.toList()))
                }
            }
        }
    }

    fun answerQuizOption(optionPos: Int) {
        val qz = _state.value.quizState ?: return
        if (qz.selectedOptionIdx != null || qz.completed) return
        val q = qz.questions.getOrNull(qz.currentIndex) ?: return

        val isCorrect = when (q.type) {
            QuizType.CURRENCY -> q.optionsString.getOrNull(optionPos) == q.answerString
            else -> q.optionsInt.getOrNull(optionPos) == q.answerIndex
        }

        if (isCorrect) sound.good() else sound.bad()
        val fb = (if (isCorrect) t("correct") else t("wrong")) +
            countryName(q.countryIndex) + ": " + countryFact(q.countryIndex)

        _state.update {
            it.copy(
                quizState = qz.copy(
                    selectedOptionIdx = optionPos,
                    correctCount = qz.correctCount + if (isCorrect) 1 else 0,
                    feedback = fb
                )
            )
        }
    }

    fun nextQuizStep() {
        sound.click()
        val qz = _state.value.quizState ?: return
        if (qz.currentIndex < qz.questions.size - 1) {
            _state.update {
                it.copy(
                    quizState = qz.copy(
                        currentIndex = qz.currentIndex + 1,
                        selectedOptionIdx = null,
                        feedback = ""
                    )
                )
            }
        } else {
            var pw = _state.value.powerUps
            val rewards = mutableListOf<String>()
            repeat(qz.correctCount) {
                val pType = PowerUpType.entries.random()
                pw = pw.add(pType, 1)
                rewards.add(t(pType.key))
            }
            storage.savePowerUps(pw)
            storage.setDailyQuizResult(qz.correctCount)
            sound.power()
            if (qz.correctCount == qz.questions.size) {
                awardAchievement("qz")
            }
            _state.update {
                it.copy(
                    powerUps = pw,
                    dailyQuizResult = qz.correctCount,
                    quizState = qz.copy(
                        completed = true,
                        rewardLabels = rewards
                    )
                )
            }
        }
    }

    /* ---------- Settings ---------- */

    fun toggleSetting(key: String) {
        val cur = _state.value.settings
        val next = when (key) {
            "snd" -> cur.copy(soundEnabled = !cur.soundEnabled)
            "voice" -> cur.copy(voiceEnabled = !cur.voiceEnabled)
            "vib" -> cur.copy(vibrationEnabled = !cur.vibrationEnabled)
            "music" -> cur.copy(musicEnabled = !cur.musicEnabled)
            "anim" -> cur.copy(animationsEnabled = !cur.animationsEnabled)
            else -> cur
        }
        storage.saveSettings(next)
        syncAudioSettings(next)
        sound.click()
        if (key == "voice" && !next.voiceEnabled) sound.stopVoice()
        if (key == "vib" && next.vibrationEnabled) sound.buzz(40)
        if (key == "music") {
            if (next.musicEnabled) sound.startMusic() else sound.stopMusic()
        }
        _state.update { it.copy(settings = next) }
    }

    fun testAnnouncerVoice() {
        val st = _state.value
        sound.say(t("pPerfect"), st.settings.lang, heavy = true)
    }

    fun nextPassportMilestone(unlockedCount: Int): Int? =
        passportMilestones.firstOrNull { it > unlockedCount }

    fun setThemeMode(mode: ThemeMode) {
        sound.click()
        val next = _state.value.settings.copy(themeMode = mode)
        storage.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun setBackgroundScene(scene: BackgroundScene) {
        sound.click()
        val next = _state.value.settings.copy(scene = scene)
        storage.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun setLanguage(lang: String) {
        sound.click()
        val next = _state.value.settings.copy(lang = lang)
        storage.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    /* ---------- Share ---------- */

    fun buildShareMessage(): String {
        val st = _state.value
        val sc = maxOf(st.score, st.bestScore)
        return t("shareMsg", sc)
    }

    fun recordShareReward() {
        awardAchievement("sh")
        val today = storage.todayKey()
        if (storage.getLastShareDay() != today) {
            storage.setLastShareDay(today)
            val pwType = PowerUpType.entries.random()
            val updated = _state.value.powerUps.add(pwType, 1)
            storage.savePowerUps(updated)
            sound.power()
            _state.update { it.copy(powerUps = updated) }
            showToast(upper(t("share")), t("shareRw", t(pwType.key)))
        }
    }

    /* ---------- Tray & Piece Generation ---------- */

    private fun generatePiece(score: Int): Piece {
        val difficulty = min(1f, score / 6000f)
        var chosen = shapes[nextRandInt(shapes.size)]
        for (attempt in 0 until 8) {
            val candidate = shapes[nextRandInt(shapes.size)]
            val cellCount = candidate.sumOf { row -> row.count { it == '#' } }
            val weight = when {
                cellCount <= 2 -> 1f - 0.6f * difficulty
                cellCount >= 5 -> 1f + 0.8f * difficulty
                else -> 1f
            }
            chosen = candidate
            if (nextRandFloat() * 1.8f < weight) break
        }
        val cells = buildList {
            chosen.forEachIndexed { r, row ->
                row.forEachIndexed { c, ch ->
                    if (ch == '#') add(r to c)
                }
            }
        }
        return Piece(
            id = ++pieceIdCounter,
            countryIndex = nextRandInt(CountryCatalog.countries.size),
            cells = cells,
            cols = chosen[0].length,
            rows = chosen.size
        )
    }

    private fun generateTray(board: List<List<CellInfo?>>, score: Int): List<Piece?> {
        var tray = listOf<Piece?>(null, null, null)
        for (attempt in 0 until 60) {
            val candidate = listOf(generatePiece(score), generatePiece(score), generatePiece(score))
            val fitting = candidate.count { canFitAnywhere(it, board) }
            tray = candidate
            if (fitting >= 1 && (attempt > 40 || fitting >= 2)) break
        }
        return tray
    }

    /* ---------- Streak & Achievements ---------- */

    private fun viewStreak(): Int {
        val today = storage.todayEpochDay()
        val (n, last) = storage.getStreak()
        return if (last == today || last == today - 1L) n else 0
    }

    private fun touchStreak(): Pair<Int, List<PowerUpType>>? {
        val today = storage.todayEpochDay()
        val (prevN, last) = storage.getStreak()
        if (last == today) return null
        val newN = if (last == today - 1L) prevN + 1 else 1
        storage.saveStreak(newN, today)
        val count = when (newN) {
            3 -> 1
            7 -> 2
            14 -> 3
            30 -> 5
            else -> 0
        }
        val rewards = List(count) { PowerUpType.entries.random() }
        return newN to rewards
    }

    private fun awardAchievement(id: String) {
        val cur = _state.value.unlockedAchievements
        if (id in cur) return
        val def = ACHIEVEMENTS.find { it.id == id } ?: return
        val updatedAch = cur + id
        storage.saveAchievements(updatedAch)
        val pw = PowerUpType.entries.random()
        val updatedPw = _state.value.powerUps.add(pw, 1)
        storage.savePowerUps(updatedPw)
        _state.update { it.copy(unlockedAchievements = updatedAch, powerUps = updatedPw) }

        viewModelScope.launch {
            delay(1300L)
            val label = t("achD_${def.type}", def.target)
            showToast(upper(t("achUnlocked")), "$label  +1 ${t(pw.key)}")
            sound.bestFanfare()
        }
    }

    private fun checkAchievements() {
        val st = _state.value
        val values = mapOf(
            "score" to st.score,
            "combo" to st.combo,
            "lines" to st.totalLines,
            "pass" to st.unlockedPassport.size,
            "streak" to st.streakDays,
            "games" to st.totalGames
        )
        ACHIEVEMENTS.forEach { def ->
            if (def.target > 0) {
                val v = values[def.type]
                if (v != null && v >= def.target) awardAchievement(def.id)
            }
        }
    }

    private fun showToast(title: String, subtitle: String = "") {
        val msg = ToastMessage(title, subtitle)
        _state.update { it.copy(toast = msg) }
        viewModelScope.launch {
            delay(1200L)
            if (_state.value.toast?.id == msg.id) {
                _state.update { it.copy(toast = null) }
            }
        }
    }

    private fun saveCurrentBoard() {
        val st = _state.value
        if (st.isGameOver || st.screen == AppScreen.SPLASH) {
            storage.clearSavedGame()
            return
        }
        storage.saveGame(
            SavedBoardData(
                board = st.board,
                tray = st.tray,
                score = st.score,
                combo = st.combo,
                miss = missCount,
                isDaily = st.isDailyMode,
                isRevived = st.isRevived,
                pid = pieceIdCounter,
                lastFact = st.lastFactCountry
            )
        )
    }

    fun onAppPause() {
        sound.stopMusic()
        val st = _state.value
        if (st.screen == AppScreen.GAME && !st.isGameOver && st.modal == ActiveModal.NONE) {
            _state.update { it.copy(modal = ActiveModal.PAUSE) }
        }
    }

    fun onAppResume() {
        if (_state.value.screen != AppScreen.SPLASH && _state.value.settings.musicEnabled) {
            sound.startMusic()
        }
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }
}
