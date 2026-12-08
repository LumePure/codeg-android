package app.codeg.android.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Body/UI text uses the platform default (Roboto); code uses [CodegMono].
 * A bundled developer mono (e.g. JetBrains Mono) can be dropped in later by
 * swapping [CodegMono].
 */
val CodegMono: FontFamily = FontFamily.Monospace

/** Shared style for inline code / commands / monospaced values (iOS `Font.mono(13)`). */
val CodeTextStyle = TextStyle(
    fontFamily = CodegMono,
    fontSize = 13.sp,
    lineHeight = 18.sp,
)

/**
 * The app's own type scale. Only size, weight and line height are defined here —
 * colour is supplied by the caller from [CodegColors].
 *
 * New and rewritten screens use this instead of reaching for
 * `MaterialTheme.typography.*`: the scale is named by role (what the text *is*)
 * rather than by M3 slot, which is what makes a list row, a card title and a
 * footer note look the same everywhere.
 */
object CodegType {
    /** Empty states, welcome pages. */
    val LargeTitle = TextStyle(fontSize = 28.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
    /** Top bar title. */
    val Title = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    /** Body text, row titles. */
    val Body = TextStyle(fontSize = 15.5.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
    /** Body that needs emphasis: card titles. */
    val BodyStrong = TextStyle(fontSize = 15.5.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    /** Explanatory text. */
    val Caption = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
    /** Group headings. */
    val Label = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
    /** Hints, footers. */
    val Hint = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal)
    /** Trailing value on a row. */
    val Value = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal)
    /** Badges, tags, tiny counts. */
    val Micro = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Normal)
    /** Oversized figures: totals, verification codes. */
    val Display = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold)
}

/**
 * The wordmark "Codeg" always uses this weight — one notch lighter than a title —
 * so the top bar, the sidebar and an agent header all read as the same name.
 */
val WordmarkWeight = FontWeight.Medium

/**
 * Material 3 type scale, mapped onto [CodegType] so stock M3 components
 * (dialogs, text fields, bottom sheets) inherit the same sizes instead of the
 * M3 reference scale. Screens should prefer [CodegType] directly.
 */
val CodegTypography = Typography(
    titleLarge = CodegType.LargeTitle,
    titleMedium = CodegType.Title,
    titleSmall = CodegType.BodyStrong,
    bodyLarge = CodegType.Body,
    bodyMedium = CodegType.Body,
    bodySmall = CodegType.Caption,
    labelLarge = CodegType.Label,
    labelMedium = CodegType.Label,
    labelSmall = CodegType.Micro,
)
