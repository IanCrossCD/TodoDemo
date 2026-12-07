package com.crossdevelop.todobranchapp.fakes

import android.content.Context
import androidx.room.Room
import com.crossdevelop.todobranchapp.core.database.TodoDao
import com.crossdevelop.todobranchapp.core.database.TodoDatabase
import com.crossdevelop.todobranchapp.core.di.DatabaseModule
import com.crossdevelop.todobranchapp.core.di.NetworkModule
import com.crossdevelop.todobranchapp.core.network.TodoService
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class, NetworkModule::class],
)
internal object TodoTestModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TodoDatabase =
        Room.inMemoryDatabaseBuilder(context, TodoDatabase::class.java).build()

    @Provides
    fun provideTodoDao(database: TodoDatabase): TodoDao = database.todos()

    @Provides
    fun provideTodoService(fakeService: FakeTodoService): TodoService = fakeService
}
