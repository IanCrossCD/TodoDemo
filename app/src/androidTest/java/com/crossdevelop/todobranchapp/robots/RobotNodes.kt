package com.crossdevelop.todobranchapp.robots

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeTestRule

internal fun ComposeTestRule.awaitNode(matcher: SemanticsMatcher): SemanticsNodeInteraction {
    waitUntil(conditionDescription = matcher.description, timeoutMillis = 10_000) {
        onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
    }
    return onNode(matcher)
}

internal fun ComposeTestRule.awaitAbsence(matcher: SemanticsMatcher) {
    waitUntil(conditionDescription = "No node matching ${matcher.description}", timeoutMillis = 10_000) {
        onAllNodes(matcher).fetchSemanticsNodes().isEmpty()
    }
}
