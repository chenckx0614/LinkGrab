package com.linkgrab.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.linkgrab.app.ui.designsystem.LinkGrabUi
import com.linkgrab.app.ui.designsystem.SettingsCard
import com.linkgrab.app.ui.designsystem.PreferenceRow
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.LocalGlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.backdrops.LayerBackdrop
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.haooz.softglass.shape.ContinuousCapsule
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.ui.glass.GlassBlurBand
import com.linkgrab.app.ui.glass.glassRecordingActive
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import com.haooz.nexioui.interaction.InteractiveHighlight
import com.haooz.nexioui.internal.computeDragTransform
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* =========================================================
 * LinkGrab Design System
 *
 * Visual principles:
 * - System Blue as the single accent color
 * - 实色分组卡片，卡片上不画玻璃；玻璃只属于悬浮层
 *   （底栏、顶栏圆钮、下拉菜单、吸顶栏），材质由四档统一决定，
 *   入口在 ui/glass 的 softGlass()
 * - Continuous, generous corner radii (squircle-like)
 * - Refined typography with tight tracking and clear hierarchy
 * - Physics-based spring animations for all interactions
 * ========================================================= */

// MARK: - Color Tokens

val IOSBlue = Color(0xFF007AFF)
val IOSBlueDark = Color(0xFF0A84FF)
val IOSGreen = Color(0xFF34C759)
val IOSRed = Color(0xFFFF3B30)
val IOSRedDark = Color(0xFFFF453A)
val IOSOrange = Color(0xFFFF9500)
val IOSPurple = Color(0xFFAF52DE)
val IOSTeal = Color(0xFF5AC8FA)

// Backgrounds
val IOSBackgroundLight = Color(0xFFF2F2F7)
val IOSBackgroundDark = Color(0xFF000000)

// Grouped backgrounds (for cards / lists)
val IOSGroupedBackgroundLight = Color(0xFFFFFFFF)
val IOSGroupedBackgroundDark = Color(0xFF1C1C1E)

// Secondary / tertiary backgrounds
val IOSSecondaryBackgroundLight = Color(0xFFF2F2F7)
val IOSSecondaryBackgroundDark = Color(0xFF2C2C2E)
val IOSTertiaryBackgroundLight = Color(0xFFE5E5EA)
val IOSTertiaryBackgroundDark = Color(0xFF3A3A3C)

// Labels
val IOSLabelLight = Color(0xFF000000)
val IOSLabelDark = Color(0xFFFFFFFF)
val IOSSecondaryLabelLight = Color(0xFF8E8E93)
val IOSSecondaryLabelDark = Color(0xFF98989F)
val IOSTertiaryLabelLight = Color(0xFFC7C7CC)
val IOSTertiaryLabelDark = Color(0xFF48484A)

// Separators
val IOSSeparatorLight = Color(0xFFC6C6C8)
val IOSSeparatorDark = Color(0xFF38383A)

// Glass effect colors
val IOSGlassLight = Color.White.copy(alpha = 0.72f)
val IOSGlassDark = Color(0xFF1C1C1E).copy(alpha = 0.78f)
val IOSGlassStrokeLight = Color.White.copy(alpha = 0.55f)
val IOSGlassStrokeDark = Color.White.copy(alpha = 0.10f)

// MARK: - Theme Helpers

@Composable
fun iosBlue(): Color = MaterialTheme.colorScheme.primary

@Composable
fun iosBackground(): Color = MaterialTheme.colorScheme.background

@Composable
fun iosGroupedBackground(): Color = MaterialTheme.colorScheme.surface

@Composable
fun iosSecondaryBackground(): Color = MaterialTheme.colorScheme.surfaceVariant

@Composable
fun iosTertiaryBackground(): Color = MaterialTheme.colorScheme.surfaceVariant

@Composable
fun iosLabel(): Color = MaterialTheme.colorScheme.onSurface

