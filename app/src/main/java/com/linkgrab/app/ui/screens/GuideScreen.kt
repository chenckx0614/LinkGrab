package com.linkgrab.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.haooz.nexioui.interaction.InteractiveHighlight
import com.haooz.nexioui.motion.OobeHomeSpringEasing
import com.haooz.nexioui.motion.OobeSinOutEasing
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.platform.isRenderEffectSupported
import com.haooz.softglass.shape.ContinuousCapsule
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.R
import com.linkgrab.app.ui.motion.rememberScreenCornerRadiiPx
import com.linkgrab.app.ui.motion.toShape
import com.linkgrab.app.ui.theme.IOS26BackButton
import com.linkgrab.app.ui.theme.LocalColorMode
import com.linkgrab.app.ui.theme.LocalTopBarMaterialAlpha
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

// ---- 引导页固定浅色设计令牌：始终锁浅色以保证玻璃质感与图文高对比 ----
private val GuideSkyTop = Color(0xFFE1EDFF)
private val GuideSkyMid = Color(0xFFEFF5FF)
private val GuideSkyBottom = Color(0xFFF8FBFF)
private val GuideSheetTop = Color(0xFFEEF3FA)
private val GuideSheetBottom = Color(0xFFF9FBFE)
private val GuideOrbBlue = Color(0xFF81B6FF)
private val GuideOrbIndigo = Color(0xFFA7B3FF)
private val GuideOrbLilac = Color(0xFFE0C5F8)

private val GuideInk = Color(0xFF141A29)
private val GuideMuted = Color(0xFF626E84)
private val GuideAccent = Color(0xFF1E6BFF)
private val GuideAccentSoft = Color(0x161E6BFF)
private val GuideHairline = Color(0x140F172A)

private val WelcomeButtonSize = 84.dp
private const val SETUP_STEP_COUNT = 3
private const val MATERIAL_CARD_ASPECT = 704f / 151f

private const val ENTRANCE_MILLIS = 1350
private const val BG_DEPTH_SHRINK = 0.10f
private const val BG_DEPTH_BLUR_DP = 12f
private const val BG_DEPTH_DIM = 0.14f

private const val FINISH_MILLIS = 360
private const val FINISH_SHRINK = 0.20f
private const val FINISH_BLUR_DP = 8f

private val SheetOpenSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 285f,
    visibilityThreshold = 0.001f,
)
private val SheetCloseSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 360f,
    visibilityThreshold = 0.001f,
)
private val StepMorphEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val CardFlipEasing = CubicBezierEasing(0.32f, 0.08f, 0.22f, 1f)
private const val STEP_MORPH_MILLIS = 520
private const val CARD_FLIP_MILLIS = 620
private const val STEP_MORPH_MAX_BLUR_DP = 10f

/**
 * 首启引导页（原创双层空间架构）：
 *
 * 1. **欢迎层（常驻底层）**：呼吸式动态光斑背景、圆形波纹揭示与扩散光环、
 *    主字标「去模糊 + 微放大 + 上移」入场，底部一颗可交互的玻璃圆形前进按钮；
 * 2. **向导层（从圆形按钮一镜到底展开）**：两段式正圆 → 连续圆角矩形展开，
 *    同步驱动底层欢迎页实时微缩（0.90）与柔焦模糊（12dp）做纵深退让；
 *    进入后背景色主动收束为安静瓷白浅蓝，让前景功能卡片与四档材质选择卡成为绝对主角；
 * 3. **退场收尾**：点「开始使用」后整层按屏幕物理圆角裁切，弹簧缩至 0.80 + 模糊 8dp + 淡出，
 *    底部主界面同步弹入，期间拦截所有触摸防止穿透。
 */
