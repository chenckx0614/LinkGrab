package com.haooz.nexioui.internal

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb

/**
 * 柔光玻璃控件的路径阴影：形状来自 `Shape.createOutline`，不能退化成圆角矩形参数。
 *
 * 上游是多平台写法（expect/actual）；本项目只有 Android，直接合并成一份实现。
 *
 * @param path 阴影形状（填充语义）。
 * @param color 阴影颜色（含 alpha）。
 * @param blurRadius 模糊半径（px）。
 */
fun DrawScope.drawBlurredPathShadow(
    path: Path,
    color: Color,
    blurRadius: Float,
) {
    val paint = Paint().apply {
        this.color = color.toArgb()
        maskFilter = BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
    }
    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawPath(path.asAndroidPath(), paint)
    }
}
