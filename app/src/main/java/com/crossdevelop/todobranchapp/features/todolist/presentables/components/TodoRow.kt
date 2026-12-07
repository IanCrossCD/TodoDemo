package com.crossdevelop.todobranchapp.features.todolist.presentables.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.crossdevelop.todobranchapp.R
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing
import com.crossdevelop.todobranchapp.core.ui.theme.Spacing
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme

@Composable
internal fun TodoRow(
    todo: Todo,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier,
    spacing: Spacing = LocalSpacing.current,
) {

    val rowStartPadding = spacing.medium + spacing.extraSmall

    val swipeThreshold = SwipeToDismissBoxDefaults.positionalThreshold
    val swipeState = remember(todo.id, swipeThreshold) {
        SwipeToDismissBoxState(
            initialValue = SwipeToDismissBoxValue.Settled,
            positionalThreshold = swipeThreshold
        )
    }
    if (swipeState.settledValue != SwipeToDismissBoxValue.Settled) {
        LaunchedEffect(swipeState) {
            onDelete()
            swipeState.reset()
        }
    }
    val deleteDescription = stringResource(R.string.todo_delete_action, todo.name)
    SwipeToDismissBox(
        state = swipeState,
        modifier = modifier,
        gesturesEnabled = true,
        backgroundContent = {
            val alignment = if (swipeState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                Alignment.CenterStart
            } else {
                Alignment.CenterEnd
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = rowStartPadding),
                contentAlignment = alignment
            ) {
                Text(stringResource(R.string.delete))
            }
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .toggleable(
                    value = todo.completed,
                    enabled = true,
                    role = Role.Checkbox,
                    onValueChange = { onToggle() },
                )
                .semantics {
                    customActions = listOf(CustomAccessibilityAction(deleteDescription) {
                        onDelete()
                        true
                    })
                }
                .padding(start = rowStartPadding, end = spacing.small)
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = todo.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )
            Checkbox(
                checked = todo.completed,
                enabled = true,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.secondary,
                    uncheckedColor = MaterialTheme.colorScheme.secondary,
                    checkmarkColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier.minimumInteractiveComponentSize(),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TodoRowPreview() {
    TodoAppTheme {
        Surface {
            Column {
                TodoRow(
                    todo = Todo(id = 1, name = "Buy milk", createdAt = 0),
                    onToggle = {},
                    onDelete = {},
                    modifier = Modifier,
                )
                TodoRow(
                    todo = Todo(id = 2, name = "Walk the dog", createdAt = 0, completed = true),
                    onToggle = {},
                    onDelete = {},
                    modifier = Modifier,
                )
            }
        }
    }
}
