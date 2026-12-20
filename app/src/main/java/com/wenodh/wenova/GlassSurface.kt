package com.wenodh.wenova

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLayoutDirection
import com.wenodh.wenova.data.ThemeStyle

/**
 * Adds a restrained glass edge/reflection treatment to a translucent Material surface.
 * It deliberately does not blur the backdrop: Compose has no universal backdrop blur,
 * and a per-card RenderEffect would be expensive and inconsistent across Android versions.
 */
@androidx.compose.runtime.Composable
fun Modifier.wenovaGlassSurface(shape: Shape): Modifier {
    if (LocalWenovaThemeStyle.current != ThemeStyle.LIQUID_GLASS) return this
    val layoutDirection = LocalLayoutDirection.current
    return this.shadow(elevation = 8.dp, shape = shape, clip = false).drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        val outlinePath = Path().apply {
            when (outline) {
                is Outline.Rectangle -> addRect(outline.rect)
                is Outline.Rounded -> addRoundRect(outline.roundRect)
                is Outline.Generic -> addPath(outline.path)
            }
        }
        drawPath(
            path = outlinePath,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.14f),
                0.42f to Color.White.copy(alpha = 0.035f),
                1f to Color.Transparent,
                startY = 0f,
                endY = size.height
            )
        )
        drawPath(
            path = outlinePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.20f)
                )
            ),
            style = Stroke(width = 1.dp.toPx())
        )
        val inset = 18.dp.toPx()
        drawLine(
            color = Color.White.copy(alpha = 0.18f),
            start = Offset(inset, 1.dp.toPx()),
            end = Offset((size.width - inset).coerceAtLeast(inset), 1.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
    }
}
