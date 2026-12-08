package app.codeg.android.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.codeg.android.core.designsystem.theme.CodegMotion
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegSize
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType

/**
 * A subtle press scale for interactive controls. Switched off automatically when
 * the system has animations turned off.
 */
fun Modifier.pressScale(
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    targetScale: Float = 0.97f,
): Modifier = composed {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduce = CodegTheme.reduceMotion
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduce) targetScale else 1f,
        animationSpec = if (reduce) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 650f),
        label = "press-scale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

// ---------- Switch ----------

/**
 * Switch: 44×26, accent when on, 200ms decelerating animation, arriving in place
 * when the system has animations off. A null [onCheckedChange] makes it
 * display-only, for rows that are tappable as a whole.
 */
@Composable
fun CodegSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val position by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reduce) snap() else spring(dampingRatio = 0.86f, stiffness = 500f),
        label = "switch",
    )
    val thumbStretch by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduce) 1.22f else 1f,
        animationSpec = if (reduce) snap() else spring(dampingRatio = 0.8f, stiffness = 600f),
        label = "switch-stretch",
    )
    // In a minimal list "on" is the ink colour (inverted in dark mode) rather than
    // the accent, so a page of switches stays calm.
    val plain = LocalPlainList.current
    val on = if (plain) c.ink else c.accent
    val track by animateColorAsState(if (checked) on else c.greySoft, CodegMotion.switch(reduce), label = "switch-track")
    val thumb = if (plain && c.isDark && checked) c.surface else c.thumb
    val ring = c.floatShadow.copy(alpha = 0.12f)
    Box(
        modifier
            .then(
                if (onCheckedChange != null) {
                    Modifier.minimumInteractiveComponentSize()
                        .toggleable(
                            checked,
                            enabled = enabled,
                            role = Role.Switch,
                            interactionSource = interactionSource,
                            indication = null,
                            onValueChange = onCheckedChange,
                        )
                } else {
                    Modifier
                },
            )
            .size(44.dp, 26.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .drawBehind {
                drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2))
                val r = 11.dp.toPx()
                val inset = 2.dp.toPx()
                val cx = inset + r + (size.width - 2 * (inset + r)) * position
                val center = Offset(cx, size.height / 2)
                val w = r * 2 * thumbStretch
                val h = r * 2
                val thumbLeft = (center.x - w / 2).coerceIn(inset, size.width - inset - w)
                drawRoundRect(
                    color = ring,
                    topLeft = Offset(thumbLeft - 0.6.dp.toPx(), center.y - h / 2 - 0.1.dp.toPx()),
                    size = Size(w + 1.2.dp.toPx(), h + 1.2.dp.toPx()),
                    cornerRadius = CornerRadius(h / 2),
                )
                drawRoundRect(
                    color = thumb,
                    topLeft = Offset(thumbLeft, center.y - h / 2),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2),
                )
            },
    )
}

// ---------- Pills ----------

enum class PillTone { Ok, Warn, Neutral, Accent }

/**
 * Status pill: available, needs you, disabled; the accent tone marks "in use"
 * (for instance which model is serving which purpose).
 */
@Composable
fun StatusPill(text: String, tone: PillTone = PillTone.Neutral, modifier: Modifier = Modifier) {
    val c = CodegTheme.colors
    // Minimal list: status is grey text; only what needs you gets the warning colour.
    if (LocalPlainList.current) {
        Text(
            text,
            modifier,
            style = CodegType.Value,
            color = if (tone == PillTone.Warn) c.warn else c.ink3,
            maxLines = 1,
        )
        return
    }
    val (bg, fg) = when (tone) {
        PillTone.Ok -> c.okSoft to c.ok
        PillTone.Warn -> c.warnSoft to c.warn
        PillTone.Accent -> c.accentSoft to c.accent
        PillTone.Neutral -> c.greySoft to c.ink2
    }
    Text(
        text,
        modifier.background(bg, CodegShape.Pill).padding(horizontal = 9.dp, vertical = 3.dp),
        style = PillText,
        color = fg,
        maxLines = 1,
    )
}

private val PillText = CodegType.Hint.copy(fontWeight = FontWeight.SemiBold)

// ---------- Buttons ----------

/** Primary (solid accent), Secondary (card fill, accent text), Tonal (light fill), Text. */
enum class ButtonKind { Primary, Secondary, Tonal, Text }

