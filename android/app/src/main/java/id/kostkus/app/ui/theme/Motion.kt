package id.kostkus.app.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset

object KostkusMotion {
    const val StiffnessTactile = 420f
    const val DampingTactile = 0.84f

    const val StiffnessNavGlide = 380f
    const val DampingNavGlide = 0.88f

    const val MicroDurationMs = 180
    const val EnterDurationMs = 220
    const val ExitDurationMs = 170
    const val StaggerStepMs = 36L

    const val PressedScalePrimary = 0.978f
    const val PressedScaleRow = 0.99f
    const val ShuttleNudgePx = 6f
    const val StaggerOffsetPx = 16f

    const val SlideCommitFraction = 0.78f
    const val SlideFlingThresholdPxPerSec = 1100f
    const val SlideHoldBeforeFireMs = 150L
    const val SlideAutoResetMs = 450L

    const val SwipeTriggerFraction = 0.72f
    const val ZoomMin = 1f
    const val ZoomDoubleTap = 2.4f
    const val ZoomMax = 4f
    const val SkeletonPulseMs = 850
    const val SkeletonAlphaMin = 0.48f
    const val SkeletonAlphaMax = 0.92f
    const val SkeletonAlphaStatic = 0.75f

    const val PageSlideInRatio = 0.14f
    const val PageSlideOutRatio = 0.10f

    fun floatSpring(reduceMotion: Boolean): AnimationSpec<Float> =
        if (reduceMotion) snap() else spring(stiffness = StiffnessTactile, dampingRatio = DampingTactile)

    fun navIndicatorSpring(reduceMotion: Boolean): AnimationSpec<Float> =
        if (reduceMotion) snap() else spring(stiffness = StiffnessNavGlide, dampingRatio = DampingNavGlide)

    fun colorSpec(reduceMotion: Boolean): AnimationSpec<Color> =
        if (reduceMotion) snap() else tween(durationMillis = MicroDurationMs, easing = FastOutSlowInEasing)

    fun bannerEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) EnterTransition.None
        else fadeIn(animationSpec = tween(EnterDurationMs, easing = LinearOutSlowInEasing))

    fun bannerExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) ExitTransition.None
        else fadeOut(animationSpec = tween(ExitDurationMs, easing = FastOutLinearInEasing))

    fun directionalTabTransform(
        forward: Boolean,
        reduceMotion: Boolean,
    ): ContentTransform {
        if (reduceMotion) {
            return EnterTransition.None togetherWith ExitTransition.None
        }
        val offsetSpring = spring<IntOffset>(
            stiffness = StiffnessNavGlide,
            dampingRatio = DampingNavGlide,
        )
        val dir = if (forward) 1 else -1
        val enter = slideInHorizontally(animationSpec = offsetSpring) { fullWidth ->
            dir * (fullWidth * PageSlideInRatio).toInt()
        } + fadeIn(animationSpec = tween(EnterDurationMs, easing = LinearOutSlowInEasing))

        val exit = slideOutHorizontally(animationSpec = offsetSpring) { fullWidth ->
            -dir * (fullWidth * PageSlideOutRatio).toInt()
        } + fadeOut(animationSpec = tween(ExitDurationMs, easing = FastOutSlowInEasing))

        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            sizeTransform = SizeTransform(clip = true),
        )
    }

    fun tabSwapTransform(reduceMotion: Boolean): ContentTransform =
        directionalTabTransform(forward = true, reduceMotion = reduceMotion)
}

@Composable
fun rememberReduceMotion(): Boolean {
    return !ValueAnimator.areAnimatorsEnabled()
}

@Composable
fun StaggerItem(
    index: Int,
    modifier: Modifier = Modifier,
    alreadyPlayed: Boolean = false,
    content: @Composable () -> Unit,
) {
    // shortcut: render langsung tanpa delay beruntun agar kartu muncul instan begitu respons API tiba
    val _unusedIndex = index
    val _unusedPlayed = alreadyPlayed
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        content()
    }
}
