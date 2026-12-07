package id.kostkus.app.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import id.kostkus.app.data.model.ReceiptDto
import id.kostkus.app.ui.theme.CanvasAlabaster
import id.kostkus.app.ui.theme.DisabledInk
import id.kostkus.app.ui.theme.DisabledSurface
import id.kostkus.app.ui.theme.FieldRuleIdle
import id.kostkus.app.ui.theme.HairlineDivider
import id.kostkus.app.ui.theme.HairlineSubtle
import id.kostkus.app.ui.theme.InkNavy800
import id.kostkus.app.ui.theme.InkNavy900
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusRadii
import id.kostkus.app.ui.theme.KostkusSpace
import id.kostkus.app.ui.theme.MutedInk
import id.kostkus.app.ui.theme.SlateNavy700
import id.kostkus.app.ui.theme.StatusDangerBg
import id.kostkus.app.ui.theme.StatusDangerFg
import id.kostkus.app.ui.theme.StatusNeutralBg
import id.kostkus.app.ui.theme.StatusNeutralFg
import id.kostkus.app.ui.theme.StatusSuccessBg
import id.kostkus.app.ui.theme.StatusSuccessFg
import id.kostkus.app.ui.theme.StatusWarningBg
import id.kostkus.app.ui.theme.StatusWarningFg
import id.kostkus.app.ui.theme.SubtleInk
import id.kostkus.app.ui.theme.SurfaceMuted
import id.kostkus.app.ui.theme.SurfacePure
import id.kostkus.app.ui.theme.WhiteOnNavyMuted
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.util.Formatters
import id.kostkus.app.util.ReceiptImageExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class NavTabItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun KostkusTopBar(
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(
        color = CanvasAlabaster,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = KostkusSpace.screenHorizontal,
                    end = KostkusSpace.lg,
                    top = KostkusSpace.md,
                    bottom = KostkusSpace.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkNavy900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                content = actions,
            )
        }
    }
}

@Composable
fun CircleHeaderAction(
    icon: ImageVector,
    contentDesc: String,
    onClick: () -> Unit,
    badgeCount: Int = 0,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) KostkusMotion.PressedScalePrimary else 1f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "headerActionScale",
    )

    Box(
        modifier = Modifier
            .size(KostkusSpace.touchMin)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.Button
                contentDescription = contentDesc
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = SurfacePure,
            border = BorderStroke(
                width = if (isFocused) KostkusSpace.focusRing else KostkusSpace.hairline,
                color = if (isFocused) SlateNavy700 else HairlineSubtle,
            ),
            shadowElevation = 1.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = InkNavy900,
                    modifier = Modifier.size(KostkusSpace.iconMd),
                )
            }
        }
        if (badgeCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = KostkusSpace.xxs, end = KostkusSpace.xxs),
                shape = CircleShape,
                color = InkNavy900,
                contentColor = SurfacePure,
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Composable
fun KostkusBottomBar(
    tabs: List<NavTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    if (tabs.isEmpty()) return
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val clampedTarget = selectedIndex.coerceIn(0, tabs.lastIndex)
    val animatedIndexState = animateFloatAsState(
        targetValue = clampedTarget.toFloat(),
        animationSpec = KostkusMotion.navIndicatorSpring(reduceMotion),
        label = "dockSlidingIndicator",
    )

    var innerWidthPx by remember { mutableFloatStateOf(0f) }
    val slotWidthPx = if (tabs.isNotEmpty()) innerWidthPx / tabs.size.toFloat() else 0f
    val slotWidthDp = with(density) { slotWidthPx.toDp() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = KostkusSpace.lg,
                vertical = KostkusSpace.sm,
            ),
    ) {
        Surface(
            shape = KostkusRadii.pill,
            color = SurfacePure,
            border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(KostkusSpace.xs)
                    .onSizeChanged { innerWidthPx = it.width.toFloat() },
            ) {
                // Single physical Navy pill indicator gliding purely in RenderNode (0 recompositions per frame)
                if (slotWidthPx > 0f) {
                    Box(
                        modifier = Modifier
                            .width(slotWidthDp)
                            .height(KostkusSpace.touchMin)
                            .graphicsLayer {
                                translationX = animatedIndexState.value * slotWidthPx
                            }
                            .clip(KostkusRadii.pill)
                            .background(InkNavy900),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { index, item ->
                        val isSelected = clampedTarget == index
                        val interactionSource = remember { MutableInteractionSource() }
                        val isFocused by interactionSource.collectIsFocusedAsState()
                        val isPressed by interactionSource.collectIsPressedAsState()

                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) SurfacePure else MutedInk,
                            animationSpec = KostkusMotion.colorSpec(reduceMotion),
                            label = "dockTabColor",
                        )

                        val pressScale by animateFloatAsState(
                            targetValue = if (isPressed && !reduceMotion) KostkusMotion.PressedScalePrimary else 1f,
                            animationSpec = KostkusMotion.floatSpring(reduceMotion),
                            label = "dockItemPressScale",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(KostkusSpace.touchMin)
                                .graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                }
                                .clip(KostkusRadii.pill)
                                .then(
                                    if (isFocused) {
                                        Modifier.border(KostkusSpace.focusRing, SlateNavy700, KostkusRadii.pill)
                                    } else {
                                        Modifier
                                    }
                                )
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                    contentDescription = item.label
                                }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        if (index != selectedIndex) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelect(index)
                                        }
                                    },
                                )
                                .padding(horizontal = KostkusSpace.xs),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavyHeroCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reduceMotion) KostkusMotion.PressedScaleRow else 1f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "navyStageScale",
    )

    Card(
        shape = KostkusRadii.stage,
        colors = CardDefaults.cardColors(containerColor = InkNavy900, contentColor = SurfacePure),
        border = if (isFocused) BorderStroke(KostkusSpace.focusRing, SlateNavy700) else BorderStroke(KostkusSpace.hairline, InkNavy800),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .semantics { role = Role.Button }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                } else {
                    Modifier
                }
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KostkusSpace.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
            content = content,
        )
    }
}

