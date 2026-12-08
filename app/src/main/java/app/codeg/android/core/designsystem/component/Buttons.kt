package app.codeg.android.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegTheme

/**
 * Full-width prominent button in the accent colour.
 *
 * Shows a spinner while [loading] and disables itself. Kept under its old name
 * so existing screens keep compiling; it is now a thin wrapper over
 * [CodegButton].
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    if (loading) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = CodegTheme.colors.accent,
                trackColor = CodegTheme.colors.hair,
                strokeWidth = 2.dp,
            )
        }
        return
    }
    CodegButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        kind = ButtonKind.Primary,
        size = ButtonSize.Large,
        enabled = enabled,
        icon = icon,
    )
}

/**
 * Single-choice segmented control. Kept under its old name; it is now a thin
 * wrapper over [SegmentedControl].
 */
@Composable
fun CodegSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedControl(options = options, selected = selectedIndex, onSelect = onSelect, modifier = modifier)
}

/**
 * Selectable chip. Kept under its old name; it is now a thin wrapper over
 * [SelectChip], which uses the ink fill for the selected state.
 */
@Composable
fun CodegFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    SelectChip(
        text = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        small = true,
        enabled = enabled,
    )
}
