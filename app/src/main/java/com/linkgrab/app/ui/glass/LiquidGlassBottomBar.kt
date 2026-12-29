package com.linkgrab.app.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.haooz.nexioui.interaction.DampedDragAnimation
import com.haooz.nexioui.interaction.InteractiveHighlight
import com.haooz.nexioui.internal.GlassDragStretchRatio
import com.haooz.nexioui.internal.GlassDragTranslationDamping
import com.haooz.nexioui.internal.computeDragTransform
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.shape.ContinuousCapsule
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.linkgrab.app.ui.theme.isInDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sign

/**
 * 液态玻璃底栏——就是 3.1.0 那版，原样搬回来的。
 *
 * 三层结构 + 统一手势层：
 * 1. **可见层**：玻璃胶囊容器（vibrancy + blur 8dp + lens），按压时整板轻微撑开；
 * 2. **捕获层**：页签以强调色渲染进独立 backdrop 层（alpha = 0，屏幕上看不见），
 *    按压时放大 1.2 倍，只透过玻璃滑块的折射显形——「选中项变实色」就是这么来的；
 * 3. **玻璃滑块**：采样「页面 + 捕获层」双 backdrop，带色散 lens（chromaticAberration）
 *    与按压高光/投影/内阴影，跟着拖动速度做 squash & stretch。
 *
 * 手势统一在最上面一层处理（标签本身不可点）：按下标签→胶囊飞过去并保持按压；
 * 按住拖动→1:1 跟手、面板视差；松手→吸附最近标签并立即回调。
 *
 * 采样源复用 SoftGlass 那套（[GlassBackdrop] 本来就是 Kyant backdrop 的 fork，
 * 接口同构），中间只隔一个 [GlassBackdropAsKyant] 转发，不需要录第二遍全屏层。
 */
internal val LocalLiquidGlassTabScale = staticCompositionLocalOf { { 1f } }

