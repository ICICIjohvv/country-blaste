package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CountryCatalog
import com.example.data.CountryTranslations
import com.example.game.ACHIEVEMENTS
import com.example.game.ActiveModal
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.QuizType
import com.example.ui.components.CountryFlagCanvas
import com.example.ui.components.GameButton
import com.example.ui.components.GameButtonStyle
import com.example.ui.theme.BackgroundScene
import com.example.ui.theme.BungeeFontFamily
import com.example.ui.theme.LocalCountryBlastPalette
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsOverlay(
    state: GameUiState,
    vm: GameViewModel,
    onDone: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    val s = state.settings
    val lang = s.lang

    OverlayCard(onDismiss = onDone) {
        Text(
            text = vm.t("settings"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 26.sp
        )

        SettingSwitchRow(vm.t("sfx"), null, s.soundEnabled, lang) { vm.toggleSetting("snd") }
        SettingSwitchRow(vm.t("voice"), vm.t("voiceSub"), s.voiceEnabled, lang) { vm.toggleSetting("voice") }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Row(
                modifier = Modifier
                    .testTag("test_voice_button")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.glass)
                    .border(1.dp, palette.gold.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                    .clickable { vm.testAnnouncerVoice() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = vm.t("voiceTest"),
                    tint = palette.goldText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = vm.t("voiceTest"),
                    color = palette.goldText,
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
        SettingSwitchRow(vm.t("vib"), null, s.vibrationEnabled, lang) { vm.toggleSetting("vib") }
        SettingSwitchRow(vm.t("music"), null, s.musicEnabled, lang) { vm.toggleSetting("music") }
        SettingSwitchRow(vm.t("anim"), vm.t("animSub"), s.animationsEnabled, lang) { vm.toggleSetting("anim") }

        // Theme selector
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(vm.t("theme"), color = palette.ink, fontFamily = bodyFontFor(lang), fontWeight = FontWeight.Medium, fontSize = 15.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ThemeMode.AUTO to vm.t("themeAuto"),
                    ThemeMode.DARK to vm.t("themeDark"),
                    ThemeMode.LIGHT to vm.t("themeLight")
                ).forEach { (mode, label) ->
                    SettingChip(label = label, selected = s.themeMode == mode, lang = lang) {
                        vm.setThemeMode(mode)
                    }
                }
            }
        }

        // Background selector
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(vm.t("background"), color = palette.ink, fontFamily = bodyFontFor(lang), fontWeight = FontWeight.Medium, fontSize = 15.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(BackgroundScene.SPACE, vm.t("scSpace"), listOf(Color(0xFF1D2B80), Color(0xFF7A5CFF))),
                    Triple(BackgroundScene.CANDY, vm.t("scCandy"), listOf(Color(0xFFFF6FB5), Color(0xFFA58BFF))),
                    Triple(BackgroundScene.OCEAN, vm.t("scOcean"), listOf(Color(0xFF0A7FB0), Color(0xFF37E0C8))),
                    Triple(BackgroundScene.NEON, vm.t("scNeon"), listOf(Color(0xFFFF2BD6), Color(0xFF00E5FF))),
                    Triple(BackgroundScene.SAKURA, vm.t("scSakura"), listOf(Color(0xFFFFB7D1), Color(0xFFB8407E))),
                    Triple(BackgroundScene.FOREST, vm.t("scForest"), listOf(Color(0xFF6FCF5A), Color(0xFF0E7A4B)))
                ).forEach { (sc, label, dotCols) ->
                    SettingChip(label = label, selected = s.scene == sc, dotColors = dotCols, lang = lang) {
                        vm.setBackgroundScene(sc)
                    }
                }
            }
        }

        // Language selector
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(vm.t("language"), color = palette.ink, fontFamily = bodyFontFor(lang), fontWeight = FontWeight.Medium, fontSize = 15.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "en" to "English",
                    "hi" to "हिन्दी",
                    "es" to "Español",
                    "fr" to "Français"
                ).forEach { (code, label) ->
                    SettingChip(label = label, selected = s.lang == code, lang = lang) {
                        vm.setLanguage(code)
                    }
                }
            }
        }

        // Ad Choice & Privacy (kept in Settings only — no startup popup)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(vm.t("adChoice"), color = palette.ink, fontFamily = bodyFontFor(lang), fontWeight = FontWeight.Medium, fontSize = 15.sp)
            val currentConsent = state.consentGiven ?: "limited"
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingChip(
                    label = vm.t("consentLim"),
                    selected = currentConsent == "limited",
                    lang = lang
                ) {
                    vm.setConsent("limited")
                }
                SettingChip(
                    label = vm.t("consentAll"),
                    selected = currentConsent == "all",
                    lang = lang
                ) {
                    vm.setConsent("all")
                }
            }
            Text(
                text = vm.t("consentBody"),
                color = palette.mute,
                fontFamily = bodyFontFor(lang),
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(vm.t("privacy"), color = palette.ink, fontFamily = bodyFontFor(lang), fontWeight = FontWeight.Medium, fontSize = 15.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingChip(label = vm.t("privPolicy"), selected = false, lang = lang) {
                    vm.openModal(ActiveModal.PRIVACY)
                }
            }
        }

        GameButton(
            text = vm.t("done"),
            onClick = onDone,
            style = GameButtonStyle.GOLD,
            lang = lang,
            testTag = "settings_done_button"
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    lang: String,
    onToggle: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    val density = LocalDensity.current
    val thumbPx by animateFloatAsState(
        targetValue = with(density) { (if (checked) 25.dp else 4.dp).toPx() },
        label = "sw_thumb"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                color = palette.ink,
                fontFamily = bodyFontFor(lang),
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.mute,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (checked) palette.ok else palette.switchOff)
                .border(1.dp, palette.line, RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { translationX = thumbPx }
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun SettingChip(
    label: String,
    selected: Boolean,
    lang: String,
    dotColors: List<Color>? = null,
    onClick: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    val bgBrush = if (selected) {
        Brush.verticalGradient(listOf(palette.gold, palette.gold2))
    } else {
        Brush.verticalGradient(listOf(palette.glass, palette.glass))
    }
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .background(bgBrush)
            .border(1.dp, if (selected) Color(0xFFFFE08A) else palette.line, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (dotColors != null) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(dotColors))
                    .border(1.dp, palette.line, CircleShape)
            )
        }
        Text(
            text = label,
            color = if (selected) Color(0xFF1A1200) else palette.ink,
            fontFamily = bodyFontFor(lang),
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

@Composable
fun PassportOverlay(state: GameUiState, vm: GameViewModel) {
    val palette = LocalCountryBlastPalette.current
    val lang = state.settings.lang
    val total = CountryCatalog.countries.size
    val nextMilestone = vm.nextPassportMilestone(state.unlockedPassport.size)
    var selectedCountry by remember { mutableIntStateOf(-1) }

    OverlayCard(onDismiss = { vm.closeModal() }) {
        Text(
            text = vm.t("passTitle"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 26.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = vm.t("passSub", state.unlockedPassport.size, total),
                color = palette.mute,
                fontFamily = bodyFontFor(lang),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.gold.copy(alpha = 0.16f))
                    .border(1.dp, palette.gold.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "★ ${state.unlockedPassport.size}/$nextMilestone",
                    color = palette.goldText,
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(palette.line)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((state.unlockedPassport.size.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f))
                    .height(8.dp)
                    .background(Brush.horizontalGradient(listOf(palette.gold, palette.gold2)))
            )
        }
        Text(
            text = vm.t("stats", state.totalGames, state.bestScore, state.totalLines),
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontSize = 12.sp
        )

        // Detail card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.glass)
                .border(1.dp, palette.line, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            when {
                selectedCountry < 0 -> Text(
                    text = vm.t("passTap"),
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 13.sp
                )
                selectedCountry in state.unlockedPassport -> Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = vm.countryName(selectedCountry),
                        color = palette.goldText,
                        fontFamily = bodyFontFor(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${vm.t("capitalLbl")}: ${vm.countryCapital(selectedCountry)}",
                        color = palette.ink,
                        fontFamily = bodyFontFor(lang),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    Text(
                        text = vm.countryFact(selectedCountry),
                        color = palette.ink,
                        fontFamily = bodyFontFor(lang),
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    )
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("???", color = palette.ink, fontFamily = bodyFontFor(lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(vm.t("passLocked"), color = palette.mute, fontFamily = bodyFontFor(lang), fontSize = 13.sp)
                }
            }
        }

        // Lazy 6-column flag grid (fast on low-end phones; keeps detail card visible above)
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(6),
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(
                count = CountryCatalog.countries.size,
                key = { idx -> CountryCatalog.countries[idx].index }
            ) { idx ->
                val country = CountryCatalog.countries[idx]
                val unlocked = country.index in state.unlockedPassport
                val isSelected = country.index == selectedCountry
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) palette.gold else palette.line,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedCountry = country.index },
                    contentAlignment = Alignment.Center
                ) {
                    CountryFlagCanvas(
                        countryIndex = country.index,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (unlocked) 1f else 0.25f),
                        isTileCell = true
                    )
                    if (!unlocked) {
                        Text(
                            text = "?",
                            color = Color.White,
                            fontFamily = BungeeFontFamily,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        GameButton(
            text = vm.t("done"),
            onClick = { vm.closeModal() },
            style = GameButtonStyle.GOLD,
            lang = lang,
            testTag = "passport_done_button"
        )
    }
}

@Composable
fun AchievementsOverlay(state: GameUiState, vm: GameViewModel) {
    val palette = LocalCountryBlastPalette.current
    val lang = state.settings.lang

    OverlayCard(onDismiss = { vm.closeModal() }) {
        Text(
            text = vm.t("achTitle"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 26.sp
        )
        Text(
            text = vm.t("achSub", state.unlockedAchievements.size, ACHIEVEMENTS.size),
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ACHIEVEMENTS.forEach { def ->
                val unlocked = def.id in state.unlockedAchievements
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (unlocked) 1f else 0.62f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.glass)
                        .border(1.dp, palette.line, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) palette.gold else Color.Transparent)
                            .border(2.dp, if (unlocked) palette.gold else palette.line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color(0xFF3A2500),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = vm.t("achD_${def.type}", def.target),
                        color = palette.ink,
                        fontFamily = bodyFontFor(lang),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
        GameButton(
            text = vm.t("done"),
            onClick = { vm.closeModal() },
            style = GameButtonStyle.GOLD,
            lang = lang
        )
    }
}

@Composable
fun QuizOverlay(state: GameUiState, vm: GameViewModel) {
    val palette = LocalCountryBlastPalette.current
    val lang = state.settings.lang
    val qz = state.quizState ?: return

    OverlayCard(onDismiss = { vm.closeModal() }) {
        when {
            qz.alreadyPlayed -> {
                Text(
                    text = vm.t("already"),
                    color = palette.goldText,
                    fontFamily = displayFontFor(lang),
                    fontSize = 24.sp
                )
                Text(
                    text = vm.t("alreadyTxt", qz.correctCount),
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
            qz.completed -> {
                Text(
                    text = vm.t("complete"),
                    color = palette.goldText,
                    fontFamily = displayFontFor(lang),
                    fontSize = 24.sp
                )
                Text(
                    text = vm.t("youGot", qz.correctCount),
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = if (qz.rewardLabels.isNotEmpty()) {
                        vm.t("rewardIs", qz.rewardLabels.joinToString(", "))
                    } else {
                        vm.t("noReward")
                    },
                    color = palette.mute,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
            else -> {
                val q = qz.questions[qz.currentIndex]
                Text(
                    text = vm.t("qOf", qz.currentIndex + 1),
                    color = palette.mute,
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp
                )
                if (q.type == QuizType.FLAG) {
                    CountryFlagCanvas(
                        countryIndex = q.countryIndex,
                        modifier = Modifier.size(width = 150.dp, height = 100.dp),
                        cornerRadiusDp = 10f
                    )
                }
                val promptText = when (q.type) {
                    QuizType.FLAG -> vm.t("qFlag")
                    QuizType.CAPITAL -> vm.t("qCap", CountryTranslations.name(lang, q.countryIndex))
                    QuizType.COUNTRY -> vm.t("qCountry", CountryTranslations.capital(lang, q.countryIndex))
                    QuizType.CONTINENT -> vm.t("qCont", CountryTranslations.name(lang, q.countryIndex))
                    QuizType.CURRENCY -> vm.t("qCur", CountryTranslations.name(lang, q.countryIndex))
                }
                Text(
                    text = promptText,
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                val optionCount = if (q.type == QuizType.CURRENCY) q.optionsString.size else q.optionsInt.size
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (idx in 0 until optionCount) {
                        val label = when (q.type) {
                            QuizType.CAPITAL -> CountryTranslations.capital(lang, q.optionsInt[idx])
                            QuizType.CONTINENT -> vm.t("ct${q.optionsInt[idx]}")
                            QuizType.CURRENCY -> q.optionsString[idx]
                            else -> CountryTranslations.name(lang, q.optionsInt[idx])
                        }
                        val isCorrectOpt = if (q.type == QuizType.CURRENCY) {
                            q.optionsString[idx] == q.answerString
                        } else {
                            q.optionsInt[idx] == q.answerIndex
                        }
                        val answered = qz.selectedOptionIdx != null
                        val bg = when {
                            answered && isCorrectOpt -> palette.ok
                            answered && qz.selectedOptionIdx == idx && !isCorrectOpt -> palette.hot
                            else -> palette.panel2
                        }
                        val fg = when {
                            answered && isCorrectOpt -> Color(0xFF03281A)
                            answered && qz.selectedOptionIdx == idx && !isCorrectOpt -> Color.White
                            else -> palette.ink
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(1.dp, palette.line, RoundedCornerShape(12.dp))
                                .clickable(enabled = !answered) { vm.answerQuizOption(idx) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = fg,
                                fontFamily = bodyFontFor(lang),
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (qz.feedback.isNotBlank()) {
                    Text(
                        text = qz.feedback,
                        color = palette.mute,
                        fontFamily = bodyFontFor(lang),
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp
                    )
                    GameButton(
                        text = if (qz.currentIndex < qz.questions.size - 1) vm.t("next") else vm.t("seeReward"),
                        onClick = { vm.nextQuizStep() },
                        style = GameButtonStyle.GOLD,
                        lang = lang,
                        testTag = "quiz_next_button"
                    )
                }
            }
        }

        GameButton(
            text = vm.t("close"),
            onClick = { vm.closeModal() },
            style = GameButtonStyle.GHOST,
            lang = lang
        )
    }
}
