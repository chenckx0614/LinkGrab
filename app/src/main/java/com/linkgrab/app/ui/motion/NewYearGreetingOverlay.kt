package com.linkgrab.app.ui.motion

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class NewYearTheme {
    /** 方案 1：午夜极光星空 + 双层烟花（升空拖尾 / 照亮夜空 / 余烬闪烁）+ 彩屑。 */
    AURORA,

    /** 方案 2：暖金跨年氛围（绯红/琥珀/暮紫流光 + 金色星尘）+ 双层烟花 + 彩屑。 */
    WARM_GOLD,
}

data class NewYearGreetingCopy(
    val dayKey: String,
    val title: String,
    val subtitle: String,
)

object NewYearGreeting {
    private val START_DAY: LocalDate = LocalDate.of(2026, 12, 31)
    private val END_DAY: LocalDate = LocalDate.of(2027, 1, 3)

    /** 仅在 2026-12-31 ~ 2027-01-03 期间返回当天日期键，其余日期返回 null。 */
    fun activeDayKey(today: LocalDate = LocalDate.now()): String? {
        if (today.isBefore(START_DAY) || today.isAfter(END_DAY)) return null
        return today.toString()
    }

    fun copyFor(today: LocalDate = LocalDate.now()): NewYearGreetingCopy =
        NewYearGreetingCopy(
            dayKey = today.toString(),
            title = "新年快乐",
            subtitle = "新的一年，继续轻松保存喜欢的瞬间",
        )
}

private enum class ShellKind { CHRYSANTHEMUM, WILLOW }

private data class StarSpec(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float,
    val baseAlpha: Float,
    val isCrossSparkle: Boolean,
)

private data class FireworkShell(
    val startX: Float,
    val apexX: Float,
    val apexY: Float,
    val launchAt: Float,
    val launchDur: Float,
    val burstDur: Float,
    val maxRadiusRatio: Float,
    val hueIndex: Int,
    val kind: ShellKind,
    val outerRays: List<ShellRay>,
    val innerRays: List<ShellRay>,
)

private data class ShellRay(
    val angle: Float,
    val speedScale: Float,
    val thicknessDp: Float,
    val colorOffset: Int,
    val twinklePhase: Float,
)

private data class ConfettiPiece(
    val x: Float,
    val startY: Float,
    val fallDist: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val spinFreq: Float,
    val phase: Float,
    val widthDp: Float,
    val heightDp: Float,
    val colorIndex: Int,
    val delay: Float,
    val baseAngle: Float,
)

private data class DustMote(
    val x: Float,
    val baseY: Float,
    val riseDist: Float,
    val radiusDp: Float,
    val driftAmp: Float,
    val phase: Float,
    val baseAlpha: Float,
)

private data class SceneData(
    val stars: List<StarSpec>,
    val shells: List<FireworkShell>,
    val confetti: List<ConfettiPiece>,
    val dust: List<DustMote>,
)

