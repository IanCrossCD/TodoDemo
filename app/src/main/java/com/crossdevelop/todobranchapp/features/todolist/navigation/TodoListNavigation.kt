package com.crossdevelop.todobranchapp.features.todolist.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.crossdevelop.todobranchapp.features.todolist.presentables.TodoListScreen

internal const val TodoListRoute = "todos"

internal fun NavController.navigateToTodoList(navOptions: NavOptions? = null) =
    navigate(TodoListRoute, navOptions)

internal fun NavGraphBuilder.todoListScreen(
    snackbarHostState: SnackbarHostState,
    onAddTodo: () -> Unit,
) {
    composable(route = TodoListRoute) {
        TodoListScreen(snackbarHostState = snackbarHostState, onAddTodo = onAddTodo)
    }
}
