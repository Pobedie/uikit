package ru.kode.uikit.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp

/**
 * A button that lays out its [content] inside a clickable, [colors]-tinted container.
 *
 * The content is called with a [ButtonScope] receiver, so the slots declared in the `Button` object
 * (`Text`, `Icon`, `TextWithIcon` and `CircularLoader`) can be used without repeating the styling.
 *
 * @param configuration the sizes, shape and text style used by this button and its content.
 * @param colors the container, text and icon colors used in the normal, loading and disabled states.
 * @param onClick called when this button is clicked.
 * @param modifier the [Modifier] to be applied to this button.
 * @param enabled controls the enabled state. When `false`, this button does not respond to input and
 * is drawn with its disabled colors.
 * @param loading when `true`, the content cross-fades into a circular loader.
 * @param content the content of this button.
 */
@Composable
fun Button(
  configuration: ButtonConfiguration,
  colors: ButtonColors,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  loading: Boolean = false,
  content: @Composable ButtonScope.() -> Unit,
) {
  val backgroundColor = remember(colors, enabled, loading) {
    when {
      !enabled -> colors.disabledBackgroundColor
      loading -> colors.loadingBackgroundColor
      else -> colors.backgroundColor
    }
  }
  val rippleColor = remember(colors, loading) {
    if (loading) colors.loadingTextColor else colors.textColor
  }
  Box(
    modifier = modifier
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(color = rippleColor),
        enabled = enabled,
        onClick = onClick
      )
      .background(backgroundColor, configuration.shape)
      .clip(configuration.shape)
      .padding(configuration.contentPadding),
    contentAlignment = Alignment.Center
  ) {
    val scope = remember(configuration, colors, enabled, loading) {
      object : ButtonScope {
        override val configuration: ButtonConfiguration = configuration
        override val colors: ButtonColors = colors
        override val enabled: Boolean = enabled
        override val loading: Boolean = loading
      }
    }
    content(scope)
  }
}

/**
 * The content slots shared by every [Button].
 */
