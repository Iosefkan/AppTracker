package com.iosefka.app_tracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

// Condensed, heavy, tightly-tracked type for the P5 look. Screens uppercase key labels themselves.
val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Anton, fontSize = 57.sp, lineHeight = 57.sp, letterSpacing = 0.sp),
    displayMedium = TextStyle(fontFamily = Anton, fontSize = 45.sp, lineHeight = 46.sp),
    displaySmall = TextStyle(fontFamily = Anton, fontSize = 34.sp, lineHeight = 36.sp),

    headlineLarge = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Black, fontSize = 32.sp, lineHeight = 34.sp, letterSpacing = 0.5.sp),
    headlineMedium = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Black, fontSize = 27.sp, lineHeight = 30.sp, letterSpacing = 0.5.sp),
    headlineSmall = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 26.sp, letterSpacing = 0.5.sp),

    titleLarge = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = 0.5.sp),
    titleMedium = TextStyle(fontFamily = Saira, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp, letterSpacing = 0.3.sp),
    titleSmall = TextStyle(fontFamily = Saira, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 18.sp, letterSpacing = 0.3.sp),

    bodyLarge = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 17.sp),

    labelLarge = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 18.sp, letterSpacing = 1.sp),
    labelMedium = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 15.sp, letterSpacing = 1.sp),
    labelSmall = TextStyle(fontFamily = Saira, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 1.sp),
)

// Huge monospaced-feel countdown number for the dashboard hero.
val NumberStyle: TextStyle = TextStyle(
    fontFamily = Anton,
    fontSize = 52.sp,
    lineHeight = 52.sp,
    textAlign = TextAlign.Start,
)
