package com.crossdevelop.todobranchapp.features.addtodo.presentables

import android.app.Application
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import com.crossdevelop.todobranchapp.features.addtodo.viewModels.AddTodoUiState
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AddTodoScreenTest {
    @get:Rule val ui = createComposeRule()

    @Test fun addTodoFormAppearsBelowAppBar() {
        ui.setContent {
            TodoAppTheme {
                AddTodoScreen(
                    state = AddTodoUiState.Ready(name = ""),
                    actions = AddTodoActions(),
                )
            }
        }

        val title = ui.onNodeWithText("Add todo").getUnclippedBoundsInRoot()
        val input = ui.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
        assertThat(input.top).isGreaterThanOrEqualTo(title.bottom)
    }

    @Test fun blankSubmissionShowsValidationErrorUntilNameChanges() {
        var state by mutableStateOf<AddTodoUiState>(AddTodoUiState.Ready(name = ""))
        var submits = 0
        val validationText = "Name can't be empty."
        val validationMessage = ui.onNodeWithText(validationText)
        ui.setContent {
            TodoAppTheme {
                AddTodoScreen(
                    state = state,
                    actions = AddTodoActions(
                        changeName = { name ->
                            state = AddTodoUiState.Ready(name = name)
                        },
                        submit = {
                            submits++
                            if (state.name.isBlank()) {
                                state = AddTodoUiState.Error(name = "", error = IllegalArgumentException())
                            }
                        },
                    ),
                )
            }
        }
        validationMessage.assertDoesNotExist()
        ui.onNodeWithText("Add").assertIsEnabled().performClick()
        validationMessage.assertIsDisplayed()

        val input = ui.onNode(hasSetTextAction())
        input.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, validationText))
        input.assertIsEnabled().performTextInput(" task ")
        ui.onNodeWithText(" task ").assertIsDisplayed()
        validationMessage.assertDoesNotExist()
        ui.onNode(hasSetTextAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
            .assertDoesNotExist()
        input.performImeAction()
        ui.runOnIdle { assertThat(submits).isEqualTo(2) }
    }

    @Test fun addTodoDisablesEditingAndActionsWhileSaving() {
        var state by mutableStateOf<AddTodoUiState>(AddTodoUiState.Loading(name = "Draft"))
        var submits = 0
        var closes = 0
        val progress = SemanticsMatcher.expectValue(
            SemanticsProperties.ProgressBarRangeInfo,
            ProgressBarRangeInfo.Indeterminate,
        )
        ui.setContent {
            TodoAppTheme {
                AddTodoScreen(
                    state = state,
                    actions = AddTodoActions(submit = { submits++ }, close = { closes++ }),
                )
            }
        }

        ui.onNode(progress).assertIsDisplayed()
        ui.onNodeWithText("Draft").assertIsNotEnabled()
        ui.onNodeWithText("Add").assertIsNotEnabled().performTouchInput { click() }
        ui.onNodeWithContentDescription("More options")
            .assertIsNotEnabled().performTouchInput { click() }
        ui.onNodeWithText("Download demo todos").assertDoesNotExist()
        ui.onNodeWithContentDescription("Close").assertIsEnabled().performClick()

        ui.runOnIdle {
            assertThat(submits).isEqualTo(0)
            assertThat(closes).isEqualTo(1)
            state = AddTodoUiState.Ready(name = state.name)
        }
        ui.onNode(progress).assertDoesNotExist()
        ui.onNodeWithText("Draft").assertIsDisplayed()
        ui.onNode(hasSetTextAction()).assertIsEnabled()
        ui.onNodeWithText("Add").assertIsEnabled()
        ui.onNodeWithContentDescription("More options").assertIsEnabled().performClick()
        ui.onNodeWithText("Download demo todos").assertIsEnabled()
    }
}
