package ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.ui

import ua.syt0r.kanji.core.srs.SrsAnswer
import ua.syt0r.kanji.core.srs.SrsCard
import ua.syt0r.kanji.core.srs.fsrs.FsrsCard
import ua.syt0r.kanji.core.srs.fsrs.FsrsCardParams
import ua.syt0r.kanji.core.srs.fsrs.FsrsCardStatus
import ua.syt0r.kanji.core.srs.fsrs.FsrsReviewRating
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

class WritingPracticePeekTest {

    private fun dummyCard(intervalDays: Int = 1): SrsCard = SrsCard(
        fsrsCard = FsrsCard(
            params = FsrsCardParams.New,
            status = FsrsCardStatus.New,
            interval = if (intervalDays == 0) 10.minutes else intervalDays.days,
            lapses = 0,
            repeats = 0
        )
    )

    private fun sampleAnswers(): PracticeAnswers = PracticeAnswers(
        again = PracticeAnswer(SrsAnswer(FsrsReviewRating.Again.grade, dummyCard(0))),
        hard = PracticeAnswer(SrsAnswer(FsrsReviewRating.Hard.grade, dummyCard(1))),
        good = PracticeAnswer(SrsAnswer(FsrsReviewRating.Good.grade, dummyCard(3))),
        easy = PracticeAnswer(SrsAnswer(FsrsReviewRating.Easy.grade, dummyCard(7)))
    )

    @Test
    fun `peeking forces Again SRS rating and at least one mistake`() {
        val answers = sampleAnswers()
        val resolved = resolveWritingPracticeAnswer(
            selected = answers.easy,
            answers = answers,
            mistakes = 0,
            hasPeeked = true
        )

        assertEquals(FsrsReviewRating.Again.grade, resolved.srsAnswer.grade)
        assertEquals(answers.again.srsAnswer, resolved.srsAnswer)
        assertEquals(1, resolved.mistakes)
    }

    @Test
    fun `peeking preserves higher mistake count`() {
        val answers = sampleAnswers()
        val resolved = resolveWritingPracticeAnswer(
            selected = answers.good,
            answers = answers,
            mistakes = 3,
            hasPeeked = true
        )

        assertEquals(FsrsReviewRating.Again.grade, resolved.srsAnswer.grade)
        assertEquals(3, resolved.mistakes)
    }

    @Test
    fun `without peeking selected rating and mistake count are preserved`() {
        val answers = sampleAnswers()
        val resolved = resolveWritingPracticeAnswer(
            selected = answers.good,
            answers = answers,
            mistakes = 0,
            hasPeeked = false
        )

        assertEquals(FsrsReviewRating.Good.grade, resolved.srsAnswer.grade)
        assertEquals(answers.good.srsAnswer, resolved.srsAnswer)
        assertEquals(0, resolved.mistakes)
    }

}
