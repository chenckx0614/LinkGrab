package com.linkgrab.app.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.GlassPreset
import com.haooz.softglass.LocalGlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.drawBackdrop
import com.haooz.softglass.backdrop.effects.blur
import com.haooz.softglass.backdrop.effects.runtimeShaderEffect
import com.haooz.softglass.glass.BrightTone
import com.haooz.softglass.glass.CustomizeFill
import com.haooz.softglass.glass.GlassFill
import com.haooz.softglass.glass.GlassTone
import com.haooz.softglass.glass.LiquidLens
import com.haooz.softglass.glass.SOFT_GLASS_LIVE_SHADER
import com.haooz.softglass.glass.SoftGlassStyle
import com.haooz.softglass.glass.ThemeFill
import com.haooz.softglass.glass.applySoftGlass
import com.haooz.softglass.liquidClear
import com.haooz.softglass.platform.isSoftGlassShaderAvailable
import com.haooz.softglass.tuning
import com.linkgrab.app.ui.theme.isInDarkTheme

/**
 * softglass（Apache-2.0，源码内置在 com.haooz.softglass）与 LinkGrab 之间的胶水层。
 *
 * 这一层只做三件事：
 * 1. 把四档材质（柔光 / 液态 / 清透磨砂 / 无材质）翻译成 [SoftGlassStyle] 与模糊半径，
 *    全项目的口径只在这里定义一次；
 * 2. 提供 [softGlass] 修饰符：采样 + 模糊 + 柔光 shader 一条链，档位切换只触发重绘；
 * 3. 兜住库本身的两个前提：shader 实例按 key 全进程共享（同屏多块玻璃必须各占一个 key），
 *    以及 Android 13 以下没有 RuntimeShader（退回「模糊 + 实色」）。
 */

/** 玻璃件的尺寸级别：决定采样模糊取哪一档半径（数值在库的 [com.haooz.softglass.GlassTuning]）。 */
enum class GlassSize { Chrome, Panel, Dialog }

object LinkGrabGlass {
    /** 盖在图片 / 视频上的玻璃用深色填充：白色图标和文字在任何底图上都读得出来。 */
    val DarkFill: GlassFill = CustomizeFill(Color(0xFF101010))
}

/** 某档位下某个尺寸级别的采样模糊半径（dp）。无材质档为 0。 */
fun glassBlurDp(level: GlassMaterialLevel, size: GlassSize): Float = with(level.tuning()) {
    when (size) {
        GlassSize.Chrome -> blurDp
        GlassSize.Panel -> panelBlurDp
        GlassSize.Dialog -> dialogBlurDp
    }
}

/**
 * 档位 → 样式。柔光与液态共用同一份几何、边光和反射，液态只把边缘折射换成位移场并改走清透调色；
 * 清透磨砂和无材质关掉折射与方向光。口径与 nexioui 的 `NexioMaterial.chromeGlassStyle` 一致。
 *
 * [base] 是基准样式：悬浮件传库默认档（[GlassPreset.Default.style]），底栏 / 面板只是换填充和基调。
 * 注意顺序：`liquidClear()` 必须排在 `filled()` 之后，基调会把调色字段写回柔光档的值。
 */
fun resolveGlassStyle(
    level: GlassMaterialLevel,
    isDark: Boolean,
    base: SoftGlassStyle = GlassPreset.Default.style,
    fill: GlassFill = ThemeFill,
    tone: GlassTone = BrightTone,
    lens: LiquidLens? = null,
): SoftGlassStyle {
    val filled = base
        .copy(fill = fill, tone = tone, liquidLens = lens ?: base.liquidLens)
        .filled(isDark)
    return when (level) {
        GlassMaterialLevel.SOFT -> filled
        GlassMaterialLevel.LIQUID -> filled.copy(liquidRefraction = true).liquidClear()
        GlassMaterialLevel.FROSTED, GlassMaterialLevel.NONE ->
            filled.copy(refractionScale = 0f, edgeHighlight = false)
    }
}

