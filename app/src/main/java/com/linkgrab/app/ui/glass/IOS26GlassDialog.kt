package com.linkgrab.app.ui.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.nexioui.button.ButtonDefaults
import com.haooz.nexioui.button.FlatTextButton
import com.haooz.nexioui.cardexpand.CardExpand
import com.haooz.nexioui.overlaydialog.LocalOverlayDialogBackdrop
import com.haooz.nexioui.overlaydialog.OverlayDialog
import com.haooz.nexioui.progressbar.ProgressBar
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.LocalGlassMaterialLevel
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.ui.theme.IOSGreen
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosError
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.isInDarkTheme

/**
 * 统一玻璃弹窗外壳：直接封装 NexioUI 的 [OverlayDialog]（课程表同款），
 * 42dp G2 连续圆角、24dp 内边距、底部弹簧滑入 + 预测返回手势跟手 + 四档玻璃材质自动适配。
 */
@Composable
fun IOS26GlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    show: Boolean = true,
    title: String? = null,
    summary: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val solid = LocalGlassMaterialLevel.current == GlassMaterialLevel.NONE
    val backdrop = if (com.linkgrab.app.ui.navigation.isCurrentRouteWebView()) {
        null
    } else {
        LocalOverlayDialogBackdrop.current
    }
    OverlayDialog(
        show = show,
        modifier = modifier,
        title = title,
        summary = summary,
        onDismissRequest = onDismissRequest,
        backgroundColor = MaterialTheme.colorScheme.surface,
        liquidGlassBackdrop = if (solid) null else backdrop,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content()
        }
    }
}

/**
 * 记住最后一次非 null 的值：弹窗退场动画播放期间保持内容不清空。
 */
@Composable
fun <T : Any> rememberLastNonNull(value: T?): T? {
    val holder = remember { LastNonNull<T>() }
    if (value != null) holder.value = value
    return holder.value
}

private class LastNonNull<T> {
    var value: T? = null
}

/**
 * 弹窗按钮：统一走 NexioUI 的 [FlatTextButton]（G2 16dp 圆角、柔和底色填充 + Confirm 触觉），
 * 与课程表弹窗按钮观感完全一致。
 */
@Composable
fun GlassDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    FlatTextButton(
        text = text,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            onClick()
        },
        modifier = modifier,
        enabled = enabled,
        cornerRadius = 16.dp,
        minHeight = 48.dp,
        colors = if (primary) ButtonDefaults.textButtonColorsPrimary() else ButtonDefaults.textButtonColors(),
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    )
}

/**
 * 更新下载弹窗：完全对齐课程表（NexioUI）的 [OverlayDialog] + 锥光 [ProgressBar] + [FlatTextButton] 设计语言。
 *
 * - 顶部直接走 [OverlayDialog] 原生居中标题与版本摘要，不再叠额外大圆图标；
 * - 待下载态展示可滚动更新说明；开始下载后通过 [CardExpand] 平滑切换为带 AGSL 锥形光晕的 [ProgressBar]；
 * - 底部双按钮使用 [FlatTextButton]（次按钮浅灰半透底，主按钮主题色填充），任何状态都可安全关闭。
 */
