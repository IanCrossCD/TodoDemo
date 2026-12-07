package com.crossdevelop.todobranchapp.features.todolist.presentables

import android.os.Build
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.layout.onLayoutRectChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crossdevelop.todobranchapp.R
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.ui.components.ScreenScaffold
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing
import com.crossdevelop.todobranchapp.core.ui.theme.Spacing
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import com.crossdevelop.todobranchapp.features.todolist.presentables.components.TodoListEmptyState
import com.crossdevelop.todobranchapp.features.todolist.presentables.components.TodoRow
import com.crossdevelop.todobranchapp.features.todolist.presentables.components.TodoSectionDivider
import com.crossdevelop.todobranchapp.features.todolist.viewModels.TodoListEvent
import com.crossdevelop.todobranchapp.features.todolist.viewModels.TodoListUiState
import com.crossdevelop.todobranchapp.features.todolist.viewModels.TodoListViewModel
import com.crossdevelop.todobranchapp.features.todolist.viewModels.hasActiveTodos
import com.crossdevelop.todobranchapp.features.todolist.viewModels.hasCompletedTodos
import com.crossdevelop.todobranchapp.features.todolist.viewModels.showEmptyState

@Composable
internal fun TodoListScreen(
    snackbarHostState: SnackbarHostState,
    onAddTodo: () -> Unit,
    viewModel: TodoListViewModel = hiltViewModel(),
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsStateWithLifecycle()
    val context = LocalResources.current

    LaunchedEffect(event, context) {
        when (val current = event) {
            is TodoListEvent.Deleted -> {
                val result = snackbarHostState.showSnackbar(
                    message = context.getString(R.string.todo_deleted, current.todo.name),
                    actionLabel = context.getString(R.string.undo),
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undo(current.todo)
                }
            }

            TodoListEvent.ReadFailed -> {
                snackbarHostState.showSnackbar(
                    message = context.getString(R.string.todo_read_failed)
                )
            }

            TodoListEvent.TodoToggleFailed -> {
                snackbarHostState.showSnackbar(
                    message = context.getString(R.string.todo_update_failed)
                )
            }

            TodoListEvent.TodoDeleteFailed -> {
                snackbarHostState.showSnackbar(
                    message = context.getString(R.string.todo_delete_failed)
                )
            }

            null -> return@LaunchedEffect
        }
        viewModel.consumeEvent()
    }

    val actions = TodoListActions(
        add = onAddTodo,
        toggleCompletedSection = viewModel::toggleCompletedSection,
        toggle = viewModel::toggleTodoCompleted,
        delete = viewModel::deleteTodo
    )

    TodoListScreen(
        state = state,
        actions = actions
    )
}

