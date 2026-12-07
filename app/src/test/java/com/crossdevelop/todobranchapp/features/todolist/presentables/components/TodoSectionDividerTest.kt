package com.crossdevelop.todobranchapp.features.todolist.presentables.components

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.crossdevelop.todobranchapp.core.ui.theme.TodoAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class TodoSectionDividerTest {
    @get:Rule val ui = createComposeRule()

    @Test
    fun toggleableHeadingAnnouncesExpansionAndStaticHeadingHasNoAction() {
        var expanded by mutableStateOf(false)
        ui.setContent {
            TodoAppTheme {
                Column {
                    TodoSectionDivider(title = "Upcoming")
                    TodoSectionDivider(
                        title = "Completed",
                        expanded = expanded,
                        onToggle = { expanded = !expanded },
                    )
                }
            }
        }

        val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        ui.onNodeWithText("Upcoming", ignoreCase = true).assert(heading).assertHasNoClickAction()

        val collapsed = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Collapsed")
        val open = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Expanded")
        val section = ui.onNodeWithText("Completed", ignoreCase = true)
        section.assert(heading).assertHasClickAction().assert(collapsed).performClick()
        section.assert(open).performClick()
        section.assert(collapsed)
    }
}