@Composable
fun WhiteSurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(KostkusSpace.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reduceMotion) KostkusMotion.PressedScaleRow else 1f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "surfaceCardScale",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> SlateNavy700
            onClick != null && (isPressed || isHovered) -> FieldRuleIdle
            else -> HairlineSubtle
        },
        animationSpec = KostkusMotion.colorSpec(reduceMotion),
        label = "surfaceCardBorder",
    )

    Card(
        shape = KostkusRadii.card,
        colors = CardDefaults.cardColors(containerColor = SurfacePure, contentColor = InkNavy900),
        border = BorderStroke(if (isFocused) KostkusSpace.focusRing else KostkusSpace.hairline, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .semantics { role = Role.Button }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                } else {
                    Modifier
                }
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
            content = content,
        )
    }
}

@Composable
fun GroupedActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val rowBg by animateColorAsState(
        targetValue = when {
            isPressed -> SurfaceMuted
            isHovered || isFocused -> CanvasAlabaster
            else -> SurfacePure
        },
        animationSpec = KostkusMotion.colorSpec(reduceMotion),
        label = "groupedRowBg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(rowBg)
            .then(
                if (isFocused) {
                    Modifier.border(KostkusSpace.focusRing, SlateNavy700)
                } else {
                    Modifier
                }
            )
            .semantics { role = Role.Button }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = KostkusSpace.lg, vertical = KostkusSpace.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SlateNavy700,
            modifier = Modifier.size(KostkusSpace.iconMd),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkNavy900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelLarge,
                color = InkNavy900,
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = SubtleInk,
            modifier = Modifier.size(KostkusSpace.iconMd),
        )
    }
}

@Composable
fun ShuttlePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inverseOnNavy: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val isInteractive = enabled && !loading

    val scale by animateFloatAsState(
        targetValue = if (isInteractive && isPressed && !reduceMotion) KostkusMotion.PressedScalePrimary else 1f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "shuttleScale",
    )
    val arrowShift by animateFloatAsState(
        targetValue = if (isInteractive && (isPressed || isHovered) && !reduceMotion) KostkusMotion.ShuttleNudgePx else 0f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "shuttleArrowShift",
    )

    val containerBg = when {
        !enabled -> DisabledSurface
        inverseOnNavy -> SurfacePure
        isPressed -> InkNavy800
        else -> InkNavy900
    }
    val labelColor = when {
        !enabled -> DisabledInk
        inverseOnNavy -> InkNavy900
        else -> SurfacePure
    }
    val circleBg = when {
        !enabled -> SurfacePure
        inverseOnNavy -> InkNavy900
        else -> SurfacePure
    }
    val arrowTint = when {
        !enabled -> DisabledInk
        inverseOnNavy -> SurfacePure
        else -> InkNavy900
    }
    val circleSize = if (inverseOnNavy) KostkusSpace.shuttleCircleCompact else KostkusSpace.shuttleCircle

    Surface(
        shape = KostkusRadii.pill,
        color = containerBg,
        border = if (isFocused) BorderStroke(KostkusSpace.focusRing, SlateNavy700) else null,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = KostkusSpace.touchMin)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.Button
                contentDescription = text
            }
            .clickable(
                enabled = isInteractive,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = KostkusSpace.screenHorizontal,
                    end = 6.dp,
                    top = 6.dp,
                    bottom = 6.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(KostkusSpace.sm))
            Box(
                modifier = Modifier
                    .size(circleSize)
                    .clip(CircleShape)
                    .background(circleBg),
                contentAlignment = Alignment.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = arrowTint,
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                translationX = arrowShift
                            },
                    )
                }
            }
        }
    }
}

