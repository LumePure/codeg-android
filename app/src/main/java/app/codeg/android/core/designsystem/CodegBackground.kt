package app.codeg.android.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.codeg.android.core.designsystem.theme.CodegTheme

/**
 * The app backdrop: a flat fill in the theme's page colour.
 *
 * The earlier iOS-era double glow (accent in the upper-left, indigo in the
 * lower-right) is gone. Mika's pages are a clean near-white with no gradient,
 * and the glow fought that: it tinted every card edge and made the translucent
 * surfaces read grey. The composable keeps its name so the root call site does
 * not have to change.
 */
@Composable
fun CodegBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CodegTheme.colors.bg),
    ) {
        content()
    }
}
