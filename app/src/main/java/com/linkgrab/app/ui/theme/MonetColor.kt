package com.linkgrab.app.ui.theme

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * 莫奈取色：从系统壁纸主色调出一个控件强调色。
 *
 * 不依赖 Material You 的隐藏 API，也不改壁纸：取 WallpaperColors.primaryColor，
 * 把饱和度和明度抬到适合当按钮色的区间再交给主题。壁纸没给颜色 / 系统不支持时返回 null，
 * 主题继续用默认蓝。
 */
@Composable
fun rememberMonetAccent(enabled: Boolean): Color? {
    val context = LocalContext.current
    if (!enabled) return null
    return androidx.compose.runtime.remember(context) { wallpaperAccent(context) }
}

private fun wallpaperAccent(context: Context): Color? {
    val wallpaper = WallpaperManager.getInstance(context)
    val colors = try {
        wallpaper.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
    } catch (_: Exception) {
        null
    } ?: return null
    val seed = colors.primaryColor ?: return null
    val argb = seed.toArgb()
    val hsv = FloatArray(3)
    AndroidColor.RGBToHSV(
        AndroidColor.red(argb), AndroidColor.green(argb), AndroidColor.blue(argb), hsv,
    )
    // 太灰的壁纸当按钮会看不清；保色相，饱和度与明度固定到可读区间。
    hsv[1] = hsv[1].coerceAtLeast(0.48f)
    hsv[2] = 0.82f
    return Color(AndroidColor.HSVToColor(hsv))
}
