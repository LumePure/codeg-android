package app.codeg.android.feature.sessions

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.codeg.android.R
import app.codeg.android.core.designsystem.component.CountBadge
import app.codeg.android.core.designsystem.theme.CodegMotion
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType

/**
 * A grouped-list section header shared by the Chats and Activity tabs.
 *
 * It is a quiet group label — small, auxiliary ink, a neutral leading glyph —
 * rather than a large coloured title: the rows are the content, and a header
 * that shouts competes with them. A trailing [CountBadge] and a chevron that
 * flips ▾↔▴ make it tappable to collapse/expand its rows.
 *
 * The whole row is the toggle target (the native accordion idiom). When
 * [collapsible] is false (an empty group), it renders statically — no chevron,
 * no tap.
 */
@Composable
fun CollapsibleSectionHeader(
    icon: ImageVector,
    tint: Color,
    label: String,
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    collapsible: Boolean = true,
) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    val rotation by animateFloatAsState(
        targetValue = if (collapsed) 0f else 180f,
        animationSpec = CodegMotion.switch(reduce),
        label = "section-chevron",
    )
    val toggleLabel = stringResource(
        if (collapsed) R.string.sessions_expand else R.string.sessions_collapse,
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp) // inter-section gap, kept outside the ripple
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (collapsible) {
                    Modifier.clickable(onClickLabel = toggleLabel, role = Role.Button, onClick = onToggle)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // The glyph carries the group's identity (pinned / folder / other), so it keeps
        // its colour; the label itself stays in auxiliary ink.
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            style = CodegType.Label,
            color = c.ink3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        CountBadge(count)
        if (collapsible) {
            Icon(
                Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = c.ink3,
                modifier = Modifier.size(18.dp).rotate(rotation),
            )
        }
    }
}
