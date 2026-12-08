package app.codeg.android.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Spacing. Pages keep [Page] on the left and right.
 *
 * [CodegDimens] still exists for the screens that already read
 * `CodegTheme.dimens.*`; new code uses this object.
 */
object CodegSpace {
    val S4 = 4.dp
    val S8 = 8.dp
    val S12 = 12.dp
    val S16 = 16.dp
    val S20 = 20.dp
    val S24 = 24.dp
    val Page = 16.dp
}

/** Sizes of the recurring elements. */
object CodegSize {
    val TopBar = 56.dp
    val IconButton = 40.dp
    /** Minimum height of a list row. */
    val RowMin = 52.dp
    val Button = 52.dp
    val Composer = 52.dp
    val Icon = 22.dp
    /** The icon tile on the leading edge of a list row; the glyph inside is [TileIcon]. */
    val Tile = 30.dp
    val TileIcon = 18.dp
    /** Small trailing glyphs: chevrons and the like. */
    val SmallIcon = 16.dp
    const val IconStroke = 1.7f
}

/** Corner radii. */
object CodegRadius {
    /** Tiny: badges, dots. */
    val Micro = 4.dp
    /** The tail corner of a chat bubble. */
    val BubbleTail = 6.dp
    val Tile = 9.dp
    /** Small cards, images, chips. */
    val Chip = 12.dp
    val Button = 14.dp
    val Card = 16.dp
    val Bubble = 20.dp
    /** Chat bubbles for both the user and the agent. */
    val ChatBubble = 16.dp
    /** Large cards, dialogs, bottom sheets. */
    val Sheet = 24.dp
    /** Group cards in minimal-list pages. */
    val PlainCard = 22.dp
}

/**
 * Ready-made shapes. Top-level constants, so recomposition never allocates a
 * new one.
 */
object CodegShape {
    val Micro = RoundedCornerShape(CodegRadius.Micro)
    val Card = RoundedCornerShape(CodegRadius.Card)
    val PlainCard = RoundedCornerShape(CodegRadius.PlainCard)
    val Chip = RoundedCornerShape(CodegRadius.Chip)
    val Sheet = RoundedCornerShape(CodegRadius.Sheet)
    /** Bottom sheet: rounded on top, square at the bottom. */
    val SheetTop = RoundedCornerShape(topStart = CodegRadius.Bubble, topEnd = CodegRadius.Bubble)
    /** The user's message: the tail corner is bottom-end. */
    val UserBubble = RoundedCornerShape(
        CodegRadius.ChatBubble,
        CodegRadius.ChatBubble,
        CodegRadius.BubbleTail,
        CodegRadius.ChatBubble,
    )
    /** The agent's reply: the tail corner is bottom-start, mirroring the user's bubble. */
    val AnswerBubble = RoundedCornerShape(
        CodegRadius.ChatBubble,
        CodegRadius.ChatBubble,
        CodegRadius.ChatBubble,
        CodegRadius.BubbleTail,
    )
    /** A follow-up reply in a run: the corner that touches the previous bubble is tightened too. */
    val AnswerBubbleJoined = RoundedCornerShape(
        CodegRadius.BubbleTail,
        CodegRadius.ChatBubble,
        CodegRadius.ChatBubble,
        CodegRadius.BubbleTail,
    )
    val Button = RoundedCornerShape(CodegRadius.Button)
    val Tile = RoundedCornerShape(CodegRadius.Tile)
    /**
     * Composer shell: a fixed radius that does not grow rounder as the field
     * wraps to several lines (unlike [Pill]).
     */
    val Composer = RoundedCornerShape(CodegRadius.Sheet)
    val Pill = CircleShape
}
