package com.crossdevelop.todobranchapp.features.addtodo.viewModels


internal sealed class AddTodoUiState {
    abstract val name: String

    data class Ready(override val name: String) : AddTodoUiState()
    data class Loading(override val name: String) : AddTodoUiState()
    data class Error(override val name: String, val error: Throwable) : AddTodoUiState()

    val isSaving: Boolean
        get() = this is Loading

    val canSubmit: Boolean
        get() = !isSaving
}
