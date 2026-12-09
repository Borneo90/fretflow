package com.fretflow.guitar.ui.screens

import com.fretflow.guitar.data.model.QuizCard

/**
 * Pure, unit-testable state machine for an Active-Recall Flashcard session.
 * - "Need Practice" re-queues the missed card a couple of cards ahead so the learner
 *   must actively recall it again after a short spacing interval.
 * - "Got It" removes the card from the session queue and records mastery.
 */
data class QuizSessionState(
    val totalUniqueCards: Int,
    val remainingQueue: List<QuizCard>,
    val isRevealed: Boolean = false,
    val masteredCardIds: Set<String> = emptySet(),
    val missedCardIds: Set<String> = emptySet(),
    val retryCount: Int = 0,
    val totalRatings: Int = 0
) {
    val currentCard: QuizCard?
        get() = remainingQueue.firstOrNull()

    val isComplete: Boolean
        get() = remainingQueue.isEmpty()

    val isCurrentCardRetry: Boolean
        get() = currentCard?.id in missedCardIds

    val masteredFraction: Float
        get() = if (totalUniqueCards <= 0) 1f else masteredCardIds.size.toFloat() / totalUniqueCards
}

object QuizSessionEngine {

    fun start(cards: List<QuizCard>): QuizSessionState {
        return QuizSessionState(
            totalUniqueCards = cards.size,
            remainingQueue = cards
        )
    }

    fun reveal(state: QuizSessionState): QuizSessionState {
        if (state.isComplete) return state
        return state.copy(isRevealed = true)
    }

    fun rateGotIt(state: QuizSessionState): QuizSessionState {
        val current = state.currentCard ?: return state
        return state.copy(
            remainingQueue = state.remainingQueue.drop(1),
            isRevealed = false,
            masteredCardIds = state.masteredCardIds + current.id,
            totalRatings = state.totalRatings + 1
        )
    }

    fun rateNeedPractice(state: QuizSessionState): QuizSessionState {
        val current = state.currentCard ?: return state
        val tail = state.remainingQueue.drop(1).toMutableList()
        // Space the missed card 2 cards ahead (or at the end if fewer than 2 remain)
        val insertIndex = minOf(2, tail.size)
        tail.add(insertIndex, current)
        return state.copy(
            remainingQueue = tail,
            isRevealed = false,
            missedCardIds = state.missedCardIds + current.id,
            retryCount = state.retryCount + 1,
            totalRatings = state.totalRatings + 1
        )
    }
}
