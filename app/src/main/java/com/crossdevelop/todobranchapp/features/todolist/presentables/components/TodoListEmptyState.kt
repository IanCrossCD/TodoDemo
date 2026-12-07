package com.crossdevelop.todobranchapp.features.todolist.presentables.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onLayoutRectChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import com.crossdevelop.todobranchapp.R
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import kotlin.math.PI
import kotlin.math.atan2

@Composable
internal fun TodoListEmptyState(
    modifier: Modifier = Modifier,
    bottomClearance: Dp = 0.dp,
    addFabPixelPosition: () -> Offset? = { null },
) {
    val spacing = LocalSpacing.current
    val colors = MaterialTheme.colorScheme
    var origin by remember { mutableStateOf<Offset?>(null) }
    var messageBottom by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = modifier
            .onLayoutRectChanged(debounceMillis = 0) { bounds ->
                origin = bounds.positionInRoot.toOffset()
            }
            .drawWithCache {
                val button = addFabPixelPosition() ?: return@drawWithCache onDrawBehind {}
                val message = messageBottom ?: return@drawWithCache onDrawBehind {}
                val rootOrigin = origin ?: return@drawWithCache onDrawBehind {}
                val start = message - rootOrigin + Offset(x = 0f, y = spacing.medium.toPx())
                val toButton = button - rootOrigin - start
                if (toButton.y >= 48.dp.toPx()) {
                    cacheAddTodoArrow(
                        start = start,
                        end = start + toButton * 0.55f,
                        color = colors.primary,
                    )
                } else {
                    onDrawBehind {}
                }
            },
        propagateMinConstraints = true,
    ) {
        Column(
            modifier = Modifier.padding(
                start = spacing.large,
                end = spacing.large,
                bottom = bottomClearance,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = spacing.small,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = spacing.small)
                    .size(72.dp)
                    .background(color = colors.primary.copy(alpha = 0.12f), shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_checklist),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = colors.primary,
                )
            }
            Text(
                text = stringResource(R.string.todo_empty),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.todo_empty_message),
                modifier = Modifier.onLayoutRectChanged(debounceMillis = 0) { bounds ->
                    val position = bounds.positionInRoot
                    messageBottom = Offset(
                        x = position.x + bounds.width / 2f,
                        y = (position.y + bounds.height).toFloat(),
                    )
                },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * This is AI, I'll never be as good at canvas math as it.
 */
private fun CacheDrawScope.cacheAddTodoArrow(start: Offset, end: Offset, color: Color): DrawResult {
    val toTip = end - start
    val arrowLength = toTip.getDistance()
    val leafLength = minOf(22.dp.toPx(), arrowLength * 0.4f)
    val leafBase = end - toTip * (leafLength / arrowLength)
    val span = leafBase - start
    val approach = leafBase - span * 0.24f
    val shaft = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(
            start.x - span.x * 0.34f, start.y + span.y * 0.25f,
            start.x - span.x * 0.18f, start.y + span.y * 0.47f,
            start.x + span.x * 0.45f, start.y + span.y * 0.55f,
        )
        cubicTo(
            leafBase.x + span.x * 0.1f, start.y + span.y * 0.63f,
            approach.x, approach.y,
            leafBase.x, leafBase.y,
        )
    }
    val strokeWidth = 2.dp.toPx()
    val shaftStroke = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(intervals = floatArrayOf(0.25.dp.toPx(), 6.dp.toPx())),
    )

    val halfWidth = leafLength * 0.3f
    val leaf = Path().apply {
        moveTo(0f, 0f)
        cubicTo(
            leafLength * 0.12f, -halfWidth * 0.65f,
            leafLength * 0.25f, -halfWidth,
            leafLength * 0.4f, -halfWidth,
        )
        quadraticTo(leafLength * 0.6f, -halfWidth, leafLength, 0f)
        quadraticTo(leafLength * 0.6f, halfWidth, leafLength * 0.4f, halfWidth)
        cubicTo(
            leafLength * 0.25f, halfWidth,
            leafLength * 0.12f, halfWidth * 0.65f,
            0f, 0f,
        )
        close()
        moveTo(0f, 0f)
        lineTo(leafLength, 0f)
        moveTo(leafLength * 0.4f, 0f)
        lineTo(leafLength * 0.62f, halfWidth * 0.85f)
    }
    val angle = atan2(toTip.y, toTip.x) * (180f / PI.toFloat())
    val leafStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    return onDrawBehind {
        drawPath(path = shaft, color = color, style = shaftStroke)
        withTransform({
            translate(left = leafBase.x, top = leafBase.y)
            rotate(degrees = angle, pivot = Offset.Zero)
        }) {
            drawPath(path = leaf, color = color, style = leafStroke)
        }
    }
}

@PreviewLightDark
@Composable
private fun TodoListEmptyStatePreview() {
    TodoAppTheme {
        androidx.compose.material3.Surface {
            TodoListEmptyState()
        }
    }
}
