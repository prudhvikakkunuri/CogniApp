package com.cogniapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.cogniapp.audio.CogniAudioController
import com.cogniapp.audio.CogniTtsController
import com.cogniapp.data.SharedPreferencesGameProgressStore
import com.cogniapp.ui.screens.BrutalistSplashOverlay
import com.cogniapp.ui.screens.GameScreen
import com.cogniapp.ui.screens.HomeScreen
import com.cogniapp.ui.theme.CogniAppTheme
import com.cogniapp.viewmodel.FeedbackState
import com.cogniapp.viewmodel.PracticeViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PracticeViewModel by viewModels()
    private val audioController by lazy { CogniAudioController(this) }
    private val ttsController by lazy {
        CogniTtsController(this).apply {
            onSpeakingStateChanged = { speaking ->
                viewModel.setIsSpeaking(speaking)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Attach local SharedPreferences progress store (covered by backup rules, zero INTERNET)
        viewModel.attachProgressStore(SharedPreferencesGameProgressStore(applicationContext))

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            CogniAppTheme(darkTheme = uiState.isDarkMode) {
                Box {
                // Stop TTS when active voice listening starts so mic hears user clearly
                LaunchedEffect(uiState.isListening) {
                    if (uiState.isListening) {
                        ttsController.stop()
                    }
                }

                // Auto-read clue aloud on card display when Auto-Read Clues is enabled
                LaunchedEffect(
                    uiState.isSessionStarted,
                    uiState.currentIndex,
                    uiState.currentCard?.id,
                    uiState.autoReadCluesEnabled,
                    uiState.isSessionComplete
                ) {
                    if (uiState.isSessionStarted && !uiState.isSessionComplete && uiState.autoReadCluesEnabled) {
                        uiState.currentCard?.clue?.let { clue ->
                            ttsController.speak(clue)
                        }
                    }
                }

                // Play gentle chime and tactile haptic feedback on match
                LaunchedEffect(uiState.feedbackState) {
                    if (uiState.feedbackState == FeedbackState.MATCHED) {
                        audioController.playMatchedChime(uiState.isHapticsAndSoundEnabled)
                    }
                }

                // Intercept system/hardware back press during gameplay to return to Home screen
                BackHandler(enabled = uiState.isSessionStarted) {
                    ttsController.stop()
                    viewModel.returnToHome()
                }

                if (!uiState.isSessionStarted) {
                    HomeScreen(
                        uiState = uiState,
                        onSelectDeck = viewModel::selectDeck,
                        onToggleTimer = viewModel::toggleTimer,
                        onToggleAutoReadClues = viewModel::toggleAutoReadClues,
                        onToggleHapticsAndSound = viewModel::toggleHapticsAndSound,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onClearProgress = viewModel::clearAllProgress,
                        onSelectReport = viewModel::selectReport,
                        onPlayDeckFromReport = viewModel::playDeckFromReport,
                        onStartPractice = viewModel::startPractice
                    )
                } else {
                    GameScreen(
                        uiState = uiState,
                        onUpdateAnswerInput = viewModel::updateAnswerInput,
                        onSubmitAnswer = viewModel::submitAnswer,
                        onRevealAnswer = viewModel::revealAnswer,
                        onNextCard = {
                            ttsController.stop()
                            viewModel.nextCard()
                        },
                        onRestartDeck = {
                            ttsController.stop()
                            viewModel.restartDeck()
                        },
                        onSelectDeck = { deckId ->
                            ttsController.stop()
                            viewModel.selectDeck(deckId)
                        },
                        onToggleTimer = viewModel::toggleTimer,
                        onPauseTimer = viewModel::pauseTimer,
                        onResumeTimer = viewModel::resumeTimer,
                        onReturnToHome = {
                            ttsController.stop()
                            viewModel.returnToHome()
                        },
                        onReadAloud = { text ->
                            ttsController.speak(text)
                        },
                        onStopSpeaking = {
                            ttsController.stop()
                        },
                        onToggleHapticsAndSound = viewModel::toggleHapticsAndSound,
                        onSetListening = viewModel::setListening,
                        onSpeechResult = viewModel::onSpeechResult,
                        onSpeechError = viewModel::onSpeechError,
                        onSelectOption = viewModel::selectOption
                    )
                }

                if (showSplash) {
                    BrutalistSplashOverlay(onFinished = { showSplash = false })
                }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        ttsController.stop()
        viewModel.setListening(false)
        viewModel.pauseTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        audioController.release()
        ttsController.shutdown()
    }
}
