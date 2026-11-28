package com.linkgrab.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.R
import com.linkgrab.app.ui.theme.iosBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val AuroraPurple = Color(0xFF9698E7)
private val AuroraPink = Color(0xFFEEC1DD)
private val AuroraLavender = Color(0xFFD1D0EF)
private val AuroraBase = Color(0xFFFCF8FB)

/** 引导页文字主色：背景是浅色弥散渐变，白字读不清，改用深靛蓝（同课程表）。 */
private val GuideInk = Color(0xFF38325E)

/** 收尾白纱的推进曲线。 */
private val GuidePushEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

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

/** 翻转：起步稍缓、落定顺滑。 */
private val FlipEasing = CubicBezierEasing(0.3f, 0.5f, 0.2f, 1f)

/** 圆形按钮的可见直径（morph 的源矩形边长）。 */
private val ButtonSize = 78.dp

/** 按钮 → 整页的展开时长。 */
private const val MORPH_OPEN_MILLIS = 580

/** 形变位移单独一条时长（比缩放短一点）。 */
private const val MORPH_TRANS_MILLIS = 520

/** 整页翻转时长。 */
private const val FLIP_MILLIS = 520

/** 欢迎页被压到后面时的缩小比例。 */
private const val BACKGROUND_SHRINK = 0.9f

/** 欢迎页被压到后面时的模糊（dp）。 */
private const val BACKGROUND_BLUR_DP = 12f

/** 展开过程中的压暗峰值。 */
private const val MORPH_DIM = 0.5f

/** 翻转过程中的压暗峰值。 */
private const val FLIP_DIM = 0.22f

/** 翻转时的透视强度（相对屏宽）。 */
private const val FLIP_CAMERA_RATIO = 0.1f

/** 翻转时页面当卡片看，这圈圆角在两端归零，不会在起止处跳。 */
private const val FLIP_CORNER_DP = 22f

/**
 * 引导页（三页），转场照课程表的引导流程：
 *
 * 0) 欢迎：弥散渐变 + 大数字「4」+ LinkGrab，底部一颗白色圆形按钮；
 * 1) 解析：点按钮后，整页**从这颗按钮展开**（裁切从圆长成整页，圆角由圆收到直角）；
 * 2) 历史：点下一页时整页**绕垂直轴翻转**翻到历史页，和第一段完全不同的手感。
 *
 * 末页对勾 → 背景模糊 + 白纱展开，AppNavigation 按按钮位置让底栏落下去。
 */
