package com.crossdevelop.todobranchapp.core.data

import android.app.Application
import androidx.room.Room
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.message
import com.crossdevelop.todobranchapp.core.database.TodoDatabase
import com.crossdevelop.todobranchapp.core.network.TodoService
import com.crossdevelop.todobranchapp.core.network.responses.TodoResponse
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class RoomTodoEntityRepositoryTest {
    private lateinit var db: TodoDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            context = RuntimeEnvironment.getApplication(),
            klass = TodoDatabase::class.java,
        ).build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun writesFlowFromRoomInCreationOrderAndUndoRestoresIdentity() = runTest {
        val repository = TodoRepositoryImpl(
            database = db.todos(),
            applicationScope = backgroundScope,
            network = FakeTodoService(),
        )
        repository.todos.test {
            assertThat(awaitItem()).isEmpty()
            repository.add(name = "milk")
            val first = awaitItem().single()
            assertThat(first.name).isEqualTo("milk")
            assertThat(first.completed).isFalse()
            val older = first.copy(id = first.id + 1, createdAt = first.createdAt - 1)
            val newerId = first.copy(id = first.id + 2)
            repository.restore(todo = older)
            assertThat(awaitItem()).containsExactly(first, older)
            repository.restore(todo = newerId)
            assertThat(awaitItem()).containsExactly(newerId, first, older)
            repository.toggleCompleted(id = first.id, completed = true)
            val done = first.copy(completed = true)
            assertThat(awaitItem()).containsExactly(newerId, done, older)
            repository.delete(id = first.id)
            assertThat(awaitItem()).containsExactly(newerId, older)
            repository.restore(todo = done)
            assertThat(awaitItem()).containsExactly(newerId, done, older)
            repository.toggleCompleted(id = first.id, completed = false)
            assertThat(awaitItem()).containsExactly(newerId, first, older)
        }
    }

    @Test
    fun importPreservesRemoteCompletionAndCountsOnlyNewRows() = runTest {
        val first = TodoResponse(id = 42, title = "Demo task", completed = true)
        val second = TodoResponse(id = 43, title = "Another task", completed = false)
        val service = FakeTodoService(getResponses = { listOf(first) })
        val repository = TodoRepositoryImpl(
            database = db.todos(),
            applicationScope = backgroundScope,
            network = service,
        )
        repository.todos.test {
            assertThat(awaitItem()).isEmpty()
            assertThat(repository.importDemoTodos()).isEqualTo(1)
            val imported = awaitItem().single()
            assertThat(imported.remoteId).isEqualTo(first.id)
            assertThat(imported.name).isEqualTo(first.title)
            assertThat(imported.completed).isEqualTo(first.completed)

            service.getResponses = { listOf(first.copy(title = "New remote title"), second) }
            assertThat(repository.importDemoTodos()).isEqualTo(1)
            val rows = awaitItem().associateBy { it.remoteId }
            assertThat(rows.size).isEqualTo(2)
            assertThat(rows[first.id]).isEqualTo(imported)
            assertThat(rows[second.id]?.name).isEqualTo(second.title)
            assertThat(rows[second.id]?.completed).isEqualTo(second.completed)

            assertThat(repository.importDemoTodos()).isEqualTo(0)
            assertThat(repository.todos.first().associateBy { it.remoteId }).isEqualTo(rows)

            repository.delete(id = imported.id)
            assertThat(awaitItem().single().remoteId).isEqualTo(second.id)
            repository.restore(todo = imported)
            assertThat(awaitItem().associateBy { it.remoteId }).isEqualTo(rows)
        }
    }

    @Test
    fun failedImportLeavesRoomUntouchedAndCanBeRetried() = runTest {
        val failure = IllegalStateException("Network unavailable")
        val service = FakeTodoService(getResponses = { throw failure })
        val applicationScope = CoroutineScope(
            context = backgroundScope.coroutineContext + SupervisorJob(parent = backgroundScope.coroutineContext.job),
        )
        val repository = TodoRepositoryImpl(
            database = db.todos(),
            applicationScope = applicationScope,
            network = service,
        )
        repository.add(name = "Local task")
        repository.todos.test {
            val original = awaitItem().single()
            val error = runCatching { repository.importDemoTodos() }.exceptionOrNull()
            assertThat(error).isNotNull().isInstanceOf<IllegalStateException>()
                .message().isEqualTo(failure.message)
            assertThat(repository.todos.first()).containsExactly(original)

            service.getResponses = { listOf(TodoResponse(id = 42, title = "Demo", completed = false)) }
            assertThat(repository.importDemoTodos()).isEqualTo(1)
            assertThat(awaitItem().map { it.name }.sorted()).containsExactly("Demo", "Local task")
        }
    }

    @Test
    fun importStillWritesToRoomAfterCallerIsCancelled() = runTest {
        val fetchStarted = CompletableDeferred<Unit>()
        val responses = CompletableDeferred<List<TodoResponse>>()
        val service = FakeTodoService(getResponses = {
            fetchStarted.complete(Unit)
            responses.await()
        })
        val repository = TodoRepositoryImpl(
            database = db.todos(),
            applicationScope = backgroundScope,
            network = service,
        )
        repository.todos.test {
            assertThat(awaitItem()).isEmpty()
            val caller = launch { repository.importDemoTodos() }
            fetchStarted.await()
            caller.cancelAndJoin()

            responses.complete(listOf(TodoResponse(id = 42, title = "Demo", completed = false)))
            assertThat(awaitItem().single().remoteId).isEqualTo(42L)
        }
    }

    private class FakeTodoService(
        var getResponses: suspend () -> List<TodoResponse> = { emptyList() },
    ) : TodoService {
        override suspend fun getTodos(): List<TodoResponse> = getResponses()
    }
}
