package app.codeg.android.core.designsystem.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Motion: durations and curves. When the system has animations turned off
 * ([CodegTheme.reduceMotion]) everything arrives in place.
 */
object CodegMotion {
    const val PAGE_MS = 220
    const val SWITCH_MS = 200
    /** Parallax factor for the page transition. */
    const val NAV_PARALLAX = 4
    /** Decelerating curve: quick start, soft landing. */
    val Decelerate: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)

    fun <T> page(reduceMotion: Boolean): AnimationSpec<T> =
        if (reduceMotion) snap() else tween(PAGE_MS, easing = Decelerate)

    fun <T> switch(reduceMotion: Boolean): AnimationSpec<T> =
        if (reduceMotion) snap() else tween(SWITCH_MS, easing = Decelerate)
}

/**
 * True when the system has "remove animations" on (animator duration scale 0).
 * A scale the app itself set for a long-running job does not count — the user's
 * own setting is what matters.
 */
fun animationsOff(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

val LocalReduceMotion = staticCompositionLocalOf { false }
