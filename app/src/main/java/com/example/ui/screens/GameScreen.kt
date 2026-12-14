package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BOARD_SIZE
import com.example.game.CellInfo
import com.example.game.ClearCellAnim
import com.example.game.FlashAnim
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.ParticleSeed
import com.example.game.Piece
import com.example.game.PowerUpType
import com.example.ui.components.AdBannerBar
import com.example.ui.components.CountryFlagCanvas
import com.example.ui.components.RoundIconButton
import com.example.ui.components.drawFlagCell
import com.example.ui.theme.BungeeFontFamily
import com.example.ui.theme.CountryBlastPalette
import com.example.ui.theme.LocalCountryBlastPalette
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

private data class ActiveDrag(
    val trayIndex: Int,
    val piece: Piece,
    val pointerRoot: Offset,
    val targetRow: Int?,
    val targetCol: Int?,
    val clearedCells: Set<Int>
)

private data class FlyBackAnim(
    val trayIndex: Int,
    val piece: Piece,
    val fromCenterRoot: Offset,
    val toCenterRoot: Offset,
    val trayCellScale: Float
)

@Composable
fun GameScreen(
    state: GameUiState,
    vm: GameViewModel,
    onPause: () -> Unit,
    onSettings: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    val lang = state.settings.lang
    val animEnabled = state.settings.animationsEnabled
    val localDensity = LocalDensity.current

    // Non-state geometry holders so pointer tracking never triggers recomposition on layout callbacks
    val boardTopLeftRootRef = remember { arrayOf(Offset.Zero) }
    val boardSizePxRef = remember { floatArrayOf(1f) }
    val slotCentersRootRef = remember { Array(3) { Offset.Zero } }

    var hintBoardCenter by remember { mutableStateOf(Offset.Zero) }
    var hintSlot0Center by remember { mutableStateOf(Offset.Zero) }

    val activeDragState = remember { mutableStateOf<ActiveDrag?>(null) }
    val flyBackState = remember { mutableStateOf<FlyBackAnim?>(null) }
    val dragLiftAnim = remember { Animatable(0f) }
    val flyBackProgress = remember { Animatable(0f) }

    val draggingTrayIndex by remember {
        derivedStateOf { activeDragState.value?.trayIndex ?: flyBackState.value?.trayIndex ?: -1 }
    }
    val activeDragIdentity by remember {
        derivedStateOf {
            val d = activeDragState.value
            if (d == null) null else d.trayIndex to d.piece
        }
    }

    LaunchedEffect(activeDragIdentity, animEnabled) {
        if (activeDragIdentity != null) {
            if (animEnabled) {
                dragLiftAnim.snapTo(0f)
                dragLiftAnim.animateTo(1f, tween(95, easing = FastOutSlowInEasing))
            } else {
                dragLiftAnim.snapTo(1f)
            }
        }
    }

    LaunchedEffect(flyBackState.value) {
        val fb = flyBackState.value ?: return@LaunchedEffect
        flyBackProgress.snapTo(0f)
        flyBackProgress.animateTo(1f, tween(175, easing = FastOutSlowInEasing))
        if (flyBackState.value === fb) {
            flyBackState.value = null
        }
    }

    val bombHoverCellState = remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Board shake animation (GPU-only translation via graphicsLayer)
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.boardShakeId, animEnabled) {
        if (state.boardShakeId != 0L && animEnabled) {
            listOf(-10f, 10f, -7f, 7f, -4f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    // Launch "LET'S BLAST!" banner animation
    var showLaunchBanner by remember { mutableStateOf(false) }
    LaunchedEffect(state.startBannerId) {
        if (state.startBannerId != 0L) {
            showLaunchBanner = true
            delay(1250L)
            showLaunchBanner = false
        }
    }

    // FX clock state read only inside BoardOverlayCanvas draw block (0 recompositions during FX!)
    val fxElapsedState = remember { mutableFloatStateOf(0f) }
    val hasEffects = state.clearAnims.isNotEmpty() || state.particles.isNotEmpty() || state.flashes.isNotEmpty()
    LaunchedEffect(state.clearAnims, state.flashes, animEnabled) {
        if (hasEffects && animEnabled) {
            fxElapsedState.floatValue = 0f
            val startNs = withFrameNanos { it }
            while (true) {
                val nowNs = withFrameNanos { it }
                val sec = (nowNs - startNs) / 1_000_000_000f
                fxElapsedState.floatValue = sec
                if (sec > 1.0f) break
            }
        } else {
            fxElapsedState.floatValue = 1.1f
        }
    }

    // Tray entrance animation (GPU alpha only)
    val trayAlpha = remember { Animatable(1f) }
    LaunchedEffect(state.trayAnimKey, animEnabled) {
        if (state.trayAnimKey != 0L && animEnabled) {
            trayAlpha.snapTo(0.2f)
            trayAlpha.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 460f))
        } else {
            trayAlpha.snapTo(1f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                val availW = maxWidth
                val availH = maxHeight
                val isCompactHeight = availH < 535.dp

                val topBarH = if (isCompactHeight) 42.dp else 48.dp
                val scoreBoxH = if (isCompactHeight) 44.dp else 54.dp
                val scoreFont = if (isCompactHeight) 36.sp else 44.sp
                val factH = when {
                    lang == "hi" && isCompactHeight -> 54.dp
                    lang == "hi" -> 62.dp
                    isCompactHeight -> 44.dp
                    else -> 48.dp
                }
                val powerH = if (isCompactHeight) 52.dp else 58.dp
                val chromeSum = topBarH + scoreBoxH + factH + powerH + (if (isCompactHeight) 28.dp else 36.dp)
                val maxBoardByHeight = (availH - chromeSum) / 1.30f
                val boardDp = minOf(availW, 440.dp, maxOf(196.dp, maxBoardByHeight))
                val cellDp = boardDp / BOARD_SIZE
                val trayHeightDp = cellDp * (if (isCompactHeight) 2.15f else 2.25f)

                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(topBarH),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoundIconButton(
                            icon = Icons.Filled.Pause,
                            contentDescription = vm.t("paused"),
                            onClick = onPause,
                            size = if (isCompactHeight) 40.dp else 44.dp,
                            testTag = "game_pause_button"
                        )

                        // Crown best score pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.glass)
                                .border(1.dp, palette.line, RoundedCornerShape(999.dp))
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(18.dp)
                            )
                            val shownBest = maxOf(
                                if (state.isDailyMode) state.dailyBestScore else state.bestScore,
                                state.score
                            )
                            Text(
                                text = shownBest.toString(),
                                color = palette.ink,
                                fontFamily = displayFontFor(lang),
                                fontSize = if (isCompactHeight) 16.sp else 18.sp
                            )
                        }

                        RoundIconButton(
                            icon = Icons.Filled.Settings,
                            contentDescription = vm.t("settings"),
                            onClick = onSettings,
                            size = if (isCompactHeight) 40.dp else 44.dp,
                            testTag = "game_settings_button"
                        )
                    }

                    // Isolated Score Box so number animation doesn't recompose board/tray
                    ScoreHeaderBox(
                        score = state.score,
                        combo = state.combo,
                        isDailyMode = state.isDailyMode,
                        lang = lang,
                        height = scoreBoxH,
                        scoreFontSize = scoreFont,
                        dailyLabel = vm.t("dailyMode"),
                        comboLabel = if (state.combo > 1) vm.t("combo", state.combo) else ""
                    )

                    // Fact Strip
                    FactStripBanner(
                        boardDp = boardDp,
                        height = factH,
                        countryIndex = state.lastFactCountry,
                        isFresh = state.lastFactFresh,
                        lang = lang,
                        countryTitle = if (state.lastFactCountry >= 0) vm.upper(vm.countryName(state.lastFactCountry)) else vm.t("dyk"),
                        countryBody = if (state.lastFactCountry >= 0) vm.countryFact(state.lastFactCountry) else vm.t("dykText")
                    )

                    // 8x8 Board (split into static cells canvas + dynamic ghost/FX overlay canvas)
                    Box(
                        modifier = Modifier
                            .graphicsLayer { translationX = shakeOffset.value }
                            .size(boardDp)
                            .shadow(8.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (state.bombMode) 3.dp else 2.dp,
                                color = if (state.bombMode) palette.hot else palette.line,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .onGloballyPositioned { coords ->
                                val bounds = coords.boundsInRoot()
                                boardTopLeftRootRef[0] = bounds.topLeft
                                boardSizePxRef[0] = bounds.width.coerceAtLeast(1f)
                                if (state.showDragHint) {
                                    hintBoardCenter = bounds.center
                                }
                            }
                            .pointerInput(state.bombMode, state.isGameOver) {
                                if (!state.bombMode || state.isGameOver) return@pointerInput
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    val cPx = boardSizePxRef[0] / BOARD_SIZE
                                    fun cellAt(pt: Offset): Pair<Int, Int> {
                                        val col = floor(pt.x / cPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                                        val row = floor(pt.y / cPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                                        return row to col
                                    }
                                    bombHoverCellState.value = cellAt(down.position)
                                    var finalPt = down.position
                                    val completed = drag(down.id) { change ->
                                        change.consume()
                                        finalPt = change.position
                                        bombHoverCellState.value = cellAt(finalPt)
                                    }
                                    val target = cellAt(finalPt)
                                    bombHoverCellState.value = null
                                    if (completed || finalPt == down.position) {
                                        vm.onBoardCellTappedForBomb(target.first, target.second)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        StaticBoardCanvas(
                            board = state.board,
                            palette = palette,
                            modifier = Modifier.fillMaxSize()
                        )

                        BoardDynamicOverlayCanvas(
                            palette = palette,
                            bombMode = state.bombMode,
                            activeDragState = activeDragState,
                            bombHoverCellState = bombHoverCellState,
                            fxElapsedState = fxElapsedState,
                            flashes = state.flashes,
                            clearAnims = state.clearAnims,
                            particles = state.particles,
                            animationsEnabled = animEnabled,
                            modifier = Modifier.fillMaxSize()
                        )

                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.toast != null,
                            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.72f),
                            exit = fadeOut(tween(220))
                        ) {
                            state.toast?.let { msg ->
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = msg.title,
                                        style = TextStyle(
                                            fontFamily = displayFontFor(lang),
                                            fontSize = if (isCompactHeight) 26.sp else 30.sp,
                                            color = palette.gold,
                                            shadow = Shadow(Color.Black, Offset(0f, 6f), 14f)
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    if (msg.subtitle.isNotBlank()) {
                                        Text(
                                            text = msg.subtitle,
                                            style = TextStyle(
                                                fontFamily = displayFontFor(lang),
                                                fontSize = 14.sp,
                                                color = Color.White,
                                                shadow = Shadow(Color.Black, Offset(0f, 4f), 8f)
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Power-ups Row
                    Row(
                        modifier = Modifier.height(powerH),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PowerUpButton(
                            painter = painterResource(R.drawable.ic_bomb),
                            label = vm.t("bomb"),
                            count = state.powerUps.bomb,
                            isActive = state.bombMode,
                            onClick = { vm.onPowerUpClick(PowerUpType.BOMB) },
                            lang = lang,
                            testTag = "powerup_bomb"
                        )
                        PowerUpButton(
                            icon = Icons.Filled.Shuffle,
                            label = vm.t("swap"),
                            count = state.powerUps.swap,
                            isActive = false,
                            onClick = { vm.onPowerUpClick(PowerUpType.SWAP) },
                            lang = lang,
                            testTag = "powerup_swap"
                        )
                        PowerUpButton(
                            icon = Icons.Filled.Undo,
                            label = vm.t("undo"),
                            count = state.powerUps.undo,
                            isActive = false,
                            onClick = { vm.onPowerUpClick(PowerUpType.UNDO) },
                            lang = lang,
                            testTag = "powerup_undo"
                        )
                    }

                    // 3-Slot Piece Tray
                    Row(
                        modifier = Modifier
                            .width(boardDp)
                            .height(trayHeightDp + 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (idx in 0 until 3) {
                            val piece = state.tray.getOrNull(idx)
                            val isBeingDragged = draggingTrayIndex == idx
                            val fits = remember(piece, state.board) {
                                piece != null && vm.canFitAnywhere(piece, state.board)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tray_slot_$idx")
                                    .onGloballyPositioned { coords ->
                                        val b = coords.boundsInRoot()
                                        slotCentersRootRef[idx] = b.center
                                        if (idx == 0 && state.showDragHint) {
                                            hintSlot0Center = b.center
                                        }
                                    }
                                    .pointerInput(idx, piece?.id, state.bombMode, state.isGameOver) {
                                        if (piece == null || state.bombMode || state.isGameOver) return@pointerInput
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            down.consume()
                                            vm.dismissDragHint()
                                            vm.sound.pick()
                                            vm.sound.buzz(8)

                                            var lastSnapKey = ""
                                            var cachedCellKey = ""
                                            var cachedCleared = emptySet<Int>()

                                            fun resolveValidTarget(pieceArg: Piece, fracRow: Float, fracCol: Float): Pair<Int, Int>? {
                                                val baseR = fracRow.roundToInt()
                                                val baseC = fracCol.roundToInt()
                                                if (vm.canPlace(pieceArg, baseR, baseC)) return baseR to baseC
                                                // Magnetic snap assist: check nearest adjacent cell within 0.45 cells on phone touch
                                                var bestDist = 0.46f
                                                var bestTarget: Pair<Int, Int>? = null
                                                for (dr in -1..1) {
                                                    for (dc in -1..1) {
                                                        if (dr == 0 && dc == 0) continue
                                                        val r = baseR + dr
                                                        val c = baseC + dc
                                                        val dist = kotlin.math.hypot((fracRow - r).toDouble(), (fracCol - c).toDouble()).toFloat()
                                                        if (dist < bestDist && vm.canPlace(pieceArg, r, c)) {
                                                            bestDist = dist
                                                            bestTarget = r to c
                                                        }
                                                    }
                                                }
                                                return bestTarget
                                            }

                                            fun computeDrag(localOffset: Offset): ActiveDrag {
                                                val rootPt = slotCentersRootRef[idx] + localOffset - Offset(size.width / 2f, size.height / 2f)
                                                val cellPx = boardSizePxRef[0] / BOARD_SIZE
                                                val pW = piece.cols * cellPx
                                                val pH = piece.rows * cellPx
                                                // Lift piece clearly above the user's thumb on mobile phones
                                                val liftPx = (pH / 2f + cellPx * 1.25f) * dragLiftAnim.value
                                                val ghostCenterX = rootPt.x
                                                val ghostCenterY = rootPt.y - liftPx
                                                val topLeftBoard = boardTopLeftRootRef[0]
                                                val fracCol = (ghostCenterX - pW / 2f - topLeftBoard.x) / cellPx
                                                val fracRow = (ghostCenterY - pH / 2f - topLeftBoard.y) / cellPx
                                                val validTarget = resolveValidTarget(piece, fracRow, fracCol)
                                                val key = if (validTarget != null) "${validTarget.first},${validTarget.second}" else ""
                                                if (key != lastSnapKey) {
                                                    lastSnapKey = key
                                                    if (validTarget != null) {
                                                        vm.sound.tick()
                                                        vm.sound.buzz(4)
                                                    }
                                                }
                                                val cleared = if (validTarget != null) {
                                                    if (cachedCellKey != key) {
                                                        cachedCellKey = key
                                                        cachedCleared = vm.previewClearedCells(piece, validTarget.first, validTarget.second)
                                                    }
                                                    cachedCleared
                                                } else {
                                                    emptySet()
                                                }
                                                return ActiveDrag(
                                                    trayIndex = idx,
                                                    piece = piece,
                                                    pointerRoot = rootPt,
                                                    targetRow = validTarget?.first,
                                                    targetCol = validTarget?.second,
                                                    clearedCells = cleared
                                                )
                                            }

                                            flyBackState.value = null
                                            activeDragState.value = computeDrag(down.position)
                                            val completed = drag(down.id) { change ->
                                                change.consume()
                                                activeDragState.value = computeDrag(change.position)
                                            }
                                            val curDrag = activeDragState.value
                                            activeDragState.value = null
                                            if (completed && curDrag?.targetRow != null && curDrag.targetCol != null) {
                                                vm.placePiece(idx, curDrag.targetRow, curDrag.targetCol)
                                            } else {
                                                vm.sound.bad()
                                                vm.sound.buzz(18)
                                                if (curDrag != null && animEnabled) {
                                                    val cellPx = boardSizePxRef[0] / BOARD_SIZE
                                                    val pH = piece.rows * cellPx
                                                    val liftPx = (pH / 2f + cellPx * 1.25f) * dragLiftAnim.value
                                                    val fromCenter = Offset(curDrag.pointerRoot.x, curDrag.pointerRoot.y - liftPx)
                                                    val trayCellPx = with(localDensity) { cellDp.toPx() * 0.78f }
                                                    val scaleRatio = (trayCellPx / cellPx).coerceIn(0.45f, 0.95f)
                                                    flyBackState.value = FlyBackAnim(
                                                        trayIndex = idx,
                                                        piece = piece,
                                                        fromCenterRoot = fromCenter,
                                                        toCenterRoot = slotCentersRootRef[idx],
                                                        trayCellScale = scaleRatio
                                                    )
                                                }
                                            }
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(trayHeightDp)
                                        .graphicsLayer { alpha = trayAlpha.value },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (piece != null) {
                                        val pieceAlpha = if (isBeingDragged) 0.16f else if (fits) 1f else 0.30f
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val cellPx = minOf(
                                                size.width * 0.92f / piece.cols,
                                                size.height * 0.92f / piece.rows,
                                                with(localDensity) { cellDp.toPx() * 0.80f }
                                            )
                                            val ox = (size.width - piece.cols * cellPx) / 2f
                                            val oy = (size.height - piece.rows * cellPx) / 2f
                                            for ((pr, pc) in piece.cells) {
                                                drawFlagCell(
                                                    x = ox + pc * cellPx,
                                                    y = oy + pr * cellPx,
                                                    size = cellPx,
                                                    cell = CellInfo(
                                                        countryIndex = piece.countryIndex,
                                                        colOffset = pc,
                                                        rowOffset = pr,
                                                        blockCols = piece.cols,
                                                        blockRows = piece.rows,
                                                        pieceId = piece.id
                                                    ),
                                                    alpha = pieceAlpha
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = if (piece != null) vm.countryName(piece.countryIndex) else "",
                                    color = palette.ink,
                                    fontFamily = bodyFontFor(lang),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            AdBannerBar(
                adLabel = vm.t("adLabel"),
                bannerText = vm.t("banner")
            )
        }

        // GPU-translated Floating Dragged Piece Overlay (zero recomposition per finger move!)
        activeDragIdentity?.let { (_, piece) ->
            val cellPx = boardSizePxRef[0] / BOARD_SIZE
            val pW = piece.cols * cellPx
            val pH = piece.rows * cellPx
            val maxLiftPx = pH / 2f + cellPx * 1.25f
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val d = activeDragState.value
                        if (d != null) {
                            val liftFrac = dragLiftAnim.value
                            val curScale = 0.80f + 0.24f * liftFrac
                            translationX = d.pointerRoot.x - pW / 2f
                            translationY = d.pointerRoot.y - maxLiftPx * liftFrac - pH / 2f
                            scaleX = curScale
                            scaleY = curScale
                        } else {
                            alpha = 0f
                        }
                    }
                    .size(
                        width = with(localDensity) { pW.toDp() },
                        height = with(localDensity) { pH.toDp() }
                    )
            ) {
                for ((pr, pc) in piece.cells) {
                    drawFlagCell(
                        x = pc * cellPx,
                        y = pr * cellPx,
                        size = cellPx,
                        cell = CellInfo(
                            countryIndex = piece.countryIndex,
                            colOffset = pc,
                            rowOffset = pr,
                            blockCols = piece.cols,
                            blockRows = piece.rows,
                            pieceId = piece.id
                        )
                    )
                }
            }
        }

        // Smooth fly-back piece overlay when dropped outside valid spot
        flyBackState.value?.let { fb ->
            val cellPx = boardSizePxRef[0] / BOARD_SIZE
            val pW = fb.piece.cols * cellPx
            val pH = fb.piece.rows * cellPx
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val t = flyBackProgress.value
                        val cx = fb.fromCenterRoot.x + (fb.toCenterRoot.x - fb.fromCenterRoot.x) * t
                        val cy = fb.fromCenterRoot.y + (fb.toCenterRoot.y - fb.fromCenterRoot.y) * t
                        val sc = 1.04f + (fb.trayCellScale - 1.04f) * t
                        translationX = cx - pW / 2f
                        translationY = cy - pH / 2f
                        scaleX = sc
                        scaleY = sc
                        alpha = 1f - 0.15f * t
                    }
                    .size(
                        width = with(localDensity) { pW.toDp() },
                        height = with(localDensity) { pH.toDp() }
                    )
            ) {
                for ((pr, pc) in fb.piece.cells) {
                    drawFlagCell(
                        x = pc * cellPx,
                        y = pr * cellPx,
                        size = cellPx,
                        cell = CellInfo(
                            countryIndex = fb.piece.countryIndex,
                            colOffset = pc,
                            rowOffset = pr,
                            blockCols = fb.piece.cols,
                            blockRows = fb.piece.rows,
                            pieceId = fb.piece.id
                        )
                    )
                }
            }
        }

        // First-play drag hint circle (GPU-translated)
        if (state.showDragHint && animEnabled && hintSlot0Center != Offset.Zero && hintBoardCenter != Offset.Zero) {
            val hintTransition = rememberInfiniteTransition(label = "drag_hint")
            val progState = hintTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Restart),
                label = "hint_prog"
            )
            val halfPx = with(localDensity) { 20.dp.toPx() }
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val p = progState.value
                        translationX = hintSlot0Center.x + (hintBoardCenter.x - hintSlot0Center.x) * p - halfPx
                        translationY = hintSlot0Center.y + (hintBoardCenter.y - hintSlot0Center.y) * p - halfPx
                    }
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .border(4.dp, palette.gold.copy(alpha = 0.6f), CircleShape)
            )
        }

        // Launch "LET'S BLAST!" overlay banner
        AnimatedVisibility(
            visible = showLaunchBanner,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 1.40f),
            exit = fadeOut(tween(280)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = vm.upper(vm.t("letsBlast")),
                style = TextStyle(
                    fontFamily = displayFontFor(lang),
                    fontSize = 40.sp,
                    color = Color.White,
                    shadow = Shadow(Color.Black, Offset(0f, 8f), 22f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun ScoreHeaderBox(
    score: Int,
    combo: Int,
    isDailyMode: Boolean,
    lang: String,
    height: Dp,
    scoreFontSize: TextUnit,
    dailyLabel: String,
    comboLabel: String
) {
    val palette = LocalCountryBlastPalette.current
    val animatedScore by animateIntAsState(
        targetValue = score,
        animationSpec = tween(220),
        label = "score_tick"
    )
    val scorePop = remember { Animatable(1f) }
    var lastPopScore by remember { mutableStateOf(score) }
    LaunchedEffect(score) {
        if (score - lastPopScore > 9) {
            scorePop.snapTo(1.16f)
            scorePop.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
        }
        lastPopScore = score
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        if (isDailyMode) {
            Text(
                text = dailyLabel,
                color = palette.goldText,
                fontFamily = bodyFontFor(lang),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                modifier = Modifier.align(Alignment.TopStart)
            )
        }
        Text(
            text = animatedScore.toString(),
            style = TextStyle(
                fontFamily = BungeeFontFamily,
                fontSize = scoreFontSize,
                color = palette.ink,
                shadow = Shadow(
                    color = palette.textShadow,
                    offset = Offset(0f, 6f),
                    blurRadius = 12f
                )
            ),
            modifier = Modifier
                .graphicsLayer {
                    val s = scorePop.value
                    scaleX = s
                    scaleY = s
                }
                .testTag("game_score_text")
        )
        if (combo > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.verticalGradient(listOf(palette.gold, palette.gold2)))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = comboLabel,
                    color = Color(0xFF1A1200),
                    fontFamily = displayFontFor(lang),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun FactStripBanner(
    boardDp: Dp,
    height: Dp,
    countryIndex: Int,
    isFresh: Boolean,
    lang: String,
    countryTitle: String,
    countryBody: String
) {
    val palette = LocalCountryBlastPalette.current
    val factPop = remember { Animatable(1f) }
    LaunchedEffect(countryIndex) {
        if (countryIndex >= 0) {
            factPop.snapTo(1.045f)
            factPop.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
    }
    Row(
        modifier = Modifier
            .width(boardDp)
            .height(height)
            .graphicsLayer {
                val s = factPop.value
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(12.dp))
            .background(palette.glass)
            .border(1.dp, palette.line, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (countryIndex >= 0) {
            CountryFlagCanvas(
                countryIndex = countryIndex,
                modifier = Modifier.size(width = 36.dp, height = 24.dp),
                cornerRadiusDp = 4f
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = (if (isFresh) "★ " else "") + countryTitle,
                    color = palette.goldText,
                    fontFamily = displayFontFor(lang),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = countryBody,
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.panel2),
                contentAlignment = Alignment.Center
            ) {
                Text("?", color = palette.goldText, fontFamily = BungeeFontFamily, fontSize = 14.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = countryTitle,
                    color = palette.goldText,
                    fontFamily = displayFontFor(lang),
                    fontSize = 11.sp,
                    maxLines = 1
                )
                Text(
                    text = countryBody,
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StaticBoardCanvas(
    board: List<List<CellInfo?>>,
    palette: CountryBlastPalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cellPx = size.width / BOARD_SIZE
        val boardRadius = CornerRadius(14.dp.toPx())
        val cellRadius = CornerRadius(6.dp.toPx())
        drawRoundRect(
            color = palette.board,
            cornerRadius = boardRadius
        )
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                drawRoundRect(
                    color = if ((r + c) % 2 == 1) palette.cellA else palette.cellB,
                    topLeft = Offset(c * cellPx + 1.5f, r * cellPx + 1.5f),
                    size = Size(cellPx - 3f, cellPx - 3f),
                    cornerRadius = cellRadius
                )
            }
        }
        for (r in 0 until BOARD_SIZE) {
            val rowList = board[r]
            for (c in 0 until BOARD_SIZE) {
                val cell = rowList[c]
                if (cell != null) {
                    drawFlagCell(c * cellPx, r * cellPx, cellPx, cell)
                }
            }
        }
    }
}

@Composable
private fun BoardDynamicOverlayCanvas(
    palette: CountryBlastPalette,
    bombMode: Boolean,
    activeDragState: State<ActiveDrag?>,
    bombHoverCellState: State<Pair<Int, Int>?>,
    fxElapsedState: State<Float>,
    flashes: List<FlashAnim>,
    clearAnims: List<ClearCellAnim>,
    particles: List<ParticleSeed>,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cellPx = size.width / BOARD_SIZE
        val cellRadius = CornerRadius(6.dp.toPx())

        // Hover ghost preview + precomputed clearing line highlight
        val drag = activeDragState.value
        if (drag != null && drag.targetRow != null && drag.targetCol != null) {
            for (packed in drag.clearedCells) {
                val r = packed / BOARD_SIZE
                val c = packed % BOARD_SIZE
                drawRoundRect(
                    color = palette.gold.copy(alpha = 0.36f),
                    topLeft = Offset(c * cellPx + 1f, r * cellPx + 1f),
                    size = Size(cellPx - 2f, cellPx - 2f),
                    cornerRadius = cellRadius
                )
            }
            for ((pr, pc) in drag.piece.cells) {
                drawFlagCell(
                    x = (drag.targetCol + pc) * cellPx,
                    y = (drag.targetRow + pr) * cellPx,
                    size = cellPx,
                    cell = CellInfo(
                        countryIndex = drag.piece.countryIndex,
                        colOffset = pc,
                        rowOffset = pr,
                        blockCols = drag.piece.cols,
                        blockRows = drag.piece.rows,
                        pieceId = drag.piece.id
                    ),
                    alpha = 0.55f
                )
            }
        }

        // Bomb reticle hint
        if (bombMode) {
            val target = bombHoverCellState.value ?: (3 to 3)
            val x0 = (target.second - 1).coerceAtLeast(0)
            val y0 = (target.first - 1).coerceAtLeast(0)
            val x1 = (target.second + 1).coerceAtMost(BOARD_SIZE - 1)
            val y1 = (target.first + 1).coerceAtMost(BOARD_SIZE - 1)
            val bombRadius = CornerRadius(8.dp.toPx())
            val tl = Offset(x0 * cellPx + 2f, y0 * cellPx + 2f)
            val sz = Size((x1 - x0 + 1) * cellPx - 4f, (y1 - y0 + 1) * cellPx - 4f)
            drawRoundRect(
                color = palette.hot.copy(alpha = 0.28f),
                topLeft = tl,
                size = sz,
                cornerRadius = bombRadius
            )
            drawRoundRect(
                color = palette.hot.copy(alpha = 0.85f),
                topLeft = tl,
                size = sz,
                cornerRadius = bombRadius,
                style = Stroke(2.5f * density)
            )
        }

        if (!animationsEnabled) return@Canvas
        val fxElapsedSec = fxElapsedState.value

        // Landing flash animations
        for (fl in flashes) {
            val life = (0.24f - fxElapsedSec) / 0.24f
            if (life > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = life * 0.65f),
                    topLeft = Offset(fl.col * cellPx + 1f, fl.row * cellPx + 1f),
                    size = Size(cellPx - 2f, cellPx - 2f),
                    cornerRadius = cellRadius
                )
            }
        }

        // Pop-out clear animations
        for (anim in clearAnims) {
            val tLocal = fxElapsedSec - anim.delaySec
            val maxDur = 0.42f
            if (tLocal <= maxDur) {
                val p = (tLocal / maxDur).coerceIn(0f, 1f)
                val sc = when {
                    tLocal < 0f -> 1f
                    p < 0.3f -> 1f + 0.16f * (p / 0.3f)
                    else -> {
                        val q = (p - 0.3f) / 0.7f
                        1.16f * (1f - q * q)
                    }
                }
                if (sc > 0.03f) {
                    val cx = (anim.col + 0.5f) * cellPx
                    val cy = (anim.row + 0.5f) * cellPx
                    scale(sc, sc, pivot = Offset(cx, cy)) {
                        drawFlagCell(anim.col * cellPx, anim.row * cellPx, cellPx, anim.cell)
                        if (tLocal >= 0f) {
                            val whiteAlpha = if (p < 0.3f) 0.85f * (p / 0.3f) else 0.85f * (1f - (p - 0.3f) / 0.7f)
                            drawRoundRect(
                                color = Color.White.copy(alpha = whiteAlpha),
                                topLeft = Offset(anim.col * cellPx + 1f, anim.row * cellPx + 1f),
                                size = Size(cellPx - 2f, cellPx - 2f),
                                cornerRadius = cellRadius
                            )
                        }
                    }
                }
            }
        }

        // Particle bursts
        for (pt in particles) {
            val tLocal = fxElapsedSec - pt.delaySec
            if (tLocal in 0f..0.75f) {
                val alpha = (1f - tLocal / 0.75f).coerceIn(0f, 1f)
                val px = (pt.col + 0.5f) * cellPx + cos(pt.angle) * pt.speed * tLocal
                val py = (pt.row + 0.5f) * cellPx + (sin(pt.angle) * pt.speed - 90f) * tLocal + 280f * tLocal * tLocal
                val sz = pt.size * density
                drawRect(
                    color = pt.color.copy(alpha = alpha),
                    topLeft = Offset(px - sz / 2f, py - sz / 2f),
                    size = Size(sz, sz)
                )
            }
        }
    }
}

@Composable
private fun PowerUpButton(
    icon: ImageVector? = null,
    painter: Painter? = null,
    label: String,
    count: Int,
    isActive: Boolean,
    onClick: () -> Unit,
    lang: String,
    testTag: String
) {
    val palette = LocalCountryBlastPalette.current
    Column(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .width(64.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp, end = 6.dp)
                    .size(42.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        if (isActive) Brush.verticalGradient(listOf(palette.hot, Color(0xFFB02538)))
                        else Brush.verticalGradient(listOf(palette.btn1, palette.btn2))
                    )
                    .border(
                        width = if (isActive) 2.dp else 1.dp,
                        color = if (isActive) Color(0xFFFF8A95) else palette.line,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (painter != null) {
                    Icon(
                        painter = painter,
                        contentDescription = label,
                        tint = if (isActive) Color.White else palette.btnInk,
                        modifier = Modifier.size(20.dp)
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isActive) Color.White else palette.btnInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (count > 0) palette.gold else palette.ok)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (count > 0) count.toString() else "AD",
                    color = if (count > 0) Color(0xFF1A1200) else Color(0xFF03281A),
                    fontFamily = displayFontFor(lang),
                    fontSize = 10.sp
                )
            }
        }
        Text(
            text = label.uppercase(),
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}
