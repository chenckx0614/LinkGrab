package com.linkgrab.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.Community
import com.haooz.nexioui.icon.extended.Favorites
import com.haooz.nexioui.icon.extended.Messages
import com.haooz.nexioui.icon.extended.Notes
import com.haooz.nexioui.icon.extended.Report
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import com.linkgrab.app.BuildConfig
import com.linkgrab.app.ui.designsystem.SettingsAccent
import com.linkgrab.app.ui.designsystem.SettingsEntryIcon
import com.linkgrab.app.R
import com.linkgrab.app.ui.glass.IOS26GlassDialog
import com.linkgrab.app.ui.theme.IOS26Button
import com.linkgrab.app.ui.theme.IOS26Canvas
import com.linkgrab.app.ui.theme.IOS26Divider
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.IOS26OutlinedButton
import com.linkgrab.app.ui.theme.IOS26PageHeader
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS26StickyPage
import com.linkgrab.app.ui.theme.iosDisclosureColor
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.util.CrashLogger

/**
 * 关于应用（「我的」→ 二级页）：信息架构移植自 Nexio 课程表的 AboutActivity——
 * 大图标 + 应用名 + 版本号居中，下面是「交流与反馈 / 捐赠支持」与
 * 内嵌更新日志预览（最近 3 条，第一条默认展开，点击收起，chevron 旋转）。
 * 交流与反馈也在本页内展开，不再跳独立页。
 *
 * 项目仓库一行按需求去掉。
 *
 * 踩坑：`painterResource(R.mipmap.ic_launcher)` 会崩——mipmap-anydpi-v26 里
 * ic_launcher 是 adaptive-icon XML，painterResource 不支持该格式，运行时直接
 * 抛异常（进关于页即闪退）。必须走 Drawable + rememberDrawablePainter。
 */
