package com.crossdevelop.todobranchapp.features.todolist.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crossdevelop.todobranchapp.core.data.TodoRepository
import com.crossdevelop.todobranchapp.core.models.Todo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

internal sealed interface TodoListEvent {
    data object ReadFailed : TodoListEvent
    data object TodoToggleFailed : TodoListEvent
    data object TodoDeleteFailed : TodoListEvent
    data class Deleted(val todo: Todo) : TodoListEvent
}

@HiltViewModel
internal class TodoListViewModel @Inject constructor(
    private val repository: TodoRepository
) : ViewModel() {

    private val expanded = MutableStateFlow(false)

    private val todos = repository.todos
        .catch { error ->
            Timber.e(error, "Failed to observe todos")
            if (error is CancellationException) return@catch
            _event.value = TodoListEvent.ReadFailed
        }

    val state: StateFlow<TodoListUiState> = combine(todos, expanded) { items, isExpanded ->
        val (completed, active) = items.partition { it.completed }
        TodoListUiState.Success(
            activeTodos = active,
            completedTodos = completed,
            completedExpanded = isExpanded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoListUiState.InitialLoad
    )

    // This can cause delete todo events to overwrite old ones.
    //  This is intentional for now. swipe to delete is not intended for bulk delete events.
    //  The delete feature should be revisted as well if this is a violation
    private val _event = MutableStateFlow<TodoListEvent?>(null)
    val event: StateFlow<TodoListEvent?> = _event.asStateFlow()

    fun consumeEvent() {
        _event.value = null
    }

    fun toggleCompletedSection() {
        expanded.update { !it }
    }

    fun toggleTodoCompleted(todo: Todo) {
        viewModelScope.launch {
            try {
                repository.toggleCompleted(todo.id, !todo.completed)
            } catch (e: CancellationException) {
                Timber.e(e, "Failed to change todo completion : Cancelled")
            } catch (e: Exception) {
                Timber.e(e, "Failed to change todo completion")
                _event.value = TodoListEvent.TodoToggleFailed
            }
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            try {
                repository.delete(todo.id)
                _event.value = TodoListEvent.Deleted(todo)
            } catch (e: CancellationException) {
                Timber.e(e, "Failed to delete todo : Cancelled")
            } catch (e: Exception) {
                Timber.e(e, "Failed to delete todo")
                _event.value = TodoListEvent.TodoDeleteFailed
            }
        }
    }

    fun undo(todo: Todo) {
        viewModelScope.launch {
            try {
                repository.restore(todo)
            } catch (e: CancellationException) {
                Timber.e(e, "Failed to restore todo : Cancelled")
            } catch (e: Exception) {
                Timber.e(e, "Failed to restore todo")
                _event.value = TodoListEvent.TodoToggleFailed
            }
        }
    }

}
