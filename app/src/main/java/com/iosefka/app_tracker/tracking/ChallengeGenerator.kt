package com.iosefka.app_tracker.tracking

import kotlin.random.Random

/**
 * Generates a fresh random confirmation phrase for the "stop tracking" gate. A new phrase
 * on every attempt means the user can't disable tracking on autopilot. Language-neutral so it
 * reads the same in Russian and English. Pure and deterministic given a [Random] for testing.
 */
object ChallengeGenerator {

    // Unambiguous alphabet (no O/0, I/1) so the phrase is easy to copy but annoying to auto-type.
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val GROUP = 4
    private const val GROUPS = 3

    fun generate(random: Random = Random.Default): String =
        (0 until GROUPS).joinToString("-") { group(random) }

    private fun group(random: Random): String =
        buildString { repeat(GROUP) { append(ALPHABET[random.nextInt(ALPHABET.length)]) } }

    /** Exact match after trimming surrounding whitespace; case-sensitive to keep friction high. */
    fun matches(challenge: String, input: String): Boolean =
        challenge == input.trim()
}