private fun buildSceneData(): SceneData {
    val rng = Random(20271231)

    val stars = List(68) { i ->
        StarSpec(
            x = rng.nextFloat(),
            y = rng.nextFloat() * 0.88f,
            radiusDp = 0.7f + rng.nextFloat() * 1.4f,
            phase = rng.nextFloat() * (2f * PI.toFloat()),
            speed = 1.6f + rng.nextFloat() * 3.0f,
            baseAlpha = 0.25f + rng.nextFloat() * 0.55f,
            isCrossSparkle = i % 13 == 0,
        )
    }

    val shellSpecs = listOf(
        // (startX, apexX, apexY, launchAt, launchDur, burstDur, radiusRatio, hueIndex, kind)
        // 所有升空轨迹避开屏幕正中（2027 文字区），左右错落更干净
        listOf(0.18f, 0.21f, 0.21f, 0.00f, 0.16f, 0.46f, 0.29f, 0, ShellKind.CHRYSANTHEMUM),
        listOf(0.82f, 0.79f, 0.19f, 0.04f, 0.16f, 0.48f, 0.30f, 1, ShellKind.WILLOW),
        listOf(0.12f, 0.36f, 0.14f, 0.15f, 0.16f, 0.48f, 0.31f, 2, ShellKind.CHRYSANTHEMUM),
        listOf(0.88f, 0.66f, 0.16f, 0.20f, 0.15f, 0.46f, 0.28f, 3, ShellKind.WILLOW),
        listOf(0.16f, 0.20f, 0.68f, 0.25f, 0.14f, 0.44f, 0.25f, 3, ShellKind.WILLOW),
        listOf(0.84f, 0.80f, 0.65f, 0.29f, 0.14f, 0.44f, 0.26f, 0, ShellKind.CHRYSANTHEMUM),
    )

    val shells = shellSpecs.map { spec ->
        val outerCount = if (spec[8] == ShellKind.WILLOW) 34 else 38
        val innerCount = 18
        val outerRays = List(outerCount) { i ->
            val a = (2.0 * PI * i / outerCount).toFloat() + (rng.nextFloat() - 0.5f) * 0.10f
            ShellRay(
                angle = a,
                speedScale = if (spec[8] == ShellKind.WILLOW) 0.78f + rng.nextFloat() * 0.34f else 0.82f + rng.nextFloat() * 0.26f,
                thicknessDp = 1.6f + rng.nextFloat() * 1.4f,
                colorOffset = if (i % 5 == 0) 1 else 0,
                twinklePhase = rng.nextFloat() * 20f,
            )
        }
        val innerRays = List(innerCount) { i ->
            val a = (2.0 * PI * i / innerCount).toFloat() + (rng.nextFloat() - 0.5f) * 0.16f
            ShellRay(
                angle = a,
                speedScale = 0.40f + rng.nextFloat() * 0.24f,
                thicknessDp = 1.4f + rng.nextFloat() * 1.1f,
                colorOffset = 2,
                twinklePhase = rng.nextFloat() * 20f,
            )
        }
        FireworkShell(
            startX = spec[0] as Float,
            apexX = spec[1] as Float,
            apexY = spec[2] as Float,
            launchAt = spec[3] as Float,
            launchDur = spec[4] as Float,
            burstDur = spec[5] as Float,
            maxRadiusRatio = spec[6] as Float,
            hueIndex = spec[7] as Int,
            kind = spec[8] as ShellKind,
            outerRays = outerRays,
            innerRays = innerRays,
        )
    }

    val confetti = List(46) {
        ConfettiPiece(
            x = rng.nextFloat(),
            startY = -0.05f - rng.nextFloat() * 0.18f,
            fallDist = 0.90f + rng.nextFloat() * 0.35f,
            swayAmp = 0.025f + rng.nextFloat() * 0.045f,
            swayFreq = 2.4f + rng.nextFloat() * 3.0f,
            spinFreq = 6f + rng.nextFloat() * 10f,
            phase = rng.nextFloat() * 2f * PI.toFloat(),
            widthDp = 5.5f + rng.nextFloat() * 4.5f,
            heightDp = 2.6f + rng.nextFloat() * 2.2f,
            colorIndex = rng.nextInt(4),
            delay = 0.14f + rng.nextFloat() * 0.30f,
            baseAngle = rng.nextFloat() * 180f,
        )
    }

    val dust = List(34) {
        DustMote(
            x = rng.nextFloat(),
            baseY = 0.25f + rng.nextFloat() * 0.78f,
            riseDist = 0.24f + rng.nextFloat() * 0.30f,
            radiusDp = 1.0f + rng.nextFloat() * 2.0f,
            driftAmp = 0.02f + rng.nextFloat() * 0.03f,
            phase = rng.nextFloat() * 2f * PI.toFloat(),
            baseAlpha = 0.20f + rng.nextFloat() * 0.45f,
        )
    }

    return SceneData(stars, shells, confetti, dust)
}