object Button {
  /**
   * A text slot that cross-fades into a [CircularLoader] while the button is loading.
   *
   * @param text the text to display.
   */
  @Composable
  fun ButtonScope.Text(
    text: String,
  ) {
    val color = remember(colors, enabled) {
      if (enabled) colors.textColor else colors.disabledTextColor
    }
    val loadingTransition = loadingTransition(loading)
    Text(
      modifier = Modifier.alpha(loadingTransition.contentAlpha.value),
      text = text,
      style = configuration.textStyle,
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    CircularLoader(Modifier.alpha(loadingTransition.loaderAlpha.value))
  }

  /**
   * An icon slot that cross-fades into a [CircularLoader] while the button is loading.
   *
   * @param painter the [Painter] to draw.
   * @param contentDescription the text used by accessibility services to describe the icon.
   */
  @Composable
  fun ButtonScope.Icon(
    painter: Painter,
    contentDescription: String?,
  ) {
    val tint = remember(colors, enabled) {
      if (enabled) colors.iconColor else colors.disabledIconColor
    }
    val loadingTransition = loadingTransition(loading)
    androidx.compose.material3.Icon(
      modifier = Modifier
        .alpha(loadingTransition.contentAlpha.value)
        .size(configuration.iconSize),
      painter = painter,
      contentDescription = contentDescription,
      tint = tint
    )
    CircularLoader(Modifier.alpha(loadingTransition.loaderAlpha.value))
  }

  /**
   * A slot showing [text] next to an icon, cross-fading into a [CircularLoader] while the button is
   * loading.
   *
   * @param text the text to display.
   * @param painter the [Painter] to draw.
   * @param contentDescription the text used by accessibility services to describe the icon.
   * @param iconPosition whether the icon is placed before or after the text.
   */
  @Composable
  fun ButtonScope.TextWithIcon(
    text: String,
    painter: Painter,
    contentDescription: String?,
    iconPosition: IconPosition = IconPosition.Leading,
  ) {
    val loadingTransition = loadingTransition(loading)
    Row(
      modifier = Modifier.alpha(loadingTransition.contentAlpha.value),
      horizontalArrangement = Arrangement.spacedBy(configuration.contentSpacing),
      verticalAlignment = Alignment.CenterVertically
    ) {
      val iconTint = remember(colors, enabled) {
        if (enabled) colors.iconColor else colors.disabledIconColor
      }
      if (iconPosition == IconPosition.Leading) {
        androidx.compose.material3.Icon(
          modifier = Modifier.size(configuration.iconSize),
          painter = painter,
          contentDescription = contentDescription,
          tint = iconTint
        )
      }
      val textColor = remember(colors, enabled, loading) {
        when {
          !enabled -> colors.disabledTextColor
          loading -> colors.loadingTextColor
          else -> colors.textColor
        }
      }
      Text(
        text = text,
        style = configuration.textStyle,
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (iconPosition == IconPosition.Trailing) {
        androidx.compose.material3.Icon(
          modifier = Modifier.size(configuration.iconSize),
          painter = painter,
          contentDescription = contentDescription,
          tint = iconTint
        )
      }
    }
    CircularLoader(Modifier.alpha(loadingTransition.loaderAlpha.value))
  }

  /**
   * The indeterminate progress indicator the other slots fade into while the button is loading.
   *
   * @param modifier the [Modifier] to be applied to this loader.
   */
  @Composable
  fun ButtonScope.CircularLoader(modifier: Modifier = Modifier) {
    val color = remember(colors, enabled) {
      if (enabled) colors.loadingIconColor else colors.disabledIconColor
    }
    CircularProgressIndicator(
      modifier = modifier.size(configuration.iconSize),
      color = color,
      strokeWidth = configuration.loaderStrokeWidth
    )
  }

  /**
   * The side of the text an icon is placed on.
   */
  enum class IconPosition {
    Leading, Trailing
  }
}

@Composable
private fun loadingTransition(loading: Boolean): LoadingTransition {
  val loadingTransition = updateTransition(
    targetState = loading,
    label = "loading transition"
  )
  val loaderAlpha = loadingTransition.animateFloat(
    transitionSpec = {
      if (targetState) {
        tween(durationMillis = 90, delayMillis = 90)
      } else {
        tween(durationMillis = 90)
      }
    },
    label = "loader alpha fraction"
  ) {
    if (it) 1f else 0f
  }
  val contentAlpha = loadingTransition.animateFloat(
    transitionSpec = {
      if (targetState) {
        tween(durationMillis = 90)
      } else {
        tween(durationMillis = 90, delayMillis = 90)
      }
    },
    label = "content alpha fraction"
  ) {
    if (it) 0f else 1f
  }

  return remember {
    LoadingTransition(
      loaderAlpha = loaderAlpha,
      contentAlpha = contentAlpha
    )
  }
}

@Stable
private data class LoadingTransition(
  val loaderAlpha: State<Float>,
  val contentAlpha: State<Float>,
)

/**
 * Receiver of the [Button] content slot, exposing the styling and state its slots need.
 */
@Immutable
interface ButtonScope {
  val configuration: ButtonConfiguration
  val colors: ButtonColors
  val enabled: Boolean
  val loading: Boolean
}

/**
 * The sizes, shape and text style of a button.
 */
@Immutable
interface ButtonConfiguration {
  val textStyle: TextStyle
  val contentPadding: PaddingValues
  val shape: Shape
  val iconSize: Dp
  val contentSpacing: Dp
  val loaderStrokeWidth: Dp
}

/**
 * The colors of a button in its normal, loading and disabled states.
 */
@Immutable
interface ButtonColors {
  val backgroundColor: Color
  val textColor: Color
  val iconColor: Color
  val loadingBackgroundColor: Color
  val loadingTextColor: Color
  val loadingIconColor: Color
  val disabledBackgroundColor: Color
  val disabledTextColor: Color
  val disabledIconColor: Color
}
