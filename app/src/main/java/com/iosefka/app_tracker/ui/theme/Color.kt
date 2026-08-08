package com.iosefka.app_tracker.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Persona-5-inspired palette: hard black-and-white color blocking with acid green standing in
 * for P5's signature red. Used directly by the P5 components for a guaranteed high-contrast look.
 */
object P5 {
    val Ink = Color(0xFF0A0A0A)      // near-black base
    val Ink2 = Color(0xFF141414)     // raised panel
    val Ink3 = Color(0xFF1E1E1E)     // variant / track
    val Bone = Color(0xFFF3FFF7)     // off-white text
    val Acid = Color(0xFF15E062)     // primary acid green
    val AcidDim = Color(0xFF0E7C3B)  // darker green
    val Lime = Color(0xFFB4FF36)     // lime pop / secondary
    val Teal = Color(0xFF00C6A0)     // tertiary green
    val Danger = Color(0xFFFF3B30)   // warnings / blocked (P5 keeps red for alerts)
}

// Progress-state accents used on the dashboard.
val AccentWarning = Color(0xFFF5B301) // approaching limit
val AccentDanger = Color(0xFFFF3B30)  // limit reached / blocked
