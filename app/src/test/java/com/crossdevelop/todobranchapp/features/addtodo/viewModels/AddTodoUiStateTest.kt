package com.crossdevelop.todobranchapp.features.addtodo.viewModels

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.Test

class AddTodoUiStateTest {
    @Test
    fun readyAllowsSubmittingAnEmptyDraftForValidation() {
        val state = AddTodoUiState.Ready(name = "")

        assertThat(state.isSaving).isFalse()
        assertThat(state.canSubmit).isTrue()
    }

    @Test
    fun loadingDisablesSubmission() {
        val state = AddTodoUiState.Loading(name = "Buy milk")

        assertThat(state.isSaving).isTrue()
        assertThat(state.canSubmit).isFalse()
    }

    @Test
    fun errorAllowsRetry() {
        val state = AddTodoUiState.Error(name = "Buy milk", error = IllegalStateException())

        assertThat(state.isSaving).isFalse()
        assertThat(state.canSubmit).isTrue()
    }
}
