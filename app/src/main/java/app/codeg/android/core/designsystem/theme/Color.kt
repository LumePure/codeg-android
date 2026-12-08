package app.codeg.android.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

/**
 * User-selectable accent palettes, ported from the iOS `AccentPalette`. Each has
 * a dark-mode and light-mode fill. The default is [ORANGE], matching iOS.
 *
 * The orange default is the Codeg brand accent and is deliberately kept while
 * the rest of the design system adopts the Mika token structure.
 */
enum class AccentPalette(val id: String, val dark: Color, val light: Color) {
    MINT("mint", Color(0xFF66E0B3), Color(0xFF0F946B)),
    BLUE("blue", Color(0xFF63A8FF), Color(0xFF0073EB)),
    INDIGO("indigo", Color(0xFF8F99FC), Color(0xFF4A4FDB)),
    PURPLE("purple", Color(0xFFC28CFF), Color(0xFF8542D4)),
    PINK("pink", Color(0xFFFF73B5), Color(0xFFDB297D)),
    ORANGE("orange", Color(0xFFFF9E4D), Color(0xFFD96B0D)),
    TEAL("teal", Color(0xFF4DD1DB), Color(0xFF008594)),
    RED("red", Color(0xFFFF7373), Color(0xFFD13033));

    fun resolve(isDark: Boolean): Color = if (isDark) dark else light

