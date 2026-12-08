package app.codeg.android.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType

/** Centered empty-state: icon, title, message, optional CTA. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = CodegTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp).widthIn(max = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(56.dp).background(c.neutralSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = c.ink2, modifier = Modifier.size(26.dp))
        }
        Text(title, style = CodegType.Title, color = c.ink, textAlign = TextAlign.Center)
        Text(message, style = CodegType.Body, color = c.ink2, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            CodegButton(
                text = actionLabel,
                onClick = onAction,
                kind = ButtonKind.Secondary,
                size = ButtonSize.Medium,
            )
        }
    }
}

/** Centered loading spinner with a label. */
@Composable
fun LoadingView(message: String, modifier: Modifier = Modifier) {
    EmptyNote(message, modifier, loading = true)
}

/** Centered error with a retry. */
@Composable
fun InlineError(
    icon: ImageVector,
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = "Retry",
) {
    val c = CodegTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(28.dp).widthIn(max = 340.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(48.dp).background(c.badSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = c.bad, modifier = Modifier.size(24.dp))
        }
        Text(title, style = CodegType.BodyStrong, color = c.ink, textAlign = TextAlign.Center)
        Text(message, style = CodegType.Caption, color = c.ink2, textAlign = TextAlign.Center)
        CodegButton(
            text = retryLabel,
            onClick = onRetry,
            kind = ButtonKind.Tonal,
            size = ButtonSize.Medium,
        )
    }
}

/** A spinner in the accent colour, sized for inline use. */
@Composable
fun InlineSpinner(modifier: Modifier = Modifier, size: Dp = 18.dp) {
    CircularProgressIndicator(
        modifier = modifier.size(size),
        color = CodegTheme.colors.accent,
        trackColor = CodegTheme.colors.hair,
        strokeWidth = 2.dp,
    )
}