@Composable
fun iosSecondaryLabel(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun iosTertiaryLabel(): Color = when {
    isInDarkTheme() -> IOSTertiaryLabelDark
    else -> IOSTertiaryLabelLight
}

@Composable
fun iosSeparator(): Color = when {
    isInDarkTheme() -> IOSSeparatorDark
    else -> IOSSeparatorLight
}

@Composable
fun iosGlass(): Color = MaterialTheme.colorScheme.surface

@Composable
// 恒为透明：调用点上的 border() 什么都不画，边光由玻璃 shader 自己出。
fun iosGlassStroke(): Color = Color.Transparent

@Composable
fun iosError(): Color = MaterialTheme.colorScheme.error

// MARK: - Shape Tokens

/** 圆角令牌：全部是 G2 连续曲率（squircle），与玻璃 shader 的圆角同一套几何。 */
val IOSCornerLarge: Shape = ContinuousRoundedRectangle(20.dp)
val IOSCornerMedium: Shape = ContinuousRoundedRectangle(20.dp)
val IOSCornerSmall: Shape = ContinuousRoundedRectangle(16.dp)
val IOSCornerXSmall: Shape = ContinuousRoundedRectangle(12.dp)

// MARK: - Icon Tokens

/**
 * 图标尺寸档位。之前各页面随手写 14/18/20/22/24/26dp，同一语义的图标在不同
 * 页面大小不一（列表箭头 20、菜单项 22、小按钮 18…），视觉权重对不齐。
 * 现在全部收敛到下面这些档位，语义相同的图标尺寸必须一致。
 */
object IOS26IconSize {
    /** 行内小图标：圆形小按钮内（34dp 圆底） */
    val Inline = 18.dp

    /** 列表 disclosure 箭头 */
    val Disclosure = 20.dp

    /** 下拉菜单项图标 */
    val MenuItem = 22.dp

    /** 底栏 / 顶栏导航图标 */
    val Navigation = 24.dp

    /** 弹窗主图标（56dp 圆底内） */
    val Hero = 26.dp

    /** 大覆盖层图标（56dp 圆底内，如视频播放） */
    val Display = 30.dp
}

/**
 * 列表 disclosure 箭头统一色调。之前历史记录页用蓝色、工具箱页用灰色，
 * 同一个"可进入下一级"的箭头两种颜色，视觉不统一。iOS 规范里它是次级信息色。
 */
@Composable
fun iosDisclosureColor(): Color = iosSecondaryLabel()

// MARK: - Canvas

@Composable
fun IOS26Canvas(content: @Composable () -> Unit) {
    val bg = iosBackground()
    Box(
        modifier = Modifier.background(bg),
        content = { content() },
    )
}

// MARK: - Glass Panel

@Composable
fun IOS26Panel(
    modifier: Modifier = Modifier,
    contentPadding: androidx.compose.ui.unit.Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    SettingsCard(modifier, contentPadding, content)
}

// MARK: - List Row

@Composable
fun IOS26ListRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    PreferenceRow(title, subtitle, modifier, onClick, leading, trailing)
}

// MARK: - Buttons

@Composable
/**
 * 主操作按钮：实色蓝。卡片上不放玻璃，所以它没有采样源，任何位置都能直接用。
 *
 * 按压形变：整体生长 + 沿拖动方向拉伸 + tanh 阻尼跟手 + 触摸点高光 + Confirm 触感。
 */
fun IOS26Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val animationScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope) }
    val interactionSource = remember { MutableInteractionSource() }
    val accent = iosBlue()
    Box(
        modifier = modifier
            .graphicsLayer {
                clip = false
                val drag = computeDragTransform(
                    width = size.width,
                    height = size.height,
                    fraction = 0f,
                    pressProgress = interactiveHighlight.pressProgress,
                    offset = interactiveHighlight.offset,
                    density = this,
                    shapeAspectRatio = 1f,
                )
                scaleX = drag.scaleX
                scaleY = drag.scaleY
                translationX = drag.translationX
                translationY = drag.translationY
            }
            .clip(ContinuousRoundedRectangle(16.dp))
            .background(if (enabled) accent else accent.copy(alpha = 0.38f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            }
            .then(interactiveHighlight.modifier)
            .then(if (enabled) interactiveHighlight.gestureModifier else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            letterSpacing = (-0.2).sp,
        )
    }
}