/** 底部导航 tab：纯视觉；手势由 [LiquidGlassBottomTabs] 统一层处理。 */
@Composable
fun RowScope.LiquidGlassBottomTab(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    val scale = LocalLiquidGlassTabScale.current
    val isLightTheme = !isInDarkTheme()
    val contentColor =
        if (isLightTheme) Color(0xFF1A1A1A).copy(alpha = 0.75f)
        else Color.White.copy(alpha = 0.75f)
    // 排版：图标走固定 24dp 方盒居中，文字固定行高，两者整体垂直居中。
    // 不加 clip：捕获层放大 1.2 倍时，裁剪会把放大后的边缘啃掉一块。
    Column(
        modifier
            .semantics { role = Role.Tab }
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            fontSize = 11.sp,
            // 固定行高：文字块高度确定，中点才和图标对齐
            lineHeight = 12.sp,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun LiquidGlassBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: GlassBackdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    containerHeight: Dp = 56.dp,
    highlightHeight: Dp = 48.dp,
    selectorHeight: Dp = 48.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val isLightTheme = !isInDarkTheme()
    // 选中项的实色：浅色下是黑字，深色下是白字。它只出现在捕获层里，
    // 靠滑块玻璃的折射显形，不会在别处露出来。
    val accentColor = if (isLightTheme) Color.Black else Color.White
    // 深色下只压一层薄黑：alpha 一高（原来 0.72）就把 blur 采样出来的背景盖死，
    // 底栏变成一块纯黑塑料板。0.34 能压住亮度，又能透出底下内容的模糊光斑。
    val containerColor =
        if (isLightTheme) Color(0xFFFAFAFA).copy(0.6f)
        else Color(0xFF0A0A0A).copy(0.34f)
    // 边缘细亮描边（原版 EdgeLight.Subtle 的等效物）
    val edgeStrokeColor =
        if (isLightTheme) Color.White.copy(alpha = 0.5f)
        else Color.White.copy(alpha = 0.14f)
    // 深色下不挂外投影：黑色阴影落在同样深的底色上，只会沿胶囊外圈糊出一层更黑的
    // 暗雾（「底栏外面一圈黑边」，滑到页面底部没有内容垫着时最明显）。浅色保留。
    val capsuleShadow: (() -> Shadow?)? = remember(isLightTheme) {
        if (isLightTheme) ({ Shadow.Default }) else null
    }

    val tabsBackdrop = rememberLayerBackdrop()
    val glassBackdrop = remember(backdrop) { GlassBackdropAsKyant(backdrop) }

    // 必须给容器显式高度：手势层用 fillMaxSize()，不显式限高会被它撑成
    // 父级全高，CenterStart 对齐下可见胶囊就跑到屏幕正中。
    BoxWithConstraints(
        modifier.height(containerHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        val density = LocalDensity.current
        val viewConfiguration = LocalViewConfiguration.current
        val padPx = with(density) { 4.dp.toPx() }
        val tabWidth = (constraints.maxWidth.toFloat() - padPx * 2f) / tabsCount
        val maxIndex = (tabsCount - 1).toFloat()

        // 拖动视差：面板沿拖动方向轻微偏移，松手弹性回正。
        // derivedStateOf 只在 draw/layout lambda 里读，不触发重组。
        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) {
                    4.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val ltrSign = if (isLtr) 1f else -1f
        val animationScope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current
        // 是否由拖拽驱动当前这一轮动画。普通字段而非 State：只在 draw 期读，
        // 用来把最贵的 chromaticAberration 限制在拖动时（点击切换不付这笔采样）。
        val dragDriven = remember { DragFlag() }
        // 不能用 selectedTabIndex lambda 做 remember key：每次重组都是新实例，
        // currentIndex 会被冲掉导致点 tab 无效
        var currentIndex by remember { mutableIntStateOf(selectedTabIndex()) }
        // 由本控件发起、等待宿主确认的目标页；-1 表示没有在途的选择。
        // 宿主是 HorizontalPager，翻页途中 currentPage 会依次经过中间的页，
        // 这些中间值回灌进来会把页面拽回中途，所以发起选择后只认目标本身。
        var pendingTarget by remember { mutableIntStateOf(-1) }
        val dampedDragAnimation = remember(animationScope) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..maxIndex,
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                // 原版是 78/56（1.39），那是按通栏胶囊的格宽定的。我们这条只有屏宽
                // 63%，格子更窄，1.39 会让滑块从胶囊两端鼓出一大块悬空的灰玻璃。
                // 1.2 刚好在胶囊圆角上鼓一点，「液滴被按下去」的感觉还在。
                pressedScale = 67f / 56f,
                onDragStarted = {},
                onDragStopped = {},
                onDrag = { _, _ -> },
            )
        }
        val latestSelectedTabIndex by rememberUpdatedState(selectedTabIndex)
        // 保险丝：宿主始终没抵达目标时超时解锁，避免永久屏蔽外部选中。
        LaunchedEffect(pendingTarget) {
            if (pendingTarget < 0) return@LaunchedEffect
            delay(1200)
            pendingTarget = -1
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { latestSelectedTabIndex() }
                .collectLatest { index ->
                    if (pendingTarget >= 0) {
                        if (index == pendingTarget) pendingTarget = -1
                        return@collectLatest
                    }
                    if (index != currentIndex) currentIndex = index
                }
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    // 这里不要再调 onTabSelected：本控件发起的选择已在手势里通知过，
                    // 宿主回传的只是回声，再回调一次会把页面拽回中途的某一页。
                    dampedDragAnimation.animateToValue(index.toFloat())
                }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, _ ->
                    Offset(
                        if (isLtr) (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f,
                    )
                },
            )
        }

        // ---- ① 可见层：玻璃胶囊 + 一份普通颜色的页签 ----
        Row(
            Modifier
                .graphicsLayer { translationX = panelOffset }
                .drawBackdrop(
                    backdrop = glassBackdrop,
                    shape = { ContinuousCapsule },
                    effects = {
                        vibrancy()
                        blur(8.dp.toPx())
                        lens(24.dp.toPx(), 24.dp.toPx())
                    },
                    highlight = null,
                    shadow = capsuleShadow,
                    layerBlock = {
                        val progress = dampedDragAnimation.pressProgress
                        val scale = lerp(1f, 1f + 16.dp.toPx() / size.width, progress)
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = { drawRect(containerColor) },
                )
                .border(1.dp, edgeStrokeColor, ContinuousCapsule)
                .then(interactiveHighlight.modifier)
                .height(containerHeight)
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )

        // ---- ② 捕获层（屏幕上看不见）：染色页签，只透过滑块玻璃显形 ----
        CompositionLocalProvider(
            LocalLiquidGlassTabScale provides {
                // 1.15 而不是原版的 1.2：滑块只有 48dp 高，里面「图标 24 + 间距 3 + 文字 12」
                // 放大到 1.2 倍就顶满边，文字下半截会漏到滑块外、露出可见层那份小字。
                lerp(1f, 1.15f, dampedDragAnimation.pressProgress)
            },
        ) {
            Row(
                Modifier
                    .clearAndSetSemantics {}
                    .alpha(0f)
                    .layerBackdrop(tabsBackdrop)
                    .graphicsLayer { translationX = panelOffset }
                    .drawBackdrop(
                        backdrop = glassBackdrop,
                        shape = { ContinuousCapsule },
                        effects = {
                            val progress = dampedDragAnimation.pressProgress
                            vibrancy()
                            blur(8.dp.toPx())
                            lens(
                                24.dp.toPx() * progress,
                                24.dp.toPx() * progress,
                            )
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            Highlight.Default.copy(alpha = progress)
                        },
                        onDrawSurface = { drawRect(containerColor) },
                    )
                    .then(interactiveHighlight.modifier)
                    .height(highlightHeight)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }

        // ---- ③ 玻璃滑块：采样「页面 + 捕获层」，带着选中项一起折射 ----
        Box(
            Modifier
                .padding(horizontal = 4.dp)
                .graphicsLayer {
                    translationX =
                        if (isLtr) dampedDragAnimation.value * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 1f) * tabWidth + panelOffset
                }
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(glassBackdrop, tabsBackdrop),
                    shape = { ContinuousCapsule },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        // 静止时完全不挂 lens：lens(0,0) 仍会走 AGSL 采样路径，
                        // 每帧白付一次成本。点击切换也只留很小一档。
                        if (progress > 0.01f) {
                            // 折射带收到 5/9dp：滑块只有 48dp 高，原版 10/14 的边缘带
                            // 会把贴近底边的文字整个拉出一条重影。
                            lens(
                                5.dp.toPx() * progress,
                                9.dp.toPx() * progress,
                                chromaticAberration = dragDriven.on,
                            )
                        }
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        if (progress > 0.01f) Highlight.Default.copy(alpha = progress) else null
                    },
                    shadow = {
                        val progress = dampedDragAnimation.pressProgress
                        if (progress > 0.01f) Shadow(alpha = progress) else null
                    },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        if (progress > 0.01f) {
                            InnerShadow(radius = 8.dp * progress, alpha = progress)
                        } else null
                    },
                    layerBlock = {
                        // 横向只鼓四成：原版是等比放大，滑块会从短胶囊两端甩出一块
                        // 悬空的玻璃。压扁成「竖向鼓得多、横向鼓得少」，反而更像被
                        // 手指按下去的液滴。
                        scaleX = 1f + (dampedDragAnimation.scaleX - 1f) * 0.4f
                        scaleY = dampedDragAnimation.scaleY
                        val velocity = dampedDragAnimation.velocity / 10f
                        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        // 深色下选中块比胶囊再压深一档。同样不能太实：
                        // 0.34 会把滑块里的模糊糊成一块死黑，0.18 刚好压出层次。
                        drawRect(
                            if (isLightTheme) Color.Black.copy(0.1f)
                            else Color.Black.copy(0.14f),
                            alpha = 1f - progress,
                        )
                        drawRect(Color.Black.copy(alpha = 0.03f * progress))
                    },
                )
                .then(interactiveHighlight.gestureModifier)
                .height(selectorHeight)
                .fillMaxWidth(1f / tabsCount),
        )

        // ---- 统一手势层：按下 tab / 拖胶囊 / 松手选中 ----
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(tabsCount, tabWidth, isLtr, padPx) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downX = down.position.x
                        pendingTarget = -1

                        val capsuleCenterX = if (isLtr) {
                            padPx + (dampedDragAnimation.value + 0.5f) * tabWidth
                        } else {
                            size.width - padPx - (dampedDragAnimation.value + 0.5f) * tabWidth
                        }
                        val capsuleHalf = tabWidth * 0.55f
                        var dragging = abs(downX - capsuleCenterX) <= capsuleHalf
                        dragDriven.on = dragging
                        var pressedTab = -1
                        // 拖动目标自己记账，不读 targetValue：后者要等 animateTo 的
                        // 协程真正启动后才更新，快速拖动时会吃掉一段位移。
                        var dragTarget = dampedDragAnimation.value

                        if (dragging) {
                            dampedDragAnimation.press()
                        } else {
                            pressedTab = if (isLtr) {
                                floor((downX - padPx) / tabWidth).toInt()
                            } else {
                                floor((size.width - padPx - downX) / tabWidth).toInt()
                            }.fastCoerceIn(0, tabsCount - 1)
                            // 按下 tab：胶囊飞过去并保持按压
                            dampedDragAnimation.animateToValueKeepingPress(pressedTab.toFloat())
                        }

                        var lastX = downX
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                val target = if (dragging) {
                                    dragTarget.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                                } else {
                                    pressedTab.fastCoerceIn(0, tabsCount - 1)
                                }
                                // 只有宿主确实会变时才上锁 —— 目标就是宿主当前页的话
                                // 它不会发出新值，锁就永远解不开了。
                                if (target != latestSelectedTabIndex()) pendingTarget = target
                                dragDriven.on = false
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                currentIndex = target
                                dampedDragAnimation.animateToValue(target.toFloat())
                                dampedDragAnimation.release()
                                // 立即通知宿主切页，不等 snapshotFlow 下一拍
                                onTabSelected(target)
                                animationScope.launch {
                                    offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f))
                                }
                                break
                            }

                            val dx = change.position.x - lastX
                            val totalDx = change.position.x - downX

                            // 点 tab 后继续滑 → 接管为拖动
                            if (!dragging && abs(totalDx) > touchSlop) {
                                dragging = true
                                dragDriven.on = true
                                dragTarget =
                                    if (pressedTab >= 0) pressedTab.toFloat()
                                    else dampedDragAnimation.value
                                lastX = change.position.x
                            }

                            if (dragging && abs(dx) > 0.01f) {
                                lastX = change.position.x
                                dragTarget = (dragTarget + dx / tabWidth * ltrSign)
                                    .fastCoerceIn(0f, maxIndex)
                                dampedDragAnimation.updateValue(dragTarget)
                                animationScope.launch {
                                    offsetAnimation.snapTo(offsetAnimation.value + dx)
                                }
                            } else {
                                lastX = change.position.x
                            }

                            change.consume()
                        }
                    }
                },
        )
    }
}

