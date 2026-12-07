
package com.crossdevelop.todobranchapp.features.todolist.viewModels

import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.features.todolist.viewModels.TodoListUiState.Success

sealed class TodoListUiState {
    abstract val activeTodos: List<Todo>
    abstract val completedTodos: List<Todo>
    abstract val completedExpanded: Boolean

    data class Success(
        override val activeTodos: List<Todo>,
        override val completedTodos: List<Todo>,
        override val completedExpanded: Boolean
    ) : TodoListUiState()

    data class Loading(
        override val activeTodos: List<Todo>,
        override val completedTodos: List<Todo>,
        override val completedExpanded: Boolean
    ) : TodoListUiState()

    data object InitialLoad : TodoListUiState() {
        override val activeTodos: List<Todo> = emptyList()
        override val completedTodos: List<Todo> = emptyList()
        override val completedExpanded: Boolean = false
    }
}

fun TodoListUiState.showEmptyState(): Boolean {
    return this is Success &&
            !this.hasActiveTodos() &&
            !this.hasCompletedTodos()
}

fun TodoListUiState.hasActiveTodos() : Boolean {
    return this.activeTodos.isNotEmpty()
}

fun TodoListUiState.hasCompletedTodos() : Boolean {
    return this.completedTodos.isNotEmpty()
}
