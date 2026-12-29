package com.linkgrab.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.nexioui.background.BgEffectBackground
import com.haooz.nexioui.interaction.InteractiveHighlight
import com.haooz.nexioui.internal.GlassDragStretchRatio
import com.haooz.nexioui.internal.GlassDragTranslationDamping
import com.haooz.nexioui.internal.computeDragTransform
import com.haooz.nexioui.motion.ArcBendAxis
import com.haooz.nexioui.motion.ArcBendShape
import com.haooz.nexioui.motion.arcBend
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.haooz.softglass.glass.CustomizeFill
import com.haooz.softglass.glass.TokenTone
import com.haooz.softglass.platform.isRuntimeShaderSupported
import com.haooz.softglass.shape.ContinuousCapsule
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.R
import com.linkgrab.app.ui.glass.GlassSize
import com.linkgrab.app.ui.glass.glassRecordingActive
import com.linkgrab.app.ui.glass.rememberGlassBlurPx
import com.linkgrab.app.ui.glass.rememberGlassStyle
import com.linkgrab.app.ui.glass.softGlass
import com.linkgrab.app.ui.theme.iosBlue
import kotlinx.coroutines.coroutineScope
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

/** 材质页压在历史页上时，历史页的模糊（dp）。 */
private const val FLIP2_BACKDROP_BLUR_DP = 7f

/** 材质卡宽高比（裁出来的底栏胶囊 704×151），盒子按它定高，图正好铺满。 */
private const val MATERIAL_CARD_ASPECT = 704f / 151f

/** 内容淡入在形变 40% 处结束。 */
private const val CONTENT_FADE_END = 0.4f

/** 形变铺满后的圆角（dp）。全程保持圆角，收成直角那一下很硬。 */
private const val MORPH_END_CORNER_DP = 36f

/**
 * 回程末尾整层淡出的起点：圆缩到按钮大小时直接卸载，会「啪」地换成白色按钮，
 * 淡一下把这个交接抹平。
 */
private const val MORPH_TAIL_FADE = 0.09f

/** 回程末尾页面内容提前退干净的区域：否则按钮周围会浮出一张缩小的小卡片。 */
private const val CONTENT_TAIL_START = 0.05f
private const val CONTENT_TAIL_END = 0.30f

/** 收尾时长：整层缩到 0.8、模糊、淡出，露出主界面。 */
private const val FINISH_MILLIS = 360

/** 收尾时整体缩小的比例。 */
private const val FINISH_SHRINK = 0.2f

/** 收尾时的最大模糊（dp）。 */
private const val FINISH_BLUR_DP = 8f

/** 内容透明度：40% 进度时完全上屏。 */
private fun morphFade(p: Float): Float = (p / CONTENT_FADE_END).coerceIn(0f, 1f)

/**
 * 页面内容的实际透明度。
 *
 * 内容在形变 5%→30% 这一段淡入淡出（比整页铺满早一截收干净）。收尾时圆已经缩到
 * 按钮大小，里面那张缩小的小卡片会从按钮四周露出来，看着像「按钮上闪了一下白卡」，
 * 所以在圆变小之前就让内容先退掉，最后只剩一个逐渐淡出的圆，跟按钮交接得干净。
 */
