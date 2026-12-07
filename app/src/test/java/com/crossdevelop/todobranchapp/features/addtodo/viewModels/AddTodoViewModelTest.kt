package com.crossdevelop.todobranchapp.features.addtodo.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import com.crossdevelop.todobranchapp.core.data.fakes.FakeTodoRepository
import kotlinx.coroutines.CompletableDeferred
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
class AddTodoViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeTodoRepository()
    private val savedState = SavedStateHandle()
    private val viewModel by lazy {
        AddTodoViewModel(savedState = savedState, repository = repository)
    }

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
    fun observesRestoredDraftAndChangesFromEitherSource() = runTest(dispatcher) {
        savedState[DraftKey] = "Existing draft"

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "Existing draft"))
            viewModel.changeName(name = "Typed draft")
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "Typed draft"))
            assertThat(savedState.get<String>(key = DraftKey)).isEqualTo("Typed draft")
            savedState[DraftKey] = "Updated draft"
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "Updated draft"))
        }
    }

    @Test
    fun blankSubmissionShowsValidationErrorUntilDraftChanges() = runTest(dispatcher) {
        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = ""))
            viewModel.changeName(name = "  ")
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "  "))

            viewModel.submit()
            val error = awaitItem() as AddTodoUiState.Error
            assertThat(error.name).isEqualTo("  ")
            assertThat(error.error).isInstanceOf<IllegalArgumentException>()
            assertThat(repository.addedNames).isEmpty()

            viewModel.changeName(name = "Buy milk")
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "Buy milk"))
        }
    }

    @Test
    fun savesTrimmedNameAndClearsDraftAfterCommit() = runTest(dispatcher) {
        val commit = CompletableDeferred<Unit>()
        repository.onWrite = { commit.await() }
        savedState[DraftKey] = "  Buy milk  "

        viewModel.state.test states@{
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "  Buy milk  "))
            runCurrent()
            viewModel.event.test {
                assertThat(awaitItem()).isNull()
                viewModel.submit()
                runCurrent()

                assertThat(this@states.awaitItem()).isEqualTo(
                    AddTodoUiState.Loading(name = "  Buy milk  "),
                )
                assertThat(repository.addedNames).containsExactly("Buy milk")
                assertThat(savedState.get<String>(key = DraftKey)).isEqualTo("  Buy milk  ")
                expectNoEvents()

                commit.complete(Unit)
                assertThat(awaitItem()).isEqualTo(AddTodoEvent.Saved)
                runCurrent()
                assertThat(this@states.expectMostRecentItem()).isEqualTo(AddTodoUiState.Ready(name = ""))
                assertThat(savedState.get<String>(key = DraftKey)).isEqualTo("")
                viewModel.consumeEvent()
                assertThat(awaitItem()).isNull()
            }
        }
    }

    @Test
    fun pendingSaveIgnoresAnotherSubmitAndDemoImport() = runTest(dispatcher) {
        val commit = CompletableDeferred<Unit>()
        repository.onWrite = { commit.await() }
        savedState[DraftKey] = "Buy milk"

        viewModel.event.test {
            assertThat(awaitItem()).isNull()
            viewModel.submit()
            viewModel.submit()
            viewModel.importDemoTodos()
            runCurrent()

            assertThat(viewModel.state.value).isEqualTo(AddTodoUiState.Loading(name = "Buy milk"))
            assertThat(repository.addedNames).containsExactly("Buy milk")
            assertThat(repository.importCalls).isEqualTo(0)
            expectNoEvents()

            commit.complete(Unit)
            assertThat(awaitItem()).isEqualTo(AddTodoEvent.Saved)
        }
    }

    @Test
    fun failedSaveKeepsUntrimmedDraftAndAllowsRetry() = runTest(dispatcher) {
        repository.onWrite = { error("Write failed") }
        viewModel.changeName(name = " task ")

        viewModel.event.test {
            assertThat(awaitItem()).isNull()
            viewModel.submit()
            assertThat(awaitItem()).isEqualTo(AddTodoEvent.SaveFailed)
            assertThat(viewModel.state.value).isEqualTo(AddTodoUiState.Ready(name = " task "))
            assertThat(savedState.get<String>(key = DraftKey)).isEqualTo(" task ")
            viewModel.consumeEvent()
            assertThat(awaitItem()).isNull()

            repository.onWrite = {}
            viewModel.submit()
            assertThat(awaitItem()).isEqualTo(AddTodoEvent.Saved)
            runCurrent()
            assertThat(viewModel.state.value).isEqualTo(AddTodoUiState.Ready(name = ""))
            assertThat(repository.addedNames).containsExactly("task", "task")
        }
    }

    @Test
    fun importReportsCountAndKeepsDraft() = runTest(dispatcher) {
        val count = CompletableDeferred<Int>()
        repository.onImport = { count.await() }
        savedState[DraftKey] = "Draft"

        viewModel.state.test states@{
            assertThat(awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "Draft"))
            viewModel.event.test {
                assertThat(awaitItem()).isNull()
                viewModel.importDemoTodos()
                viewModel.importDemoTodos()
                viewModel.submit()
                runCurrent()

                assertThat(this@states.awaitItem()).isEqualTo(AddTodoUiState.Loading(name = "Draft"))
                assertThat(repository.importCalls).isEqualTo(1)
                assertThat(repository.addedNames).isEmpty()
                expectNoEvents()

                count.complete(2)
                assertThat(awaitItem()).isEqualTo(AddTodoEvent.DemoTodosImported(count = 2))
                assertThat(this@states.awaitItem()).isEqualTo(AddTodoUiState.Ready(name = "Draft"))
                assertThat(savedState.get<String>(key = DraftKey)).isEqualTo("Draft")
            }
        }
    }

    @Test
    fun failedImportReportsFailureAndKeepsDraft() = runTest(dispatcher) {
        repository.onImport = { error("Import failed") }
        savedState[DraftKey] = "Draft"

        viewModel.event.test {
            assertThat(awaitItem()).isNull()
            viewModel.importDemoTodos()
            assertThat(awaitItem()).isEqualTo(AddTodoEvent.DemoTodoImportFailed)
            assertThat(viewModel.state.value).isEqualTo(AddTodoUiState.Ready(name = "Draft"))
            assertThat(savedState.get<String>(key = DraftKey)).isEqualTo("Draft")
        }
    }

    private companion object {
        const val DraftKey = "add.name"
    }
}
