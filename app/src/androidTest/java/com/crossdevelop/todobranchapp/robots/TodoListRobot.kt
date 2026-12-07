package com.crossdevelop.todobranchapp.robots

import android.content.res.Resources
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.crossdevelop.todobranchapp.R

internal class TodoListRobot(
    private val ui: ComposeTestRule,
    private val resources: Resources,
) {
    fun assertTodoListScreen() {
        ui.awaitNode(hasText(resources.getString(R.string.todos_title))).assertIsDisplayed()
    }

    fun assertEmptyStateShown() {
        ui.awaitNode(hasText(resources.getString(R.string.todo_empty))).assertIsDisplayed()
    }

    fun openAddTodo() {
        ui.awaitNode(hasText(resources.getString(R.string.add_todo_title))).performClick()
    }

    fun completeTodo(name: String) {
        ui.awaitNode(activeTodo(name = name)).performTouchInput {
            click(position = percentOffset(x = 0.25f, y = 0.5f))
        }
    }

    fun reopenTodo(name: String) {
        ui.awaitNode(completedTodo(name = name)).performClick()
    }

    fun assertTodoActive(name: String) {
        ui.awaitNode(activeTodo(name = name)).assertIsDisplayed()
    }

    fun assertTodoCompleted(name: String) {
        ui.awaitNode(completedTodo(name = name)).assertIsDisplayed()
    }

    fun assertCompletedSectionVisible() {
        ui.awaitNode(completedSection()).assertIsDisplayed()
    }

    fun toggleCompletedSection() {
        ui.awaitNode(completedSection()).performClick()
    }

    fun assertCompletedTodoHidden(name: String) {
        ui.awaitAbsence(completedTodo(name = name))
    }

    fun swipeToDelete(name: String) {
        ui.awaitNode(hasText(name)).performTouchInput { swipeLeft() }
    }

    fun assertTodoAbsent(name: String) {
        ui.awaitAbsence(hasText(name))
    }

    fun undoDeletion(name: String) {
        val message = resources.getString(R.string.todo_deleted, name)
        ui.awaitNode(hasText(message) and hasText(name, substring = true)).assertIsDisplayed()
        ui.awaitNode(hasText(resources.getString(R.string.undo))).performClick()
    }

    fun assertTodoAppearsOnce(name: String) {
        ui.onAllNodesWithText(name).assertCountEquals(1)
    }

    private fun completedSection() =
        hasText(text = resources.getString(R.string.completed_todos), ignoreCase = true)

    private fun activeTodo(name: String) =
        hasText(name) and isOff()

    private fun completedTodo(name: String) =
        hasText(name) and isOn()
}