@Composable
fun SlideToConfirmButton(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmedText: String = "Terkonfirmasi",
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val thumbPx = with(density) { KostkusSpace.slideThumbSize.toPx() }
    val padPx = with(density) { KostkusSpace.slideTrackPad.toPx() }

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val maxDragPx = (trackWidthPx - thumbPx - padPx * 2f).coerceAtLeast(1f)

    val dragOffset = remember { Animatable(0f) }
    var confirmed by remember { mutableStateOf(false) }
    var thresholdTicked by remember { mutableStateOf(false) }

    val isInteractive = enabled && !loading && !confirmed

    // Reset slider smoothly if the caller remains mounted after loading finishes (e.g. validation error)
    LaunchedEffect(loading, enabled, maxDragPx) {
        if (loading && maxDragPx > 1f) {
            if (reduceMotion) dragOffset.snapTo(maxDragPx)
            else dragOffset.animateTo(maxDragPx, KostkusMotion.floatSpring(false))
        } else if (!loading && confirmed) {
            delay(KostkusMotion.SlideAutoResetMs)
            confirmed = false
            thresholdTicked = false
            if (reduceMotion) dragOffset.snapTo(0f)
            else dragOffset.animateTo(0f, KostkusMotion.floatSpring(false))
        } else if (!enabled && dragOffset.value > 0f) {
            confirmed = false
            thresholdTicked = false
            dragOffset.snapTo(0f)
        }
    }

    fun triggerConfirmCommit() {
        if (!isInteractive) return
        confirmed = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            if (maxDragPx > 1f) {
                if (reduceMotion) {
                    dragOffset.snapTo(maxDragPx)
                } else {
                    dragOffset.animateTo(maxDragPx, KostkusMotion.floatSpring(false))
                    delay(KostkusMotion.SlideHoldBeforeFireMs)
                }
            }
            onConfirm()
        }
    }

    val draggableState = rememberDraggableState { delta ->
        if (!isInteractive || maxDragPx <= 1f) return@rememberDraggableState
        val next = (dragOffset.value + delta).coerceIn(0f, maxDragPx)
        val nextProgress = next / maxDragPx
        if (nextProgress >= KostkusMotion.SlideCommitFraction && !thresholdTicked) {
            thresholdTicked = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else if (nextProgress < KostkusMotion.SlideCommitFraction && thresholdTicked) {
            thresholdTicked = false
        }
        scope.launch {
            dragOffset.snapTo(next)
        }
    }

    val trackBg by animateColorAsState(
        targetValue = when {
            !enabled -> DisabledSurface
            confirmed || loading -> InkNavy800
            else -> InkNavy900
        },
        animationSpec = KostkusMotion.colorSpec(reduceMotion),
        label = "slideTrackBg",
    )

    val labelColor = if (enabled) SurfacePure else DisabledInk
    val arrowTint = if (enabled) InkNavy900 else DisabledInk

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(KostkusSpace.slideTrackHeight)
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            .clip(KostkusRadii.pill)
            .background(trackBg)
            .drawBehind {
                if (enabled && dragOffset.value > 1f) {
                    val fillWidth = (thumbPx + padPx * 2f + dragOffset.value).coerceAtMost(size.width)
                    drawRoundRect(
                        color = InkNavy800,
                        size = Size(fillWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            }
            .then(
                if (isFocused) {
                    Modifier.border(KostkusSpace.focusRing, SlateNavy700, KostkusRadii.pill)
                } else {
                    Modifier
                }
            )
            .focusable(enabled = isInteractive, interactionSource = interactionSource)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = text
                if (isInteractive) {
                    onClick(label = text) {
                        triggerConfirmCommit()
                        true
                    }
                }
            }
            .draggable(
                state = draggableState,
                orientation = Orientation.Horizontal,
                enabled = isInteractive,
                onDragStopped = { velocity ->
                    if (!isInteractive) return@draggable
                    val currentProgress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)
                    val shouldCommit = currentProgress >= KostkusMotion.SlideCommitFraction ||
                        (velocity >= KostkusMotion.SlideFlingThresholdPxPerSec && currentProgress >= 0.45f)
                    if (shouldCommit) {
                        triggerConfirmCommit()
                    } else {
                        thresholdTicked = false
                        if (reduceMotion) {
                            dragOffset.snapTo(0f)
                        } else {
                            dragOffset.animateTo(0f, KostkusMotion.floatSpring(false))
                        }
                    }
                },
            )
            .padding(horizontal = KostkusSpace.slideTrackPad),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Center instruction / confirmed label (alpha computed in graphicsLayer = 0 drag recompositions)
        Text(
            text = if (confirmed || loading) confirmedText else text,
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = KostkusSpace.slideThumbSize + KostkusSpace.sm,
                    end = KostkusSpace.md,
                )
                .graphicsLayer {
                    val dragProgress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)
                    alpha = if (confirmed || loading) {
                        1f
                    } else {
                        (1f - dragProgress * 1.25f).coerceIn(0.15f, 1f)
                    }
                },
        )

        // Draggable white circular thumb (translated purely via graphicsLayer)
        Box(
            modifier = Modifier
                .size(KostkusSpace.slideThumbSize)
                .graphicsLayer {
                    translationX = dragOffset.value
                }
                .clip(CircleShape)
                .background(SurfacePure),
            contentAlignment = Alignment.Center,
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(KostkusSpace.iconMd),
                        strokeWidth = 2.dp,
                        color = InkNavy900,
                    )
                }
                confirmed -> {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = InkNavy900,
                        modifier = Modifier.size(KostkusSpace.iconLg),
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier.size(KostkusSpace.iconMd),
                    )
                }
            }
        }
    }
}

@Composable
fun KostkusCleanField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    errorText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val hasError = !errorText.isNullOrBlank()

    val focusScale by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "cleanFieldUnderline",
    )
    val labelTint by animateColorAsState(
        targetValue = when {
            !enabled -> DisabledInk
            hasError -> StatusDangerFg
            isFocused -> InkNavy900
            else -> MutedInk
        },
        animationSpec = KostkusMotion.colorSpec(reduceMotion),
        label = "cleanFieldLabelTint",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = false) {
                contentDescription = label
            },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelTint,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SubtleInk,
                        maxLines = if (singleLine) 1 else minLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    minLines = minLines,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = if (enabled) InkNavy900 else DisabledInk,
                    ),
                    cursorBrush = SolidColor(InkNavy900),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KostkusSpace.xs),
                )
            }
            if (trailing != null) {
                trailing()
            }
        }
        Spacer(Modifier.height(KostkusSpace.xs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(KostkusSpace.focusStroke),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KostkusSpace.hairline)
                    .align(Alignment.BottomCenter)
                    .background(if (hasError) StatusDangerFg else FieldRuleIdle),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = focusScale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .background(if (hasError) StatusDangerFg else InkNavy900),
            )
        }
        if (hasError) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = errorText.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = StatusDangerFg,
            )
        }
    }
}

