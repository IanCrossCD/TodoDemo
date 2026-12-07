package com.crossdevelop.todobranchapp.features.todolist.presentables

import com.crossdevelop.todobranchapp.core.models.Todo

internal data class TodoListActions(
    val add: () -> Unit = {},
    val toggleCompletedSection: () -> Unit = {},
    val toggle: (Todo) -> Unit = {},
    val delete: (Todo) -> Unit = {},
)