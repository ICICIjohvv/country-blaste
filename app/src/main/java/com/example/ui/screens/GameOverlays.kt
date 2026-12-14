package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AdPrompt
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.ui.components.GameButton
import com.example.ui.components.GameButtonStyle
import com.example.ui.theme.BungeeFontFamily
import com.example.ui.theme.LocalCountryBlastPalette
import com.example.ui.theme.bodyFontFor
import com.example.ui.theme.displayFontFor
import kotlinx.coroutines.delay

@Composable
fun OverlayCard(
    onDismiss: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    if (onDismiss != null) {
        BackHandler(onBack = onDismiss)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.overlay)
            .safeDrawingPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onDismiss?.invoke() }
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .heightIn(max = 680.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.panel)
                .border(1.dp, palette.line, RoundedCornerShape(20.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun PauseOverlay(vm: GameViewModel, lang: String) {
    val palette = LocalCountryBlastPalette.current
    OverlayCard(onDismiss = { vm.closeModal() }) {
        Text(
            text = vm.t("paused"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 26.sp
        )
        GameButton(
            text = vm.t("resumeBtn"),
            onClick = { vm.closeModal() },
            style = GameButtonStyle.GOLD,
            lang = lang,
            testTag = "pause_resume_button"
        )
        GameButton(
            text = vm.t("restart"),
            onClick = { vm.restartCurrentGame() },
            style = GameButtonStyle.PRIMARY,
            lang = lang,
            testTag = "pause_restart_button"
        )
        GameButton(
            text = vm.t("settings"),
            onClick = { vm.openModal(com.example.game.ActiveModal.SETTINGS) },
            style = GameButtonStyle.PRIMARY,
            lang = lang,
            testTag = "pause_settings_button"
        )
        GameButton(
            text = vm.t("home"),
            onClick = { vm.goHome() },
            style = GameButtonStyle.GHOST,
            lang = lang,
            testTag = "pause_home_button"
        )
    }
}

@Composable
fun GameOverOverlay(
    state: GameUiState,
    vm: GameViewModel,
    onOpenShare: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    val lang = state.settings.lang
    val best = if (state.isDailyMode) state.dailyBestScore else state.bestScore
    OverlayCard {
        Text(
            text = vm.t("gameOver"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 26.sp
        )
        Text(
            text = state.score.toString(),
            color = palette.ink,
            fontFamily = BungeeFontFamily,
            fontSize = 52.sp
        )
        if (state.isNewBestOnGameOver) {
            Text(
                text = vm.t("newBest"),
                color = palette.ok,
                fontFamily = displayFontFor(lang),
                fontSize = 14.sp
            )
        }
        Text(
            text = vm.t("bestIs", best),
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontSize = 13.sp
        )
        if (!state.isRevived) {
            GameButton(
                text = vm.t("cont"),
                subtitle = vm.t("contSub"),
                onClick = { vm.requestRevive() },
                style = GameButtonStyle.GREEN,
                lang = lang,
                testTag = "gameover_continue_button"
            )
        }
        GameButton(
            text = vm.t("again"),
            onClick = { vm.playAgainFromGameOver() },
            style = GameButtonStyle.GOLD,
            lang = lang,
            testTag = "gameover_again_button"
        )
        GameButton(
            text = vm.t("share"),
            onClick = onOpenShare,
            style = GameButtonStyle.PRIMARY,
            lang = lang,
            testTag = "gameover_share_button"
        )
        GameButton(
            text = vm.t("home"),
            onClick = { vm.goHome() },
            style = GameButtonStyle.GHOST,
            lang = lang,
            testTag = "gameover_home_button"
        )
    }
}

@Composable
fun HowToPlayOverlay(vm: GameViewModel, lang: String) {
    val palette = LocalCountryBlastPalette.current
    OverlayCard(onDismiss = { vm.closeModal() }) {
        Text(
            text = vm.t("howTitle"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 24.sp
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("how1", "how2", "how3", "how4", "how5").forEachIndexed { idx, key ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${idx + 1}.",
                        color = palette.goldText,
                        fontFamily = bodyFontFor(lang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = vm.t(key),
                        color = palette.ink,
                        fontFamily = bodyFontFor(lang),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
        GameButton(
            text = vm.t("gotIt"),
            onClick = { vm.closeModal() },
            style = GameButtonStyle.GOLD,
            lang = lang,
            testTag = "how_gotit_button"
        )
    }
}

@Composable
fun AdOverlay(prompt: AdPrompt, vm: GameViewModel, lang: String) {
    val palette = LocalCountryBlastPalette.current
    var playing by remember(prompt) { mutableStateOf(!prompt.isRewarded) }
    var secsLeft by remember(prompt) { mutableIntStateOf(prompt.seconds) }

    LaunchedEffect(prompt, playing) {
        if (playing) {
            secsLeft = prompt.seconds
            while (secsLeft > 0) {
                delay(1000L)
                secsLeft--
            }
        }
    }

    OverlayCard {
        Text(
            text = prompt.tag,
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.4.sp
        )
        Text(
            text = prompt.title,
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = prompt.note,
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        if (playing) {
            Text(
                text = if (secsLeft > 0) secsLeft.toString() else "✓",
                color = palette.ink,
                fontFamily = BungeeFontFamily,
                fontSize = 48.sp
            )
            GameButton(
                text = when {
                    secsLeft > 0 -> vm.t("adPlaying")
                    prompt.isRewarded -> vm.t("claim")
                    else -> vm.t("close")
                },
                enabled = secsLeft <= 0,
                onClick = { vm.finishAd(true) },
                style = GameButtonStyle.GREEN,
                lang = lang,
                testTag = "ad_claim_button"
            )
            if (prompt.isRewarded && secsLeft > 0) {
                GameButton(
                    text = vm.t("skipNoReward"),
                    onClick = { vm.finishAd(false) },
                    style = GameButtonStyle.GHOST,
                    lang = lang
                )
            }
        } else {
            GameButton(
                text = vm.t("watch"),
                onClick = { playing = true },
                style = GameButtonStyle.GREEN,
                lang = lang,
                testTag = "ad_watch_button"
            )
            GameButton(
                text = vm.t("noThanks"),
                onClick = { vm.finishAd(false) },
                style = GameButtonStyle.GHOST,
                lang = lang
            )
        }
    }
}

@Composable
fun ConsentOverlay(
    vm: GameViewModel,
    lang: String,
    onOpenPrivacy: () -> Unit
) {
    val palette = LocalCountryBlastPalette.current
    OverlayCard {
        Text(
            text = vm.t("consentTitle"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 23.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = vm.t("consentBody"),
            color = palette.ink,
            fontFamily = bodyFontFor(lang),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )
        GameButton(
            text = vm.t("consentAll"),
            onClick = { vm.setConsent("all") },
            style = GameButtonStyle.GOLD,
            lang = lang,
            testTag = "consent_all_button"
        )
        GameButton(
            text = vm.t("consentLim"),
            onClick = { vm.setConsent("limited") },
            style = GameButtonStyle.PRIMARY,
            lang = lang,
            testTag = "consent_limited_button"
        )
        GameButton(
            text = vm.t("privPolicy"),
            onClick = onOpenPrivacy,
            style = GameButtonStyle.GHOST,
            lang = lang
        )
        Text(
            text = vm.t("consentNote"),
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PrivacyOverlay(vm: GameViewModel, lang: String) {
    val palette = LocalCountryBlastPalette.current
    OverlayCard(onDismiss = { vm.closeModal() }) {
        Text(
            text = vm.t("privTitle"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 24.sp
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                vm.t("priv1"),
                vm.t("priv2"),
                vm.t("priv3"),
                vm.t("priv4"),
                vm.t("priv5", "support@countryblast.app")
            ).forEach { para ->
                Text(
                    text = para,
                    color = palette.ink,
                    fontFamily = bodyFontFor(lang),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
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
fun ShareOverlay(vm: GameViewModel, lang: String) {
    val palette = LocalCountryBlastPalette.current
    val context = LocalContext.current
    val shareMessage = remember(lang) { vm.buildShareMessage() }
    var copied by remember { mutableStateOf(false) }

    OverlayCard(onDismiss = { vm.closeModal() }) {
        Text(
            text = vm.t("shareTitle"),
            color = palette.goldText,
            fontFamily = displayFontFor(lang),
            fontSize = 24.sp
        )
        Text(
            text = vm.t("shareSub"),
            color = palette.mute,
            fontFamily = bodyFontFor(lang),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.glass)
                .border(1.dp, palette.line, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = shareMessage,
                color = palette.ink,
                fontFamily = bodyFontFor(lang),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
        GameButton(
            text = vm.t("shWa"),
            onClick = {
                vm.recordShareReward()
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=${Uri.encode(shareMessage)}"))
                try {
                    context.startActivity(intent)
                } catch (_: Exception) {
                    val fallback = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareMessage)
                    }
                    context.startActivity(Intent.createChooser(fallback, vm.t("shareTitle")))
                }
            },
            style = GameButtonStyle.GREEN,
            lang = lang,
            testTag = "share_whatsapp_button"
        )
        GameButton(
            text = if (copied) vm.t("shCopied") else vm.t("shCopy"),
            onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Country Blast", shareMessage))
                copied = true
                vm.recordShareReward()
            },
            style = GameButtonStyle.PRIMARY,
            lang = lang,
            testTag = "share_copy_button"
        )
        GameButton(
            text = vm.t("shMore"),
            onClick = {
                vm.recordShareReward()
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                }
                context.startActivity(Intent.createChooser(sendIntent, vm.t("shareTitle")))
            },
            style = GameButtonStyle.PRIMARY,
            lang = lang,
            testTag = "share_more_button"
        )
        GameButton(
            text = vm.t("close"),
            onClick = { vm.closeModal() },
            style = GameButtonStyle.GHOST,
            lang = lang
        )
    }
}
