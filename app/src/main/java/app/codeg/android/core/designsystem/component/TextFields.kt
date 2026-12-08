package app.codeg.android.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import app.codeg.android.core.designsystem.theme.CodegMono
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType

/** A labelled single-line text field themed to the app palette. */
@Composable
fun CodegTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    mono: Boolean = false,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = CodegType.Caption) },
        placeholder = placeholder?.let { { Text(it, style = CodegType.Body) } },
        singleLine = singleLine,
        textStyle = if (mono) CodegType.Body.copy(fontFamily = CodegMono) else CodegType.Body,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth(),
        shape = CodegShape.Button,
        colors = fieldColors(),
    )
}

/** Token entry: masked by default with a show/hide toggle, monospaced (iOS `SecretField`). */
@Composable
fun SecretField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = CodegType.Caption) },
        singleLine = true,
        textStyle = CodegType.Body.copy(fontFamily = CodegMono),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Hide" else "Show",
                    tint = CodegTheme.colors.ink3,
                )
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = CodegShape.Button,
        colors = fieldColors(),
    )
}

/**
 * Field colours: a light fill with a hairline stroke that turns accent when
 * focused. The fill keeps the field readable over the brand glow, which a
 * transparent field does not.
 */
@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CodegTheme.colors.accent,
    unfocusedBorderColor = CodegTheme.colors.edge,
    focusedContainerColor = CodegTheme.colors.fill,
    unfocusedContainerColor = CodegTheme.colors.fill,
    focusedLabelColor = CodegTheme.colors.accent,
    unfocusedLabelColor = CodegTheme.colors.ink3,
    cursorColor = CodegTheme.colors.accent,
    focusedTextColor = CodegTheme.colors.ink,
    unfocusedTextColor = CodegTheme.colors.ink,
    focusedPlaceholderColor = CodegTheme.colors.ink3,
    unfocusedPlaceholderColor = CodegTheme.colors.ink3,
)