/** Large: 52dp at the bottom of a page. Medium: 42dp side by side in a card. Small: a 32dp inline pill. */
enum class ButtonSize(val height: Dp, val shape: RoundedCornerShape, val text: androidx.compose.ui.text.TextStyle, val padding: Dp) {
    Large(CodegSize.Button, CodegShape.Button, CodegType.BodyStrong, 20.dp),
    Medium(42.dp, CodegShape.Chip, CodegType.Body.copy(fontWeight = FontWeight.SemiBold), 14.dp),
    Small(32.dp, CodegShape.Card, CodegType.Caption.copy(fontWeight = FontWeight.SemiBold), 14.dp),
}

/** Button. [modifier] decides the width: full width, a weight share, or wrapped around the text. */
@Composable
fun CodegButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    size: ButtonSize = ButtonSize.Large,
    enabled: Boolean = true,
    maxLines: Int = 1,
    icon: ImageVector? = null,
) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    val shape = size.shape
    val interactionSource = remember { MutableInteractionSource() }
    val (targetBg, targetFg) = when (kind) {
        ButtonKind.Primary -> c.accent to c.onAccent
        ButtonKind.Secondary -> c.surface to c.accent
        ButtonKind.Tonal -> c.fill to c.ink
        ButtonKind.Text -> Color.Transparent to c.accent
    }
    val bg by animateColorAsState(targetBg, CodegMotion.switch(reduce), label = "btn-bg")
    val fg by animateColorAsState(targetFg, CodegMotion.switch(reduce), label = "btn-fg")
    Box(
        modifier
            .pressScale(enabled = enabled, interactionSource = interactionSource)
            .then(
                if (kind == ButtonKind.Secondary) Modifier.cardSurface(c, shape) else Modifier.background(bg, shape),
            )
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .alpha(if (enabled) 1f else 0.45f)
            .then(
                if (maxLines == 1) {
                    Modifier.height(size.height).padding(horizontal = size.padding)
                } else {
                    Modifier.heightIn(min = size.height).padding(horizontal = size.padding, vertical = 4.dp)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(18.dp), tint = fg)
            Text(
                text,
                style = size.text,
                color = fg,
                textAlign = TextAlign.Center,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ---------- Segmented control ----------

/** Segmented control: a light fill with the selected segment floating in white. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    Row(modifier.fillMaxWidth().background(c.fill, SegmentOuter).padding(2.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            val interactionSource = remember { MutableInteractionSource() }
            val pillBg by animateColorAsState(
                if (on) c.surface else Color.Transparent,
                CodegMotion.switch(reduce),
                label = "seg-bg",
            )
            val labelColor by animateColorAsState(
                if (on) c.ink else c.ink2,
                CodegMotion.switch(reduce),
                label = "seg-fg",
            )
            Box(
                Modifier.weight(1f).height(32.dp)
                    .pressScale(interactionSource = interactionSource, targetScale = 0.98f)
                    .then(
                        if (on) {
                            Modifier.shadow(1.dp, SegmentInner, clip = false, ambientColor = c.cardShadow, spotColor = c.cardShadow)
                        } else {
                            Modifier
                        },
                    )
                    .background(pillBg, SegmentInner)
                    .clip(SegmentInner)
                    .selectable(
                        on,
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        role = Role.Tab,
                    ) { onSelect(i) }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = SegmentText, color = labelColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private val SegmentOuter = CodegShape.Tile
private val SegmentInner = CodegShape.Tile
private val SegmentText = CodegType.Caption.copy(fontWeight = FontWeight.Medium)

// ---------- Top bar ----------

/** An icon button for the top bar: a 40dp circle; [glass] gives it a floating card fill. */
@Composable
fun BarIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    glass: Boolean = false,
    enabled: Boolean = true,
    badge: Boolean = false,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    iconSize: Dp = CodegSize.Icon,
) {
    val c = CodegTheme.colors
    Box(
        modifier.size(CodegSize.IconButton)
            .then(if (glass) Modifier.floatShadow(c, CircleShape).background(c.surface, CircleShape) else Modifier)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClickLabel = label, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, Modifier.size(iconSize).alpha(if (enabled) 1f else 0.35f), tint = tint.takeOrElse { c.ink })
        if (badge) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 7.dp).size(8.dp)
                    .background(c.bg, CircleShape).padding(1.dp).background(c.accent, CircleShape),
            )
        }
    }
}

