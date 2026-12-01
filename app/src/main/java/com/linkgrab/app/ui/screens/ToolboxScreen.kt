package com.linkgrab.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.ConvertFile
import com.haooz.nexioui.icon.extended.Favorites
import com.haooz.nexioui.icon.extended.Forward
import com.haooz.nexioui.icon.extended.Image
import com.haooz.nexioui.icon.extended.Link
import com.haooz.nexioui.icon.extended.Music
import com.linkgrab.app.ui.designsystem.SettingsAccent
import com.linkgrab.app.ui.designsystem.SettingsEntryIcon
import com.linkgrab.app.ui.theme.LocalCourseTableStyle
import com.linkgrab.app.ui.theme.IOS26Canvas
import com.linkgrab.app.ui.theme.IOS26Divider
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.IOS26PageHeader
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS26StickyPage
import com.linkgrab.app.ui.theme.IOSCornerXSmall
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosDisclosureColor
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight

@Composable
fun ToolboxScreen(
    onNavigateToVideoToAudio: () -> Unit = {},
    onNavigateToImageConvert: () -> Unit = {},
    onNavigateToMusic: () -> Unit = {},
    onNavigateToGame: () -> Unit = {},
    onNavigateToFileTransfer: () -> Unit = {},
    onNavigateToPanDirect: () -> Unit = {},
) {
    IOS26Canvas {
        IOS26StickyPage(title = "工具") {
            item {
                IOS26PageHeader("工具", "为已经保存的内容，准备下一步。", topPadding = 0.dp)
            }
            item {
                IOS26Panel(Modifier.fillMaxWidth()) {
                    ToolRow("音乐解析下载", "从酷我分享链接提取歌曲与歌词", onNavigateToMusic, SettingsAccent.Purple, NexioIcons.Music)
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    ToolRow("视频转音频", "提取音频并保存到音乐资料库", onNavigateToVideoToAudio, SettingsAccent.Orange, NexioIcons.ConvertFile)
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    ToolRow("图片转换", "转换 JPG、PNG、WebP 或 BMP", onNavigateToImageConvert, SettingsAccent.Blue, NexioIcons.Image)
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    ToolRow("奶蛙消消乐", "顺便玩一局，摸鱼必备", onNavigateToGame, SettingsAccent.Red, NexioIcons.Favorites)
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    ToolRow("文件传输", "文叔叔 / AirPortal / 轻松传等 6 个中转站", onNavigateToFileTransfer, SettingsAccent.Green, NexioIcons.Forward)
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    ToolRow("网盘直链", "夸克 / UC 网盘文件一键取下载直链", onNavigateToPanDirect, SettingsAccent.Cyan, NexioIcons.Link)
                }
            }
            item {
                Text(
                    "更多工具会在这里出现",
                    color = iosSecondaryLabel(),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
internal fun ToolRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    accent: Color? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.98f else 1f,
        spring(dampingRatio = 0.78f, stiffness = 680f),
        label = "toolRowScale",
    )
    val haptic = LocalHapticFeedback.current
    // 柔光档照课程表：卡片不再统一内缩，这一行自己缩进并带彩色方图标
    val courseTable = LocalCourseTableStyle.current
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(if (courseTable) Modifier else Modifier.clip(IOSCornerXSmall))
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            }
            .padding(
                start = if (courseTable) 16.dp else 0.dp,
                end = if (courseTable) 13.dp else 0.dp,
                top = 14.dp,
                bottom = 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (courseTable && accent != null && icon != null) {
            SettingsEntryIcon(accent, icon)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = iosLabel(),
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.2).sp,
            )
            Text(
                subtitle,
                color = iosSecondaryLabel(),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = iosDisclosureColor(),
            modifier = Modifier.size(IOS26IconSize.Disclosure),
        )
    }
}
