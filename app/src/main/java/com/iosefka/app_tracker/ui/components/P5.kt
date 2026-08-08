package com.iosefka.app_tracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.ui.theme.P5

// ---------------------------------------------------------------------------------------------
// Shapes
// ---------------------------------------------------------------------------------------------

/** Right-leaning parallelogram — the signature P5 oblique box. */
class ParallelogramShape(private val slant: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { slant.toPx() }.coerceAtMost(size.width / 2f)
        val path = Path().apply {
            moveTo(s, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - s, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Standard P5 sliced-corner box (top-right and bottom-left cut). */
fun p5PanelShape(cut: Dp = 14.dp) = CutCornerShape(topEnd = cut, bottomStart = cut)

// ---------------------------------------------------------------------------------------------
// Backdrop: ink base + faint diagonal stripes + a halftone corner
// ---------------------------------------------------------------------------------------------

fun Modifier.p5Backdrop(): Modifier = drawBehind { drawP5Backdrop() }

private fun DrawScope.drawP5Backdrop() {
    drawRect(P5.Ink)

    val stripe = 3.dp.toPx()
    val step = stripe + 24.dp.toPx()
    val stripeColor = P5.Acid.copy(alpha = 0.05f)
    var x = -size.height
    while (x < size.width) {
        drawLine(
            color = stripeColor,
            start = Offset(x, 0f),
            end = Offset(x + size.height, size.height),
            strokeWidth = stripe,
        )
        x += step
    }

    // Ben-day halftone dots, tucked into the top-right corner.
    val gap = 11.dp.toPx()
    val radius = 1.6.dp.toPx()
    val dotColor = P5.Acid.copy(alpha = 0.10f)
    var y = 0f
    var row = 0
    val maxY = size.height * 0.30f
    val minX = size.width * 0.60f
    while (y < maxY) {
        var dx = size.width - if (row % 2 == 0) 0f else gap / 2f
        while (dx > minX) {
            drawCircle(dotColor, radius, Offset(dx, y))
            dx -= gap
        }
        y += gap
        row++
    }
}

// ---------------------------------------------------------------------------------------------
// Section tag — a small skewed acid-green label
// ---------------------------------------------------------------------------------------------

@Composable
fun P5Tag(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = P5.Acid,
    contentColor: Color = P5.Ink,
) {
    Box(
        modifier
            .clip(ParallelogramShape(7.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(),
            color = contentColor,
            style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons — skewed parallelograms that pop on press
// ---------------------------------------------------------------------------------------------

@Composable
fun P5PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "press")
    val shape = ParallelogramShape(14.dp)
    val bg = if (enabled) P5.Acid else P5.Ink3
    val fg = if (enabled) P5.Ink else P5.Bone.copy(alpha = 0.4f)
    val edge = if (enabled) P5.Bone else P5.Ink3

    Box(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .height(56.dp)
            .clip(shape)
            .background(bg)
            .border(BorderStroke(2.dp, edge), shape)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            color = fg,
            style = MaterialTheme.typography.labelLarge.copy(
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black,
            ),
        )
    }
}

@Composable
fun P5OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "press")
    val shape = ParallelogramShape(12.dp)

    Box(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .height(52.dp)
            .clip(shape)
            .background(P5.Ink2)
            .border(BorderStroke(2.dp, P5.Acid), shape)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            color = P5.Acid,
            style = MaterialTheme.typography.labelLarge.copy(fontStyle = FontStyle.Italic),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Panel + banner
// ---------------------------------------------------------------------------------------------

@Composable
fun P5Panel(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val shape = p5PanelShape(14.dp)
    val bg = if (selected) P5.Acid else P5.Ink2
    val contentColor = if (selected) P5.Ink else P5.Bone
    val edge = if (selected) P5.Bone else P5.Ink3
    Surface(
        modifier = modifier,
        color = bg,
        contentColor = contentColor,
        shape = shape,
        border = BorderStroke(2.dp, edge),
    ) {
        content()
    }
}

@Composable
fun P5Banner(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    val accent = if (emphasized) P5.Danger else P5.Acid
    val shape = p5PanelShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(P5.Ink2)
            .border(BorderStroke(2.dp, accent), shape),
    ) {
        Box(
            Modifier
                .width(6.dp)
                .fillMaxHeight()
                .background(accent),
        )
        Text(
            text = text,
            color = P5.Bone,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Header — black slab with a diagonal green "line of sight" slash
// ---------------------------------------------------------------------------------------------

@Composable
fun P5Header(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    val drop = 16.dp
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val d = drop.toPx()
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height - d)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, P5.Ink)
                drawLine(
                    color = P5.Acid,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height - d),
                    strokeWidth = 6.dp.toPx(),
                )
            },
    ) {
        // Everything on the black slab defaults to white — including any action icons.
        CompositionLocalProvider(LocalContentColor provides P5.Bone) {
            Column(Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = P5.Bone,
                            )
                        }
                    } else {
                        Spacer(Modifier.width(14.dp))
                    }
                    Text(
                        text = title.uppercase(),
                        color = P5.Bone,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Black,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                    )
                    actions()
                }
                Spacer(Modifier.height(drop))
            }
        }
    }
}