private object RupiahVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val prefix = "Rp "
        val sb = StringBuilder(prefix)
        val digitToFormatted = IntArray(raw.length + 1)
        digitToFormatted[0] = prefix.length

        for (i in raw.indices) {
            val remaining = raw.length - i
            if (i > 0 && remaining % 3 == 0) {
                sb.append('.')
            }
            sb.append(raw[i])
            digitToFormatted[i + 1] = sb.length
        }

        val formatted = sb.toString()
        val formattedToDigit = IntArray(formatted.length + 1)
        var dIdx = 0
        for (fIdx in 0..formatted.length) {
            while (dIdx < raw.length && digitToFormatted[dIdx + 1] <= fIdx) {
                dIdx++
            }
            formattedToDigit[fIdx] = dIdx
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                digitToFormatted[offset.coerceIn(0, raw.length)]

            override fun transformedToOriginal(offset: Int): Int =
                formattedToDigit[offset.coerceIn(0, formatted.length)]
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

@Composable
fun KostkusRupiahField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "Rp 0",
    enabled: Boolean = true,
    errorText: String? = null,
) {
    KostkusCleanField(
        value = value,
        onValueChange = { raw -> onValueChange(raw.filter(Char::isDigit).take(12)) },
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        errorText = errorText,
        visualTransformation = RupiahVisualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

@Composable
fun KostkusConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "Hapus",
    isDanger: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfacePure,
        shape = KostkusRadii.card,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = InkNavy900)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    color = if (isDanger) StatusDangerFg else InkNavy900,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = MutedInk)
            }
        },
    )
}

@Composable
fun OfflineConnectivityBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val cm = remember(context) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }
    var isOffline by remember {
        mutableStateOf(
            cm?.let { manager ->
                val caps = manager.getNetworkCapabilities(manager.activeNetwork)
                caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true
            } ?: false
        )
    }

    DisposableEffect(cm) {
        if (cm == null) return@DisposableEffect onDispose {}
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isOffline = false
            }

            override fun onLost(network: Network) {
                val caps = cm.getNetworkCapabilities(cm.activeNetwork)
                isOffline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                isOffline = !networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            }
        }
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { cm.registerNetworkCallback(req, callback) }
        onDispose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }

    AnimatedVisibility(visible = isOffline, modifier = modifier) {
        Surface(
            color = StatusWarningBg,
            contentColor = StatusWarningFg,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = KostkusSpace.screenHorizontal, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Tidak ada koneksi internet. Menampilkan data tersimpan.",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
fun CardHeaderWithBadge(
    title: String,
    subtitle: String? = null,
    status: String,
    isOverdue: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KostkusSpace.md),
    ) {
        if (leading != null) {
            leading()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkNavy900,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(KostkusSpace.xxs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        StatusBadge(status = status, isOverdue = isOverdue)
    }
}

@Composable
fun AvatarBadge(
    text: String,
    isNavySolid: Boolean = false,
) {
    val clean = text.trim()
    val display = if (clean.contains("-")) {
        clean.take(5)
    } else {
        clean.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (isNavySolid) InkNavy900 else SurfaceMuted)
            .border(
                width = KostkusSpace.hairline,
                color = if (isNavySolid) InkNavy900 else HairlineSubtle,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = display,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isNavySolid) SurfacePure else InkNavy900,
            maxLines = 1,
        )
    }
}

@Composable
fun StatusBadge(status: String, isOverdue: Boolean = false) {
    val normalized = if (isOverdue) "terlambat" else status.lowercase()

    val (bg, fg) = when (normalized) {
        "lunas", "tersedia", "selesai", "disetujui", "diterima", "sudah_diambil", "baik", "aktif" ->
            StatusSuccessBg to StatusSuccessFg
        "menunggu_verifikasi", "menunggu", "dijadwalkan", "dikerjakan", "diajukan", "menunggu_diambil", "perlu_servis", "terisi" ->
            StatusWarningBg to StatusWarningFg
        "ditolak", "terlambat", "rusak", "perbaikan", "dibatalkan" ->
            StatusDangerBg to StatusDangerFg
        else ->
            StatusNeutralBg to StatusNeutralFg
    }

    Surface(
        color = bg,
        contentColor = fg,
        shape = KostkusRadii.pill,
    ) {
        Text(
            text = Formatters.readableStatus(normalized),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = KostkusSpace.xs),
        )
    }
}

