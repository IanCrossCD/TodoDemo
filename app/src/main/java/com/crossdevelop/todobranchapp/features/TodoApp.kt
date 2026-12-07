package com.crossdevelop.todobranchapp.features

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import com.crossdevelop.todobranchapp.features.addtodo.navigation.AddTodoRoute
import com.crossdevelop.todobranchapp.features.addtodo.navigation.addTodoScreen
import com.crossdevelop.todobranchapp.features.addtodo.navigation.navigateToAddTodo
import com.crossdevelop.todobranchapp.features.todolist.navigation.TodoListRoute
import com.crossdevelop.todobranchapp.features.todolist.navigation.todoListScreen

@Composable
internal fun TodoApp() {
    TodoAppTheme {
        val spacing = LocalSpacing.current
        val colors = MaterialTheme.colorScheme

        val navController = rememberNavController()
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

        val snackbarHostState = remember { SnackbarHostState() }
        val snackbarBottomPadding = if (currentRoute == TodoListRoute) {
            56.dp + spacing.medium
        } else {
            0.dp
        }

        Scaffold(
            // The screen app bar handles the top inset so content can draw behind the status bar.
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
                sides = WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
            ),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .imePadding()
                        .padding(bottom = snackbarBottomPadding),
                )
            },
        ) { contentPadding ->
            NavHost(
                navController = navController,
                startDestination = TodoListRoute,
                modifier = Modifier
                    .background(colors.background)
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding),
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
            ) {
                todoListScreen(
                    snackbarHostState = snackbarHostState,
                    onAddTodo = {
                        if (navController.currentDestination?.route == TodoListRoute) {
                            navController.navigateToAddTodo()
                        }
                    },
                )
                addTodoScreen(
                    snackbarHostState = snackbarHostState,
                    onClose = {
                        if (navController.currentDestination?.route == AddTodoRoute) {
                            navController.popBackStack()
                        }
                    },
                )
            }
        }
    }
}