@Composable
fun GuideScreen(
    initialMaterial: GlassMaterialLevel = GlassMaterialLevel.SOFT,
    onMaterialSelected: (GlassMaterialLevel) -> Unit = {},
    onFinishStart: () -> Unit = {},
    onFinished: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val blurSupported = remember { isRenderEffectSupported() }
    val screenCorners = rememberScreenCornerRadiiPx()

    // 双层状态：setupVisible 控制向导层挂载；setupStep 决定当前步骤（0 解析 / 1 历史 / 2 材质）
    var setupVisible by remember { mutableStateOf(false) }
    var setupClosing by remember { mutableStateOf(false) }
    var setupStep by remember { mutableIntStateOf(0) }
    var materialChoice by remember { mutableStateOf(initialMaterial) }

    // 圆形按钮窗口坐标与形变进度（用普通 MutableFloatState 避免逐帧重组欢迎层）
    var ctaBounds by remember { mutableStateOf(Rect.Zero) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    val sheetProgress = remember { Animatable(0f) }
    val bgDepth = remember { mutableFloatStateOf(0f) }

    // 欢迎页单一时间线入场进度（0 -> 1）
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(ENTRANCE_MILLIS, easing = LinearEasing))
    }

    // 退场收尾动画
    var finishing by remember { mutableStateOf(false) }
    val finishScale by animateFloatAsState(
        targetValue = if (finishing) 1f else 0f,
        animationSpec = tween(FINISH_MILLIS, easing = OobeHomeSpringEasing),
        label = "guideFinishScale",
    )
    val finishAlpha by animateFloatAsState(
        targetValue = if (finishing) 1f else 0f,
        animationSpec = tween(FINISH_MILLIS, easing = OobeSinOutEasing),
        label = "guideFinishAlpha",
        finishedListener = { if (it >= 1f) onFinished() },
    )
    val finishBlurPx = remember(density) { with(density) { FINISH_BLUR_DP.dp.toPx() } }
    val finishClipShape = remember(screenCorners, density) {
        if (screenCorners.maxRadius > 0f) screenCorners.toShape(density) else null
    }

    fun openSetup() {
        if (setupVisible || finishing) return
        setupClosing = false
        setupStep = 0
        scope.launch {
            sheetProgress.snapTo(0f)
            bgDepth.floatValue = 0f
            setupVisible = true
            // 先上屏起点正圆态一帧，再启动展开动画，消除首帧跳闪
            withFrameNanos { }
            sheetProgress.animateTo(1f, SheetOpenSpring)
        }
    }

    fun closeSetupToWelcome() {
        if (!setupVisible || setupClosing || finishing) return
        setupClosing = true
        scope.launch {
            sheetProgress.animateTo(0f, SheetCloseSpring)
            bgDepth.floatValue = 0f
            setupVisible = false
            setupClosing = false
        }
    }

    fun handleBack() {
        if (finishing || !setupVisible) return
        if (setupStep > 0) {
            setupStep--
        } else {
            closeSetupToWelcome()
        }
    }

    fun triggerFinish() {
        if (finishing) return
        finishing = true
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        onFinishStart()
    }

    BackHandler(enabled = setupVisible && !finishing) { handleBack() }

    // 底层不缩放纯色垫底，防止退场缩小时四角露黑
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayOrigin = it.boundsInWindow().topLeft }
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(listOf(GuideSkyTop, GuideSkyMid, GuideSkyBottom)),
                    alpha = 1f - finishAlpha,
                )
            }
            // 退场期间吞掉全部点击，防止连点穿透到底下的主界面
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (finishing) down.consume()
                }
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 1f - finishAlpha
                    val radius = finishBlurPx * finishScale
                    renderEffect = if (blurSupported && radius > 0.3f) {
                        BlurEffect(null, radius, radius, TileMode.Clamp)
                    } else {
                        null
                    }
                }
                .graphicsLayer {
                    val s = 1f - FINISH_SHRINK * finishScale
                    scaleX = s
                    scaleY = s
                    if (finishing && finishClipShape != null) {
                        shape = finishClipShape
                        clip = true
                    }
                },
        ) {
            val screenW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val screenH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

            // 1. 欢迎层（常驻实时绘制；向导层展开时实时做微缩 + 模糊 + 压暗纵深退让）
            GuideWelcomeLayer(
                entrance = { entrance.value },
                depthProgress = bgDepth,
                blurSupported = blurSupported,
                hideCta = setupVisible,
                onCtaBoundsChanged = { bounds ->
                    if (!setupVisible && bounds.width > 1f && bounds.height > 1f) {
                        ctaBounds = bounds
                    }
                },
                onContinue = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    openSetup()
                },
            )

            // 2. 向导层：从底部圆形玻璃按钮两段式一镜到底展开成全屏瓷白向导页
            if (setupVisible) {
                val p = sheetProgress.value.coerceIn(0f, 1f)
                bgDepth.floatValue = p
                GuideSetupMorphSheet(
                    progress = p,
                    sourceBounds = ctaBounds,
                    overlayOrigin = overlayOrigin,
                    screenW = screenW,
                    screenH = screenH,
                    endCornerPx = maxOf(screenCorners.maxRadius, with(density) { 28.dp.toPx() }),
                    blurSupported = blurSupported,
                    closing = setupClosing,
                    step = setupStep,
                    materialChoice = materialChoice,
                    onSelectMaterial = { level ->
                        if (level != materialChoice) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            materialChoice = level
                            onMaterialSelected(level)
                        }
                    },
                    onBack = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        handleBack()
                    },
                    onNext = {
                        if (setupStep < SETUP_STEP_COUNT - 1) {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            setupStep++
                        } else {
                            triggerFinish()
                        }
                    },
                )
            }
        }
    }
}