@Composable
fun IOS26UpdateDialog(
    show: Boolean,
    currentVersion: String,
    latestVersion: String,
    releaseNotes: String,
    downloadStatus: com.linkgrab.app.update.UpdateDownloadStatus,
    hasDirectDownload: Boolean = true,
    onPrimaryAction: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDownloading = downloadStatus is com.linkgrab.app.update.UpdateDownloadStatus.Downloading
    val isDownloaded = downloadStatus is com.linkgrab.app.update.UpdateDownloadStatus.Downloaded
    val isTerminal = downloadStatus is com.linkgrab.app.update.UpdateDownloadStatus.Installed
    val isIdle = downloadStatus is com.linkgrab.app.update.UpdateDownloadStatus.Idle

    val title = when (downloadStatus) {
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloading -> "正在下载更新"
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloaded -> "更新已就绪"
        is com.linkgrab.app.update.UpdateDownloadStatus.Installed -> "已调起安装"
        is com.linkgrab.app.update.UpdateDownloadStatus.Error -> "下载失败"
        is com.linkgrab.app.update.UpdateDownloadStatus.Idle -> "发现新版本"
    }
    val summary = "最新版本 v$latestVersion（当前 v$currentVersion）"

    val primaryLabel = when (downloadStatus) {
        is com.linkgrab.app.update.UpdateDownloadStatus.Idle ->
            if (hasDirectDownload) "立即更新" else "去浏览器下载"
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloading -> "正在下载"
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloaded -> "立即安装"
        is com.linkgrab.app.update.UpdateDownloadStatus.Installed -> "已调起安装"
        is com.linkgrab.app.update.UpdateDownloadStatus.Error -> "重试"
    }
    val secondaryLabel = when (downloadStatus) {
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloading -> "后台下载"
        is com.linkgrab.app.update.UpdateDownloadStatus.Installed -> "关闭"
        else -> "稍后"
    }

    val progressValue: Float? = when (downloadStatus) {
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloading ->
            (downloadStatus.progress / 100f).coerceIn(0f, 1f)
        is com.linkgrab.app.update.UpdateDownloadStatus.Downloaded,
        is com.linkgrab.app.update.UpdateDownloadStatus.Installed -> 1f
        else -> null
    }

    IOS26GlassDialog(
        show = show,
        title = title,
        summary = summary,
        onDismissRequest = onDismiss,
    ) {
        // 更新日志正文：仅在待下载态展示，开始下载时通过 CardExpand 平滑收起让位给锥光进度条
        CardExpand(visible = isIdle && releaseNotes.isNotBlank()) {
            val notes = remember(releaseNotes) { releaseNotesForDisplay(releaseNotes) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp)
                    .heightIn(max = 180.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = notes,
                    fontSize = 14.sp,
                    color = iosSecondaryLabel(),
                    textAlign = TextAlign.Start,
                    lineHeight = 21.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // 锥光进度条（NexioUI ProgressBar）：下载中平滑长高并拖出锥形光晕
        CardExpand(visible = isDownloading || isDownloaded || isTerminal) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProgressBar(
                    progress = progressValue,
                    color = if (isDownloaded || isTerminal) IOSGreen else iosBlue(),
                    darkSurface = isInDarkTheme(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                val statusHint = when (downloadStatus) {
                    is com.linkgrab.app.update.UpdateDownloadStatus.Downloading ->
                        "已下载 ${downloadStatus.progress}%"
                    is com.linkgrab.app.update.UpdateDownloadStatus.Downloaded ->
                        "安装包已下载完成，点击下方即可安装"
                    is com.linkgrab.app.update.UpdateDownloadStatus.Installed ->
                        "正在等待系统安装器确认"
                    else -> ""
                }
                if (statusHint.isNotEmpty()) {
                    Text(
                        text = statusHint,
                        fontSize = 13.sp,
                        color = if (isDownloaded || isTerminal) IOSGreen else iosSecondaryLabel(),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        if (downloadStatus is com.linkgrab.app.update.UpdateDownloadStatus.Error) {
            Text(
                text = downloadStatus.message,
                fontSize = 13.sp,
                color = iosError(),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                text = secondaryLabel,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            GlassDialogButton(
                text = primaryLabel,
                onClick = onPrimaryAction,
                modifier = Modifier.weight(1f),
                enabled = !isDownloading && !isTerminal,
                primary = true,
            )
        }
    }
}

/** 次级按钮：与 [GlassDialogButton] 同源 */
@Composable
fun GlassDialogSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    GlassDialogButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        primary = false,
    )
}

/** 删除确认弹窗里的红色主按钮（G2 16dp 连续圆角） */
@Composable
fun GlassDialogDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val shape = ContinuousRoundedRectangle(16.dp)
    FlatTextButton(
        text = text,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            onClick()
        },
        modifier = modifier.clip(shape),
        cornerRadius = 16.dp,
        minHeight = 48.dp,
        colors = ButtonDefaults.textButtonColorsPrimary(
            color = MaterialTheme.colorScheme.error,
            textColor = MaterialTheme.colorScheme.onError,
            alpha = 0.90f,
        ),
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    )
}

private fun releaseNotesForDisplay(raw: String): String {
    val cleaned = raw.lineSequence()
        .map { line ->
            line.trim()
                .removePrefix("- ")
                .removePrefix("* ")
                .removePrefix("+ ")
                .replace(Regex("^#{1,6}\\s*"), "")
                .replace(Regex("^\\d+\\.\\s+"), "")
                .replace("**", "")
                .replace("`", "")
        }
        .joinToString("\n")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
    return if (cleaned.length > 600) cleaned.take(600).trimEnd() + "…" else cleaned
}
