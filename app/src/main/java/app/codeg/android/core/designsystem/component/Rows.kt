package app.codeg.android.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegColors
import app.codeg.android.core.designsystem.theme.CodegMotion
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegSize
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType
import kotlin.math.roundToInt

/** Group heading: 13sp / medium, auxiliary ink. */
@Composable
fun GroupLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(top = 8.dp, bottom = 8.dp), style = CodegType.Label, color = CodegTheme.colors.ink3)
}

/** Explanatory note under a group, aligned with the text inside the card. */
@Composable
fun FooterNote(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(
        text,
        modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        style = CodegType.Hint,
        color = color.takeOrElse { CodegTheme.colors.ink3 },
    )
}

/** Fill and glyph colour of an icon tile. Neutral by default; only state gets a colour. */
enum class TileTone {
    Neutral, Accent, Ok, Warn, Bad;

    fun colors(c: CodegColors): Pair<Color, Color> = when (this) {
        Neutral -> c.neutralSoft to c.ink
        Accent -> c.accentSoft to c.accent
        Ok -> c.okSoft to c.ok
        Warn -> c.warnSoft to c.warn
        Bad -> c.badSoft to c.bad
    }
}

/**
 * The icon tile on the leading edge of a row: 30dp, radius 9, an 18dp glyph
 * inside. [brandTile] makes it a self-coloured brand mark — the fill is that
 * colour in both modes and the glyph keeps its own colours.
 */
@Composable
fun IconTile(icon: ImageVector, tone: TileTone = TileTone.Neutral, brandTile: Color? = null) {
    val (bg, fg) = if (brandTile != null) (brandTile to Color.Unspecified) else tone.colors(CodegTheme.colors)
    // Minimal list: draw the glyph without a tile; the reserved width is unchanged
    // so dividers and text still line up.
    if (brandTile == null && LocalPlainList.current) {
        Box(Modifier.size(CodegSize.Tile), contentAlignment = Alignment.Center) {
            Icon(
                icon,
                null,
                Modifier.size(22.dp),
                tint = if (tone == TileTone.Neutral || tone == TileTone.Ok) CodegTheme.colors.ink else fg,
            )
        }
        return
    }
    Box(Modifier.size(CodegSize.Tile).background(bg, CodegShape.Tile), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(CodegSize.TileIcon), tint = fg)
    }
}

/** Divider between rows, drawn from [start] to the right edge; the first row of a group draws none. */
private fun Modifier.topHairline(first: Boolean, start: Dp, color: Color): Modifier =
    if (first) {
        this
    } else {
        drawBehind {
            val y = 0.25.dp.toPx()
            drawLine(color, Offset(start.toPx(), y), Offset(size.width, y), strokeWidth = 0.5.dp.toPx())
        }
    }

/** Where the text starts when a row has an icon tile: 16 + 30 + 14. */
private val TextStartWithIcon = 60.dp
private val TextStartPlain = 16.dp

/** Gap between a row's icon tile, its title and its trailing slot. */
private val RowGap = 14.dp

/** The trailing slot may take at most this fraction of the width left beside the icon tile. */
private const val TrailingMaxFraction = 0.52f

/**
 * List row: an optional icon tile on the left, a title and subtitle in the
 * middle, and [trailing] on the right (a value, a pill, a switch, a chevron).
 *
 * [detail] is a further small line under the subtitle. [first] suppresses the
 * top divider for the first row of a group; a null [onClick] makes the whole
 * row inert.
 */
@Composable
fun ListRow(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    first: Boolean = false,
    titleColor: Color = Color.Unspecified,
    tone: TileTone = TileTone.Neutral,
    brandTile: Color? = null,
    detail: String? = null,
    detailColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** How many lines the title may take before it is truncated (long titles in lists use 1). */
    titleMaxLines: Int = Int.MAX_VALUE,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = CodegTheme.colors
    Row(
        modifier.fillMaxWidth()
            .topHairline(first, if (icon != null) TextStartWithIcon else TextStartPlain, c.hair)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = CodegSize.RowMin)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconTile(icon, tone, brandTile)
            Spacer(Modifier.width(RowGap))
        }
        Column(Modifier.weight(1f).padding(vertical = 11.dp)) {
            Text(
                title,
                style = CodegType.Body,
                color = titleColor.takeOrElse { c.ink },
                maxLines = titleMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, Modifier.padding(top = 2.dp), style = CodegType.Caption, color = c.ink3)
            }
            if (!detail.isNullOrEmpty()) {
                Text(detail, Modifier.padding(top = 2.dp), style = CodegType.Hint, color = detailColor.takeOrElse { c.ink3 })
            }
        }
        // The trailing slot takes a little over half of the width beside the tile
        // at most: however long a value is, the value is what gets truncated and
        // the title is never squeezed away.
        Row(
            Modifier.trailingSlot(TrailingMaxFraction, RowGap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RowGap),
            content = trailing,
        )
    }
}

