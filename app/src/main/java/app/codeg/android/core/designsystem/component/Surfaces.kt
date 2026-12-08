package app.codeg.android.core.designsystem.component

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.layer.rememberGraphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegColors
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegSize
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType
import app.codeg.android.core.designsystem.theme.LocalCodegColors

// ---------- Surfaces ----------

/**
 * Card fill: solid surface + a 5% black stroke + a very faint shadow. In dark
 * mode the shadow is transparent and the stroke alone carries the edge.
 *
 * This replaces the old translucent "glass card" — a solid fill is what keeps
 * text legible over the brand glow in the page background.
 */
fun Modifier.cardSurface(colors: CodegColors, shape: Shape = CodegShape.Card): Modifier =
    (if (colors.cardShadow.alpha > 0f) {
        shadow(
            6.dp,
            shape,
            clip = false,
            ambientColor = colors.cardShadow.copy(alpha = 0.45f),
            spotColor = colors.cardShadow.copy(alpha = 0.16f),
        )
    } else {
        this
    })
        .background(colors.surface, shape)
        .border(0.5.dp, colors.edge, shape)

/** Shadow for floating elements (the composer, buttons that sit over content). */
fun Modifier.floatShadow(colors: CodegColors, shape: Shape): Modifier =
    shadow(
        14.dp,
        shape,
        clip = false,
        ambientColor = colors.floatShadow.copy(alpha = 0.3f),
        spotColor = colors.floatShadow.copy(alpha = 0.35f),
    )

/** A card; content is clipped to the rounded corners so row press effects stay inside. */
@Composable
fun CodegCard(
    modifier: Modifier = Modifier,
    shape: Shape = if (LocalPlainList.current) CodegShape.PlainCard else CodegShape.Card,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().cardSurface(CodegTheme.colors, shape).clip(shape),
        content = content,
    )
}

/**
 * A group of [ListRow]s in one card, with 12dp of space below it; together with
 * the 8dp above a [GroupLabel] that makes the 20dp between groups. Rows draw
 * their own dividers, starting at the text.
 *
 * [note] adds an explanatory strip inside the bottom of the card, sharing the
 * card's corners and stroke.
 */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    note: String? = null,
    noteColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    CodegCard(modifier.padding(bottom = 12.dp)) {
        content()
        if (!note.isNullOrBlank()) AttachedCardNote(note, noteColor)
    }
}

@Composable
private fun AttachedCardNote(note: String, color: Color = Color.Unspecified) {
    val c = CodegTheme.colors
    Box(Modifier.fillMaxWidth().height(0.5.dp).background(c.hair))
    Box(
        Modifier.fillMaxWidth()
            .background(c.fill)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(note, style = CodegType.Hint, color = color.takeOrElse { c.ink3 })
    }
}

/**
 * State card: a round icon on the left, title and subtitle on the right. Used
 * for the overall status at the top of a page.
 */
@Composable
fun StateCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tone: TileTone = TileTone.Neutral,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = CodegTheme.colors
    CodegCard(modifier.padding(bottom = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val (bg, fg) = tone.colors(c)
            if (LocalPlainList.current) {
                // Minimal list: no round tile; the neutral state uses the body ink
                // and only the rows that need you get a colour.
                val tint = if (tone == TileTone.Neutral || tone == TileTone.Ok) c.ink else fg
                Icon(icon, null, Modifier.size(22.dp), tint = tint)
            } else {
                Box(Modifier.size(36.dp).background(bg, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(icon, null, Modifier.size(20.dp), tint = fg)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = CodegType.BodyStrong, color = c.ink)
                if (!subtitle.isNullOrEmpty()) Text(subtitle, style = CodegType.Caption, color = c.ink3)
            }
            trailing()
        }
    }
}

/**
 * Intro banner at the top of a page — replaces a long paragraph of plain text
 * floating above the content. A soft fill, a thin stroke and a leading accent
 * icon (or bar) hold the visual weight in both light and dark mode.
 */
@Composable
fun PageIntro(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val c = CodegTheme.colors
    val shape = if (LocalPlainList.current) CodegShape.PlainCard else CodegShape.Card
    Row(
        modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(shape)
            .background(c.fill, shape)
            .border(0.5.dp, c.edge, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .then(if (icon == null) Modifier.height(IntrinsicSize.Min) else Modifier),
        verticalAlignment = if (icon != null) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Box(
                Modifier.size(26.dp).background(c.accentSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, Modifier.size(14.dp), tint = c.accent)
            }
        } else {
            Box(
                Modifier.padding(vertical = 2.dp).width(3.dp).fillMaxHeight()
                    .background(c.accent, RoundedCornerShape(50)),
            )
        }
        Text(text, Modifier.weight(1f), style = CodegType.Hint, color = c.ink2)
    }
}

