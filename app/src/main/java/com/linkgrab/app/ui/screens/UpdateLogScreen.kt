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
    UpdateLogItem("3.4.37", "2026-12-01", listOf(
        "引导页第四页的四张材质图不再各自转动",
        "引导页卡片之间的空档不再误触到主页按钮",
        "解析页右上角点一下直接进多选，再点一下退出",
        "预览页的保存按钮按下时不再闪一圈白光",
        "图片预览关闭时背景跟着一起变清晰，收尾不再闪",
    )),
    UpdateLogItem("3.4.36", "2026-12-01", listOf(
        "解析结果页补上页头标题",
        "图片按原比例排列，只有一张时铺满整行",
        "信息卡左边换成封面缩略图",
        "每张图上的下载按钮换成深色圆底",
        "图片预览的保存按钮做成胶囊，看得见也点得到",
        "预览页的系统栏图标换成浅色",
        "各页大标题与卡片左边线对齐",
    )),
    UpdateLogItem("3.4.35", "2026-12-01", listOf(
        "页面切换动画调快一档，进出更利落",
        "顶栏圆按钮停在页面顶部时不带底色，滑动后才浮出玻璃",
        "设置项图标与文字的间距收窄",
        "历史、下载、更新日志也换成带彩色图标的卡片行",
        "界面底色调成更接近系统设置的灰",
        "工具页的表情图标换成矢量图标",
    )),
    UpdateLogItem("3.4.34", "2026-12-01", listOf(
        "设置页换成课程表那套排版，每项前面带一个彩色小图标",
        "弹窗改成贴底的大圆角面板，按钮不再铺一整块色",
        "这套外观只在柔光玻璃档出现，其他档保持原样",
    )),
    UpdateLogItem("3.4.33", "2026-12-01", listOf(
        "选材质那页改成四张图摆开，各自标着名字",
        "四张图只留下底栏本身，没有多余底框",
        "翻到这一页之后，四张图一张张翻正",
        "深色模式默认换成浅色",
        "跟随系统和深色还在设置里，随时能换",
    )),
    UpdateLogItem("3.4.29", "2026-12-01", listOf(
        "引导页最后一页可以直接选界面材质",
        "四档材质各配一张按住时的底栏样子，点哪档换哪档",
    )),
    UpdateLogItem("3.4.28", "2026-12-01", listOf(
        "液态玻璃材质的底栏换回带折射的那一版，按住时会撑开",
        "深色模式下底栏是黑色玻璃，背景会透出模糊",
    )),
    UpdateLogItem("3.4.23", "2026-11-30", listOf(
        "引导页翻页更流畅",
        "返回上一页时底部按钮不再闪一下",
        "返回上一页时图片不再重影",
    )),
    UpdateLogItem("3.4.22", "2026-11-30", listOf(
        "引导页可以退回上一页",
    )),
    UpdateLogItem("3.4.21", "2026-11-30", listOf(
        "引导页放大时保持圆角，不再变成尖角",
        "引导页完成后收进屏幕，主界面同时弹出来",
    )),
    UpdateLogItem("3.4.20", "2026-11-30", listOf(
        "引导页第一页改回从按钮展开",
        "引导页第二页改成整张卡片翻面",
        "返回上一页时，正在退出的页面不再跟着变暗",
    )),
    UpdateLogItem("3.4.18", "2026-11-27", listOf(
        "应用固定竖屏显示",
    )),
    UpdateLogItem("3.4.17", "2026-11-27", listOf(
        "外观里新增莫奈取色，按钮会取壁纸颜色",
        "开关和按钮不再跟着深色模式反色",
    )),
    UpdateLogItem("3.4.16", "2026-11-27", listOf(
        "底栏切换不会绕经中间那一栏",
        "液态玻璃底栏改成更清透的样式",
    )),
    UpdateLogItem("3.4.15", "2026-11-27", listOf(
        "底栏切换时的回弹收住了",
        "下载源改成下拉选择了",
        "同一天的更新日志合并成一条",
    )),
    UpdateLogItem("3.4.14", "2026-11-27", listOf(
        "点底栏切换页面时选中块不再被拉成长条",
        "深色模式也可以下拉选择了",
        "页面进出动画换成课程表的节奏",
    )),
    UpdateLogItem("3.4.13", "2026-11-27", listOf(
        "底栏换成新库的实现，四档材质各有各的质感",
        "下拉菜单从按钮或那一行的位置长出来",
        "下拉菜单可以按住上下滑动选择",
        "顶栏的搜索、更多和返回按钮换成同一套玻璃圆钮",
        "外观里的材质下拉改在那一行下面展开",
    )),
    UpdateLogItem("3.4.12", "2026-11-26", listOf(
        "底栏换成新的悬浮胶囊",
        "底栏滑块支持拖动切换，快甩可以直接翻页",
        "修复外观里切换材质效果没有反应",
        "外观和引导页不再提供底栏样式",
    )),
    UpdateLogItem("3.4.11", "2026-11-26", listOf(
        "外观设置新增材质效果",
        "材质可选柔光玻璃、液态玻璃、清透磨砂和无材质",
        "底栏、顶栏和弹窗换用新的玻璃效果",
        "原来的两套外观合并为一套，默认柔光玻璃",
    )),
    UpdateLogItem("3.4.10", "2026-11-26", listOf(
        "赞赏页面加上了支持者名单",
        "名单里能看到每个人赞赏了多少",
    )),
    UpdateLogItem("3.4.8", "2026-11-23", listOf(
        "图片转换可以一次选多张",
        "转出来的 BMP 能正常打开了",
        "大图转换不会再把应用撑崩",
        "视频转音频快了很多，中途可以取消",
        "转换完的文件能直接打开或分享",
        "安装包小了十几兆",
    )),
    UpdateLogItem("3.4.7", "2026-11-23", listOf(
        "下载完成的文件可以直接打开或分享",
        "下载失败会自动重试两次",
        "可以自己选保存文件夹",
        "解析时会显示正在进行到哪一步",
        "图集多的时候没那么容易闪退",
        "出错后能在关于页查看错误日志",
    )),
    UpdateLogItem("3.4.6", "2026-11-15", listOf(
        "更新说明太长时不再把按钮挤出屏幕",
    )),
    UpdateLogItem("3.4.5", "2026-11-13", listOf(
        "关于页的应用图标改回圆角",
    )),
    UpdateLogItem("3.4.4", "2026-11-13", listOf(
        "抖音解析更快",
    )),
    UpdateLogItem("3.4.3", "2026-11-13", listOf(
        "柔光玻璃的模糊更自然",
        "不再提供类 HyperOS 和类 ColorOS 主题，选过的会切到柔光玻璃",
    )),
    UpdateLogItem("3.4.2", "2026-11-13", listOf(
        "新增柔光玻璃主题，默认仍是液态玻璃",
        "柔光玻璃的界面风格更统一",
    )),
    UpdateLogItem("3.4.1", "2026-11-13", listOf(
        "首页、历史、解析结果和工具页换成同一套样式",
        "历史筛选改成胶囊按钮",
        "确认弹窗从底部弹出",
    )),
    UpdateLogItem("3.4.0", "2026-11-09", listOf(
        "设置、我的和下载管理换了新的卡片样式",
        "滚动时顶栏才显出背景",
    )),
    UpdateLogItem("3.3.13", "2026-11-08", listOf(
        "抖音解析再快一点",
    )),
    UpdateLogItem("3.3.12", "2026-11-08", listOf(
        "抖音被拦时会自动换条路，不用干等",
        "历史详情页的封面不再占满整屏",
        "历史详情页底部固定了重新解析和打开原链接",
    )),
    UpdateLogItem("3.3.11", "2026-11-08", listOf(
        "抖音解析提速",
    )),
    UpdateLogItem("3.3.10", "2026-11-05", listOf(
        "下载到一半退出，重新打开会接着下",
    )),
    UpdateLogItem("3.3.9", "2026-11-03", listOf(
        "主题选择卡上的名字不再折行",
    )),
    UpdateLogItem("3.3.8", "2026-11-03", listOf(
        "历史记录可以点开看详情了",
        "详情页从卡片位置展开，返回时收回",
    )),
    UpdateLogItem("3.3.7", "2026-11-03", listOf(
        "类HyperOS主题底栏的边缘有了流光",
    )),
    UpdateLogItem("3.3.6", "2026-11-03", listOf(
        "类iOS主题的圆角更顺滑了",
    )),
    UpdateLogItem("3.3.5", "2026-11-03", listOf(
        "修复展开菜单后面板被截断的问题",
    )),
    UpdateLogItem("3.3.4", "2026-11-03", listOf(
        "类 HyperOS 的菜单弹出动画换成系统的展开节奏",
        "类 HyperOS 菜单弹出时背景会压暗",
        "类 ColorOS 的菜单收起节奏更接近系统",
    )),
    UpdateLogItem("3.3.3", "2026-11-03", listOf(
        "修复展开菜单时旁边的搜索按钮被挤走",
    )),
    UpdateLogItem("3.3.2", "2026-11-03", listOf(
        "HyperOS 和 ColorOS 主题的返回键、更多按钮换成系统样式",
        "这两个主题的菜单改为从按钮下方弹出",
    )),
    UpdateLogItem("3.3.1", "2026-11-03", listOf(
        "去掉 HyperOS 主题里卡片逐个浮起的动效",
        "修复类 ColorOS 主题切换后不生效",
        "类 ColorOS 的按钮和列表行按下时触点会亮起来",
    )),
    UpdateLogItem("3.3.0", "2026-11-03", listOf(
        "新增类 ColorOS 界面主题，外观里可以切",
        "类 ColorOS 的列表行是按下变色，按钮是按下缩放",
    )),
    UpdateLogItem("3.2.27", "2026-11-03", listOf(
        "HyperOS 主题下设置项之间不再画分割线",
    )),
    UpdateLogItem("3.2.26", "2026-11-02", listOf(
        "修复抖音链接解析不出来的问题",
        "抖音接口换了字段后不再整批解析失败",
    )),
    UpdateLogItem("3.2.25", "2026-11-02", listOf(
        "修复返回键只剩一个箭头、底下没有那圈玻璃的问题",
        "HyperOS 主题下顶栏的圆钮和白卡区分得更清楚",
    )),
    UpdateLogItem("3.2.24", "2026-11-02", listOf(
        "返回键和右上角菜单恢复成原来的玻璃圆钮",
        "HyperOS 主题的深色页面改成黑底，卡片不再和背景糊在一起",
        "HyperOS 主题的顶栏标题调大一号",
        "HyperOS 主题的蓝色按钮换成小米那支蓝",
    )),
    UpdateLogItem("3.2.23", "2026-11-02", listOf(
        "类 HyperOS 主题的卡片和按钮换成小米那种更顺的弧角",
        "卡片打开页面时会轻轻浮上来，不再一下子闪出来",
        "列表和按钮按下时改成加深底色，形状不再缩小",
        "顶栏标题、列表字号改成和系统设置页一致",
    )),
    UpdateLogItem("3.2.22", "2026-11-02", listOf(
        "HyperOS 主题按小米的界面重做，分组卡片、开关、按钮一起换新",
        "返回键和右上角菜单改成小米的样子",
        "滑动后的顶栏不再透出玻璃，换成实底加一条细线",
    )),
    UpdateLogItem("3.2.21", "2026-11-02", listOf(
        "桌面图标改成满幅样式，四周不再露出一圈底色",
        "放大图标里的猫和相机，小尺寸下更容易认",
    )),
    UpdateLogItem("3.2.20", "2026-11-02", listOf(
        "修复桌面图标边缘多出一圈深色边的问题",
        "修复顶部栏滚动后底色过淡的问题",
    )),
    UpdateLogItem("3.2.19", "2026-11-02", listOf(
        "修复底栏玻璃采样包含自身导致的启动闪退",
    )),
    UpdateLogItem("3.2.17", "2026-11-02", listOf(
        "类 HyperOS 二级页面改为从上层覆盖主页面底栏，并移除设置面板外框线",
    )),
    UpdateLogItem("3.2.16", "2026-11-02", listOf(
        "优化类 HyperOS 顶栏的渐进模糊、按钮遮罩与页面退场效果",
    )),
    UpdateLogItem("3.2.15", "2026-11-02", listOf(
        "新增类 iOS / 类 HyperOS 界面主题切换；类 HyperOS 加入分组卡片、页面转场和跟手返回，底栏沿用原样式",
    )),
    UpdateLogItem("3.2.14", "2026-11-01", listOf(
        "修复部分抖音图文作品被当成视频、没法保存的问题",
    )),
    UpdateLogItem("3.2.13", "2026-11-01", listOf(
        "修复实况图文作品被解析成视频、点了下载没反应的问题",
    )),
    UpdateLogItem("3.2.12", "2026-10-30", listOf(
        "修复带配乐的单张图片解析后无法下载的问题",
    )),
    UpdateLogItem("3.2.10", "2026-10-30", listOf(
        "修复「我的」页「关于应用」下方多出一条分割线的问题",
    )),
    UpdateLogItem("3.2.9", "2026-10-29", listOf(
        "交流与反馈支持直接前往 GitHub Issues",
    )),
    UpdateLogItem("3.2.8", "2026-10-29", listOf(
        "新增反馈问题页面，可带诊断信息一键提 Issue",
    )),
    UpdateLogItem("3.2.7", "2026-10-29", listOf(
        "修复部分图文作品解析失败的问题",
    )),
    UpdateLogItem("3.2.6", "2026-10-29", listOf(
        "修复抖音图集保存的图片带水印的问题",
    )),
    UpdateLogItem("3.2.5", "2026-10-29", listOf(
        "修复返回按钮没有震动反馈的问题",
        "抖音解析接入官方数据接口，成功率更高",
    )),
    UpdateLogItem("3.2.1", "2026-10-28", listOf(
        "修复保存的实况照片在部分相册中不动的问题",
    )),
    UpdateLogItem("3.2.0", "2026-10-28", listOf(
        "实况照片可保存为单个文件，相册中直接播放",
        "保存实况时也可选择图片、视频分开存",
        "历史记录支持按作者搜索，可组合筛选类型和保存状态",
        "再次解析同一链接时，收藏和缓存会保留",
        "修复抖音图集解析后只显示一张图的问题",
        "支持在设置中关闭左右滑动切换页面",
    )),
    UpdateLogItem(
        "3.1.0", "2026-10-26", listOf(
            "图片预览支持双击缩放，单击任意位置退出",
            "预览背景改为毛玻璃，打开时从缩略图位置展开",
            "修复抖音图文只显示封面的问题",
            "修复图片预览无法左右滑动翻页的问题",
        )
    ),
    UpdateLogItem(
        "3.0.30 – 3.0.33", "2026-10-23 ~ 10-25", listOf(
            "历史记录支持搜索、平台筛选与收藏置顶",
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
            "剪贴板自动识别分享链接，下载按平台自动补 Referer",
        )
    ),
    UpdateLogItem(
        "3.0 – 3.0.12", "2026-10-16 ~ 10-17", listOf(
            "新增下载队列、批量解析与下载内容自动整理",
            "安装包体积大幅精简",
            "引导页重做，可选底栏样式",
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
