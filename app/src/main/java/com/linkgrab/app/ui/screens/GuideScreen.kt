package com.linkgrab.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.R
import com.linkgrab.app.ui.theme.iosBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private val AuroraPurple = Color(0xFF9698E7)
private val AuroraPink = Color(0xFFEEC1DD)
private val AuroraLavender = Color(0xFFD1D0EF)
private val AuroraBase = Color(0xFFFCF8FB)

/** 引导页文字主色：背景是浅色弥散渐变，白字读不清，改用深靛蓝（同课程表）。 */
private val GuideInk = Color(0xFF38325E)

/**
 * 收尾缩放的曲线：阻尼 0.65、角频率 10.5 的欠阻尼阶跃响应。
 * 缩小到 0.8 时会轻微过冲再落定，比线性收进去有「被推回去」的手感。
 */
private val FinishSpringEasing = Easing { f ->
    if (f <= 0f) {
        0f
    } else if (f >= 1f) {
        1f
    } else {
        val damping = 0.65f
        val omega = 10.5f
        val omegaD = omega * sqrt(1f - damping * damping)
        val envelope = exp((-damping * omega * f).toDouble()).toFloat()
        1f - envelope * (cos(omegaD * f) + damping / sqrt(1f - damping * damping) * sin(omegaD * f))
    }
}

/** 收尾淡出的曲线：正弦缓出，开头就走、不拖尾。 */
private val FinishFadeEasing = Easing { f -> sin(f * PI.toFloat() / 2f) }

/** 形变展开：四次方缓出，起步快、后段收得稳。 */
private val MorphOpenEasing = Easing { f ->
    val i = 1f - f
    1f - i * i * i * i
}

/** 形变位移比缩放更陡一点，页面先到位、再收圆角。 */
private val MorphTransEasing = Easing { f ->
    val i = 1f - f
    1f - i * i * i * i * i
}

/** 圆形按钮的可见直径（morph 的源矩形边长）。 */
private val ButtonSize = 78.dp

/** 按钮 → 整页的展开时长。 */
private const val MORPH_OPEN_MILLIS = 580

/** 形变位移单独一条时长（比缩放短一点）。 */
private const val MORPH_TRANS_MILLIS = 520

/** 卡片翻面时长。 */
private const val FLIP_MILLIS = 520

/** 下层页被压到后面时的缩小比例。 */
private const val BACKGROUND_SHRINK = 0.9f

/** 下层页被压到后面时的模糊（dp）。 */
private const val BACKGROUND_BLUR_DP = 12f

/** 展开过程中的压暗峰值。 */
private const val MORPH_DIM = 0.5f

/** 翻面过程中背景的压暗峰值。 */
private const val FLIP_DIM = 0.5f

/** 翻面的透视强度（相对屏宽）。 */
private const val FLIP_CAMERA_RATIO = 0.1f

/** 卡片圆角（dp），与内容卡一致。 */
private const val FLIP_CARD_CORNER_DP = 26f

/** 翻面时卡片横向「U 型侧摆」幅度（相对卡片宽度）。 */
private const val FLIP_DIP_RATIO = 0.25f

/** 历史页 → 材质页：面板从屏幕下方上来的起始位移（相对屏高）。 */
private const val PANEL_TRAVEL = 0.58f

/** 面板上升时的初始后仰角度（度），落定归零。 */
private const val PANEL_TILT = 6f

/** 面板顶部的圆角（dp）：上升途中是圆角，落定收平。 */
private const val PANEL_CORNER_DP = 44f

/** 面板压在历史页上时，历史页的模糊（dp）。 */
private const val PANEL_BACKDROP_BLUR_DP = 7f

/** 内容淡入在形变 40% 处结束。 */
private const val CONTENT_FADE_END = 0.4f

/** 形变铺满后的圆角（dp）。全程保持圆角，收成直角那一下很硬。 */
private const val MORPH_END_CORNER_DP = 36f

/**
 * 回程末尾整层淡出的起点：圆缩到按钮大小时直接卸载，会「啪」地换成白色按钮，
 * 淡一下把这个交接抹平。
 */
private const val MORPH_TAIL_FADE = 0.045f

/** 收尾时长：整层缩到 0.8、模糊、淡出，露出主界面。 */
private const val FINISH_MILLIS = 360

/** 收尾时整体缩小的比例。 */
private const val FINISH_SHRINK = 0.2f

/** 收尾时的最大模糊（dp）。 */
private const val FINISH_BLUR_DP = 8f

/** 内容透明度：40% 进度时完全上屏。 */
private fun morphFade(p: Float): Float = (p / CONTENT_FADE_END).coerceIn(0f, 1f)

/** 展开相位：smoothstep。卡片宽高、圆角、中心位移都读它，三者始终咬合。 */
private fun flipGrow(p: Float): Float {
    val t = p.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * 引导页（四页），转场照课程表的引导流程：
 *
 * 0) 欢迎：弥散渐变 + 大数字「4」+ LinkGrab，底部一颗白色圆形按钮；
 * 1) 解析：点按钮后整页**从这颗按钮长出来**——前 40% 是一个从小长到大的正圆，
 *    40% 之后圆展开成铺满全屏的圆角矩形（不是从头就是矩形）；
 * 2) 历史：点下一页时，解析页缩到 0.9、变模糊、压暗当背景，那张截图卡片被「拎起来」
 *    沿 U 型轨迹摆出去、边翻边长成整页，落到历史页；
 * 3) 材质：历史页在背后糊掉，材质面板带顶部圆角从屏幕下方翻上来，落定收平；
 *    四档各配一张按压态底栏实拍，选中即写进设置，下面就是主界面。
 *
 * 末页对勾 → 整层缩到 0.8、模糊 8dp、淡出，主界面在下面同步弹进来。
 */
