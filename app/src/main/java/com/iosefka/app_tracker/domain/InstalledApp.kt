package com.iosefka.app_tracker.domain

import androidx.compose.ui.graphics.ImageBitmap

/** A user-installed, launchable app shown in the selection list. Not persisted. */
data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
)
