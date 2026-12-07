package com.crossdevelop.todobranchapp.core.data

import com.crossdevelop.todobranchapp.core.database.TodoDao
import com.crossdevelop.todobranchapp.core.database.entities.TodoEntity
import com.crossdevelop.todobranchapp.core.database.entities.toDomain
import com.crossdevelop.todobranchapp.core.di.Dispatcher
import com.crossdevelop.todobranchapp.core.di.DispatcherType
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.network.TodoService
import com.crossdevelop.todobranchapp.core.network.responses.TodoResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.map


internal class TodoRepositoryImpl(
    private val database: TodoDao,
    private val network: TodoService,
    private val applicationScope: CoroutineScope
) : TodoRepository {

    override val todos = database.observeItems().map { it.map(TodoEntity::toDomain) }

    override suspend fun add(name: String) = applicationScope.async {
        database.insert(TodoEntity(name = name, createdAt = System.currentTimeMillis()))
    }.await()

    // Moved to an external scope so we don't need to tie user to the screen.
    override suspend fun importDemoTodos(): Int {
        return applicationScope.async {
            val responses = network.getTodos()
            val importedAt = System.currentTimeMillis()
            val remoteTodos = responses.map { response ->
                response.toImportedEntity(createdAt = importedAt)
            }

            database.insert(todos = remoteTodos).count { rowId -> rowId != -1L }
        }.await()
    }

    override suspend fun toggleCompleted(id: Long, completed: Boolean) {
        database.setCompleted(id, completed)
    }

    override suspend fun delete(id: Long) {
        database.delete(id)
    }

    override suspend fun restore(todo: Todo) {
        database.insert(todo.toEntity())
    }
}

private fun TodoResponse.toImportedEntity(createdAt: Long) =
    TodoEntity(
        name = title,
        createdAt = createdAt,
        completed = completed,
        remoteId = id,
    )

private fun Todo.toEntity() =
    TodoEntity(
        id = id,
        name = name,
        createdAt = createdAt,
        completed = completed,
        remoteId = remoteId,
    )