@Composable
fun NewYearGreetingOverlay(
    theme: NewYearTheme,
    copy: NewYearGreetingCopy,
    onDismissFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val scene = remember { buildSceneData() }

    val digitIn = remember { Animatable(0f) }
    val roll = remember { Animatable(0f) }
    val sheen = remember { Animatable(0f) }
    val textIn = remember { Animatable(0f) }
    val fxClock = remember { Animatable(0f) }
    val exit = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }

    fun dismiss() {
        if (closing) return
        closing = true
        scope.launch {
            exit.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            onDismissFinished()
        }
    }

    LaunchedEffect(Unit) {
        // 首帧背景即不透明（不与浅色启动屏产生发灰过渡），数字轻弹入场
        launch { digitIn.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        // 同步点火：升空尾迹提前飞出，恰好在 6 → 7 落定瞬间炸开
        launch {
            delay(180)
            fxClock.animateTo(1f, tween(3200, easing = LinearEasing))
        }
        delay(220)
        launch {
            delay(460)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            launch { textIn.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 260f)) }
            launch { sheen.animateTo(1f, tween(980, easing = FastOutSlowInEasing)) }
        }
        roll.animateTo(
            1f,
            tween(680, easing = CubicBezierEasing(0.18f, 0.94f, 0.24f, 1.04f)),
        )
        delay(2700)
        dismiss()
    }

    BackHandler { dismiss() }

    val visual = remember(theme) { themeVisuals(theme) }
    val digitHeightDp = 96.dp
    val digitHeightPx = with(density) { digitHeightDp.toPx() }
    val exitP = exit.value.coerceIn(0f, 1f)
    val t = fxClock.value

    val digitBaseStyle = remember {
        TextStyle(
            fontSize = 84.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            fontFeatureSettings = "tnum",
            color = Color.White,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = 1f - exitP
                val s = 1f + 0.05f * exitP
                scaleX = s
                scaleY = s
            }
            .background(visual.baseGradient)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { dismiss() },
    ) {
        // 1. 流动极光 / 暖金舞台光团 + 闪烁星空 / 上浮星尘 + 天空照亮 + 双层烟花 + 翻飞彩屑
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val minD = size.minDimension

            // 1a. Mesh Aurora 流动光团（随时间沿椭圆轨迹缓慢呼吸移动）
            val drift = t * 2f * PI.toFloat() * 0.45f
            visual.orbs.forEachIndexed { idx, orb ->
                val cx = w * (orb.x + cos(drift + orb.phase) * orb.ampX)
                val cy = h * (orb.y + sin(drift * 0.85f + orb.phase) * orb.ampY)
                val r = minD * orb.radiusRatio
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb.color.copy(alpha = orb.alpha), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r,
                    ),
                    center = Offset(cx, cy),
                    radius = r,
                )
            }

            // 1b. 方案 1 闪烁星空 / 方案 2 上浮暖金星尘
            if (theme == NewYearTheme.AURORA) {
                for (star in scene.stars) {
                    val twinkle = 0.5f + 0.5f * sin(t * star.speed * 3.5f + star.phase)
                    val alpha = (star.baseAlpha * (0.45f + 0.55f * twinkle)).coerceIn(0f, 1f)
                    val r = star.radiusDp.dp.toPx()
                    val pos = Offset(star.x * w, star.y * h)
                    drawCircle(
                        color = Color(0xFFF6F8FF).copy(alpha = alpha),
                        radius = r,
                        center = pos,
                    )
                    if (star.isCrossSparkle && twinkle > 0.6f) {
                        val arm = r * 4.2f * (twinkle - 0.35f)
                        drawLine(
                            color = Color(0xFFFFF6DE).copy(alpha = alpha * 0.72f),
                            start = Offset(pos.x - arm, pos.y),
                            end = Offset(pos.x + arm, pos.y),
                            strokeWidth = 1.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = Color(0xFFFFF6DE).copy(alpha = alpha * 0.72f),
                            start = Offset(pos.x, pos.y - arm),
                            end = Offset(pos.x, pos.y + arm),
                            strokeWidth = 1.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            } else {
                for (mote in scene.dust) {
                    val y = (mote.baseY - mote.riseDist * t) * h
                    val x = (mote.x + sin(t * 4.2f + mote.phase) * mote.driftAmp) * w
                    val fade = (sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.8f + 0.2f) *
                        (0.6f + 0.4f * sin(t * 8f + mote.phase))
                    val r = mote.radiusDp.dp.toPx()
                    val pos = Offset(x, y)
                    drawCircle(
                        color = Color(0xFFFFD580).copy(alpha = mote.baseAlpha * fade * 0.42f),
                        radius = r * 2.8f,
                        center = pos,
                    )
                    drawCircle(
                        color = Color(0xFFFFF0C8).copy(alpha = mote.baseAlpha * fade),
                        radius = r,
                        center = pos,
                    )
                }
            }

            // 1c. 天空照亮层 + 双层菊花/柳叶烟花（参考 Firework_Simulator 物理质感）
            for (shell in scene.shells) {
                drawFireworkShell(shell, t, visual.shellColors)
            }

            // 1d. 翻飞彩屑（参考 Konfetti 旋转翻面飘落）
            for (piece in scene.confetti) {
                val p = ((t - piece.delay) / (1f - piece.delay * 0.75f)).coerceIn(0f, 1f)
                if (p <= 0f || p >= 1f) continue
                val cx = (piece.x + sin(p * piece.swayFreq * PI.toFloat() + piece.phase) * piece.swayAmp) * w
                val cy = (piece.startY + piece.fallDist * (p * 0.92f + 0.08f * p * p)) * h
                val alpha = when {
                    p < 0.10f -> p / 0.10f
                    p > 0.78f -> (1f - p) / 0.22f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val flip = cos(p * piece.spinFreq * PI.toFloat() + piece.phase)
                val pw = piece.widthDp.dp.toPx()
                val ph = (piece.heightDp.dp.toPx() * (0.28f + 0.72f * kotlin.math.abs(flip)))
                val color = visual.confettiColors[piece.colorIndex % visual.confettiColors.size]
                rotate(
                    degrees = piece.baseAngle + p * 280f,
                    pivot = Offset(cx, cy),
                ) {
                    drawRect(
                        color = color.copy(alpha = alpha * 0.85f),
                        topLeft = Offset(cx - pw / 2f, cy - ph / 2f),
                        size = Size(pw, ph),
                    )
                }
            }
        }

        // 2. 中心 2026 → 2027 一体连续渐变 + 金属扫光
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp)
                .graphicsLayer {
                    alpha = digitIn.value
                    val s = 0.92f + 0.08f * digitIn.value
                    scaleX = s
                    scaleY = s
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Offscreen + SrcIn：保证 202 与翻滚中的 6/7 共用一整条无接缝的连续渐变与流光
            Box(
                modifier = Modifier
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = visual.digitGradient,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height),
                            ),
                            blendMode = BlendMode.SrcIn,
                        )
                        val sp = sheen.value
                        if (sp > 0.001f && sp < 0.999f) {
                            val bandX = -size.width * 0.45f + sp * size.width * 1.9f
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.82f),
                                        Color.Transparent,
                                    ),
                                    start = Offset(bandX - size.width * 0.16f, 0f),
                                    end = Offset(bandX + size.width * 0.16f, size.height),
                                ),
                                blendMode = BlendMode.SrcAtop,
                            )
                        }
                    },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.height(digitHeightDp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "202", style = digitBaseStyle)
                    }
                    Box(
                        modifier = Modifier
                            .height(digitHeightDp)
                            .clipToBounds(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "6",
                            style = digitBaseStyle,
                            modifier = Modifier.graphicsLayer {
                                translationY = -roll.value * digitHeightPx
                                alpha = (1f - roll.value * 1.15f).coerceIn(0f, 1f)
                            },
                        )
                        Text(
                            text = "7",
                            style = digitBaseStyle,
                            modifier = Modifier.graphicsLayer {
                                translationY = (1f - roll.value) * digitHeightPx
                                alpha = (roll.value * 1.15f).coerceIn(0f, 1f)
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier.graphicsLayer {
                    val tp = textIn.value.coerceIn(0f, 1f)
                    alpha = tp
                    translationY = (1f - tp) * 18.dp.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = copy.title,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 3.sp,
                    color = visual.titleColor,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = copy.subtitle,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    color = visual.subtitleColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Text(
            text = "点击跳过",
            fontSize = 12.5.sp,
            color = visual.hintColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
                .graphicsLayer { alpha = digitIn.value },
        )
    }
}

private fun DrawScope.drawFireworkShell(
    shell: FireworkShell,
    clock: Float,
    shellColors: List<Color>,
) {
    val w = size.width
    val h = size.height
    val minD = size.minDimension
    val primary = shellColors[shell.hueIndex % shellColors.size]
    val secondary = shellColors[(shell.hueIndex + 1) % shellColors.size]
    val coreColor = Color(0xFFFFF8E6)

    val launchEnd = shell.launchAt + shell.launchDur
    val burstEnd = launchEnd + shell.burstDur

    // 阶段 1：升空光轨
    if (clock in shell.launchAt..launchEnd) {
        val lp = ((clock - shell.launchAt) / shell.launchDur).coerceIn(0f, 1f)
        val ease = 1f - (1f - lp) * (1f - lp)
        val headX = w * (shell.startX + (shell.apexX - shell.startX) * ease)
        val headY = h * (1.02f + (shell.apexY - 1.02f) * ease)
        val tailEase = (ease - 0.14f).coerceAtLeast(0f)
        val tailX = w * (shell.startX + (shell.apexX - shell.startX) * tailEase)
        val tailY = h * (1.02f + (shell.apexY - 1.02f) * tailEase)

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, primary.copy(alpha = 0.85f), coreColor),
                start = Offset(tailX, tailY),
                end = Offset(headX, headY),
            ),
            start = Offset(tailX, tailY),
            end = Offset(headX, headY),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = primary.copy(alpha = 0.35f),
            radius = 8.dp.toPx(),
            center = Offset(headX, headY),
        )
        drawCircle(
            color = coreColor,
            radius = 2.8.dp.toPx(),
            center = Offset(headX, headY),
        )
        return
    }

    // 阶段 2：天空照亮 + 双层菊花/柳叶炸裂 + 余烬闪烁
    if (clock !in launchEnd..burstEnd) return
    val p = ((clock - launchEnd) / shell.burstDur).coerceIn(0f, 1f)
    val cx = w * shell.apexX
    val cy = h * shell.apexY
    val maxR = minD * shell.maxRadiusRatio

    // 炸开瞬间照亮周围夜空（Firework_Simulator 标志性氛围）
    val skyFlash = when {
        p < 0.10f -> p / 0.10f
        else -> (1f - (p - 0.10f) / 0.65f).coerceIn(0f, 1f).let { it * it }
    }
    if (skyFlash > 0.01f) {
        val flashR = maxR * 2.1f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.28f * skyFlash), Color.Transparent),
                center = Offset(cx, cy),
                radius = flashR,
            ),
            center = Offset(cx, cy),
            radius = flashR,
        )
    }

    val easeOut = 1f - (1f - p) * (1f - p) * (1f - p)
    val gravityFactor = if (shell.kind == ShellKind.WILLOW) 0.26f else 0.14f
    val grav = p * p * minD * gravityFactor
    val tailLag = if (shell.kind == ShellKind.WILLOW) 0.19f else 0.13f

    // 外层主花冠
    for (ray in shell.outerRays) {
        val color = if (ray.colorOffset == 1) secondary else primary
        val twinkle = if (p > 0.45f) 0.55f + 0.45f * sin(p * 34f + ray.twinklePhase) else 1f
        val alpha = (1f - p * p) * twinkle
        if (alpha <= 0.02f) continue

        val dx = cos(ray.angle)
        val dy = sin(ray.angle)
        val dist = maxR * ray.speedScale * easeOut
        val headX = cx + dx * dist
        val headY = cy + dy * dist + grav

        val pTail = (p - tailLag).coerceAtLeast(0f)
        val easeTail = 1f - (1f - pTail) * (1f - pTail) * (1f - pTail)
        val distTail = maxR * ray.speedScale * easeTail
        val gravTail = pTail * pTail * minD * gravityFactor
        val tailX = cx + dx * distTail
        val tailY = cy + dy * distTail + gravTail

        val strokeW = (ray.thicknessDp.dp.toPx() * (1f - 0.35f * p)).coerceAtLeast(0.8f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, color.copy(alpha = alpha * 0.85f), coreColor.copy(alpha = alpha)),
                start = Offset(tailX, tailY),
                end = Offset(headX, headY),
            ),
            start = Offset(tailX, tailY),
            end = Offset(headX, headY),
            strokeWidth = strokeW,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = color.copy(alpha = alpha * 0.34f),
            radius = strokeW * 2.2f,
            center = Offset(headX, headY),
        )
        drawCircle(
            color = coreColor.copy(alpha = alpha * 0.92f),
            radius = strokeW * 0.85f,
            center = Offset(headX, headY),
        )
    }

    // 内层高亮花心
    if (p < 0.72f) {
        val ip = (p / 0.72f).coerceIn(0f, 1f)
        val iEase = 1f - (1f - ip) * (1f - ip)
        val iAlpha = (1f - ip * ip).coerceIn(0f, 1f)
        for (ray in shell.innerRays) {
            val dx = cos(ray.angle)
            val dy = sin(ray.angle)
            val dist = maxR * ray.speedScale * iEase
            val hx = cx + dx * dist
            val hy = cy + dy * dist + grav * 0.45f
            val r = (ray.thicknessDp.dp.toPx() * (1f - 0.3f * ip)).coerceAtLeast(0.9f)
            drawCircle(
                color = secondary.copy(alpha = iAlpha * 0.42f),
                radius = r * 2.2f,
                center = Offset(hx, hy),
            )
            drawCircle(
                color = coreColor.copy(alpha = iAlpha * 0.95f),
                radius = r * 0.8f,
                center = Offset(hx, hy),
            )
        }
    }
}

