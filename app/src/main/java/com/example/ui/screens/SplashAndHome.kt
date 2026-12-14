package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CountryCatalog
import com.example.game.ACHIEVEMENTS
import com.example.game.CellInfo
import com.example.game.GameUiState
import com.example.ui.components.AdBannerBar
import com.example.ui.components.CountryBlastLogo
import com.example.ui.components.GameButton
import com.example.ui.components.GameButtonStyle
import com.example.ui.components.RoundIconButton
import com.example.ui.components.drawFlagCell
import com.example.ui.theme.LocalCountryBlastPalette
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    tapPlayLabel: String,
    lang: String,
    onTapPlay: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    var loaded by remember { mutableStateOf(false) }
    var progressTarget by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        progressTarget = 1f
        delay(850L)
        loaded = true
    }

    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseState = pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.032f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 360.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SplashFlagStrip()
            CountryBlastLogo(fontSize = 46.sp)
            if (!loaded) {
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.line)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(10.dp)
                            .background(Brush.horizontalGradient(listOf(palette.gold, palette.gold2)))
                    )
                }
            } else {
                GameButton(
                    text = tapPlayLabel,
                    onClick = onTapPlay,
                    style = GameButtonStyle.GOLD,
                    fontSize = 22.sp,
                    lang = lang,
                    padding = PaddingValues(vertical = 18.dp, horizontal = 20.dp),
                    modifier = Modifier.graphicsLayer {
                        val s = pulseState.value
                        scaleX = s
                        scaleY = s
                    },
                    testTag = "splash_play_button"
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    state: GameUiState,
    pauseMotion: Boolean = false,
    t: (String, Array<out Any?>) -> String,
    onPlay: () -> Unit,
    onResume: () -> Unit,
    onDailyBlast: () -> Unit,
    onDailyQuiz: () -> Unit,
    onAchievements: () -> Unit,
    onInvite: () -> Unit,
    onPassport: () -> Unit,
    onSettings: () -> Unit,
    onHowToPlay: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    val lang = state.settings.lang
    val anim = state.settings.animationsEnabled && !pauseMotion

    val playScaleState: State<Float> = if (anim) {
        val pulseTransition = rememberInfiniteTransition(label = "home_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.028f,
            animationSpec = infiniteRepeatable(tween(1350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "home_play_scale"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CountryBlastLogo(fontSize = 42.sp)

                FlagMarqueeRows(animationsEnabled = anim)

                Text(
                    text = t("tag", emptyArray()),
                    color = palette.mute,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )

                GameButton(
                    text = t("play", emptyArray()),
                    onClick = onPlay,
                    style = GameButtonStyle.GOLD,
                    fontSize = 26.sp,
                    lang = lang,
                    padding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.graphicsLayer {
                        val s = playScaleState.value
                        scaleX = s
                        scaleY = s
                    },
                    testTag = "home_play_button"
                )

                if (state.canResume && !state.isGameOver) {
                    GameButton(
                        text = t("resume", emptyArray()),
                        onClick = onResume,
                        style = GameButtonStyle.GHOST,
                        fontSize = 15.sp,
                        lang = lang,
                        padding = PaddingValues(vertical = 12.dp),
                        testTag = "home_resume_button"
                    )
                }

                // Streak badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.glass)
                        .border(1.dp, palette.line, RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = palette.goldText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.streakDays > 0) t("streakN", arrayOf(state.streakDays))
                        else t("streakStart", emptyArray()),
                        color = palette.goldText,
                        fontFamily = bodyFontFor(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // 2x2 Action Tiles + Wide Passport Tile
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeActionTile(
                            icon = Icons.Filled.CalendarMonth,
                            title = t("daily", emptyArray()),
                            subtitle = if (state.dailyBestScore > 0) {
                                t("dailyBest", arrayOf(state.dailyBestScore))
                            } else {
                                t("dailySub", emptyArray())
                            },
                            lang = lang,
                            onClick = onDailyBlast,
                            modifier = Modifier.weight(1f),
                            testTag = "tile_daily_blast"
                        )
                        HomeActionTile(
                            icon = Icons.Filled.HelpOutline,
                            title = t("quiz", emptyArray()),
                            subtitle = if (state.dailyQuizResult != null) {
                                t("quizDoneSub", arrayOf(state.dailyQuizResult))
                            } else {
                                t("quizSub", emptyArray())
                            },
                            lang = lang,
                            onClick = onDailyQuiz,
                            modifier = Modifier.weight(1f),
                            testTag = "tile_daily_quiz"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeActionTile(
                            icon = Icons.Filled.EmojiEvents,
                            title = t("achievements", emptyArray()),
                            subtitle = t("achSub", arrayOf(state.unlockedAchievements.size, ACHIEVEMENTS.size)),
                            lang = lang,
                            onClick = onAchievements,
                            modifier = Modifier.weight(1f),
                            testTag = "tile_achievements"
                        )
                        HomeActionTile(
                            icon = Icons.Filled.Share,
                            title = t("invite", emptyArray()),
                            subtitle = t("inviteSub", emptyArray()),
                            lang = lang,
                            onClick = onInvite,
                            modifier = Modifier.weight(1f),
                            testTag = "tile_invite"
                        )
                    }
                    // Wide Passport tile
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tile_passport")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.glass)
                            .border(1.dp, palette.line, RoundedCornerShape(16.dp))
                            .clickable(onClick = onPassport)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = null,
                            tint = palette.goldText,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = t("passport", emptyArray()),
                                color = palette.ink,
                                fontFamily = displayFontFor(lang),
                                fontWeight = if (lang == "hi") FontWeight.ExtraBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                            Text(
                                text = t("passSub", arrayOf(state.unlockedPassport.size, CountryCatalog.countries.size)),
                                color = palette.mute,
                                fontFamily = bodyFontFor(lang),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Footer buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoundIconButton(
                        icon = Icons.Filled.Settings,
                        contentDescription = t("settings", emptyArray()),
                        onClick = onSettings,
                        testTag = "home_settings_button"
                    )
                    RoundIconButton(
                        icon = Icons.Filled.Info,
                        contentDescription = t("howTitle", emptyArray()),
                        onClick = onHowToPlay,
                        testTag = "home_how_button"
                    )
                }
            }
        }
        AdBannerBar(
            adLabel = t("adLabel", emptyArray()),
            bannerText = t("banner", emptyArray())
        )
    }
}

@Composable
private fun HomeActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    lang: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val palette = LocalCountryBlastPalette.current
    Column(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.glass)
            .border(1.dp, palette.line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.goldText,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = title,
            color = palette.ink,
            fontFamily = displayFontFor(lang),
            fontWeight = if (lang == "hi") FontWeight.ExtraBold else FontWeight.Normal,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FlagMarqueeRows(animationsEnabled: Boolean) {
    val scrollState: State<Float> = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "marquee")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                // Calm 240s loop across 194 flags (~0.8 flags/sec) so they glide gently instead of spinning fast.
                animation = tween(durationMillis = 240_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "marquee_scroll"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val total = CountryCatalog.countries.size
    val dummyCells = remember(total) {
        List(total) { idx -> CellInfo(idx, 0, 0, 1, 1, 0) }
    }

    // Read scrollState inside Canvas draw block so HomeScreen never recomposes per frame.
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        val phase = scrollState.value
        val tileSize = 30.dp.toPx()
        val gap = 6.dp.toPx()
        val rowGap = 6.dp.toPx()
        val step = tileSize + gap
        val loopWidth = total * step
        val visibleCount = (size.width / step).toInt() + 3

        // Row 1 (gentle left drift)
        val offset1 = -(phase * loopWidth)
        val startIdx1 = ((-offset1) / step).toInt()
        for (i in 0..visibleCount) {
            val idx = ((startIdx1 + i) % total + total) % total
            val x = offset1 + (startIdx1 + i) * step
            if (x + tileSize >= 0f && x <= size.width) {
                drawFlagCell(x, 0f, tileSize, dummyCells[idx])
            }
        }

        // Row 2 (gentle right drift)
        val y2 = tileSize + rowGap
        val offset2 = -((1f - phase) * loopWidth)
        val startIdx2 = ((-offset2) / step).toInt()
        for (i in 0..visibleCount) {
            val idx = total - 1 - (((startIdx2 + i) % total + total) % total)
            val x = offset2 + (startIdx2 + i) * step
            if (x + tileSize >= 0f && x <= size.width) {
                drawFlagCell(x, y2, tileSize, dummyCells[idx])
            }
        }
    }
}

@Composable
private fun SplashFlagStrip() {
    val indices = remember { listOf(0, 1, 2, 5, 6, 7) }
    val cells = remember(indices) { indices.map { CellInfo(it, 0, 0, 1, 1, 0) } }
    val transition = rememberInfiniteTransition(label = "splash_strip")
    val waveState = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * kotlin.math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "strip_wave"
    )
    Canvas(
        modifier = Modifier
            .width(216.dp)
            .height(42.dp)
    ) {
        val tile = 28.dp.toPx()
        val gap = (size.width - tile * cells.size) / (cells.size - 1).coerceAtLeast(1)
        val baseY = (size.height - tile) * 0.55f
        val amp = 4.dp.toPx()
        val phase = waveState.value
        for (i in cells.indices) {
            val dy = kotlin.math.sin(phase + i * 0.7f) * amp
            drawFlagCell(i * (tile + gap), baseY + dy, tile, cells[i])
        }
    }
}
