package com.example

import com.example.data.PinHasher
import com.example.domain.ChallengeLevelCatalog
import com.example.domain.Difficulty
import com.example.domain.MathQuestionEngine
import com.example.domain.MathTopic
import com.example.domain.VerifiedArithmeticBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathQuestionEngineTest {

    @Test
    fun verifiedArithmeticBankHas100DistinctValidQuestions() {
        val qs = VerifiedArithmeticBank.questions
        assertEquals(100, qs.size)
        assertEquals(100, qs.map { it.id }.distinct().size)
        assertEquals(100, qs.map { it.questionEn }.distinct().size)

        for (topic in MathTopic.coreFive) {
            assertEquals(20, qs.count { it.topic == topic })
        }

        for (q in qs) {
            assertEquals("Options count for ${q.id}", 4, q.options.size)
            assertEquals("Distinct options for ${q.id}", 4, q.options.distinct().size)
            assertTrue("Valid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Non-empty EN explanation", q.explanationEn.isNotBlank())
            assertTrue("Non-empty HI explanation", q.explanationHi.isNotBlank())
            assertTrue("Non-empty HI question", q.questionHi.isNotBlank())
        }
    }

    @Test
    fun algorithmicGeneratorProducesUniqueValidQuestionsAcrossAllTopics() {
        for (topic in MathTopic.entries) {
            for (diff in Difficulty.entries) {
                val session = MathQuestionEngine.generateSession(
                    topics = listOf(topic),
                    classLevel = maxOf(topic.minClass, 6),
                    difficulty = diff,
                    count = 10,
                    includeVerifiedBank = false,
                    seed = 42L
                )
                assertTrue("Generated at least 1 for $topic/$diff", session.isNotEmpty())
                for (q in session) {
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.distinct().size)
                    assertTrue(q.correctIndex in 0..3)
                }
            }
        }
    }

    @Test
    fun challengeCatalogHas12ProgressiveLevels() {
        assertEquals(12, ChallengeLevelCatalog.levels.size)
        assertEquals((1..12).toList(), ChallengeLevelCatalog.levels.map { it.number })
    }

    @Test
    fun puzzleAndDailyGeneratorsReturnValidQuestions() {
        val daily = MathQuestionEngine.generateDailyChallenge(classLevel = 5, dateKey = "2026-12-08")
        assertEquals(8, daily.size)
        val puzzles = MathQuestionEngine.generatePuzzleSession(classLevel = 6, count = 8, seed = 99L)
        assertEquals(8, puzzles.size)
        puzzles.forEach { p ->
            assertEquals(4, p.options.distinct().size)
            assertTrue(p.correctIndex in 0..3)
        }
    }

    @Test
    fun pinHasherVerifiesCorrectAndRejectsWrongPin() {
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hashPin("4829", salt)
        assertTrue(PinHasher.verifyPin("4829", salt, hash))
        assertFalse(PinHasher.verifyPin("1234", salt, hash))
    }
}