/** 欢迎层：动态呼吸光斑 + 扩散波纹光环 + 主字标去模糊落位 + 圆形玻璃前进按钮。 */
@Composable
private fun GuideWelcomeLayer(
    entrance: () -> Float,
    depthProgress: MutableFloatState,
    blurSupported: Boolean,
    hideCta: Boolean,
    onCtaBoundsChanged: (Rect) -> Unit,
    onContinue: () -> Unit,
) {
    val density = LocalDensity.current
    val maxBgBlurPx = remember(density) { with(density) { BG_DEPTH_BLUR_DP.dp.toPx() } }
    val logoMaxBlurPx = remember(density) { with(density) { 10.dp.toPx() } }
    val scope = rememberCoroutineScope()

    val infinite = rememberInfiniteTransition(label = "guideAtmosphere")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(11_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbDrift",
    )

    val ctaHighlight = remember(scope) {
        InteractiveHighlight(
            animationScope = scope,
            isDark = { false },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val d = depthProgress.floatValue.coerceIn(0f, 1f)
                val s = 1f - BG_DEPTH_SHRINK * d
                scaleX = s
                scaleY = s
                val blur = maxBgBlurPx * d
                renderEffect = if (blurSupported && d > 0.005f && d < 0.998f && blur > 0.3f) {
                    BlurEffect(null, blur, blur, TileMode.Clamp)
                } else {
                    null
                }
            },
    ) {
        // 呼吸式光斑 + 开场圆形揭示光环
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = entrance()
            val w = size.width
            val h = size.height

            // 底层天青渐变
            drawRect(Brush.verticalGradient(listOf(GuideSkyTop, GuideSkyMid, GuideSkyBottom)))

            // 3 团柔和呼吸光斑（低饱和、轻盈漂移，不刺眼）
            val dx1 = cos(drift) * w * 0.08f
            val dy1 = sin(drift) * h * 0.04f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GuideOrbBlue.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.22f + dx1, h * 0.24f + dy1),
                    radius = w * 0.72f,
                ),
                center = Offset(w * 0.22f + dx1, h * 0.24f + dy1),
                radius = w * 0.72f,
            )

            val dx2 = sin(drift * 0.8f) * w * 0.09f
            val dy2 = cos(drift * 0.8f) * h * 0.05f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GuideOrbIndigo.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.84f + dx2, h * 0.36f + dy2),
                    radius = w * 0.68f,
                ),
                center = Offset(w * 0.84f + dx2, h * 0.36f + dy2),
                radius = w * 0.68f,
            )

            val dx3 = cos(drift * 0.6f + 1.2f) * w * 0.06f
            val dy3 = sin(drift * 0.6f + 1.2f) * h * 0.03f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GuideOrbLilac.copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(w * 0.46f + dx3, h * 0.72f + dy3),
                    radius = w * 0.76f,
                ),
                center = Offset(w * 0.46f + dx3, h * 0.72f + dy3),
                radius = w * 0.76f,
            )

            // 开场圆形揭示柔光 + 扩散白光环（0.0 -> 0.82 区间）
            val center = Offset(w * 0.5f, h * 0.40f)
            val rippleT = smoothProgress(t, 0.0f, 0.62f)
            val rippleAlpha = (1f - rippleT) * 0.42f
            if (rippleAlpha > 0.005f) {
                val maxR = w * 0.95f
                val r = lerp(w * 0.08f, maxR, easeOutQuad(rippleT))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = rippleAlpha), Color.Transparent),
                        center = center,
                        radius = r,
                    ),
                    center = center,
                    radius = r,
                )
            }

            val waveT = smoothProgress(t, 0.12f, 0.85f)
            val waveAlpha = (1f - waveT) * 0.58f
            if (waveAlpha > 0.005f) {
                val ringR = lerp(w * 0.14f, w * 0.88f, easeOutQuart(waveT))
                drawCircle(
                    color = Color.White.copy(alpha = waveAlpha),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = lerp(4.dp.toPx(), 1.dp.toPx(), waveT)),
                )
            }
        }

        // 中央主视觉：大数字「4」+ 品牌名 + 简洁标语 + 平台小胶囊（去模糊 + 微放大 + 轻上移）
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-56).dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val logoT = easeOutQuart(smoothProgress(entrance(), 0.08f, 0.68f))
            Text(
                text = "4",
                style = TextStyle(
                    fontSize = 152.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-4).sp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF172B5E), GuideAccent, Color(0xFF568CFF)),
                    ),
                ),
                modifier = Modifier.graphicsLayer {
                    alpha = logoT
                    val s = lerp(0.84f, 1f, logoT)
                    scaleX = s
                    scaleY = s
                    translationY = (1f - logoT) * 26.dp.toPx()
                    val blur = logoMaxBlurPx * (1f - logoT)
                    renderEffect = if (blurSupported && blur > 0.35f) {
                        BlurEffect(null, blur, blur, TileMode.Decal)
                    } else {
                        null
                    }
                },
            )

            Spacer(Modifier.height(4.dp))

            val titleT = easeOutQuart(smoothProgress(entrance(), 0.24f, 0.78f))
            Text(
                text = "LinkGrab",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
                color = GuideInk,
                modifier = Modifier.graphicsLayer {
                    alpha = titleT
                    translationY = (1f - titleT) * 18.dp.toPx()
                },
            )

            Spacer(Modifier.height(10.dp))

            val subT = easeOutQuart(smoothProgress(entrance(), 0.36f, 0.88f))
            Text(
                text = "更轻 · 更快 · 更懂你的媒体保存",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = GuideMuted,
                modifier = Modifier.graphicsLayer {
                    alpha = subT
                    translationY = (1f - subT) * 14.dp.toPx()
                },
            )
        }

        // 底部玻璃圆形前进按钮（与展开浮层同源坐标）
        val ctaT = easeOutQuart(smoothProgress(entrance(), 0.42f, 0.96f))
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val pressScale by animateFloatAsState(
            targetValue = if (pressed) 0.93f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 500f),
            label = "welcomeCtaScale",
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 52.dp)
                .size(WelcomeButtonSize)
                .onGloballyPositioned { onCtaBoundsChanged(it.boundsInWindow()) }
                .graphicsLayer {
                    alpha = if (hideCta) 0f else ctaT
                    val s = lerp(0.78f, 1f, ctaT) * pressScale
                    scaleX = s
                    scaleY = s
                    translationY = (1f - ctaT) * 20.dp.toPx()
                }
                .shadow(
                    elevation = 18.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = GuideAccent.copy(alpha = 0.16f),
                    spotColor = GuideAccent.copy(alpha = 0.22f),
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.95f),
                            Color(0xFFF3F7FF).copy(alpha = 0.88f),
                        ),
                    ),
                )
                .border(1.dp, Color.White, CircleShape)
                .then(ctaHighlight.gestureModifier)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onContinue,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(ctaHighlight.modifier),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "开始了解",
                tint = GuideAccent,
                modifier = Modifier.size(30.dp),
            )
        }

        // 向导层展开时叠一层轻柔暗幕，增强空间前后层次
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val d = depthProgress.floatValue.coerceIn(0f, 1f)
                    if (d > 0.004f) {
                        drawRect(Color.Black.copy(alpha = BG_DEPTH_DIM * d))
                    }
                },
        )
    }
}

