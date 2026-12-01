package com.linkgrab.app.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.ui.theme.LocalCourseTableStyle
import com.linkgrab.app.ui.theme.isInDarkTheme

object LinkGrabUi {
    val PageHorizontal = 16.dp
    val SectionGap = 12.dp
    val TopBarHeight = 56.dp
    val DockHeight = 56.dp
    val MaterialThreshold = 24.dp
    const val MaterialDuration = 250
}

@Composable
fun softGlassDockInset() = maxOf(
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 2.dp,
    22.dp,
)

/** 主标签页的列表底部留白：悬浮底栏的高度 + 底部安全距离 + 一点呼吸。 */
@Composable
fun bottomBarClearance(): Dp = LinkGrabUi.DockHeight + softGlassDockInset() + 16.dp

/**
 * 深浅两套只换页面底色/文字；按钮、开关、选中胶囊这一层控件保持同一套配色，
 * 不跟着深色模式反色。强调色由莫奈取色或默认蓝统一提供。
 */
fun linkGrabUiColors(dark: Boolean, accent: Color = Color(0xFF3482FF)) = if (dark) darkColorScheme(
    background = Color(0xFF101010), onBackground = Color(0xFFE8E8E8),
    surface = Color(0xFF242424), onSurface = Color(0xFFE8E8E8),
    surfaceVariant = Color(0xFF333333), onSurfaceVariant = Color(0xFFB5B5B5),
    primary = accent, onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF2FF), onPrimaryContainer = Color(0xFF1A1A1A),
    outline = Color(0xFF999999), error = Color(0xFFFFABA3), onError = Color(0xFF541C19),
) else lightColorScheme(
    background = Color(0xFFF7F7F7), onBackground = Color(0xFF1A1A1A),
    surface = Color.White, onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFECECEC), onSurfaceVariant = Color(0xFF777777),
    primary = accent, onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF2FF), onPrimaryContainer = Color(0xFF1A1A1A),
    outline = Color(0xFF999999),
)

/**
 * 卡片内容面：实色、无描边。玻璃只留给悬浮层（底栏、顶栏圆钮、菜单、吸顶栏），
 * 四档材质切换时卡片本身不变——这与参考实现的分工一致。
 *
 * 柔光档走课程表规格：卡片内不再统一缩进 16dp，改由每一行自己缩进，
 * 这样行与行之间只靠上下留白分隔、左右贴边距，和课程表设置页完全一致。
 * 卡片里装的不是 [PreferenceRow]（自绘表单、按钮、说明文字）时，
 * 调用方要显式传 [contentPadding] = 16.dp，否则内容会贴边。
 */
@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val courseTable = LocalCourseTableStyle.current
    val padding = contentPadding ?: if (courseTable) 0.dp else 16.dp
    Column(
        modifier.clip(ContinuousRoundedRectangle(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(padding),
        content = content,
    )
}

@Composable
fun PreferenceRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    val courseTable = LocalCourseTableStyle.current
    Row(
        modifier.fillMaxWidth()
            .heightIn(min = if (courseTable) 0.dp else 56.dp)
            .then(if (courseTable) Modifier else Modifier.clip(ContinuousRoundedRectangle(12.dp)))
            .then(if (onClick == null) Modifier else Modifier.clickable {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            })
            .padding(
                start = if (courseTable) 16.dp else 0.dp,
                end = if (courseTable) 13.dp else 0.dp,
                top = if (courseTable) 14.dp else 12.dp,
                bottom = if (courseTable) 14.dp else 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 彩色方图标是课程表设置页最显眼的特征，只在这一档出现
        if (courseTable && leading != null) {
            leading()
            Spacer(Modifier.width(4.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = if (courseTable) 17.sp else 16.sp,
                fontWeight = FontWeight.Medium,
            )
            if (subtitle != null) Text(
                subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = if (courseTable) 2.dp else 3.dp),
            )
        }
        trailing()
    }
}

/** 课程表设置行的彩色方图标：28dp 连续圆角 8dp 底板 + 白色 18dp 矢量图标。 */
@Composable
fun SettingsEntryIcon(accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(ContinuousRoundedRectangle(8.dp))
            .background(accent),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** 课程表设置页用到的图标底板配色。 */
object SettingsAccent {
    val Blue = Color(0xFF3478F6)
    val Red = Color(0xFFFF3B30)
    val Green = Color(0xFF34C759)
    val Orange = Color(0xFFFF9500)
    val Purple = Color(0xFFAF52DE)
    val Indigo = Color(0xFF5856D6)
    val Cyan = Color(0xFF32ADE6)
    val Gray = Color(0xFF8E8E93)
}
