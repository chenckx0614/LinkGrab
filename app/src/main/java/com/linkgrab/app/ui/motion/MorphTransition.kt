package com.linkgrab.app.ui.motion

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.haooz.nexioui.motion.morphClip
import com.haooz.nexioui.motion.rememberMorphTransition
import com.haooz.nexioui.navigationback.LocalNexioPredictiveBackEnabled
import com.haooz.nexioui.window.ScreenCornerRadiiPx as NexioScreenCornerRadiiPx
import com.linkgrab.app.ui.theme.isInDarkTheme
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** 圆形按钮 → 全屏页面：无回弹弹簧（展开温润舒展，收起干净利落）。 */
private val CircleMorphOpenSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 300f,
    visibilityThreshold = 0.001f,
)

private val CircleMorphCloseSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 380f,
    visibilityThreshold = 0.001f,
)

/**
 * 圆形底栏按钮 ⇄ 全屏二级页的精细「一镜到底」形变（专用于底栏右侧圆形设置按钮）：
 *
 * - **两段式正圆 → 连续圆角矩形**：前 36% 保持正圆直接从圆钮中心向上浮起并舒展（不刮擦左侧 tab 胶囊，
 *   绝不变成瘦长竖条），随后平滑横向与纵向铺满全屏、圆角收至屏幕物理圆角；
 * - **下层主界面同帧纵深退让**：复用宿主传入的 [progressAnimatable]，让主界面与形变圆钮读同一帧进度，
 *   实现微缩至 0.92 + 柔焦模糊 + 暗幕，零帧滞后；
 * - **纯矢量图标机械衔接**：不在小圆内拉伸模糊的方形位图快照，而是在形变圆心绘制同尺寸矢量图标，
 *   展开时轻旋 45° 微放大淡出，收回时倒旋归位并严丝合缝交棒给真实底栏按钮；
 * - **内容轻模糊显影**：中段过渡期叠加柔和模糊与温和缩放（0.86 → 1.0），落定后 RenderEffect 严格归零。
 */
