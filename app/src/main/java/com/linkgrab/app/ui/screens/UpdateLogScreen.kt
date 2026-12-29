package com.linkgrab.app.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkgrab.app.ui.theme.IOS26Canvas
import com.linkgrab.app.ui.theme.IOS26OutlinedButton
import com.linkgrab.app.ui.theme.IOS26PageHeader
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS26StickyPage
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel

data class UpdateLogItem(val version: String, val date: String, val changes: List<String>)

/**
 * 最近几个版本，进页面就能看到。每条尽量一句话说清，改动少的版本统一写「修复已知问题」。
 *
 * 原始数据仍按发布版本记录；展示时同一天合并成一条，只留当天最新的版本号——
 * 一天里发好几个包时日志列表不再被版本号刷屏。
 */
private val rawRecentLogs = listOf(
    UpdateLogItem("4.0.5", "2026-12-29", listOf(
        "接入金标联盟（ITGSA）统一一镜到底动画，优化图片预览、历史详情与设置页展开收回效果",
        "底栏调整为首页/工具箱双页签与独立圆形设置按钮，长度对齐课程表样式",
        "引导页重做，加入动态背景、弧面翻页与液态玻璃按钮",
        "下载弹窗与实况保存弹窗对齐 NexioUI 风格，历史记录筛选标签升级玻璃胶囊",
        "修复工具箱文叔叔显示不全与奶蛙消消乐顶部残条异常",
        "修复点击设置按钮时图标尺寸瞬间缩小的问题",
    )),
    UpdateLogItem("4.0.4", "2026-12-29", listOf(
        "修复小红书实况照片解析成单张静态图、无法保存的问题",
    )),
    UpdateLogItem("4.0.3", "2026-12-25", listOf(
        "修复工具箱「奶蛙消消乐」等网页显示不出来的问题",
        "大幅减少后台无效的玻璃采样录制，全局共享网络连接池，整体更流畅省电",
        "修复选中文字分享到 LinkGrab 无效、冷启动小组件/快捷方式读剪贴板失败",
        "修复网易云/QQ 音乐默认下载无反应，修复夸克/UC 网盘取直链失败",
        "修复下载取消/失败残留半成品、双击继续并发写入与进度异常",
        "修复视频进度条圆点错位、历史详情卡片标题写反、工具页吸顶栏玻璃错位",
        "修复切到非柔光材质后工具箱/下载管理彩色图标消失",
        "修复弹窗打开首帧半分辨率闪烁与后台通知偶发崩溃",
    )),
    UpdateLogItem("4.0.2", "2026-12-06", listOf(
        "删除确认、更新提示等弹窗改成从底部滑上来，和底栏同一种玻璃",
        "在「关于应用」里可以直接扫码加入微信群反馈",
        "修复设置页彩色图标不显示",
    )),
    UpdateLogItem("4.0", "2026-12-03", listOf(
        "设置页重做，每项带彩色图标",
        "历史、下载、更新日志统一成卡片",
        "结果页加上标题和封面缩略图，图片按原比例排列",
        "解析页右上角可以直接进多选",
        "页面切换更快，下拉菜单从行尾就地展开",
        "修复切页、开莫奈取色后底栏丢失模糊",
        "修复深色模式底栏外圈发黑",
        "修复下载完成后通知不消失、偶尔反复弹出",
    )),
    UpdateLogItem("3.4.23", "2026-11-30", listOf(
        "引导页翻页更流畅",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.22", "2026-11-30", listOf(
        "引导页支持返回上一页",
    )),
    UpdateLogItem("3.4.21", "2026-11-30", listOf(
        "引导页完成后平滑进入主界面",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.20", "2026-11-30", listOf(
        "引导页转场重做",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.18", "2026-11-27", listOf(
        "应用固定竖屏显示",
    )),
    UpdateLogItem("3.4.17", "2026-11-27", listOf(
        "新增莫奈取色，按钮跟随壁纸配色",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.16", "2026-11-27", listOf(
        "底栏切换不再绕经中间页",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.15", "2026-11-27", listOf(
        "下载源改为下拉选择",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.14", "2026-11-27", listOf(
        "深色模式改为下拉选择",
        "页面转场换新节奏",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.13", "2026-11-27", listOf(
        "底栏与玻璃圆钮换新，四档材质各有质感",
        "下拉菜单从触发位置展开，支持滑动选择",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.12", "2026-11-26", listOf(
        "底栏换成悬浮胶囊，支持拖动切页",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.11", "2026-11-26", listOf(
        "新增材质效果：柔光玻璃、液态玻璃、清透磨砂、无材质",
        "界面统一为一套外观",
    )),
    UpdateLogItem("3.4.10", "2026-11-26", listOf(
        "赞赏页新增支持者名单",
    )),
    UpdateLogItem("3.4.8", "2026-11-23", listOf(
        "图片转换支持批量选择",
        "视频转音频提速，可中途取消",
        "安装包精简十余兆",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.7", "2026-11-23", listOf(
        "下载文件可直接打开或分享",
        "下载失败自动重试",
        "支持自定义保存目录",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.6", "2026-11-15", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.4.5", "2026-11-13", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.4.4", "2026-11-13", listOf(
        "抖音解析提速",
    )),
    UpdateLogItem("3.4.3", "2026-11-13", listOf(
        "主题统一为柔光玻璃与液态玻璃",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.2", "2026-11-13", listOf(
        "新增柔光玻璃主题",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.1", "2026-11-13", listOf(
        "首页、历史、结果页与工具页统一样式",
        "确认弹窗改为底部弹出",
        "修复已知问题",
    )),
    UpdateLogItem("3.4.0", "2026-11-09", listOf(
        "设置、我的与下载管理换新卡片样式",
        "修复已知问题",
    )),
    UpdateLogItem("3.3.13", "2026-11-08", listOf(
        "抖音解析提速",
    )),
    UpdateLogItem("3.3.12", "2026-11-08", listOf(
        "抖音被拦时自动换通道解析",
        "历史详情页底部固定操作按钮",
        "修复已知问题",
    )),
    UpdateLogItem("3.3.11", "2026-11-08", listOf(
        "抖音解析提速",
    )),
    UpdateLogItem("3.3.10", "2026-11-05", listOf(
        "下载中断后可续传",
    )),
    UpdateLogItem("3.3.9", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.3.8", "2026-11-03", listOf(
        "历史记录可查看详情",
        "详情页从卡片位置展开",
    )),
    UpdateLogItem("3.3.7", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.3.6", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.3.5", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.3.4", "2026-11-03", listOf(
        "类 HyperOS 菜单动画对齐系统节奏",
        "修复已知问题",
    )),
    UpdateLogItem("3.3.3", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.3.2", "2026-11-03", listOf(
        "类 HyperOS、类 ColorOS 圆钮与菜单对齐系统样式",
        "修复已知问题",
    )),
    UpdateLogItem("3.3.1", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.3.0", "2026-11-03", listOf(
        "新增类 ColorOS 界面主题",
        "修复已知问题",
    )),
    UpdateLogItem("3.2.27", "2026-11-03", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.26", "2026-11-02", listOf(
        "修复抖音链接解析失败的问题",
    )),
    UpdateLogItem("3.2.25", "2026-11-02", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.24", "2026-11-02", listOf(
        "类 HyperOS 主题配色优化",
        "修复已知问题",
    )),
    UpdateLogItem("3.2.23", "2026-11-02", listOf(
        "类 HyperOS 主题对齐小米风格",
        "修复已知问题",
    )),
    UpdateLogItem("3.2.22", "2026-11-02", listOf(
        "类 HyperOS 主题按小米风格重做",
    )),
    UpdateLogItem("3.2.21", "2026-11-02", listOf(
        "桌面图标改为满幅样式",
        "修复已知问题",
    )),
    UpdateLogItem("3.2.20", "2026-11-02", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.19", "2026-11-02", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.17", "2026-11-02", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.16", "2026-11-02", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.15", "2026-11-02", listOf(
        "新增类 iOS、类 HyperOS 主题切换",
    )),
    UpdateLogItem("3.2.14", "2026-11-01", listOf(
        "修复部分图文作品无法保存的问题",
    )),
    UpdateLogItem("3.2.13", "2026-11-01", listOf(
        "修复实况图文无法下载的问题",
    )),
    UpdateLogItem("3.2.12", "2026-10-30", listOf(
        "修复带配乐图片无法下载的问题",
    )),
    UpdateLogItem("3.2.10", "2026-10-30", listOf(
        "修复已知问题",
    )),
    UpdateLogItem("3.2.9", "2026-10-29", listOf(
        "反馈支持直达 GitHub Issues",
    )),
    UpdateLogItem("3.2.8", "2026-10-29", listOf(
        "新增问题反馈页面",
    )),
    UpdateLogItem("3.2.7", "2026-10-29", listOf(
        "修复部分图文作品解析失败的问题",
    )),
    UpdateLogItem("3.2.6", "2026-10-29", listOf(
        "修复抖音图集带水印的问题",
    )),
    UpdateLogItem("3.2.5", "2026-10-29", listOf(
        "抖音解析接入官方接口",
        "修复已知问题",
    )),
    UpdateLogItem("3.2.1", "2026-10-28", listOf(
        "修复实况照片在部分相册不动的问题",
    )),
    UpdateLogItem("3.2.0", "2026-10-28", listOf(
        "实况照片可保存为单个文件",
        "历史支持按作者搜索与筛选",
        "支持关闭左右滑动切页",
        "修复已知问题",
    )),
    UpdateLogItem(
        "3.1.0", "2026-10-26", listOf(
            "图片预览支持双击缩放",
            "预览从缩略图位置展开",
            "修复已知问题",
        )
    ),
    UpdateLogItem(
        "3.0.30 – 3.0.33", "2026-10-23 ~ 10-25", listOf(
            "历史支持搜索、筛选与收藏置顶",
            "全应用统一按压震动反馈",
        )
    ),
    UpdateLogItem(
        "3.0.25 – 3.0.29", "2026-10-21", listOf(
            "工具箱新增「网盘直链」，支持夸克 / UC 切换",
            "修复 B 站解析与夸克登录问题",
        )
    ),
    UpdateLogItem(
        "3.0.14 – 3.0.24", "2026-10-18 ~ 10-19", listOf(
            "新增 B 站 / 微博 / 通用网页 / 二维码解析，音乐扩展到网易云、QQ 音乐",
            "工具箱新增「文叔叔」与「文件传输」",
            "剪贴板自动识别分享链接",
        )
    ),
    UpdateLogItem(
        "3.0 – 3.0.12", "2026-10-16 ~ 10-17", listOf(
            "新增下载队列、批量解析与下载内容自动整理",
            "安装包体积大幅精简",
            "引导页重做",
            "增强网页解析稳定性",
        )
    ),
)

