package com.crossdevelop.todobranchapp.features.addtodo.presentables

internal data class AddTodoActions(
    val changeName: (String) -> Unit = {},
    val submit: () -> Unit = {},
    val importDemoTodos: () -> Unit = {},
    val close: () -> Unit = {},
)
