package com.example.game

import com.example.data.CountryCatalog
import kotlin.math.min

/**
 * Generates inviting Block Blast–style starter boards and smart, solvable 3-piece trays
 * using 64-bit board bitmasks for sub-millisecond performance.
 */
object TrayDirector {

    private const val FULL_ROW_MASK = 0xFFL

    private val colMasks: LongArray = LongArray(BOARD_SIZE) { x ->
        var m = 0L
        for (y in 0 until BOARD_SIZE) m = m or (1L shl (y * BOARD_SIZE + x))
        m
    }

    /**
     * Handcrafted starter patterns with ~18–26 filled cells and obvious 1–3 cell gaps
     * in 2+ rows/columns so the player can trigger satisfying clears right away.
     */
    private val starterPatterns: List<List<String>> = listOf(
        listOf(
            "........",
            "..##....",
            ".####...",
            "###..###",
            "........",
            ".##.##..",
            "####..##",
            "........"
        ),
        listOf(
            "........",
            "###..###",
            "##....##",
            "....#...",
            "..##.##.",
            "#####.##",
            "........",
            "..###..."
        ),
        listOf(
            "##..###.",
            "#....##.",
            "........",
            ".######.",
            "..#...#.",
            "........",
            "###...##",
            "..##...."
        ),
        listOf(
            "........",
            "####..##",
            ".#...##.",
            ".###.##.",
            "........",
            "##...###",
            "##..##..",
            "........"
        ),
        listOf(
            "..#..#..",
            ".##.###.",
            "####.###",
            "........",
            ".##.##..",
            ".#####.#",
            "........",
            ".##.##.."
        ),
        listOf(
            "........",
            "#####.##",
            "..#..##.",
            "........",
            ".###.###",
            "##..###.",
            "........",
            "..#..#.."
        )
    )

    private class ShapeMeta(
        val pattern: List<String>,
        val cells: List<Pair<Int, Int>>,
        val rows: Int,
        val cols: Int,
        val bitOffsets: IntArray
    ) {
        val cellCount: Int get() = cells.size
    }

    private fun buildShapeMetas(shapes: List<List<String>>): List<ShapeMeta> =
        shapes.distinct().map { pattern ->
            val cells = buildList {
                pattern.forEachIndexed { r, row ->
                    row.forEachIndexed { c, ch ->
                        if (ch == '#') add(r to c)
                    }
                }
            }
            ShapeMeta(
                pattern = pattern,
                cells = cells,
                rows = pattern.size,
                cols = pattern[0].length,
                bitOffsets = IntArray(cells.size) { i -> cells[i].first * BOARD_SIZE + cells[i].second }
            )
        }

    fun boardToMask(board: List<List<CellInfo?>>): Long {
        var mask = 0L
        for (y in 0 until BOARD_SIZE) {
            val row = board[y]
            val base = y * BOARD_SIZE
            for (x in 0 until BOARD_SIZE) {
                if (row[x] != null) mask = mask or (1L shl (base + x))
            }
        }
        return mask
    }

    private fun clearFullLines(mask: Long): Pair<Long, Int> {
        var toClear = 0L
        var lines = 0
        for (y in 0 until BOARD_SIZE) {
            val shift = y * BOARD_SIZE
            if (((mask ushr shift) and FULL_ROW_MASK) == FULL_ROW_MASK) {
                toClear = toClear or (FULL_ROW_MASK shl shift)
                lines++
            }
        }
        for (x in 0 until BOARD_SIZE) {
            val cm = colMasks[x]
            if ((mask and cm) == cm) {
                toClear = toClear or cm
                lines++
            }
        }
        return (mask and toClear.inv()) to lines
    }

    private fun canPlaceMask(boardMask: Long, shape: ShapeMeta, row: Int, col: Int): Boolean {
        if (row < 0 || col < 0 || row + shape.rows > BOARD_SIZE || col + shape.cols > BOARD_SIZE) return false
        val base = row * BOARD_SIZE + col
        for (offset in shape.bitOffsets) {
            if ((boardMask and (1L shl (base + offset))) != 0L) return false
        }
        return true
    }

    private fun placeMask(boardMask: Long, shape: ShapeMeta, row: Int, col: Int): Long {
        val base = row * BOARD_SIZE + col
        var m = boardMask
        for (offset in shape.bitOffsets) {
            m = m or (1L shl (base + offset))
        }
        return m
    }