/**
 * 向导浮层：从底部圆形玻璃按钮两段式一镜到底展开成全屏瓷白页面。
 * 背景色主动收束到柔和浅灰蓝，突出前景的功能预览卡与四档材质选择卡。
 */
@Composable
private fun GuideSetupMorphSheet(
    progress: Float,
    sourceBounds: Rect,
    overlayOrigin: Offset,
    screenW: Float,
    screenH: Float,
    endCornerPx: Float,
    blurSupported: Boolean,
    closing: Boolean,
    step: Int,
    materialChoice: GlassMaterialLevel,
    onSelectMaterial: (GlassMaterialLevel) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val density = LocalDensity.current
    val hasSource = sourceBounds.width > 1f && sourceBounds.height > 1f
    val btnSize = if (hasSource) min(sourceBounds.width, sourceBounds.height) else with(density) { WelcomeButtonSize.toPx() }
    val btnCx = if (hasSource) sourceBounds.center.x - overlayOrigin.x else screenW / 2f
    val btnCy = if (hasSource) sourceBounds.center.y - overlayOrigin.y else screenH * 0.85f

    // 两段式形状：0 -> 0.34 保持纯圆从底部按钮向上浮起，0.34 -> 1.0 平滑展开为连续圆角全屏
    val circleSplit = 0.34f
    val midDiameter = screenW * 0.54f
    val curW: Float
    val curH: Float
    val curRadius: Float
    if (progress <= circleSplit) {
        val k = (progress / circleSplit).coerceIn(0f, 1f)
        val d = lerp(btnSize, midDiameter, k)
        curW = d
        curH = d
        curRadius = d / 2f
    } else {
        val k = ((progress - circleSplit) / (1f - circleSplit)).coerceIn(0f, 1f)
        curW = lerp(midDiameter, screenW, k)
        curH = lerp(midDiameter, screenH, k)
        val r = lerp(midDiameter / 2f, endCornerPx, k)
        curRadius = if (progress >= 0.999f) 0f else r.coerceAtMost(min(curW, curH) / 2f)
    }

    val centerT = 1f - (1f - progress) * (1f - progress)
    val curCx = lerp(btnCx, screenW / 2f, centerT)
    val curCy = lerp(btnCy, screenH / 2f, centerT)
    val curLeft = curCx - curW / 2f
    val curTop = curCy - curH / 2f
    val settled = progress >= 0.999f

    val bgColor = lerpColor(Color.White, GuideSheetTop, (progress / 0.45f).coerceIn(0f, 1f))
    val containerRadiusDp = with(density) { curRadius.toDp() }
    val containerShape = when {
        settled -> null
        progress <= circleSplit -> CircleShape
        else -> ContinuousRoundedRectangle(containerRadiusDp)
    }
    val shadowShape = when {
        settled -> null
        progress <= circleSplit -> CircleShape
        else -> RoundedCornerShape(containerRadiusDp)
    }

    val arrowAlpha = (1f - (progress / 0.24f).coerceIn(0f, 1f))
    val contentAlpha = if (closing) {
        ((progress - 0.24f) / 0.26f).coerceIn(0f, 1f)
    } else {
        ((progress - 0.26f) / 0.30f).coerceIn(0f, 1f)
    }
    val contentScale = (curW / screenW).coerceIn(0.72f, 1f)
    val contentBlurPx = with(density) {
        (7.dp.toPx() * (1f - ((progress - 0.26f) / 0.42f).coerceIn(0f, 1f))).coerceAtLeast(0f)
    }

    // 阴影独立使用原生形状，避免 HWUI 将 Generic 路径阴影绘制成八边形
    if (!settled && shadowShape != null) {
        val rimAlpha = (1f - progress * 1.2f).coerceIn(0f, 1f)
        if (rimAlpha > 0.01f) {
            Box(
                Modifier
                    .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                    .size(with(density) { curW.toDp() }, with(density) { curH.toDp() })
                    .shadow(
                        elevation = (18f * rimAlpha).dp,
                        shape = shadowShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.12f * rimAlpha),
                        spotColor = Color.Black.copy(alpha = 0.16f * rimAlpha),
                    ),
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (settled) {
                    Modifier.background(Brush.verticalGradient(listOf(GuideSheetTop, GuideSheetBottom)))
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
                                color = bgColor,
                                topLeft = Offset(curLeft, curTop),
                                size = Size(curW, curH),
                            )
                            this@drawWithContent.drawContent()
                        }
                    }
                },
            ),
    ) {
        // 安静瓷白背景上的微弱顶部天光（不抢卡片焦点）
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
                        renderEffect = if (blurSupported && contentBlurPx > 0.35f) {
                            BlurEffect(null, contentBlurPx, contentBlurPx, TileMode.Decal)
                        } else {
                            null
                        }
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(GuideSheetTop, GuideSheetBottom)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GuideOrbBlue.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.06f),
                        radius = size.width * 0.90f,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.06f),
                    radius = size.width * 0.90f,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // 顶栏：仅保留与 App 完全一致的返回圆钮（锁浅色主题），去掉顶部步骤点
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionLocalProvider(
                        LocalColorMode provides 1,
                        LocalTopBarMaterialAlpha provides 1f,
                    ) {
                        IOS26BackButton(onClick = onBack)
                    }
                }

                // 中央步骤内容区：参考课程表的「纵深模糊 + 缩放 + 淡入淡出」一镜到底切换
                GuideDepthStepHost(
                    step = step,
                    blurSupported = blurSupported,
                    materialChoice = materialChoice,
                    onSelectMaterial = onSelectMaterial,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )

                // 底部全宽胶囊主按钮
                val btnInteraction = remember { MutableInteractionSource() }
                val btnPressed by btnInteraction.collectIsPressedAsState()
                val btnScale by animateFloatAsState(
                    targetValue = if (btnPressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 520f),
                    label = "guidePrimaryBtnScale",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 8.dp, bottom = 24.dp)
                        .height(54.dp)
                        .graphicsLayer {
                            scaleX = btnScale
                            scaleY = btnScale
                        }
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(27.dp),
                            clip = false,
                            ambientColor = GuideAccent.copy(alpha = 0.24f),
                            spotColor = GuideAccent.copy(alpha = 0.30f),
                        )
                        .clip(ContinuousCapsule())
                        .background(
                            Brush.horizontalGradient(
                                listOf(GuideAccent, Color(0xFF3982FF)),
                            ),
                        )
                        .clickable(
                            interactionSource = btnInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onNext,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (step < SETUP_STEP_COUNT - 1) "下一步" else "开始使用",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp,
                    )
                }
            }
        }
    }

    // 源按钮箭头图标在展开前 24% 平滑淡出并轻微放大，与底栏按钮无缝衔接
    if (!settled && arrowAlpha > 0.01f) {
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
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = GuideAccent,
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer {
                        alpha = arrowAlpha
                        val s = lerp(1f, 1.32f, 1f - arrowAlpha)
                        scaleX = s
                        scaleY = s
                    },
            )
        }
    }
}