private fun morphContentAlpha(p: Float): Float {
    val t = ((p - CONTENT_TAIL_START) / (CONTENT_TAIL_END - CONTENT_TAIL_START)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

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
 * 3) 材质：同一套翻面再来一次（源矩形是历史页那张截图卡），落定后四张材质实拍
 *    依次绕 Y 轴转正；每张底下是小字名字，点哪张就写哪一档，下面就是主界面。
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
    val density = LocalDensity.current

    // 用户想去哪一页：点击那一刻就写，动画从当前进度追过去（中途再点可以反悔）
    var navTarget by remember { mutableIntStateOf(0) }
    // 已经落定的页：决定下层哪些层还挂着（回程动画跑完才降级）
    var page by remember { mutableIntStateOf(0) }
    // 渲染用页 = 两者取大：去程要先挂上新层，回程要等旧层退干净再卸
    val renderPage = maxOf(page, navTarget)

    // 材质页当前选中的档位（点了立刻生效，主界面就在这层下面）
    var materialChoice by remember { mutableStateOf(initialMaterial) }

    // 欢迎页 → 解析页：形变进度（裁切 / 缩放共一条，位移另算一条）
    val morphP = remember { Animatable(0f) }
    val morphTy = remember { Animatable(0f) }

    // 解析页 → 历史页：卡片翻面
    val flipP = remember { Animatable(0f) }

    // 历史页 → 材质页：同一套翻面，源矩形换成历史页那张截图卡
    val flip2P = remember { Animatable(0f) }

    // 源矩形：按点击那一刻的屏幕坐标取，避开图层缩放的干扰
    var arrowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var parseCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var historyCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var buttonRect by remember { mutableStateOf(Rect.Zero) }
    var flipCard by remember { mutableStateOf(Rect.Zero) }
    var flip2Card by remember { mutableStateOf(Rect.Zero) }

    val morphBlurPx = with(density) { BACKGROUND_BLUR_DP.dp.toPx() }

    val morphSettled by remember { derivedStateOf { morphP.value >= 0.999f } }
    val flipStarted by remember { derivedStateOf { flipP.value > 0.001f } }
    val flipSettled by remember { derivedStateOf { flipP.value >= 0.999f } }
    val flip2Settled by remember { derivedStateOf { flip2P.value >= 0.999f } }

    // 翻面是不是在往回走。回程不再让原卡片跟着淡入——飞回来的那张卡在落定前
    // 一直比原卡偏一点，两张一起显示就是「图片下面还有一张」。
    var flipReversing by remember { mutableStateOf(false) }
    var flip2Reversing by remember { mutableStateOf(false) }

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
        if (renderPage == 0) {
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

    // 翻页动画由一个「目标页」驱动，而不是点一次锁一次：
    // 动画途中改目标，[LaunchedEffect] 会取消上一条协程、从当前进度接着走，
    // 所以去程点返回能立刻倒回来，回程点前进也能立刻再翻出去。
    var navigating by remember { mutableStateOf(false) }

    fun goNext() {
        if (finishing) return
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        if (navTarget >= 3) {
            // 先让主界面开始弹入，再把自己收进屏幕里
            onFinishStart()
            finishing = true
            return
        }
        // 源矩形取点击这一刻的坐标。动画途中不重取：此时卡片正带着缩放/位移，
        // 取到的会是个缩小的框；而且中途接着走用的还是同一张卡。
        if (!navigating) {
            when (navTarget) {
                0 -> buttonRect = arrowCoords
                    ?.takeIf { it.isAttached }
                    ?.boundsInRoot()
                    ?: Rect.Zero

                1 -> flipCard = parseCoords
                    ?.takeIf { it.isAttached }
                    ?.boundsInRoot()
                    ?: Rect.Zero

                2 -> flip2Card = historyCoords
                    ?.takeIf { it.isAttached }
                    ?.boundsInRoot()
                    ?: Rect.Zero
            }
        }
        navTarget += 1
    }

    /**
     * 返回上一页：把去程那条动画倒着播一遍。
     *
     * 页状态（[page]）要等动画跑完才降级，让 [FlipLayer] 自己从整页缩回卡片；
     * 落定那一刻背面已经换回正面，与解析页上那张卡完全重合，此时再切页不会跳。
     * 动画途中按下同样有效——直接改目标，动画从当前位置掉头。
     */
    fun goBack() {
        if (finishing || navTarget <= 0) return
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        navTarget -= 1
    }

    LaunchedEffect(navTarget) {
        val target = navTarget
        navigating = true
        // 翻面在往回退时，原卡片要先藏起来：飞回来的那张在落定前一直比它偏一点，
        // 两张一起显示会看出「图片下面还压着一张」。按进度判断方向而不是按页号——
        // 去程半路被打断时页号还没变，但翻面已经在往回走了。
        val flipTo = if (target >= 2) 1f else 0f
        val flip2To = if (target >= 3) 1f else 0f
        flipReversing = flipTo < flipP.value
        flip2Reversing = flip2To < flip2P.value
        coroutineScope {
            val morphTo = if (target >= 1) 1f else 0f
            if (morphP.value != morphTo) {
                val forward = morphTo > morphP.value
                launch {
                    morphP.animateTo(
                        morphTo,
                        tween(
                            MORPH_OPEN_MILLIS,
                            // 去程「先快后慢」；回程倒放会一瞬塌掉再慢慢挪，改用对称曲线
                            easing = if (forward) MorphOpenEasing else FastOutSlowInEasing,
                        ),
                    )
                }
            }
            if (morphTy.value != morphTo) {
                val forward = morphTo > morphTy.value
                launch {
                    morphTy.animateTo(
                        morphTo,
                        tween(
                            MORPH_TRANS_MILLIS,
                            easing = if (forward) MorphTransEasing else FastOutSlowInEasing,
                        ),
                    )
                }
            }
            if (flipP.value != flipTo) {
                launch { flipP.animateTo(flipTo, tween(FLIP_MILLIS, easing = FastOutSlowInEasing)) }
            }
            if (flip2P.value != flip2To) {
                launch { flip2P.animateTo(flip2To, tween(FLIP_MILLIS, easing = FastOutSlowInEasing)) }
            }
        }
        page = target
        flipReversing = false
        flip2Reversing = false
        navigating = false
    }

    // 非首页都支持返回上一页（系统返回手势 / 返回键），动画途中也能打断
    BackHandler(enabled = (page > 0 || navTarget > 0) && !finishing) { goBack() }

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

        // 触摸兜底：引导是盖在主界面上的浮层，卡片之间、文字周围的空档也必须吃掉，
        // 否则点空处会穿透到下面那页的底栏按钮、滑动还会翻下面那页。
        // 放在最底下当垫子，页内的按钮在它上面，照样点得到。
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
        )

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
                    // 形变铺满后就整块被解析页盖住了，此时别再画这一层
                    .drawWithContent { if (morphP.value < 0.999f) drawContent() },
            ) {
                GuideEffectBackground(
                    dynamic = renderPage == 0 && !finishing,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                ) { bgBackdrop ->
                    WelcomePage(
                        bigScale = bigScale.value,
                        bigAlpha = bigAlpha.value,
                        footerProgress = titleProgress.value,
                        arrowAlpha = if (renderPage >= 1) 0f else 1f,
                        backdrop = bgBackdrop,
                        onButtonCoords = { arrowCoords = it },
                        onNext = { goNext() },
                    )
                }
            }

            // ---- 预热层：用 0.4% 的不透明度把后两页按真实尺寸画一帧 ----
            // 位图解码、字体排版、裁切路径、模糊着色器都会在这一帧里建好，
            // 点「下一步」时第一帧就不会卡一下。只在欢迎页停留时跑，用户看不见。
            if (warming && renderPage == 0 && warmCard.width > 1f) {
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
                    ) { bgBackdrop ->
                        FeaturePage(
                            imageRes = R.drawable.guide_parse,
                            title = "这里可以进行解析",
                            subtitle = "图片、视频，粘贴链接就能保存",
                            enabled = false,
                            backdrop = bgBackdrop,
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
                    ) { bgBackdrop ->
                        FeaturePage(
                            imageRes = R.drawable.guide_history,
                            title = "这里可以看历史解析记录",
                            subtitle = "随时回看或再次下载已保存的内容",
                            enabled = false,
                            backdrop = bgBackdrop,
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
            if (renderPage >= 1) {
                MorphLayer(
                    card = buttonRect,
                    screenW = screenW,
                    screenH = screenH,
                    morphP = { morphP.value },
                    morphTy = { morphTy.value },
                    recede = { if (renderPage >= 2) flipP.value else 0f },
                    blurPx = morphBlurPx,
                    dynamicBg = renderPage == 1 && !finishing,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                ) { bgBackdrop ->
                    FeaturePage(
                        imageRes = R.drawable.guide_parse,
                        title = "这里可以进行解析",
                        subtitle = "图片、视频，粘贴链接就能保存",
                        enabled = morphSettled && !flipStarted && !finishing,
                        backdrop = bgBackdrop,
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

            // ---- 历史页：从翻转的卡片背面转进来；翻去材质页时退到后面糊掉 ----
            if (renderPage >= 2) {
                FlipLayer(
                    progress = { flipP.value },
                    card = flipCard,
                    screenW = screenW,
                    screenH = screenH,
                    dynamicBg = renderPage == 2 && !finishing,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                    recede = { flip2P.value },
                    blurPx = with(density) { FLIP2_BACKDROP_BLUR_DP.dp.toPx() },
                    front = {
                        GuideImageCard(imageRes = R.drawable.guide_parse)
                    },
                ) { bgBackdrop ->
                    FeaturePage(
                        imageRes = R.drawable.guide_history,
                        title = "这里可以看历史解析记录",
                        subtitle = "随时回看或再次下载已保存的内容",
                        enabled = flipSettled && !finishing,
                        backdrop = bgBackdrop,
                        onCardCoords = { historyCoords = it },
                        cardAlpha = {
                            if (flip2Reversing) {
                                0f
                            } else {
                                1f - (flip2P.value / 0.18f).coerceIn(0f, 1f)
                            }
                        },
                        onNext = { goNext() },
                    )
                }
            }

            // ---- 材质页：再翻一次面，落定后四张实拍依次转正 ----
            if (renderPage >= 3) {
                FlipLayer(
                    progress = { flip2P.value },
                    card = flip2Card,
                    screenW = screenW,
                    screenH = screenH,
                    dynamicBg = renderPage == 3 && !finishing,
                    t1 = { t1.value },
                    t2 = { t2.value },
                    t3 = { t3.value },
                    front = {
                        GuideImageCard(imageRes = R.drawable.guide_history)
                    },
                ) { bgBackdrop ->
                    MaterialPage(
                        selected = materialChoice,
                        enabled = flip2Settled && !finishing,
                        backdrop = bgBackdrop,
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
            if (renderPage >= 1) {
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
    dynamicBg: Boolean = false,
    t1: () -> Float,
    t2: () -> Float,
    t3: () -> Float,
    content: @Composable (GlassBackdrop) -> Unit,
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
                },
        ) {
            GuideEffectBackground(
                dynamic = dynamicBg,
                t1 = t1,
                t2 = t2,
                t3 = t3,
            ) { bgBackdrop ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = morphContentAlpha(morphP()) },
                ) {
                    content(bgBackdrop)
                }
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
    dynamicBg: Boolean = false,
    t1: () -> Float,
    t2: () -> Float,
    t3: () -> Float,
    front: @Composable () -> Unit,
    // 被下一页（材质面板）压下去的程度：整页糊掉 + 压暗，自己不动
    recede: () -> Float = { 0f },
    blurPx: Float = 0f,
    back: @Composable (GlassBackdrop) -> Unit,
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
                .arcBend(
                    shape = ArcBendShape.InwardOutward,
                    amplitude = { 0.30f * sin(PI.toFloat() * progress()) },
                    axis = ArcBendAxis.Horizontal,
                    visible = { progress() > 0.5f },
                ),
        ) {
            GuideEffectBackground(
                dynamic = dynamicBg,
                t1 = t1,
                t2 = t2,
                t3 = t3,
            ) { bgBackdrop ->
                back(bgBackdrop)
            }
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
                .clip(cardShape)
                .arcBend(
                    shape = ArcBendShape.InwardOutward,
                    amplitude = { 0.30f * sin(PI.toFloat() * progress()) },
                    axis = ArcBendAxis.Horizontal,
                    visible = { progress() <= 0.5f },
                ),
        ) {
            front()
        }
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
 * 第 3 页：选材质。四张实拍竖排，每张底下写着它是哪一档，点哪张就换哪一档。
 *
 * 页内元素不做独立入场动画：整页翻面时内容跟着页面一起转，落定就是最终样子。
 */
@Composable
private fun MaterialPage(
    selected: GlassMaterialLevel,
    enabled: Boolean,
    backdrop: GlassBackdrop,
    onSelect: (GlassMaterialLevel) -> Unit,
    onNext: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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

        Column(
            Modifier
                .padding(horizontal = 56.dp)
                .padding(top = 22.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            materialOptions.forEach { (level, label) ->
                MaterialCard(
                    label = label,
                    level = level,
                    selected = selected,
                    enabled = enabled,
                    onSelect = onSelect,
                )
            }
        }

        Spacer(Modifier.weight(1f))

        PageFooter(
            lastPage = true,
            enabled = enabled,
            backdrop = backdrop,
            onClick = onNext,
        )
    }
}

/**
 * 一张材质实拍 + 底下的小字名字。
 *
 * 截图已经裁到胶囊本身（696×140），再按 50% 圆角裁一次，四角那点残留背景直接被切掉，
 * 于是页面上只剩一条胶囊，没有矩形底框。
 *
 * 固定为页面内容，不单独做入场旋转——整页翻面时它跟着页面一起转过来。
 */
@Composable
private fun MaterialCard(
    label: String,
    level: GlassMaterialLevel,
    selected: GlassMaterialLevel,
    enabled: Boolean,
    onSelect: (GlassMaterialLevel) -> Unit,
) {
    val isSelected = level == selected
    // 50% 圆角 = 胶囊：和截图里底栏的轮廓完全重合，四角背景就没了
    val shape = RoundedCornerShape(percent = 50)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(MATERIAL_CARD_ASPECT)
                .shadow(
                    elevation = if (isSelected) 14.dp else 7.dp,
                    shape = shape,
                    ambientColor = AuroraPurple.copy(alpha = 0.55f),
                    spotColor = AuroraPurple.copy(alpha = 0.55f),
                )
                .then(
                    if (isSelected) {
                        Modifier.border(1.5.dp, iosBlue().copy(alpha = 0.8f), shape)
                    } else {
                        Modifier
                    },
                )
                .clip(shape)
                .clickable(enabled = enabled) { onSelect(level) },
        ) {
            Image(
                painter = painterResource(materialPreviewRes(level)),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 7.dp),
        ) {
            Text(
                label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) iosBlue() else GuideInk.copy(alpha = 0.6f),
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = iosBlue(),
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(13.dp),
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
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = iosBlue(),
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

/**
 * 引导页流光背景：Android 13+ 直接启用内置 NexioUI（Apache-2.0）的 OS3 实时流光着色器
 * [BgEffectBackground]，并将背景录进 [GlassBackdrop] 供底部圆形玻璃按钮实时折射采样；
 * 低版本自动降级为弥散渐变 [drawAurora]。
 */
@Composable
private fun GuideEffectBackground(
    dynamic: Boolean,
    t1: () -> Float,
    t2: () -> Float,
    t3: () -> Float,
    content: @Composable BoxScope.(GlassBackdrop) -> Unit,
) {
    val bgBackdrop = rememberLayerBackdrop()
    val glassOn = glassRecordingActive()
    val shaderOk = remember { isRuntimeShaderSupported() }
    if (shaderOk) {
        BgEffectBackground(
            dynamicBackground = dynamic,
            isFullSize = true,
            isDark = false,
            timeScale = 0.85f,
            modifier = Modifier.fillMaxSize(),
            bgModifier = if (glassOn) Modifier.layerBackdrop(bgBackdrop) else Modifier,
        ) {
            content(bgBackdrop)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (glassOn) Modifier.layerBackdrop(bgBackdrop) else Modifier)
                .drawBehind { drawAurora(t1(), t2(), t3()) },
        ) {
            content(bgBackdrop)
        }
    }
}

/** 弥散渐变背景（低版本兜底）：四个色团各自游走。 */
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
    backdrop: GlassBackdrop,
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
            backdrop = backdrop,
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
    backdrop: GlassBackdrop,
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
            backdrop = backdrop,
            onClick = onNext,
        )
    }
}

/**
 * 白色 G2 连续圆角卡片 + 实拍图。翻面时同一份内容被「拎起来」当正面卡，所以单独抽出来复用。
 */
@Composable
private fun GuideImageCard(
    imageRes: Int,
    modifier: Modifier = Modifier,
) {
    val outerShape = remember { ContinuousRoundedRectangle(26.dp) }
    val innerShape = remember { ContinuousRoundedRectangle(18.dp) }
    Box(
        modifier
            .shadow(
                elevation = 28.dp,
                shape = outerShape,
                ambientColor = AuroraPurple.copy(alpha = 0.35f),
                spotColor = AuroraPurple.copy(alpha = 0.35f),
            )
            .clip(outerShape)
            .background(Color.White.copy(alpha = 0.88f))
            .padding(10.dp),
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape),
        )
    }
}

/**
 * 页脚：一颗真实柔光/液态玻璃圆形按钮（支持按压生长与拖动高光），末页换成对勾。
 */
@Composable
private fun PageFooter(
    lastPage: Boolean,
    backdrop: GlassBackdrop,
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
            backdrop = backdrop,
            enabled = enabled,
            onCoords = onButtonCoords,
            onClick = onClick,
        )
    }
}

