package com.fretflow.guitar

import com.fretflow.guitar.data.curriculum.SeedCurriculumRepository
import com.fretflow.guitar.ui.screens.QuizSessionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizSessionEngineTest {

    @Test
    fun needPractice_requeuesMissedCardTwoCardsAheadAndTracksRetries() {
        val deck = SeedCurriculumRepository.lessons.first().quizDeck
        var state = QuizSessionEngine.start(deck)
        val firstCard = deck[0]

        state = QuizSessionEngine.reveal(state)
        assertTrue(state.isRevealed)

        state = QuizSessionEngine.rateNeedPractice(state)
        assertFalse(state.isRevealed)
        assertEquals(1, state.retryCount)
        assertTrue(firstCard.id in state.missedCardIds)
        // Queue should keep the same size and place the missed card at index 2
        assertEquals(deck.size, state.remainingQueue.size)
        assertEquals(deck[1].id, state.currentCard?.id)
        assertEquals(firstCard.id, state.remainingQueue[2].id)
    }

    @Test
    fun gotIt_removesAllCardsAndCompletesSession() {
        val deck = SeedCurriculumRepository.lessons.first().quizDeck
        var state = QuizSessionEngine.start(deck)

        repeat(deck.size) {
            state = QuizSessionEngine.reveal(state)
            state = QuizSessionEngine.rateGotIt(state)
        }

        assertTrue(state.isComplete)
        assertEquals(deck.size, state.masteredCardIds.size)
        assertEquals(1.0f, state.masteredFraction, 0.001f)
    }
}