@Composable
fun IOS26OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val animationScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope) }
    val interactionSource = remember { MutableInteractionSource() }
    // 次要按钮要有可见的「框」：卡片是 surface（浅色纯白 / 深色 #242424），
    // 按钮再用 surface 就等于没有底，只剩文字。这里压一层 surfaceVariant
    // （浅色 #ECECEC / 深色 #333333），和课程表的 FlatTextButton 一个思路。
    val fill = MaterialTheme.colorScheme.surfaceVariant
    val shape = ContinuousRoundedRectangle(16.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                clip = false
                val drag = computeDragTransform(
                    width = size.width,
                    height = size.height,
                    fraction = 0f,
                    pressProgress = interactiveHighlight.pressProgress,
                    offset = interactiveHighlight.offset,
                    density = this,
                    shapeAspectRatio = 1f,
                )
                scaleX = drag.scaleX
                scaleY = drag.scaleY
                translationX = drag.translationX
                translationY = drag.translationY
            }
            .clip(shape)
            .background(fill)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            }
            .then(interactiveHighlight.modifier)
            .then(if (enabled) interactiveHighlight.gestureModifier else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = iosLabel(),
            letterSpacing = (-0.2).sp,
            maxLines = 1,
            softWrap = false,
        )
    }
}

// MARK: - Text Field (iOS 27 style)

@Composable
fun IOS27TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
) {
    val isDark = isInDarkTheme()
    val material = LocalGlassMaterialLevel.current
    val glassOn = material != GlassMaterialLevel.NONE
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val fieldShape = if (singleLine && label == null) ContinuousCapsule else ContinuousRoundedRectangle(16.dp)
    val accent = iosBlue()
    val containerFill = when {
        !glassOn -> iosTertiaryBackground()
        isDark -> Color.White.copy(alpha = if (focused) 0.11f else 0.08f)
        else -> Color(0xFFF3F5F9).copy(alpha = if (focused) 0.96f else 0.88f)
    }
    val rimBrush = remember(focused, isDark, glassOn, accent) {
        when {
            focused -> Brush.verticalGradient(
                listOf(
                    accent.copy(alpha = if (isDark) 0.56f else 0.44f),
                    accent.copy(alpha = if (isDark) 0.24f else 0.18f),
                ),
            )
            !glassOn -> null
            isDark -> Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.06f)),
            )
            else -> Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.07f), Color.Black.copy(alpha = 0.04f)),
            )
        }
    }
    TextField(
        value = value,
        onValueChange = onValueChange,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .clip(fieldShape)
            .then(
                if (rimBrush != null) {
                    Modifier.border(if (focused) 1.dp else 0.75.dp, rimBrush, fieldShape)
                } else {
                    Modifier
                },
            ),
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = iosSecondaryLabel()) } },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = containerFill,
            unfocusedContainerColor = containerFill,
            disabledContainerColor = containerFill.copy(alpha = 0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            focusedTextColor = iosLabel(),
            unfocusedTextColor = iosLabel(),
            focusedLabelColor = accent,
            unfocusedLabelColor = iosSecondaryLabel(),
            cursorColor = accent,
            focusedTrailingIconColor = iosSecondaryLabel(),
            unfocusedTrailingIconColor = iosSecondaryLabel(),
        ),
        shape = fieldShape,
    )
}

// MARK: - Progress Indicator

@Composable
fun IOS27CircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    strokeWidth: Dp = 2.5.dp,
) {
    CircularProgressIndicator(
        modifier = modifier.size(size),
        color = iosBlue(),
        strokeWidth = strokeWidth,
    )
}

// MARK: - Choice Chip