@Composable
fun GuideScreen(
    initialMaterial: GlassMaterialLevel = GlassMaterialLevel.SOFT,
    onMaterialSelected: (GlassMaterialLevel) -> Unit = {},
    onFinishStart: () -> Unit = {},
    onFinished: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var page by remember { mutableIntStateOf(0) }

    // 材质页当前选中的档位（点了立刻生效，主界面就在这层下面）
    var materialChoice by remember { mutableStateOf(initialMaterial) }

    // 欢迎页 → 解析页：形变进度（裁切 / 缩放共一条，位移另算一条）
    val morphP = remember { Animatable(0f) }
    val morphTy = remember { Animatable(0f) }

    // 解析页 → 历史页：卡片翻面
    val flipP = remember { Animatable(0f) }

    // 历史页 → 材质页：面板上浮
    val panelP = remember { Animatable(0f) }

    // 源矩形：按点击那一刻的屏幕坐标取，避开图层缩放的干扰
    var arrowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var parseCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var buttonRect by remember { mutableStateOf(Rect.Zero) }
    var flipCard by remember { mutableStateOf(Rect.Zero) }

    val morphBlurPx = with(density) { BACKGROUND_BLUR_DP.dp.toPx() }

    val morphSettled by remember { derivedStateOf { morphP.value >= 0.999f } }
    val flipStarted by remember { derivedStateOf { flipP.value > 0.001f } }
    val flipSettled by remember { derivedStateOf { flipP.value >= 0.999f } }

    // 翻面是不是在往回走。回程不再让原卡片跟着淡入——飞回来的那张卡在落定前
    // 一直比原卡偏一点，两张一起显示就是「图片下面还有一张」。
    var flipReversing by remember { mutableStateOf(false) }

    // ---- 预热：欢迎页停留时把后两页在真实尺寸上画一帧（几乎全透明） ----
    // 位图解码、字体排版、裁切路径、模糊着色器都会在这一帧里初始化，
    // 点「下一步」的第一帧就不会卡一下。
    var warming by remember { mutableStateOf(false) }
    var warmCard by remember { mutableStateOf(Rect.Zero) }

    // ---- 首页入场：背景淡入 → 大数字弹性放大 → 文案上浮（错峰） ----
    val bgAlpha = remember { Animatable(0f) }
    val bigScale = remember { Animatable(0.35f) }
    val bigAlpha = remember { Animatable(0f) }
    val titleProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { bgAlpha.animateTo(1f, tween(550)) }
        delay(180)
        launch { bigAlpha.animateTo(1f, tween(350)) }
        bigScale.animateTo(
            1f,
            spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        )
    }
    LaunchedEffect(Unit) {
        delay(420)
        titleProgress.animateTo(1f, tween(520))
    }

    // 等欢迎页入场稳定后再预热，别和入场动画抢帧
    LaunchedEffect(Unit) {
        delay(700)
        if (page == 0) {
            val c = arrowCoords?.takeIf { it.isAttached }?.boundsInRoot() ?: Rect.Zero
            if (c.width > 1f) {
                warmCard = c
                warming = true
                delay(140)
                warming = false
            }
        }
    }

    // ---- 收尾：整层缩到 0.8 + 模糊 8dp + 淡出，下面的主界面同时弹进来 ----
    var finishing by remember { mutableStateOf(false) }
    val finishScale by animateFloatAsState(
        targetValue = if (finishing) 1f else 0f,
        animationSpec = tween(FINISH_MILLIS, easing = FinishSpringEasing),
        label = "guideFinishScale",
    )
    val finishAlpha by animateFloatAsState(
        targetValue = if (finishing) 1f else 0f,
        animationSpec = tween(FINISH_MILLIS, easing = FinishFadeEasing),
        label = "guideFinishAlpha",
    )
    val finishBlurPx = with(density) { FINISH_BLUR_DP.dp.toPx() }
    LaunchedEffect(finishing) {
        if (finishing) {
            delay(FINISH_MILLIS.toLong())
            onFinished()
        }
    }

    // 翻页途中不接受新的翻页：两条动画同时跑会把 progress 从中间拽回去
    var navigating by remember { mutableStateOf(false) }

    fun goNext() {
        if (finishing || navigating) return
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        when (page) {
            0 -> {
                // 源矩形取点击这一刻的坐标：此时页面没有任何缩放/位移
                buttonRect = arrowCoords
                    ?.takeIf { it.isAttached }
                    ?.boundsInRoot()
                    ?: Rect.Zero
                page = 1
                navigating = true
                scope.launch {
                    morphP.snapTo(0f)
                    morphTy.snapTo(0f)
                    val a = launch {
                        morphP.animateTo(1f, tween(MORPH_OPEN_MILLIS, easing = MorphOpenEasing))
                    }
                    val b = launch {
                        morphTy.animateTo(1f, tween(MORPH_TRANS_MILLIS, easing = MorphTransEasing))
                    }
                    a.join()
                    b.join()
                    navigating = false
                }
            }

            1 -> {
                flipCard = parseCoords
                    ?.takeIf { it.isAttached }
                    ?.boundsInRoot()
                    ?: Rect.Zero
                page = 2
                flipReversing = false
                navigating = true
                scope.launch {
                    flipP.snapTo(0f)
                    flipP.animateTo(1f, tween(FLIP_MILLIS, easing = FastOutSlowInEasing))
                    navigating = false
                }
            }

            2 -> {
                page = 3
                navigating = true
                scope.launch {
                    panelP.snapTo(0f)
                    // 弹簧落位，阻尼临界：面板「扑」上来停住，不回弹（项目动画规范）
                    panelP.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                    navigating = false
                }
            }

            else -> {
                // 先让主界面开始弹入，再把自己收进屏幕里
                onFinishStart()
                finishing = true
            }
        }
    }

    /**
     * 返回上一页：把去程那条动画倒着播一遍。
     *
     * 翻面回退时页面状态（[page]）先不动，让 [FlipLayer] 自己从整页缩回卡片；
     * 落定那一刻背面已经换回正面，与解析页上那张卡完全重合，此时再切页不会跳。
     */
    fun goBack() {
        if (finishing || navigating) return
        if (page == 0) return
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        navigating = true
        when (page) {
            3 -> {
                // 面板落回屏幕外，落定那一刻再切页：此时它已经完全不在了，切页不跳
                scope.launch {
                    panelP.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    page = 2
                    navigating = false
                }
            }

            2 -> {
                flipReversing = true
                scope.launch {
                    flipP.animateTo(0f, tween(FLIP_MILLIS, easing = FastOutSlowInEasing))
                    page = 1
                    flipReversing = false
                    navigating = false
                }
            }

            else -> {
                scope.launch {
                    // 回程用对称曲线：去程那条「先快后慢」倒过来会一瞬塌掉、
                    // 再慢慢挪回按钮，读起来像卡住
                    val a = launch {
                        morphP.animateTo(0f, tween(MORPH_OPEN_MILLIS, easing = FastOutSlowInEasing))
                    }
                    val b = launch {
                        morphTy.animateTo(0f, tween(MORPH_TRANS_MILLIS, easing = FastOutSlowInEasing))
                    }
                    a.join()
                    b.join()
                    page = 0
                    navigating = false
                }
            }
        }
    }

    // 第二、三页支持返回上一页（系统返回手势 / 返回键）
    BackHandler(enabled = page > 0 && !finishing) { goBack() }

    // ---- 流动渐变：三个色团各自以不同周期缓慢游走（只在绘制阶段读，不触发重组） ----
    val aurora = rememberInfiniteTransition(label = "aurora")
    val t1 = aurora.animateFloat(
        0f, (2f * Math.PI).toFloat(),
        infiniteRepeatable(tween(13000, easing = LinearEasing), RepeatMode.Restart),
        label = "t1",
    )
    val t2 = aurora.animateFloat(
        0f, (2f * Math.PI).toFloat(),
        infiniteRepeatable(tween(19000, easing = LinearEasing), RepeatMode.Restart),
        label = "t2",
    )
    val t3 = aurora.animateFloat(
        0f, (2f * Math.PI).toFloat(),
        infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "t3",
    )

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        // 兜底底色：页面缩小 / 淡出时四角露出的仍是引导底色（跟着一起淡，露出主界面）。
        // 只有收尾真的缩小了才画——平时它被欢迎页整块盖住，白画一次全屏渐变。
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - finishAlpha }
                .drawBehind {
                    if (finishAlpha > 0.001f) drawAurora(t1.value, t2.value, t3.value)
                },
        )

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // 收尾：整层（背景、页面、按钮一起）缩到 0.8、模糊、淡出
                    val s = finishScale
                    val shrink = 1f - FINISH_SHRINK * s
                    scaleX = shrink
                    scaleY = shrink
                    alpha = 1f - finishAlpha
                    val r = finishBlurPx * s
                    renderEffect = if (r > 0.01f) {
                        BlurEffect(null, r, r, TileMode.Clamp)
                    } else {
                        null
                    }
                },
        ) {
            // ---- 欢迎页：常驻在底下，形变时缩到 0.9 并糊掉，当作背景 ----
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = morphP.value
                        val s = 1f + (BACKGROUND_SHRINK - 1f) * p
                        scaleX = s
                        scaleY = s
                        val r = morphBlurPx * p
                        renderEffect = if (r > 0.01f) {
                            BlurEffect(null, r, r, TileMode.Clamp)
                        } else {
                            null
                        }
                    }
                    // 形变铺满后就整块被解析页盖住了，此时别再画这一层：
                    // 全屏渐变 + 12dp 模糊是这条动画里最贵的一笔
                    .drawWithContent { if (morphP.value < 0.999f) drawContent() }
                    .drawBehind { drawAurora(t1.value, t2.value, t3.value) },
            ) {
                WelcomePage(
                    bigScale = bigScale.value,
                    bigAlpha = bigAlpha.value,
                    footerProgress = titleProgress.value,
                    arrowAlpha = if (page >= 1) 0f else 1f,
                    onButtonCoords = { arrowCoords = it },
                    onNext = { goNext() },
                )
            }

            // ---- 预热层：用 0.4% 的不透明度把后两页按真实尺寸画一帧 ----
            // 位图解码、字体排版、裁切路径、模糊着色器都会在这一帧里建好，
            // 点「下一步」时第一帧就不会卡一下。只在欢迎页停留时跑，用户看不见。
            if (warming && page == 0 && warmCard.width > 1f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = 0.004f },
                ) {
                    MorphLayer(
                        card = warmCard,
                        screenW = screenW,
                        screenH = screenH,
                        morphP = { 0.62f },
                        morphTy = { 1f },
                        recede = { 0f },
                        blurPx = morphBlurPx,
                        t1 = { t1.value },
                        t2 = { t2.value },
                        t3 = { t3.value },
                    ) {
                        FeaturePage(
                            imageRes = R.drawable.guide_parse,
                            title = "这里可以进行解析",
                            subtitle = "图片、视频，粘贴链接就能保存",
                            enabled = false,
                            onNext = {},
                        )
                    }
                    FlipLayer(
                        progress = { 0.55f },
                        card = warmCard,
                        screenW = screenW,
                        screenH = screenH,
                        t1 = { t1.value },
                        t2 = { t2.value },
                        t3 = { t3.value },
                        front = { GuideImageCard(imageRes = R.drawable.guide_parse) },
                    ) {
                        FeaturePage(
                            imageRes = R.drawable.guide_history,
                            title = "这里可以看历史解析记录",
                            subtitle = "随时回看或再次下载已保存的内容",
                            enabled = false,
                            onNext = {},
                        )
                    }
                    // 材质页那四张实拍也要在这里解码一次，否则第 4 页第一帧会卡
                    Box(
                        Modifier
                            .size(1.dp)
                            .graphicsLayer { alpha = 0.004f },
                    ) {
                        materialOptions.forEach { (level, _) ->
                            Image(
                                painter = painterResource(materialPreviewRes(level)),
                                contentDescription = null,
                            )
                        }
                    }
                }
            }

            // ---- 解析页：住在形变层里，从按钮长成整页；翻面时退到后面当背景 ----
            if (page >= 1) {
                MorphLayer(
                    card = buttonRect,
                    screenW = screenW,
                    screenH = screenH,
                    morphP = { morphP.value },
                    morphTy = { morphTy.value },
                    recede = { if (page >= 2) flipP.value else 0f },
                    blurPx = morphBlurPx,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                ) {
                    FeaturePage(
                        imageRes = R.drawable.guide_parse,
                        title = "这里可以进行解析",
                        subtitle = "图片、视频，粘贴链接就能保存",
                        enabled = morphSettled && !flipStarted && !finishing,
                        onCardCoords = { parseCoords = it },
                        cardAlpha = {
                            if (flipReversing) {
                                0f
                            } else {
                                1f - (flipP.value / 0.18f).coerceIn(0f, 1f)
                            }
                        },
                        onNext = { goNext() },
                    )
                }
            }

            // ---- 历史页：从翻转的卡片背面转进来 ----
            if (page >= 2) {
                FlipLayer(
                    progress = { flipP.value },
                    card = flipCard,
                    screenW = screenW,
                    screenH = screenH,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                    recede = { if (page >= 3) panelP.value else 0f },
                    blurPx = with(density) { PANEL_BACKDROP_BLUR_DP.dp.toPx() },
                    front = {
                        GuideImageCard(imageRes = R.drawable.guide_parse)
                    },
                ) {
                    FeaturePage(
                        imageRes = R.drawable.guide_history,
                        title = "这里可以看历史解析记录",
                        subtitle = "随时回看或再次下载已保存的内容",
                        enabled = flipSettled && !finishing,
                        onNext = { goNext() },
                    )
                }
            }

            // ---- 材质页：面板带顶部圆角从屏幕下方翻上来，历史页在背后糊掉 ----
            if (page >= 3) {
                MaterialLayer(
                    progress = { panelP.value },
                    screenW = screenW,
                    screenH = screenH,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                ) {
                    MaterialPage(
                        selected = materialChoice,
                        enabled = panelP.value >= 0.999f && !finishing,
                        onSelect = { level ->
                            if (level != materialChoice) {
                                materialChoice = level
                                // 主界面就在这层下面，设置一写就换外观，收尾时已经是选好的样子
                                onMaterialSelected(level)
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            }
                        },
                        onNext = { goNext() },
                    )
                }
            }

            // ---- 源图快照：那颗圆形按钮跟着页面顶边走，边放大边淡出 ----
            if (page >= 1) {
                SourceButtonSnapshot(
                    card = buttonRect,
                    screenW = screenW,
                    screenH = screenH,
                    morphP = { morphP.value },
                    morphTy = { morphTy.value },
                )
            }
        }

    }
}

