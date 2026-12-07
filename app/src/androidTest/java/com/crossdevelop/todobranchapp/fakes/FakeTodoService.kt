package com.crossdevelop.todobranchapp.fakes

import com.crossdevelop.todobranchapp.core.network.responses.TodoResponse
import com.crossdevelop.todobranchapp.core.network.TodoService
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class FakeTodoService @Inject constructor() : TodoService {
    private val failNextDownload = AtomicBoolean(false)

    fun failOnce() {
        failNextDownload.set(true)
    }

    override suspend fun getTodos(): List<TodoResponse> {
        if (failNextDownload.getAndSet(false)) {
            throw IOException("Simulated demo download failure")
        }
        return listOf(
            TodoResponse(id = 1, title = FirstTodoName, completed = false),
            TodoResponse(id = 2, title = SecondTodoName, completed = true),
        )
    }

    companion object {
        const val FirstTodoName = "Demo: Buy apples"
        const val SecondTodoName = "Demo: Water plants"
    }
}
