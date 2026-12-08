package app.codeg.android.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegTheme

/**
 * A 0.5dp hairline border. Defaults to the card stroke.
 */
@Composable
fun Modifier.hairlineBorder(
    shape: Shape,
    color: Color = CodegTheme.colors.edge,
    width: Dp = 0.5.dp,
): Modifier = this.border(width, color, shape)

/**
 * A card. Kept under its old name so existing screens keep compiling; it now
 * draws the solid surface + thin stroke + faint shadow described by
 * [cardSurface] instead of the translucent "glass" approximation, which let the
 * brand glow show through and cost text contrast.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier
            .cardSurface(CodegTheme.colors, shape)
            .clip(shape)
            .padding(padding),
        content = content,
    )
}

/**
 * A single row inside a card, with an optional selected wash.
 *
 * New code should prefer [ListRow] inside a [GroupCard]; this stays for the
 * screens that already use it.
 */
@Composable
fun GlassRow(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CodegTheme.colors
    val shape = CodegShape.Chip
    val fill = if (selected) colors.accentSoft else colors.fill
    val stroke = if (selected) colors.accent.copy(alpha = 0.45f) else colors.edge
    Column(
        modifier
            .clip(shape)
            .background(fill)
            .hairlineBorder(shape, stroke)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        content = content,
    )
}