@Composable
fun CircleButtonMorphOverlay(
    sourceBoundsInWindow: Rect,
    buttonIcon: ImageVector,
    buttonIconTint: Color,
    buttonSurfaceColor: Color,
    targetSurfaceColor: Color,
    buttonIconSize: Dp = 28.dp,
    progressAnimatable: Animatable<Float, AnimationVector1D> = remember { Animatable(0f) },
    initialOpened: Boolean = false,
    backEnabled: Boolean = true,
    onOpenFinished: () -> Unit = {},
    onDismissFinished: () -> Unit,
    content: @Composable (requestClose: () -> Unit) -> Unit,
) {
    val density = LocalDensity.current
    val isDark = isInDarkTheme()
    val scope = rememberCoroutineScope()
    val hasSource = sourceBoundsInWindow.width > 1f && sourceBoundsInWindow.height > 1f

    var closing by remember { mutableStateOf(false) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    val currentOnDismiss by rememberUpdatedState(onDismissFinished)
    val currentOnOpenFinished by rememberUpdatedState(onOpenFinished)

    fun requestClose() {
        if (!hasSource) {
            scope.launch {
                progressAnimatable.snapTo(0f)
                currentOnDismiss()
            }
            return
        }
        if (closing) return
        closing = true
        scope.launch {
            progressAnimatable.animateTo(0f, CircleMorphCloseSpring)
            currentOnDismiss()
        }
    }

    LaunchedEffect(Unit) {
        if (initialOpened || !hasSource) {
            progressAnimatable.snapTo(1f)
            currentOnOpenFinished()
            return@LaunchedEffect
        }
        progressAnimatable.snapTo(0f)
        progressAnimatable.animateTo(1f, CircleMorphOpenSpring)
        currentOnOpenFinished()
    }

    BackHandler(enabled = backEnabled) { requestClose() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayOrigin = it.positionInWindow() },
    ) {
        val screenW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val screenH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val localCorner = rememberScreenCornerRadiiPx()
        val endCornerPx = with(density) {
            maxOf(
                localCorner.topLeft,
                localCorner.topRight,
                localCorner.bottomLeft,
                localCorner.bottomRight,
                28.dp.toPx(),
            )
        }

        val btnSize = if (hasSource) {
            min(sourceBoundsInWindow.width, sourceBoundsInWindow.height)
        } else {
            with(density) { 56.dp.toPx() }
        }
        val btnCx = if (hasSource) sourceBoundsInWindow.center.x - overlayOrigin.x else screenW / 2f
        val btnCy = if (hasSource) sourceBoundsInWindow.center.y - overlayOrigin.y else screenH / 2f

        val p = progressAnimatable.value.coerceIn(0f, 1f)

        // 两段式形状：0 → 0.36 保持正圆向上浮起舒展；0.36 → 1.0 平滑铺展为全屏圆角矩形
        val circleSplit = 0.36f
        val midDiameter = screenW * 0.56f
        val curW: Float
        val curH: Float
        val curRadius: Float
        if (p <= circleSplit) {
            val k = (p / circleSplit).coerceIn(0f, 1f)
            val d = lerp(btnSize, midDiameter, k)
            curW = d
            curH = d
            curRadius = d / 2f
        } else {
            val k = ((p - circleSplit) / (1f - circleSplit)).coerceIn(0f, 1f)
            curW = lerp(midDiameter, screenW, k)
            curH = lerp(midDiameter, screenH, k)
            val rawRadius = lerp(midDiameter / 2f, endCornerPx, k)
            curRadius = if (p >= 0.999f) 0f else rawRadius.coerceAtMost(min(curW, curH) / 2f)
        }

        // 中心点走轻快二次缓出：起步立刻轻盈离开底栏胶囊，避免刮擦左侧「工具箱」
        val centerT = 1f - (1f - p) * (1f - p)
        val curCx = lerp(btnCx, screenW / 2f, centerT)
        val curCy = lerp(btnCy, screenH / 2f, centerT)
        val curLeft = curCx - curW / 2f
        val curTop = curCy - curH / 2f

        val surfaceColor = lerpColor(buttonSurfaceColor, targetSurfaceColor, (p / 0.42f).coerceIn(0f, 1f))
        val scrimAlpha = (p * 0.38f).coerceIn(0f, 0.38f)
        val settled = p >= 0.999f

        // 矢量图标：展开前 28% 轻旋 45° 微放大淡出，返回最后 28% 倒旋归位并严丝合缝落回底栏
        val iconFadeWindow = 0.28f
        val iconProgress = (p / iconFadeWindow).coerceIn(0f, 1f)
        val iconAlpha = (1f - iconProgress).coerceIn(0f, 1f)
        val iconScale = lerp(1f, 1.38f, iconProgress)
        val iconRotation = lerp(0f, 45f, iconProgress)

        // 设置页内容：在纯圆舒展过 28% 后才柔和显影，避免圆形里提前露出一角面板；
        // 缩放严格匹配容器实时宽比（curW / screenW），彻底消除左右标题与开关被裁切的问题。
        val contentAlpha = if (closing) {
            ((p - 0.22f) / 0.28f).coerceIn(0f, 1f)
        } else {
            ((p - 0.28f) / 0.30f).coerceIn(0f, 1f)
        }
        val contentScale = (curW / screenW).coerceIn(0.68f, 1f)
        val contentBlurPx = with(density) {
            val blurFactor = (1f - ((p - 0.28f) / 0.44f).coerceIn(0f, 1f))
            (8.dp.toPx() * blurFactor).coerceAtLeast(0f)
        }

        // 1. 背景暗幕（落定后无需绘制）
        if (!settled && scrimAlpha > 0.002f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = scrimAlpha))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                    ) { requestClose() },
            )
        }

        // 2. 形变实体容器（前 36% 用正圆 CircleShape，后段用 G2 连续圆角矩形；
        //    阴影单独用原生 CircleShape/RoundedCornerShape 绘制，避免 Generic 路径阴影出现八边形折线）
        val containerRadiusDp = with(density) { curRadius.toDp() }
        val containerShape = when {
            settled -> null
            p <= circleSplit -> CircleShape
            else -> ContinuousRoundedRectangle(containerRadiusDp)
        }
        val shadowShape = when {
            settled -> null
            p <= circleSplit -> CircleShape
            else -> RoundedCornerShape(containerRadiusDp)
        }
        if (!settled && shadowShape != null) {
            val rimAlpha = (1f - p * 1.4f).coerceIn(0f, 1f)
            if (rimAlpha > 0.01f) {
                Box(
                    Modifier
                        .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                        .size(
                            with(density) { curW.toDp() },
                            with(density) { curH.toDp() },
                        )
                        .shadow(
                            elevation = (14f * rimAlpha).dp,
                            shape = shadowShape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.14f * rimAlpha),
                            spotColor = Color.Black.copy(alpha = 0.18f * rimAlpha),
                        ),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (settled) {
                        Modifier.background(targetSurfaceColor)
                    } else {
                        Modifier.drawWithContent {
                            val outline = containerShape!!.createOutline(
                                Size(curW, curH),
                                LayoutDirection.Ltr,
                                this,
                            )
                            val clipP = Path().apply {
                                addOutline(outline)
                                translate(Offset(curLeft, curTop))
                            }
                            clipPath(clipP) {
                                drawRect(
                                    color = surfaceColor,
                                    topLeft = Offset(curLeft, curTop),
                                    size = Size(curW, curH),
                                )
                                this@drawWithContent.drawContent()
                            }
                        }
                    },
                ),
        ) {
            // 2a. 目标页面内容层
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (!settled) {
                            alpha = contentAlpha
                            scaleX = contentScale
                            scaleY = contentScale
                            translationX = curCx - screenW / 2f
                            translationY = curCy - screenH / 2f
                            transformOrigin = TransformOrigin.Center
                            renderEffect = if (contentBlurPx > 0.3f) {
                                BlurEffect(null, contentBlurPx, contentBlurPx, TileMode.Decal)
                            } else {
                                null
                            }
                        } else {
                            alpha = 1f
                            renderEffect = null
                        }
                    },
            ) {
                content(::requestClose)
            }
        }

        // 3. 过渡期边缘细亮玻璃描边（仅浅色模式绘制；深色模式跳过，避免展开/收回过程中出现一圈白线）
        if (!isDark && !settled && containerShape != null) {
            val rimAlpha = (1f - p * 1.4f).coerceIn(0f, 1f)
            if (rimAlpha > 0.01f) {
                Box(
                    Modifier
                        .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                        .size(
                            with(density) { curW.toDp() },
                            with(density) { curH.toDp() },
                        )
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.70f * rimAlpha),
                            shape = containerShape,
                        ),
                )
            }
        }

        // 4. 源按钮齿轮矢量图标（始终居中于形变圆心，轻旋交棒给真实底栏按钮）
        if (!settled && iconAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (curCx - btnSize / 2f).roundToInt(),
                            (curCy - btnSize / 2f).roundToInt(),
                        )
                    }
                    .size(with(density) { btnSize.toDp() }),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = buttonIcon,
                    contentDescription = null,
                    tint = buttonIconTint,
                    modifier = Modifier
                        .size(buttonIconSize)
                        .graphicsLayer {
                            alpha = iconAlpha
                            scaleX = iconScale
                            scaleY = iconScale
                            rotationZ = iconRotation
                        },
                )
            }
        }
    }
}