@Composable
fun IOS26Choice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isInDarkTheme()
    val material = LocalGlassMaterialLevel.current
    val glassOn = material != GlassMaterialLevel.NONE
    val shape = ContinuousCapsule
    val accent = iosBlue()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val highlight = remember(scope, isDark) {
        InteractiveHighlight(
            animationScope = scope,
            isDark = { isDark },
        )
    }
    val interaction = remember { MutableInteractionSource() }

    val topFill by animateColorAsState(
        targetValue = when {
            !glassOn && selected -> accent
            !glassOn -> iosTertiaryBackground()
            selected -> accent.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.84f else 0.90f)
            isDark -> Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.16f else 0.13f)
            else -> Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.82f else 0.78f)
        },
        animationSpec = tween(180),
        label = "ios26ChoiceTop",
    )
    val bottomFill by animateColorAsState(
        targetValue = when {
            !glassOn && selected -> accent
            !glassOn -> iosTertiaryBackground()
            selected -> accent.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.68f else 0.78f)
            isDark -> Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.06f else 0.07f)
            else -> Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.44f else 0.56f)
        },
        animationSpec = tween(180),
        label = "ios26ChoiceBottom",
    )
    val rimBrush = remember(selected, isDark, glassOn, material) {
        if (!glassOn) {
            null
        } else if (selected) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.52f else 0.36f),
                    Color.White.copy(alpha = 0.08f),
                ),
            )
        } else if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.28f else 0.20f),
                    Color.White.copy(alpha = 0.06f),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color.White.copy(alpha = if (material == GlassMaterialLevel.LIQUID) 0.36f else 0.52f),
                ),
            )
        }
    }
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else iosLabel(),
        animationSpec = tween(160),
        label = "ios26ChoiceText",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                if (glassOn) {
                    clip = false
                    val drag = computeDragTransform(
                        width = size.width,
                        height = size.height,
                        fraction = 0f,
                        pressProgress = highlight.pressProgress,
                        offset = highlight.offset,
                        density = this,
                        shapeAspectRatio = 1f,
                        pressScaleDp = 2f,
                    )
                    scaleX = drag.scaleX
                    scaleY = drag.scaleY
                    translationX = drag.translationX
                    translationY = drag.translationY
                }
            }
            .then(
                if (glassOn && !isDark) {
                    Modifier.shadow(
                        elevation = if (selected) 8.dp else 4.dp,
                        shape = shape,
                        ambientColor = if (selected) accent.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.08f),
                        spotColor = if (selected) accent.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.10f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topFill, bottomFill)))
            .then(
                if (rimBrush != null) {
                    Modifier.border(0.8.dp, rimBrush, shape)
                } else {
                    Modifier
                },
            )
            .heightIn(min = 35.dp)
            .semantics { this.selected = selected }
            .then(if (glassOn) highlight.gestureModifier else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (glassOn) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(highlight.modifier)
                    .clip(shape),
            )
        }
        Text(
            label,
            color = textColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 14.sp,
            letterSpacing = (-0.1).sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

// MARK: - Switch

/**
 * iOS 26 风格开关，移植自 Nexio 课程表所用的 miuix [Switch]（Apache-2.0）。
 * 特性动画：① 滑块弹簧位移（NoBouncy / stiffness 987，k 值高、到位干脆不回弹）；
 * ② 按压/拖拽/悬停时滑块放大到 1.127× 的「挤缩」手感；③ 轨道颜色随状态淡变；
 * ④ 支持横向拖拽，拖到阈值翻状态，并在两端触发 ToggleOn/Off 触觉；⑤ 点击翻状态也带
 * ToggleOn/Off 触觉。胶囊形用 Capsule 库的 ContinuousCapsule（G2 连续）。
 */
@Composable
fun IOS26Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val hapticFeedback = LocalHapticFeedback.current

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var rawDragOffset by remember { mutableFloatStateOf(0f) }
    var hasVibrated by remember { mutableStateOf(false) }
    var hasVibratedOnce by remember { mutableStateOf(false) }
    var currentDragInteraction by remember { mutableStateOf<DragInteraction.Start?>(null) }

    // miuix 的开关弹簧带一点点回弹（0.7 / 0.6）：滑块到位时有一下极轻的回弹。
    val thumbOffsetSpring = remember { spring<Dp>(dampingRatio = 0.7f, stiffness = 987f) }
    val thumbScaleSpring = remember { spring<Float>(dampingRatio = 0.6f, stiffness = 987f) }

    val trackWidth = 49.dp
    val trackHeight = 28.dp
    val thumbSize = 20.dp
    val thumbStart = 4.dp
    val thumbEnd = 25.dp
    val travel = 21f

    val thumbOffset by animateDpAsState(
        targetValue = (if (checked) thumbEnd else thumbStart) + dragOffset.dp,
        animationSpec = thumbOffsetSpring,
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (!enabled) 1f else if (isPressed || isDragged || isHovered) 1.127f else 1f,
        animationSpec = thumbScaleSpring,
    )
    val thumbColor by animateColorAsState(if (enabled) Color.White else Color.White.copy(alpha = 0.6f))
    val trackColor by animateColorAsState(
        if (checked) {
            if (enabled) iosBlue() else iosBlue().copy(alpha = 0.4f)
        } else {
            if (enabled) Color(0xFFECECEC) else Color(0xFFEBEBED)
        },
        animationSpec = spring(dampingRatio = 0.99f, stiffness = 438.6f),
    )

    val toggleableModifier = Modifier.toggleable(
        value = checked,
        onValueChange = { v ->
            onCheckedChange(v)
            hapticFeedback.performHapticFeedback(
                if (v) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
            )
        },
        enabled = enabled,
        role = Role.Switch,
        interactionSource = interactionSource,
    )

    Box(
        modifier = modifier
            .wrapContentSize(Alignment.Center)
            .size(trackWidth, trackHeight)
            .clip(ContinuousCapsule)
            .drawBehind { drawRect(trackColor) }
            .hoverable(interactionSource = interactionSource, enabled = enabled)
            .then(toggleableModifier),
    ) {
        Box(
            Modifier
                .size(thumbSize)
                .align(Alignment.CenterStart)
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .graphicsLayer { scaleX = thumbScale; scaleY = thumbScale }
                .drawBehind {
                    drawCircle(thumbColor)
                }
                .then(
                    if (enabled) {
                        Modifier.draggable(
                            orientation = Orientation.Horizontal,
                            state = rememberDraggableState { dragAmount ->
                                rawDragOffset += dragAmount / 2f
                                dragOffset = if (checked) {
                                    rawDragOffset.coerceIn(-travel, 0f)
                                } else {
                                    rawDragOffset.coerceIn(0f, travel)
                                }
                                val half = travel / 2f
                                if (dragOffset in (-half - 1f)..(-half) || dragOffset in half..(half + 1f)) {
                                    hasVibratedOnce = false
                                } else if (dragOffset in (-travel + 1f)..(-1f) || dragOffset in 1f..(travel - 1f)) {
                                    hasVibrated = false
                                } else if (!hasVibrated) {
                                    if ((checked && dragOffset == -travel) || (!checked && dragOffset == 0f)) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ToggleOff)
                                        hasVibrated = true
                                        hasVibratedOnce = true
                                    } else if ((checked && dragOffset == 0f) || (!checked && dragOffset == travel)) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                        hasVibrated = true
                                        hasVibratedOnce = true
                                    }
                                }
                            },
                            onDragStarted = { _ ->
                                currentDragInteraction = DragInteraction.Start().also { interactionSource.tryEmit(it) }
                                hasVibrated = true
                                hasVibratedOnce = false
                                rawDragOffset = 0f
                            },
                            onDragStopped = {
                                val half = travel / 2f
                                if (dragOffset.absoluteValue > half) onCheckedChange(!checked)
                                if (!hasVibratedOnce && dragOffset.absoluteValue >= 1f) {
                                    if ((checked && dragOffset <= -half) || (!checked && dragOffset <= half - 1f)) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ToggleOff)
                                    } else if ((checked && dragOffset >= -half + 1f) || (!checked && dragOffset >= half)) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ToggleOn)
                                    }
                                }
                                currentDragInteraction?.let { interactionSource.tryEmit(DragInteraction.Stop(it)) }
                                dragOffset = 0f
                                rawDragOffset = 0f
                            },
                        )
                    } else {
                        Modifier
                    },
                ),
        )
    }
}

