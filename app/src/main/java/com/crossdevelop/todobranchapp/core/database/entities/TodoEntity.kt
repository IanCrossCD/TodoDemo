package com.crossdevelop.todobranchapp.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.crossdevelop.todobranchapp.core.models.Todo

@Entity(
    tableName = "todo_item",
    indices = [Index(value = ["remote_id"], unique = true)],
)
internal data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo("created_at") val createdAt: Long,
    val completed: Boolean = false,
    @ColumnInfo(name = "remote_id") val remoteId: Long? = null,
)

internal fun TodoEntity.toDomain() = Todo(
    id = id,
    name = name,
    createdAt = createdAt,
    completed = completed,
    remoteId = remoteId,
)
