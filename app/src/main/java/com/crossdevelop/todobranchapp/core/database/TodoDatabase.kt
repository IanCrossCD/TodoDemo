package com.crossdevelop.todobranchapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.crossdevelop.todobranchapp.core.database.entities.TodoEntity

@Database(entities = [TodoEntity::class], version = 1, exportSchema = true)
internal abstract class TodoDatabase : RoomDatabase() {
    abstract fun todos(): TodoDao
}
