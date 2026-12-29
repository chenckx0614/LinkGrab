package com.linkgrab.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import com.linkgrab.app.ui.theme.LocalPageBackdrop
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.basic.ArrowUpDown
import com.haooz.nexioui.icon.extended.Alarm
import com.haooz.nexioui.icon.extended.Background
import com.haooz.nexioui.icon.extended.Download
import com.haooz.nexioui.icon.extended.HorizontalSplit
import com.haooz.nexioui.icon.extended.Info
import com.haooz.nexioui.icon.extended.Layers
import com.haooz.nexioui.icon.extended.Link
import com.haooz.nexioui.icon.extended.Paste
import com.haooz.nexioui.icon.extended.Theme
import com.haooz.nexioui.icon.extended.Update
import com.linkgrab.app.ui.designsystem.SettingsAccent
import com.linkgrab.app.ui.designsystem.SettingsEntryIcon
import com.linkgrab.app.ui.theme.LocalCourseTableStyle
import com.linkgrab.app.ui.glass.MaterialMenu
import com.linkgrab.app.ui.glass.NexioRowMenu
import com.linkgrab.app.ui.glass.materialEntries
import com.linkgrab.app.ui.glass.materialLabel
import androidx.compose.runtime.mutableFloatStateOf
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.linkgrab.app.BuildConfig
import com.linkgrab.app.ui.theme.IOS26Button
import com.linkgrab.app.ui.theme.IOS26Canvas
import com.linkgrab.app.ui.theme.IOS26Choice
import com.linkgrab.app.ui.theme.IOS26Divider
import com.linkgrab.app.ui.theme.IOS26ListRow
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.IOS26PageHeader
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS26StickyPage
import com.linkgrab.app.ui.theme.IOS26Switch
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosGroupedBackground
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.iosDisclosureColor
import com.linkgrab.app.ui.designsystem.bottomBarClearance
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: (() -> Unit)? = null,
    onNavigateToUpdateSettings: () -> Unit = {},
    onNavigateToDownloads: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
) {
    val context = LocalContext.current
    val colorMode by viewModel.colorMode.collectAsState()
    val material by viewModel.material.collectAsState()
    val monetColor by viewModel.monetColor.collectAsState()
    val liveUpdates by viewModel.liveUpdatesEnabled.collectAsState()
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) viewModel.toggleLiveUpdates(true) }

    IOS26Canvas {
        // 设置已作为二级页从底栏右侧圆钮一镜到底展开；带返回按钮时用二级页默认底距。
        var materialExpanded by remember { mutableStateOf(false) }
        var modeExpanded by remember { mutableStateOf(false) }
        // 菜单展开与收起动画期间继续录制，玻璃面板底下首帧就有内容可采样
        var materialFraction by remember { mutableFloatStateOf(0f) }
        var modeFraction by remember { mutableFloatStateOf(0f) }
        IOS26StickyPage(
            title = "设置",
            onBack = onBack,
            bottomSpacing = if (onBack != null) 28.dp else bottomBarClearance(),
            recordBackdrop = materialExpanded || modeExpanded || materialFraction > 0.01f || modeFraction > 0.01f,
        ) {
            item { IOS26PageHeader("设置", "让 LinkGrab 更符合你的使用习惯。", topPadding = 0.dp) }

            // 分组标题语言与二级页（更新设置/关于应用）统一：
            // panel 外 14sp 中性色小标题，panel 内不再放 20sp 大标题。
            item {
                SectionLabel("通知")
                IOS26Panel(Modifier.fillMaxWidth()) {
                    IOS26ListRow(
                        "实时状态通知",
                        "下载和解析时显示进度",
                        leading = { SettingsEntryIcon(SettingsAccent.Red, NexioIcons.Alarm) },
                    ) {
                        IOS26Switch(
                            checked = liveUpdates,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                else
                                    viewModel.toggleLiveUpdates(enabled)
                            },
                        )
                    }
                    if (liveUpdates) {
                        Spacer(Modifier.padding(top = 8.dp))
                        IOS26Button(
                            "发送测试通知",
                            { viewModel.testLiveUpdates() },
                            // 柔光档卡片没有统一内缩，按钮自己补上左右留白
                            Modifier
                                .then(
                                    if (LocalCourseTableStyle.current) Modifier.padding(horizontal = 16.dp)
                                    else Modifier,
                                )
                                .fillMaxWidth()
                                .padding(bottom = if (LocalCourseTableStyle.current) 14.dp else 0.dp),
                        )
                    }
                }
            }

            item {
                SectionLabel("外观")
                IOS26Panel(Modifier.fillMaxWidth()) {
                    // 应用材质效果：玻璃下拉从行尾的「当前档位 + 箭头」原位长出来（见 MaterialMenu）
                    val materialHaptic = LocalHapticFeedback.current
                    MaterialMenu(
                        expanded = materialExpanded,
                        onExpandedChange = { materialExpanded = it },
                        selected = material ?: GlassMaterialLevel.SOFT,
                        onSelect = { viewModel.setMaterial(it) },
                        onFractionChange = { materialFraction = it },
                        trailing = {
                            Text(
                                materialLabel(material),
                                color = iosSecondaryLabel(),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                            // 与库里下拉一致：上下小箭头，不用右向 chevron
                            Image(
                                imageVector = NexioIcons.Basic.ArrowUpDown,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(iosDisclosureColor()),
                                modifier = Modifier.size(width = 10.dp, height = 16.dp),
                            )
                        },
                    ) { trailingSlot ->
                        IOS26ListRow(
                            "应用材质效果",
                            "底栏、按钮和菜单的玻璃质感",
                            onClick = {
                                materialHaptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                materialExpanded = !materialExpanded
                            },
                            leading = { SettingsEntryIcon(SettingsAccent.Purple, NexioIcons.Layers) },
                        ) {
                            trailingSlot()
                        }
                    }
                    // 深色模式：下载源同款下拉选择（点击展开、当前项打勾、选中即收起）
                    val modeName = when (colorMode) { 0 -> "跟随系统"; 2 -> "深色"; else -> "浅色" }
                    val hapticFeedback = LocalHapticFeedback.current
                    // 深色模式：和材质下拉同一套（从行尾原位长出来，当前项打勾）
                    NexioRowMenu(
                        show = modeExpanded,
                        onDismiss = { modeExpanded = false },
                        items = listOf(
                            DropdownItem("跟随系统", selected = colorMode == 0, onClick = { viewModel.setColorMode(0) }),
                            DropdownItem("浅色", selected = colorMode == 1, onClick = { viewModel.setColorMode(1) }),
                            DropdownItem("深色", selected = colorMode == 2, onClick = { viewModel.setColorMode(2) }),
                        ),
                        backdrop = LocalPageBackdrop.current,
                        onFractionChange = { modeFraction = it },
                        trailing = {
                            Text(
                                modeName,
                                color = iosSecondaryLabel(),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                            Image(
                                imageVector = NexioIcons.Basic.ArrowUpDown,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(iosDisclosureColor()),
                                modifier = Modifier.size(width = 10.dp, height = 16.dp),
                            )
                        },
                    ) { trailingSlot ->
                        IOS26ListRow(
                            "深色模式",
                            "控制应用的明暗外观",
                            onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                modeExpanded = !modeExpanded
                            },
                            leading = { SettingsEntryIcon(SettingsAccent.Indigo, NexioIcons.Theme) },
                        ) {
                            trailingSlot()
                        }
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    IOS26ListRow(
                        "莫奈取色",
                        "按钮和开关取系统壁纸的颜色",
                        leading = { SettingsEntryIcon(SettingsAccent.Cyan, NexioIcons.Background) },
                    ) {
                        IOS26Switch(checked = monetColor, onCheckedChange = { viewModel.setMonetColor(it) })
                    }
                }
            }

            item {
                SectionLabel("通用")
                IOS26Panel(Modifier.fillMaxWidth()) {
                    // 工具箱网页类工具的打开方式：应用内 or 系统浏览器
                    val toolboxBrowser by viewModel.toolboxOpenInBrowser.collectAsState()
                    val switchHaptic = LocalHapticFeedback.current
                    IOS26ListRow(
                        "工具用浏览器打开",
                        if (toolboxBrowser) "工具箱网页（含消消乐）用系统浏览器打开" else "工具箱网页在应用内打开",
                        leading = { SettingsEntryIcon(SettingsAccent.Blue, NexioIcons.Link) },
                    ) {
                        IOS26Switch(
                            checked = toolboxBrowser,
                            onCheckedChange = { enabled ->
                                switchHaptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                viewModel.setToolboxOpenInBrowser(enabled)
                            },
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    // 剪贴板自动识别：回前台时把复制的分享链接变成一张「立即解析」卡片
                    val clipboardDetect by viewModel.clipboardDetect.collectAsState()
                    IOS26ListRow(
                        "剪贴板自动识别",
                        if (clipboardDetect) "回到应用时自动识别复制的分享链接" else "只在你点「从剪贴板粘贴」时读取",
                        leading = { SettingsEntryIcon(SettingsAccent.Orange, NexioIcons.Paste) },
                    ) {
                        IOS26Switch(
                            checked = clipboardDetect,
                            onCheckedChange = { enabled ->
                                switchHaptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                viewModel.setClipboardDetect(enabled)
                            },
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    // 手势切页：关掉后主界面左右滑动不再切换页面
                    val swipeSwitchPages by viewModel.swipeSwitchPages.collectAsState()
                    IOS26ListRow(
                        "左右滑动切换页面",
                        if (swipeSwitchPages) "在主界面左右滑动即可切换页面" else "只能通过点底栏切换页面",
                        leading = { SettingsEntryIcon(SettingsAccent.Green, NexioIcons.HorizontalSplit) },
                    ) {
                        IOS26Switch(
                            checked = swipeSwitchPages,
                            onCheckedChange = { enabled ->
                                switchHaptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                viewModel.setSwipeSwitchPages(enabled)
                            },
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    // 检查更新挪进「更新设置」二级页，这里只留一行入口带版本号
                    IOS26ListRow(
                        "更新设置",
                        "当前版本 v${BuildConfig.VERSION_NAME}",
                        onClick = onNavigateToUpdateSettings,
                        leading = { SettingsEntryIcon(SettingsAccent.Green, NexioIcons.Update) },
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = iosDisclosureColor(),
                            modifier = Modifier.size(IOS26IconSize.Disclosure),
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    // 「下载管理」：任务队列实时视图（暂停/续传/取消）+ 队列设置
                    val activeDownloads by viewModel.downloadTasks.collectAsState()
                    val activeCount = activeDownloads.count {
                        it.status == com.linkgrab.app.viewmodel.DownloadStatus.Queued ||
                            it.status == com.linkgrab.app.viewmodel.DownloadStatus.Downloading
                    }
                    IOS26ListRow(
                        "下载管理",
                        if (activeCount > 0) "$activeCount 个任务进行中" else "暂停、恢复与管理下载任务",
                        onClick = onNavigateToDownloads,
                        leading = { SettingsEntryIcon(SettingsAccent.Blue, NexioIcons.Download) },
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = iosDisclosureColor(),
                            modifier = Modifier.size(IOS26IconSize.Disclosure),
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 4.dp))
                    // 「关于应用」二级页：软件名 / 图标 / 版本 / 更新日志 / 交流与反馈都在里面
                    IOS26ListRow(
                        "关于应用",
                        "版本信息、更新日志与捐赠支持",
                        onClick = onNavigateToAbout,
                        leading = { SettingsEntryIcon(SettingsAccent.Gray, NexioIcons.Info) },
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = iosDisclosureColor(),
                            modifier = Modifier.size(IOS26IconSize.Disclosure),
                        )
                    }
                }
            }
        }
    }
}

/** 分组小标题：与更新设置/关于应用二级页同一语言（panel 外、14sp、中性色）。 */
@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        // 柔光档用课程表的小标题色，跟着卡片一起左移 16dp
        color = if (LocalCourseTableStyle.current) Color(0xFF8F9CAE) else iosSecondaryLabel(),
        modifier = Modifier.padding(start = if (LocalCourseTableStyle.current) 12.dp else 4.dp, top = 4.dp),
    )
}


