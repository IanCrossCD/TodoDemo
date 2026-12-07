package com.crossdevelop.todobranchapp.features.todolist.presentables.components

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class TodoRowTest {

    @get:Rule val ui = createComposeRule()

    private val todo = Todo(id = 1, name = "Buy milk", createdAt = 0)

    @Test
    fun rowExposesCheckboxStateAndNamedDeleteAction() {
        var current by mutableStateOf(todo)
        var deletes = 0
        ui.setContent {
            TodoAppTheme {
                TodoRow(
                    todo = current,
                    onToggle = { current = current.copy(completed = !current.completed) },
                    onDelete = { deletes++ },
                    modifier = Modifier,
                )
            }
        }

        val row = ui.onNodeWithText(todo.name)
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
        row.assertIsOff().performClick()
        row.assertIsOn().performClick()
        row.assertIsOff()

        val delete = row.fetchSemanticsNode().config[SemanticsActions.CustomActions].single()
        assertThat(delete.label).isEqualTo("Delete Buy milk")
        ui.runOnIdle {
            assertThat(delete.action()).isTrue()
            assertThat(deletes).isEqualTo(1)
        }
    }

    @Test
    fun shortDragKeepsRowAndSwipingEitherDirectionDeletesOncePerGesture() {
        var deletes = 0
        ui.setContent {
            TodoAppTheme {
                TodoRow(
                    todo = todo,
                    onToggle = {},
                    onDelete = { deletes++ },
                    modifier = Modifier,
                )
            }
        }

        val row = ui.onNodeWithText(todo.name)
        row.performTouchInput {
            swipe(
                start = center,
                end = center + Offset(x = -width * 0.1f, y = 0f),
                durationMillis = 500,
            )
        }
        ui.runOnIdle { assertThat(deletes).isEqualTo(0) }

        row.performTouchInput { swipeLeft() }
        ui.runOnIdle { assertThat(deletes).isEqualTo(1) }

        row.performTouchInput { swipeRight() }
        ui.runOnIdle { assertThat(deletes).isEqualTo(2) }
    }
}