/** 卡片内标题：17sp Medium（卡片内不放大标题）。 */
fun iosCardTitleSize(): androidx.compose.ui.unit.TextUnit = 17.sp

@Composable
fun iosCardTitleWeight(): FontWeight = FontWeight.Medium

// MARK: - Typography

@Composable
fun IOS26LargeTitle(title: String, subtitle: String? = null) {
    val titleWeight = FontWeight.Bold
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            fontSize = 34.sp,
            fontWeight = titleWeight,
            color = iosLabel(),
            letterSpacing = 0.0.sp,
        )
        subtitle?.let {
            Text(
                it,
                fontSize = 16.sp,
                color = iosSecondaryLabel(),
                letterSpacing = (-0.2).sp,
            )
        }
    }
}

@Composable
fun IOS26PageHeader(title: String, subtitle: String? = null, topPadding: androidx.compose.ui.unit.Dp = 16.dp) {
    // 柔光档照课程表：只有一行大标题、与卡片左边线对齐，标题下不带描述句。
    // 调用方都在 PageHorizontal 内边距的容器里（IOS26StickyPage / 结果页），
    // 这里再补 16dp 会让标题比卡片多缩进一格，所以对齐态不再加左边距。
    val courseTable = LocalCourseTableStyle.current
    Column(
        Modifier.padding(
            start = if (courseTable) 0.dp else 12.dp,
            top = topPadding,
            bottom = if (courseTable) 4.dp else 8.dp,
        ),
    ) {
        IOS26LargeTitle(title, if (courseTable) null else subtitle)
    }
}

