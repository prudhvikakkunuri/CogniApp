import Foundation

/// Persisted per-deck progress summary (parity with Android `GameProgressStore.kt`).
public struct DeckProgress: Codable, Equatable {
    public let deckId: String
    public var isCompleted: Bool
    public var lastScore: Int
    public var lastTotal: Int
    public var bestScore: Int
    public var playCount: Int
    public var lastPlayedAt: TimeInterval

    public init(
        deckId: String,
        isCompleted: Bool = false,
        lastScore: Int = 0,
        lastTotal: Int = 0,
        bestScore: Int = 0,
        playCount: Int = 0,
        lastPlayedAt: TimeInterval = 0
    ) {
        self.deckId = deckId
        self.isCompleted = isCompleted
        self.lastScore = lastScore
        self.lastTotal = lastTotal
        self.bestScore = bestScore
        self.playCount = playCount
        self.lastPlayedAt = lastPlayedAt
    }
}

/// Compact per-card attempt saved inside a `SessionReport`.
public struct SessionCardReport: Codable, Equatable, Identifiable {
    public var id: String { "\(expectedAnswer)-\(prompt.prefix(12))" }
    public let prompt: String
    public let userAnswer: String
    public let expectedAnswer: String
    public let status: String // "MATCHED", "REVEALED", "SKIPPED"

    public init(prompt: String, userAnswer: String, expectedAnswer: String, status: String) {
        self.prompt = prompt
        self.userAnswer = userAnswer
        self.expectedAnswer = expectedAnswer
        self.status = status
    }
}

/// Single completed game session record (pruned to LATEST + BEST per deck).
public struct SessionReport: Codable, Equatable, Identifiable {
    public let id: String
    public let deckId: String
    public let deckTitle: String
    public let score: Int
    public let totalCards: Int
    public let revealedCount: Int
    public let skippedCount: Int
    public let completedAt: TimeInterval
    public let cardReports: [SessionCardReport]

    public init(
        id: String = UUID().uuidString,
        deckId: String,
        deckTitle: String,
        score: Int,
        totalCards: Int,
        revealedCount: Int = 0,
        skippedCount: Int = 0,
        completedAt: TimeInterval = Date().timeIntervalSince1970,
        cardReports: [SessionCardReport] = []
    ) {
        self.id = id
        self.deckId = deckId
        self.deckTitle = deckTitle
        self.score = score
        self.totalCards = totalCards
        self.revealedCount = revealedCount
        self.skippedCount = skippedCount
        self.completedAt = completedAt
        self.cardReports = cardReports
    }
}

public struct GameProgressSnapshot: Codable, Equatable {
    public var deckProgress: [String: DeckProgress]
    public var sessionHistory: [SessionReport]

    public init(deckProgress: [String: DeckProgress] = [:], sessionHistory: [SessionReport] = []) {
        self.deckProgress = deckProgress
        self.sessionHistory = sessionHistory
    }

    public var completedDecksCount: Int {
        deckProgress.values.filter { $0.isCompleted }.count
    }

    public var totalGamesPlayed: Int {
        deckProgress.values.reduce(0) { $0 + $1.playCount }
    }
}

/// Pure pruning & deduplication logic matching Android `applyCompletedSession`.
/// Per deck, retains ONLY the most recent (`LATEST`) and highest-scored (`BEST`) report.
/// Merges into 1 record when latest score equals best score (tie-break by latest timestamp).
public enum GameProgressStore {
    public static let maxCardsPerReport = 20
    private static let progressKey = "cogniapp_deck_progress_json"
    private static let historyKey = "cogniapp_session_history_json"

    public static func applyCompletedSession(
        current: GameProgressSnapshot,
        report: SessionReport
    ) -> GameProgressSnapshot {
        let existing = current.deckProgress[report.deckId]
        let updatedDeck = DeckProgress(
            deckId: report.deckId,
            isCompleted: true,
            lastScore: report.score,
            lastTotal: report.totalCards,
            bestScore: max(existing?.bestScore ?? 0, report.score),
            playCount: (existing?.playCount ?? 0) + 1,
            lastPlayedAt: report.completedAt
        )
        var updatedMap = current.deckProgress
        updatedMap[report.deckId] = updatedDeck

        let grouped = Dictionary(grouping: [report] + current.sessionHistory, by: { $0.deckId })
        var pruned: [SessionReport] = []
        for deckReports in grouped.values {
            guard let latest = deckReports.max(by: { $0.completedAt < $1.completedAt }),
                  let best = deckReports.max(by: {
                      $0.score == $1.score ? $0.completedAt < $1.completedAt : $0.score < $1.score
                  }) else { continue }
            if latest.id == best.id || latest.score == best.score {
                pruned.append(latest)
            } else {
                pruned.append(latest)
                pruned.append(best)
            }
        }
        pruned.sort { $0.completedAt > $1.completedAt }
        return GameProgressSnapshot(deckProgress: updatedMap, sessionHistory: pruned)
    }

    public static func reportTags(for report: SessionReport, in allReports: [SessionReport]) -> [String] {
        let sameDeck = allReports.filter { $0.deckId == report.deckId }
        guard let latest = sameDeck.max(by: { $0.completedAt < $1.completedAt }),
              let best = sameDeck.max(by: {
                  $0.score == $1.score ? $0.completedAt < $1.completedAt : $0.score < $1.score
              }) else { return [] }
        var tags: [String] = []
        if report.id == latest.id { tags.append("LATEST") }
        if report.id == best.id { tags.append("BEST") }
        return tags
    }

    public static func load(from defaults: UserDefaults = .standard) -> GameProgressSnapshot {
        let decoder = JSONDecoder()
        let map: [String: DeckProgress] = {
            guard let data = defaults.data(forKey: progressKey),
                  let decoded = try? decoder.decode([String: DeckProgress].self, from: data) else {
                return [:]
            }
            return decoded
        }()
        let history: [SessionReport] = {
            guard let data = defaults.data(forKey: historyKey),
                  let decoded = try? decoder.decode([SessionReport].self, from: data) else {
                return []
            }
            return decoded
        }()
        return GameProgressSnapshot(deckProgress: map, sessionHistory: history)
    }

    @discardableResult
    public static func record(
        _ report: SessionReport,
        in defaults: UserDefaults = .standard
    ) -> GameProgressSnapshot {
        let updated = applyCompletedSession(current: load(from: defaults), report: report)
        let encoder = JSONEncoder()
        if let mapData = try? encoder.encode(updated.deckProgress) {
            defaults.set(mapData, forKey: progressKey)
        }
        if let historyData = try? encoder.encode(updated.sessionHistory) {
            defaults.set(historyData, forKey: historyKey)
        }
        return updated
    }

    public static func clear(in defaults: UserDefaults = .standard) -> GameProgressSnapshot {
        defaults.removeObject(forKey: progressKey)
        defaults.removeObject(forKey: historyKey)
        return GameProgressSnapshot()
    }
}