private data class AuroraOrb(
    val x: Float,
    val y: Float,
    val ampX: Float,
    val ampY: Float,
    val radiusRatio: Float,
    val color: Color,
    val alpha: Float,
    val phase: Float,
)

private data class ThemeVisuals(
    val baseGradient: Brush,
    val orbs: List<AuroraOrb>,
    val shellColors: List<Color>,
    val confettiColors: List<Color>,
    val digitGradient: List<Color>,
    val titleColor: Color,
    val subtitleColor: Color,
    val hintColor: Color,
)

private fun themeVisuals(theme: NewYearTheme): ThemeVisuals = when (theme) {
    NewYearTheme.AURORA -> ThemeVisuals(
        baseGradient = Brush.verticalGradient(
            listOf(Color(0xFF060B1B), Color(0xFF0D112B), Color(0xFF060710)),
        ),
        orbs = listOf(
            AuroraOrb(0.20f, 0.22f, 0.08f, 0.06f, 0.72f, Color(0xFF2152B8), 0.40f, 0.0f),
            AuroraOrb(0.82f, 0.30f, 0.09f, 0.07f, 0.68f, Color(0xFF199EA8), 0.32f, 1.8f),
            AuroraOrb(0.45f, 0.46f, 0.07f, 0.05f, 0.62f, Color(0xFF6638B5), 0.34f, 3.4f),
            AuroraOrb(0.56f, 0.78f, 0.09f, 0.05f, 0.58f, Color(0xFFC9933B), 0.22f, 4.9f),
        ),
        shellColors = listOf(
            Color(0xFFFFD87D), // 香槟金
            Color(0xFF79C6FF), // 冰雾蓝
            Color(0xFFFFA8C8), // 樱粉
            Color(0xFF9DF0DF), // 极光青
        ),
        confettiColors = listOf(
            Color(0xFFFFD87D),
            Color(0xFF79C6FF),
            Color(0xFFFFB4CE),
            Color(0xFFFFFFFF),
        ),
        digitGradient = listOf(Color(0xFFFFF1C7), Color(0xFFF5C469), Color(0xFF8EC5FF)),
        titleColor = Color(0xFFF7F9FF),
        subtitleColor = Color(0xFFBDC6DD),
        hintColor = Color.White.copy(alpha = 0.46f),
    )

    NewYearTheme.WARM_GOLD -> ThemeVisuals(
        baseGradient = Brush.verticalGradient(
            listOf(Color(0xFF16070D), Color(0xFF240B13), Color(0xFF0E0508)),
        ),
        orbs = listOf(
            AuroraOrb(0.24f, 0.24f, 0.08f, 0.06f, 0.74f, Color(0xFFB82942), 0.42f, 0.4f),
            AuroraOrb(0.76f, 0.34f, 0.09f, 0.07f, 0.68f, Color(0xFFE08C2C), 0.36f, 2.0f),
            AuroraOrb(0.46f, 0.52f, 0.07f, 0.06f, 0.62f, Color(0xFF75295C), 0.34f, 3.6f),
            AuroraOrb(0.54f, 0.80f, 0.08f, 0.05f, 0.56f, Color(0xFFF5C86B), 0.24f, 5.1f),
        ),
        shellColors = listOf(
            Color(0xFFFFDC7A), // 暖金
            Color(0xFFFF987A), // 暖珊瑚
            Color(0xFFFFC1A6), // 柔玫瑰金
            Color(0xFFFFF0C4), // 香槟白
        ),
        confettiColors = listOf(
            Color(0xFFFFD86F),
            Color(0xFFFF7A6B),
            Color(0xFFFFC5A8),
            Color(0xFFFFF5E0),
        ),
        digitGradient = listOf(Color(0xFFFFF4D2), Color(0xFFF7C15E), Color(0xFFFF9A7D)),
        titleColor = Color(0xFFFFF7EF),
        subtitleColor = Color(0xFFDCC3C0),
        hintColor = Color(0xFFFFEDE0).copy(alpha = 0.46f),
    )
}
