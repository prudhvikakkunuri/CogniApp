import SwiftUI

/// Accessible gameplay screen for CogniApp on iOS & iPadOS.
/// Fully matches Android GameScreen:
/// - Uncrowded top bar with non-wrapping "Home" and "Decks" buttons and centered progress
/// - In-game control strip: 15s Timer, independent Music toggle, independent Sound toggle
/// - Balanced clue/answer card (minHeight 160)
/// - Answer input zone: High-contrast text field + large Voice ("Speak") button + Submit
/// - Calm, non-punitive feedback states (MATCHED, TRY_AGAIN)
/// - Pinned bottom action bar ("Show Answer" / "Next Card")
/// - Automatic transition to ResultsView on deck completion
public struct GameScreen: View {
    @ObservedObject public var viewModel: PracticeViewModel
    @ObservedObject private var ttsController = CogniTtsController.shared
    @State private var isDeckPickerPresented: Bool = false
    @FocusState private var isInputFocused: Bool

    private var palette: CogniThemePalette {
        viewModel.palette
    }

    public var body: some View {
        ZStack {
            palette.background
                .ignoresSafeArea()

            if viewModel.isSessionComplete {
                ResultsView(
                    viewModel: viewModel,
                    isDeckPickerPresented: $isDeckPickerPresented
                )
            } else {
                VStack(spacing: 0) {
                    // Top Bar
                    HStack(alignment: .center, spacing: 8) {
                        // Top-Left iOS Back Button (minimum 44x44pt tap target)
                        Button(action: {
                            CogniTtsController.shared.stop()
                            viewModel.returnToHome()
                        }) {
                            HStack(spacing: 4) {
                                Image(systemName: "chevron.left")
                                    .font(.system(size: 14, weight: .bold))
                                Text("Home")
                                    .font(CogniTypography.bodyBold(size: 13))
                                    .lineLimit(1)
                                    .minimumScaleFactor(0.8)
                            }
                            .foregroundColor(palette.primaryInk)
                            .padding(.horizontal, 10)
                            .frame(minWidth: 44, minHeight: 40)
                            .brutalistFrame(
                                background: palette.surface,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 2,
                                offsetX: 2,
                                offsetY: 2,
                                cornerRadius: 8
                            )
                        }
                        .buttonStyle(.plain)
                        .fixedSize(horizontal: true, vertical: false)
                        .accessibilityLabel("Back to Home")

                        Spacer(minLength: 4)

                        // Centered Progress & Title
                        VStack(spacing: 2) {
                            Text(viewModel.deckTitle)
                                .font(CogniTypography.bodyBold(size: 15))
                                .foregroundColor(palette.primaryInk)
                                .lineLimit(1)
                                .minimumScaleFactor(0.75)
                            Text(viewModel.cardProgressText)
                                .font(CogniTypography.caption(size: 12).monospacedDigit())
                                .foregroundColor(palette.secondaryInk)
                                .lineLimit(1)
                                .minimumScaleFactor(0.8)
                        }

                        Spacer(minLength: 4)

                        // Decks Button
                        Button(action: {
                            isDeckPickerPresented = true
                        }) {
                            HStack(spacing: 4) {
                                Image(systemName: "square.stack.fill")
                                    .font(.system(size: 13, weight: .bold))
                                Text("Decks")
                                    .font(CogniTypography.bodyBold(size: 13))
                                    .lineLimit(1)
                                    .minimumScaleFactor(0.8)
                            }
                            .foregroundColor(palette.primaryInk)
                            .padding(.horizontal, 10)
                            .frame(minWidth: 44, minHeight: 40)
                            .brutalistFrame(
                                background: palette.surface,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 2,
                                offsetX: 2,
                                offsetY: 2,
                                cornerRadius: 8
                            )
                        }
                        .buttonStyle(.plain)
                        .fixedSize(horizontal: true, vertical: false)
                        .accessibilityLabel("Choose another category deck")
                    }
                    .padding(.horizontal, 16)
                    .padding(.top, 10)
                    .padding(.bottom, 10)
                    .frame(maxWidth: 680)

                    // Scrollable Practice Content
                    ScrollView {
                        VStack(spacing: 14) {
                            // 2-Row Neo-Brutalist Control Strip (never clips "Sound" when timer is active)
                            VStack(spacing: 8) {
                                HStack(spacing: 6) {
                                    if !viewModel.timerEnabled {
                                        Button(action: { viewModel.toggleTimer() }) {
                                            HStack(spacing: 4) {
                                                Image(systemName: "timer")
                                                    .font(.system(size: 12, weight: .bold))
                                                Text("Timer")
                                                    .font(.system(size: 12, weight: .bold, design: .rounded))
                                                    .lineLimit(1)
                                                    .minimumScaleFactor(0.8)
                                            }
                                            .foregroundColor(palette.secondaryInk)
                                            .padding(.horizontal, 8)
                                            .frame(minHeight: 36)
                                            .brutalistFrame(
                                                background: palette.surface,
                                                border: palette.cardBorder,
                                                shadow: palette.shadowColor,
                                                borderWidth: 1.5,
                                                offsetX: 2,
                                                offsetY: 2,
                                                cornerRadius: 6
                                            )
                                        }
                                        .buttonStyle(.plain)
                                        .fixedSize(horizontal: true, vertical: false)
                                    } else {
                                        let isUrgent = viewModel.secondsRemaining <= 5 && !viewModel.isTimerPaused
                                        HStack(spacing: 4) {
                                            Image(systemName: "timer")
                                                .font(.system(size: 12, weight: .bold))
                                            Text(viewModel.isTimerPaused ? "\(viewModel.secondsRemaining)s (Paused)" : "\(viewModel.secondsRemaining)s")
                                                .font(.system(size: 12, weight: .heavy, design: .rounded).monospacedDigit())
                                                .lineLimit(1)
                                                .minimumScaleFactor(0.8)
                                        }
                                        .foregroundColor(isUrgent ? palette.unmatchedText : palette.bestInk)
                                        .padding(.horizontal, 8)
                                        .frame(minHeight: 36)
                                        .brutalistFrame(
                                            background: isUrgent ? palette.unmatchedBg : palette.bestBg,
                                            border: palette.cardBorder,
                                            shadow: palette.shadowColor,
                                            borderWidth: 1.5,
                                            offsetX: 2,
                                            offsetY: 2,
                                            cornerRadius: 6
                                        )
                                        .fixedSize(horizontal: true, vertical: false)
                                    }

                                    Spacer(minLength: 4)

                                    HStack(spacing: 6) {
                                        Button(action: {
                                            if ttsController.isSpeaking {
                                                CogniTtsController.shared.stop()
                                            } else if let clue = viewModel.currentCard?.clue {
                                                CogniTtsController.shared.speak(text: clue)
                                            }
                                        }) {
                                            HStack(spacing: 4) {
                                                Image(systemName: ttsController.isSpeaking ? "stop.fill" : "speaker.wave.2.circle.fill")
                                                    .font(.system(size: 12, weight: .bold))
                                                Text(ttsController.isSpeaking ? "Stop" : "Read Aloud")
                                                    .font(.system(size: 12, weight: .bold, design: .rounded))
                                                    .lineLimit(1)
                                                    .minimumScaleFactor(0.8)
                                            }
                                            .foregroundColor(palette.primaryInk)
                                            .padding(.horizontal, 8)
                                            .frame(minHeight: 36)
                                            .brutalistFrame(
                                                background: ttsController.isSpeaking ? palette.selectedOptionBg : palette.surface,
                                                border: palette.cardBorder,
                                                shadow: palette.shadowColor,
                                                borderWidth: 1.5,
                                                offsetX: 2,
                                                offsetY: 2,
                                                cornerRadius: 6
                                            )
                                        }
                                        .buttonStyle(.plain)
                                        .fixedSize(horizontal: true, vertical: false)
                                        .accessibilityLabel(ttsController.isSpeaking ? "Stop reading aloud" : "Read clue aloud")

                                        Button(action: { viewModel.toggleHapticsAndSound() }) {
                                            HStack(spacing: 4) {
                                                Image(systemName: viewModel.isHapticsAndSoundEnabled ? "speaker.wave.2.fill" : "speaker.slash.fill")
                                                    .font(.system(size: 12, weight: .bold))
                                                Text("Sound")
                                                    .font(.system(size: 12, weight: .bold, design: .rounded))
                                                    .lineLimit(1)
                                                    .minimumScaleFactor(0.8)
                                            }
                                            .foregroundColor(palette.primaryInk)
                                            .padding(.horizontal, 8)
                                            .frame(minHeight: 36)
                                            .brutalistFrame(
                                                background: viewModel.isHapticsAndSoundEnabled ? palette.selectedOptionBg : palette.surface,
                                                border: palette.cardBorder,
                                                shadow: palette.shadowColor,
                                                borderWidth: 1.5,
                                                offsetX: 2,
                                                offsetY: 2,
                                                cornerRadius: 6
                                            )
                                        }
                                        .buttonStyle(.plain)
                                        .fixedSize(horizontal: true, vertical: false)
                                    }
                                }

                                if viewModel.timerEnabled {
                                    HStack(spacing: 8) {
                                        if !viewModel.isAnswerRevealed {
                                            Button(action: {
                                                if viewModel.isTimerPaused {
                                                    viewModel.resumeTimer()
                                                } else {
                                                    viewModel.pauseTimer()
                                                }
                                            }) {
                                                HStack(spacing: 4) {
                                                    Image(systemName: viewModel.isTimerPaused ? "play.fill" : "pause.fill")
                                                        .font(.system(size: 11, weight: .bold))
                                                    Text(viewModel.isTimerPaused ? "Resume" : "Pause")
                                                        .font(.system(size: 12, weight: .bold, design: .rounded))
                                                        .lineLimit(1)
                                                }
                                                .foregroundColor(palette.primaryInk)
                                                .padding(.horizontal, 12)
                                                .frame(minHeight: 36)
                                                .brutalistFrame(
                                                    background: palette.surface,
                                                    border: palette.cardBorder,
                                                    shadow: palette.shadowColor,
                                                    borderWidth: 1.5,
                                                    offsetX: 2,
                                                    offsetY: 2,
                                                    cornerRadius: 6
                                                )
                                            }
                                            .buttonStyle(.plain)
                                        }

                                        Button(action: { viewModel.toggleTimer() }) {
                                            Text("Timer Off")
                                                .font(.system(size: 12, weight: .bold, design: .rounded))
                                                .lineLimit(1)
                                                .foregroundColor(palette.secondaryInk)
                                                .padding(.horizontal, 12)
                                                .frame(minHeight: 36)
                                                .brutalistFrame(
                                                    background: palette.surface,
                                                    border: palette.cardBorder,
                                                    shadow: palette.shadowColor,
                                                    borderWidth: 1.5,
                                                    offsetX: 2,
                                                    offsetY: 2,
                                                    cornerRadius: 6
                                                )
                                        }
                                        .buttonStyle(.plain)
                                        Spacer()
                                    }
                                }
                            }
                            .padding(.top, 4)

                            // Balanced Clue or Answer Card
                            if let card = viewModel.currentCard {
                                VStack(spacing: 12) {
                                    if !viewModel.isAnswerRevealed {
                                        Text(card.clue)
                                            .font(CogniTypography.headline(size: 22))
                                            .foregroundColor(palette.primaryInk)
                                            .multilineTextAlignment(.center)
                                            .lineSpacing(6)
                                            .padding(.horizontal, 20)
                                            .padding(.vertical, 24)
                                    } else {
                                        Text(card.emoji)
                                            .font(.system(size: 54))

                                        Text(card.correctAnswer)
                                            .font(CogniTypography.displayLarge(size: 26))
                                            .foregroundColor(palette.primaryInk)

                                        Text("Familiar & memorable")
                                            .font(CogniTypography.caption(size: 13))
                                            .foregroundColor(palette.secondaryInk)
                                    }
                                }
                                .padding(.vertical, 16)
                                .frame(maxWidth: .infinity)
                                .frame(minHeight: 160)
                                .brutalistFrame(
                                    background: viewModel.isAnswerRevealed ? palette.revealCardSurface : palette.clueCardSurface,
                                    border: palette.cardBorder,
                                    shadow: palette.shadowColor,
                                    borderWidth: 2,
                                    offsetX: 3,
                                    offsetY: 3,
                                    cornerRadius: 8
                                )
                            }

                            // Feedback State Banners
                            if viewModel.feedbackState == .matched {
                                HStack(spacing: 8) {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundColor(palette.accentTeal)
                                    Text("Wonderful! That's correct.")
                                        .font(CogniTypography.bodyBold(size: 15))
                                        .foregroundColor(palette.accentTeal)
                                }
                                .frame(maxWidth: .infinity)
                                .padding(12)
                                .brutalistFrame(
                                    background: palette.revealCardSurface,
                                    border: palette.accentTeal,
                                    shadow: palette.shadowColor,
                                    borderWidth: 2,
                                    offsetX: 2,
                                    offsetY: 2,
                                    cornerRadius: 8
                                )
                            } else if viewModel.feedbackState == .tryAgain {
                                // Soft light-red feedback state (calm and non-punitive)
                                HStack(spacing: 8) {
                                    Image(systemName: "arrow.clockwise")
                                        .foregroundColor(palette.unmatchedText)
                                    Text("Not quite yet — try again, or tap Show Answer below.")
                                        .font(CogniTypography.body(size: 14))
                                        .foregroundColor(palette.unmatchedText)
                                }
                                .frame(maxWidth: .infinity)
                                .padding(12)
                                .brutalistFrame(
                                    background: palette.unmatchedBg,
                                    border: palette.unmatchedBorder,
                                    shadow: palette.shadowColor,
                                    borderWidth: 2,
                                    offsetX: 2,
                                    offsetY: 2,
                                    cornerRadius: 8
                                )
                            }

                            // Speech Status Message
                            if let status = viewModel.speechStatusMessage {
                                Text(status)
                                    .font(CogniTypography.caption(size: 13))
                                    .foregroundColor(palette.secondaryInk)
                                    .multilineTextAlignment(.center)
                                    .padding(.horizontal, 16)
                            }

                            // Answer Input Zone (Typing + Voice Microphone + Submit)
                            VStack(spacing: 10) {
                                // High-contrast text field
                                HStack(spacing: 8) {
                                    TextField("Type your answer here...", text: Binding(
                                        get: { viewModel.userAnswerInput },
                                        set: { viewModel.updateAnswerInput($0) }
                                    ))
                                    .focused($isInputFocused)
                                    .font(CogniTypography.bodyBold(size: 18))
                                    .foregroundColor(palette.primaryInk)
                                    .autocorrectionDisabled()
                                    .textInputAutocapitalization(.never)
                                    .onSubmit {
                                        viewModel.submitAnswer()
                                    }

                                    if !viewModel.userAnswerInput.isEmpty {
                                        Button(action: {
                                            viewModel.updateAnswerInput("")
                                        }) {
                                            Image(systemName: "xmark.circle.fill")
                                                .foregroundColor(palette.secondaryInk)
                                        }
                                    }
                                }
                                .padding(.horizontal, 14)
                                .frame(height: 56)
                                .brutalistFrame(
                                    background: palette.surface,
                                    border: palette.cardBorder,
                                    shadow: palette.shadowColor,
                                    borderWidth: 2,
                                    offsetX: 2,
                                    offsetY: 2,
                                    cornerRadius: 8
                                )

                                // Action Buttons Row: Speak Microphone + Submit
                                HStack(spacing: 10) {
                                    // Voice Microphone Button
                                    Button(action: {
                                        isInputFocused = false
                                        viewModel.toggleVoiceInput()
                                    }) {
                                        HStack(spacing: 8) {
                                            Image(systemName: viewModel.isListening ? "waveform.badge.mic" : "mic.fill")
                                                .font(.system(size: 18, weight: .bold))
                                            Text(viewModel.isListening ? "Listening..." : "Speak")
                                                .font(CogniTypography.button(size: 17))
                                        }
                                        .foregroundColor(viewModel.isListening ? palette.primaryActionText : palette.primaryInk)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 54)
                                        .brutalistFrame(
                                            background: viewModel.isListening ? palette.primaryAction : palette.surface,
                                            border: palette.cardBorder,
                                            shadow: palette.shadowColor,
                                            borderWidth: 2,
                                            offsetX: 3,
                                            offsetY: 3,
                                            cornerRadius: 8
                                        )
                                    }
                                    .buttonStyle(.plain)

                                    // Submit Button
                                    Button(action: {
                                        isInputFocused = false
                                        viewModel.submitAnswer()
                                    }) {
                                        HStack(spacing: 6) {
                                            Image(systemName: "checkmark")
                                                .font(.system(size: 16, weight: .bold))
                                            Text("Submit")
                                                .font(CogniTypography.button(size: 17))
                                        }
                                        .foregroundColor(palette.primaryActionText)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 54)
                                        .brutalistFrame(
                                            background: palette.primaryAction,
                                            border: palette.cardBorder,
                                            shadow: palette.shadowColor,
                                            borderWidth: 2,
                                            offsetX: 3,
                                            offsetY: 3,
                                            cornerRadius: 8
                                        )
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                            .padding(.top, 4)

                            Spacer(minLength: 16)
                        }
                        .padding(.horizontal, 16)
                        .frame(maxWidth: 680)
                    }

                    // Pinned Bottom Bar: "Show Answer" / "Next Card"
                    VStack(spacing: 0) {
                        Divider()
                            .background(palette.cardBorder.opacity(0.6))

                        Button(action: {
                            isInputFocused = false
                            if !viewModel.isAnswerRevealed {
                                viewModel.revealAnswer()
                            } else {
                                viewModel.nextCard()
                            }
                        }) {
                            HStack(spacing: 8) {
                                Image(systemName: !viewModel.isAnswerRevealed ? "eye.fill" : "arrow.right")
                                    .font(.system(size: 18, weight: .bold))
                                Text(!viewModel.isAnswerRevealed ? "Show Answer" : "Next Card")
                                    .font(CogniTypography.button(size: 19))
                            }
                            .foregroundColor(palette.primaryActionText)
                            .frame(maxWidth: .infinity)
                            .frame(height: 60)
                            .brutalistFrame(
                                background: palette.primaryAction,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 2,
                                offsetX: 3,
                                offsetY: 3,
                                cornerRadius: 8
                            )
                        }
                        .buttonStyle(.plain)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 10)
                        .frame(maxWidth: 680)
                    }
                    .background(palette.background)
                }
            }
        }
        .sheet(isPresented: $isDeckPickerPresented) {
            DeckPickerDialog(viewModel: viewModel)
        }
    }
}