@Composable
fun StatMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentDanger: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    WhiteSurfaceCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accentDanger) StatusDangerFg else SlateNavy700,
                modifier = Modifier.size(KostkusSpace.iconMd),
            )
            if (onClick != null) {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = SubtleInk,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.height(KostkusSpace.xs))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (accentDanger) StatusDangerFg else InkNavy900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val bg by animateColorAsState(
        targetValue = if (selected) InkNavy900 else SurfacePure,
        animationSpec = KostkusMotion.colorSpec(reduceMotion),
        label = "pillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) SurfacePure else MutedInk,
        animationSpec = KostkusMotion.colorSpec(reduceMotion),
        label = "pillFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) KostkusMotion.PressedScalePrimary else 1f,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "pillScale",
    )

    Surface(
        shape = KostkusRadii.pill,
        color = bg,
        border = BorderStroke(
            width = if (isFocused) KostkusSpace.focusRing else KostkusSpace.hairline,
            color = when {
                isFocused -> SlateNavy700
                selected -> InkNavy900
                else -> HairlineSubtle
            },
        ),
        modifier = modifier
            .heightIn(min = 40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.RadioButton
                this.selected = selected
                contentDescription = label
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = KostkusSpace.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun FilterPillRow(
    options: List<Pair<String?, String>>,
    selectedKey: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = KostkusSpace.screenHorizontal, vertical = KostkusSpace.sm),
        horizontalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
    ) {
        options.forEach { (key, label) ->
            SelectablePill(
                label = label,
                selected = selectedKey == key,
                onClick = { onSelect(key) },
            )
        }
    }
}

@Composable
fun SegmentedPillSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val clampedTarget = selectedIndex.coerceIn(0, options.lastIndex)
    val animatedIndexState = animateFloatAsState(
        targetValue = clampedTarget.toFloat(),
        animationSpec = KostkusMotion.navIndicatorSpring(reduceMotion),
        label = "segmentedSlidingIndicator",
    )

    var innerWidthPx by remember { mutableFloatStateOf(0f) }
    val slotWidthPx = if (options.isNotEmpty()) innerWidthPx / options.size.toFloat() else 0f
    val slotWidthDp = with(density) { slotWidthPx.toDp() }

    Surface(
        color = SurfaceMuted,
        shape = KostkusRadii.pill,
        border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = KostkusSpace.screenHorizontal, vertical = KostkusSpace.sm),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KostkusSpace.xs)
                .onSizeChanged { innerWidthPx = it.width.toFloat() },
        ) {
            if (slotWidthPx > 0f) {
                Box(
                    modifier = Modifier
                        .width(slotWidthDp)
                        .height(42.dp)
                        .graphicsLayer {
                            translationX = animatedIndexState.value * slotWidthPx
                        }
                        .clip(KostkusRadii.pill)
                        .background(InkNavy900),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                options.forEachIndexed { idx, label ->
                    val active = clampedTarget == idx
                    val interactionSource = remember { MutableInteractionSource() }
                    val isFocused by interactionSource.collectIsFocusedAsState()

                    val labelColor by animateColorAsState(
                        targetValue = if (active) SurfacePure else MutedInk,
                        animationSpec = KostkusMotion.colorSpec(reduceMotion),
                        label = "segmentTabColor",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(KostkusRadii.pill)
                            .then(
                                if (isFocused) {
                                    Modifier.border(KostkusSpace.focusRing, SlateNavy700, KostkusRadii.pill)
                                } else {
                                    Modifier
                                }
                            )
                            .semantics {
                                role = Role.Tab
                                selected = active
                                contentDescription = label
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = {
                                    if (idx != selectedIndex) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelect(idx)
                                    }
                                },
                            )
                            .padding(horizontal = KostkusSpace.sm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KostkusBottomSheet(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfacePure,
        shape = KostkusRadii.sheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = KostkusSpace.screenHorizontal,
                    end = KostkusSpace.screenHorizontal,
                    bottom = KostkusSpace.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.sectionGap),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkNavy900,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(KostkusSpace.xxs))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(KostkusSpace.touchMin),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Tutup", tint = MutedInk)
                }
            }
            HorizontalDivider(color = HairlineDivider)
            content()
        }
    }
}

@Composable
fun PrimaryNavyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    // Delegates primary actions to the validated Orbix Shuttle Pill CTA
    val _unusedIcon = leadingIcon
    ShuttlePillButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
    )
}

@Composable
fun SecondaryOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDanger: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val tint = when {
        !enabled -> DisabledInk
        isDanger -> StatusDangerFg
        else -> InkNavy900
    }
    val border = when {
        !enabled -> HairlineSubtle
        isDanger -> StatusDangerFg
        else -> FieldRuleIdle
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = KostkusRadii.pill,
        border = BorderStroke(KostkusSpace.hairline, border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfacePure,
            contentColor = tint,
            disabledContentColor = DisabledInk,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = KostkusSpace.touchMin),
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(KostkusSpace.iconMd))
            Spacer(Modifier.width(KostkusSpace.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AnimatedMessageBanner(
    message: String?,
    onDismiss: (() -> Unit)? = null,
) {
    val reduceMotion = rememberReduceMotion()
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = KostkusMotion.bannerEnter(reduceMotion),
        exit = KostkusMotion.bannerExit(reduceMotion),
    ) {
        ErrorBanner(
            message = message.orEmpty(),
            onDismiss = onDismiss,
        )
    }
}

@Composable
fun ErrorBanner(message: String, onDismiss: (() -> Unit)? = null) {
    Surface(
        color = StatusDangerBg,
        contentColor = StatusDangerFg,
        shape = KostkusRadii.cell,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(KostkusSpace.iconMd),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            if (onDismiss != null) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(KostkusSpace.touchMin)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Tutup", modifier = Modifier.size(KostkusSpace.iconMd))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KostkusPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onRefresh()
        },
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                containerColor = SurfacePure,
                color = InkNavy900,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
        modifier = modifier.fillMaxSize(),
        content = content,
    )
}

