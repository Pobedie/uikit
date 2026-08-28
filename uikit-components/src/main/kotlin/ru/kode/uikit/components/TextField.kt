package ru.kode.uikit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.kode.uikit.components.configuration.LocalUikitConfiguration

/**
 * A single line text field with optional header, footer, placeholder and icon slots.
 *
 * @param value the [TextFieldValue] to be shown.
 * @param onValueChange called when the user edits the text, with the updated [TextFieldValue].
 * @param modifier the [Modifier] to be applied to this text field.
 * @param header optional content shown above the field, typically a label.
 * @param footer optional content shown below the field, typically a helper or error message.
 * @param placeholder optional content shown inside the field while [value] is empty.
 * @param leadingIcon optional content shown at the start of the field.
 * @param trailingIcon optional content shown at the end of the field.
 * @param enabled controls the enabled state. When `false`, this field does not respond to input and
 * is drawn with its disabled colors.
 * @param readOnly when `true`, the text can be focused and copied but not edited.
 * @param isError when `true`, this field is drawn with its error colors.
 * @param singleLine when `true`, the text is constrained to one horizontally scrolling line.
 * @param maxLines the maximum height of this field in lines.
 * @param minLines the minimum height of this field in lines.
 * @param contentPadding the padding between the field's border and its text.
 * @param contentHeight the minimum height of the field.
 * @param interactionSource the [MutableInteractionSource] used to observe this field's focus.
 * @param visualTransformation transforms the text before it is drawn, e.g. for password fields.
 * @param keyboardOptions the software keyboard configuration, such as its type and IME action.
 * @param keyboardActions the actions run in response to the software keyboard's IME action.
 * @param configuration transforms the [TextFieldConfiguration] taken from [LocalUikitConfiguration].
 */
@Composable
fun TextField(
  value: TextFieldValue,
  onValueChange: (TextFieldValue) -> Unit,
  modifier: Modifier = Modifier,
  header: @Composable (ColumnScope.() -> Unit)? = null,
  footer: @Composable (ColumnScope.() -> Unit)? = null,
  placeholder: @Composable (() -> Unit)? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
  enabled: Boolean = true,
  readOnly: Boolean = false,
  isError: Boolean = false,
  // single line is set to true by default,
  // otherwise material field has incorrect vertical centering of the text
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  minLines: Int = 1,
  contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
  contentHeight: Dp = 48.dp,
  interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
  visualTransformation: VisualTransformation = VisualTransformation.None,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions(),
  configuration: (TextFieldConfiguration) -> TextFieldConfiguration = { it },
) {
  val configurationInternal by rememberUpdatedState(
    configuration(LocalUikitConfiguration.current.textFieldConfiguration)
  )
  Column(modifier = modifier) {
    if (header != null) {
      header()
    }
    BasicTextField(
      modifier = Modifier.fillMaxWidth(),
      configuration = configurationInternal,
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      readOnly = readOnly,
      isError = isError,
      maxLines = maxLines,
      minLines = minLines,
      interactionSource = interactionSource,
      visualTransformation = visualTransformation,
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      placeholder = placeholder,
      leadingIcon = leadingIcon,
      trailingIcon = trailingIcon,
      contentPadding = contentPadding,
      contentHeight = contentHeight
    )
    if (footer != null) {
      footer()
    }
  }
}

