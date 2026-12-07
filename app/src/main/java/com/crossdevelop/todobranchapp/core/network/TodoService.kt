package com.crossdevelop.todobranchapp.core.network

import com.crossdevelop.todobranchapp.core.network.responses.TodoResponse
import retrofit2.http.GET

internal interface TodoService {
    @GET("todos")
    suspend fun getTodos(): List<TodoResponse>
}
