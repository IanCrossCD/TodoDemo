package com.crossdevelop.todobranchapp.features.addtodo.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crossdevelop.todobranchapp.core.data.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

internal sealed interface AddTodoEvent {
    data object Saved : AddTodoEvent
    data object SaveFailed : AddTodoEvent
    data class DemoTodosImported(val count: Int) : AddTodoEvent
    data object DemoTodoImportFailed : AddTodoEvent
}

@HiltViewModel
internal class AddTodoViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val repository: TodoRepository,
) : ViewModel() {

    private companion object {
        const val TODO_NAME = "add.name"
    }

    private val todoName = savedState.getMutableStateFlow(key = TODO_NAME, initialValue = "")

    private val _state =
        MutableStateFlow<AddTodoUiState>(AddTodoUiState.Ready(name = todoName.value))
    val state: StateFlow<AddTodoUiState> = _state.asStateFlow()

    private val _event = MutableStateFlow<AddTodoEvent?>(null)
    val event: StateFlow<AddTodoEvent?> = _event.asStateFlow()

    init {
        viewModelScope.launch {
            todoName.collect { name ->
                _state.update { current ->
                    when (current) {
                        is AddTodoUiState.Ready -> current.copy(name = name)
                        is AddTodoUiState.Loading -> current.copy(name = name)
                        is AddTodoUiState.Error -> if (current.name == name) {
                            current
                        } else {
                            // input has changed, reset the error
                            AddTodoUiState.Ready(name = name)
                        }
                    }
                }
            }
        }
    }

    fun consumeEvent() {
        _event.value = null
    }

    fun changeName(name: String) {
        savedState[TODO_NAME] = name
    }

    fun submit() {
        if (state.value.isSaving) {
            return
        }

        val name = todoName.value.trim()
        if (name.isBlank()) {
            _state.update {
                AddTodoUiState.Error(
                    name = it.name,
                    error = IllegalArgumentException("Name cannot be blank"),
                )
            }
            return
        }

        _state.update { AddTodoUiState.Loading(name = it.name) }

        viewModelScope.launch {
            try {
                repository.add(name = name)
                todoName.value = ""
                _event.value = AddTodoEvent.Saved
            } catch (_: CancellationException) {
                // No-op, repo should finish
            } catch (e: Exception) {
                Timber.e(e, "Failed to add todo")
                _event.value = AddTodoEvent.SaveFailed
            } finally {
                _state.update { AddTodoUiState.Ready(name = it.name) }
            }
        }
    }

    fun importDemoTodos() {
        if (state.value.isSaving) {
            return
        }

        _state.value = AddTodoUiState.Loading(name = todoName.value)
        viewModelScope.launch {
            try {
                val count = repository.importDemoTodos()
                _event.value = AddTodoEvent.DemoTodosImported(count = count)
            } catch (_: CancellationException) {
                // No-op, repo should finish
            } catch (e: Exception) {
                Timber.e(e, "Failed to import demo todos")
                _event.value = AddTodoEvent.DemoTodoImportFailed
            } finally {
                _state.update { AddTodoUiState.Ready(name = it.name) }
            }
        }
    }
}
