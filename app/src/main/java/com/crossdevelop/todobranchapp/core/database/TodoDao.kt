package com.crossdevelop.todobranchapp.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.crossdevelop.todobranchapp.core.database.entities.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TodoDao {

    @Query("SELECT * FROM todo_item ORDER BY created_at DESC, id DESC")
    fun observeItems(): Flow<List<TodoEntity>>

    @Insert
    suspend fun insert(todo: TodoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(todos: List<TodoEntity>): List<Long>

    @Query("UPDATE todo_item SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM todo_item WHERE id = :id")
    suspend fun delete(id: Long)
}
