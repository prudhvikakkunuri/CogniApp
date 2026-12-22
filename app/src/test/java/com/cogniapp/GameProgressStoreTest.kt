package com.cogniapp

import com.cogniapp.data.GameProgressSnapshot
import com.cogniapp.data.GameProgressStore
import com.cogniapp.data.InMemoryGameProgressStore
import com.cogniapp.data.PracticeDeckRepository
import com.cogniapp.data.SessionCardReport
import com.cogniapp.data.SessionReport
import com.cogniapp.data.SharedPreferencesGameProgressStore
import com.cogniapp.data.applyCompletedSession
import com.cogniapp.data.reportTagsFor
import com.cogniapp.viewmodel.PracticeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameProgressStoreTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun applyCompletedSession_updatesCompletionBestScoreAndPlayCount() {
        val initial = GameProgressSnapshot()
        val first = SessionReport(
            id = "r1",
            deckId = "fruits",
            deckTitle = "Guess the Fruit",
            score = 8,
            totalCards = 12,
            revealedCount = 3,
            skippedCount = 1,
            completedAt = 1_000L
        )
        val afterFirst = applyCompletedSession(initial, first)
        val fruits1 = afterFirst.deckProgress["fruits"]!!
        assertTrue(fruits1.isCompleted)
        assertEquals(8, fruits1.lastScore)
        assertEquals(12, fruits1.lastTotal)
        assertEquals(8, fruits1.bestScore)
        assertEquals(1, fruits1.playCount)
        assertEquals(1_000L, fruits1.lastPlayedAt)
        assertEquals(1, afterFirst.completedDecksCount)
        assertEquals(1, afterFirst.totalGamesPlayed)

        // Second play with lower score keeps higher bestScore, updates lastScore & playCount
        val second = SessionReport(
            id = "r2",
            deckId = "fruits",
            deckTitle = "Guess the Fruit",
            score = 5,
            totalCards = 12,
            completedAt = 2_000L
        )
        val afterSecond = applyCompletedSession(afterFirst, second)
        val fruits2 = afterSecond.deckProgress["fruits"]!!
        assertTrue(fruits2.isCompleted)
        assertEquals(5, fruits2.lastScore)
        assertEquals(8, fruits2.bestScore)
        assertEquals(2, fruits2.playCount)
        assertEquals(2_000L, fruits2.lastPlayedAt)
        assertEquals(1, afterSecond.completedDecksCount)
        assertEquals(2, afterSecond.totalGamesPlayed)

        // History is ordered most recent first
        assertEquals(listOf("r2", "r1"), afterSecond.sessionHistory.map { it.id })
    }

    @Test
    fun applyCompletedSession_prunesToLatestAndBestPerDeckAndDeduplicates() {
        var snapshot = GameProgressSnapshot()
        // Play 1: score 5 at t=100 -> single record [LATEST, BEST]
        val r1 = SessionReport("r1", "fruits", "Guess the Fruit", score = 5, totalCards = 12, completedAt = 100L)
        snapshot = applyCompletedSession(snapshot, r1)
        assertEquals(listOf("r1"), snapshot.sessionHistory.map { it.id })
        assertEquals(listOf("LATEST", "BEST"), reportTagsFor(r1, snapshot.sessionHistory))

        // Play 2: higher score 9 at t=200 -> merges into single record [LATEST, BEST]
        val r2 = SessionReport("r2", "fruits", "Guess the Fruit", score = 9, totalCards = 12, completedAt = 200L)
        snapshot = applyCompletedSession(snapshot, r2)
        assertEquals(listOf("r2"), snapshot.sessionHistory.map { it.id })
        assertEquals(listOf("LATEST", "BEST"), reportTagsFor(r2, snapshot.sessionHistory))

        // Play 3: lower score 6 at t=300 -> keeps BOTH r3 (LATEST) and r2 (BEST)
        val r3 = SessionReport("r3", "fruits", "Guess the Fruit", score = 6, totalCards = 12, completedAt = 300L)
        snapshot = applyCompletedSession(snapshot, r3)
        assertEquals(listOf("r3", "r2"), snapshot.sessionHistory.map { it.id })
        assertEquals(listOf("LATEST"), reportTagsFor(r3, snapshot.sessionHistory))
        assertEquals(listOf("BEST"), reportTagsFor(r2, snapshot.sessionHistory))

        // Play 4: ties best score 9 at t=400 -> merges into r4 ONLY (tie-break by latest timestamp)
        val r4 = SessionReport("r4", "fruits", "Guess the Fruit", score = 9, totalCards = 12, completedAt = 400L)
        snapshot = applyCompletedSession(snapshot, r4)
        assertEquals(listOf("r4"), snapshot.sessionHistory.map { it.id })
        assertEquals(listOf("LATEST", "BEST"), reportTagsFor(r4, snapshot.sessionHistory))
        assertEquals(4, snapshot.totalGamesPlayed)

        // Play 5: different deck stays independent
        val a1 = SessionReport("a1", "animals", "Guess the Animal", score = 7, totalCards = 10, completedAt = 500L)
        snapshot = applyCompletedSession(snapshot, a1)
        assertEquals(listOf("a1", "r4"), snapshot.sessionHistory.map { it.id })
        assertEquals(2, snapshot.completedDecksCount)
        assertEquals(5, snapshot.totalGamesPlayed)
    }

    @Test
    fun viewModel_savesProgressOnceAndPreventsDuplicateSaveAfterCompletion() {
        val store = InMemoryGameProgressStore()
        val vm = PracticeViewModel(PracticeDeckRepository(), store)
        vm.startPractice()

        val total = vm.uiState.value.totalCards
        // Match first 2 cards, skip the rest
        for (i in 0 until total) {
            if (i < 2) {
                val answer = vm.uiState.value.currentCard!!.correctAnswer
                vm.updateAnswerInput(answer)
                vm.submitAnswer()
            }
            vm.nextCard()
            Thread.sleep(PracticeViewModel.ADVANCE_DEBOUNCE_THRESHOLD_MS + 20)
        }

        val completed = vm.uiState.value
        assertTrue(completed.isSessionComplete)
        assertTrue(completed.isNewBestScore)
        assertNull(completed.previousScoreForLastSession)
        assertEquals(1, completed.completedDecksCount)
        assertEquals(1, completed.totalGamesPlayed)
        assertEquals(1, completed.sessionHistory.size)
        assertEquals(2, completed.deckProgressMap["fruits"]?.lastScore)
        assertEquals(2, completed.deckProgressMap["fruits"]?.bestScore)

        // Calling nextCard() again (or simulating recreation) must NOT duplicate-save
        vm.nextCard()
        assertEquals(1, store.loadProgress().sessionHistory.size)
        assertEquals(1, store.loadProgress().totalGamesPlayed)
    }

    @Test
    fun viewModel_clearAllProgress_resetsStateAndStore() {
        val store = InMemoryGameProgressStore()
        store.recordCompletedSession(
            SessionReport(
                id = "seed",
                deckId = "animals",
                deckTitle = "Guess the Animal",
                score = 7,
                totalCards = 10,
                completedAt = 5_000L
            )
        )
        val vm = PracticeViewModel(PracticeDeckRepository())
        vm.attachProgressStore(store)
        assertEquals(1, vm.uiState.value.completedDecksCount)
        assertEquals(1, vm.uiState.value.sessionHistory.size)

        vm.clearAllProgress()
        assertEquals(0, vm.uiState.value.completedDecksCount)
        assertEquals(0, vm.uiState.value.totalGamesPlayed)
        assertTrue(vm.uiState.value.sessionHistory.isEmpty())
        assertFalse(vm.uiState.value.isNewBestScore)
        assertTrue(store.loadProgress().deckProgress.isEmpty())
    }

    @Test
    fun viewModel_savesCardReportsAndSupportsSelectingAndReplayingReport() {
        val store = InMemoryGameProgressStore()
        val vm = PracticeViewModel(PracticeDeckRepository(), store)
        vm.startPractice()

        val total = vm.uiState.value.totalCards
        val firstCard = vm.uiState.value.currentCard!!
        vm.updateAnswerInput(firstCard.correctAnswer)
        vm.submitAnswer()
        for (i in 0 until total) {
            vm.nextCard()
            Thread.sleep(PracticeViewModel.ADVANCE_DEBOUNCE_THRESHOLD_MS + 20)
        }

        val savedReport = vm.uiState.value.sessionHistory.first()
        assertEquals(total.coerceAtMost(GameProgressStore.MAX_CARDS_PER_REPORT), savedReport.cardReports.size)
        assertEquals("MATCHED", savedReport.cardReports.first().status)
        assertEquals(firstCard.correctAnswer, savedReport.cardReports.first().expectedAnswer)

        vm.selectReport(savedReport)
        assertEquals(savedReport.id, vm.uiState.value.selectedReport?.id)

        vm.playDeckFromReport(savedReport.deckId)
        assertNull(vm.uiState.value.selectedReport)
        assertTrue(vm.uiState.value.isSessionStarted)
        assertEquals(savedReport.deckId, vm.uiState.value.currentDeckId)
    }

    @Test
    fun legacySessionReport_defaultsToEmptyCardReportsAndPreservesSummaryFields() {
        val legacyReport = SessionReport(
            id = "legacy-1",
            deckId = "fruits",
            deckTitle = "Guess the Fruit",
            score = 6,
            totalCards = 12,
            revealedCount = 4,
            skippedCount = 2,
            completedAt = 12_345L
        )
        assertTrue(legacyReport.cardReports.isEmpty())
        assertEquals(6, legacyReport.score)
        assertEquals(12, legacyReport.totalCards)

        // Verify decodeSessionHistory fails safely (never throws) on stub/malformed input
        val decodedNull = SharedPreferencesGameProgressStore.decodeSessionHistory(null)
        assertTrue(decodedNull.isEmpty())
        val decodedBlank = SharedPreferencesGameProgressStore.decodeSessionHistory("   ")
        assertTrue(decodedBlank.isEmpty())

        // Verify new per-card records coexist with legacy reports in the same snapshot
        val card = SessionCardReport("Clue text", "Carrot", "Carrot", "MATCHED")
        val modernReport = legacyReport.copy(
            id = "modern-2",
            deckId = "vegetables",
            deckTitle = "Guess the Vegetable",
            completedAt = 22_345L,
            cardReports = listOf(card)
        )
        val snapshot = applyCompletedSession(applyCompletedSession(GameProgressSnapshot(), legacyReport), modernReport)
        assertEquals(2, snapshot.sessionHistory.size)
        assertEquals(1, snapshot.sessionHistory[0].cardReports.size)
        assertTrue(snapshot.sessionHistory[1].cardReports.isEmpty())
    }
}
