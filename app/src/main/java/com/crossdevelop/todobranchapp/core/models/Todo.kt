package com.crossdevelop.todobranchapp.core.models

data class Todo(
    val id: Long,
    val remoteId: Long? = null,
    val name: String,
    val createdAt: Long,
    val completed: Boolean = false,
)