/**
 * Status banner: a pale fill, an icon and a line of text. Defaults to the red
 * error notice (save failed, load failed); pass [TileTone.Warn] or
 * [TileTone.Ok] for a warning or a completion. The text may wrap; the icon
 * aligns with the first line. Screen readers announce it when it appears.
 *
 * It carries no outer margin — the caller adds it, usually
 * `padding(bottom = 12.dp)`.
 */
@Composable
fun NoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: TileTone = TileTone.Bad,
    icon: ImageVector,
) {
    val (bg, fg) = tone.colors(CodegTheme.colors)
    val shape = if (LocalPlainList.current) CodegShape.PlainCard else CodegShape.Card
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, Modifier.padding(top = 1.dp).size(16.dp), tint = fg)
        Text(text, Modifier.weight(1f), style = CodegType.Caption, color = fg)
    }
}

// ---------- Minimal list ----------

/**
 * True inside [PlainListTheme]: group cards are large rounded pure-white cards,
 * icons lose their tile, and status pills become grey text.
 */
val LocalPlainList = staticCompositionLocalOf { false }

/** Settings-style list pages: switch to the minimal-list palette and styling. */
@Composable
fun PlainListTheme(content: @Composable () -> Unit) {
    val base = CodegTheme.colors
    val colors = remember(base) { base.forPlainList() }
    CompositionLocalProvider(
        LocalCodegColors provides colors,
        LocalPlainList provides true,
        content = content,
    )
}

// ---------- Floating glass ----------

/** True when backdrop blur is available (RenderEffect, Android 12 and up). */
val GlassBlurSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** The picture of the content behind a glass bar: content draws into it via [glassSource]. */
@Stable
class GlassBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var origin by mutableStateOf(Offset.Zero)
}

/** Null when blur is unsupported; [GlassBar] then falls back to an opaque fill. */
@Composable
fun rememberGlassBackdrop(): GlassBackdrop? {
    if (!GlassBlurSupported) return null
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer) }
}

/** Records this content as the glass backdrop. The glass itself must not be inside it. */
fun Modifier.glassSource(backdrop: GlassBackdrop?): Modifier =
    if (backdrop == null) {
        this
    } else {
        onGloballyPositioned { backdrop.origin = it.positionInRoot() }
            .drawWithContent {
                backdrop.layer.record { this@drawWithContent.drawContent() }
                drawLayer(backdrop.layer)
            }
    }

private val GlassBlur = BlurEffect(30f, 30f, TileMode.Clamp)

/**
 * The composer shell: a translucent fill + backdrop blur + a floating shadow,
 * at least 52dp tall. With [backdrop] null (blur unsupported, or nothing behind
 * it) the fill is opaque.
 */
@Composable
fun GlassBar(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    shape: Shape = CodegShape.Composer,
    content: @Composable RowScope.() -> Unit,
) {
    val c = CodegTheme.colors
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier.floatShadow(c, shape).clip(shape)
            .then(if (backdrop != null) Modifier.onGloballyPositioned { origin = it.positionInRoot() } else Modifier),
    ) {
        if (backdrop != null) {
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { renderEffect = GlassBlur; clip = true }
                    .drawBehind {
                        val d = backdrop.origin - origin
                        translate(d.x, d.y) { drawLayer(backdrop.layer) }
                    },
            )
        }
        Row(
            Modifier.fillMaxWidth().background(if (backdrop != null) c.glass else c.surface)
                .border(0.5.dp, c.glassEdge, shape)
                .heightIn(min = CodegSize.Composer).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
    }
}

/**
 * A small floating pane of frosted glass — 72% white + backdrop blur + a thin
 * stroke + a floating shadow, sized to its content (top-bar menus, titles and
 * the new-chat button). With [backdrop] null the fill is opaque.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    shape: Shape = CodegShape.Pill,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = CodegTheme.colors
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier.floatShadow(c, shape).clip(shape)
            .then(if (backdrop != null) Modifier.onGloballyPositioned { origin = it.positionInRoot() } else Modifier),
    ) {
        if (backdrop != null) {
            Box(
                Modifier.matchParentSize().graphicsLayer { renderEffect = GlassBlur; clip = true }
                    .drawBehind {
                        val d = backdrop.origin - origin
                        translate(d.x, d.y) { drawLayer(backdrop.layer) }
                    },
            )
        }
        Box(
            Modifier.background(if (backdrop != null) c.glass else c.surface)
                .border(0.5.dp, c.glassEdge, shape),
            content = content,
        )
    }
}