/** 更早的版本：按主题归并成几个阶段，默认折叠。 */
private val archiveLogs = listOf(
    UpdateLogItem("2.5.12 – 2.5.40", "2026-10-12 ~ 10-16", listOf(
        "底栏与按钮统一为液态玻璃样式",
        "页面切换改为覆盖式转场",
        "新增捐赠支持、更新设置与关于页面",
        "补齐视频播放与图片预览功能",
        "修复游戏转场、通知与小红书解析问题",
    )),
    UpdateLogItem("2.5.0 – 2.5.11", "2026-10-09 ~ 10-12", listOf(
        "底栏新增 Material 3 风格",
        "图片预览支持左右翻页、双指缩放与实况播放",
        "下载改为直接保存原始文件，更快且不损画质",
        "修复已知问题",
    )),
    UpdateLogItem("2.3.6 – 2.4.0", "2026-09-27", listOf(
        "修复小红书解析不稳定的问题",
        "抖音支持选择保存清晰度",
        "修复已知问题",
    )),
    UpdateLogItem("2.3.0 – 2.3.5", "2026-09-14 ~ 09-27", listOf(
        "新增音乐解析下载（酷我分享链接）",
        "修复已知问题",
    )),
    UpdateLogItem("2.2.0 – 2.2.11", "2026-09-09 ~ 09-12", listOf(
        "重做首次启动引导页，可预览底栏样式",
        "修复已知问题",
    )),
    UpdateLogItem("2.1.0 – 2.1.11", "2026-09-09", listOf(
        "底栏新增 HarmonyOS 7 风格",
        "重构解析结果页，信息展示更清晰",
        "修复已知问题",
    )),
    UpdateLogItem("2.0.0 – 2.0.9", "2026-09-07 ~ 09-09", listOf(
        "解析不再依赖第三方网站，更快更稳",
        "新增小红书实况照片与抖音图文的解析下载",
        "全部页面升级为吸顶导航栏",
        "修复已知问题",
    )),
    UpdateLogItem("1.6.5 – 1.8.3", "2026-08-13 ~ 09-07", listOf(
        "全局界面改为液态玻璃风格",
        "历史记录与更新日志换用新布局",
        "修复已知问题",
    )),
)

