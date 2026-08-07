package com.iosefka.app_tracker

import com.iosefka.app_tracker.tracking.ChallengeGenerator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ChallengeGeneratorTest {

    @Test
    fun hasExpectedFormat() {
        val phrase = ChallengeGenerator.generate(Random(42))
        // Three groups of four unambiguous characters separated by dashes.
        assertTrue(phrase.matches(Regex("[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}")))
    }

    @Test
    fun matchesTrimmedExact() {
        val phrase = ChallengeGenerator.generate(Random(1))
        assertTrue(ChallengeGenerator.matches(phrase, "  $phrase  "))
    }

    @Test
    fun rejectsWrongOrLowercase() {
        val phrase = ChallengeGenerator.generate(Random(1))
        assertFalse(ChallengeGenerator.matches(phrase, phrase.lowercase()))
        assertFalse(ChallengeGenerator.matches(phrase, "WRONG"))
    }

    @Test
    fun generatesDifferentPhrases() {
        val a = ChallengeGenerator.generate(Random(1))
        val b = ChallengeGenerator.generate(Random(2))
        assertFalse(a == b)
    }
}