/**
 * 形变层：一页从 [card] 那块矩形长成整页。
 *
 * 几何照「卡片 ⇄ 全屏」那套：
 * 缩放比例从卡片占屏宽的比例长到 1，位移把卡片中心送到屏幕中心，裁切高度从卡片高长到整屏高。
 *
 * 裁切形状是这条动效的关键——**前 40% 一直是个正圆**（直径 = 页面当前可见高度，
 * 圆心在页面顶边中点），40% 之后圆才横向撑开、竖向长满、圆角收到直角。
 * 内容在 40% 时完全淡入，所以画面读起来是「圆里先透出内容，再把圆展开成整页」。
 *
 * @param recede 被下一页压下去的程度（0~1）：缩到 0.9 + 模糊，当翻面的背景
 */
@Composable
private fun MorphLayer(
    card: Rect,
    screenW: Float,
    screenH: Float,
    morphP: () -> Float,
    morphTy: () -> Float,
    recede: () -> Float,
    blurPx: Float,
    t1: () -> Float,
    t2: () -> Float,
    t3: () -> Float,
    content: @Composable () -> Unit,
) {
    val ratio = if (screenW > 0f) (card.width / screenW).coerceIn(0f, 0.9f) else 0f
    val cardH = card.height
    val endCornerPx = with(LocalDensity.current) { MORPH_END_CORNER_DP.dp.toPx() }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                // 回程末尾圆已经缩到按钮大小，直接卸载会闪一下，这里让它淡掉
                alpha = (morphP() / MORPH_TAIL_FADE).coerceIn(0f, 1f)
            }
            // 翻面落定后整层被下一页盖住，不再绘制（省一次全屏极光 + 模糊）
            .drawWithContent { if (recede() < 0.999f) drawContent() },
    ) {
        // 压暗下层（不参与缩放裁切）。铺满那一帧就撤掉：此时页面已经全屏盖住
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val p = morphP()
                    if (p < 1f) {
                        val a = p * MORPH_DIM
                        if (a > 0.001f) drawRect(Color.Black.copy(alpha = a))
                    }
                },
        )

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = morphP()
                    val ty = morphTy()
                    val fb = recede()
                    val scale = (ratio + (1f - ratio) * p).coerceAtLeast(0.05f)
                    val targetCenterY = card.center.y + (screenH / 2f - card.center.y) * ty
                    val translateY = targetCenterY - screenH / 2f * (1f - scale) -
                        (cardH + (screenH - cardH) * p) / 2f

                    // 被翻面压下去：整页缩到 0.9 并模糊，卡片自己会从上面长出去
                    val shrink = 1f + (BACKGROUND_SHRINK - 1f) * fb
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    scaleX = scale * shrink
                    scaleY = scale * shrink
                    translationX = (card.center.x - screenW / 2f) * (1f - p)
                    translationY = translateY

                    val r = blurPx * fb
                    renderEffect = if (r > 0.01f) {
                        BlurEffect(null, r, r, TileMode.Clamp)
                    } else {
                        null
                    }
                }
                .drawWithContent {
                    val p = morphP()
                    if (p >= 1f) {
                        drawContent()
                        return@drawWithContent
                    }
                    val scale = (ratio + (1f - ratio) * p).coerceAtLeast(0.05f)
                    // 页面可见高度（页面坐标系），圆角与裁切都按它推
                    val bottom = ((cardH + (screenH - cardH) * p) / scale)
                        .coerceIn(0f, size.height)
                    if (bottom <= 0f) return@drawWithContent

                    // k = 0 时是正圆，k = 1 时是铺满全屏的圆角矩形
                    val k = ((p - CONTENT_FADE_END) / (1f - CONTENT_FADE_END)).coerceIn(0f, 1f)
                    val diameter = min(size.width, bottom)
                    fun lerp(from: Float, to: Float) = from + (to - from) * k
                    val left = lerp((size.width - diameter) / 2f, 0f)
                    val right = lerp((size.width + diameter) / 2f, size.width)
                    val height = lerp(diameter, bottom)
                    // 圆角收到一个卡片等级的圆角就停住：一路收到直角，中途会明显「变方」
                    val radius = lerp(diameter / 2f, endCornerPx)
                    val w = right - left
                    if (w <= 0f || height <= 0f) return@drawWithContent

                    val shape = ContinuousRoundedRectangle(min(radius, min(w, height) / 2f))
                    val outline = shape.createOutline(
                        Size(w, height),
                        LayoutDirection.Ltr,
                        this,
                    )
                    clipPath(
                        Path().apply {
                            addOutline(outline)
                            translate(Offset(left, 0f))
                        },
                    ) {
                        this@drawWithContent.drawContent()
                    }
                }
                .drawBehind { drawAurora(t1(), t2(), t3()) },
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = morphFade(morphP()) },
            ) {
                content()
            }
        }
    }
}

