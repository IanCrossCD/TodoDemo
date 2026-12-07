package com.crossdevelop.todobranchapp.core.data

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.crossdevelop.todobranchapp.core.database.TodoDao
import com.crossdevelop.todobranchapp.core.database.entities.TodoEntity
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.network.TodoService
import com.crossdevelop.todobranchapp.core.network.responses.TodoResponse
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test

class TodoRepositoryTest {
    @Test
    fun mapsDatabaseRowsAndPropagatesReadFailure() = runTest {
        val failure = IllegalStateException("Read failed")
        val row = TodoEntity(id = 1, name = "Buy milk", createdAt = 2, completed = true, remoteId = 3)
        val dao = FakeTodoDao(rows = flow {
            emit(listOf(row))
            throw failure
        })
        val repository = TodoRepositoryImpl(
            database = dao,
            applicationScope = backgroundScope,
            network = unusedService,
        )

        repository.todos.test {
            assertThat(awaitItem()).containsExactly(
                Todo(id = 1, name = "Buy milk", createdAt = 2, completed = true, remoteId = 3),
            )
            assertThat(awaitError()).isEqualTo(failure)
        }
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun addContinuesInApplicationScopeAfterCallerIsCancelled() = runTest {
        val insertStarted = CompletableDeferred<Unit>()
        val commit = CompletableDeferred<Unit>()
        val inserted = CompletableDeferred<TodoEntity>()
        val dao = FakeTodoDao(onInsert = { todo ->
            insertStarted.complete(Unit)
            commit.await()
            inserted.complete(todo)
        })
        val repository = TodoRepositoryImpl(
            database = dao,
            applicationScope = backgroundScope,
            network = unusedService,
        )

        val caller = launch { repository.add(name = "Buy milk") }
        runCurrent()
        assertThat(insertStarted.isCompleted).isTrue()
        assertThat(caller.isActive).isTrue()
        caller.cancelAndJoin()

        commit.complete(Unit)
        runCurrent()
        assertThat(inserted.isCompleted).isTrue()
        val todo = inserted.await()
        assertThat(todo.name).isEqualTo("Buy milk")
        assertThat(todo.completed).isFalse()
    }

    private val unusedService = object : TodoService {
        override suspend fun getTodos(): List<TodoResponse> = error("Unexpected network call")
    }

    private class FakeTodoDao(
        private val rows: Flow<List<TodoEntity>> = emptyFlow(),
        private val onInsert: suspend (TodoEntity) -> Unit = { error("Unexpected insert") },
    ) : TodoDao {
        override fun observeItems(): Flow<List<TodoEntity>> = rows
        override suspend fun insert(todo: TodoEntity) = onInsert(todo)
        override suspend fun insert(todos: List<TodoEntity>): List<Long> = error("Unexpected bulk insert")
        override suspend fun setCompleted(id: Long, completed: Boolean) = error("Unexpected update")
        override suspend fun delete(id: Long) = error("Unexpected delete")
    }
}
