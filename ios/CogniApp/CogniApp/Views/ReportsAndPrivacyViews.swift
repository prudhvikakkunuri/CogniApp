import SwiftUI

/// Local Progress & Game Reports sheet displaying `LATEST` / `BEST` entries
/// and opening the full per-card `DeckReportDetailView` on tap.
public struct ProgressReportsView: View {
    @ObservedObject public var viewModel: PracticeViewModel
    @Environment(\.dismiss) private var dismiss
    @State private var selectedReport: SessionReport? = nil
    @State private var showClearConfirm: Bool = false

    private var palette: CogniThemePalette { viewModel.palette }

    private static let dateFormatter: DateFormatter = {
        let df = DateFormatter()
        df.dateStyle = .medium
        df.timeStyle = .short
        return df
    }()

    public var body: some View {
        ZStack {
            palette.background.ignoresSafeArea()

            if let report = selectedReport {
                DeckReportDetailView(
                    report: report,
                    palette: palette,
                    onPlayAgain: {
                        selectedReport = nil
                        dismiss()
                        viewModel.playDeckFromReport(id: report.deckId)
                    },
                    onBackToReports: {
                        selectedReport = nil
                    }
                )
            } else {
                VStack(spacing: 14) {
                    Text("Progress & Game Reports")
                        .font(.system(size: 21, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.primaryInk)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(.top, 16)

                    // Summary tiles
                    HStack(spacing: 12) {
                        VStack(spacing: 2) {
                            Text("\(viewModel.completedDecksCount) / \(viewModel.availableDecks.count)")
                                .font(.system(size: 20, weight: .heavy, design: .rounded).monospacedDigit())
                                .foregroundColor(palette.primaryInk)
                            Text("Decks Completed")
                                .font(.system(size: 11, weight: .semibold, design: .rounded))
                                .foregroundColor(palette.secondaryInk)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(12)
                        .brutalistFrame(
                            background: palette.selectedOptionBg,
                            border: palette.cardBorder,
                            shadow: palette.shadowColor,
                            borderWidth: 2,
                            offsetX: 3,
                            offsetY: 3,
                            cornerRadius: 8
                        )

                        VStack(spacing: 2) {
                            Text("\(viewModel.totalGamesPlayed)")
                                .font(.system(size: 20, weight: .heavy, design: .rounded).monospacedDigit())
                                .foregroundColor(palette.primaryInk)
                            Text("Games Played")
                                .font(.system(size: 11, weight: .semibold, design: .rounded))
                                .foregroundColor(palette.secondaryInk)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(12)
                        .brutalistFrame(
                            background: palette.revealCardSurface,
                            border: palette.cardBorder,
                            shadow: palette.shadowColor,
                            borderWidth: 2,
                            offsetX: 3,
                            offsetY: 3,
                            cornerRadius: 8
                        )
                    }

                    ScrollView {
                        VStack(spacing: 10) {
                            if viewModel.sessionHistory.isEmpty {
                                Text("No completed games yet. Finish any deck to see your latest and best reports here!")
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                    .foregroundColor(palette.secondaryInk)
                                    .multilineTextAlignment(.center)
                                    .frame(maxWidth: .infinity)
                                    .padding(18)
                                    .brutalistFrame(
                                        background: palette.badgeBg,
                                        border: palette.cardBorder,
                                        shadow: palette.shadowColor,
                                        borderWidth: 2,
                                        offsetX: 2,
                                        offsetY: 2,
                                        cornerRadius: 8
                                    )
                            } else {
                                ForEach(viewModel.sessionHistory) { report in
                                    let tags = GameProgressStore.reportTags(for: report, in: viewModel.sessionHistory)
                                    Button(action: { selectedReport = report }) {
                                        HStack {
                                            VStack(alignment: .leading, spacing: 4) {
                                                Text(report.deckTitle)
                                                    .font(.system(size: 15, weight: .heavy, design: .rounded))
                                                    .foregroundColor(palette.primaryInk)
                                                HStack(spacing: 4) {
                                                    ForEach(tags, id: \.self) { tag in
                                                        BrutalistBadge(
                                                            text: tag,
                                                            background: tag == "BEST" ? palette.bestBg : palette.selectedOptionBg,
                                                            foreground: tag == "BEST" ? palette.bestInk : palette.primaryInk,
                                                            border: palette.cardBorder
                                                        )
                                                    }
                                                }
                                                Text(Self.dateFormatter.string(from: Date(timeIntervalSince1970: report.completedAt)))
                                                    .font(.system(size: 11, weight: .medium, design: .rounded))
                                                    .foregroundColor(palette.secondaryInk)
                                            }
                                            Spacer()
                                            VStack(alignment: .trailing, spacing: 2) {
                                                Text("\(report.score) / \(report.totalCards)")
                                                    .font(.system(size: 16, weight: .heavy, design: .rounded).monospacedDigit())
                                                    .foregroundColor(palette.primaryInk)
                                                Text("VIEW >")
                                                    .font(.system(size: 10, weight: .heavy, design: .rounded))
                                                    .tracking(0.8)
                                                    .foregroundColor(palette.secondaryInk)
                                            }
                                        }
                                        .padding(12)
                                        .brutalistFrame(
                                            background: palette.surface,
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
                        }
                        .padding(.vertical, 4)
                    }

                    if !viewModel.sessionHistory.isEmpty {
                        Button(action: { showClearConfirm = true }) {
                            Label("Clear Progress", systemImage: "trash")
                                .font(.system(size: 14, weight: .bold, design: .rounded))
                                .foregroundColor(palette.unmatchedText)
                                .frame(maxWidth: .infinity)
                                .frame(height: 46)
                                .brutalistFrame(
                                    background: palette.unmatchedBg,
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

                    Button(action: { dismiss() }) {
                        Text("Close")
                            .font(.system(size: 15, weight: .bold, design: .rounded))
                            .foregroundColor(palette.primaryInk)
                            .frame(maxWidth: .infinity)
                            .frame(height: 48)
                            .brutalistFrame(
                                background: palette.surface,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 2,
                                offsetX: 3,
                                offsetY: 3,
                                cornerRadius: 8
                            )
                    }
                    .buttonStyle(.plain)
                    .padding(.bottom, 12)
                }
                .padding(.horizontal, 16)
            }
        }
        .alert("Clear Progress?", isPresented: $showClearConfirm) {
            Button("Cancel", role: .cancel) {}
            Button("Clear", role: .destructive) {
                viewModel.clearAllProgress()
            }
        } message: {
            Text("Clear all completed decks, scores, and saved game reports from this device?")
        }
    }
}

/// Full per-card Report Review view styled like post-game Results.
public struct DeckReportDetailView: View {
    public let report: SessionReport
    public let palette: CogniThemePalette
    public let onPlayAgain: () -> Void
    public let onBackToReports: () -> Void

    private static let dateFormatter: DateFormatter = {
        let df = DateFormatter()
        df.dateStyle = .medium
        df.timeStyle = .short
        return df
    }()

    public var body: some View {
        VStack(spacing: 12) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(report.deckTitle)
                        .font(.system(size: 20, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.primaryInk)
                    Text(Self.dateFormatter.string(from: Date(timeIntervalSince1970: report.completedAt)))
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .foregroundColor(palette.secondaryInk)
                }
                Spacer()
                Text("\(report.score) / \(report.totalCards)")
                    .font(.system(size: 17, weight: .heavy, design: .rounded).monospacedDigit())
                    .foregroundColor(palette.primaryActionText)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .brutalistFrame(
                        background: palette.primaryAction,
                        border: palette.cardBorder,
                        shadow: palette.shadowColor,
                        borderWidth: 2,
                        offsetX: 2,
                        offsetY: 2,
                        cornerRadius: 6
                    )
            }
            .padding(.top, 16)

            // Summary chips
            HStack(spacing: 8) {
                reportChip(label: "Correct", count: report.score, bg: palette.revealCardSurface)
                reportChip(label: "Viewed", count: report.revealedCount, bg: palette.selectedOptionBg)
                reportChip(label: "Skipped", count: report.skippedCount, bg: palette.badgeBg)
            }

            ScrollView {
                VStack(spacing: 8) {
                    if report.cardReports.isEmpty {
                        Text("This earlier report only stores your final score summary. Play this deck again to save a full card-by-card review.")
                            .font(.system(size: 13, weight: .medium, design: .rounded))
                            .foregroundColor(palette.secondaryInk)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(14)
                            .brutalistFrame(
                                background: palette.badgeBg,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 1.5,
                                offsetX: 2,
                                offsetY: 2,
                                cornerRadius: 8
                            )
                    } else {
                        ForEach(Array(report.cardReports.enumerated()), id: \.offset) { idx, card in
                            let isMatched = card.status.uppercased() == "MATCHED"
                            let isRevealed = card.status.uppercased() == "REVEALED"
                            let bg: Color = isMatched ? palette.revealCardSurface : (!card.userAnswer.isEmpty ? palette.unmatchedBg : palette.surface)
                            VStack(alignment: .leading, spacing: 4) {
                                HStack {
                                    Text("\(idx + 1). \(card.expectedAnswer)")
                                        .font(.system(size: 14, weight: .bold, design: .rounded))
                                        .foregroundColor(palette.primaryInk)
                                    Spacer()
                                    Text(isMatched ? "Correct" : (isRevealed ? "Viewed" : "Skipped"))
                                        .font(.system(size: 11, weight: .heavy, design: .rounded))
                                        .foregroundColor(isMatched ? palette.accentTeal : palette.secondaryInk)
                                }
                                if !card.prompt.isEmpty {
                                    Text(card.prompt)
                                        .font(.system(size: 12, design: .rounded))
                                        .foregroundColor(palette.secondaryInk)
                                }
                                if !card.userAnswer.isEmpty {
                                    Text("Your answer: \"\(card.userAnswer)\"")
                                        .font(.system(size: 11, weight: .semibold, design: .rounded))
                                        .foregroundColor(isMatched ? palette.accentTeal : palette.unmatchedText)
                                }
                            }
                            .padding(12)
                            .brutalistFrame(
                                background: bg,
                                border: palette.cardBorder,
                                shadow: palette.shadowColor,
                                borderWidth: 1.5,
                                offsetX: 2,
                                offsetY: 2,
                                cornerRadius: 8
                            )
                        }
                    }
                }
                .padding(.vertical, 4)
            }

            Button(action: onPlayAgain) {
                Text("Play Again")
                    .font(.system(size: 16, weight: .heavy, design: .rounded))
                    .foregroundColor(palette.primaryActionText)
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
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

            Button(action: onBackToReports) {
                Text("Back to Reports")
                    .font(.system(size: 15, weight: .bold, design: .rounded))
                    .foregroundColor(palette.primaryInk)
                    .frame(maxWidth: .infinity)
                    .frame(height: 48)
                    .brutalistFrame(
                        background: palette.surface,
                        border: palette.cardBorder,
                        shadow: palette.shadowColor,
                        borderWidth: 2,
                        offsetX: 3,
                        offsetY: 3,
                        cornerRadius: 8
                    )
            }
            .buttonStyle(.plain)
            .padding(.bottom, 12)
        }
        .padding(.horizontal, 16)
    }

    private func reportChip(label: String, count: Int, bg: Color) -> some View {
        VStack(spacing: 2) {
            Text("\(count)")
                .font(.system(size: 17, weight: .heavy, design: .rounded).monospacedDigit())
                .foregroundColor(palette.primaryInk)
            Text(label)
                .font(.system(size: 11, weight: .semibold, design: .rounded))
                .foregroundColor(palette.secondaryInk)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
        .brutalistFrame(
            background: bg,
            border: palette.cardBorder,
            shadow: palette.shadowColor,
            borderWidth: 1.5,
            offsetX: 2,
            offsetY: 2,
            cornerRadius: 6
        )
    }
}

/// Scannable Neo-Brutalist Privacy Policy & App Info sheet.
public struct PrivacyPolicyView: View {
    public let palette: CogniThemePalette
    @Environment(\.dismiss) private var dismiss

    public var body: some View {
        ZStack {
            palette.background.ignoresSafeArea()

            VStack(spacing: 14) {
                HStack(spacing: 8) {
                    Image(systemName: "hand.raised.fill")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(palette.primaryInk)
                    Text("Privacy Policy & App Info")
                        .font(.system(size: 20, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.primaryInk)
                    Spacer()
                }
                .padding(.top, 16)

                ScrollView {
                    VStack(spacing: 10) {
                        privacyCard(
                            icon: "checkmark.shield.fill",
                            title: "No Developer Data Collection",
                            body: "No accounts, no ads, no analytics SDKs, and no developer-operated servers."
                        )
                        privacyCard(
                            icon: "clock.arrow.circlepath",
                            title: "Local Progress & Reports",
                            body: "Completed decks, scores, and recent game reports stay strictly on this device. Active card inputs live only in memory."
                        )
                        privacyCard(
                            icon: "mic.fill",
                            title: "Microphone (Optional)",
                            body: "Requested only when you tap Speak. CogniApp does not record audio; Apple's speech recognition service may process audio per its own policy."
                        )
                        privacyCard(
                            icon: "speaker.wave.2.fill",
                            title: "Read Aloud (TTS)",
                            body: "Uses your device's built-in Text-to-Speech engine with a calm English (US) voice."
                        )
                        privacyCard(
                            icon: "info.circle.fill",
                            title: "All-Ages Notice",
                            body: "A fun clue and guessing game for all ages (no age limit). Made for entertainment and casual word practice only."
                        )
                    }
                    .padding(.vertical, 4)
                }

                Button(action: { dismiss() }) {
                    Text("Close")
                        .font(.system(size: 16, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.primaryInk)
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .brutalistFrame(
                            background: palette.surface,
                            border: palette.cardBorder,
                            shadow: palette.shadowColor,
                            borderWidth: 2,
                            offsetX: 3,
                            offsetY: 3,
                            cornerRadius: 8
                        )
                }
                .buttonStyle(.plain)
                .padding(.bottom, 12)
            }
            .padding(.horizontal, 16)
        }
    }

    private func privacyCard(icon: String, title: String, body: String) -> some View {
        HStack(alignment: .top, spacing: 10) {
            ZStack {
                Image(systemName: icon)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(palette.primaryInk)
            }
            .frame(width: 32, height: 32)
            .background(palette.selectedOptionBg)
            .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 6, style: .continuous)
                    .stroke(palette.cardBorder, lineWidth: 1.5)
            )

            VStack(alignment: .leading, spacing: 3) {
                Text(title.uppercased())
                    .font(.system(size: 12, weight: .heavy, design: .rounded))
                    .tracking(0.4)
                    .foregroundColor(palette.primaryInk)
                Text(body)
                    .font(.system(size: 13, design: .rounded))
                    .foregroundColor(palette.secondaryInk)
                    .fixedSize(horizontal: false, vertical: true)
            }
            Spacer(minLength: 0)
        }
        .padding(12)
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
}
