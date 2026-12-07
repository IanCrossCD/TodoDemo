package com.crossdevelop.todobranchapp.core.data.fakes

import com.crossdevelop.todobranchapp.core.data.TodoRepository
import com.crossdevelop.todobranchapp.core.models.Todo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapNotNull

internal class FakeTodoRepository : TodoRepository {
    val observations = MutableStateFlow<Result<List<Todo>>?>(null)
    override val todos = observations.mapNotNull { it?.getOrThrow() }

    val addedNames = mutableListOf<String>()
    val completionChanges = mutableListOf<Pair<Long, Boolean>>()
    val deletedIds = mutableListOf<Long>()
    val restoredTodos = mutableListOf<Todo>()
    var importCalls = 0
        private set

    var onWrite: suspend () -> Unit = {}
    var onImport: suspend () -> Int = { 0 }

    override suspend fun add(name: String) {
        addedNames += name
        onWrite()
    }

    override suspend fun importDemoTodos(): Int {
        importCalls++
        return onImport()
    }

    override suspend fun toggleCompleted(id: Long, completed: Boolean) {
        completionChanges += id to completed
        onWrite()
    }

    override suspend fun delete(id: Long) {
        deletedIds += id
        onWrite()
    }

    override suspend fun restore(todo: Todo) {
        restoredTodos += todo
        onWrite()
    }
}
