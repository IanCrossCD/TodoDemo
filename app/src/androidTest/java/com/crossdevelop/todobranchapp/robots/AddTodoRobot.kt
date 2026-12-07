package com.crossdevelop.todobranchapp.robots

import android.content.res.Resources
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.crossdevelop.todobranchapp.R

internal class AddTodoRobot(
    private val ui: ComposeTestRule,
    private val resources: Resources,
) {

    fun assertAddTodoScreen() {
        ui.awaitNode(hasSetTextAction()).assertIsDisplayed()
    }

    fun assertValidationErrorShown() {
        ui.awaitNode(hasText(resources.getString(R.string.todo_name_required))).assertIsDisplayed()
    }

    fun enterName(name: String) {
        ui.awaitNode(hasSetTextAction()).performTextInput(name)
    }

    fun assertDraftVisible(name: String) {
        ui.awaitNode(hasSetTextAction() and hasText(name)).assertIsDisplayed()
    }

    fun assertDraftAbsent(name: String) {
        ui.onNodeWithText(name).assertDoesNotExist()
    }

    fun submit() {
        ui.awaitNode(submitButton()).assertIsEnabled().performClick()
    }

    fun close() {
        ui.awaitNode(hasContentDescription(resources.getString(R.string.close))).performClick()
        ui.awaitAbsence(hasSetTextAction())
    }

    fun downloadDemoTodos() {
        ui.awaitNode(hasContentDescription(resources.getString(R.string.add_todo_more_options))).performClick()
        ui.awaitNode(hasText(resources.getString(R.string.todo_import_demo))).performClick()
    }

    fun assertDemoDownloadFailed() {
        ui.awaitNode(hasText(resources.getString(R.string.todo_import_demo_failed))).assertIsDisplayed()
    }

    fun assertDemoTodosImported(count: Int) {
        val message = resources.getQuantityString(R.plurals.todo_import_demo_success, count, count)
        ui.awaitNode(hasText(message)).assertIsDisplayed()
    }

    fun assertNoNewDemoTodos() {
        ui.awaitNode(hasText(resources.getString(R.string.todo_import_demo_empty))).assertIsDisplayed()
    }

    private fun submitButton() = hasText(resources.getString(R.string.add_todo_submit))
}
