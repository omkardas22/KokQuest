package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalKokQuestColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun Chunky3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = LocalKokQuestColors.current.crimsonDeep,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    cornerRadius: Dp = 16.dp,
    lipHeight: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "chunky_press_offset"
    )
    val effectiveContainer = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveShadow = if (enabled) shadowColor else LocalKokQuestColors.current.cardBorder
    val effectiveContent = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .background(effectiveShadow, RoundedCornerShape(cornerRadius))
        )
        // Top interactive face
        Surface(
            color = effectiveContainer,
            contentColor = effectiveContent,
            shape = RoundedCornerShape(cornerRadius),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lipHeight)
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(cornerRadius))
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun Chunky3DCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalKokQuestColors.current.cardBorder,
    lipColor: Color = LocalKokQuestColors.current.cardShadowLip,
    cornerRadius: Dp = 18.dp,
    lipHeight: Dp = 3.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .background(lipColor, shape)
        )
        val cardModifier = Modifier
            .fillMaxWidth()
            .padding(bottom = lipHeight)
            .clip(shape)
            .background(containerColor, shape)
            .border(BorderStroke(1.5.dp, borderColor), shape)
            .let { base ->
                if (onClick != null) {
                    base.clickable(onClick = onClick)
                } else {
                    base
                }
            }
        Column(
            modifier = cardModifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Geometric Tripuri Risa handloom woven diamond band rendered on Compose Canvas.
 */
@Composable
fun RisaPatternStrip(
    modifier: Modifier = Modifier,
    height: Dp = 12.dp
) {
    val ext = LocalKokQuestColors.current
    val crimson = ext.crimson
    val marigold = ext.marigold
    val emerald = ext.emerald
    val cream = MaterialTheme.colorScheme.surface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val h = size.height
        val w = size.width
        drawRect(color = crimson)
        val step = h * 1.4f
        var x = 0f
        var idx = 0
        while (x < w + step) {
            val cx = x + step / 2f
            val cy = h / 2f
            val rx = h * 0.48f
            val ry = h * 0.42f
            val diamond = Path().apply {
                moveTo(cx, cy - ry)
                lineTo(cx + rx, cy)
                lineTo(cx, cy + ry)
                lineTo(cx - rx, cy)
                close()
            }
            drawPath(diamond, color = if (idx % 2 == 0) marigold else emerald)
            val inner = Path().apply {
                moveTo(cx, cy - ry * 0.45f)
                lineTo(cx + rx * 0.45f, cy)
                lineTo(cx, cy + ry * 0.45f)
                lineTo(cx - rx * 0.45f, cy)
                close()
            }
            drawPath(inner, color = cream)
            x += step
            idx++
        }
    }
}

/**
 * Pitch contour visual cue for Kokborok high-tone (-h) vs low/level-tone contrasts.
 */
@Composable
fun PitchContourBadge(
    isHighTone: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalKokQuestColors.current
    val accentColor = if (isHighTone) ext.crimson else ext.teal
    val bgColor = if (isHighTone) ext.crimsonSoft else ext.tealSoft

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .height(22.dp)
                .fillMaxWidth(0.22f)
        ) {
            val path = Path()
            if (isHighTone) {
                path.moveTo(4f, size.height * 0.78f)
                path.cubicTo(
                    size.width * 0.38f, size.height * 0.75f,
                    size.width * 0.62f, size.height * 0.18f,
                    size.width - 4f, size.height * 0.15f
                )
            } else {
                path.moveTo(4f, size.height * 0.68f)
                path.cubicTo(
                    size.width * 0.35f, size.height * 0.64f,
                    size.width * 0.65f, size.height * 0.72f,
                    size.width - 4f, size.height * 0.70f
                )
            }
            drawPath(
                path = path,
                color = accentColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            val endY = if (isHighTone) size.height * 0.15f else size.height * 0.70f
            drawCircle(color = accentColor, radius = 5f, center = Offset(size.width - 4f, endY))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor
        )
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val speed: Float,
    val radius: Float,
    val phase: Float,
    val colorIndex: Int
)

@Composable
fun ConfettiBurstOverlay(
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger) return
    val ext = LocalKokQuestColors.current
    val palette = listOf(ext.crimson, ext.marigold, ext.emerald, ext.teal)
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        List(44) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                speed = 0.6f + rng.nextFloat() * 0.9f,
                radius = 6f + rng.nextFloat() * 8f,
                phase = rng.nextFloat() * 2f * PI.toFloat(),
                colorIndex = it % 4
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2200, easing = LinearEasing))
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = (1f - t).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = p.xFraction * size.width + sin(t * 9f + p.phase) * 28f
            val y = -20f + t * p.speed * (size.height + 80f)
            val wobble = cos(t * 12f + p.phase)
            drawCircle(
                color = palette[p.colorIndex].copy(alpha = alpha),
                radius = p.radius * (0.7f + 0.3f * kotlin.math.abs(wobble)),
                center = Offset(x, y)
            )
        }
    }
}