/**
 * 步骤切换宿主：
 * - **第 2 页（解析）⇄ 第 3 页（历史）**：两页共用同一张居中白卡，走「抬起 + 3D 翻面 + 扫光 + 高度平滑过渡」
 *   （90° 侧身瞬间无缝换面，无双影叠图），下方标签与标题同步做错峰景深上浮；
 * - **第 3 页（历史）⇄ 第 4 页（材质）**：历史大卡向景深柔焦收束，四张材质卡从中心带轻微俯仰展开落位；
 * - 返回时全部对称倒放。
 */
@Composable
private fun GuideDepthStepHost(
    step: Int,
    blurSupported: Boolean,
    materialChoice: GlassMaterialLevel,
    onSelectMaterial: (GlassMaterialLevel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val maxBlurPx = remember(density) { with(density) { STEP_MORPH_MAX_BLUR_DP.dp.toPx() } }

    var shownStep by remember { mutableIntStateOf(step) }
    var fromStep by remember { mutableIntStateOf(-1) }
    var forward by remember { mutableStateOf(true) }
    val transition = remember { Animatable(1f) }

    val isCardFlipTransition = fromStep >= 0 &&
        ((fromStep == 0 && shownStep == 1) || (fromStep == 1 && shownStep == 0))

    LaunchedEffect(step) {
        if (step == shownStep) return@LaunchedEffect
        forward = step > shownStep
        fromStep = shownStep
        shownStep = step
        val duration = if ((fromStep == 0 && shownStep == 1) || (fromStep == 1 && shownStep == 0)) {
            CARD_FLIP_MILLIS
        } else {
            STEP_MORPH_MILLIS
        }
        val easing = if ((fromStep == 0 && shownStep == 1) || (fromStep == 1 && shownStep == 0)) {
            CardFlipEasing
        } else {
            StepMorphEasing
        }
        transition.snapTo(0f)
        transition.animateTo(1f, tween(duration, easing = easing))
        fromStep = -1
    }

    Box(modifier = modifier) {
        if (isCardFlipTransition) {
            GuideFlipFeatureTransition(
                fromStep = fromStep,
                toStep = shownStep,
                forward = forward,
                progress = { transition.value.coerceIn(0f, 1f) },
                blurSupported = blurSupported,
                maxBlurPx = maxBlurPx,
            )
            return@Box
        }

        if (fromStep >= 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = transition.value.coerceIn(0f, 1f)
                        val targetScale = if (forward) 0.88f else 1.06f
                        val s = lerp(1f, targetScale, p)
                        scaleX = s
                        scaleY = s
                        alpha = (1f - p * 1.25f).coerceIn(0f, 1f)
                        translationY = if (forward) -p * 22.dp.toPx() else p * 18.dp.toPx()
                        val blur = maxBlurPx * p
                        renderEffect = if (blurSupported && blur > 0.35f) {
                            BlurEffect(null, blur, blur, TileMode.Decal)
                        } else {
                            null
                        }
                    },
            ) {
                GuideStepBody(
                    step = fromStep,
                    materialChoice = materialChoice,
                    onSelectMaterial = {},
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = transition.value.coerceIn(0f, 1f)
                    val startScale = if (forward) 1.05f else 0.88f
                    val s = if (fromStep >= 0) lerp(startScale, 1f, p) else 1f
                    scaleX = s
                    scaleY = s
                    alpha = if (fromStep >= 0) (p * 1.2f).coerceIn(0f, 1f) else 1f
                    translationY = if (fromStep >= 0) (1f - p) * (if (forward) 20.dp.toPx() else -16.dp.toPx()) else 0f
                    val blur = if (fromStep >= 0) maxBlurPx * (1f - p) else 0f
                    renderEffect = if (blurSupported && blur > 0.35f) {
                        BlurEffect(null, blur, blur, TileMode.Decal)
                    } else {
                        null
                    }
                },
        ) {
            GuideStepBody(
                step = shownStep,
                materialChoice = materialChoice,
                onSelectMaterial = onSelectMaterial,
            )
        }
    }
}

