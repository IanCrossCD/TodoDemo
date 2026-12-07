package com.crossdevelop.todobranchapp.features.addtodo.presentables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crossdevelop.todobranchapp.R
import com.crossdevelop.todobranchapp.core.ui.components.ScreenScaffold
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import com.crossdevelop.todobranchapp.features.addtodo.presentables.components.AddTodoMenu
import com.crossdevelop.todobranchapp.features.addtodo.viewModels.AddTodoEvent
import com.crossdevelop.todobranchapp.features.addtodo.viewModels.AddTodoUiState
import com.crossdevelop.todobranchapp.features.addtodo.viewModels.AddTodoViewModel

@Composable
internal fun AddTodoScreen(
    snackbarHostState: SnackbarHostState,
    onClose: () -> Unit,
    viewModel: AddTodoViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsStateWithLifecycle()
    val resources = LocalResources.current

    LaunchedEffect(event, resources) {
        when (val current = event) {
            AddTodoEvent.Saved -> onClose()
            AddTodoEvent.SaveFailed -> {
                snackbarHostState.showSnackbar(message = resources.getString(R.string.todo_add_failed))
            }

            is AddTodoEvent.DemoTodosImported -> {
                val message = if (current.count == 0) {
                    resources.getString(R.string.todo_import_demo_empty)
                } else {
                    resources.getQuantityString(
                        R.plurals.todo_import_demo_success,
                        current.count,
                        current.count
                    )
                }
                snackbarHostState.showSnackbar(message = message)
            }

            AddTodoEvent.DemoTodoImportFailed -> {
                snackbarHostState.showSnackbar(message = resources.getString(R.string.todo_import_demo_failed))
            }

            null -> return@LaunchedEffect
        }
        viewModel.consumeEvent()
    }

    val actions = AddTodoActions(
        changeName = viewModel::changeName,
        submit = viewModel::submit,
        importDemoTodos = viewModel::importDemoTodos,
        close = onClose,
    )

    AddTodoScreen(
        state = state,
        actions = actions,
    )
}

@Composable
internal fun AddTodoScreen(
    state: AddTodoUiState,
    actions: AddTodoActions,
) {
    ScreenScaffold(
        title = stringResource(R.string.add_todo_title),
        isLoading = state.isSaving,
        topBarNavigationIcon = {
            IconButton(onClick = actions.close) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = stringResource(id = R.string.close),
                )
            }
        },
        topBarActions = {
            AddTodoMenu(enabled = state.canSubmit, onImportDemoTodos = actions.importDemoTodos)
        },
        applyContentPadding = true,
    ) {

        val focus = remember { FocusRequester() }
        val spacing = LocalSpacing.current
        val nameError = if (state is AddTodoUiState.Error) {
            stringResource(R.string.todo_name_required)
        } else {
            null
        }

        Column(
            modifier = Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.medium + spacing.extraSmall),
            verticalArrangement = Arrangement.spacedBy(spacing.small + spacing.extraSmall),
        ) {

            OutlinedTextField(
                value = state.name,
                onValueChange = actions.changeName,
                singleLine = true,
                enabled = state.canSubmit,
                isError = nameError != null,
                label = {
                    Text(text = stringResource(R.string.todo_name_label))
                },
                supportingText = if (nameError != null) {
                    {
                        Text(text = nameError)
                    }
                } else {
                    null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus)
                    .semantics {
                        if (nameError != null) {
                            error(nameError)
                        }
                    },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (state.canSubmit) {
                            actions.submit()
                        }
                    },
                ),
            )

            Button(
                onClick = actions.submit,
                enabled = state.canSubmit,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = spacing.extraSmall),
            ) {
                Text(text = stringResource(R.string.add_todo_submit))
            }
        }
    }
}

@Composable
private fun AddTodoScreenPreview(state: AddTodoUiState) {
    TodoAppTheme {
        AddTodoScreen(state = state, actions = AddTodoActions())
    }
}

private const val PreviewTodoName = "Buy milk"

@PreviewLightDark
@Composable
private fun EditablePreview() =
    AddTodoScreenPreview(state = AddTodoUiState.Ready(name = PreviewTodoName))

@PreviewLightDark
@Composable
private fun SavingPreview() =
    AddTodoScreenPreview(state = AddTodoUiState.Loading(name = PreviewTodoName))

@PreviewLightDark
@Composable
private fun ErrorPreview() = AddTodoScreenPreview(
    state = AddTodoUiState.Error(name = "", error = IllegalArgumentException()),
)