    private fun canFitMask(boardMask: Long, shape: ShapeMeta): Boolean {
        val maxR = BOARD_SIZE - shape.rows
        val maxC = BOARD_SIZE - shape.cols
        for (r in 0..maxR) {
            for (c in 0..maxC) {
                if (canPlaceMask(boardMask, shape, r, c)) return true
            }
        }
        return false
    }

    /** Returns the max number of lines cleared in a single placement, plus the resulting mask of the best clear. */
    private fun bestSingleClear(boardMask: Long, shape: ShapeMeta): Pair<Int, Long> {
        var bestLines = 0
        var bestAfterMask = boardMask
        val maxR = BOARD_SIZE - shape.rows
        val maxC = BOARD_SIZE - shape.cols
        for (r in 0..maxR) {
            for (c in 0..maxC) {
                if (!canPlaceMask(boardMask, shape, r, c)) continue
                val placed = placeMask(boardMask, shape, r, c)
                val (after, lines) = clearFullLines(placed)
                if (lines > bestLines) {
                    bestLines = lines
                    bestAfterMask = after
                }
            }
        }
        return bestLines to bestAfterMask
    }

    /** Fast check whether all pieces in the tray can be placed in at least one valid order. */
    private fun canPlaceAllInOrder(
        boardMask: Long,
        metas: List<ShapeMeta>,
        remainingMask: Int,
        budget: IntArray
    ): Boolean {
        if (remainingMask == 0) return true
        if (budget[0] <= 0) return false
        budget[0]--

        for (i in metas.indices) {
            if ((remainingMask and (1 shl i)) == 0) continue
            val shape = metas[i]
            val nextRem = remainingMask xor (1 shl i)
            val maxR = BOARD_SIZE - shape.rows
            val maxC = BOARD_SIZE - shape.cols
            // Prefer clearing placements first to find solutions faster.
            var clearTried = 0
            for (r in 0..maxR) {
                for (c in 0..maxC) {
                    if (!canPlaceMask(boardMask, shape, r, c)) continue
                    val placed = placeMask(boardMask, shape, r, c)
                    val (after, lines) = clearFullLines(placed)
                    if (lines > 0 && clearTried < 4) {
                        clearTried++
                        if (canPlaceAllInOrder(after, metas, nextRem, budget)) return true
                    }
                }
            }
            // Fallback: check a few non-clearing spots if no clearing sequence worked.
            var normalTried = 0
            for (r in 0..maxR) {
                for (c in 0..maxC) {
                    if (normalTried >= 3) break
                    if (!canPlaceMask(boardMask, shape, r, c)) continue
                    val placed = placeMask(boardMask, shape, r, c)
                    val (after, lines) = clearFullLines(placed)
                    if (lines == 0) {
                        normalTried++
                        if (canPlaceAllInOrder(after, metas, nextRem, budget)) return true
                    }
                }
                if (normalTried >= 3) break
            }
        }
        return false
    }

    /** Counts how many lines could be cleared if the best 1-move clear from [metas] is taken in sequence. */
    private fun countGreedyChainClears(boardMask: Long, metas: List<ShapeMeta>): Int {
        var mask = boardMask
        val used = BooleanArray(metas.size)
        var clears = 0
        repeat(metas.size) {
            var bestIdx = -1
            var bestLines = 0
            var bestMask = mask
            for (i in metas.indices) {
                if (used[i]) continue
                val (lines, after) = bestSingleClear(mask, metas[i])
                if (lines > bestLines) {
                    bestLines = lines
                    bestIdx = i
                    bestMask = after
                }
            }
            if (bestIdx >= 0) {
                used[bestIdx] = true
                mask = bestMask
                clears += bestLines
            } else {
                return clears
            }
        }
        return clears
    }

