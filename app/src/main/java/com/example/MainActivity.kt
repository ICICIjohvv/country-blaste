package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.ActiveModal
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.ui.components.AnimatedGameBackground
import com.example.ui.screens.AchievementsOverlay
import com.example.ui.screens.AdOverlay
import com.example.ui.screens.ConsentOverlay
import com.example.ui.screens.GameOverOverlay
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayOverlay
import com.example.ui.screens.PassportOverlay
import com.example.ui.screens.PauseOverlay
import com.example.ui.screens.PrivacyOverlay
import com.example.ui.screens.QuizOverlay
import com.example.ui.screens.SettingsOverlay
import com.example.ui.screens.ShareOverlay
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CountryBlastTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CountryBlastApp()
        }
    }
}

@Composable
fun CountryBlastApp(vm: GameViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val lang = state.settings.lang
    val isDark = when (state.settings.themeMode) {
        ThemeMode.AUTO -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> vm.onAppPause()
                Lifecycle.Event.ON_RESUME -> vm.onAppResume()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (state.screen == AppScreen.GAME && state.modal == ActiveModal.NONE && !state.isGameOver) {
        BackHandler {
            vm.openModal(ActiveModal.PAUSE)
        }
    }

    CountryBlastTheme(
        themeMode = state.settings.themeMode,
        scene = state.settings.scene,
        lang = lang
    ) {
        val modalOpen = state.modal != ActiveModal.NONE
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedGameBackground(
                scene = state.settings.scene,
                animationsEnabled = state.settings.animationsEnabled,
                pauseMotion = modalOpen
            )

            when (state.screen) {
                AppScreen.SPLASH -> {
                    SplashScreen(
                        tapPlayLabel = vm.t("tapPlay"),
                        lang = lang,
                        onTapPlay = { vm.onSplashPlayTapped() }
                    )
                }
                AppScreen.HOME -> {
                    HomeScreen(
                        state = state,
                        pauseMotion = modalOpen,
                        t = { k, args -> vm.t(k, *args) },
                        onPlay = { vm.startNewGame(daily = false) },
                        onResume = { vm.resumeSavedGame() },
                        onDailyBlast = { vm.startNewGame(daily = true) },
                        onDailyQuiz = { vm.openDailyQuiz() },
                        onAchievements = { vm.openModal(ActiveModal.ACHIEVEMENTS) },
                        onInvite = { vm.openModal(ActiveModal.SHARE) },
                        onPassport = { vm.openModal(ActiveModal.PASSPORT) },
                        onSettings = { vm.openModal(ActiveModal.SETTINGS) },
                        onHowToPlay = { vm.openModal(ActiveModal.HOW_TO_PLAY) }
                    )
                }
                AppScreen.GAME -> {
                    GameScreen(
                        state = state,
                        vm = vm,
                        onPause = { vm.openModal(ActiveModal.PAUSE) },
                        onSettings = { vm.openModal(ActiveModal.SETTINGS) }
                    )
                }
            }

            when (state.modal) {
                ActiveModal.NONE -> {}
                ActiveModal.PAUSE -> PauseOverlay(vm = vm, lang = lang)
                ActiveModal.SETTINGS -> SettingsOverlay(state = state, vm = vm, onDone = { vm.closeModal() })
                ActiveModal.HOW_TO_PLAY -> HowToPlayOverlay(vm = vm, lang = lang)
                ActiveModal.PASSPORT -> PassportOverlay(state = state, vm = vm)
                ActiveModal.GAME_OVER -> GameOverOverlay(
                    state = state,
                    vm = vm,
                    onOpenShare = { vm.openModal(ActiveModal.SHARE) }
                )
                ActiveModal.ACHIEVEMENTS -> AchievementsOverlay(state = state, vm = vm)
                ActiveModal.SHARE -> ShareOverlay(vm = vm, lang = lang)
                ActiveModal.CONSENT -> ConsentOverlay(
                    vm = vm,
                    lang = lang,
                    onOpenPrivacy = { vm.openModal(ActiveModal.PRIVACY) }
                )
                ActiveModal.PRIVACY -> PrivacyOverlay(vm = vm, lang = lang)
                ActiveModal.QUIZ -> QuizOverlay(state = state, vm = vm)
                ActiveModal.AD -> state.adPrompt?.let { prompt ->
                    AdOverlay(prompt = prompt, vm = vm, lang = lang)
                }
            }
        }
    }
}