@Composable
private fun BasicTextField(
  configuration: TextFieldConfiguration,
  value: TextFieldValue,
  onValueChange: (TextFieldValue) -> Unit,
  enabled: Boolean,
  readOnly: Boolean,
  isError: Boolean,
  maxLines: Int,
  minLines: Int,
  interactionSource: MutableInteractionSource,
  visualTransformation: VisualTransformation,
  keyboardOptions: KeyboardOptions,
  keyboardActions: KeyboardActions,
  contentPadding: PaddingValues,
  contentHeight: Dp,
  modifier: Modifier = Modifier,
  placeholder: @Composable (() -> Unit)? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
) {
  val windowInfo = LocalWindowInfo.current
  val isFocused = interactionSource.collectIsFocusedAsState().value
  val isWindowFocused = windowInfo.isWindowFocused
  androidx.compose.foundation.text.BasicTextField(
    modifier = modifier.fillMaxWidth(),
    value = value,
    onValueChange = onValueChange,
    enabled = enabled,
    readOnly = readOnly,
    textStyle = configuration.textFieldStyle.copy(
      color = when {
        !enabled -> configuration.disabledTextColor
        isError -> configuration.errorTextColor
        isFocused -> configuration.focusedTextColor
        else -> configuration.unfocusedTextColor
      }
    ),
    interactionSource = interactionSource,
    visualTransformation = visualTransformation,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    cursorBrush = SolidColor(if (isError) configuration.errorCursorColor else configuration.cursorColor),
    singleLine = maxLines == 1,
    maxLines = maxLines,
    minLines = minLines
  ) { innerTextField ->
    TextFieldDecoration(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = contentHeight),
      innerTextField = innerTextField,
      fieldMinHeight = contentHeight,
      contentPadding = contentPadding,
      enabled = enabled,
      isError = isError,
      shape = configuration.shape,
      isFocused = isFocused && isWindowFocused,
      placeholder = if (value.text.isEmpty()) placeholder else null,
      leadingIcon = leadingIcon,
      trailingIcon = trailingIcon,
      borderWidth = configuration.borderWidth,
      errorBorderWidth = configuration.errorBorderWidth,
      disabledContainerColor = configuration.disabledContainerColor,
      focusedContainerColor = configuration.focusedContainerColor,
      errorBorderColor = configuration.errorBorderColor,
      focusedBorderColor = configuration.focusedBorderColor,
      unfocusedBorderColor = configuration.unfocusedBorderColor,
      disabledBorderColor = configuration.disabledBorderColor,
      errorContainerColor = configuration.errorContainerColor,
      unfocusedContainerColor = configuration.unfocusedContainerColor
    )
  }
}

@Composable
private fun TextFieldDecoration(
  innerTextField: @Composable () -> Unit,
  focusedContainerColor: Color,
  unfocusedContainerColor: Color,
  disabledContainerColor: Color,
  errorContainerColor: Color,
  focusedBorderColor: Color,
  unfocusedBorderColor: Color,
  disabledBorderColor: Color,
  errorBorderColor: Color,
  fieldMinHeight: Dp,
  borderWidth: Dp,
  errorBorderWidth: Dp,
  shape: Shape,
  isFocused: Boolean,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier,
  isError: Boolean = false,
  enabled: Boolean = true,
  placeholder: @Composable (() -> Unit)? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .background(
        color = when {
          !enabled -> disabledContainerColor
          isError -> errorContainerColor
          isFocused -> focusedContainerColor
          else -> unfocusedContainerColor
        },
        shape = shape
      )
      .border(
        width = if (isError) errorBorderWidth else borderWidth,
        color = when {
          !enabled -> disabledBorderColor
          isError -> errorBorderColor
          isFocused -> focusedBorderColor
          else -> unfocusedBorderColor
        },
        shape = shape
      ),
    verticalAlignment = Alignment.CenterVertically
  ) {
    if (leadingIcon != null) {
      leadingIcon()
    }
    Box(
      modifier = Modifier
        .weight(1f)
        .heightIn(min = fieldMinHeight)
        .padding(contentPadding),
      contentAlignment = Alignment.CenterStart
    ) {
      if (placeholder != null) {
        placeholder()
      }
      innerTextField()
    }
    if (trailingIcon != null) {
      trailingIcon()
    }
  }
}

/**
 * The text style, shape, border and colors of a [TextField] in each of its states.
 */
@Immutable
data class TextFieldConfiguration(
  val textFieldStyle: TextStyle,
  val shape: Shape,
  val borderWidth: Dp,
  val errorBorderWidth: Dp,
  val focusedTextColor: Color,
  val unfocusedTextColor: Color,
  val disabledTextColor: Color,
  val errorTextColor: Color,
  val focusedContainerColor: Color,
  val unfocusedContainerColor: Color,
  val disabledContainerColor: Color,
  val errorContainerColor: Color,
  val focusedBorderColor: Color,
  val unfocusedBorderColor: Color,
  val disabledBorderColor: Color,
  val errorBorderColor: Color,
  val cursorColor: Color,
  val errorCursorColor: Color,
)