@Composable
fun SwipeToWhatsAppBox(
    onTriggerWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Chat WA",
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()

    val maxRevealPx = with(density) { KostkusSpace.swipeRevealMax.toPx() }
    val offsetX = remember { Animatable(0f) }
    var armed by remember { mutableStateOf(false) }
    val isRevealed by remember { derivedStateOf { offsetX.value > 2f } }

    val dragState = rememberDraggableState { delta ->
        val next = (offsetX.value + delta).coerceIn(0f, maxRevealPx)
        val fraction = next / maxRevealPx
        if (fraction >= KostkusMotion.SwipeTriggerFraction && !armed) {
            armed = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else if (fraction < KostkusMotion.SwipeTriggerFraction && armed) {
            armed = false
        }
        scope.launch { offsetX.snapTo(next) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(label = actionLabel) {
                        onTriggerWhatsApp()
                        true
                    }
                )
            }
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    val fire = (offsetX.value / maxRevealPx) >= KostkusMotion.SwipeTriggerFraction
                    armed = false
                    if (reduceMotion) {
                        offsetX.snapTo(0f)
                    } else {
                        offsetX.animateTo(0f, KostkusMotion.floatSpring(false))
                    }
                    if (fire) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTriggerWhatsApp()
                    }
                },
            ),
    ) {
        // Revealed Navy action capsule behind the left side of the card
        if (isRevealed) {
            Surface(
                shape = KostkusRadii.card,
                color = InkNavy900,
                contentColor = SurfacePure,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = KostkusSpace.xxs),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = offsetX.value
                },
        ) {
            content()
        }
    }
}

@Composable
fun StatusTimelineStepper(
    steps: List<String>,
    activeIndex: Int,
    modifier: Modifier = Modifier,
    isErrorState: Boolean = false,
) {
    if (steps.isEmpty()) return
    val clampedIndex = activeIndex.coerceIn(0, steps.lastIndex)
    val currentLabel = steps[clampedIndex]

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Tahap saat ini: $currentLabel"
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KostkusSpace.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            steps.forEachIndexed { idx, _ ->
                val reached = idx <= clampedIndex
                val isCurrent = idx == clampedIndex
                val nodeFill = when {
                    isErrorState && isCurrent -> StatusDangerFg
                    reached -> InkNavy900
                    else -> SurfacePure
                }
                val nodeBorder = when {
                    isErrorState && isCurrent -> StatusDangerFg
                    reached -> InkNavy900
                    else -> FieldRuleIdle
                }

                Box(
                    modifier = Modifier
                        .size(KostkusSpace.stepNodeSize)
                        .clip(CircleShape)
                        .background(nodeFill)
                        .border(KostkusSpace.hairline, nodeBorder, CircleShape),
                )

                if (idx < steps.lastIndex) {
                    val segmentReached = idx < clampedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(KostkusSpace.stepTrackHeight)
                            .background(if (segmentReached) InkNavy900 else HairlineSubtle),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            steps.forEachIndexed { idx, label ->
                val isCurrent = idx == clampedIndex
                val align = when (idx) {
                    0 -> TextAlign.Start
                    steps.lastIndex -> TextAlign.End
                    else -> TextAlign.Center
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    color = when {
                        isErrorState && isCurrent -> StatusDangerFg
                        isCurrent -> InkNavy900
                        else -> MutedInk
                    },
                    textAlign = align,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun KostkusSkeletonList(
    modifier: Modifier = Modifier,
    cardCount: Int = 3,
    showHeroStage: Boolean = false,
) {
    val reduceMotion = rememberReduceMotion()
    val pulseAlphaState = if (reduceMotion) {
        null
    } else {
        val infinite = rememberInfiniteTransition(label = "skeletonPulse")
        infinite.animateFloat(
            initialValue = KostkusMotion.SkeletonAlphaMin,
            targetValue = KostkusMotion.SkeletonAlphaMax,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = KostkusMotion.SkeletonPulseMs,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "skeletonAlpha",
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = KostkusSpace.screenHorizontal,
                vertical = KostkusSpace.sm,
            )
            .graphicsLayer { alpha = pulseAlphaState?.value ?: KostkusMotion.SkeletonAlphaStatic }
            .clearAndSetSemantics {
                contentDescription = "Memuat data"
            },
        verticalArrangement = Arrangement.spacedBy(KostkusSpace.sectionGap),
    ) {
        if (showHeroStage) {
            Surface(
                shape = KostkusRadii.stage,
                color = InkNavy900,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
            ) {
                Column(
                    modifier = Modifier.padding(KostkusSpace.screenHorizontal),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .width(132.dp)
                            .height(12.dp)
                            .clip(KostkusRadii.pill)
                            .background(InkNavy800),
                    )
                    Box(
                        modifier = Modifier
                            .width(196.dp)
                            .height(30.dp)
                            .clip(KostkusRadii.cell)
                            .background(InkNavy800),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(KostkusRadii.pill)
                            .background(InkNavy800),
                    )
                }
            }
        }

        repeat(cardCount) {
            Surface(
                shape = KostkusRadii.card,
                color = SurfacePure,
                border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(KostkusSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(148.dp)
                                .height(14.dp)
                                .clip(KostkusRadii.pill)
                                .background(SurfaceMuted),
                        )
                        Box(
                            modifier = Modifier
                                .width(68.dp)
                                .height(22.dp)
                                .clip(KostkusRadii.pill)
                                .background(SurfaceMuted),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(12.dp)
                            .clip(KostkusRadii.pill)
                            .background(SurfaceMuted),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(KostkusRadii.pill)
                            .background(SurfaceMuted),
                    )
                }
            }
        }
    }
}

@Composable
fun DigitalReceiptSheet(
    receipt: ReceiptDto,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }

    KostkusBottomSheet(
        title = "Kwitansi Digital Resmi",
        subtitle = receipt.kostName,
        onDismiss = onDismiss,
    ) {
        NavyHeroCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = receipt.invoiceNumber ?: "KWITANSI RESMI",
                    style = MaterialTheme.typography.labelMedium,
                    color = WhiteOnNavyMuted,
                )
                StatusBadge(status = "lunas")
            }
            Text(
                text = Formatters.rupiah(receipt.total),
                style = MaterialTheme.typography.displayMedium,
                color = SurfacePure,
            )
            Text(
                text = "Periode ${receipt.period}",
                style = MaterialTheme.typography.labelMedium,
                color = WhiteOnNavyMuted,
            )
        }

        Surface(
            color = SurfaceMuted,
            shape = KostkusRadii.cell,
            border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(KostkusSpace.lg),
                verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
            ) {
                ReceiptDetailRow("Penghuni", receipt.residentName ?: "-")
                ReceiptDetailRow("Kamar", "Kamar ${receipt.roomNumber ?: "-"}")
                ReceiptDetailRow("Sewa Pokok", Formatters.rupiah(receipt.amount))
                if (receipt.lateFee > 0) {
                    ReceiptDetailRow("Denda Keterlambatan", Formatters.rupiah(receipt.lateFee))
                }
                ReceiptDetailRow("Metode Pembayaran", Formatters.readableStatus(receipt.paymentMethod ?: "-"))
                ReceiptDetailRow("Diverifikasi Oleh", receipt.verifiedBy ?: "Pengelola")
            }
        }

        ShuttlePillButton(
            text = "Bagikan Kwitansi (Gambar PNG)",
            loading = sharing,
            onClick = {
                sharing = true
                scope.launch {
                    runCatching {
                        ReceiptImageExporter.shareReceiptImage(context, receipt)
                    }
                    sharing = false
                }
            },
        )

        SecondaryOutlineButton(
            text = "Tutup Kwitansi",
            leadingIcon = Icons.Outlined.Share,
            onClick = onDismiss,
        )
    }
}