/** 同一天只显示一条：版本号取当天最新的，改动把当天所有版本合起来。 */
val recentLogs: List<UpdateLogItem> = rawRecentLogs
    .groupBy { it.date }
    .values
    .map { entries ->
        if (entries.size == 1) {
            entries.first()
        } else {
            UpdateLogItem(
                version = entries.first().version,
                date = entries.first().date,
                changes = entries.flatMap { it.changes }.distinct(),
            )
        }
    }

@Composable
fun UpdateLogScreen(onBack: () -> Unit) {
    // 归档区默认收起：几十条细碎记录会把最近的版本淹没
    var showArchived by remember { mutableStateOf(false) }
    val visible = if (showArchived) recentLogs + archiveLogs else recentLogs

    IOS26Canvas {
        IOS26StickyPage(
            title = "更新日志",
            onBack = onBack,
            spacedBy = 14.dp,
        ) {
            item {
                IOS26PageHeader(
                    "更新日志",
                    if (showArchived) "最近的改动，以及按主题归并的历史版本。"
                    else "LinkGrab 的每一次改进。",
                    topPadding = 0.dp,
                )
            }
            items(visible.size, key = { visible[it].version }) { index ->
                UpdateLogCard(visible[index])
            }
            if (!showArchived) {
                item {
                    IOS26OutlinedButton(
                        text = "查看更早的版本（${archiveLogs.size} 个）",
                        onClick = { showArchived = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateLogCard(item: UpdateLogItem) {
    IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Text(
            "v${item.version}",
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = iosLabel(),
            letterSpacing = (-0.3).sp,
        )
        Text(
            item.date,
            color = iosSecondaryLabel(),
            modifier = Modifier.padding(top = 3.dp),
            fontSize = 14.sp,
        )
        item.changes.forEach {
            Text(
                "•  $it",
                color = iosSecondaryLabel(),
                modifier = Modifier.padding(top = 10.dp),
                fontSize = 14.sp,
            )
        }
    }
}