/**
 * Top bar: 56dp tall, an icon button on each side, a centred title with an
 * optional subtitle. The fill defaults to transparent so the brand backdrop
 * shows through; pass [background] for a bar that must hide content scrolling
 * underneath it.
 */
@Composable
fun TopBar(
    title: String,
    left: ImageVector? = null,
    onLeft: () -> Unit = {},
    leftLabel: String = "",
    leftBadge: Boolean = false,
    right: (@Composable RowScope.() -> Unit)? = null,
    subtitle: String? = null,
    subtitleColor: Color = Color.Unspecified,
    background: Color = Color.Transparent,
    /** Replaces the plain [title] text — a server switcher or a filter chip, for instance. */
    titleContent: (@Composable () -> Unit)? = null,
) {
    val c = CodegTheme.colors
    Box(Modifier.fillMaxWidth().pageBackground(background).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            Modifier.fillMaxWidth().height(CodegSize.TopBar).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (left != null) {
                BarIconButton(left, leftLabel, onLeft, badge = leftBadge)
            } else {
                Spacer(Modifier.size(CodegSize.IconButton))
            }
            Column(
                Modifier.weight(1f).padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (titleContent != null) {
                    titleContent()
                } else {
                    Text(title, style = CodegType.Title, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        subtitle,
                        style = CodegType.Hint,
                        fontWeight = FontWeight.Medium,
                        color = if (subtitleColor == Color.Unspecified) c.ink3 else subtitleColor,
                        maxLines = 1,
                    )
                }
            }
            if (right != null) {
                Row(verticalAlignment = Alignment.CenterVertically, content = right)
            } else {
                Spacer(Modifier.size(CodegSize.IconButton))
            }
        }
    }
}

// ---------- Chips ----------

/**
 * A selectable chip (providers, endpoint kinds): 34dp tall on a card fill;
 * selected is a solid ink fill with inverted text. [small] is the inline size.
 */
@Composable
fun SelectChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    enabled: Boolean = true,
) {
    val c = CodegTheme.colors
    val reduce = CodegTheme.reduceMotion
    val shape = if (small) CodegShape.Tile else CodegShape.Pill
    val interactionSource = remember { MutableInteractionSource() }
    val targetBg = when {
        selected -> c.ink
        small -> c.fill
        else -> c.surface
    }
    val targetFg = when {
        selected -> c.bg
        !enabled -> c.ink.copy(alpha = 0.38f)
        else -> c.ink
    }
    val bg by animateColorAsState(targetBg, CodegMotion.switch(reduce), label = "chip-bg")
    val fg by animateColorAsState(targetFg, CodegMotion.switch(reduce), label = "chip-fg")
    Box(
        modifier
            .pressScale(enabled = enabled, interactionSource = interactionSource)
            .then(if (selected || small) Modifier.background(bg, shape) else Modifier.cardSurface(c, shape))
            .clip(shape)
            .selectable(
                selected,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .height(if (small) 28.dp else 34.dp)
            .padding(horizontal = if (small) 10.dp else 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = if (small) SmallChipText else ChipText, maxLines = 1, softWrap = false, color = fg)
    }
}

private val SmallChipText = CodegType.Micro.copy(fontWeight = FontWeight.Medium)
private val ChipText = CodegType.Caption.copy(fontWeight = FontWeight.Medium)

enum class TagTone { Neutral, Accent }

/** A small capability tag: neutral fill by default, accent wash for the highlighted one. */
@Composable
fun CapabilityTag(text: String, tone: TagTone = TagTone.Neutral, modifier: Modifier = Modifier) {
    val c = CodegTheme.colors
    val (bg, fg) = when (tone) {
        TagTone.Neutral -> c.fill to c.ink2
        TagTone.Accent -> c.accentSoft to c.accent
    }
    Text(
        text,
        modifier.background(bg, CodegShape.Tile).padding(horizontal = 7.dp, vertical = 3.dp),
        style = CodegType.Micro,
        color = fg,
        maxLines = 1,
    )
}

/** Row of progress dots for an onboarding flow. */
@Composable
fun ProgressDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val c = CodegTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { i ->
            Box(
                Modifier
                    .then(if (i == current) Modifier.width(18.dp) else Modifier.size(6.dp))
                    .height(6.dp)
                    .background(if (i == current) c.accent else c.greySoft, CircleShape),
            )
        }
    }
}
