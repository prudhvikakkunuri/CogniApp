package com.cogniapp.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persisted progress summary for a single CogniApp deck.
 */
data class DeckProgress(
    val deckId: String,
    val isCompleted: Boolean = false,
    val lastScore: Int = 0,
    val lastTotal: Int = 0,
    val bestScore: Int = 0,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L
)

/**
 * Compact per-card attempt record saved inside a [SessionReport].
 */
data class SessionCardReport(
    val prompt: String,
    val userAnswer: String,
    val expectedAnswer: String,
    val status: String
)

/**
 * Single completed session record stored locally in CogniApp's Game Reports history.
 */
data class SessionReport(
    val id: String,
    val deckId: String,
    val deckTitle: String,
    val score: Int,
    val totalCards: Int,
    val revealedCount: Int = 0,
    val skippedCount: Int = 0,
    val completedAt: Long = System.currentTimeMillis(),
    val cardReports: List<SessionCardReport> = emptyList()
)

/**
 * Combined local progress snapshot loaded from storage.
 */
data class GameProgressSnapshot(
    val deckProgress: Map<String, DeckProgress> = emptyMap(),
    val sessionHistory: List<SessionReport> = emptyList()
) {
    val completedDecksCount: Int
        get() = deckProgress.values.count { it.isCompleted }

    val totalGamesPlayed: Int
        get() = deckProgress.values.sumOf { it.playCount }
}

/**
 * Abstraction for persisting completed decks, scores, and capped session history locally.
 */
interface GameProgressStore {
    fun loadProgress(): GameProgressSnapshot
    fun recordCompletedSession(report: SessionReport): GameProgressSnapshot
    fun clearProgress(): GameProgressSnapshot

    companion object {
        const val MAX_SESSION_HISTORY = 50
        const val MAX_CARDS_PER_REPORT = 20
    }
}

/**
 * Pure helper computing the next [GameProgressSnapshot] when a session finishes.
 *
 * Pruning rule: per deck, retain ONLY the **most recent** (`LATEST`) report and
 * the **highest-scored** (`BEST`) report. When the latest score equals the best
 * score, they merge into a single record (tie-break highest score by most recent
 * timestamp). Global list is ordered most-recent-first.
 */
fun applyCompletedSession(
    current: GameProgressSnapshot,
    report: SessionReport,
    @Suppress("UNUSED_PARAMETER") maxHistory: Int = GameProgressStore.MAX_SESSION_HISTORY
): GameProgressSnapshot {
    val existing = current.deckProgress[report.deckId]
    val updatedDeck = DeckProgress(
        deckId = report.deckId,
        isCompleted = true,
        lastScore = report.score,
        lastTotal = report.totalCards,
        bestScore = maxOf(existing?.bestScore ?: 0, report.score),
        playCount = (existing?.playCount ?: 0) + 1,
        lastPlayedAt = report.completedAt
    )
    val updatedMap = current.deckProgress.toMutableMap().apply {
        put(report.deckId, updatedDeck)
    }
    val combinedByDeck = (listOf(report) + current.sessionHistory).groupBy { it.deckId }
    val pruned = ArrayList<SessionReport>()
    combinedByDeck.values.forEach { deckReports ->
        val latest = deckReports.maxBy { it.completedAt }
        val best = deckReports.maxWith(compareBy<SessionReport> { it.score }.thenBy { it.completedAt })
        if (latest.id == best.id || latest.score == best.score) {
            pruned.add(latest)
        } else {
            pruned.add(latest)
            pruned.add(best)
        }
    }
    val ordered = pruned.sortedByDescending { it.completedAt }
    return GameProgressSnapshot(
        deckProgress = updatedMap,
        sessionHistory = ordered
    )
}

/**
 * Returns display tags (`LATEST`, `BEST`) for a given [report] within its deck's retained reports.
 */
fun reportTagsFor(report: SessionReport, allReports: List<SessionReport>): List<String> {
    val sameDeck = allReports.filter { it.deckId == report.deckId }
    if (sameDeck.isEmpty()) return emptyList()
    val latest = sameDeck.maxBy { it.completedAt }
    val best = sameDeck.maxWith(compareBy<SessionReport> { it.score }.thenBy { it.completedAt })
    val tags = ArrayList<String>(2)
    if (report.id == latest.id) tags.add("LATEST")
    if (report.id == best.id) tags.add("BEST")
    return tags
}

/**
 * In-memory [GameProgressStore] for JVM unit tests and default ViewModel construction.
 */
class InMemoryGameProgressStore(
    private var snapshot: GameProgressSnapshot = GameProgressSnapshot()
) : GameProgressStore {
    override fun loadProgress(): GameProgressSnapshot = snapshot

    override fun recordCompletedSession(report: SessionReport): GameProgressSnapshot {
        snapshot = applyCompletedSession(snapshot, report)
        return snapshot
    }

    override fun clearProgress(): GameProgressSnapshot {
        snapshot = GameProgressSnapshot()
        return snapshot
    }
}

/**
 * SharedPreferences-backed [GameProgressStore] storing JSON inside the existing
 * `cogniapp_preferences` file (covered by Android backup and data extraction rules).
 * Zero external dependencies and strictly on-device.
 */
