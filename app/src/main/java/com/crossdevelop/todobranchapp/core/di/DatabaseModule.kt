package com.crossdevelop.todobranchapp.core.di

import android.content.Context
import androidx.room.Room
import com.crossdevelop.todobranchapp.core.database.TodoDao
import com.crossdevelop.todobranchapp.core.database.TodoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TodoDatabase =
        Room.databaseBuilder(context, TodoDatabase::class.java, "todos.db")
            .build()

    @Provides
    @Singleton
    fun provideTodoDao(database: TodoDatabase): TodoDao = database.todos()
}