/** 一帧的翻面几何，正反面共用同一套公式。 */
private class FlipFrame {
    var width = 0f
    var height = 0f
    var scale = 1f
    var visibleWidth = 0f
    var visibleHeight = 0f
    var centerX = 0f
    var centerY = 0f
    var dip = 0f

    fun update(
        p: Float,
        cardLeft: Float,
        cardTop: Float,
        cardWidth: Float,
        cardHeight: Float,
        screenWidth: Float,
        screenHeight: Float,
    ) {
        val grown = flipGrow(p)
        width = cardWidth + (screenWidth - cardWidth) * grown
        height = cardHeight + (screenHeight - cardHeight) * grown
        // 缩放基准取宽度：grow = 0 时正好是卡片宽，grow = 1 时正好整屏
        scale = if (screenWidth > 0f) (width / screenWidth).coerceAtLeast(0.0001f) else 1f
        dip = cardWidth * FLIP_DIP_RATIO * sin(PI.toFloat() * p)
        visibleWidth = width / scale
        visibleHeight = height / scale
        val startX = cardLeft + cardWidth / 2f
        val startY = cardTop + cardHeight / 2f
        centerX = startX + (screenWidth / 2f - startX) * grown + dip
        centerY = startY + (screenHeight / 2f - startY) * grown
    }
}