@Composable
fun GuideScreen(
    onFinished: (Rect?) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var page by remember { mutableIntStateOf(0) }

    // 欢迎页 → 解析页：形变进度（裁切 / 缩放共一条，位移另算一条）
    val morphP = remember { Animatable(0f) }
    val morphTy = remember { Animatable(0f) }

    // 解析页 → 历史页：整页翻转
    val flipP = remember { Animatable(0f) }

    // 源按钮在屏幕上的位置（形变从这里长出去）
    var buttonRect by remember { mutableStateOf(Rect.Zero) }

    val morphBlurPx = with(density) { BACKGROUND_BLUR_DP.dp.toPx() }
    val buttonPx = with(density) { ButtonSize.toPx() }

    val morphSettled by remember { derivedStateOf { morphP.value >= 0.999f } }
    val flipStarted by remember { derivedStateOf { flipP.value > 0.001f } }
    val flipSettled by remember { derivedStateOf { flipP.value >= 0.999f } }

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

    // ---- 收尾：模糊 + 白纱展开，然后交棒给主界面 ----
    var finishing by remember { mutableStateOf(false) }
    val finishProgress = remember { Animatable(0f) }
    // 「完成」按钮的位置：底栏从这里落下去
    var finishButtonRect by remember { mutableStateOf<Rect?>(null) }
    LaunchedEffect(finishing) {
        if (finishing) {
            finishProgress.animateTo(1f, tween(1050, easing = GuidePushEasing))
            onFinished(finishButtonRect)
        }
    }

    fun goNext() {
        if (finishing) return
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        when (page) {
            0 -> {
                // 先让目标页以「按钮大小 + 按钮位置」上屏，再放行动画，首帧就不会有空洞
                page = 1
                scope.launch {
                    morphP.snapTo(0f)
                    morphTy.snapTo(0f)
                    launch { morphP.animateTo(1f, tween(MORPH_OPEN_MILLIS, easing = MorphOpenEasing)) }
                    launch { morphTy.animateTo(1f, tween(MORPH_TRANS_MILLIS, easing = MorphTransEasing)) }
                }
            }

            1 -> {
                page = 2
                scope.launch {
                    flipP.snapTo(0f)
                    flipP.animateTo(1f, tween(FLIP_MILLIS, easing = FlipEasing))
                }
            }

            else -> finishing = true
        }
    }

    // ---- 流动渐变：三个色团各自以不同周期缓慢游走 ----
    val aurora = rememberInfiniteTransition(label = "aurora")
    val t1 by aurora.animateFloat(
        0f, (2f * Math.PI).toFloat(),
        infiniteRepeatable(tween(13000, easing = LinearEasing), RepeatMode.Restart),
        label = "t1",
    )
    val t2 by aurora.animateFloat(
        0f, (2f * Math.PI).toFloat(),
        infiniteRepeatable(tween(19000, easing = LinearEasing), RepeatMode.Restart),
        label = "t2",
    )
    val t3 by aurora.animateFloat(
        0f, (2f * Math.PI).toFloat(),
        infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "t3",
    )

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        // 兜底底色：页面缩小 / 淡出时四角露出的仍是引导底色
        Box(Modifier.fillMaxSize().background(AuroraBase))

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = finishProgress.value
                    renderEffect = if (p > 0f) {
                        BlurEffect(46f * p, 46f * p, TileMode.Decal)
                    } else {
                        null
                    }
                },
        ) {
            // ---- 欢迎页：常驻在底下，形变 / 翻转时缩到 0.9 并糊掉，当作背景 ----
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
                    .drawBehind { drawAurora(t1, t2, t3) },
            ) {
                WelcomePage(
                    bigScale = bigScale.value,
                    bigAlpha = bigAlpha.value,
                    footerProgress = titleProgress.value,
                    arrowAlpha = if (page >= 1) 0f else 1f,
                    onButtonRect = { buttonRect = it },
                    onNext = { goNext() },
                )
            }

            // ---- 翻转时压暗下层：解析页翻走，背后是被按下去的那一层 ----
            if (page >= 2) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val f = flipP.value
                            if (f > 0f && f < 1f) {
                                val a = FLIP_DIM * sin(PI.toFloat() * f)
                                if (a > 0.001f) drawRect(Color.Black.copy(alpha = a))
                            }
                        },
                )
            }

            // ---- 解析页：住在形变层里，从按钮长成整页 ----
            if (page >= 1) {
                MorphLayer(
                    card = buttonRect,
                    screenW = screenW,
                    screenH = screenH,
                    startRadiusPx = buttonPx / 2f,
                    morphP = { morphP.value },
                    morphTy = { morphTy.value },
                    flipP = { flipP.value },
                    t1 = t1,
                    t2 = t2,
                    t3 = t3,
                ) {
                    FeaturePage(
                        imageRes = R.drawable.guide_parse,
                        title = "这里可以进行解析",
                        subtitle = "图片、视频，粘贴链接就能保存",
                        enabled = morphSettled && !flipStarted && !finishing,
                        onNext = { goNext() },
                    )
                }
            }

            // ---- 历史页：从翻转的背面转进来 ----
            if (page >= 2) {
                FlipLayer(
                    screenW = screenW,
                    flipP = { flipP.value },
                    t1 = t1,
                    t2 = t2,
                    t3 = t3,
                ) {
                    FeaturePage(
                        imageRes = R.drawable.guide_history,
                        title = "这里可以看历史解析记录",
                        subtitle = "随时回看或再次下载已保存的内容",
                        lastPage = true,
                        enabled = flipSettled && !finishing,
                        onButtonRect = { finishButtonRect = it },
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

        // 白纱遮罩：从中心慢慢展开的一圈柔光
        if (finishing) {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val p = finishProgress.value
                        if (p > 0f) {
                            val c = Offset(size.width / 2f, size.height * 0.42f)
                            val r = size.width * (0.15f + 1.25f * p)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.55f * p),
                                        Color.White.copy(alpha = 0.30f * p),
                                    ),
                                    center = c,
                                    radius = r,
                                ),
                                radius = r,
                                center = c,
                            )
                        }
                    },
            )
        }
    }
}

/**
 * 形变层：一页从 [card] 那块矩形长成整页。
 *
 * 几何照「卡片 ⇄ 全屏」那套：缩放比例从卡片占屏宽的比例长到 1，位移把卡片中心送到
 * 屏幕中心，裁切高度从卡片高长到整屏高，圆角由正圆收到直角。内容在 40% 进度前淡入完，
 * 页面底色（极光）始终不透明，所以翻页时不会透出上一页的字。
 */
