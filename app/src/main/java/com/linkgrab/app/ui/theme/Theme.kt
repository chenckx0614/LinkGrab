package com.linkgrab.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.GlassPreset
import com.haooz.softglass.SoftGlassTheme
import com.haooz.nexioui.material.NexioMaterial
import com.haooz.nexioui.material.NexioMaterialLevel
import com.haooz.nexioui.theme.NexioTheme
import com.linkgrab.app.ui.designsystem.linkGrabUiColors
import androidx.core.view.WindowCompat

val LocalColorMode = compositionLocalOf { 0 }

/**
 * 课程表式排版是否生效 —— **只有柔光玻璃档为 true**。
 *
 * 柔光档复刻课程表（Nexio 课程表）的设置页语言：左对齐大标题、卡片内 0 内边距、
 * 每行 16/13/14/14 自缩进 + 28dp 彩色图标、行间无分隔线、小标题 #8F9CAE。
 * 其余三档保持 LinkGrab 原来的 iOS 分组列表，不受影响。
 */
val LocalCourseTableStyle = compositionLocalOf { true }

/**
 * 应用主题。
 *
 * 界面只有一套（柔光玻璃那套布局与配色），[material] 只决定悬浮层用什么材质：
 * 柔光 / 液态 / 清透磨砂 / 无材质。档位经库的 [SoftGlassTheme] 下发，
 * 所有玻璃件读同一个 CompositionLocal，切档不用重启。
 *
 * [material] 为 null 表示设置还没读出来（启动首帧），先按柔光档画，读完再切。
 */
@Composable
fun LinkGrabTheme(
    colorMode: Int = 1,
    material: GlassMaterialLevel? = null,
    monetColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val isDark = when (colorMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
        }
    }

    // 莫奈取色只换强调色；深浅两套方案用同一个强调色，控件不会在深色下反色。
    val monetAccent = rememberMonetAccent(monetColor)
    val colorScheme = linkGrabUiColors(isDark, monetAccent ?: Color(0xFF3482FF))
    // 搬入的 nexioui 控件（底栏）从它自己的全局入口读主题与材质档位，这里同步一次
    val resolvedLevel = material ?: GlassMaterialLevel.SOFT
    SideEffect {
        NexioMaterial.level = when (resolvedLevel) {
            GlassMaterialLevel.SOFT -> NexioMaterialLevel.Soft
            GlassMaterialLevel.LIQUID -> NexioMaterialLevel.Liquid
            GlassMaterialLevel.FROSTED -> NexioMaterialLevel.Frosted
            GlassMaterialLevel.NONE -> NexioMaterialLevel.None
        }
    }

    CompositionLocalProvider(
        LocalColorMode provides colorMode,
        LocalCourseTableStyle provides (resolvedLevel == GlassMaterialLevel.SOFT),
        LocalContentColor provides colorScheme.onBackground,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
        ) {
            // LinkGrab 没有壁纸层：hasWallpaper 如实传 false，库里按「采样到什么就是什么」处理。
            SoftGlassTheme(
                preset = GlassPreset.Default,
                level = resolvedLevel,
                isDark = isDark,
                hasWallpaper = false,
            ) {
                NexioTheme(isDark = isDark, content = content)
            }
        }
    }
}

@Composable
fun isInDarkTheme(): Boolean = when (LocalColorMode.current) {
    1 -> false
    2 -> true
    else -> isSystemInDarkTheme()
}