@Composable
fun IOS26SectionHeader(title: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 8.dp, bottom = 8.dp)) {
        Text(
            title,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = iosLabel(),
            letterSpacing = (-0.3).sp,
        )
        subtitle?.let {
            Text(
                it,
                fontSize = 14.sp,
                color = iosSecondaryLabel(),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

// MARK: - Icon Capsule

@Composable
fun IOS26IconCapsule(
    symbol: String,
    tint: Color = iosBlue(),
    size: androidx.compose.ui.unit.Dp = 72.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(IOSCornerMedium)
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            symbol,
            fontSize = (size.value * 0.42f).sp,
            color = tint,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * 矢量版图标胶囊：emoji 在个别设备/系统版本上字形不一致（甚至被渲染成彩色的），
 * 换矢量图标后与设置页的彩色方图标是同一套语言。
 */
@Composable
fun IOS26IconCapsule(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = iosBlue(),
    size: androidx.compose.ui.unit.Dp = 72.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(com.haooz.softglass.shape.ContinuousRoundedRectangle(size * 0.30f))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

// MARK: - Divider

@Composable
fun IOS26Divider(modifier: Modifier = Modifier) {
    // 卡片内不画分隔线（行与行之间靠留白分隔）。保留签名：调用点不必逐个去删。
}

// MARK: - Sticky Blur Header (iOS 26 navigation bar)

/** Height of the pinned header bar (below the status bar). */
val IOS26HeaderHeight = 52.dp

/**
 * 玻璃层（含 blur）只到 bar 底边，下面这一段是**不含模糊**的纯色渐隐，
 * 负责把 bar 底边溶进页面。不能太长，否则整块遮罩会显得比 bar 低很多。
 */
private val IOS26HeaderFade = 16.dp

/** 顶栏圆形材质的显现进度；图标始终保留，玻璃遮罩在滚动过阈值后才出现。 */
val LocalTopBarMaterialAlpha = staticCompositionLocalOf { 1f }

fun pageHeaderHeight(): Dp = LinkGrabUi.TopBarHeight

@Composable
fun pageHeaderScrollThresholdPx(): Int =
    with(LocalDensity.current) { LinkGrabUi.MaterialThreshold.roundToPx() }

/**
 * 吸顶导航栏。
 *
 * 顶栏自身透明；内容滚过阈值后，出现一条「整块模糊 + 底边渐隐」的材质带，
 * 小标题与圆钮的玻璃底随同一个进度淡入。带子是 [GlassBlurBand]，材质跟全局档位。
 *
 * [backdrop] 应是页面内容通过 `Modifier.layerBackdrop(backdrop)` 录出来的采样层。
 */
@Composable
fun IOS26BlurHeader(
    title: String,
    backdrop: GlassBackdrop,
    scrolled: Boolean,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    /** 外部推进来的材质可见度（吸顶页要在 overlay 里共用同一条进度）。null 时自己按 [scrolled] 算。 */
    materialAlpha: Float? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val ownProgress by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = tween(LinkGrabUi.MaterialDuration),
        label = "ios26HeaderProgress",
    )
    val progress = materialAlpha ?: ownProgress
    val bg = iosBackground()
    val titleColor = iosLabel()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val blurHeight = topInset + 80.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(blurHeight),
    ) {
        if (scrolled || progress > 0f) {
            GlassBlurBand(backdrop, blurHeight, bg, alpha = { progress })
        }
        // 圆钮的玻璃底常驻由这个透明度控制：页面停在顶部时只剩图标，滚动后玻璃长出来。
        CompositionLocalProvider(LocalTopBarMaterialAlpha provides progress) {
            Box(
                Modifier.fillMaxWidth().padding(top = topInset).height(LinkGrabUi.TopBarHeight)
                    .padding(horizontal = LinkGrabUi.PageHorizontal),
            ) {
                Text(
                    title, color = titleColor, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 84.dp)
                        .graphicsLayer { alpha = progress },
                )
                if (onBack != null) {
                    IOS26BackButton(onClick = onBack, backdrop = backdrop, modifier = Modifier.align(Alignment.CenterStart))
                }
                Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically, content = actions)
            }
        }
    }
}

/**
 * 吸顶模糊只在页面滚动后才可能出现，未滚动时把整页内容录进 backdrop 图层
 * 是一次纯浪费的全屏离屏合成（会明显拖慢页面转场）。这里让图层的挂载跟随
 * 模糊的可见性；关闭时延后到模糊淡出结束，避免图层提前卸载导致模糊内容
 * 突然消失。
 *
 * 用法：`Modifier.then(if (active) Modifier.layerBackdrop(backdrop) else Modifier)`
 */
@Composable
fun rememberBackdropLayerActive(scrolled: Boolean): Boolean {
    var active by remember { mutableStateOf(scrolled) }
    LaunchedEffect(scrolled) {
        if (scrolled) {
            active = true
        } else {
            // 与 IOS26BlurHeader 的淡出时长（260ms）对齐并留出余量
            delay(320)
            active = false
        }
    }
    return active
}

/** 列表页自己的滚动状态：页面内「一滚动就收起」的浮层从这里拿。 */
val LocalPageListState = staticCompositionLocalOf<LazyListState?> { null }

/**
 * 本页的玻璃采样层。
 *
 * 列表项里的控件（比如设置行上的下拉）够不到 [IOS26StickyPage] 的 `overlay` 参数，
 * 又需要一块玻璃采样层，从这里拿。
 */
val LocalPageBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }

