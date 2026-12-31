package com.linkgrab.app.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.documentfile.provider.DocumentFile
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkgrab.app.ui.theme.IOS26Canvas
import androidx.compose.foundation.background
import com.linkgrab.app.ui.theme.IOS26Divider
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.Download
import com.haooz.nexioui.icon.extended.Folder
import com.haooz.nexioui.icon.extended.Store
import com.haooz.softglass.shape.ContinuousCapsule
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.ui.designsystem.SettingsAccent
import com.linkgrab.app.ui.designsystem.SettingsEntryIcon
import com.linkgrab.app.ui.glass.MenuIcon
import com.linkgrab.app.ui.glass.NexioMenu
import com.linkgrab.app.ui.theme.IOS26Choice
import com.linkgrab.app.ui.theme.LocalCourseTableStyle
import com.linkgrab.app.ui.theme.LocalPageBackdrop
import com.linkgrab.app.ui.theme.IOS26ListRow
import com.linkgrab.app.ui.theme.IOS26PageHeader
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS26StickyPage
import com.linkgrab.app.ui.theme.IOS26Switch
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosError
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.IOSGreen
import com.linkgrab.app.ui.theme.iosTertiaryBackground
import com.linkgrab.app.ui.util.MediaActions
import com.linkgrab.app.viewmodel.DownloadStatus
import com.linkgrab.app.viewmodel.DownloadTaskItem
import com.linkgrab.app.viewmodel.MainViewModel
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import java.util.Locale

/**
 * 下载管理（3.0）：任务队列的实时视图与干预入口。
 * 顶部是队列设置（并发数 / 自动归档），下面是任务列表——
 * 下载中可暂停、暂停可续传（断点 Range 续写）、失败可重试。
 */