/** 落点页的可见窗口：宽度从卡片长到整屏，圆角同步收到卡片圆角。 */
private class FlipRevealShape(
    private val progress: () -> Float,
    private val cardWidth: Float,
    private val cardHeight: Float,
    private val screenWidth: Float,
    private val screenHeight: Float,
    private val cornerPx: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val p = progress()
        // 落定后就是这一页本身，不再裁圆角（否则四角会露出被压在后面的解析页）
        if (p >= 0.999f) return Outline.Rectangle(Rect(Offset.Zero, size))
        val grown = flipGrow(p)
        val width = cardWidth + (screenWidth - cardWidth) * grown
        val height = cardHeight + (screenHeight - cardHeight) * grown
        val scale = if (screenWidth > 0f) {
            (width / screenWidth).coerceAtLeast(0.0001f)
        } else {
            1f
        }
        val w = width / scale
        val h = height / scale
        val r = (cornerPx / scale).coerceIn(0f, min(w, h) / 2f)
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = w,
                bottom = h,
                topLeftCornerRadius = CornerRadius(r, r),
                topRightCornerRadius = CornerRadius(r, r),
                bottomRightCornerRadius = CornerRadius(r, r),
                bottomLeftCornerRadius = CornerRadius(r, r),
            ),
        )
    }
}

/** 正面卡的圆角：外层 scaleX/scaleY 会把圆角一起拉长，这里按两个轴各自补偿。 */
private class FlipCardShape(
    private val progress: () -> Float,
    private val cardWidth: Float,
    private val cardHeight: Float,
    private val screenWidth: Float,
    private val screenHeight: Float,
    private val cornerPx: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val p = progress()
        val sx = (cardWidth + (screenWidth - cardWidth) * flipGrow(p)) / cardWidth.coerceAtLeast(1f)
        val sy = (cardHeight + (screenHeight - cardHeight) * flipGrow(p)) / cardHeight.coerceAtLeast(1f)
        return Outline.Rounded(
            RoundRect(
                Rect(Offset.Zero, size),
                CornerRadius(
                    (cornerPx / sx).coerceIn(0f, size.width / 2f),
                    (cornerPx / sy).coerceIn(0f, size.height / 2f),
                ),
            ),
        )
    }
}

/**
 * 翻面层：把 [card] 那块卡片「拎起来」翻个面，长成整屏的下一页。
 *
 * 与课程表语言卡翻设置页同构：正面绕 Y 轴 0° → -180°，背面 -180° → -360°，90° 处换手；
 * 卡片宽高同时从卡片尺寸长到整屏，中心从卡片中心平移到屏幕中心，再叠一个
 * 「先摆出去、后收回来」的 U 型侧摆（dip）。底层解析页由 [MorphLayer] 自己缩到 0.9
 * 加模糊，这里只用一层黑幕把它按住。
 */
