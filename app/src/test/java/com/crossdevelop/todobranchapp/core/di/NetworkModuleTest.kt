package com.crossdevelop.todobranchapp.core.di

import assertk.assertThat
import assertk.assertions.containsExactly
import com.crossdevelop.todobranchapp.core.network.responses.TodoResponse
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test

class NetworkModuleTest {
    @Test
    fun productionTodoServiceDecodesDemoJsonWithExtraFields() = runTest {
        val payload = """
            [
              {"userId": 1, "id": 42, "title": "Buy milk", "completed": false},
              {"userId": 1, "id": 43, "title": "Water the plants", "completed": true}
            ]
        """.trimIndent()
        val client = NetworkModule.provideOkHttpClient().newBuilder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(payload.toResponseBody(contentType = "application/json".toMediaType()))
                    .build()
            }
            .build()
        val service = NetworkModule.provideTodoService(client = client)

        assertThat(service.getTodos()).containsExactly(
            TodoResponse(id = 42, title = "Buy milk", completed = false),
            TodoResponse(id = 43, title = "Water the plants", completed = true),
        )
    }
}
