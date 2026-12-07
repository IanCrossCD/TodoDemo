package com.crossdevelop.todobranchapp.features.todolist.presentables

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.crossdevelop.todobranchapp.core.models.Todo
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import com.crossdevelop.todobranchapp.features.todolist.viewModels.TodoListUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class TodoListScreenTest {

    @get:Rule val ui = createComposeRule()

    private val active = Todo(id = 1, name = "Bread", createdAt = 1)
    private val done = Todo(id = 2, name = "Tea", createdAt = 2, completed = true)

    private val empty = TodoListUiState.Success(
        activeTodos = emptyList(),
        completedTodos = emptyList(),
        completedExpanded = false,
    )
    private val progress = SemanticsMatcher.expectValue(
        SemanticsProperties.ProgressBarRangeInfo,
        ProgressBarRangeInfo.Indeterminate,
    )

    @Test
    fun emptyStatesShowProgressUntilLoadSucceeds() {
        var state by mutableStateOf<TodoListUiState>(TodoListUiState.InitialLoad)
        var addCalls = 0
        ui.setContent {
            TodoAppTheme {
                TodoListScreen(state = state, actions = TodoListActions(add = { addCalls++ }))
            }
        }

        ui.onNode(progress).assertIsDisplayed()
        ui.onNodeWithText("No todos yet").assertDoesNotExist()
        ui.onNodeWithText("Upcoming", ignoreCase = true).assertDoesNotExist()
        ui.onNodeWithText("Completed", ignoreCase = true).assertDoesNotExist()

        ui.runOnIdle {
            state = TodoListUiState.Loading(
                activeTodos = emptyList(),
                completedTodos = emptyList(),
                completedExpanded = false,
            )
        }
        ui.onNode(progress).assertIsDisplayed()
        ui.onNodeWithText("No todos yet").assertDoesNotExist()

        ui.runOnIdle { state = empty }

        ui.onNode(progress).assertDoesNotExist()
        ui.onNode(hasText("No todos yet") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .assertIsDisplayed()
        ui.onNodeWithText("Create a todo to get started.").assertIsDisplayed()
        ui.onNodeWithText("Add todo").assertIsDisplayed().performClick()
        ui.runOnIdle { assertThat(addCalls).isEqualTo(1) }
    }

    @Test
    fun loadingKeepsExistingRowsAndExpansionVisible() {
        ui.setContent {
            TodoAppTheme {
                TodoListScreen(
                    state = TodoListUiState.Loading(
                        activeTodos = listOf(active),
                        completedTodos = listOf(done),
                        completedExpanded = true,
                    ),
                    actions = TodoListActions(),
                )
            }
        }

        ui.onNode(progress).assertIsDisplayed()
        ui.onNode(hasText(active.name) and isOff()).assertIsDisplayed()
        ui.onNode(hasText(done.name) and isOn()).assertIsDisplayed()
        ui.onNodeWithText("No todos yet").assertDoesNotExist()
    }

    @Test
    fun activeOnlySuccessShowsUpcomingAndForwardsRowActions() {
        var toggled: Todo? = null
        var deleted: Todo? = null
        ui.setContent {
            TodoAppTheme {
                TodoListScreen(
                    state = empty.copy(activeTodos = listOf(active)),
                    actions = TodoListActions(
                        toggle = { toggled = it },
                        delete = { deleted = it },
                    ),
                )
            }
        }

        ui.onNode(progress).assertDoesNotExist()
        ui.onNodeWithText("No todos yet").assertDoesNotExist()
        ui.onNodeWithText("Upcoming", ignoreCase = true).assertIsDisplayed()
        ui.onNodeWithText("Completed", ignoreCase = true).assertDoesNotExist()
        val row = ui.onNode(hasText(active.name) and isOff())
        row.performClick()
        val delete = row.fetchSemanticsNode().config[SemanticsActions.CustomActions].single()
        ui.runOnIdle {
            delete.action()
            assertThat(toggled).isEqualTo(active)
            assertThat(deleted).isEqualTo(active)
        }
    }

    @Test
    fun completedOnlySuccessCanExpandAndCollapseRows() {
        var state by mutableStateOf(empty.copy(completedTodos = listOf(done)))
        ui.setContent {
            TodoAppTheme {
                TodoListScreen(
                    state = state,
                    actions = TodoListActions(toggleCompletedSection = {
                        state = state.copy(completedExpanded = !state.completedExpanded)
                    }),
                )
            }
        }

        ui.onNodeWithText("Upcoming", ignoreCase = true).assertDoesNotExist()
        ui.onNodeWithText("No todos yet").assertDoesNotExist()
        val section = ui.onNodeWithText("Completed", ignoreCase = true)
        ui.onNodeWithText(done.name).assertDoesNotExist()
        section.assertIsDisplayed().performClick()
        ui.onNode(hasText(done.name) and isOn()).assertIsDisplayed()
        section.performClick()
        ui.onNodeWithText(done.name).assertDoesNotExist()
    }

    @Test
    fun collapsingCompletedSectionKeepsUpcomingRowsVisible() {
        var state by mutableStateOf(
            empty.copy(activeTodos = listOf(active), completedTodos = listOf(done), completedExpanded = true),
        )
        ui.setContent {
            TodoAppTheme {
                TodoListScreen(
                    state = state,
                    actions = TodoListActions(toggleCompletedSection = {
                        state = state.copy(completedExpanded = !state.completedExpanded)
                    }),
                )
            }
        }

        ui.onNodeWithText("Upcoming", ignoreCase = true).assertIsDisplayed()
        ui.onNode(hasText(done.name) and isOn()).assertIsDisplayed()
        ui.onNodeWithText("Completed", ignoreCase = true).performClick()
        ui.onNodeWithText(done.name).assertDoesNotExist()
        ui.onNode(hasText(active.name) and isOff()).assertIsDisplayed()
    }
}