@Composable
private fun FlipLayer(
    progress: () -> Float,
    card: Rect,
    screenW: Float,
    screenH: Float,
    t1: () -> Float,
    t2: () -> Float,
    t3: () -> Float,
    front: @Composable () -> Unit,
    // 被下一页（材质面板）压下去的程度：整页糊掉 + 压暗，自己不动
    recede: () -> Float = { 0f },
    blurPx: Float = 0f,
    back: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val cornerPx = with(density) { FLIP_CARD_CORNER_DP.dp.toPx() }
    val frame = remember { FlipFrame() }

    val cardW = card.width.coerceAtLeast(1f)
    val cardH = card.height.coerceAtLeast(1f)
    val cardWDp = with(density) { cardW.toDp() }
    val cardHDp = with(density) { cardH.toDp() }

    val revealShape = remember(cardW, cardH, screenW, screenH, cornerPx) {
        FlipRevealShape(progress, cardW, cardH, screenW, screenH, cornerPx)
    }
    val cardShape = remember(cardW, cardH, screenW, screenH, cornerPx) {
        FlipCardShape(progress, cardW, cardH, screenW, screenH, cornerPx)
    }

    Box(Modifier.fillMaxSize()) {
        // 压暗：把下面那页按进去。落定帧不画，避免露出黑色直角
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val p = progress()
                    // 翻面期按进度压暗；材质面板上浮时再压一层，把历史页推到后面
                    val dim = maxOf(if (p < 1f) FLIP_DIM * p else 0f, 0.3f * recede())
                    if (dim > 0.001f) drawRect(Color.Black.copy(alpha = dim))
                },
        )

        // 背面：下一页整页原样画在这里，落定后它就是这一页本身
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = progress()
                    frame.update(p, card.left, card.top, cardW, cardH, screenW, screenH)
                    cameraDistance = screenW * FLIP_CAMERA_RATIO
                    // 轴心跟着可见窗口走，翻转始终绕卡片自身中心
                    transformOrigin = TransformOrigin(
                        frame.visibleWidth / 2f / screenW,
                        frame.visibleHeight / 2f / screenH,
                    )
                    scaleX = frame.scale
                    scaleY = frame.scale
                    translationX = frame.centerX - frame.visibleWidth / 2f
                    translationY = frame.centerY - frame.visibleHeight / 2f
                    // 左边往后压、右边翘起来 = 负向角；背面接着翻回来
                    rotationY = -180f * (1f + p)
                    alpha = if (p > 0.5f) 1f else 0f
                    val r = blurPx * recede()
                    renderEffect = if (r > 0.01f) {
                        BlurEffect(null, r, r, TileMode.Clamp)
                    } else {
                        null
                    }
                }
                .clip(revealShape)
                .drawBehind { drawAurora(t1(), t2(), t3()) },
        ) {
            back()
        }

        // 正面：被拎起来的那张卡。落定后 alpha = 0 退出命中测试
        Box(
            Modifier
                .offset { IntOffset(card.left.roundToInt(), card.top.roundToInt()) }
                .size(cardWDp, cardHDp)
                .graphicsLayer {
                    val p = progress()
                    frame.update(p, card.left, card.top, cardW, cardH, screenW, screenH)
                    cameraDistance = screenW * FLIP_CAMERA_RATIO
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    rotationY = -180f * p
                    // 与背面同一条尺寸曲线，p = 0.5 交接时两面尺寸一致
                    scaleX = frame.width / cardW
                    scaleY = frame.height / cardH
                    translationX = frame.dip
                    alpha = if (p <= 0.5f) 1f else 0f
                }
                .clip(cardShape),
        ) {
            front()
        }
    }
}

/**
 * 材质面板的轮廓：上升途中顶部带圆角、底部齐平（像一张从下面推上来的纸），落定收平。
 * 落定后必须回到直角，否则屏幕四角会露出被压在后面的历史页。
 */
private class PanelShape(
    private val progress: () -> Float,
    private val cornerPx: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val p = progress()
        if (p >= 0.999f) return Outline.Rectangle(Rect(Offset.Zero, size))
        val r = (cornerPx * (1f - p)).coerceIn(0f, min(size.width, size.height) / 2f)
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                topLeftCornerRadius = CornerRadius(r, r),
                topRightCornerRadius = CornerRadius(r, r),
            ),
        )
    }
}

/**
 * 材质面板层：整页从屏幕下方翻上来。
 *
 * 位移走屏高的 [PANEL_TRAVEL]，同时从 0.965 抬到 1、后仰 [PANEL_TILT] 度收正；
 * 顶部圆角从 [PANEL_CORNER_DP] 收到 0。历史页由 [FlipLayer] 自己的 recede 糊掉，
 * 这里只负责面板本体，所以内容能自己错峰入场（见 [MaterialPage]）。
 */
@Composable
private fun MaterialLayer(
    progress: () -> Float,
    screenW: Float,
    screenH: Float,
    t1: () -> Float,
    t2: () -> Float,
    t3: () -> Float,
    content: @Composable () -> Unit,
) {
    val cornerPx = with(LocalDensity.current) { PANEL_CORNER_DP.dp.toPx() }
    val shape = remember(cornerPx) { PanelShape(progress, cornerPx) }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = progress()
                translationY = screenH * PANEL_TRAVEL * (1f - p)
                val s = 0.965f + 0.035f * p
                scaleX = s
                scaleY = s
                rotationX = -PANEL_TILT * (1f - p)
                cameraDistance = screenW * 0.25f
            }
            // 阴影放在层内：跟着面板一起移动，不会在屏幕外留下一道
            .shadow(
                elevation = 26.dp,
                shape = shape,
                ambientColor = AuroraPurple.copy(alpha = 0.4f),
                spotColor = AuroraPurple.copy(alpha = 0.45f),
            )
            .clip(shape)
            .drawBehind { drawAurora(t1(), t2(), t3()) },
    ) {
        content()
    }
}

