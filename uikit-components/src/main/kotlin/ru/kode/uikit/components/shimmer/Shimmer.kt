package ru.kode.uikit.components.shimmer

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/**
 * A shimmering rectangle of the given size, shown in place of content that is still loading.
 *
 * @param width the width of this placeholder.
 * @param height the height of this placeholder.
 * @param modifier the [Modifier] to be applied to this placeholder.
 * @param configuration transforms the `ShimmerConfiguration` taken from the current uikit
 * configuration.
 */
@Composable
fun Shimmer(
  width: Dp,
  height: Dp,
  modifier: Modifier = Modifier,
  configuration: (ShimmerConfiguration) -> ShimmerConfiguration = { it },
) {
  Spacer(
    modifier = modifier
      .shimmer(
        visible = true,
        configuration = configuration
      )
      .size(width, height)
  )
}