/** 「前往GitHub反馈」直达地址（仿 Nexio 课程表：开 Issues 列表页）。 */
private const val FEEDBACK_ISSUE_URL = "https://github.com/chenckx0614/LinkGrab/issues"

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onNavigateToUpdateLog: () -> Unit,
    onNavigateToDonate: () -> Unit = {},
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    // adaptive-icon XML 不能走 painterResource（运行时崩），也不能交给 coil3
    // （它没有 rememberDrawablePainter）——手动渲染成 Bitmap 最稳。
    val launcherBitmap = remember {
        val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)!!
        // AdaptiveIconDrawable 无固有尺寸（intrinsicWidth 可能为 -1），固定 512 渲染
        val size = maxOf(drawable.intrinsicWidth, drawable.intrinsicHeight).takeIf { it > 0 } ?: 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }

    // 崩溃日志：有记录时在页面里露出入口，方便复制后附在反馈里
    var crashLog by remember { mutableStateOf(CrashLogger.read(context)) }
    var showCrashLog by remember { mutableStateOf(false) }
    // 微信群二维码
    var showGroupQr by remember { mutableStateOf(false) }

    IOS26Canvas {
        IOS26StickyPage(
            title = "关于应用",
            onBack = onBack,
            spacedBy = 12.dp,
        ) {
            item {
                IOS26PageHeader("关于应用", "了解 LinkGrab 的版本与来历。", topPadding = 0.dp)
            }

            // ===== 应用身份：大图标 + 应用名 + 版本（Nexio 同构） =====
            item {
                Column(
                    Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // 两种主题都用合成后的 adaptive icon（背景铺满 + logo 居中），
                    // 再按各自的设计语言裁圆角。直接用 foreground 前景层会得到一张
                    // 直角方图 —— 前景只占视口中间约 96%，四周是透明边距，没有圆角
                    // 也没有背景，看起来就是个切方的方块。
                    Image(
                        bitmap = launcherBitmap,
                        contentDescription = "LinkGrab 图标",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(ContinuousRoundedRectangle(20.dp)),
                    )
                    Text(
                        "LinkGrab",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = iosLabel(),
                        modifier = Modifier.padding(top = 12.dp, bottom = 5.dp),
                    )
                    Text(
                        "v${BuildConfig.VERSION_NAME}-${BuildConfig.VERSION_CODE}",
                        fontSize = 14.sp,
                        color = iosSecondaryLabel(),
                    )
                }
            }

            // ===== 卡片1：反馈与建议（GitHub Issues，仿 Nexio 课程表 CommunicationScreen）/ 捐赠支持 =====
            item {
                IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    // 微信群：反馈的主渠道，放在 GitHub 上面（大多数人不用 GitHub）
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                showGroupQr = true
                            }
                            .padding(horizontal = 4.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsEntryIcon(SettingsAccent.Green, NexioIcons.Messages)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "加入群",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = iosLabel(),
                            )
                            Text(
                                "扫码进微信群，问题和建议都可以直接说",
                                fontSize = 14.sp,
                                color = iosSecondaryLabel(),
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = iosDisclosureColor(),
                            modifier = Modifier.size(IOS26IconSize.Disclosure),
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 2.dp))
                    // 仿 hyper_schedule「前往GitHub反馈」ArrowPreference：
                    // 标题 + 小字说明 + 右箭头，点击直达 GitHub Issues。
                    val uriHandler = LocalUriHandler.current
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                uriHandler.openUri(FEEDBACK_ISSUE_URL)
                            }
                            .padding(horizontal = 4.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsEntryIcon(SettingsAccent.Blue, NexioIcons.Community)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "前往GitHub反馈",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = iosLabel(),
                            )
                            Text(
                                "在GitHub Issues提交反馈和建议",
                                fontSize = 14.sp,
                                color = iosSecondaryLabel(),
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = iosDisclosureColor(),
                            modifier = Modifier.size(IOS26IconSize.Disclosure),
                        )
                    }
                    IOS26Divider(Modifier.padding(vertical = 2.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                onNavigateToDonate()
                            }
                            .padding(horizontal = 4.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsEntryIcon(SettingsAccent.Red, NexioIcons.Favorites)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "捐赠支持",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = iosLabel(),
                            modifier = Modifier.weight(1f),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "请作者喝杯咖啡",
                                fontSize = 14.sp,
                                color = iosSecondaryLabel(),
                            )
                            Spacer(Modifier.width(6.dp))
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

            // ===== 上次崩溃（仅在有记录时出现） =====
            crashLog?.let { log ->
                item {
                    IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    showCrashLog = true
                                }
                                .padding(horizontal = 4.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingsEntryIcon(SettingsAccent.Orange, NexioIcons.Report)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "上次运行出过错",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = iosLabel(),
                                )
                                Text(
                                    "点击查看错误信息，复制后可以附在反馈里",
                                    fontSize = 14.sp,
                                    color = iosSecondaryLabel(),
                                    modifier = Modifier.padding(top = 4.dp),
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
                }
            }

            // ===== 卡片2：更新日志入口 + 内嵌最近 3 条（第一条默认展开） =====
            item {
                val recent = recentLogs.take(3)
                IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                onNavigateToUpdateLog()
                            }
                            .padding(horizontal = 4.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsEntryIcon(SettingsAccent.Indigo, NexioIcons.Notes)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "更新日志",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = iosLabel(),
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = iosDisclosureColor(),
                            modifier = Modifier.size(IOS26IconSize.Disclosure),
                        )
                    }
                    recent.forEachIndexed { index, entry ->
                        var expanded by remember(entry.version) { mutableStateOf(index == 0) }
                        if (index > 0) {
                            IOS26Divider(Modifier.padding(vertical = 2.dp))
                        }
                        ExpandableSection(
                            expanded = expanded,
                            onToggle = { expanded = !expanded },
                            header = {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "v${entry.version}",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = iosLabel(),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        entry.date,
                                        fontSize = 14.sp,
                                        color = iosSecondaryLabel(),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                            },
                        ) {
                            Column(
                                Modifier.padding(start = 6.dp, end = 4.dp, bottom = 12.dp),
                            ) {
                                entry.changes.forEach { change ->
                                    Row(Modifier.padding(bottom = 2.dp)) {
                                        Text(
                                            "• ",
                                            fontSize = 14.sp,
                                            lineHeight = 22.sp,
                                            color = iosSecondaryLabel(),
                                        )
                                        Text(
                                            change,
                                            fontSize = 14.sp,
                                            lineHeight = 22.sp,
                                            color = iosSecondaryLabel(),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "解析服务由第三方网络接口提供，具体可用性取决于平台页面和网络环境。",
                    fontSize = 12.sp,
                    color = iosSecondaryLabel(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }

    if (showGroupQr) {
        IOS26GlassDialog(onDismissRequest = { showGroupQr = false }) {
            Text(
                "欢迎加入微信群来反馈",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = iosLabel(),
            )
            Text(
                "有建议或问题，进群直接说，作者就在群里。",
                fontSize = 13.sp,
                color = iosSecondaryLabel(),
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.size(14.dp))
            // 二维码原图 750×1084，按自身比例铺满宽度 —— 不裁不拉伸，
            // 否则二维码变形会扫不出来。
            val qrPainter = painterResource(R.drawable.wechat_group_qr)
            val qrRatio = with(qrPainter.intrinsicSize) {
                if (width > 0f && height > 0f) width / height else 750f / 1084f
            }
            Image(
                painter = qrPainter,
                contentDescription = "微信群二维码",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(qrRatio)
                    .clip(ContinuousRoundedRectangle(12.dp)),
            )
            Text(
                "二维码有有效期，扫不进就在这里反馈一下，我会换新码。",
                fontSize = 12.sp,
                color = iosSecondaryLabel(),
                modifier = Modifier.padding(top = 10.dp),
            )
            Spacer(Modifier.size(16.dp))
            IOS26Button(
                text = "知道了",
                onClick = { showGroupQr = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showCrashLog) {
        val log = crashLog.orEmpty()
        IOS26GlassDialog(onDismissRequest = { showCrashLog = false }) {
            Text(
                "错误日志",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = iosLabel(),
            )
            Text(
                "把这段内容复制到反馈里，能让问题定位快很多",
                fontSize = 13.sp,
                color = iosSecondaryLabel(),
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.size(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    log,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = iosSecondaryLabel(),
                )
            }
            Spacer(Modifier.size(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IOS26OutlinedButton(
                    text = "清空",
                    onClick = {
                        CrashLogger.clear(context)
                        crashLog = null
                        showCrashLog = false
                    },
                    modifier = Modifier.weight(1f),
                )
                IOS26Button(
                    text = "复制",
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("crash", log))
                        Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
                        showCrashLog = false
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