/** 四档材质的短名（设置页里那套是全称，这里一行要放下两个字加对勾）。 */
private val materialOptions: List<Pair<GlassMaterialLevel, String>> = listOf(
    GlassMaterialLevel.SOFT to "柔光",
    GlassMaterialLevel.LIQUID to "液态",
    GlassMaterialLevel.FROSTED to "磨砂",
    GlassMaterialLevel.NONE to "无材质",
)

private fun materialPreviewRes(level: GlassMaterialLevel): Int = when (level) {
    GlassMaterialLevel.SOFT -> R.drawable.guide_material_soft
    GlassMaterialLevel.LIQUID -> R.drawable.guide_material_liquid
    GlassMaterialLevel.FROSTED -> R.drawable.guide_material_frosted
    GlassMaterialLevel.NONE -> R.drawable.guide_material_none
}

/**
 * 第 3 页：选材质。大图是**当前档位按住时的真实底栏**，点哪一档图就换成哪一档。
 *
 * 内容分块错峰上浮（标题 → 预览 → 两行选项 → 按钮），这样面板还在往上滑的时候
 * 东西已经一块块落位，读起来是「面板推开历史页、内容自己铺开」。
 */
@Composable
private fun MaterialPage(
    selected: GlassMaterialLevel,
    enabled: Boolean,
    onSelect: (GlassMaterialLevel) -> Unit,
    onNext: () -> Unit,
) {
    val contentP = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        contentP.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
    }

    fun block(index: Int): Float =
        ((contentP.value - index * 0.1f) / 0.44f).coerceIn(0f, 1f)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = block(0)
                translationY = (1f - block(0)) * 24f
            },
        ) {
            Text(
                "选一套界面材质",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = GuideInk,
            )
            Text(
                "按上去就是它的样子 · 之后随时能换",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = GuideInk.copy(alpha = 0.62f),
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Box(
            Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 26.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = block(1)
                    translationY = (1f - block(1)) * 28f
                },
        ) {
            GuidePreviewCard(selected)
        }

        Column(
            Modifier
                .padding(horizontal = 26.dp)
                .padding(top = 20.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MaterialOption(
                    label = materialOptions[0].second,
                    level = materialOptions[0].first,
                    selected = selected,
                    enabled = enabled,
                    enter = block(2),
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f),
                )
                MaterialOption(
                    label = materialOptions[1].second,
                    level = materialOptions[1].first,
                    selected = selected,
                    enabled = enabled,
                    enter = block(2),
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MaterialOption(
                    label = materialOptions[2].second,
                    level = materialOptions[2].first,
                    selected = selected,
                    enabled = enabled,
                    enter = block(3),
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f),
                )
                MaterialOption(
                    label = materialOptions[3].second,
                    level = materialOptions[3].first,
                    selected = selected,
                    enabled = enabled,
                    enter = block(3),
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.weight(1f))

        PageFooter(
            lastPage = true,
            enabled = enabled && contentP.value > 0.9f,
            onClick = onNext,
        )
    }
}

/** 预览卡：白卡 + 当前档位的底栏实拍，切档时交叉淡入。 */
@Composable
private fun GuidePreviewCard(level: GlassMaterialLevel) {
    Box(
        Modifier
            .shadow(
                elevation = 30.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = AuroraPurple.copy(alpha = 0.4f),
                spotColor = AuroraPurple.copy(alpha = 0.4f),
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .padding(8.dp),
    ) {
        Crossfade(
            targetState = level,
            animationSpec = tween(240, easing = FastOutSlowInEasing),
            label = "guideMaterialPreview",
        ) { current ->
            Image(
                painter = painterResource(materialPreviewRes(current)),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
            )
        }
    }
}

/** 一颗材质选项：选中变白底蓝字加对勾，没选中是半透明白底。 */
@Composable
private fun MaterialOption(
    label: String,
    level: GlassMaterialLevel,
    selected: GlassMaterialLevel,
    enabled: Boolean,
    enter: Float,
    onSelect: (GlassMaterialLevel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = level == selected
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .height(56.dp)
            .graphicsLayer {
                alpha = enter
                translationY = (1f - enter) * 20f
            }
            .clip(shape)
            .background(
                if (isSelected) Color.White.copy(alpha = 0.97f)
                else Color.White.copy(alpha = 0.52f),
            )
            .clickable(enabled = enabled) { onSelect(level) },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) iosBlue() else GuideInk.copy(alpha = 0.66f),
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = iosBlue(),
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(16.dp),
                )
            }
        }
    }
}

/**
 * 源按钮快照：页面就是从这个矩形长出去的，所以按钮直接跟着「页面左上边缘」走，
 * 与形变完全同步；倍率只按自身尺寸放大，不套整页的 scale。
 */