@Composable
private fun ReceiptDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = InkNavy900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    KostkusSkeletonList(
        modifier = modifier,
        cardCount = 2,
        showHeroStage = false,
    )
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(KostkusSpace.xxl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SurfacePure)
                    .border(KostkusSpace.hairline, HairlineSubtle, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Inbox,
                    contentDescription = null,
                    tint = SlateNavy700,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(KostkusSpace.xs))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkNavy900,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ConnectionErrorStateView(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    statusBadge: String? = null,
    title: String? = null,
) {
    val reduceMotion = rememberReduceMotion()
    val resolvedBadge = statusBadge ?: when {
        errorMessage.contains("404") -> "404"
        errorMessage.contains("429") -> "429"
        errorMessage.contains("504") -> "504"
        errorMessage.contains("503") -> "503"
        errorMessage.contains("502") -> "502"
        errorMessage.contains("500") -> "500"
        errorMessage.contains("403") -> "403"
        errorMessage.contains("401") -> "401"
        errorMessage.contains("terlalu lama", ignoreCase = true) ||
            errorMessage.contains("timeout", ignoreCase = true) -> "TIMEOUT"
        errorMessage.contains("terhubung", ignoreCase = true) ||
            errorMessage.contains("internet", ignoreCase = true) -> "OFFLINE"
        else -> "ERROR"
    }
    val resolvedTitle = title ?: when (resolvedBadge) {
        "404" -> "Data atau Halaman Tidak Ditemukan"
        "429" -> "Terlalu Banyak Permintaan"
        "502", "503", "504" -> "Server Sedang Tidak Merespons"
        "500" -> "Gangguan Internal Server"
        "403" -> "Akses Ditolak"
        "401" -> "Sesi Login Berakhir"
        "TIMEOUT" -> "Waktu Koneksi Habis"
        "OFFLINE" -> "Koneksi ke Backend Terputus"
        else -> "Gagal Memuat Data"
    }

    val isWarningTone = resolvedBadge in setOf("429", "TIMEOUT")
    val accentBg = if (isWarningTone) StatusWarningBg else StatusDangerBg
    val accentFg = if (isWarningTone) StatusWarningFg else StatusDangerFg
    val iconVector = when (resolvedBadge) {
        "404" -> Icons.Outlined.SearchOff
        "429" -> Icons.Outlined.Speed
        "TIMEOUT" -> Icons.Outlined.HourglassEmpty
        "OFFLINE" -> Icons.Outlined.CloudOff
        "401", "403" -> Icons.Outlined.LockClock
        "500", "502", "503", "504" -> Icons.Outlined.Dns
        else -> Icons.Outlined.ErrorOutline
    }

    val infiniteTransition = rememberInfiniteTransition(label = "errorStateMotion")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (reduceMotion) 1f else if (resolvedBadge == "OFFLINE") 1.24f else 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (resolvedBadge == "429") 900 else 1450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reduceMotion || resolvedBadge in setOf("401", "403")) 0f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatOffset",
    )
    val tiltDeg by infiniteTransition.animateFloat(
        initialValue = when {
            reduceMotion -> 0f
            resolvedBadge in setOf("401", "403") -> -7f
            resolvedBadge == "404" -> -6f
            resolvedBadge == "TIMEOUT" -> -10f
            else -> 0f
        },
        targetValue = when {
            reduceMotion -> 0f
            resolvedBadge in setOf("401", "403") -> 7f
            resolvedBadge == "404" -> 6f
            resolvedBadge == "TIMEOUT" -> 10f
            else -> 0f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(if (resolvedBadge in setOf("401", "403")) 750 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tiltDeg",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(KostkusSpace.xxl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
        ) {
            Box(
                modifier = Modifier.size(84.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(CircleShape)
                        .background(accentBg),
                )
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            translationY = floatOffsetDp * density
                            rotationZ = tiltDeg
                        }
                        .clip(CircleShape)
                        .background(SurfacePure)
                        .border(KostkusSpace.hairline, accentFg.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = accentFg,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Surface(
                color = accentBg,
                shape = KostkusRadii.pill,
            ) {
                Text(
                    text = "STATUS $resolvedBadge",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentFg,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            Text(
                text = resolvedTitle,
                style = MaterialTheme.typography.titleMedium,
                color = InkNavy900,
                textAlign = TextAlign.Center,
            )
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(KostkusSpace.xs))
            PrimaryNavyButton(
                text = "Coba Lagi",
                leadingIcon = Icons.Outlined.Refresh,
                onClick = onRetry,
                modifier = Modifier.width(180.dp),
            )
        }
    }
}

@Composable
fun ImagePreviewDialog(
    title: String,
    imageUrl: String,
    onDismiss: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    var targetScale by remember { mutableFloatStateOf(KostkusMotion.ZoomMin) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isImgLoading by remember(imageUrl) { mutableStateOf(true) }
    var hasImgError by remember(imageUrl) { mutableStateOf(false) }
    var reloadKey by remember(imageUrl) { mutableIntStateOf(0) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = KostkusMotion.floatSpring(reduceMotion),
        label = "zoomScale",
    )

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        val nextScale = (targetScale * zoomChange).coerceIn(KostkusMotion.ZoomMin, KostkusMotion.ZoomMax)
        targetScale = nextScale
        if (nextScale <= KostkusMotion.ZoomMin + 0.02f) {
            panOffset = Offset.Zero
        } else {
            val maxBound = 420f * (nextScale - 1f)
            panOffset = Offset(
                x = (panOffset.x + offsetChange.x).coerceIn(-maxBound, maxBound),
                y = (panOffset.y + offsetChange.y).coerceIn(-maxBound, maxBound),
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = KostkusRadii.card,
            colors = CardDefaults.cardColors(containerColor = SurfacePure),
            border = BorderStroke(KostkusSpace.hairline, HairlineSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(KostkusSpace.lg),
                verticalArrangement = Arrangement.spacedBy(KostkusSpace.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkNavy900,
                        modifier = Modifier.weight(1f),
                    )
                    if (targetScale > 1.05f) {
                        TextButton(
                            onClick = {
                                targetScale = KostkusMotion.ZoomMin
                                panOffset = Offset.Zero
                            },
                            modifier = Modifier.heightIn(min = KostkusSpace.touchMin),
                        ) {
                            Text("100%", color = SlateNavy700)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(KostkusSpace.touchMin)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Tutup", tint = MutedInk)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 460.dp)
                        .clip(KostkusRadii.cell)
                        .background(SurfaceMuted)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (targetScale > 1.2f) {
                                        targetScale = KostkusMotion.ZoomMin
                                        panOffset = Offset.Zero
                                    } else {
                                        targetScale = KostkusMotion.ZoomDoubleTap
                                    }
                                }
                            )
                        }
                        .transformable(state = transformState),
                    contentAlignment = Alignment.Center,
                ) {
                    val separator = if (imageUrl.contains("?")) "&" else "?"
                    val modelUrl = if (reloadKey == 0) imageUrl else "$imageUrl${separator}_r=$reloadKey"
                    AsyncImage(
                        model = modelUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        onLoading = {
                            isImgLoading = true
                            hasImgError = false
                        },
                        onSuccess = {
                            isImgLoading = false
                            hasImgError = false
                        },
                        onError = {
                            isImgLoading = false
                            hasImgError = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = animatedScale
                                scaleY = animatedScale
                                translationX = panOffset.x
                                translationY = panOffset.y
                            },
                    )
                    if (isImgLoading) {
                        CircularProgressIndicator(
                            color = InkNavy900,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(32.dp),
                        )
                    } else if (hasImgError) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(KostkusSpace.sm),
                            modifier = Modifier.padding(KostkusSpace.lg),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BrokenImage,
                                contentDescription = null,
                                tint = StatusDangerFg,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = "Foto gagal dimuat atau tautan 15 menit sudah kedaluwarsa.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk,
                                textAlign = TextAlign.Center,
                            )
                            TextButton(
                                onClick = {
                                    isImgLoading = true
                                    hasImgError = false
                                    reloadKey += 1
                                },
                            ) {
                                Text("Muat Ulang Foto", color = InkNavy900, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Text(
                    text = "Cubit 2 jari atau ketuk 2x untuk memperbesar dokumen.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedInk,
                )
            }
        }
    }
}
