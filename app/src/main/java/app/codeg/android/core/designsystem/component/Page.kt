package app.codeg.android.core.designsystem.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegSize
import app.codeg.android.core.designsystem.theme.CodegSpace
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType

/**
 * Page background container.
 *
 * It deliberately paints nothing: the brand backdrop — the page colour plus the
 * two glows — is drawn once at the root by
 * [app.codeg.android.core.designsystem.CodegBackground], and a page that filled
 * its own background would hide it. Use [pageBackground] for the blocks that do
 * need to cover scrolling content.
 */
@Composable
fun PageBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize(), content = content)
}

/**
 * A block of page-coloured fill, for places that must hide scrolling content
 * underneath (top bars, the fade under a composer). [fade] is a gradient from
 * transparent to the page colour.
 */
fun Modifier.pageBackground(color: Color, fade: Brush? = null): Modifier =
    if (fade != null) background(fade) else background(color)

/**
 * Skeleton for a secondary page: page background + a top bar with a back button
 * + a scrollable column that keeps [CodegSpace.Page] on both sides and clears
 * the navigation bar.
 *
 * Put [GroupLabel] / [GroupCard] / [FooterNote] straight into [content]. Pages
 * with very long or lazily loaded content should use a `LazyColumn` under
 * [TopBar] instead.
 */
@Composable
fun PageScaffold(
    title: String,
    onBack: () -> Unit,
    backIcon: androidx.compose.ui.graphics.vector.ImageVector,
    backLabel: String,
    modifier: Modifier = Modifier,
    right: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)? = null,
    scrollState: ScrollState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = scrollState ?: rememberScrollState()
    PageBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            TopBar(title, backIcon, onBack, backLabel, right = right)
            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(scroll)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = CodegSpace.Page),
            ) {
                Spacer(Modifier.height(CodegSpace.S4))
                content()
                Spacer(Modifier.height(CodegSpace.S24))
            }
        }
    }
}

/**
 * Search field: a light fill, radius 14, 40dp tall, a magnifier on the left.
 * With [onSubmit] the keyboard shows "Go" and hands the press to it. With
 * [onClear] a clear button appears on the right once there is text.
 */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSubmit: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
) {
    val c = CodegTheme.colors
    Row(
        Modifier.fillMaxWidth().height(40.dp)
            .background(if (LocalPlainList.current) c.surface else c.fill, CodegShape.Button)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.Search, null, Modifier.size(18.dp), tint = c.ink3)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) Text(placeholder, style = CodegType.Body, color = c.ink3)
            BasicTextField(
                value,
                onValueChange,
                modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = CodegType.Body.copy(color = c.ink, textDirection = TextDirection.Content),
                cursorBrush = SolidColor(c.accent),
                keyboardOptions = if (onSubmit != null) KeyboardOptions(imeAction = ImeAction.Go) else KeyboardOptions.Default,
                keyboardActions = KeyboardActions(onGo = { onSubmit?.invoke() }),
            )
        }
        if (onClear != null && value.isNotEmpty()) {
            // IconButton keeps the 48dp touch target even though the field is only 40dp tall.
            IconButton(onClick = onClear) {
                Icon(Icons.Rounded.Close, "Clear", Modifier.size(18.dp), tint = c.ink3)
            }
        }
    }
}

/**
 * Empty state: one or two centred lines.
 *
 * With [loading] the note sits under a spinner in the same place, so swapping
 * from loading to empty does not make the page jump.
 */
@Composable
fun EmptyNote(text: String, modifier: Modifier = Modifier, loading: Boolean = false) {
    val c = CodegTheme.colors
    val padded = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp)
    if (!loading) {
        Text(text, padded, style = CodegType.Body, color = c.ink3, textAlign = TextAlign.Center)
        return
    }
    // Merged semantics: a screen reader and a test see the spinner and the note as one node.
    Column(
        padded.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
    ) {
        CircularProgressIndicator(Modifier.size(22.dp), color = c.accent, trackColor = c.hair, strokeWidth = 2.dp)
        Text(text, style = CodegType.Body, color = c.ink3, textAlign = TextAlign.Center)
    }
}

/** Height of the standard top bar, for call sites that lay out around it. */
val TopBarHeight = CodegSize.TopBar