/**
 * 一个只在绘制期读的布尔标记（不进快照系统，不触发重组）。
 */
private class DragFlag {
    var on: Boolean = false
}

/**
 * 液态玻璃底栏右侧独立的圆形动作按钮（与 [LiquidGlassBottomTabs] 共用同一套 Kyant 液态玻璃质感）。
 */
@Composable
fun LiquidGlassCircleActionButton(
    icon: ImageVector,
    contentDescription: String,
    backdrop: GlassBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    iconSize: Dp = 24.dp,
) {
    val isLightTheme = !isInDarkTheme()
    val containerColor =
        if (isLightTheme) Color(0xFFFAFAFA).copy(0.6f)
        else Color(0xFF0A0A0A).copy(0.34f)
    val edgeStrokeColor =
        if (isLightTheme) Color.White.copy(alpha = 0.5f)
        else Color.White.copy(alpha = 0.14f)
    val capsuleShadow: (() -> Shadow?)? = remember(isLightTheme) {
        if (isLightTheme) ({ Shadow.Default }) else null
    }
    val glassBackdrop = remember(backdrop) { GlassBackdropAsKyant(backdrop) }
    val animationScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val highlight = remember(animationScope, isLightTheme) {
        InteractiveHighlight(
            animationScope = animationScope,
            isDark = { !isLightTheme },
        )
    }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                clip = false
                val drag = computeDragTransform(
                    width = this.size.width,
                    height = this.size.height,
                    fraction = 0f,
                    pressProgress = highlight.pressProgress,
                    offset = highlight.offset,
                    density = this,
                    stretchRatio = GlassDragStretchRatio,
                    translationDamping = GlassDragTranslationDamping,
                    pressScaleDp = 2f,
                )
                scaleX = drag.scaleX
                scaleY = drag.scaleY
                translationX = drag.translationX
                translationY = drag.translationY
            }
            .drawBackdrop(
                backdrop = glassBackdrop,
                shape = { ContinuousCapsule },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(24.dp.toPx(), 24.dp.toPx())
                },
                highlight = null,
                shadow = capsuleShadow,
                onDrawSurface = { drawRect(containerColor) },
            )
            .border(1.dp, edgeStrokeColor, ContinuousCapsule)
            .then(highlight.gestureModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(highlight.modifier)
                .clip(ContinuousCapsule),
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isLightTheme) {
                Color.Black.copy(alpha = 0.85f)
            } else {
                Color.White.copy(alpha = 0.85f)
            },
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * 把内置 SoftGlass 的采样层接到 Kyant backdrop 的接口上。
 *
 * 两者是同一个实现（SoftGlass 是 Kyant backdrop 的源码 fork），接口只差包名，
 * 所以这里纯转发、不复制，底栏玻璃和页面里其他玻璃共用同一份全屏录制层。
 */
@Stable
private class GlassBackdropAsKyant(private val source: GlassBackdrop) : Backdrop {
    override val isCoordinatesDependent: Boolean
        get() = source.isCoordinatesDependent

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        with(source) {
            this@drawBackdrop.drawBackdrop(density, coordinates, layerBlock)
        }
    }
}