    companion object {
        val DEFAULT = ORANGE
        val all: List<AccentPalette> = entries
        fun from(id: String?): AccentPalette = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * The full set of semantic colours used across the app.
 *
 * Two naming layers live side by side on purpose:
 *
 *  - the **original iOS names** (`bg`, `bgElevated`, `textPrimary`, `danger`, …)
 *    which ~100 screens already reference and which must keep compiling;
 *  - the **Mika-style names** (`fill`, `ink`/`ink2`/`ink3`, `ok`/`warn`/`bad`,
 *    `glass`, `cardShadow`, `series`, …) which new and rewritten screens use.
 *
 * Both are always populated from the same source values, so a screen can migrate
 * from one to the other one field at a time without a flag day.
 *
 * Rules of thumb, carried over from the Mika design system:
 *  - pages take every colour from here, never a hard-coded hex;
 *  - saturated colours are reserved for emphasis (primary buttons, selection,
 *    switches, the user's own messages) and for state (ok / needs-you / error);
 *  - icon tiles stay neutral ([neutralSoft]).
 */
@Immutable
data class CodegColors(
    val isDark: Boolean,

    // ---------- iOS-compatible layer (kept for existing screens) ----------
    /** Page background. */
    val bg: Color,
    /** Cards and groups. */
    val bgElevated: Color,
    /** Card stroke. */
    val surfaceStroke: Color,
    /** Hairline divider. */
    val hairline: Color,
    /** Code block / inline-code fill. */
    val codeSurface: Color,
    /** Scroll rails and other thin tracks. */
    val rail: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val danger: Color,
    val accent: Color,
    val onAccent: Color,
    /** Tinted accent wash (16% alpha). */
    val accentDim: Color,

    // ---------- Mika-style layer ----------
    /** Alias of [bgElevated]; use this in new code. */
    val surface: Color,
    /** Light fill: secondary buttons, segmented-control track, code blocks. */
    val fill: Color,
    /** Text level 1 — body. */
    val ink: Color,
    /** Text level 2 — secondary. */
    val ink2: Color,
    /** Text level 3 — auxiliary. */
    val ink3: Color,
    /** Between body and auxiliary: slightly lighter than [ink]. */
    val inkSoft: Color,
    /** Divider; same value as [hairline]. */
    val hair: Color,
    /** Card stroke; same value as [surfaceStroke]. */
    val edge: Color,
    /** Soft accent wash; same value as [accentDim]. */
    val accentSoft: Color,
    val ok: Color,
    val okSoft: Color,
    /** [warn] for text, [warnSolid] for dots and strokes. */
    val warn: Color,
    val warnSolid: Color,
    val warnSoft: Color,
    /** Error; same value as [danger]. */
    val bad: Color,
    val badSoft: Color,
    /** Icon tile background — always neutral. */
    val neutralSoft: Color,
    /** Agent reply bubble fill: a touch darker than the page, distinct from the user's accent bubble. */
    val answer: Color,
    /** Grey pills and off switches. */
    val greySoft: Color,
    /** Floating glass (composer, buttons over content): fill and stroke. */
    val glass: Color,
    val glassEdge: Color,
    /** Card shadow. Transparent in dark mode, where cards rely on their stroke alone. */
    val cardShadow: Color,
    /** Shadow for floating elements. */
    val floatShadow: Color,
    /** Switch thumb. */
    val thumb: Color,
    /**
     * Categorical chart colours, taken in this fixed order; anything beyond the
     * list falls back to [seriesOther]. Colour the shapes only — labels stay in
     * the three ink levels.
     */
    val series: List<Color>,
    val seriesOther: Color,
    /** Chart grid lines. */
    val grid: Color,
) {
    /** Swap the accent, keep everything else. The soft wash keeps its 16% alpha. */
    fun withAccent(accent: Color, onAccent: Color) = copy(
        accent = accent,
        onAccent = onAccent,
        accentDim = accent.copy(alpha = 0.16f),
        accentSoft = accent.copy(alpha = 0.16f),
    )

    /**
     * Chat colours. In light mode the page is pure white, agent replies are a
     * solid light grey bubble and the user's bubble is a solid pale accent; in
     * dark mode replies are one step lighter than the page. Solid fills, never a
     * translucent black over the page, so nothing turns muddy.
     */
    fun forChat(): CodegColors = copy(
        bg = if (isDark) bg else surface,
        answer = if (isDark) Color(0xFF1C1C1F) else Color(0xFFF4F5F7),
        glass = if (isDark) glass else Color(0xF5FFFFFF),
    )

    /**
     * Minimal-list colours for settings-style pages: pure white groups on a light
     * grey page, groups with neither stroke nor shadow. In dark mode the page is
     * pure black and the groups are dark grey.
     */
    fun forPlainList(): CodegColors = copy(
        bg = if (isDark) Color(0xFF000000) else Color(0xFFF2F2F4),
        bgElevated = if (isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF),
        surface = if (isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF),
        edge = Color.Transparent,
        surfaceStroke = Color.Transparent,
        cardShadow = Color.Transparent,
    )

    /** User bubble fill: the pale accent pressed into a solid colour. */
    val userBubble: Color
        get() = accent.copy(alpha = if (isDark) 0.24f else 0.09f)
            .compositeOver(if (isDark) bg else surface)
}

/** Build the colour set for the given mode + accent (iOS `Theme.swift` values). */
fun codegColors(isDark: Boolean, accent: AccentPalette): CodegColors {
    val accentColor = accent.resolve(isDark)
    val onAccent = onAccentColor(accentColor)
    val accentDim = accentColor.copy(alpha = 0.16f)
    return if (isDark) {
        CodegColors(
            isDark = true,
            bg = Color(0xFF0A0B0D),
            bgElevated = Color(0xFF141619),
            surfaceStroke = Color.White.copy(alpha = 0.09f),
            hairline = Color.White.copy(alpha = 0.055f),
            codeSurface = Color.Black.copy(alpha = 0.30f),
            rail = Color.White.copy(alpha = 0.16f),
            textPrimary = Color(0xFFF7F7F7),
            textSecondary = Color(0xFFA3A3A3),
            textTertiary = Color(0xFF707070),
            danger = Color(0xFFF57575),
            accent = accentColor,
            onAccent = onAccent,
            accentDim = accentDim,
            surface = Color(0xFF141619),
            fill = Color(0x0FFFFFFF),
            ink = Color(0xFFF7F7F7),
            ink2 = Color(0xFFA3A3A3),
            ink3 = Color(0xFF707070),
            inkSoft = Color(0xFFC6C6CD),
            hair = Color.White.copy(alpha = 0.055f),
            edge = Color(0x0FFFFFFF),
            accentSoft = accentDim,
            ok = Color(0xFF3CCF7A),
            okSoft = Color(0x243CCF7A),
            warn = Color(0xFFFFB340),
            warnSolid = Color(0xFFFF9F0A),
            warnSoft = Color(0x29FF9F0A),
            bad = Color(0xFFF57575),
            badSoft = Color(0x24FF6961),
            neutralSoft = Color(0x12FFFFFF),
            answer = Color(0x0DFFFFFF),
            greySoft = Color(0x38767680),
            glass = Color(0xB8141619),
            glassEdge = Color(0x14FFFFFF),
            cardShadow = Color.Transparent,
            floatShadow = Color(0xFF000000),
            thumb = Color(0xFFFFFFFF),
            series = listOf(Color(0xFF3987E5), Color(0xFFD95926), Color(0xFF199E70)),
            seriesOther = Color(0xFF5A5B62),
            grid = Color(0x12FFFFFF),
        )
    } else {
        CodegColors(
            isDark = false,
            bg = Color(0xFFF2F4F6),
            bgElevated = Color(0xFFFFFFFF),
            surfaceStroke = Color.Black.copy(alpha = 0.10f),
            hairline = Color.Black.copy(alpha = 0.07f),
            codeSurface = Color.Black.copy(alpha = 0.045f),
            rail = Color.Black.copy(alpha = 0.20f),
            textPrimary = Color(0xFF1C1C1C),
            textSecondary = Color(0xFF616161),
            textTertiary = Color(0xFF8C8C8C),
            danger = Color(0xFFCC2E2E),
            accent = accentColor,
            onAccent = onAccent,
            accentDim = accentDim,
            surface = Color(0xFFFFFFFF),
            fill = Color(0x0A000000),
            ink = Color(0xFF1C1C1C),
            ink2 = Color(0xFF616161),
            ink3 = Color(0xFF8C8C8C),
            inkSoft = Color(0xFF4A4A50),
            hair = Color.Black.copy(alpha = 0.07f),
            edge = Color(0x0D000000),
            accentSoft = accentDim,
            ok = Color(0xFF1F9D55),
            okSoft = Color(0x1F1F9D55),
            warn = Color(0xFFB86E00),
            warnSolid = Color(0xFFFF9F0A),
            warnSoft = Color(0x1FFF9F0A),
            bad = Color(0xFFCC2E2E),
            badSoft = Color(0x1AE5483D),
            neutralSoft = Color(0x0B000000),
            answer = Color(0x09000000),
            greySoft = Color(0x1F767680),
            glass = Color(0xB8FFFFFF),
            glassEdge = Color(0x0F000000),
            cardShadow = Color(0xFF000000),
            floatShadow = Color(0xFF000000),
            thumb = Color(0xFFFFFFFF),
            series = listOf(Color(0xFF2A78D6), Color(0xFFEB6834), Color(0xFF1BAF7A)),
            seriesOther = Color(0xFFB4B5BC),
            grid = Color(0x0F000000),
        )
    }
}

/** Black or white text/icon on a filled accent, chosen by luminance (iOS `onColor`). */
private fun onAccentColor(accent: Color): Color =
    if (accent.luminance() > 0.6f) Color(0xFF0F0F0F) else Color.White

/** The cool indigo glow used in the app background (iOS `CodegBackground`). */
val CodegGlowCool = Color(0xFF4D6BF2)
