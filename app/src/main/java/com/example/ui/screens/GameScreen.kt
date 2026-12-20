package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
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

private data class BoardDragPreview(
    val piece: Piece,
    val targetRow: Int,
    val targetCol: Int,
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

    // Decoupled drag state:
    // - activeDragIdentityState changes only on pickup/drop (2 times per drag)
    // - dragPointerRootState is read ONLY inside graphicsLayer (0 recompositions, 0 Canvas redraws at 120Hz!)
    // - boardPreviewState updates ONLY when snapped grid cell changes
    val activeDragIdentityState = remember { mutableStateOf<Pair<Int, Piece>?>(null) }
    val dragPointerRootState = remember { mutableStateOf(Offset.Zero) }
    val boardPreviewState = remember { mutableStateOf<BoardDragPreview?>(null) }
    val flyBackState = remember { mutableStateOf<FlyBackAnim?>(null) }
    val dragLiftAnim = remember { Animatable(1f) }
    val flyBackProgress = remember { Animatable(0f) }

    val draggingTrayIndex by remember {
        derivedStateOf { activeDragIdentityState.value?.first ?: flyBackState.value?.trayIndex ?: -1 }
    }
    val activeDragIdentity by activeDragIdentityState

    LaunchedEffect(activeDragIdentity, animEnabled) {
        if (activeDragIdentity != null) {
            if (animEnabled) {
                dragLiftAnim.snapTo(0.45f)
                dragLiftAnim.animateTo(1f, tween(55, easing = LinearOutSlowInEasing))
            } else {
                dragLiftAnim.snapTo(1f)
            }
        }
    }

    LaunchedEffect(flyBackState.value) {
        val fb = flyBackState.value ?: return@LaunchedEffect
        flyBackProgress.snapTo(0f)
        flyBackProgress.animateTo(1f, tween(140, easing = LinearOutSlowInEasing))
        if (flyBackState.value === fb) {
            flyBackState.value = null
        }
    }

    val bombHoverCellState = remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Immediately cancel any active drag/flyback if a modal opens, bomb mode activates, or game ends.
    LaunchedEffect(state.modal, state.isGameOver, state.bombMode) {
        if (state.modal != com.example.game.ActiveModal.NONE || state.isGameOver || state.bombMode) {
            activeDragIdentityState.value = null
            boardPreviewState.value = null
            flyBackState.value = null
        }
        if (!state.bombMode) {
            bombHoverCellState.value = null
        }
    }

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

                val topBarH = if (isCompactHeight) 40.dp else 46.dp
                val scoreBoxH = if (isCompactHeight) 42.dp else 50.dp
                val scoreFont = if (isCompactHeight) 34.sp else 42.sp
                val factMinH = when {
                    lang == "hi" && isCompactHeight -> 56.dp
                    lang == "hi" -> 64.dp
                    isCompactHeight -> 50.dp
                    else -> 58.dp
                }
                val factReserveH = when {
                    lang == "hi" && isCompactHeight -> 74.dp
                    lang == "hi" -> 84.dp
                    isCompactHeight -> 66.dp
                    else -> 76.dp
                }
                val powerCircleDp = if (isCompactHeight) 40.dp else 44.dp
                val powerReserveH = if (isCompactHeight) 68.dp else 74.dp
                val trayNameReserveH = if (isCompactHeight) 22.dp else 24.dp
                val gapsReserveH = if (isCompactHeight) 22.dp else 32.dp
                val chromeSum = topBarH + scoreBoxH + factReserveH + powerReserveH + trayNameReserveH + gapsReserveH
                val maxBoardByHeight = (availH - chromeSum) / 1.28f
                val boardDp = minOf(availW, 440.dp, maxOf(190.dp, maxBoardByHeight))
                val cellDp = boardDp / BOARD_SIZE
                val trayHeightDp = cellDp * (if (isCompactHeight) 2.10f else 2.22f)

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
                        comboGraceLeft = state.comboGraceLeft,
                        isDailyMode = state.isDailyMode,
                        lang = lang,
                        height = scoreBoxH,
                        scoreFontSize = scoreFont,
                        dailyLabel = vm.t("dailyMode"),
                        comboLabel = if (state.combo >= 1) vm.t("combo", state.combo) else ""
                    )

                    // Fact Strip (auto-expands vertically so facts never cut off)
                    FactStripBanner(
                        boardDp = boardDp,
                        minHeight = factMinH,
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
                            boardPreviewState = boardPreviewState,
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

                    // Power-ups Row (wrapContentHeight so Bomb/Swap/Undo names are never clipped)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PowerUpButton(
                            painter = painterResource(R.drawable.ic_bomb),
                            label = vm.upper(vm.t("bomb")),
                            count = state.powerUps.bomb,
                            isActive = state.bombMode,
                            onClick = { vm.onPowerUpClick(PowerUpType.BOMB) },
                            circleSize = powerCircleDp,
                            lang = lang,
                            testTag = "powerup_bomb"
                        )
                        PowerUpButton(
                            icon = Icons.Filled.Shuffle,
                            label = vm.upper(vm.t("swap")),
                            count = state.powerUps.swap,
                            isActive = false,
                            onClick = { vm.onPowerUpClick(PowerUpType.SWAP) },
                            circleSize = powerCircleDp,
                            lang = lang,
                            testTag = "powerup_swap"
                        )
                        PowerUpButton(
                            icon = Icons.Filled.Undo,
                            label = vm.upper(vm.t("undo")),
                            count = state.powerUps.undo,
                            isActive = false,
                            onClick = { vm.onPowerUpClick(PowerUpType.UNDO) },
                            circleSize = powerCircleDp,
                            lang = lang,
                            testTag = "powerup_undo"
                        )
                    }

                    // 3-Slot Piece Tray
                    Row(
                        modifier = Modifier
                            .width(boardDp)
                            .heightIn(min = trayHeightDp + 22.dp)
                            .wrapContentHeight(),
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
                                    .pointerInput(idx, piece?.id, state.bombMode, state.isGameOver, state.modal) {
                                        if (piece == null || state.bombMode || state.isGameOver || state.modal != com.example.game.ActiveModal.NONE) return@pointerInput
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            down.consume()
                                            vm.dismissDragHint()
                                            vm.sound.pick()
                                            vm.sound.buzz(6)

                                            val cellPx = boardSizePxRef[0] / BOARD_SIZE
                                            val pW = piece.cols * cellPx
                                            val pH = piece.rows * cellPx
                                            // Consistent target lift right from touch-down so snapping feels rock-steady & light
                                            val liftPx = pH / 2f + cellPx * 1.15f
                                            val slotCenterOffset = Offset(size.width / 2f, size.height / 2f)
                                            val topLeftBoard = boardTopLeftRootRef[0]

                                            var lastSnapKey = ""
                                            var lastValidTarget: Pair<Int, Int>? = null
                                            var lastLocalPos = down.position
                                            var movedEnough = false

                                            fun resolveValidTarget(pieceArg: Piece, fracRow: Float, fracCol: Float): Pair<Int, Int>? {
                                                val baseR = fracRow.roundToInt()
                                                val baseC = fracCol.roundToInt()
                                                if (vm.canPlace(pieceArg, baseR, baseC)) return baseR to baseC
                                                // Fast magnetic snap assist (squared distance — zero sqrt/hypot overhead)
                                                var bestDistSq = 0.48f * 0.48f
                                                var bestTarget: Pair<Int, Int>? = null
                                                for (dr in -1..1) {
                                                    for (dc in -1..1) {
                                                        if (dr == 0 && dc == 0) continue
                                                        val r = baseR + dr
                                                        val c = baseC + dc
                                                        val dy = fracRow - r
                                                        val dx = fracCol - c
                                                        val distSq = dy * dy + dx * dx
                                                        if (distSq < bestDistSq && vm.canPlace(pieceArg, r, c)) {
                                                            bestDistSq = distSq
                                                            bestTarget = r to c
                                                        }
                                                    }
                                                }
                                                return bestTarget
                                            }

                                            fun updateDragPointer(localOffset: Offset) {
                                                lastLocalPos = localOffset
                                                val rootPt = slotCentersRootRef[idx] + localOffset - slotCenterOffset
                                                dragPointerRootState.value = rootPt

                                                val fracCol = (rootPt.x - pW / 2f - topLeftBoard.x) / cellPx
                                                val fracRow = (rootPt.y - liftPx - pH / 2f - topLeftBoard.y) / cellPx
                                                val validTarget = resolveValidTarget(piece, fracRow, fracCol)
                                                val key = if (validTarget != null) "${validTarget.first},${validTarget.second}" else ""
                                                if (key != lastSnapKey) {
                                                    lastSnapKey = key
                                                    lastValidTarget = validTarget
                                                    if (validTarget != null) {
                                                        vm.sound.tick()
                                                        boardPreviewState.value = BoardDragPreview(
                                                            piece = piece,
                                                            targetRow = validTarget.first,
                                                            targetCol = validTarget.second,
                                                            clearedCells = vm.previewClearedCells(piece, validTarget.first, validTarget.second)
                                                        )
                                                    } else {
                                                        boardPreviewState.value = null
                                                    }
                                                }
                                            }

                                            flyBackState.value = null
                                            updateDragPointer(down.position)
                                            activeDragIdentityState.value = idx to piece

                                            // Zero-slop pointer loop: piece responds on the very first pixel & frame!
                                            var completed = false
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val change = event.changes.firstOrNull { it.id == down.id }
                                                if (change == null) {
                                                    completed = false
                                                    break
                                                }
                                                if (!change.pressed) {
                                                    change.consume()
                                                    updateDragPointer(change.position)
                                                    completed = true
                                                    break
                                                }
                                                if (change.position != lastLocalPos) {
                                                    val dx = change.position.x - down.position.x
                                                    val dy = change.position.y - down.position.y
                                                    if (dx * dx + dy * dy > 144f) movedEnough = true
                                                    change.consume()
                                                    updateDragPointer(change.position)
                                                }
                                            }

                                            val dropTarget = lastValidTarget
                                            val releaseRoot = dragPointerRootState.value
                                            activeDragIdentityState.value = null
                                            boardPreviewState.value = null

                                            if (completed && dropTarget != null) {
                                                vm.placePiece(idx, dropTarget.first, dropTarget.second)
                                            } else {
                                                if (movedEnough) {
                                                    vm.sound.bad()
                                                    vm.sound.buzz(14)
                                                }
                                                if (animEnabled) {
                                                    val fromCenter = Offset(releaseRoot.x, releaseRoot.y - liftPx)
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

        // GPU-translated Floating Dragged Piece Overlay (zero recomposition & zero Canvas redraw per finger move!)
        activeDragIdentity?.let { (_, piece) ->
            val cellPx = boardSizePxRef[0] / BOARD_SIZE
            val pW = piece.cols * cellPx
            val pH = piece.rows * cellPx
            val maxLiftPx = pH / 2f + cellPx * 1.15f
            val dragCellInfos = remember(piece.id) {
                piece.cells.map { (pr, pc) ->
                    Triple(
                        pr,
                        pc,
                        CellInfo(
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
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val pt = dragPointerRootState.value
                        val liftFrac = dragLiftAnim.value
                        val curScale = 0.90f + 0.10f * liftFrac
                        translationX = pt.x - pW / 2f
                        translationY = pt.y - maxLiftPx * liftFrac - pH / 2f
                        scaleX = curScale
                        scaleY = curScale
                    }
                    .size(
                        width = with(localDensity) { pW.toDp() },
                        height = with(localDensity) { pH.toDp() }
                    )
            ) {
                for ((pr, pc, cellInfo) in dragCellInfos) {
                    drawFlagCell(
                        x = pc * cellPx,
                        y = pr * cellPx,
                        size = cellPx,
                        cell = cellInfo
                    )
                }
            }
        }

        // Smooth fly-back piece overlay when dropped outside valid spot
        flyBackState.value?.let { fb ->
            val cellPx = boardSizePxRef[0] / BOARD_SIZE
            val pW = fb.piece.cols * cellPx
            val pH = fb.piece.rows * cellPx
            val fbCellInfos = remember(fb.piece.id) {
                fb.piece.cells.map { (pr, pc) ->
                    Triple(
                        pr,
                        pc,
                        CellInfo(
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
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val t = flyBackProgress.value
                        val cx = fb.fromCenterRoot.x + (fb.toCenterRoot.x - fb.fromCenterRoot.x) * t
                        val cy = fb.fromCenterRoot.y + (fb.toCenterRoot.y - fb.fromCenterRoot.y) * t
                        val sc = 1.0f + (fb.trayCellScale - 1.0f) * t
                        translationX = cx - pW / 2f
                        translationY = cy - pH / 2f
                        scaleX = sc
                        scaleY = sc
                        alpha = 1f - 0.12f * t
                    }
                    .size(
                        width = with(localDensity) { pW.toDp() },
                        height = with(localDensity) { pH.toDp() }
                    )
            ) {
                for ((pr, pc, cellInfo) in fbCellInfos) {
                    drawFlagCell(
                        x = pc * cellPx,
                        y = pr * cellPx,
                        size = cellPx,
                        cell = cellInfo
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
    comboGraceLeft: Int,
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

    val comboPop = remember { Animatable(1f) }
    LaunchedEffect(combo) {
        if (combo >= 1) {
            comboPop.snapTo(1.26f)
            comboPop.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
    }

    val effectiveScoreFont = if (score >= 10000) scoreFontSize * 0.84f else scoreFontSize

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (isDailyMode) {
                Text(
                    text = dailyLabel,
                    color = palette.goldText,
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = animatedScore.toString(),
            maxLines = 1,
            style = TextStyle(
                fontFamily = BungeeFontFamily,
                fontSize = effectiveScoreFont,
                color = palette.ink,
                shadow = Shadow(
                    color = palette.textShadow,
                    offset = Offset(0f, 6f),
                    blurRadius = 12f
                )
            ),
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .graphicsLayer {
                    val s = scorePop.value
                    scaleX = s
                    scaleY = s
                }
                .testTag("game_score_text")
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (combo >= 1) {
                val isUrgent = comboGraceLeft == 1
                val badgeBrush = if (isUrgent) {
                    Brush.verticalGradient(listOf(Color(0xFFFFB454), Color(0xFFFF6D3B)))
                } else {
                    Brush.verticalGradient(listOf(palette.gold, palette.gold2))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer {
                            val s = comboPop.value
                            scaleX = s
                            scaleY = s
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .background(badgeBrush)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("game_combo_badge")
                ) {
                    Text(
                        text = comboLabel,
                        color = Color(0xFF1A1200),
                        fontFamily = displayFontFor(lang),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        repeat(3) { idx ->
                            val lit = idx < comboGraceLeft
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (lit) Color(0xFF2B1A00)
                                        else Color(0xFF2B1A00).copy(alpha = 0.24f)
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FactStripBanner(
    boardDp: Dp,
    minHeight: Dp,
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
            .heightIn(min = minHeight)
            .wrapContentHeight()
            .graphicsLayer {
                val s = factPop.value
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(12.dp))
            .background(palette.glass)
            .border(1.dp, palette.line, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (countryIndex >= 0) {
            CountryFlagCanvas(
                countryIndex = countryIndex,
                modifier = Modifier.size(width = 36.dp, height = 24.dp),
                cornerRadiusDp = 4f
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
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
                    lineHeight = 15.sp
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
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
                    lineHeight = 15.sp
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
    boardPreviewState: State<BoardDragPreview?>,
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

        // Hover ghost preview + precomputed clearing line highlight (only redraws on grid cell change!)
        val preview = boardPreviewState.value
        if (preview != null) {
            for (packed in preview.clearedCells) {
                val r = packed / BOARD_SIZE
                val c = packed % BOARD_SIZE
                drawRoundRect(
                    color = palette.gold.copy(alpha = 0.36f),
                    topLeft = Offset(c * cellPx + 1f, r * cellPx + 1f),
                    size = Size(cellPx - 2f, cellPx - 2f),
                    cornerRadius = cellRadius
                )
            }
            for ((pr, pc) in preview.piece.cells) {
                drawFlagCell(
                    x = (preview.targetCol + pc) * cellPx,
                    y = (preview.targetRow + pr) * cellPx,
                    size = cellPx,
                    cell = CellInfo(
                        countryIndex = preview.piece.countryIndex,
                        colOffset = pc,
                        rowOffset = pr,
                        blockCols = preview.piece.cols,
                        blockRows = preview.piece.rows,
                        pieceId = preview.piece.id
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
    circleSize: Dp = 44.dp,
    lang: String,
    testTag: String
) {
    val palette = LocalCountryBlastPalette.current
    Column(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .widthIn(min = 68.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp, end = 6.dp)
                    .size(circleSize)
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
                    fontSize = 9.5.sp
                )
            }
        }
        Text(
            text = label,
            color = palette.ink,
            fontFamily = bodyFontFor(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}
