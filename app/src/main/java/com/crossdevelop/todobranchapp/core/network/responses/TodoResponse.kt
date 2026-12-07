package com.crossdevelop.todobranchapp.core.network.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class TodoResponse(
    val id: Long,
    val title: String,
    val completed: Boolean,
)
