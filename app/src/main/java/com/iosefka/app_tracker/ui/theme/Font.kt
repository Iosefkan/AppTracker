package com.iosefka.app_tracker.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.iosefka.app_tracker.R

// Condensed grotesque for the "ransom-note" P5 feel. Only upright weights are bundled;
// requesting FontStyle.Italic yields a synthetic slant, which is exactly the P5 lean we want.
val Saira = FontFamily(
    Font(R.font.saira_condensed_medium, FontWeight.Medium),
    Font(R.font.saira_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.saira_condensed_bold, FontWeight.Bold),
    Font(R.font.saira_condensed_black, FontWeight.Black),
)

// Ultra-heavy display face for hero numbers and big slab titles.
val Anton = FontFamily(Font(R.font.anton_regular, FontWeight.Normal))
