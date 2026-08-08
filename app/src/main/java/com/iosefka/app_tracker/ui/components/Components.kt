package com.iosefka.app_tracker.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Header + content over the ink/halftone backdrop, respecting the bottom nav inset. */
@Composable
fun ScreenScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    headerActions: @Composable () -> Unit = {},
    bottomBar: @Composable (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Column(modifier = modifier.fillMaxSize()) {
        P5Header(title = title, onBack = onBack, actions = headerActions)
        Box(
            Modifier
                .weight(1f)
                .fillMaxSize()
                .p5Backdrop(),
        ) {
            content(PaddingValues())
        }
        Box(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            bottomBar?.invoke()
        }
    }
}

/** A P5 sliced-corner panel; the shared card used across screens. */
@Composable
fun AngularCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) = P5Panel(modifier = modifier, selected = selected, content = content)

/** An accent-bar info/warning banner. */
@Composable
fun InfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) = P5Banner(text = text, modifier = modifier, emphasized = emphasized)