/** 当前档位下的玻璃样式。档位和深浅都进了 key，切档当场生效，不用重启。 */
@Composable
fun rememberGlassStyle(
    base: SoftGlassStyle = GlassPreset.Default.style,
    isDark: Boolean = isInDarkTheme(),
    fill: GlassFill = ThemeFill,
    tone: GlassTone = BrightTone,
    lens: LiquidLens? = null,
): SoftGlassStyle {
    val level = LocalGlassMaterialLevel.current
    return remember(level, isDark, base, fill, tone, lens) {
        resolveGlassStyle(level, isDark, base, fill, tone, lens)
    }
}

/** 当前档位下的采样模糊半径（px），在 draw 阶段读。 */
@Composable
fun rememberGlassBlurPx(size: GlassSize): () -> Float {
    val level = LocalGlassMaterialLevel.current
    val density = LocalDensity.current
    return remember(level, size, density) {
        val px = with(density) { glassBlurDp(level, size).dp.toPx() }
        val provider: () -> Float = { px }
        provider
    }
}

/** 无材质档不录制采样层：省掉整页离屏合成。采样层挂载处用它做开关。 */
@Composable
fun glassRecordingActive(): Boolean = LocalGlassMaterialLevel.current != GlassMaterialLevel.NONE

/**
 * shader 键池。库的 `GlassShaderRegistry` 按 key 共享同一个 RuntimeShader，而 uniform 是写进
 * 这个实例里的 —— 同屏两块玻璃共用一个 key 时，后写的那块会把前一块的尺寸、圆角全部盖掉。
 * 每块玻璃独占一个 key，拆除后归还复用，键的数量等于同屏玻璃数的峰值。
 */
private object GlassShaderKeys {
    private val free = ArrayDeque<String>()
    private var next = 0

    fun acquire(): String = free.removeLastOrNull() ?: "linkgrab_soft_glass_${next++}"
    fun release(key: String) { free.addLast(key) }
}

/** 一块玻璃的全部参数。写成快照状态：字段变了只触发重算效果链，不重组调用方。 */
@Stable
private class SoftGlassParams(val shaderKey: String) {
    var style by mutableStateOf(SoftGlassStyle())
    var cornerRadius by mutableStateOf<() -> Dp?>({ null })
    var blurPx by mutableStateOf<() -> Float>({ 0f })
    var surface by mutableStateOf<(DrawScope.() -> Unit)?>(null)
    var shaderEnabled by mutableStateOf(true)
    var fallback by mutableStateOf(Color.White)
    var fallbackVisible by mutableStateOf(false)
}

/**
 * 一块柔光玻璃：采样 [backdrop] → 模糊 → 柔光 shader，按 [shape] 裁剪后垫在内容之下。
 *
 * - [cornerRadius]：null 表示胶囊（取短边的一半）。
 * - [blur]：采样模糊半径（px），传 0 保留清晰内容（底栏滑块靠它透出清晰的图标）。
 * - [fallback]：实色底。无材质档直接用它铺满；Android 13 以下没有 RuntimeShader 时叠在模糊之上。
 * - [surface]：玻璃之上的额外绘制（按压压暗、滑块底色等）。shader 的输出是不透明的，
 *   底色不需要再画。
 * - [layerBlock]：整块玻璃的图层变换（透明度、按压缩放），同时作为采样的逆变换来源。
 *
 * 除 [backdrop] / [shape] / [layerBlock] 外的入参变化不会重建节点；lambda 需要逐帧变时，
 * 让 lambda 自己读动画值，而不是每次组合新建。
 */