/**
 * The trailing slot's box: at most [fraction] of the bounded width the parent
 * offers (unbounded widths are left alone), preceded by [gap] when it has
 * content, and taking no space at all when empty. One measure pass, no
 * subcomposition.
 */
private fun Modifier.trailingSlot(fraction: Float, gap: Dp) = layout { measurable, constraints ->
    val gapPx = gap.roundToPx()
    val c = if (constraints.hasBoundedWidth) {
        val max = ((constraints.maxWidth * fraction).roundToInt() - gapPx).coerceAtLeast(0)
        constraints.copy(minWidth = 0, maxWidth = max)
    } else {
        constraints.copy(minWidth = 0)
    }
    val p = measurable.measure(c)
    if (p.width == 0) {
        layout(0, p.height) {}
    } else {
        layout(p.width + gapPx, p.height) { p.placeRelative(gapPx, 0) }
    }
}

enum class ValueTone { Plain, Ok, Warn, Bad, Link }

/** The value at the end of a row. Truncates rather than pushing a switch or chevron off the row. */
@Composable
fun RowScope.RowValue(text: String, tone: ValueTone = ValueTone.Plain, modifier: Modifier = Modifier) {
    val c = CodegTheme.colors
    Text(
        text,
        modifier.weight(1f, fill = false),
        style = CodegType.Value,
        fontWeight = if (tone == ValueTone.Link) FontWeight.Medium else FontWeight.Normal,
        color = when (tone) {
            ValueTone.Plain -> c.ink3
            // In a minimal list "fine" is not coloured; only what needs you is.
            ValueTone.Ok -> if (LocalPlainList.current) c.ink3 else c.ok
            ValueTone.Warn -> c.warn
            ValueTone.Bad -> c.bad
            ValueTone.Link -> c.accent
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The small chevron at the end of a row: there is another page behind it. */
@Composable
fun RowChevron() {
    Icon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        null,
        Modifier.size(CodegSize.SmallIcon),
        tint = CodegTheme.colors.ink3,
    )
}

/**
 * Radio row: a circle on the left, solid accent when selected. The divider
 * starts at the text.
 */
@Composable
fun RadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    subtitle: String? = null,
    first: Boolean = false,
    enabled: Boolean = true,
    titleStyle: TextStyle = CodegType.Body,
    /** Extra content under the title, e.g. a row of capability tags. */
    below: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = CodegTheme.colors
    Row(
        modifier.fillMaxWidth()
            .topHairline(first, 50.dp, c.hair)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioMark(selected, enabled)
        Column(Modifier.weight(1f).padding(vertical = 9.dp)) {
            Text(title, style = titleStyle, color = if (enabled) c.ink else c.ink3)
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, Modifier.padding(top = 2.dp), style = CodegType.Caption, color = c.ink3)
            }
            if (below != null) Box(Modifier.padding(top = 4.dp)) { below() }
        }
        trailing()
    }
}

@Composable
private fun RadioMark(selected: Boolean, enabled: Boolean) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    val ring by animateColorAsState(
        if (selected) c.accent else c.ink3.copy(alpha = 0.55f),
        CodegMotion.switch(reduce),
        label = "radio-ring",
    )
    val dot by animateColorAsState(if (selected) c.accent else Color.Transparent, CodegMotion.switch(reduce), label = "radio-dot")
    Box(
        Modifier.size(20.dp).then(if (enabled) Modifier else Modifier.alpha(0.4f))
            .border(1.5.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(10.dp).background(dot, CircleShape))
    }
}

/**
 * A row with an expandable body: a header that toggles, a rotating chevron pill
 * and an optional right-aligned trailing text that never competes with the title
 * for weight.
 */