/**
 * 统一的「卡片 ⇄ 全屏」一镜到底浮层（适用于历史记录等宽卡片）：
 * 驱动内置 NexioUI 引擎（[com.haooz.nexioui.motion.rememberMorphTransition]，Apache-2.0），
 * 完整保留 580ms/340ms 课程表曲线。
 *
 * - 外层实底容器全程 `alpha = 1f`，绝不在返回途中淡成透明；
 * - 全版本注册 [BackHandler]，确保系统返回键/侧滑返回完整播放收回动画；
 * - 通过 [backgroundProgress] 同步驱动底层列表纵深微缩与柔焦模糊；
 * - 源卡片快照按 `ContinuousRoundedRectangle` 裁剪，去除四角脏边。
 */
@Composable
fun ContainerMorphOverlay(
    sourceBoundsInWindow: Rect,
    startCornerRadiusDp: Float,
    sourceSurfaceColor: Color,
    targetSurfaceColor: Color,
    sourceSnapshot: ImageBitmap? = null,
    backgroundProgress: MutableFloatState? = null,
    initialOpened: Boolean = false,
    backEnabled: Boolean = true,
    onOpenFinished: () -> Unit = {},
    onDismissFinished: () -> Unit,
    content: @Composable (requestClose: () -> Unit) -> Unit,
) {
    val density = LocalDensity.current
    val predictiveBack = LocalNexioPredictiveBackEnabled.current
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayOrigin = it.positionInWindow() },
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()
        val localCorner = rememberScreenCornerRadiiPx()
        val minCornerPx = with(density) { 24.dp.toPx() }
        val nexioCorner = remember(localCorner, minCornerPx) {
            NexioScreenCornerRadiiPx(
                topLeft = localCorner.topLeft,
                topRight = localCorner.topRight,
                bottomRight = localCorner.bottomRight,
                bottomLeft = localCorner.bottomLeft,
            ).coerceAtLeast(minCornerPx)
        }

        val localLeft = sourceBoundsInWindow.left - overlayOrigin.x
        val localTop = sourceBoundsInWindow.top - overlayOrigin.y
        val cardW = sourceBoundsInWindow.width
        val cardH = sourceBoundsInWindow.height

        val morph = rememberMorphTransition(
            cardLeft = localLeft,
            cardTop = localTop,
            cardWidth = cardW,
            cardHeight = cardH,
            screenWidth = screenW,
            screenHeight = screenH,
            screenCornerRadius = nexioCorner,
            startCornerRadiusDp = startCornerRadiusDp,
            onBackStart = {},
            onBack = {
                backgroundProgress?.floatValue = 0f
                onDismissFinished()
            },
            initialOpened = initialOpened,
            backEnabled = backEnabled,
            onOpenFinished = onOpenFinished,
            predictiveBackEnabled = { predictiveBack },
        )

        BackHandler(enabled = backEnabled) {
            morph.close()
        }

        val s = morph.state.value
        val p = s.progress.coerceIn(0f, 1f)
        if (backgroundProgress != null) {
            LaunchedEffect(morph) {
                snapshotFlow { morph.state.value.progress.coerceIn(0f, 1f) }
                    .collect { backgroundProgress.floatValue = it }
            }
        }

        val blendedBg = lerpColor(sourceSurfaceColor, targetSurfaceColor, (p * 2.2f).coerceIn(0f, 1f))
        val cardRatio = if (screenW > 1f && cardW > 1f) (cardW / screenW).coerceIn(0.05f, 1f) else 1f
        val snapshotHeightDp = remember(cardH, cardRatio, density) {
            with(density) { (cardH / cardRatio).toDp() }
        }
        val snapshotShape = remember(startCornerRadiusDp, cardRatio) {
            ContinuousRoundedRectangle((startCornerRadiusDp / cardRatio).dp)
        }

        val contentAlpha = ((p - 0.08f) / 0.24f).coerceIn(0f, 1f)
        val snapshotAlpha = (1f - p / 0.22f).coerceIn(0f, 1f)
        val contentBlurPx = with(density) {
            val factor = (1f - ((p - 0.14f) / 0.50f).coerceIn(0f, 1f))
            (6.dp.toPx() * factor).coerceAtLeast(0f)
        }

        // 背景压暗遮罩
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = s.bgAlpha))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) { morph.close() },
        )

        // 外层形变容器：全程 alpha = 1f 实底，严格按 NexioUI 曲线位移、缩放并裁切圆角
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    clip = false
                    transformOrigin = TransformOrigin(s.anchorX, 0.5f)
                    scaleX = s.scale
                    scaleY = s.scale
                    translationX = s.translationX
                    translationY = s.translationY
                }
                .morphClip(morph)
                .background(blendedBg),
        ) {
            // 目标页面内容层（过渡期轻模糊显影，落定后归零）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = if (sourceSnapshot != null) contentAlpha else 1f
                        renderEffect = if (p < 0.999f && contentBlurPx > 0.3f) {
                            BlurEffect(null, contentBlurPx, contentBlurPx, TileMode.Decal)
                        } else {
                            null
                        }
                    },
            ) {
                content { morph.close() }
            }

            // 源卡片真实像素快照层（按卡片连续圆角裁剪，无四角脏边）
            if (sourceSnapshot != null && snapshotAlpha > 0.005f && cardH > 1f) {
                Image(
                    bitmap = sourceSnapshot,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(snapshotHeightDp)
                        .clip(snapshotShape)
                        .graphicsLayer { alpha = snapshotAlpha },
                )
            }
        }
    }
}