private data class FeatureStepMeta(
    val imageRes: Int,
    val aspect: Float,
    val badgeLeft: String,
    val badgeRight: String,
    val title: String,
    val subtitle: String,
)

private fun featureMetaFor(step: Int): FeatureStepMeta = if (step == 0) {
    FeatureStepMeta(
        imageRes = R.drawable.guide_parse,
        aspect = 1.28f,
        badgeLeft = "无水印原画",
        badgeRight = "实况照片直存",
        title = "粘贴链接，即刻解析",
        subtitle = "自动识别抖音、小红书、B站与微博\n一键保存高清视频与图集到相册",
    )
} else {
    FeatureStepMeta(
        imageRes = R.drawable.guide_history,
        aspect = 1.62f,
        badgeLeft = "按平台筛选",
        badgeRight = "收藏与重下",
        title = "随时回看历史记录",
        subtitle = "解析结果自动归档整理\n想找的链接随时回来再次下载",
    )
}

/** 第 2 页 ⇄ 第 3 页专属：共享白卡 3D 弧形抬起翻面 + 玻璃高光扫掠 + 文案错峰景深交接。 */
@Composable
private fun GuideFlipFeatureTransition(
    fromStep: Int,
    toStep: Int,
    forward: Boolean,
    progress: () -> Float,
    blurSupported: Boolean,
    maxBlurPx: Float,
) {
    val fromMeta = featureMetaFor(fromStep)
    val toMeta = featureMetaFor(toStep)
    val density = LocalDensity.current

    val p = progress()
    val showTarget = p >= 0.5f
    val arcLift = sin(p * PI.toFloat()) // 0 -> 1 -> 0
    val dir = if (forward) 1f else -1f

    // 卡片 0..90° 转出、90..180° 转入；配合轻微抬起放大与弧线侧摆，像手把卡片翻过面来
    val rotY = if (!showTarget) {
        dir * lerp(0f, -90f, p * 2f)
    } else {
        dir * lerp(90f, 0f, (p - 0.5f) * 2f)
    }
    val liftScale = 1f + 0.085f * arcLift
    val sideShiftPx = with(density) { (18.dp.toPx() * arcLift * -dir) }
    val riseShiftPx = with(density) { (-16.dp.toPx() * arcLift) }
    val curAspect = lerp(fromMeta.aspect, toMeta.aspect, p)
    val activeMeta = if (showTarget) toMeta else fromMeta

    // 扫光：随翻面在中段快速掠过卡片表面
    val sheenPos = lerp(-0.3f, 1.3f, p)
    val sheenAlpha = 0.28f * arcLift

    // 文案前半段模糊沉下退场，后半段清晰上浮落位
    val textOutT = smoothProgress(p, 0.0f, 0.42f)
    val textInT = easeOutQuart(smoothProgress(p, 0.44f, 1.0f))
    val textMeta = if (p < 0.44f) fromMeta else toMeta
    val textAlpha = if (p < 0.44f) 1f - textOutT else textInT
    val textOffsetY = if (p < 0.44f) {
        with(density) { 12.dp.toPx() * textOutT }
    } else {
        with(density) { 20.dp.toPx() * (1f - textInT) }
    }
    val textBlur = if (p < 0.44f) maxBlurPx * 0.6f * textOutT else maxBlurPx * 0.6f * (1f - textInT)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 共享 3D 翻面预览卡
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(curAspect)
                .graphicsLayer {
                    cameraDistance = 12f * density.density
                    rotationY = rotY
                    rotationZ = -2.2f * arcLift * dir
                    scaleX = liftScale
                    scaleY = liftScale
                    translationX = sideShiftPx
                    translationY = riseShiftPx
                }
                .shadow(
                    elevation = (14f + 22f * arcLift).dp,
                    shape = RoundedCornerShape(28.dp),
                    clip = false,
                    ambientColor = Color(0xFF28427A).copy(alpha = 0.10f + 0.08f * arcLift),
                    spotColor = Color(0xFF28427A).copy(alpha = 0.14f + 0.12f * arcLift),
                )
                .clip(ContinuousRoundedRectangle(28.dp))
                .background(Color.White)
                .border(0.75.dp, Color.White, ContinuousRoundedRectangle(28.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(activeMeta.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(ContinuousRoundedRectangle(20.dp)),
            )

            // 动态斜向高光扫掠
            if (sheenAlpha > 0.01f) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(ContinuousRoundedRectangle(20.dp)),
                ) {
                    val x = sheenPos * size.width
                    val band = size.width * 0.42f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = sheenAlpha),
                                Color.Transparent,
                            ),
                            start = Offset(x - band, 0f),
                            end = Offset(x + band, size.height),
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // 错峰交接的标签 + 标题 + 副标题
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = textAlpha
                translationY = textOffsetY
                val s = if (p < 0.44f) lerp(1f, 0.96f, textOutT) else lerp(0.96f, 1f, textInT)
                scaleX = s
                scaleY = s
                renderEffect = if (blurSupported && textBlur > 0.35f) {
                    BlurEffect(null, textBlur, textBlur, TileMode.Decal)
                } else {
                    null
                }
            },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuideChip(textMeta.badgeLeft)
                GuideChip(textMeta.badgeRight)
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = textMeta.title,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = GuideInk,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = textMeta.subtitle,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = GuideMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun GuideStepBody(
    step: Int,
    materialChoice: GlassMaterialLevel,
    onSelectMaterial: (GlassMaterialLevel) -> Unit,
) {
    when (step) {
        0 -> GuideFeatureStep(
            imageRes = R.drawable.guide_parse,
            badgeLeft = "无水印原画",
            badgeRight = "实况照片直存",
            title = "粘贴链接，即刻解析",
            subtitle = "自动识别抖音、小红书、B站与微博\n一键保存高清视频与图集到相册",
        )

        1 -> GuideFeatureStep(
            imageRes = R.drawable.guide_history,
            badgeLeft = "按平台筛选",
            badgeRight = "收藏与重下",
            title = "随时回看历史记录",
            subtitle = "解析结果自动归档整理\n想找的链接随时回来再次下载",
        )

        else -> GuideMaterialStep(
            selected = materialChoice,
            onSelect = onSelectMaterial,
        )
    }
}

