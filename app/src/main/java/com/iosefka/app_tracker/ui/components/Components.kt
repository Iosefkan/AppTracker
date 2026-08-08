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
import androidx.compose.ui.draw.drawBehind

/** Backwards-compatible header — now the P5 slab with a diagonal slash. */
@Composable
fun AppHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) = P5Header(title = title, modifier = modifier, onBack = onBack, actions = actions)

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
        if (bottomBar != null) {
            Box(
                Modifier
                    .drawBehind { }
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) { bottomBar() }
        } else {
            Box(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        }
    }
}

/** Backwards-compatible card — now a P5 sliced-corner panel. */
@Composable
fun AngularCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) = P5Panel(modifier = modifier, selected = selected, content = content)

/** Backwards-compatible banner — now a P5 accent-bar panel. */
@Composable
fun InfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) = P5Banner(text = text, modifier = modifier, emphasized = emphasized)