/**
 * 带吸顶栏的列表页。
 *
 * 内容（页面底色 + 列表）录进一个采样层，吸顶栏从它取样；吸顶栏和浮层都画在这一层之外，
 * 所以不会采样到自己。底色必须在录制层**内部**：列表顶部那段 contentPadding 在层里是
 * 全透明的，浮层里的玻璃正好盖在那一段上时，糊过去只能糊到空气。
 *
 * [overlay] 拿得到本页的采样层，浮层（下拉菜单、遮罩）里的玻璃靠它取到页面内容。
 * [recordBackdrop] 为 true 时即使没滚动也强制录制——浮层里的玻璃要采样页面内容才有模糊，
 * 页面停在顶部时图层默认不录，玻璃会退化成一块实色。
 */
@Composable
fun IOS26StickyPage(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    bottomSpacing: Dp = 100.dp,
    applyImePadding: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    /** 旧参数：列表间距现在统一是 LinkGrabUi.SectionGap，传了也不生效。 */
    spacedBy: Dp = 20.dp,
    overlay: @Composable BoxScope.(GlassBackdrop) -> Unit = {},
    recordBackdrop: Boolean = false,
    content: LazyListScope.() -> Unit,
) {
    val listState = rememberLazyListState()
    val scrollThreshold = pageHeaderScrollThresholdPx()
    val scrolled by remember(scrollThreshold) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset >= scrollThreshold
        }
    }
    // 材质可见度提到这一层：吸顶栏和 overlay 里的圆钮要共用同一条进度，
    // 否则页面顶部的按钮会一直顶着圆底，滚下去才「本该如此」。
    val headerAlpha by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = tween(LinkGrabUi.MaterialDuration),
        label = "ios26StickyAlpha",
    )
    val backdrop = rememberLayerBackdrop()
    // 无材质档没有东西可采样，录制层一律不挂
    val glassOn = glassRecordingActive()
    val layerActive = glassOn && rememberBackdropLayerActive(scrolled || recordBackdrop)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    CompositionLocalProvider(
        LocalPageListState provides listState,
        LocalPageBackdrop provides backdrop,
    ) {
        Box(modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (layerActive) Modifier.layerBackdrop(backdrop) else Modifier)
                    .background(iosBackground()),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (applyImePadding) Modifier.imePadding() else Modifier)
                        .padding(horizontal = LinkGrabUi.PageHorizontal),
                    verticalArrangement = Arrangement.spacedBy(LinkGrabUi.SectionGap),
                    contentPadding = PaddingValues(
                        top = topInset + LinkGrabUi.TopBarHeight + 10.dp,
                        bottom = bottomSpacing,
                    ),
                    content = content,
                )
            }
            IOS26BlurHeader(
                title = title,
                backdrop = backdrop,
                scrolled = scrolled,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = onBack,
                materialAlpha = headerAlpha,
                actions = actions,
            )
            // 浮层最后画：盖在吸顶栏之上。放在 provider 里，浮层中的圆钮才知道
            // 现在该不该露出玻璃底。
            CompositionLocalProvider(LocalTopBarMaterialAlpha provides headerAlpha) {
                overlay(backdrop)
            }
        }
    }
}