/** 步骤 1 / 2：纯净 G2 白卡片承载实机预览图 + 双特性标签 + 清晰标题说明。 */
@Composable
private fun GuideFeatureStep(
    imageRes: Int,
    badgeLeft: String,
    badgeRight: String,
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (imageRes == R.drawable.guide_parse) 1.28f else 1.62f)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(28.dp),
                    clip = false,
                    ambientColor = Color(0xFF28427A).copy(alpha = 0.08f),
                    spotColor = Color(0xFF28427A).copy(alpha = 0.12f),
                )
                .clip(ContinuousRoundedRectangle(28.dp))
                .background(Color.White)
                .border(0.75.dp, Color.White, ContinuousRoundedRectangle(28.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(ContinuousRoundedRectangle(20.dp)),
            )
        }

        Spacer(Modifier.height(28.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideChip(badgeLeft)
            GuideChip(badgeRight)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = title,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            color = GuideInk,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = subtitle,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = GuideMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GuideChip(label: String) {
    Box(
        modifier = Modifier
            .background(GuideAccentSoft, ContinuousCapsule())
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = GuideAccent,
        )
    }
}

private data class GuideMaterialOption(
    val level: GlassMaterialLevel,
    val title: String,
    val desc: String,
    val previewRes: Int,
)

private val MaterialOptions = listOf(
    GuideMaterialOption(
        level = GlassMaterialLevel.SOFT,
        title = "柔光",
        desc = "柔和折射 · 通透自然",
        previewRes = R.drawable.guide_material_soft,
    ),
    GuideMaterialOption(
        level = GlassMaterialLevel.LIQUID,
        title = "液态",
        desc = "高光边缘 · 灵动晶莹",
        previewRes = R.drawable.guide_material_liquid,
    ),
    GuideMaterialOption(
        level = GlassMaterialLevel.FROSTED,
        title = "磨砂",
        desc = "细腻雾面 · 安静沉稳",
        previewRes = R.drawable.guide_material_frosted,
    ),
    GuideMaterialOption(
        level = GlassMaterialLevel.NONE,
        title = "无材质",
        desc = "纯净实色 · 省电轻快",
        previewRes = R.drawable.guide_material_none,
    ),
)

/** 步骤 3：四档界面材质选择（统一 G2 卡片容器 + 实时生效 + 清晰选中勾）。 */
@Composable
private fun GuideMaterialStep(
    selected: GlassMaterialLevel,
    onSelect: (GlassMaterialLevel) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "选一套界面材质",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            color = GuideInk,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "点一下实时生效，之后在设置里随时可换",
            fontSize = 13.5.sp,
            color = GuideMuted,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MaterialOptions.forEachIndexed { idx, option ->
                val isSelected = option.level == selected
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.982f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 480f),
                    label = "materialCardScale",
                )
                // 进入材质页时四张卡片带轻微俯仰从中心依次展开落位
                val enterAnim = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    enterAnim.animateTo(
                        1f,
                        tween(440, delayMillis = idx * 55, easing = StepMorphEasing),
                    )
                }
                val shape = ContinuousRoundedRectangle(20.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val ep = enterAnim.value
                            cameraDistance = 12f * this.density
                            scaleX = scale * lerp(0.90f, 1f, ep)
                            scaleY = scale * lerp(0.90f, 1f, ep)
                            rotationX = (1f - ep) * 10f
                            alpha = ep
                            translationY = (1f - ep) * 26.dp.toPx()
                        }
                        .shadow(
                            elevation = if (isSelected) 10.dp else 3.dp,
                            shape = RoundedCornerShape(20.dp),
                            clip = false,
                            ambientColor = if (isSelected) GuideAccent.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.04f),
                            spotColor = if (isSelected) GuideAccent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.06f),
                        )
                        .clip(shape)
                        .background(Color.White)
                        .border(
                            width = if (isSelected) 1.8.dp else 0.75.dp,
                            color = if (isSelected) GuideAccent else GuideHairline,
                            shape = shape,
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.RadioButton,
                            onClick = { onSelect(option.level) },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    GuideMaterialBarPreview(
                        level = option.level,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .clip(ContinuousRoundedRectangle(14.dp)),
                    )

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) GuideAccent else GuideInk,
                            )
                            Text(
                                text = option.desc,
                                fontSize = 12.sp,
                                color = GuideMuted,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) GuideAccent else Color.Transparent)
                                .border(
                                    width = if (isSelected) 0.dp else 1.5.dp,
                                    color = if (isSelected) Color.Transparent else GuideInk.copy(alpha = 0.22f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "已选中",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

/**
 * 实时绘制的新版双页签（首页 / 工具箱）+ 右侧独立圆形「设置」按钮材质预览，
 * 取代旧版 3 页签静态截图：清晰展示柔光 / 液态 / 磨砂 / 无材质四档质感差异。
 */
@Composable
private fun GuideMaterialBarPreview(
    level: GlassMaterialLevel,
    modifier: Modifier = Modifier,
) {
    val barHeight = 46.dp
    val capsuleFill = when (level) {
        GlassMaterialLevel.SOFT -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.44f)),
        )
        GlassMaterialLevel.LIQUID -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.16f)),
        )
        GlassMaterialLevel.FROSTED -> Brush.verticalGradient(
            listOf(Color(0xFFF6F7FB).copy(alpha = 0.84f), Color(0xFFEDF0F7).copy(alpha = 0.74f)),
        )
        GlassMaterialLevel.NONE -> Brush.verticalGradient(
            listOf(Color.White, Color.White),
        )
    }
    val rimBrush = when (level) {
        GlassMaterialLevel.SOFT -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.34f)),
        )
        GlassMaterialLevel.LIQUID -> Brush.sweepGradient(
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFF7FD9FF).copy(alpha = 0.82f),
                Color.White.copy(alpha = 0.65f),
                Color(0xFFFFA8DC).copy(alpha = 0.78f),
                Color(0xFFFFE59B).copy(alpha = 0.62f),
                Color.White.copy(alpha = 0.95f),
            ),
        )
        GlassMaterialLevel.FROSTED -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.65f), Color.Black.copy(alpha = 0.06f)),
        )
        GlassMaterialLevel.NONE -> Brush.verticalGradient(
            listOf(Color.Black.copy(alpha = 0.06f), Color.Black.copy(alpha = 0.06f)),
        )
    }
    val rimWidth = if (level == GlassMaterialLevel.LIQUID) 1.3.dp else 0.85.dp
    val activePillBg = when (level) {
        GlassMaterialLevel.SOFT -> Color.White.copy(alpha = 0.56f)
        GlassMaterialLevel.LIQUID -> Color.White.copy(alpha = 0.38f)
        GlassMaterialLevel.FROSTED -> Color.White.copy(alpha = 0.82f)
        GlassMaterialLevel.NONE -> Color(0xFFEBEEF4)
    }
    val iconColor = Color(0xFF1D2330).copy(alpha = if (level == GlassMaterialLevel.LIQUID) 0.92f else 0.82f)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        // 彩光衬底：无材质档保持纯净浅灰，其余三档用柔粉天蓝极光凸显折射与雾化差异
        Canvas(Modifier.fillMaxSize()) {
            if (level == GlassMaterialLevel.NONE) {
                drawRect(Color(0xFFF3F5F8))
            } else {
                drawRect(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFCDE4FF), Color(0xFFFFCBE7), Color(0xFFC8C7FA)),
                    ),
                )
                val blurBoost = if (level == GlassMaterialLevel.FROSTED) 0.25f else 0.45f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF9BD2).copy(alpha = blurBoost), Color.Transparent),
                        center = Offset(size.width * 0.42f, size.height * 0.35f),
                        radius = size.width * 0.42f,
                    ),
                    center = Offset(size.width * 0.42f, size.height * 0.35f),
                    radius = size.width * 0.42f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7CB9FF).copy(alpha = blurBoost), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.65f),
                        radius = size.width * 0.38f,
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.65f),
                    radius = size.width * 0.38f,
                )
            }
        }

        // 新版双页签胶囊（首页 / 工具箱）+ 右侧独立圆形设置按钮
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .width(152.dp)
                    .height(barHeight)
                    .clip(ContinuousCapsule)
                    .background(capsuleFill, ContinuousCapsule)
                    .border(rimWidth, rimBrush, ContinuousCapsule)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 选中态「首页」
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(ContinuousCapsule)
                        .background(activePillBg, ContinuousCapsule)
                        .then(
                            if (level == GlassMaterialLevel.LIQUID) {
                                Modifier.border(
                                    1.dp,
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.95f), Color(0xFF88DAFF).copy(alpha = 0.55f)),
                                    ),
                                    ContinuousCapsule,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
                    Text("首页", fontSize = 9.5.sp, fontWeight = FontWeight.Medium, color = iconColor, lineHeight = 10.sp)
                }
                // 未选中态「工具箱」
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = iconColor.copy(alpha = 0.68f), modifier = Modifier.size(15.dp))
                    Text("工具箱", fontSize = 9.5.sp, fontWeight = FontWeight.Medium, color = iconColor.copy(alpha = 0.68f), lineHeight = 10.sp)
                }
            }

            // 右侧独立圆形设置按钮
            Box(
                modifier = Modifier
                    .size(barHeight)
                    .clip(CircleShape)
                    .background(capsuleFill, CircleShape)
                    .border(rimWidth, rimBrush, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
        }
    }
}

private fun smoothProgress(clock: Float, start: Float, end: Float): Float =
    ((clock - start) / (end - start)).coerceIn(0f, 1f)

private fun easeOutQuad(t: Float): Float = 1f - (1f - t) * (1f - t)

private fun easeOutQuart(t: Float): Float {
    val inv = 1f - t
    return 1f - inv * inv * inv * inv
}
