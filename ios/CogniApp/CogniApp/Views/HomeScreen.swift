import SwiftUI

/// Responsive Neo-Brutalist Home Screen for CogniApp on iOS & iPadOS.
/// Exact parity with Android `HomeScreen.kt`.
public struct HomeScreen: View {
    @ObservedObject public var viewModel: PracticeViewModel
    @Environment(\.horizontalSizeClass) private var horizontalSizeClass
    @State private var isReportsPresented: Bool = false
    @State private var isPrivacyPresented: Bool = false

    private var palette: CogniThemePalette { viewModel.palette }

    private var columns: [GridItem] {
        if horizontalSizeClass == .regular {
            return [
                GridItem(.flexible(), spacing: 12),
                GridItem(.flexible(), spacing: 12),
                GridItem(.flexible(), spacing: 12)
            ]
        } else {
            return [
                GridItem(.flexible(), spacing: 10),
                GridItem(.flexible(), spacing: 10)
            ]
        }
    }

    public var body: some View {
        ZStack {
            palette.background.ignoresSafeArea()

            VStack(spacing: 0) {
                ScrollView {
                    VStack(alignment: .leading, spacing: 14) {
                        // Compact Header
                        HStack(alignment: .center, spacing: 12) {
                            ZStack {
                                Text("📖").font(.system(size: 24))
                            }
                            .frame(width: 46, height: 46)
                            .brutalistFrame(
                                background: palette.primaryAction,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 2,
                                offsetX: 2,
                                offsetY: 2,
                                cornerRadius: 8
                            )

                            VStack(alignment: .leading, spacing: 2) {
                                Text("CogniApp")
                                    .font(CogniTypography.headline(size: 22))
                                    .foregroundColor(palette.primaryInk)

                                Text("Fun clue & guessing game for all ages")
                                    .font(CogniTypography.caption(size: 12))
                                    .foregroundColor(palette.secondaryInk)
                                    .lineLimit(2)
                                    .fixedSize(horizontal: false, vertical: true)
                            }

                            Spacer()

                            Button(action: { viewModel.toggleDarkMode() }) {
                                Image(systemName: viewModel.isDarkMode ? "sun.max.fill" : "moon.stars.fill")
                                    .font(.system(size: 18, weight: .bold))
                                    .foregroundColor(palette.primaryInk)
                                    .frame(width: 44, height: 44)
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
                            .accessibilityLabel(viewModel.isDarkMode ? "Switch to Light Mode" : "Switch to Dark Mode")
                        }
                        .padding(.top, 4)

                        // Categories header + REPORTS button
                        HStack(alignment: .center) {
                            Text("Choose a Category")
                                .font(CogniTypography.title(size: 18))
                                .foregroundColor(palette.primaryInk)
                            Spacer()
                            Button(action: { isReportsPresented = true }) {
                                HStack(spacing: 5) {
                                    Image(systemName: "clock.arrow.circlepath")
                                        .font(.system(size: 13, weight: .bold))
                                    Text("REPORTS (\(viewModel.completedDecksCount)/\(viewModel.availableDecks.count))")
                                        .font(.system(size: 11, weight: .heavy, design: .rounded).monospacedDigit())
                                        .tracking(0.5)
                                        .lineLimit(1)
                                }
                                .foregroundColor(palette.primaryInk)
                                .padding(.horizontal, 10)
                                .frame(minHeight: 38)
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
                        }
                        .padding(.top, 4)

                        // 10-Deck Responsive Grid
                        LazyVGrid(columns: columns, spacing: 10) {
                            ForEach(viewModel.availableDecks) { deck in
                                DeckCardView(
                                    deck: deck,
                                    isSelected: viewModel.currentDeck.id == deck.id,
                                    progress: viewModel.deckProgressMap[deck.id],
                                    palette: palette
                                ) {
                                    viewModel.selectDeck(id: deck.id)
                                }
                            }
                        }

                        // Preferences & Assist Card
                        VStack(alignment: .leading, spacing: 12) {
                            Text("Preferences & Assist")
                                .font(CogniTypography.bodyBold(size: 15))
                                .foregroundColor(palette.primaryInk)

                            preferenceRow(
                                icon: "timer",
                                title: "15-Second Timer",
                                subtitle: "Optional pacing. Defaults to OFF.",
                                isOn: Binding(
                                    get: { viewModel.timerEnabled },
                                    set: { _ in viewModel.toggleTimer() }
                                )
                            )
                            Divider().background(palette.cardBorder.opacity(0.4))
                            preferenceRow(
                                icon: "speaker.wave.2.circle",
                                title: "Auto-Read Clues",
                                subtitle: "Read each clue aloud automatically.",
                                isOn: Binding(
                                    get: { viewModel.autoReadCluesEnabled },
                                    set: { _ in viewModel.toggleAutoReadClues() }
                                )
                            )
                            Divider().background(palette.cardBorder.opacity(0.4))
                            preferenceRow(
                                icon: viewModel.isHapticsAndSoundEnabled ? "speaker.wave.2" : "speaker.slash",
                                title: "Haptics & Feedback Sounds",
                                subtitle: "Gentle chime and tactile cues.",
                                isOn: Binding(
                                    get: { viewModel.isHapticsAndSoundEnabled },
                                    set: { _ in viewModel.toggleHapticsAndSound() }
                                )
                            )
                        }
                        .padding(14)
                        .brutalistFrame(
                            background: palette.surface,
                            border: palette.cardBorder,
                            shadow: palette.shadowColor,
                            borderWidth: 2,
                            offsetX: 3,
                            offsetY: 3,
                            cornerRadius: 8
                        )
                        .padding(.top, 4)

                        // Privacy Policy & App Info link
                        Button(action: { isPrivacyPresented = true }) {
                            HStack(spacing: 6) {
                                Image(systemName: "hand.raised.fill")
                                    .font(.system(size: 13))
                                Text("Privacy Policy & App Info")
                                    .font(CogniTypography.caption(size: 13))
                            }
                            .foregroundColor(palette.secondaryInk)
                            .frame(maxWidth: .infinity)
                            .frame(minHeight: 44)
                        }
                        .buttonStyle(.plain)

                        Spacer(minLength: 8)
                    }
                    .padding(.horizontal, 16)
                    .frame(maxWidth: 680)
                }

                // Pinned Bold Sun Yellow Play CTA
                VStack(spacing: 0) {
                    Button(action: { viewModel.startPractice() }) {
                        HStack(spacing: 8) {
                            Image(systemName: "play.fill")
                                .font(.system(size: 20, weight: .bold))
                            Text("Play")
                                .font(CogniTypography.button(size: 20))
                        }
                        .foregroundColor(palette.primaryActionText)
                        .frame(maxWidth: .infinity)
                        .frame(height: 60)
                        .brutalistFrame(
                            background: palette.primaryAction,
                            border: palette.cardBorder,
                            shadow: palette.shadowColor,
                            borderWidth: 2.5,
                            offsetX: 4,
                            offsetY: 4,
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
        .sheet(isPresented: $isReportsPresented) {
            ProgressReportsView(viewModel: viewModel)
        }
        .sheet(isPresented: $isPrivacyPresented) {
            PrivacyPolicyView(palette: palette)
        }
    }

    private func preferenceRow(icon: String, title: String, subtitle: String, isOn: Binding<Bool>) -> some View {
        HStack {
            Image(systemName: icon)
                .font(.system(size: 16, weight: .semibold))
                .foregroundColor(palette.primaryInk)
                .frame(width: 24)
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(CogniTypography.bodyBold(size: 14))
                    .foregroundColor(palette.primaryInk)
                Text(subtitle)
                    .font(CogniTypography.caption(size: 11))
                    .foregroundColor(palette.secondaryInk)
            }
            Spacer()
            Toggle("", isOn: isOn)
                .labelsHidden()
                .tint(palette.accentTeal)
        }
    }
}

/// Neo-Brutalist Category Card with Fresh Mint completed fill & Warm Coral selected fill.
struct DeckCardView: View {
    let deck: PracticeDeck
    let isSelected: Bool
    let progress: DeckProgress?
    let palette: CogniThemePalette
    let action: () -> Void

    private var isCompleted: Bool { progress?.isCompleted == true }

    private var cardBg: Color {
        if isSelected { return palette.selectedOptionBg }
        if isCompleted { return palette.revealCardSurface }
        return palette.surface
    }

    private var scoreLine: String {
        guard let p = progress, p.playCount > 0 else { return "Not played yet" }
        return "Last: \(p.lastScore)/\(p.lastTotal) • Best: \(p.bestScore)"
    }

    var body: some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 6) {
                HStack(spacing: 8) {
                    ZStack {
                        Circle()
                            .fill(isSelected ? palette.surface : palette.badgeBg)
                            .frame(width: 34, height: 34)
                        Text(deck.emoji).font(.system(size: 18))
                    }
                    Text(deck.categoryLabel)
                        .font(CogniTypography.bodyBold(size: 14))
                        .foregroundColor(palette.primaryInk)
                        .lineLimit(2)
                        .fixedSize(horizontal: false, vertical: true)
                    Spacer(minLength: 2)
                    if isSelected {
                        Text("✓")
                            .font(.system(size: 11, weight: .heavy))
                            .foregroundColor(palette.primaryActionText)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(palette.primaryAction)
                            .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
                            .overlay(RoundedRectangle(cornerRadius: 6, style: .continuous).stroke(palette.cardBorder, lineWidth: 1.5))
                    } else if isCompleted {
                        Image(systemName: "checkmark.circle.fill")
                            .font(.system(size: 16))
                            .foregroundColor(palette.accentTeal)
                    }
                }

                HStack {
                    Text("\(deck.cardCount) cards")
                        .font(CogniTypography.caption(size: 11).monospacedDigit())
                        .foregroundColor(palette.secondaryInk)
                    Spacer()
                    if isCompleted {
                        BrutalistBadge(
                            text: "✓ Done",
                            background: palette.revealCardSurface,
                            foreground: palette.primaryInk,
                            border: palette.cardBorder
                        )
                    }
                }

                Text(scoreLine)
                    .font(.system(size: 11, weight: .semibold, design: .rounded).monospacedDigit())
                    .foregroundColor(palette.mutedInk)
                    .lineLimit(1)
            }
            .padding(10)
            .frame(maxWidth: .infinity, alignment: .leading)
            .frame(minHeight: 90)
            .brutalistFrame(
                background: cardBg,
                border: palette.cardBorder,
                shadow: palette.shadowColor,
                borderWidth: isSelected ? 2.5 : 2,
                offsetX: isSelected ? 4 : 3,
                offsetY: isSelected ? 4 : 3,
                cornerRadius: 8
            )
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(deck.categoryLabel), \(deck.cardCount) cards, \(scoreLine)\(isSelected ? ", selected" : "")")
    }
}
