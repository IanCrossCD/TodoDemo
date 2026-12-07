package com.crossdevelop.todobranchapp.core.data

import com.crossdevelop.todobranchapp.core.models.Todo
import kotlinx.coroutines.flow.Flow

/**
 * Observes and updates the app's locally stored todos.
 */
internal interface TodoRepository {
    /**
     * Emits active and completed todos, newest first.
     * */
    val todos: Flow<List<Todo>>

    /**
     * Creates a new todo.
     *
     * @param name The text to store for the new todo.
     */
    suspend fun add(name: String)

    /** Downloads and stores demo todos, returning the number of newly inserted rows. */
    suspend fun importDemoTodos(): Int

    /**
     * Sets a todo's completion status.
     *
     * @param id The ID of the todo to update.
     * @param completed The desired status. Pass `true` to complete or `false` to reopen.
     */
    suspend fun toggleCompleted(id: Long, completed: Boolean)

    /**
     * Removes a todo if it exists.
     *
     * @param id The ID of the todo to remove.
     */
    suspend fun delete(id: Long)

    /**
     * Reinserts a deleted todo with its original ID, creation time, and completion status.
     *
     * @param todo The deleted todo to restore.
     */
    suspend fun restore(todo: Todo)
}
