package com.crossdevelop.todobranchapp.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity

@Composable
internal fun WavyLoadingBar(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isLoading) {
        LinearWavyProgressIndicator(modifier = modifier)
    } else {

        val trackColor = WavyProgressIndicatorDefaults.trackColor
        val trackWidth = WavyProgressIndicatorDefaults.linearTrackStroke.width
        val trackHeight = with(LocalDensity.current) { trackWidth.toDp() }

        Box(
            modifier = modifier.size(
                width = WavyProgressIndicatorDefaults.LinearContainerWidth,
                height = WavyProgressIndicatorDefaults.LinearContainerHeight,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .background(color = trackColor, shape = CircleShape),
            )
        }
    }
}
