package com.linkgrab.app.ui.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * iOS 风格的返回箭头（`chevron.left`）。
 *
 * 项目自绘：Material 的 `ArrowBack` 是带尾巴的箭头，和 iOS 吸顶栏不是一套观感。
 * 24dp 画布、11×17dp 的折线、2.2dp 圆头描边。
 */
val IosChevronLeft: ImageVector by lazy {
    ImageVector.Builder(
        name = "IosChevronLeft",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(14.85f, 3.5f)
            lineTo(7.15f, 12f)
            lineTo(14.85f, 20.5f)
        }
    }.build()
}