/** 圆形玻璃按钮：实时 SoftGlass 采样底层 OS3 流光 + InteractiveHighlight 跟手按压拉伸。 */
@Composable
private fun CircleGlassButton(
    lastPage: Boolean,
    backdrop: GlassBackdrop,
    enabled: Boolean = true,
    onCoords: ((LayoutCoordinates) -> Unit)? = null,
    onClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) {
        InteractiveHighlight(
            animationScope = scope,
            isDark = { false },
        )
    }
    val interaction = remember { MutableInteractionSource() }
    val shapeBlock: () -> Shape = remember { { ContinuousCapsule } }
    val glassStyle = rememberGlassStyle(fill = CustomizeFill(Color.White), tone = TokenTone)
    val blurPx = rememberGlassBlurPx(GlassSize.Chrome)

    Box(
        Modifier
            .onGloballyPositioned { onCoords?.invoke(it) }
            .size(ButtonSize)
            .graphicsLayer {
                clip = false
                val drag = computeDragTransform(
                    width = size.width,
                    height = size.height,
                    fraction = 0f,
                    pressProgress = highlight.pressProgress,
                    offset = highlight.offset,
                    density = this,
                    stretchRatio = GlassDragStretchRatio,
                    translationDamping = GlassDragTranslationDamping,
                    pressScaleDp = 3f,
                )
                scaleX = drag.scaleX
                scaleY = drag.scaleY
                translationX = drag.translationX
                translationY = drag.translationY
            }
            .shadow(
                elevation = 20.dp,
                shape = ContinuousCapsule,
                ambientColor = AuroraPurple.copy(alpha = 0.40f),
                spotColor = AuroraPurple.copy(alpha = 0.48f),
            )
            .softGlass(
                backdrop = backdrop,
                shape = shapeBlock,
                style = glassStyle,
                fallback = Color.White.copy(alpha = 0.92f),
                blur = blurPx,
                surface = { drawRect(Color.White.copy(alpha = 0.42f)) },
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.78f), ContinuousCapsule)
            .then(if (enabled) highlight.gestureModifier else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .then(highlight.modifier)
                .clip(ContinuousCapsule),
        )
        Icon(
            imageVector = if (lastPage) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = if (lastPage) "完成" else "下一步",
            tint = iosBlue(),
            modifier = Modifier.size(30.dp),
        )
    }
}