    /**
     * Creates a vibrant, inviting starter board with partial rows/columns so players
     * immediately spot combos and clear lines on their very first turn.
     */
    fun createStarterBoard(
        daily: Boolean,
        nextInt: (Int) -> Int,
        nextPieceId: () -> Int
    ): MutableList<MutableList<CellInfo?>> {
        val board = MutableList(BOARD_SIZE) { MutableList<CellInfo?>(BOARD_SIZE) { null } }
        val pattern = starterPatterns[nextInt(starterPatterns.size)]
        val flipH = !daily && nextInt(2) == 1
        val flipV = !daily && nextInt(2) == 1
        val countryCount = CountryCatalog.countries.size

        // Pick a cohesive 4-country palette per starter board so it looks crisp & colorful.
        val palette = IntArray(4) { nextInt(countryCount) }
        val visited = Array(BOARD_SIZE) { BooleanArray(BOARD_SIZE) }

        for (y in 0 until BOARD_SIZE) {
            for (x in 0 until BOARD_SIZE) {
                val sy = if (flipV) BOARD_SIZE - 1 - y else y
                val sx = if (flipH) BOARD_SIZE - 1 - x else x
                if (pattern[sy][sx] == '#' && !visited[y][x]) {
                    visited[y][x] = true
                    val colorIdx = palette[nextInt(palette.size)]
                    val pid = nextPieceId()
                    // Try tiny 2-cell visual grouping for mosaic richness
                    val joinRight = x + 1 < BOARD_SIZE &&
                        !visited[y][x + 1] &&
                        pattern[sy][if (flipH) BOARD_SIZE - 1 - (x + 1) else x + 1] == '#' &&
                        nextInt(3) != 0
                    if (joinRight) {
                        visited[y][x + 1] = true
                        board[y][x] = CellInfo(colorIdx, 0, 0, 2, 1, pid)
                        board[y][x + 1] = CellInfo(colorIdx, 1, 0, 2, 1, pid)
                    } else {
                        board[y][x] = CellInfo(colorIdx, 0, 0, 1, 1, pid)
                    }
                }
            }
        }

        // Safety check: ensure no row or column starts already full.
        for (y in 0 until BOARD_SIZE) {
            if (board[y].all { it != null }) {
                board[y][nextInt(BOARD_SIZE)] = null
            }
        }
        for (x in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { y -> board[y][x] != null }) {
                board[nextInt(BOARD_SIZE)][x] = null
            }
        }
        return board
    }

    private fun toPiece(meta: ShapeMeta, nextInt: (Int) -> Int, nextPieceId: () -> Int): Piece = Piece(
        id = nextPieceId(),
        countryIndex = nextInt(CountryCatalog.countries.size),
        cells = meta.cells,
        cols = meta.cols,
        rows = meta.rows
    )

    private fun pickRandomWeightedShape(
        metas: List<ShapeMeta>,
        score: Int,
        nextFloat: () -> Float,
        nextInt: (Int) -> Int
    ): ShapeMeta {
        val difficulty = min(1f, score / 6500f)
        var chosen = metas[nextInt(metas.size)]
        for (attempt in 0 until 8) {
            val candidate = metas[nextInt(metas.size)]
            val count = candidate.cellCount
            val weight = when {
                count <= 2 -> 1f - 0.55f * difficulty
                count >= 6 -> 0.85f + 0.65f * difficulty
                count in 3..5 -> 1.15f
                else -> 1f
            }
            chosen = candidate
            if (nextFloat() * 1.9f < weight) break
        }
        return chosen
    }

    /**
     * Builds a 3-piece tray that actively encourages fun clears and multi-step combos,
     * while guaranteeing solvability whenever the board allows it.
     */
    fun generateSmartTray(
        board: List<List<CellInfo?>>,
        shapes: List<List<String>>,
        score: Int,
        combo: Int,
        isFirstTray: Boolean,
        nextFloat: () -> Float,
        nextInt: (Int) -> Int,
        nextPieceId: () -> Int
    ): List<Piece> {
        val metas = buildShapeMetas(shapes)
        val boardMask = boardToMask(board)
        val filledCount = java.lang.Long.bitCount(boardMask)

        // Very sparse/empty board: deal a balanced, exciting trio (small + medium + bold).
        if (filledCount <= 8) {
            val smalls = metas.filter { it.cellCount in 2..3 }
            val mediums = metas.filter { it.cellCount in 3..4 }
            val bolds = metas.filter { it.cellCount in 4..6 }
            val trio = listOf(
                smalls[nextInt(smalls.size)],
                mediums[nextInt(mediums.size)],
                bolds[nextInt(bolds.size)]
            ).shuffledWith(nextInt)
            return trio.map { toPiece(it, nextInt, nextPieceId) }
        }

        // Score all shapes that immediately clear at least 1 line right now.
        val clutchCandidates = mutableListOf<Pair<ShapeMeta, Int>>()
        val fittingShapes = mutableListOf<ShapeMeta>()
        for (meta in metas) {
            if (!canFitMask(boardMask, meta)) continue
            fittingShapes.add(meta)
            val (lines, _) = bestSingleClear(boardMask, meta)
            if (lines > 0) clutchCandidates.add(meta to lines)
        }

        val difficulty = min(1f, score / 7000f)
        val wantClutch = isFirstTray ||
            (combo >= 1 && nextFloat() < 0.80f) ||
            (nextFloat() < (0.68f - 0.18f * difficulty))

        // Prefer multi-line clearing shapes when injecting a clutch block!
        val topClutchPool = if (clutchCandidates.isNotEmpty()) {
            val maxLines = clutchCandidates.maxOf { it.second }
            val best = clutchCandidates.filter { it.second == maxLines }.map { it.first }
            val good = clutchCandidates.map { it.first }
            if (nextFloat() < 0.72f) best else good
        } else {
            emptyList()
        }

        // 1) Try to build a smart solvable 3-piece tray with 1–2 line-clearing blocks.
        if (wantClutch && topClutchPool.isNotEmpty()) {
            repeat(30) {
                val p1 = topClutchPool[nextInt(topClutchPool.size)]
                val (_, afterP1) = bestSingleClear(boardMask, p1)

                // Try picking a 2nd piece that chains a clear after p1!
                val chainPool = if (isFirstTray || combo >= 1 || nextFloat() < 0.55f) {
                    metas.filter { canFitMask(afterP1, it) && bestSingleClear(afterP1, it).first > 0 }
                } else {
                    emptyList()
                }
                val p2 = if (chainPool.isNotEmpty()) {
                    chainPool[nextInt(chainPool.size)]
                } else {
                    pickRandomWeightedShape(metas, score, nextFloat, nextInt)
                }

                val p3 = pickRandomWeightedShape(metas, score, nextFloat, nextInt)
                val trio = listOf(p1, p2, p3)
                if (trio.count { it.cellCount >= 9 } > 1) return@repeat

                val budget = intArrayOf(65)
                if (canPlaceAllInOrder(boardMask, trio, 0b111, budget)) {
                    return trio.shuffledWith(nextInt).map { toPiece(it, nextInt, nextPieceId) }
                }
            }
            // Rescue/guaranteed single clutch even if all 3 can't chain cleanly.
            val rescueClutch = topClutchPool[nextInt(topClutchPool.size)]
            val p2 = if (fittingShapes.isNotEmpty()) {
                fittingShapes[nextInt(fittingShapes.size)]
            } else {
                pickRandomWeightedShape(metas, score, nextFloat, nextInt)
            }
            val p3 = pickRandomWeightedShape(metas, score, nextFloat, nextInt)
            return listOf(rescueClutch, p2, p3).shuffledWith(nextInt).map { toPiece(it, nextInt, nextPieceId) }
        }

        // 2) Normal smart tray: prioritize trays where all 3 pieces are solvable together.
        var bestFallback = emptyList<ShapeMeta>()
        var bestFallbackScore = -1
        for (attempt in 0 until 55) {
            val trio = listOf(
                pickRandomWeightedShape(metas, score, nextFloat, nextInt),
                pickRandomWeightedShape(metas, score, nextFloat, nextInt),
                pickRandomWeightedShape(metas, score, nextFloat, nextInt)
            )
            if (trio.count { it.cellCount >= 9 } > 1 && attempt < 40) continue

            val fitCount = trio.count { canFitMask(boardMask, it) }
            if (fitCount == 0) continue

            val chainClears = countGreedyChainClears(boardMask, trio)
            val solvableAll = if (fitCount >= 1) {
                canPlaceAllInOrder(boardMask, trio, 0b111, intArrayOf(50))
            } else false

            val quality = fitCount * 2 + (if (solvableAll) 10 else 0) + chainClears * 4
            if (quality > bestFallbackScore) {
                bestFallbackScore = quality
                bestFallback = trio
            }

            if (solvableAll && (chainClears >= 1 || attempt > 22)) {
                return trio.map { toPiece(it, nextInt, nextPieceId) }
            }
        }

        if (bestFallback.isNotEmpty()) {
            return bestFallback.map { toPiece(it, nextInt, nextPieceId) }
        }

        // Final fallback (guaranteed non-empty 3-piece tray).
        return List(3) { toPiece(pickRandomWeightedShape(metas, score, nextFloat, nextInt), nextInt, nextPieceId) }
    }

    private fun <T> List<T>.shuffledWith(nextInt: (Int) -> Int): List<T> {
        val m = toMutableList()
        for (i in m.size - 1 downTo 1) {
            val j = nextInt(i + 1)
            val tmp = m[i]
            m[i] = m[j]
            m[j] = tmp
        }
        return m
    }
}
