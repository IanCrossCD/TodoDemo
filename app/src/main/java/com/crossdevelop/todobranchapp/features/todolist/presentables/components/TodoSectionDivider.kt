package com.crossdevelop.todobranchapp.features.todolist.presentables.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.crossdevelop.todobranchapp.R
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing
import com.crossdevelop.todobranchapp.core.ui.theme.Spacing
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun TodoSectionDivider(
    title: String,
    expanded: Boolean = false,
    onToggle: (() -> Unit)? = null,
    spacing: Spacing = LocalSpacing.current,
) {
    val toggleModifier = if (onToggle != null) {
        val description = stringResource(
            if (expanded) {
                R.string.completed_expanded
            } else {
                R.string.completed_collapsed
            }
        )
        Modifier
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { stateDescription = description }
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = onToggle == null) { heading() }
            .then(toggleModifier)
            .heightIn(min = 48.dp)
            .padding(horizontal = spacing.medium + spacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title.uppercase(),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
        )
        if (onToggle != null) {
            val rotationDegrees by animateFloatAsState(
                targetValue = if (expanded) {
                    180f
                } else {
                    0f
                },
                label = "Section arrow rotation",
            )
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { rotationZ = rotationDegrees },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TodoSectionDividerPreview() {
    TodoAppTheme {
        androidx.compose.material3.Surface {
            androidx.compose.foundation.layout.Column {
                TodoSectionDivider(title = "Upcoming")
                TodoSectionDivider(title = "Completed", expanded = false, onToggle = {})
                TodoSectionDivider(title = "Completed", expanded = true, onToggle = {})
            }
        }
    }
}
