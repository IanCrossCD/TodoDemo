package com.crossdevelop.todobranchapp.features.addtodo.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.SnackbarHostState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.crossdevelop.todobranchapp.features.addtodo.presentables.AddTodoScreen

internal const val AddTodoRoute = "add-todo"

internal fun NavController.navigateToAddTodo(navOptions: NavOptions? = null) {
    navigate(route = AddTodoRoute, navOptions = navOptions)
}

internal fun NavGraphBuilder.addTodoScreen(
    snackbarHostState: SnackbarHostState,
    onClose: () -> Unit,
) {
    composable(
        route = AddTodoRoute,
        enterTransition = {
            slideInVertically(
                animationSpec = tween(durationMillis = 300),
                initialOffsetY = { height -> height },
            )
        },
        popExitTransition = {
            slideOutVertically(
                animationSpec = tween(durationMillis = 250),
                targetOffsetY = { height -> height },
            )
        },
    ) {
        AddTodoScreen(snackbarHostState = snackbarHostState, onClose = onClose)
    }
}
