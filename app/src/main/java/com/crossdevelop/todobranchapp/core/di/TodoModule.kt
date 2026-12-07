package com.crossdevelop.todobranchapp.core.di

import com.crossdevelop.todobranchapp.core.data.TodoRepositoryImpl
import com.crossdevelop.todobranchapp.core.data.TodoRepository
import com.crossdevelop.todobranchapp.core.database.TodoDao
import com.crossdevelop.todobranchapp.core.network.TodoService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object TodoModule {

    @Provides
    @Singleton
    fun provideRepository(
        todoDao: TodoDao,
        @ApplicationScope applicationScope: CoroutineScope,
        service: TodoService,
    ): TodoRepository {
        return TodoRepositoryImpl(database = todoDao, applicationScope = applicationScope, network = service)
    }
}
