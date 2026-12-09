package app.codeg.android.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/**
 * User-selectable accent palettes. The default is [BLUE], matching Mika.
 *
 * Every entry takes its light and dark tone from Mika's `accentTone`, so the
 * accent always clears the same contrast floor: text on it never drops below the
 * default blue, and the accent itself keeps at least 3:1 against the page.
 */
enum class AccentPalette(val id: String, val dark: Color, val light: Color, val onDark: Color, val onLight: Color) {
    BLUE("blue", Color(0xFF3D97FF), Color(0xFF0A7CFF), Color.White, Color.White),
    INDIGO("indigo", Color(0xFF7D7AFF), Color(0xFF5856D6), Color.White, Color.White),
    PURPLE("purple", Color(0xFFBF5AF2), Color(0xFF9B3FD9), Color.White, Color.White),
    PINK("pink", Color(0xFFFF4F80), Color(0xFFE0306A), Color.White, Color.White),
    TEAL("teal", Color(0xFF1E9E97), Color(0xFF0A8F8A), Color.White, Color.White),
    // In dark mode graphite is a light grey, so it carries dark text instead.
    GRAPHITE("graphite", Color(0xFFE5E5EA), Color(0xFF3A3A3C), Color(0xFF1C1C1E), Color.White),
    ORANGE("orange", Color(0xFFFF9E4D), Color(0xFFD96B0D), Color(0xFF1C1C1E), Color.White),
    RED("red", Color(0xFFFF7373), Color(0xFFD13033), Color(0xFF1C1C1E), Color.White);

    fun resolve(isDark: Boolean): Color = if (isDark) dark else light

    /** Text and icon colour on top of the filled accent. */
    fun onAccent(isDark: Boolean): Color = if (isDark) onDark else onLight

    companion object {
        val DEFAULT = BLUE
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
        accentDim = accent.copy(alpha = if (isDark) 0x29 / 255f else 0x1A / 255f),
        accentSoft = accent.copy(alpha = if (isDark) 0x29 / 255f else 0x1A / 255f),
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
    val onAccent = accent.onAccent(isDark)
    // Mika 的淡底透明度：浅色 10%、深色 16%
    val accentDim = accentColor.copy(alpha = if (isDark) 0x29 / 255f else 0x1A / 255f)
    return if (isDark) {
        CodegColors(
            isDark = true,
            bg = Color(0xFF0E0E10),
            bgElevated = Color(0xFF1A1A1D),
            surfaceStroke = Color(0x0FFFFFFF),
            hairline = Color(0x14FFFFFF),
            codeSurface = Color(0x0FFFFFFF),
            rail = Color.White.copy(alpha = 0.16f),
            textPrimary = Color(0xFFF2F2F4),
            textSecondary = Color(0xFFA4A5AD),
            textTertiary = Color(0xFF6C6D75),
            danger = Color(0xFFFF6961),
            accent = accentColor,
            onAccent = onAccent,
            accentDim = accentDim,
            surface = Color(0xFF1A1A1D),
            fill = Color(0x0FFFFFFF),
            ink = Color(0xFFF2F2F4),
            ink2 = Color(0xFFA4A5AD),
            ink3 = Color(0xFF6C6D75),
            inkSoft = Color(0xFFC6C6CD),
            hair = Color(0x14FFFFFF),
            edge = Color(0x0FFFFFFF),
            accentSoft = accentDim,
            ok = Color(0xFF3CCF7A),
            okSoft = Color(0x243CCF7A),
            warn = Color(0xFFFFB340),
            warnSolid = Color(0xFFFF9F0A),
            warnSoft = Color(0x29FF9F0A),
            bad = Color(0xFFFF6961),
            badSoft = Color(0x24FF6961),
            neutralSoft = Color(0x12FFFFFF),
            answer = Color(0x0DFFFFFF),
            greySoft = Color(0x38767680),
            glass = Color(0xB81A1A1D),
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
            bg = Color(0xFFF7F7F8),
            bgElevated = Color(0xFFFFFFFF),
            surfaceStroke = Color(0x0D000000),
            hairline = Color(0x12000000),
            codeSurface = Color(0x0A000000),
            rail = Color.Black.copy(alpha = 0.20f),
            textPrimary = Color(0xFF1C1C1E),
            textSecondary = Color(0xFF5F6068),
            textTertiary = Color(0xFF9A9BA3),
            danger = Color(0xFFE5483D),
            accent = accentColor,
            onAccent = onAccent,
            accentDim = accentDim,
            surface = Color(0xFFFFFFFF),
            fill = Color(0x0A000000),
            ink = Color(0xFF1C1C1E),
            ink2 = Color(0xFF5F6068),
            ink3 = Color(0xFF9A9BA3),
            inkSoft = Color(0xFF4A4A50),
            hair = Color(0x12000000),
            edge = Color(0x0D000000),
            accentSoft = accentDim,
            ok = Color(0xFF1F9D55),
            okSoft = Color(0x1F1F9D55),
            warn = Color(0xFFB86E00),
            warnSolid = Color(0xFFFF9F0A),
            warnSoft = Color(0x1FFF9F0A),
            bad = Color(0xFFE5483D),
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
