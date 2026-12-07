package com.crossdevelop.todobranchapp

import android.view.WindowManager
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.crossdevelop.todobranchapp.fakes.FakeTodoService
import com.crossdevelop.todobranchapp.robots.AddTodoRobot
import com.crossdevelop.todobranchapp.robots.TodoListRobot
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TodoEntityFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val ui = createAndroidComposeRule<MainActivity>()

    @Inject
    internal lateinit var demoService: FakeTodoService

    private lateinit var todoList: TodoListRobot
    private lateinit var addTodo: AddTodoRobot

    @Before
    fun setUp() {
        hiltRule.inject()
        keepScreenOn()
        val resources = ui.activity.resources
        todoList = TodoListRobot(ui = ui, resources = resources)
        addTodo = AddTodoRobot(ui = ui, resources = resources)
    }

    @Test
    fun createTodoFromDraftAndManageItInTheList() {
        val name = "Pick up a parcel"
        val draft = " $name "
        val discardedDraft = "Discard this draft"

        todoList.assertEmptyStateShown()
        todoList.openAddTodo()
        addTodo.assertAddTodoScreen()
        addTodo.submit()
        addTodo.assertValidationErrorShown()
        addTodo.enterName(name = discardedDraft)
        addTodo.close()
        todoList.assertTodoListScreen()
        todoList.assertEmptyStateShown()

        todoList.openAddTodo()
        addTodo.assertAddTodoScreen()
        addTodo.assertDraftAbsent(name = discardedDraft)
        addTodo.enterName(name = draft)
        addTodo.assertDraftVisible(name = draft)
        ui.activityRule.scenario.recreate()
        keepScreenOn()
        addTodo.assertDraftVisible(name = draft)
        addTodo.submit()
        todoList.assertTodoActive(name = name)

        todoList.completeTodo(name = name)
        todoList.assertCompletedSectionVisible()
        todoList.assertCompletedTodoHidden(name = name)
        todoList.toggleCompletedSection()
        todoList.assertTodoCompleted(name = name)
        todoList.toggleCompletedSection()
        todoList.assertCompletedTodoHidden(name = name)
        todoList.toggleCompletedSection()
        todoList.reopenTodo(name = name)
        todoList.assertTodoActive(name = name)

        todoList.swipeToDelete(name = name)
        todoList.assertTodoAbsent(name = name)
        todoList.undoDeletion(name = name)
        todoList.assertTodoActive(name = name)
    }

    @Test
    fun retryDemoDownloadAndPreserveListChangesOnReimport() {
        val firstDemo = FakeTodoService.FirstTodoName
        val secondDemo = FakeTodoService.SecondTodoName

        todoList.assertEmptyStateShown()
        todoList.openAddTodo()
        addTodo.assertAddTodoScreen()
        demoService.failOnce()
        addTodo.downloadDemoTodos()
        addTodo.assertDemoDownloadFailed()
        addTodo.downloadDemoTodos()
        addTodo.assertDemoTodosImported(count = 2)
        addTodo.close()
        todoList.assertTodoListScreen()
        todoList.assertTodoActive(name = firstDemo)
        todoList.assertCompletedSectionVisible()
        todoList.assertCompletedTodoHidden(name = secondDemo)
        todoList.toggleCompletedSection()
        todoList.assertTodoCompleted(name = secondDemo)
        todoList.toggleCompletedSection()

        todoList.completeTodo(name = firstDemo)
        todoList.assertCompletedSectionVisible()
        todoList.assertCompletedTodoHidden(name = firstDemo)
        todoList.toggleCompletedSection()
        todoList.assertTodoCompleted(name = firstDemo)
        todoList.swipeToDelete(name = firstDemo)
        todoList.assertTodoAbsent(name = firstDemo)
        todoList.undoDeletion(name = firstDemo)
        todoList.assertTodoCompleted(name = firstDemo)

        todoList.openAddTodo()
        addTodo.assertAddTodoScreen()
        addTodo.downloadDemoTodos()
        addTodo.assertNoNewDemoTodos()
        addTodo.close()
        todoList.assertTodoListScreen()
        todoList.assertTodoCompleted(name = firstDemo)
        todoList.assertTodoCompleted(name = secondDemo)
        todoList.assertTodoAppearsOnce(name = firstDemo)
        todoList.assertTodoAppearsOnce(name = secondDemo)
    }

    private fun keepScreenOn() {
        ui.activityRule.scenario.onActivity { activity ->
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
