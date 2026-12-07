package com.crossdevelop.todobranchapp.features.addtodo.presentables.components

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AddTodoMenuTest {
    @get:Rule val ui = createComposeRule()

    @Test
    fun importCallsBackOnceAndClosesMenu() {
        var imports = 0
        ui.setContent {
            TodoAppTheme {
                AddTodoMenu(enabled = true, onImportDemoTodos = { imports++ })
            }
        }

        ui.onNodeWithText("Download demo todos").assertDoesNotExist()
        ui.onNodeWithContentDescription("More options").performClick()
        ui.onNodeWithText("Download demo todos").assertIsDisplayed().performClick()
        ui.onNodeWithText("Download demo todos").assertDoesNotExist()
        ui.runOnIdle { assertThat(imports).isEqualTo(1) }
    }

    @Test
    fun disablingAnOpenMenuPreventsImport() {
        var enabled by mutableStateOf(true)
        var imports = 0
        ui.setContent {
            TodoAppTheme {
                AddTodoMenu(enabled = enabled, onImportDemoTodos = { imports++ })
            }
        }

        ui.onNodeWithContentDescription("More options").performClick()
        val importItem = ui.onNodeWithText("Download demo todos")
        importItem.assertIsEnabled()
        ui.runOnIdle { enabled = false }
        importItem.assertIsNotEnabled().performTouchInput { click() }
        ui.runOnIdle { assertThat(imports).isEqualTo(0) }
    }
}
