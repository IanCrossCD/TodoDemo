package com.crossdevelop.todobranchapp.features.todolist.viewModels

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.data.fakes.FakeTodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val repository = FakeTodoRepository()
    private val viewModel by lazy { TodoListViewModel(repository = repository) }

    private val active = Todo(id = 1, name = "Buy milk", createdAt = 1)
    private val completed = Todo(id = 2, name = "Buy tea", createdAt = 2, completed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun partitionsRepositoryTodosAndKeepsSectionExpansionAcrossUpdates() = runTest(dispatcher) {
        viewModel.state.test {

            assertThat(awaitItem()).isEqualTo(TodoListUiState.InitialLoad)
            repository.observations.value = Result.success(listOf(completed, active))
            val loaded = awaitItem()

            assertThat(loaded.activeTodos).containsExactly(active)
            assertThat(loaded.completedTodos).containsExactly(completed)
            assertThat(loaded.completedExpanded).isFalse()

            viewModel.toggleCompletedSection()
            assertThat(awaitItem().completedExpanded).isTrue()

            val newlyCompleted = active.copy(completed = true)
            repository.observations.value = Result.success(listOf(completed, newlyCompleted))
            val updated = awaitItem()

            assertThat(updated.activeTodos).isEmpty()
            assertThat(updated.completedTodos).containsExactly(completed, newlyCompleted)
            assertThat(updated.completedExpanded).isTrue()

            viewModel.toggleCompletedSection()
            assertThat(awaitItem().completedExpanded).isFalse()
        }
    }

    @Test
    fun readFailureLeavesListsAndEmitsConsumableEvent() = runTest(dispatcher) {
        viewModel.state.test {

            assertThat(awaitItem()).isEqualTo(TodoListUiState.InitialLoad)
            repository.observations.value = Result.success(listOf(completed, active))
            assertThat(awaitItem().activeTodos).containsExactly(active)

            viewModel.event.test {

                assertThat(awaitItem()).isNull()
                repository.observations.value = Result.failure(IllegalStateException("Read failed"))
                assertThat(awaitItem()).isEqualTo(TodoListEvent.ReadFailed)
                expectNoEvents()
                assertThat(viewModel.state.value.activeTodos).containsExactly(active)
                assertThat(viewModel.state.value.completedTodos).containsExactly(completed)
                viewModel.consumeEvent()
                assertThat(awaitItem()).isNull()
            }
        }
    }

    @Test
    fun toggleDeleteAndUndoForwardTodoDetailsToRepository() = runTest(dispatcher) {
        viewModel.event.test {

            assertThat(awaitItem()).isNull()
            viewModel.toggleTodoCompleted(todo = active)
            viewModel.toggleTodoCompleted(todo = completed)
            runCurrent()
            assertThat(repository.completionChanges).containsExactly(
                active.id to true,
                completed.id to false,
            )
            expectNoEvents()

            viewModel.deleteTodo(todo = completed)
            assertThat(awaitItem()).isEqualTo(TodoListEvent.Deleted(todo = completed))
            assertThat(repository.deletedIds).containsExactly(completed.id)
            viewModel.consumeEvent()
            assertThat(awaitItem()).isNull()

            viewModel.undo(todo = completed)
            runCurrent()
            assertThat(repository.restoredTodos).containsExactly(completed)
            expectNoEvents()
        }
    }

    @Test
    fun writeFailuresEmitEventsAndKeepObservedTodos() = runTest(dispatcher) {
        repository.onWrite = { error("Write failed") }
        viewModel.state.test states@{

            assertThat(awaitItem()).isEqualTo(TodoListUiState.InitialLoad)
            repository.observations.value = Result.success(listOf(active))
            assertThat(awaitItem().activeTodos).containsExactly(active)

            viewModel.event.test {

                assertThat(awaitItem()).isNull()
                viewModel.deleteTodo(todo = active)
                assertThat(awaitItem()).isEqualTo(TodoListEvent.TodoDeleteFailed)
                viewModel.consumeEvent()
                assertThat(awaitItem()).isNull()

                viewModel.toggleTodoCompleted(todo = active)
                assertThat(awaitItem()).isEqualTo(TodoListEvent.TodoToggleFailed)
                viewModel.consumeEvent()
                assertThat(awaitItem()).isNull()

                viewModel.undo(todo = active)
                assertThat(awaitItem()).isEqualTo(TodoListEvent.TodoToggleFailed)
                this@states.expectNoEvents()
                assertThat(viewModel.state.value.activeTodos).containsExactly(active)
            }
        }
    }
}
