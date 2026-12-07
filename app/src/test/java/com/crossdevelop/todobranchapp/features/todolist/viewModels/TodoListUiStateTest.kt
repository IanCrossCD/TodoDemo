package com.crossdevelop.todobranchapp.features.todolist.viewModels

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.crossdevelop.todobranchapp.core.models.Todo
import org.junit.Test

class TodoListUiStateTest {
    private val todo = Todo(id = 1, name = "Task", createdAt = 0)
    private val empty = TodoListUiState.Success(
        activeTodos = emptyList(),
        completedTodos = emptyList(),
        completedExpanded = false,
    )

    @Test
    fun sectionPredicatesUseTheirRespectiveLists() {
        val activeOnly = empty.copy(activeTodos = listOf(todo))
        val completedOnly = empty.copy(completedTodos = listOf(todo.copy(completed = true)))

        assertThat(empty.hasActiveTodos()).isFalse()
        assertThat(empty.hasCompletedTodos()).isFalse()
        assertThat(activeOnly.hasActiveTodos()).isTrue()
        assertThat(activeOnly.hasCompletedTodos()).isFalse()
        assertThat(completedOnly.hasActiveTodos()).isFalse()
        assertThat(completedOnly.hasCompletedTodos()).isTrue()
    }

    @Test
    fun emptyStateRequiresSuccessfulLoadAndNoTodosInEitherSection() {
        val loading = TodoListUiState.Loading(
            activeTodos = emptyList(),
            completedTodos = emptyList(),
            completedExpanded = false,
        )

        assertThat(TodoListUiState.InitialLoad.showEmptyState()).isFalse()
        assertThat(loading.showEmptyState()).isFalse()
        assertThat(empty.showEmptyState()).isTrue()
        assertThat(empty.copy(activeTodos = listOf(todo)).showEmptyState()).isFalse()
        assertThat(empty.copy(completedTodos = listOf(todo.copy(completed = true))).showEmptyState())
            .isFalse()
    }
}