@Composable
fun DownloadsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val tasks by viewModel.downloadTasks.collectAsState()
    val concurrency by viewModel.downloadConcurrency.collectAsState()
    val autoOrganize by viewModel.autoOrganize.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val customSaveTree by viewModel.customSaveTree.collectAsState()
    val saveTreeName = remember(customSaveTree) {
        customSaveTree?.let { tree ->
            runCatching { DocumentFile.fromTreeUri(context, Uri.parse(tree))?.name }.getOrNull()
        }
    }
    // 用系统文件选择器挑目录，并持久化读写权限（重启后还能往这个目录写）
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        viewModel.setCustomSaveTree(uri.toString())
        Toast.makeText(context, "之后的下载会存到新目录", Toast.LENGTH_SHORT).show()
    }

    IOS26Canvas {
        IOS26StickyPage(
            title = "下载管理",
            onBack = onBack,
            spacedBy = 14.dp,
        ) {
            item {
                IOS26PageHeader("下载管理", "查看、暂停与恢复下载任务", topPadding = 0.dp)
            }

            // ---- 队列设置 ----
            item {
                val courseTable = LocalCourseTableStyle.current
                IOS26Panel(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = if (courseTable) 16.dp else 0.dp,
                                end = if (courseTable) 13.dp else 0.dp,
                                top = if (courseTable) 14.dp else 10.dp,
                                bottom = if (courseTable) 14.dp else 10.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsEntryIcon(SettingsAccent.Blue, NexioIcons.Download)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("同时下载", fontSize = 17.sp, fontWeight = FontWeight.Medium, color = iosLabel())
                            Text("并发数，下批生效", fontSize = 14.sp, color = iosSecondaryLabel(), modifier = Modifier.padding(top = 2.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            (1..4).forEach { n ->
                                val active = concurrency == n
                                Text(
                                    "$n",
                                    fontSize = 14.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) androidx.compose.ui.graphics.Color.White else iosLabel(),
                                    modifier = Modifier
                                        .clip(ContinuousCapsule)
                                        .background(if (active) iosBlue() else iosTertiaryBackground())
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            viewModel.setDownloadConcurrency(n)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    IOS26ListRow(
                        "自动整理",
                        if (autoOrganize) "按平台/日期新建子文件夹（会产生多个相册）" else "关闭，直接存进目标目录，不再新建子文件夹",
                        leading = { SettingsEntryIcon(SettingsAccent.Orange, NexioIcons.Folder) },
                    ) {
                        IOS26Switch(checked = autoOrganize, onCheckedChange = { viewModel.setAutoOrganize(it) })
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    IOS26ListRow(
                        "保存位置",
                        saveTreeName?.let {
                            if (autoOrganize) "自定义目录：$it（按平台/日期建子文件夹）"
                            else "自定义目录：$it（直接存在此目录）"
                        } ?: "默认存到相册 / 视频库的 LinkGrab 文件夹",
                        leading = { SettingsEntryIcon(SettingsAccent.Green, NexioIcons.Store) },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (saveTreeName != null) {
                                IOS26Choice(
                                    label = "恢复默认",
                                    selected = false,
                                    onClick = { viewModel.setCustomSaveTree(null) },
                                )
                            }
                            IOS26Choice(
                                label = if (saveTreeName != null) "更改" else "选择",
                                selected = true,
                                onClick = {
                                    pickFolder.launch(
                                        Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                                            addFlags(
                                                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                                            )
                                        }
                                    )
                                },
                            )
                        }
                    }
                }
            }

            // ---- 任务列表 ----
            if (tasks.isEmpty()) {
                item {
                    IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 24.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(iosTertiaryBackground()),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = NexioIcons.Download,
                                    contentDescription = null,
                                    tint = iosSecondaryLabel().copy(alpha = 0.72f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "还没有下载任务",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = iosLabel(),
                                letterSpacing = (-0.2).sp,
                            )
                            Text(
                                "在首页解析后即可下载",
                                fontSize = 14.sp,
                                color = iosSecondaryLabel(),
                                modifier = Modifier.padding(top = 5.dp),
                            )
                        }
                    }
                }
            } else {
                items(tasks.size, key = { tasks[it].id }) { index ->
                    val task = tasks[index]
                    TaskRow(
                        task = task,
                        onPause = {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            viewModel.pauseTask(task.id)
                        },
                        onResume = {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            viewModel.resumeTask(context, task.id)
                        },
                        onCancel = { viewModel.cancelTask(context, task.id) },
                    )
                    if (index != tasks.lastIndex) IOS26Divider(Modifier.padding(vertical = 4.dp))
                }
            }

            // ---- 清除记录 ----
            if (tasks.any { it.status.isFinished }) {
                item {
                    Text(
                        "清除已完成记录",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = iosBlue(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ContinuousRoundedRectangle(12.dp))
                            .clickable { viewModel.clearFinishedTasks() }
                            .padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: DownloadTaskItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    // 已完成的任务点一下直接打开：以前这里四个按钮全空，存完还得自己去相册翻
    val savedUri = task.savedUri?.takeIf { task.status == DownloadStatus.Success }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (savedUri != null) Modifier.clickable { openSavedMedia(context, savedUri) }
                else Modifier
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 类型图标
        Box(
            Modifier
                .size(38.dp)
                .clip(ContinuousRoundedRectangle(11.dp))
                .background(iosTertiaryBackground()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (task.isVideo) Icons.Default.Movie else Icons.Default.Image,
                contentDescription = null,
                tint = iosSecondaryLabel(),
                modifier = Modifier.size(20.dp),
            )
        }

        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text(
                task.filename,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = iosLabel(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val statusText = when (task.status) {
                DownloadStatus.Queued -> "排队中"
                DownloadStatus.Downloading -> if (task.motionImageUrl != null) "实况照片 · ${task.progress}%" else
                    "${task.progress}% · ${formatBytes(task.downloadedBytes)}/${if (task.totalBytes > 0) formatBytes(task.totalBytes) else "未知"}"
                DownloadStatus.Paused -> if (task.motionImageUrl != null) "已暂停 · 继续时重新封装" else "已暂停 · ${formatBytes(task.downloadedBytes)}${if (task.totalBytes > 0) "/" + formatBytes(task.totalBytes) else ""}"
                DownloadStatus.Success -> "已完成" + if (task.platform != null) " · ${task.platform}" else ""
                DownloadStatus.Failed -> "失败：${task.error ?: "未知错误"}"
                DownloadStatus.Canceled -> "已取消"
            }
            Text(
                statusText,
                fontSize = 13.sp,
                color = when (task.status) {
                    DownloadStatus.Success -> IOSGreen
                    DownloadStatus.Failed -> iosError()
                    DownloadStatus.Downloading -> iosBlue()
                    else -> iosSecondaryLabel()
                },
                modifier = Modifier.padding(top = 2.dp),
            )
            // 细进度条：值走 spring，避免下载进度一格一格"跳"
            if (task.status == DownloadStatus.Downloading || task.status == DownloadStatus.Paused) {
                val animatedProgress by animateFloatAsState(
                    targetValue = (task.progress / 100f).coerceIn(0f, 1f),
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 240f),
                    label = "taskProgress",
                )
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth(0.82f)
                        .height(3.dp)
                        .background(iosTertiaryBackground(), ContinuousCapsule),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(3.dp)
                            .background(iosBlue(), ContinuousCapsule),
                    )
                }
            }
        }

        // 操作按钮
        when (task.status) {
            DownloadStatus.Downloading, DownloadStatus.Queued -> RowButton(Icons.Default.Pause, "暂停", onPause)
            DownloadStatus.Paused -> RowButton(Icons.Default.PlayArrow, "继续", onResume)
            DownloadStatus.Failed -> RowButton(Icons.Default.Refresh, "重试", onResume)
            DownloadStatus.Canceled -> {}
            DownloadStatus.Success -> if (savedUri != null) {
                NexioMenu(
                    show = showMenu,
                    onDismiss = { showMenu = false },
                    backdrop = LocalPageBackdrop.current,
                    items = listOf(
                        DropdownItem(
                            text = "打开",
                            icon = { MenuIcon(Icons.Default.OpenInNew, iosLabel()) },
                            onClick = { openSavedMedia(context, savedUri) },
                        ),
                        DropdownItem(
                            text = "分享",
                            icon = { MenuIcon(Icons.Default.Share, iosLabel()) },
                            onClick = { shareSavedMedia(context, savedUri) },
                        ),
                        DropdownItem(
                            text = "复制保存位置",
                            icon = { MenuIcon(Icons.Default.ContentCopy, iosLabel()) },
                            onClick = { copySavedLocation(context, savedUri) },
                        ),
                    ),
                    trigger = {
                        RowButton(Icons.Default.MoreVert, "更多", onClick = { showMenu = true })
                    },
                )
            }
        }
        if (task.status == DownloadStatus.Downloading || task.status == DownloadStatus.Queued || task.status == DownloadStatus.Paused) {
            RowButton(Icons.Default.Close, "取消", onCancel, tint = iosSecondaryLabel())
        }
    }
}

@Composable
private fun RowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: androidx.compose.ui.graphics.Color = iosLabel(),
) {
    Icon(
        icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier
            .size(34.dp)
            .clip(ContinuousRoundedRectangle(10.dp))
            .clickable(onClick = onClick)
            .padding(7.dp),
    )
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1 shl 20 -> String.format(Locale.CHINA, "%.1fMB", bytes / 1048576.0)
    bytes >= 1 shl 10 -> String.format(Locale.CHINA, "%.0fKB", bytes / 1024.0)
    else -> "${bytes}B"
}

/** 打开已保存的图片/视频：MediaStore uri 直接交给系统（相册、视频播放器都认）。 */
private fun openSavedMedia(context: Context, uriString: String) {
    MediaActions.open(context, Uri.parse(uriString))
}

/** 分享已保存的文件。 */
private fun shareSavedMedia(context: Context, uriString: String) {
    MediaActions.share(context, Uri.parse(uriString))
}

/** 复制形如 “Pictures/LinkGrab/抖音/20261123/xxx.jpg” 的位置，方便去文件管理器里找。 */
private fun copySavedLocation(context: Context, uriString: String) {
    MediaActions.copyLocation(context, Uri.parse(uriString))
}