@Composable
fun Modifier.softGlass(
    backdrop: GlassBackdrop,
    shape: () -> Shape,
    style: SoftGlassStyle,
    fallback: Color,
    cornerRadius: () -> Dp? = { null },
    blur: () -> Float = { 0f },
    surface: (DrawScope.() -> Unit)? = null,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
): Modifier {
    val level = LocalGlassMaterialLevel.current
    val params = remember { SoftGlassParams(GlassShaderKeys.acquire()) }
    DisposableEffect(params) { onDispose { GlassShaderKeys.release(params.shaderKey) } }
    params.style = style
    params.cornerRadius = cornerRadius
    params.blurPx = blur
    params.surface = surface
    params.fallback = fallback
    params.shaderEnabled = level != GlassMaterialLevel.NONE
    params.fallbackVisible = !isSoftGlassShaderAvailable()

    // 无材质档：不采样、不挂节点，一块实色。
    if (level == GlassMaterialLevel.NONE) {
        return this
            .then(if (layerBlock != null) Modifier.graphicsLayer(layerBlock) else Modifier)
            .background(fallback.copy(alpha = 1f), shape())
    }

    val effects: com.haooz.softglass.backdrop.GlassEffectScope.() -> Unit = remember(params) {
        {
            val blurPx = params.blurPx()
            // 镜像贴边 + 不留模糊内边距：与 nexioui / hyper 的写法一致，边缘不退化成一圈硬边
            if (blurPx > 0f) blur(blurPx, TileMode.Mirror)
            padding = 0f
            val w = size.width
            val h = size.height
            if (params.shaderEnabled && w > 0f && h > 0f) {
                val radiusPx = params.cornerRadius()?.let { it.toPx() }
                runtimeShaderEffect(params.shaderKey, SOFT_GLASS_LIVE_SHADER, "content") {
                    applySoftGlass(
                        style = params.style,
                        width = w,
                        height = h,
                        // 胶囊传 null：由库取短边一半；给了半径则封顶在短边一半
                        radiusPx = if (radiusPx == null) null else radiusPx.coerceIn(0f, minOf(w, h) * 0.5f),
                    )
                }
            }
        }
    }
    val onDrawSurface: DrawScope.() -> Unit = remember(params) {
        {
            if (params.fallbackVisible) drawRect(params.fallback)
            params.surface?.invoke(this)
        }
    }
    return drawBackdrop(
        backdrop = backdrop,
        shape = shape,
        effects = effects,
        shadow = null,
        layerBlock = layerBlock,
        onDrawSurface = onDrawSurface,
    )
}

/**
 * 吸顶栏 / 底栏的渐隐模糊带：整块 blur 之后用 DstIn 竖向渐变把一条边溶进页面。
 * 无材质档退回同形状的纯色渐变遮罩。
 */
@Composable
fun GlassBlurBand(
    backdrop: GlassBackdrop,
    height: Dp,
    tint: Color,
    modifier: Modifier = Modifier,
    fromBottom: Boolean = false,
    alpha: () -> Float = { 1f },
) {
    val level = LocalGlassMaterialLevel.current
    val fadeStart = if (fromBottom) 0.67f else 0.88f
    val tintIntensity = if (fromBottom) 0.40f else 0.20f
    val alphaState = remember { mutableStateOf(1f) }
    alphaState.value = alpha()

    // 遮罩方向：顶栏从下往上溶，底栏从上往下溶
    val mask = remember(fromBottom, fadeStart) {
        if (fromBottom) {
            Brush.verticalGradient(0f to Color.Transparent, (1f - fadeStart) to Color.White, 1f to Color.White)
        } else {
            Brush.verticalGradient(0f to Color.White, fadeStart to Color.White, 1f to Color.Transparent)
        }
    }
    if (level == GlassMaterialLevel.NONE) {
        val solid = remember(tint, fromBottom) {
            if (fromBottom) {
                Brush.verticalGradient(0f to tint.copy(alpha = 0f), 0.33f to tint.copy(alpha = 0.92f), 1f to tint)
            } else {
                Brush.verticalGradient(0f to tint, 0.48f to tint.copy(alpha = 0.92f), 1f to tint.copy(alpha = 0f))
            }
        }
        Box(
            modifier.fillMaxWidth().height(height)
                .graphicsLayer { this.alpha = alphaState.value }
                .drawBehind { drawRect(solid) },
        )
        return
    }
    val blurPx = rememberGlassBlurPx(GlassSize.Panel)
    val bandEffects: com.haooz.softglass.backdrop.GlassEffectScope.() -> Unit = remember(blurPx) { { blur(blurPx()) } }
    val bandSurface: DrawScope.() -> Unit = remember(tint, tintIntensity) { { drawRect(tint.copy(alpha = tintIntensity)) } }
    Box(
        modifier.fillMaxWidth().height(height)
            .graphicsLayer {
                this.alpha = alphaState.value
                compositingStrategy = CompositingStrategy.Offscreen
                clip = true
            }
            .drawWithContent {
                drawContent()
                drawRect(mask, blendMode = BlendMode.DstIn)
            }
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RectangleShape },
                effects = bandEffects,
                shadow = null,
                onDrawSurface = bandSurface,
            ),
    )
}
