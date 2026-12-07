package com.crossdevelop.todobranchapp.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.crossdevelop.todobranchapp.core.ui.theme.LocalSpacing

@Composable
internal fun ScreenScaffold(
    title: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    topBarContainerColor: Color = Color.Transparent,
    topBarScrollBehavior: TopAppBarScrollBehavior? = null,
    topBarNavigationIcon: @Composable () -> Unit = {},
    topBarActions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    applyContentPadding: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    val spacing = LocalSpacing.current
    val colors = MaterialTheme.colorScheme
    val scaffoldModifier = if (topBarScrollBehavior != null) {
        modifier.nestedScroll(connection = topBarScrollBehavior.nestedScrollConnection)
    } else {
        modifier
    }

    Scaffold(
        modifier = scaffoldModifier,
        containerColor = colors.background,
        contentColor = colors.onBackground,
        topBar = {
            Surface(color = topBarContainerColor) {
                Column {
                    LargeTopAppBar(
                        title = {
                            Text(text = title)
                        },
                        navigationIcon = topBarNavigationIcon,
                        actions = topBarActions,
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent,
                        ),
                        scrollBehavior = topBarScrollBehavior,
                    )
                    WavyLoadingBar(
                        isLoading = isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.small),
                    )
                }
            }
        },
        floatingActionButton = floatingActionButton,
    ) { contentPadding ->
        if (applyContentPadding) {
            Box(
                modifier = Modifier
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding),
            ) {
                content(PaddingValues())
            }
        } else {
            content(contentPadding)
        }
    }
}