@Composable
private fun MorphLayer(
    card: Rect,
    screenW: Float,
    screenH: Float,
    startRadiusPx: Float,
    morphP: () -> Float,
    morphTy: () -> Float,
    flipP: () -> Float,
    t1: Float,
    t2: Float,
    t3: Float,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        // 压暗下层（不参与缩放裁切）。铺满那一帧就撤掉：此时页面已经全屏盖住，
        // 留着只会在翻转时把底下那层压成一片黑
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
                    val f = flipP()
                    val ratio = if (screenW > 0f) {
                        (card.width / screenW).coerceIn(0f, 0.9f)
                    } else {
                        0f
                    }
                    val scale = (ratio + (1f - ratio) * p).coerceAtLeast(0.05f)
                    val targetCenterY = card.center.y + (screenH / 2f - card.center.y) * ty
                    val translateY = targetCenterY - screenH / 2f * (1f - scale) -
                        (card.height + (screenH - card.height) * p) / 2f

                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    val flipScale = 1f - 0.06f * sin(PI.toFloat() * f)
                    scaleX = scale * flipScale
                    scaleY = scale * flipScale
                    translationX = (card.center.x - screenW / 2f) * (1f - p)
                    translationY = translateY

                    if (f > 0f) {
                        cameraDistance = screenW * FLIP_CAMERA_RATIO
                        rotationY = -180f * f
                        // 转过 90° 就藏起来：Compose 不做背面剔除，不藏会看到镜像
                        alpha = if (f <= 0.5f) 1f else 0f
                    }
                }
                .drawWithContent {
                    val p = morphP()
                    val f = flipP()
                    if (p >= 1f) {
                        // 铺满之后：整页当一张圆角卡片翻，两端圆角归零
                        val radius = FLIP_CORNER_DP.dp.toPx() * sin(PI.toFloat() * f)
                        if (radius < 0.5f) {
                            drawContent()
                            return@drawWithContent
                        }
                        val card = ContinuousRoundedRectangle(
                            radius.coerceAtMost(min(size.width, size.height) / 2f),
                        )
                        val cardOutline = card.createOutline(size, LayoutDirection.Ltr, this)
                        clipPath(Path().apply { addOutline(cardOutline) }) {
                            this@drawWithContent.drawContent()
                        }
                        return@drawWithContent
                    }
                    val scale = if (screenW > 0f) {
                        val ratio = (card.width / screenW).coerceIn(0f, 0.9f)
                        (ratio + (1f - ratio) * p).coerceAtLeast(0.05f)
                    } else {
                        1f
                    }
                    val height = (card.height + (screenH - card.height) * p) / scale
                    val h = height.coerceIn(0f, size.height)
                    if (h <= 0f) return@drawWithContent
                    // 圆角：屏幕上从按钮半径收到直角，页面坐标里除以 scale 补偿
                    val k = (p / 0.7f).coerceIn(0f, 1f)
                    val radius = (startRadiusPx * (1f - k)) / scale
                    val shape = ContinuousRoundedRectangle(
                        radius.coerceAtMost(min(size.width, h) / 2f),
                    )
                    val outline = shape.createOutline(Size(size.width, h), LayoutDirection.Ltr, this)
                    clipPath(Path().apply { addOutline(outline) }) {
                        this@drawWithContent.drawContent()
                    }
                }
                .drawBehind { drawAurora(t1, t2, t3) },
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // 内容 40% 进度时已经完全上屏
                        alpha = ((morphP() - 0.1f) / 0.5f).coerceIn(0f, 1f)
                    },
            ) {
                content()
            }
        }
    }
}

/**
 * 翻转层：下一页从背后转进来。
 *
 * 与正页共用同一块「翻转的卡」：正面 0 → -180°，背面 -180° → 0°，都在 90° 处换手，
 * 中间叠一点缩放和压暗，转起来的立体感才立得住。
 */
@Composable
private fun FlipLayer(
    screenW: Float,
    flipP: () -> Float,
    t1: Float,
    t2: Float,
    t3: Float,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val f = flipP()
                if (f <= 0f) {
                    alpha = 0f
                    return@graphicsLayer
                }
                cameraDistance = screenW * FLIP_CAMERA_RATIO
                transformOrigin = TransformOrigin(0.5f, 0.5f)
                rotationY = -180f * (1f - f)
                val s = 1f - 0.06f * sin(PI.toFloat() * f)
                scaleX = s
                scaleY = s
                alpha = if (f > 0.5f) 1f else 0f
            }
            .drawWithContent {
                // 与正页同一圈圆角：换手那一刻两面的形状才对得上
                val radius = FLIP_CORNER_DP.dp.toPx() * sin(PI.toFloat() * flipP())
                if (radius < 0.5f) {
                    drawContent()
                    return@drawWithContent
                }
                val card = ContinuousRoundedRectangle(
                    radius.coerceAtMost(min(size.width, size.height) / 2f),
                )
                val outline = card.createOutline(size, LayoutDirection.Ltr, this)
                clipPath(Path().apply { addOutline(outline) }) {
                    this@drawWithContent.drawContent()
                }
            }
            .drawBehind { drawAurora(t1, t2, t3) },
    ) {
        content()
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
                alpha = 1f - ((p - 0.1f) / 0.5f).coerceIn(0f, 1f)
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
    onButtonRect: (Rect) -> Unit,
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
            onButtonRect = onButtonRect,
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
    // 末页用：按钮在屏幕上的位置，交给底栏做出发点
    onButtonRect: ((Rect) -> Unit)? = null,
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
                        contentDescription = title,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp)),
                    )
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
            onButtonRect = onButtonRect,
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
    onButtonRect: ((Rect) -> Unit)? = null,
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
            onRect = onButtonRect,
            onClick = onClick,
        )
    }
}

/** 圆形玻璃按钮：白底 + 蓝箭头，带一圈柔光。 */
@Composable
private fun CircleGlassButton(
    lastPage: Boolean,
    enabled: Boolean = true,
    onRect: ((Rect) -> Unit)? = null,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .onGloballyPositioned { coords -> onRect?.invoke(coords.boundsInRoot()) }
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