@Composable
fun FoldRow(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tone: TileTone = TileTone.Neutral,
    subtitle: String? = null,
    trailingText: String? = null,
    trailingTone: ValueTone = ValueTone.Plain,
    first: Boolean = false,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth()
                .topHairline(first, if (icon != null) TextStartWithIcon else TextStartPlain, c.hair)
                .clickable(enabled = enabled, role = Role.Button, onClick = onToggle)
                .heightIn(min = CodegSize.RowMin)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                IconTile(icon, tone)
                Spacer(Modifier.width(RowGap))
            }
            Column(Modifier.weight(1f).padding(vertical = 11.dp)) {
                Text(title, style = CodegType.Body, color = if (enabled) c.ink else c.ink3)
                if (!subtitle.isNullOrEmpty()) {
                    Text(subtitle, Modifier.padding(top = 2.dp), style = CodegType.Caption, color = c.ink3)
                }
            }
            Row(
                Modifier.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!trailingText.isNullOrEmpty()) {
                    Text(
                        trailingText,
                        Modifier.widthIn(max = 160.dp),
                        style = CodegType.Value,
                        fontWeight = if (trailingTone == ValueTone.Link) FontWeight.Medium else FontWeight.Normal,
                        color = when (trailingTone) {
                            ValueTone.Plain -> c.ink3
                            ValueTone.Ok -> if (LocalPlainList.current) c.ink3 else c.ok
                            ValueTone.Warn -> c.warn
                            ValueTone.Bad -> c.bad
                            ValueTone.Link -> c.accent
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                FoldExpandPill(expanded, reduce)
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (reduce) EnterTransition.None else expandVertically(tween(CodegMotion.PAGE_MS, easing = CodegMotion.Decelerate)) + fadeIn(tween(CodegMotion.SWITCH_MS, easing = CodegMotion.Decelerate)),
            exit = if (reduce) ExitTransition.None else shrinkVertically(tween(CodegMotion.PAGE_MS, easing = CodegMotion.Decelerate)) + fadeOut(tween(CodegMotion.SWITCH_MS, easing = CodegMotion.Decelerate)),
        ) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
private fun FoldExpandPill(expanded: Boolean, reduceMotion: Boolean) {
    val c = CodegTheme.colors
    val angle by animateFloatAsState(if (expanded) 90f else -90f, CodegMotion.switch(reduceMotion), label = "fold-chevron")
    val bg by animateColorAsState(if (expanded) c.accentSoft else c.fill, CodegMotion.switch(reduceMotion), label = "fold-pill-bg")
    val tint by animateColorAsState(if (expanded) c.accent else c.ink3, CodegMotion.switch(reduceMotion), label = "fold-pill-fg")
    Box(
        Modifier.size(26.dp)
            .background(bg, CircleShape)
            .border(0.5.dp, c.edge, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(13.dp).rotate(angle), tint = tint)
    }
}

/**
 * A summary plus an expandable "details": only [summary] shows by default, and
 * the full [detail] opens on tap. Spacing comes from [modifier].
 */
@Composable
fun DetailNote(summary: String, detail: String, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    val reduce = CodegTheme.reduceMotion
    val chevronAngle by animateFloatAsState(if (open) 90f else 0f, CodegMotion.switch(reduce), label = "detail-chevron")
    Column(modifier) {
        Text(summary, style = CodegType.Hint, color = CodegTheme.colors.ink3)
        if (detail.isNotBlank()) {
            Row(
                Modifier.clickable { open = !open }.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    null,
                    Modifier.size(CodegSize.SmallIcon).rotate(chevronAngle),
                    tint = CodegTheme.colors.accent,
                )
                Text(
                    "Details",
                    Modifier.padding(start = 2.dp),
                    style = CodegType.Hint.copy(fontWeight = FontWeight.SemiBold),
                    color = CodegTheme.colors.accent,
                )
            }
            AnimatedVisibility(
                visible = open,
                enter = if (reduce) EnterTransition.None else expandVertically(tween(CodegMotion.PAGE_MS, easing = CodegMotion.Decelerate)) + fadeIn(tween(CodegMotion.SWITCH_MS, easing = CodegMotion.Decelerate)),
                exit = if (reduce) ExitTransition.None else shrinkVertically(tween(CodegMotion.PAGE_MS, easing = CodegMotion.Decelerate)) + fadeOut(tween(CodegMotion.SWITCH_MS, easing = CodegMotion.Decelerate)),
            ) {
                Text(detail, Modifier.padding(top = 6.dp), style = CodegType.Hint, color = CodegTheme.colors.ink2)
            }
        }
    }
}