@Composable
private fun SourceButtonSnapshot(
    card: Rect,
    screenW: Float,
    screenH: Float,
    morphP: () -> Float,
    morphTy: () -> Float,
) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = morphP()
                if (p <= 0f || card.width <= 0f) {
                    alpha = 0f
                    return@graphicsLayer
                }
                val ty = morphTy()
                val ratio = (card.width / screenW).coerceIn(0f, 0.9f)
                val scale = (ratio + (1f - ratio) * p).coerceAtLeast(0.05f)
                val targetCenterY = card.center.y + (screenH / 2f - card.center.y) * ty
                val translateY = targetCenterY - screenH / 2f * (1f - scale) -
                    (card.height + (screenH - card.height) * p) / 2f
                // 页面顶边 / 横向中心（与页面层同一条变换曲线）
                val pageTop = translateY + screenH * 0.5f * (1f - scale)
                val pageCenterX = (card.center.x - screenW / 2f) * (1f - p) + screenW / 2f
                translationX = pageCenterX - card.center.x
                translationY = pageTop - card.top
                transformOrigin = TransformOrigin(
                    card.center.x / screenW,
                    card.top / screenH,
                )
                val s = 1f + 0.45f * p
                scaleX = s
                scaleY = s
                alpha = 1f - morphFade(p)
            },
    ) {
        Box(
            Modifier
                .offset { IntOffset(card.left.roundToInt(), card.top.roundToInt()) }
                .size(ButtonSize)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = AuroraPurple.copy(alpha = 0.45f),
                    spotColor = AuroraPurple.copy(alpha = 0.55f),
                )
                .background(Color.White.copy(alpha = 0.94f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = iosBlue(),
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

/** 弥散渐变背景：四个色团各自游走。根层和每张引导页都画一遍（页面必须不透明）。 */
private fun DrawScope.drawAurora(t1: Float, t2: Float, t3: Float) {
    drawRect(AuroraBase)
    fun blob(cx: Float, cy: Float, radius: Float, color: Color) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = Offset(cx, cy),
                radius = radius,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )
    }
    val w = size.width
    val h = size.height
    blob(
        w * (0.5f + 0.16f * cos(t1)), h * (0.42f + 0.12f * sin(t1)),
        w * 0.85f, AuroraPurple.copy(alpha = 0.72f),
    )
    blob(
        w * (0.84f + 0.08f * cos(t2)), h * (0.18f + 0.1f * sin(t2)),
        w * 0.62f, AuroraPink.copy(alpha = 0.85f),
    )
    blob(
        w * (0.12f + 0.1f * cos(t3)), h * (0.8f + 0.08f * sin(t3)),
        w * 0.68f, AuroraPink.copy(alpha = 0.5f),
    )
    blob(
        w * (0.4f + 0.14f * sin(t2)), h * (0.92f + 0.05f * cos(t1)),
        w * 0.55f, AuroraLavender.copy(alpha = 0.75f),
    )
}

/** 第 0 页：大大的 4 + LinkGrab 标题。 */
@Composable
private fun WelcomePage(
    bigScale: Float,
    bigAlpha: Float,
    footerProgress: Float,
    arrowAlpha: Float,
    onButtonCoords: (LayoutCoordinates) -> Unit,
    onNext: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.weight(1f).align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center,
        ) {
            // 大数字和应用名合成一组居中，别让标题被挤到屏幕底部
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "4",
                    fontSize = 210.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuideInk,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color.White.copy(alpha = 0.85f),
                            blurRadius = 30f,
                        ),
                    ),
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = bigScale
                            scaleY = bigScale
                            alpha = bigAlpha
                        },
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = footerProgress
                        translationY = (1f - footerProgress) * 56f
                    },
                ) {
                    Text(
                        "LinkGrab",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuideInk,
                    )
                    Text(
                        "4.0 全新版本 · 更轻 更快 更强",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = GuideInk.copy(alpha = 0.62f),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }

        PageFooter(
            lastPage = false,
            entrance = footerProgress,
            arrowAlpha = arrowAlpha,
            enabled = footerProgress > 0.9f,
            onButtonCoords = onButtonCoords,
            onClick = onNext,
        )
    }
}

/** 第 1 / 2 页：功能实拍图 + 说明文案。 */
@Composable
private fun FeaturePage(
    imageRes: Int,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onNext: () -> Unit,
    lastPage: Boolean = false,
    // 解析页用：截图卡片在屏幕上的坐标，翻面的源矩形
    onCardCoords: ((LayoutCoordinates) -> Unit)? = null,
    // 解析页用：翻面开始后原卡片淡出，避免和飞出去的那张重影
    cardAlpha: () -> Float = { 1f },
) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 30.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = cardAlpha() }
                        .onGloballyPositioned { onCardCoords?.invoke(it) },
                ) {
                    GuideImageCard(imageRes = imageRes, modifier = Modifier.fillMaxWidth())
                }
                Text(
                    title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuideInk,
                    modifier = Modifier.padding(top = 30.dp),
                )
                Text(
                    subtitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = GuideInk.copy(alpha = 0.62f),
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        PageFooter(
            lastPage = lastPage,
            enabled = enabled,
            onClick = onNext,
        )
    }
}

/**
 * 白色圆角卡片 + 实拍图。翻面时同一份内容被「拎起来」当正面卡，所以单独抽出来复用。
 */
@Composable
private fun GuideImageCard(
    imageRes: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .shadow(
                elevation = 30.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = AuroraPurple.copy(alpha = 0.4f),
                spotColor = AuroraPurple.copy(alpha = 0.4f),
            )
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .padding(10.dp),
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp)),
        )
    }
}

/**
 * 页脚：一颗白色圆形玻璃按钮（参照课程表的引导页），末页换成对勾。
 * 圆点进度去掉了——圆形按钮本身就是视觉落点，再叠三个点太吵。
 */
@Composable
private fun PageFooter(
    lastPage: Boolean,
    entrance: Float = 1f,
    arrowAlpha: Float = 1f,
    enabled: Boolean = true,
    onButtonCoords: ((LayoutCoordinates) -> Unit)? = null,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 62.dp, top = 26.dp)
            .graphicsLayer {
                alpha = entrance * arrowAlpha
                translationY = (1f - entrance) * 30f
            },
    ) {
        CircleGlassButton(
            lastPage = lastPage,
            enabled = enabled,
            onCoords = onButtonCoords,
            onClick = onClick,
        )
    }
}

/** 圆形玻璃按钮：白底 + 蓝箭头，带一圈柔光。 */
@Composable
private fun CircleGlassButton(
    lastPage: Boolean,
    enabled: Boolean = true,
    onCoords: ((LayoutCoordinates) -> Unit)? = null,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .onGloballyPositioned { onCoords?.invoke(it) }
            .size(ButtonSize)
            .shadow(
                elevation = 20.dp,
                shape = CircleShape,
                ambientColor = AuroraPurple.copy(alpha = 0.45f),
                spotColor = AuroraPurple.copy(alpha = 0.55f),
            )
            .background(Color.White.copy(alpha = 0.94f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (lastPage) Icons.Default.Check else Icons.Default.ArrowForward,
            contentDescription = if (lastPage) "完成" else "下一步",
            tint = iosBlue(),
            modifier = Modifier.size(30.dp),
        )
    }
}