// MARK: - Back Button (iOS 26 circular glass style)

/**
 * 顶栏返回按钮：圆形玻璃（采样页面 [backdrop]），按压生长 + 沿拖动方向拉伸。
 * [backdrop] 为 null 时退回半透明实色圆钮。
 */
@Composable
fun IOS26BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
) {
    if (backdrop != null) {
        // 页面停在顶部时按钮不留底色/投影，只显示箭头；滚动后玻璃圆才长出来。
        // 这个可见度来自 IOS26BlurHeader 的滚动进度（LocalTopBarMaterialAlpha）。
        val materialAlpha = LocalTopBarMaterialAlpha.current
        com.haooz.nexioui.iconbutton.IconButton(
            onClick = onClick,
            backdrop = backdrop,
            icon = com.linkgrab.app.ui.glass.IosChevronLeft,
            contentDescription = "返回",
            modifier = modifier,
            containerAlpha = materialAlpha,
        )
        return
    }
    val light = !isInDarkTheme()
    val container = if (light) Color(0xFFFAFAFA).copy(alpha = 0.76f) else Color(0xFF242424).copy(alpha = 0.84f)
    val tint = if (light) Color.Black.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f)
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(container)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = com.linkgrab.app.ui.glass.IosChevronLeft,
            contentDescription = "返回",
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}