class SharedPreferencesGameProgressStore(context: Context) : GameProgressStore {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadProgress(): GameProgressSnapshot {
        val progressMap = decodeProgressMap(prefs.getString(KEY_DECK_PROGRESS, null))
        val historyList = decodeSessionHistory(prefs.getString(KEY_SESSION_HISTORY, null))
        return GameProgressSnapshot(
            deckProgress = progressMap,
            sessionHistory = historyList
        )
    }

    override fun recordCompletedSession(report: SessionReport): GameProgressSnapshot {
        val updated = applyCompletedSession(loadProgress(), report)
        prefs.edit()
            .putString(KEY_DECK_PROGRESS, encodeProgressMap(updated.deckProgress))
            .putString(KEY_SESSION_HISTORY, encodeSessionHistory(updated.sessionHistory))
            .apply()
        return updated
    }

    override fun clearProgress(): GameProgressSnapshot {
        prefs.edit()
            .remove(KEY_DECK_PROGRESS)
            .remove(KEY_SESSION_HISTORY)
            .apply()
        return GameProgressSnapshot()
    }

    companion object {
        const val PREFS_NAME = "cogniapp_preferences"
        const val KEY_DECK_PROGRESS = "game_deck_progress_json"
        const val KEY_SESSION_HISTORY = "game_session_history_json"

        internal fun encodeProgressMap(map: Map<String, DeckProgress>): String {
            val array = JSONArray()
            map.values.forEach { entry ->
                array.put(
                    JSONObject().apply {
                        put("deckId", entry.deckId)
                        put("isCompleted", entry.isCompleted)
                        put("lastScore", entry.lastScore)
                        put("lastTotal", entry.lastTotal)
                        put("bestScore", entry.bestScore)
                        put("playCount", entry.playCount)
                        put("lastPlayedAt", entry.lastPlayedAt)
                    }
                )
            }
            return array.toString()
        }

        internal fun decodeProgressMap(raw: String?): Map<String, DeckProgress> {
            if (raw.isNullOrBlank()) return emptyMap()
            return try {
                val array = JSONArray(raw)
                val result = LinkedHashMap<String, DeckProgress>(array.length())
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val deckId = obj.optString("deckId", "")
                    if (deckId.isBlank()) continue
                    result[deckId] = DeckProgress(
                        deckId = deckId,
                        isCompleted = obj.optBoolean("isCompleted", false),
                        lastScore = obj.optInt("lastScore", 0),
                        lastTotal = obj.optInt("lastTotal", 0),
                        bestScore = obj.optInt("bestScore", 0),
                        playCount = obj.optInt("playCount", 0),
                        lastPlayedAt = obj.optLong("lastPlayedAt", 0L)
                    )
                }
                result
            } catch (_: Exception) {
                emptyMap()
            }
        }

        internal fun encodeSessionHistory(list: List<SessionReport>): String {
            val array = JSONArray()
            list.forEach { report ->
                array.put(
                    JSONObject().apply {
                        put("id", report.id)
                        put("deckId", report.deckId)
                        put("deckTitle", report.deckTitle)
                        put("score", report.score)
                        put("totalCards", report.totalCards)
                        put("revealedCount", report.revealedCount)
                        put("skippedCount", report.skippedCount)
                        put("completedAt", report.completedAt)
                        val cardsArray = JSONArray()
                        report.cardReports.take(GameProgressStore.MAX_CARDS_PER_REPORT).forEach { card ->
                            cardsArray.put(
                                JSONObject().apply {
                                    put("prompt", card.prompt)
                                    put("userAnswer", card.userAnswer)
                                    put("expectedAnswer", card.expectedAnswer)
                                    put("status", card.status)
                                }
                            )
                        }
                        put("cardReports", cardsArray)
                    }
                )
            }
            return array.toString()
        }

        internal fun decodeSessionHistory(raw: String?): List<SessionReport> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                val result = ArrayList<SessionReport>(array.length())
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "")
                    val deckId = obj.optString("deckId", "")
                    if (id.isBlank() || deckId.isBlank()) continue
                    val cardReports = ArrayList<SessionCardReport>()
                    val cardsArray = obj.optJSONArray("cardReports")
                    if (cardsArray != null) {
                        for (j in 0 until cardsArray.length()) {
                            val cardObj = cardsArray.optJSONObject(j) ?: continue
                            val expected = cardObj.optString("expectedAnswer", "")
                            if (expected.isBlank()) continue
                            cardReports.add(
                                SessionCardReport(
                                    prompt = cardObj.optString("prompt", ""),
                                    userAnswer = cardObj.optString("userAnswer", ""),
                                    expectedAnswer = expected,
                                    status = cardObj.optString("status", "SKIPPED")
                                )
                            )
                        }
                    }
                    result.add(
                        SessionReport(
                            id = id,
                            deckId = deckId,
                            deckTitle = obj.optString("deckTitle", deckId),
                            score = obj.optInt("score", 0),
                            totalCards = obj.optInt("totalCards", 0),
                            revealedCount = obj.optInt("revealedCount", 0),
                            skippedCount = obj.optInt("skippedCount", 0),
                            completedAt = obj.optLong("completedAt", 0L),
                            cardReports = cardReports
                        )
                    )
                }
                result
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