@Composable
internal fun TodoListScreen(
    state: TodoListUiState,
    actions: TodoListActions,
) {
    val spacing = LocalSpacing.current
    val layoutDirection = LocalLayoutDirection.current
    val showEmptyState = state.showEmptyState()
    val scrollUnderTopBar = !showEmptyState && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val fabBottomClearance = 56.dp + spacing.large
    var addFabPixelPosition by remember { mutableStateOf<Offset?>(null) }

    ScreenScaffold(
        title = stringResource(R.string.todos_title),
        isLoading = state is TodoListUiState.Loading || state is TodoListUiState.InitialLoad,
        topBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
        topBarContainerColor = if (scrollUnderTopBar) {
            MaterialTheme.colorScheme.background.copy(alpha = 0.68f)
        } else {
            Color.Transparent
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = actions.add,
                shape = MaterialTheme.shapes.small,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = if (showEmptyState) {
                    Modifier.onLayoutRectChanged(debounceMillis = 0) { bounds ->
                        val position = bounds.positionInRoot
                        addFabPixelPosition = Offset(
                            x = position.x + bounds.width / 2f,
                            y = position.y.toFloat(),
                        )
                    }
                } else {
                    Modifier
                },
            ) {
                Text(
                    stringResource(R.string.add_todo_title)
                )
            }
        },
    ) { padding ->
        if (showEmptyState) {
            TodoListEmptyState(
                modifier = Modifier.fillMaxSize().padding(padding),
                bottomClearance = fabBottomClearance,
                addFabPixelPosition = { addFabPixelPosition },
            )
        } else {
            val topInset = padding.calculateTopPadding()
            val listModifier = Modifier
                .fillMaxSize()
                .padding(
                    start = padding.calculateStartPadding(layoutDirection),
                    end = padding.calculateEndPadding(layoutDirection),
                    bottom = padding.calculateBottomPadding(),
                )
            val listWithBlurModifier = if (scrollUnderTopBar) {
                listModifier.blur(
                    blurRadiusSpec = BlurRadiusSpec.linearGradient(
                        start = DpOffset(x = 0.dp, y = topInset * 0.5f),
                        end = DpOffset(x = 0.dp, y = topInset + spacing.small),
                        startRadius = 18.dp,
                        endRadius = 0.dp,
                    ),
                )
            } else {
                listModifier.padding(top = topInset)
            }
            LazyColumn(
                modifier = listWithBlurModifier,
                contentPadding = PaddingValues(
                    top = if (scrollUnderTopBar) {
                        topInset
                    } else {
                        0.dp
                    },
                    bottom = fabBottomClearance,
                ),
            ) {

                if (state.hasActiveTodos()) {
                    item(key = "upcoming", contentType = "upcomingHeader") {
                        TodoSectionDivider(title = stringResource(R.string.upcoming_todos), spacing = spacing)
                    }
                    todoRows(todos = state.activeTodos, actions = actions, spacing = spacing)
                }

                if (state.hasCompletedTodos()) {
                    item(key = "completed", contentType = "completedHeader") {
                        TodoSectionDivider(
                            title = stringResource(R.string.completed_todos),
                            expanded = state.completedExpanded,
                            onToggle = actions.toggleCompletedSection,
                            spacing = spacing,
                        )
                    }
                    if (state.completedExpanded) {
                        todoRows(todos = state.completedTodos, actions = actions, spacing = spacing)
                    }
                }
            }
        }
    }
}

private fun LazyListScope.todoRows(todos: List<Todo>, actions: TodoListActions, spacing: Spacing) {
    items(items = todos, key = { it.id }, contentType = { "todo" }) { todo ->
        TodoRow(
            todo = todo,
            onToggle = { actions.toggle(todo) },
            onDelete = { actions.delete(todo) },
            modifier = Modifier.animateItem(),
            spacing = spacing,
        )
    }
}

@PreviewLightDark
@Composable
private fun ListContentPreview() {
    val state = TodoListUiState.Success(
        activeTodos = listOf(
            Todo(
                id = 1,
                name = "Complete take home todo app",
                createdAt = 1
            )
        ),
        completedTodos = listOf(
            Todo(
                id = 2,
                name = "Walk the dog",
                createdAt = 0,
                completed = true
            )
        ),
        completedExpanded = true,
    )
    TodoAppTheme { TodoListScreen(state, TodoListActions()) }
}

@PreviewLightDark
@Composable
private fun ScrollableListPreview() {
    TodoAppTheme {
        TodoListScreen(
            state = TodoListUiState.Success(
                activeTodos = List(size = 20) { index ->
                    Todo(id = index.toLong(), name = "Todo ${index + 1}", createdAt = index.toLong())
                },
                completedTodos = emptyList(),
                completedExpanded = false,
            ),
            actions = TodoListActions(),
        )
    }
}

@PreviewLightDark
@Composable
private fun EmptyPreview() {
    val state = TodoListUiState.Success(
        activeTodos = emptyList(),
        completedTodos = emptyList(),
        completedExpanded = false
    )
    TodoAppTheme { TodoListScreen(state, TodoListActions()) }
}

@PreviewLightDark
@Composable
private fun LoadingPreview() {
    TodoAppTheme {
        TodoListScreen(
            state = TodoListUiState.Loading(
                activeTodos = emptyList(),
                completedTodos = emptyList(),
                completedExpanded = false,
            ),
            actions = TodoListActions(),
        )
    }
}
