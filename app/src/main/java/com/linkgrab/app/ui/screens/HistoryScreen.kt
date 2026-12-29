package com.linkgrab.app.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalAnimationSpecApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.ui.theme.LocalCourseTableStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import com.linkgrab.app.ui.motion.ContainerMorphOverlay
import com.linkgrab.app.ui.motion.SharedViewBridge
import com.linkgrab.app.data.model.MediaResult
import com.linkgrab.app.ui.theme.LocalTopBarMaterialAlpha
import com.linkgrab.app.ui.theme.IOS26Button
import com.linkgrab.app.ui.theme.IOS26OutlinedButton
import com.linkgrab.app.ui.theme.iosBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.Animatable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.WindowManager
import kotlin.math.roundToInt
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.linkgrab.app.data.history.HistoryItem
import com.linkgrab.app.ui.theme.IOS26Canvas
import com.linkgrab.app.ui.theme.IOS26Choice
import com.linkgrab.app.ui.theme.IOS26PageHeader
import com.linkgrab.app.ui.theme.IOS26StickyPage
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.IOS27TextField
import com.linkgrab.app.ui.theme.IOSCornerMedium
import com.linkgrab.app.ui.theme.IOSCornerSmall
import com.linkgrab.app.ui.theme.IOSRed
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosCardTitleSize
import com.linkgrab.app.ui.theme.iosCardTitleWeight
import com.linkgrab.app.ui.theme.iosDisclosureColor
import com.linkgrab.app.ui.theme.iosGlass
import com.linkgrab.app.ui.theme.iosGlassStroke
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.isInDarkTheme
import com.linkgrab.app.ui.glass.GlassDialogDangerButton
import com.linkgrab.app.ui.glass.GlassDialogSecondaryButton
import com.linkgrab.app.ui.glass.IOS26GlassDialog
import com.linkgrab.app.ui.glass.MenuIcon
import com.linkgrab.app.ui.glass.NexioMenu
import com.linkgrab.app.ui.glass.rememberLastNonNull
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.iconbutton.IconButton
import com.linkgrab.app.ui.theme.IOS26HeaderHeight
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.iosTertiaryBackground
import com.linkgrab.app.viewmodel.MainViewModel

private fun platformName(raw: String): String = when (raw) {
    "douyin" -> "抖音"
    "xiaohongshu" -> "小红书"
    "bilibili" -> "B站"
    "weibo" -> "微博"
    "web" -> "网页"
    else -> raw
}

private fun historyTypeName(raw: String): String = when (raw) {
    "video" -> "视频"
    "image" -> "图片"
    "audio" -> "音频"
    "unknown" -> "其他"
    else -> raw.ifBlank { "其他" }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(viewModel: MainViewModel, onBack: () -> Unit, onParseUrl: (String) -> Unit) {
    val history by viewModel.allHistory.collectAsState(initial = emptyList())
    val colorMode by viewModel.colorMode.collectAsState()
    val material by viewModel.material.collectAsState()
    val monetColor by viewModel.monetColor.collectAsState()
    val context = LocalContext.current
    val density = LocalDensity.current
    val pageBgArgb = iosBackground().toArgb()
    var platformFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var downloadedOnly by rememberSaveable { mutableStateOf(false) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchMode by rememberSaveable { mutableStateOf(false) }
    val searchFocus = remember { FocusRequester() }
    var selectionMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var pendingDelete by remember { mutableStateOf<List<HistoryItem>?>(null) }
    // 历史详情浮层：点击卡片 → 详情页从卡片原位缩放展开，并同步驱动底层列表纵深退让
    var detailItem by remember { mutableStateOf<HistoryItem?>(null) }
    var detailSnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    val detailBgProgress = remember { mutableFloatStateOf(0f) }
    // 每张卡片的窗口坐标（onGloballyPositioned 持续更新），点开时取当前值做形变起点
    val cardBounds = remember { mutableMapOf<Long, Rect>() }
    // 右上角菜单（玻璃面板从「更多」按钮位置长出来，位置和动画都交给库算）
    var showMenu by remember { mutableStateOf(false) }
    var menuFraction by remember { mutableFloatStateOf(0f) }
    // 菜单玻璃要采样页面内容才有模糊：页面停在顶部时图层默认不录，这里强制录
    val menuVisible = showMenu || menuFraction > 0.01f

    // Every dimension combines with AND; favorite-first sorting is stable.
    val query = searchQuery.trim()
    val filtered = history
        .filter { item ->
            val searchOk = query.isEmpty() ||
                item.title.contains(query, ignoreCase = true) ||
                item.author.contains(query, ignoreCase = true) ||
                item.url.contains(query, ignoreCase = true)
            (platformFilter == null || item.platform == platformFilter) &&
                (typeFilter == null || item.type == typeFilter) &&
                (!downloadedOnly || item.downloaded) &&
                (!favoritesOnly || item.favorite) && searchOk
        }
        .sortedByDescending { it.favorite }
    val visibleIds = filtered.map { it.id }.toSet()
    // Bulk actions are restricted to visible records, even while filters change.
    val visibleSelected = selected.intersect(visibleIds)
    LaunchedEffect(visibleIds) { selected = selected.intersect(visibleIds) }
    // 菜单要对齐到吸顶栏里那颗按钮的基线（状态栏下方）
    val headerTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    fun exitSelection() {
        selectionMode = false
        selected = emptySet()
    }

    // 多选状态下系统返回键先退出多选，而不是直接离开页面
    BackHandler(enabled = selectionMode) { exitSelection() }
    // 菜单展开时返回键先收菜单
    BackHandler(enabled = showMenu) { showMenu = false }
    // 搜索模式下返回键先收搜索（并清掉关键词）
    BackHandler(enabled = searchMode) {
        searchMode = false
        searchQuery = ""
    }

    val historyBlurMaxPx = with(density) { 8.dp.toPx() }
    IOS26Canvas {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val mp = if (detailItem != null) detailBgProgress.floatValue.coerceIn(0f, 1f) else 0f
                    val s = 1f - 0.06f * mp
                    scaleX = s
                    scaleY = s
                    val blurPx = historyBlurMaxPx * mp
                    renderEffect = if (mp > 0.004f && mp < 0.996f && blurPx > 0.3f) {
                        androidx.compose.ui.graphics.BlurEffect(null, blurPx, blurPx, androidx.compose.ui.graphics.TileMode.Clamp)
                    } else {
                        null
                    }
                },
        ) {
        // Opening search returns the lazy list to the top so its input is present
        // even when search was opened while viewing a distant history record.
        key(searchMode) {
        IOS26StickyPage(
            title = if (selectionMode) "已选 ${visibleSelected.size} 项" else "历史记录",
            onBack = { if (selectionMode) exitSelection() else onBack() },
            spacedBy = 10.dp,
            recordBackdrop = menuVisible,
            overlay = { backdrop ->
                // 吸顶栏右侧按钮组：与栏同一条基线（栏高 52dp、按钮 42dp → 顶边内缩 5dp），
                // 右缘留 20dp 与栏内边距对齐。菜单面板的位置由库按这颗按钮算，不用手动补偿。
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(top = headerTopInset + 5.dp, end = 20.dp),
                    contentAlignment = Alignment.TopEnd,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            icon = if (searchMode) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (searchMode) "关闭搜索" else "搜索",
                            onClick = {
                                searchMode = !searchMode
                                if (!searchMode) searchQuery = ""
                            },
                            backdrop = backdrop,
                            containerAlpha = LocalTopBarMaterialAlpha.current,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        NexioMenu(
                            show = showMenu,
                            onDismiss = { showMenu = false },
                            backdrop = backdrop,
                            onFractionChange = { menuFraction = it },
                        fadeTrigger = true,
                            items = buildList {
                                if (selectionMode) {
                                    add(
                                        DropdownItem(
                                            text = if (visibleSelected.size == filtered.size) "取消全选" else "全选",
                                            icon = { MenuIcon(Icons.Default.SelectAll, iosLabel()) },
                                            onClick = {
                                                selected = if (visibleSelected.size == filtered.size) emptySet()
                                                else filtered.map { it.id }.toSet()
                                            },
                                        ),
                                    )
                                    if (visibleSelected.isNotEmpty()) {
                                        val favTargets = filtered.filter { it.id in visibleSelected }
                                        val makeFav = favTargets.any { !it.favorite }
                                        add(
                                            DropdownItem(
                                                text = if (makeFav) "收藏(${visibleSelected.size})" else "取消收藏(${visibleSelected.size})",
                                                icon = {
                                                    MenuIcon(
                                                        if (makeFav) Icons.Default.Star else Icons.Outlined.StarOutline,
                                                        iosLabel(),
                                                    )
                                                },
                                                onClick = {
                                                    favTargets.forEach { viewModel.toggleFavorite(it.id, makeFav) }
                                                },
                                            ),
                                        )
                                        add(
                                            DropdownItem(
                                                text = "删除(${visibleSelected.size})",
                                                icon = { MenuIcon(Icons.Default.Delete, IOSRed) },
                                                onClick = {
                                                    pendingDelete = filtered.filter { it.id in visibleSelected }
                                                },
                                            ),
                                        )
                                    }
                                } else {
                                    add(
                                        DropdownItem(
                                            text = "选择",
                                            icon = { MenuIcon(Icons.Default.Checklist, iosLabel()) },
                                            onClick = {
                                                selectionMode = true
                                                selected = emptySet()
                                            },
                                        ),
                                    )
                                }
                            },
                            trigger = {
                                IconButton(
                                    icon = Icons.Default.MoreVert,
                                    contentDescription = "更多",
                                    onClick = { showMenu = true },
                                    backdrop = backdrop,
                                    containerAlpha = LocalTopBarMaterialAlpha.current,
                                )
                            },
                        )
                    }
                }
            },
        ) {
            item { IOS26PageHeader("历史记录", "查看和继续处理已解析的内容", topPadding = 0.dp) }
            if (searchMode) {
                item {
                    IOS27TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "搜索标题、作者或链接",
                        singleLine = true,
                        modifier = Modifier.focusRequester(searchFocus),
                    )
                    LaunchedEffect(Unit) { searchFocus.requestFocus() }
                }
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IOS26Choice("全部平台", platformFilter == null, onClick = { platformFilter = null })
                    (listOf("douyin", "xiaohongshu", "bilibili", "weibo", "web") +
                        history.map { it.platform }).distinct().forEach { platform ->
                        IOS26Choice(platformName(platform), platformFilter == platform,
                            onClick = { platformFilter = if (platformFilter == platform) null else platform })
                    }
                }
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IOS26Choice("全部类型", typeFilter == null, onClick = { typeFilter = null })
                    (listOf("video", "image") + history.map { it.type }).distinct().forEach { type ->
                        IOS26Choice(historyTypeName(type), typeFilter == type,
                            onClick = { typeFilter = if (typeFilter == type) null else type })
                    }
                    IOS26Choice("已下载", downloadedOnly, onClick = { downloadedOnly = !downloadedOnly })
                    IOS26Choice("★ 收藏", favoritesOnly, onClick = { favoritesOnly = !favoritesOnly })
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${filtered.size} 条记录", color = iosSecondaryLabel(), fontSize = 13.sp)
                    if (query.isNotEmpty() || platformFilter != null || typeFilter != null ||
                        downloadedOnly || favoritesOnly) {
                        IOS26Choice("清除筛选", false, onClick = {
                            searchQuery = ""
                            platformFilter = null
                            typeFilter = null
                            downloadedOnly = false
                            favoritesOnly = false
                        })
                    }
                }
            }
            if (history.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "还没有历史记录",
                                color = iosLabel(),
                                fontSize = iosCardTitleSize(),
                                fontWeight = iosCardTitleWeight(),
                                letterSpacing = (-0.3).sp,
                            )
                            Text(
                                "解析一个链接后，它会出现在这里",
                                color = iosSecondaryLabel(),
                                modifier = Modifier.padding(top = 8.dp),
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            } else if (filtered.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "没有匹配的记录",
                                color = iosLabel(),
                                fontSize = iosCardTitleSize(),
                                fontWeight = iosCardTitleWeight(),
                                letterSpacing = (-0.3).sp,
                            )
                            Text(
                                "换个关键词或筛选条件试试",
                                color = iosSecondaryLabel(),
                                modifier = Modifier.padding(top = 8.dp),
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(filtered, key = { _, item -> item.id }) { _, item ->
                    HistoryCard(
                        item = item,
                        selectionMode = selectionMode,
                        selected = item.id in selected,
                        hiddenForMorph = detailItem?.id == item.id,
                        onBounds = { if (detailItem == null) cardBounds[item.id] = it },
                        onClick = {
                            if (selectionMode) {
                                selected = if (item.id in selected) selected - item.id
                                else selected + item.id
                            } else {
                                val bounds = cardBounds[item.id]
                                val activity = context as? Activity
                                if (
                                    activity != null &&
                                    bounds != null &&
                                    bounds.width > 0f &&
                                    bounds.height > 0f
                                ) {
                                    if (SharedViewBridge.isSupported()) {
                                        HistoryDetailSessionStore.current = HistoryDetailSession(
                                            item = item,
                                            boundsProvider = { cardBounds[item.id] },
                                            colorMode = colorMode,
                                            material = material,
                                            monetColor = monetColor,
                                            onParseUrl = onParseUrl,
                                        )
                                    }
                                    SharedViewBridge.launch(
                                        activity = activity,
                                        intent = HistoryDetailActivity.createIntent(context),
                                        sourceBoundsInWindow = bounds,
                                        cornerRadiusPx = with(density) { 20.dp.toPx() },
                                        backgroundColor = pageBgArgb,
                                        captureFallbackSnapshot = true,
                                        onFallback = { snapshot ->
                                            detailSnapshot = snapshot
                                            detailItem = item
                                        },
                                    )
                                } else {
                                    detailSnapshot = null
                                    detailItem = item
                                }
                            }
                        },
                        onLongClick = {
                            if (selectionMode) {
                                selected = if (item.id in selected) selected - item.id
                                else selected + item.id
                            } else {
                                selectionMode = true
                                selected = setOf(item.id)
                            }
                        },
                    )
                }
            }
        }
        }
        }
        // 历史详情浮层：放在 IOS26Canvas Box 里（与页面同原点，窗口坐标才对得上）
        detailItem?.let { item ->
            HistoryDetailOverlay(
                item = item,
                cardBounds = cardBounds[item.id],
                cardSnapshot = detailSnapshot,
                backgroundProgress = detailBgProgress,
                onClose = {
                    detailItem = null
                    detailSnapshot = null
                    detailBgProgress.floatValue = 0f
                },
                onParseUrl = {
                    detailItem = null
                    detailSnapshot = null
                    detailBgProgress.floatValue = 0f
                    onParseUrl(it)
                },
            )
        }
    }

    // 弹窗常驻：pendingDelete 置 null 后还要靠最后一次的条目把退场动画播完
    val deleteTarget = rememberLastNonNull(pendingDelete)
    deleteTarget?.let { items ->
        IOSDeleteConfirmDialog(
            show = pendingDelete != null,
            count = items.size,
            sampleTitle = items.firstOrNull()?.title.orEmpty(),
            onConfirm = {
                viewModel.deleteHistoryItems(items)
                pendingDelete = null
                exitSelection()
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryCard(
    item: HistoryItem,
    selectionMode: Boolean,
    selected: Boolean,
    hiddenForMorph: Boolean = false,
    onBounds: (Rect) -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    // 选中态的颜色过渡 + 勾选弹跳：硬切会很"廉价"，这里统一走 160ms / 欠阻尼 spring
    val highlight = selectionMode && selected
    // 柔光档跟设置页同一套卡片语言：白实面、20dp 连续圆角、不描边。
    val courseTable = LocalCourseTableStyle.current
    val cardShape: androidx.compose.ui.graphics.Shape =
        if (courseTable) ContinuousRoundedRectangle(20.dp) else IOSCornerMedium
    val coverShape: androidx.compose.ui.graphics.Shape =
        if (courseTable) ContinuousRoundedRectangle(8.dp) else IOSCornerSmall
    val cardBg by androidx.compose.animation.animateColorAsState(
        targetValue = when {
            highlight -> iosBlue().copy(alpha = 0.10f)
            courseTable -> MaterialTheme.colorScheme.surface
            else -> iosGlass()
        },
        animationSpec = tween(160),
        label = "historyCardBg",
    )
    val cardBorder by androidx.compose.animation.animateColorAsState(
        targetValue = when {
            highlight -> iosBlue().copy(alpha = 0.6f)
            courseTable -> Color.Transparent
            else -> iosGlassStroke()
        },
        animationSpec = tween(160),
        label = "historyCardBorder",
    )
    val checkBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) iosBlue() else iosTertiaryBackground(),
        animationSpec = tween(140),
        label = "historyCheckBg",
    )
    val haptic = LocalHapticFeedback.current
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (hiddenForMorph) 0f else 1f }
            .onGloballyPositioned { onBounds(it.boundsInWindow()) }
            .clip(cardShape)
            .background(cardBg)
            .border(0.5.dp, cardBorder, cardShape)
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onClick()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onLongClick()
                },
            )
            .padding(if (courseTable) 16.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectionMode) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(checkBg),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    enter = scaleIn(
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 900f),
                        initialScale = 0.4f,
                    ) + fadeIn(tween(110)),
                    exit = scaleOut(tween(90)) + fadeOut(tween(90)),
                ) {
                    // 原来是 Text("✓") 文字当图标：不同设备字体渲染不一致、深色模式
                    // 也不会跟着主题走。改用真图标。
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Box(Modifier.size(60.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(item.cover).crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(coverShape)
                    .background(iosTertiaryBackground()),
            )
            if (item.favorite) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "已收藏",
                        tint = Color(0xFFFFD60A),
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                item.title,
                maxLines = 1,
                color = iosLabel(),
                fontWeight = FontWeight.Medium,
                fontSize = if (courseTable) 17.sp else 16.sp,
                letterSpacing = (-0.2).sp,
            )
            Text(
                "${platformName(item.platform)} · ${historyTypeName(item.type)}" +
                    if (item.downloaded) " · 已下载" else "",
                color = iosSecondaryLabel(),
                modifier = Modifier.padding(top = 4.dp),
                fontSize = 14.sp,
            )
            if (item.author.isNotBlank()) {
                Text(
                    item.author,
                    color = iosSecondaryLabel(),
                    modifier = Modifier.padding(top = 4.dp),
                    fontSize = 12.sp,
                    maxLines = 2,
                )
            }
        }
        if (!selectionMode) {
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = iosDisclosureColor(),
                modifier = Modifier.size(IOS26IconSize.Disclosure),
            )
        }
    }
}

/**
 * 删除确认弹窗：复用 [IOS26GlassDialog] 外壳（底部弹层 + 四档玻璃材质
 * 由外壳统一处理，这里只负责内容）。
 */
@Composable
private fun IOSDeleteConfirmDialog(
    show: Boolean,
    count: Int,
    sampleTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    IOS26GlassDialog(show = show, onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(IOSRed.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = null,
                tint = IOSRed,
                modifier = Modifier.size(IOS26IconSize.Hero),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            if (count == 1) "删除这条记录？" else "删除这 $count 条记录？",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = iosLabel(),
            letterSpacing = (-0.3).sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            if (count == 1) sampleTitle else "包含「$sampleTitle」等",
            fontSize = 14.sp,
            color = iosSecondaryLabel(),
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassDialogSecondaryButton(
                text = "取消",
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            GlassDialogDangerButton(
                text = "删除",
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 历史详情回退浮层（不支持金标联盟统一动画接口的机型使用）：
 * 采用 [ContainerMorphOverlay] 容器形变：卡片实底无缝展开成全屏，返回时实底精准收回原卡片，
 * 不再出现返回途中提前淡出成透明的问题。
 */
@Composable
private fun HistoryDetailOverlay(
    item: HistoryItem,
    cardBounds: Rect?,
    cardSnapshot: ImageBitmap?,
    backgroundProgress: androidx.compose.runtime.MutableFloatState,
    onClose: () -> Unit,
    onParseUrl: (String) -> Unit,
) {
    val courseTable = LocalCourseTableStyle.current
    val sourceSurface = if (courseTable) MaterialTheme.colorScheme.surface else iosGlass()
    ContainerMorphOverlay(
        sourceBoundsInWindow = cardBounds ?: Rect.Zero,
        startCornerRadiusDp = 20f,
        sourceSurfaceColor = sourceSurface,
        targetSurfaceColor = iosBackground(),
        sourceSnapshot = cardSnapshot,
        backgroundProgress = backgroundProgress,
        backEnabled = true,
        onDismissFinished = onClose,
    ) { requestClose ->
        HistoryDetailContent(
            item = item,
            onBack = { requestClose() },
            onParse = { onParseUrl(item.url) },
        )
    }
}

@Composable
internal fun HistoryDetailContent(
    item: HistoryItem,
    onBack: () -> Unit,
    onParse: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val parseTimeText = remember(item.parseTime) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(item.parseTime))
    }
    // 封面最多占屏幕 42%：竖屏视频封面是 9:16，原比例铺满会把标题和操作
    // 全挤到屏幕外，点开详情几乎只能看到一张图。
    val coverMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.42f).dp
    // 用缓存的结果快照补出「几张图 / 几档画质」这类真正有用的信息
    val facts = remember(item.resultJson) { historyFacts(item) }

    fun copyLink() {
        clipboard?.setPrimaryClip(ClipData.newPlainText("url", item.url))
        Toast.makeText(context, "链接已复制", Toast.LENGTH_SHORT).show()
    }

    fun openLink() {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            Toast.makeText(context, "没有能打开链接的应用", Toast.LENGTH_SHORT).show()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(Modifier.fillMaxWidth()) {
                if (item.cover.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.cover).crossfade(true).build(),
                        contentDescription = null,
                        // 原比例展示，禁止拉伸；超出限高时裁掉底部
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = coverMaxHeight)
                            .clipToBounds(),
                    )
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(iosTertiaryBackground()),
                    )
                }
                // 顶部压一层渐变，保证返回钮在浅色封面上也看得清
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent)
                            )
                        ),
                )
                // 返回钮（44dp 触控区，满足无障碍触控下限）
                Box(
                    Modifier
                        .statusBarsPadding()
                        .padding(8.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "返回",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Column(
                Modifier
                    .navigationBarsPadding()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 18.dp,
                        // 底部留出固定操作条的高度，避免最后一个元素被压住
                        bottom = 96.dp,
                    ),
            ) {
                Text(
                    item.title,
                    color = iosLabel(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.author.isNotBlank()) {
                    Text(
                        item.author,
                        color = iosSecondaryLabel(),
                        modifier = Modifier.padding(top = 6.dp),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    "${platformName(item.platform)} · ${historyTypeName(item.type)} · $parseTimeText",
                    color = iosSecondaryLabel(),
                    modifier = Modifier.padding(top = 6.dp),
                    fontSize = 13.sp,
                )

                // 关键信息用两列小卡：一眼能看出是图集还是视频、缓存在不在
                if (facts.isNotEmpty()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        facts.forEach { (value, label) ->
                            Column(
                                Modifier
                                    .weight(1f)
                                    .clip(IOSCornerSmall)
                                    .background(iosTertiaryBackground())
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    value,
                                    color = iosLabel(),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    label,
                                    color = iosSecondaryLabel(),
                                    modifier = Modifier.padding(top = 2.dp),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // 链接行：点一下复制（不再单设「复制链接」按钮，避免一个功能两个入口）
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .clip(IOSCornerSmall)
                        .background(iosTertiaryBackground())
                        .clickable { copyLink() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        item.url,
                        color = iosSecondaryLabel(),
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "复制链接",
                        tint = iosDisclosureColor(),
                        modifier = Modifier.size(16.dp),
                    )
                }

                if (item.resultJson.isBlank()) {
                    Text(
                        "这条记录没有缓存解析结果，重新解析后可获取下载信息",
                        color = iosSecondaryLabel(),
                        modifier = Modifier.padding(top = 12.dp),
                        fontSize = 13.sp,
                    )
                }
            }
        }

        // 底部固定操作条：不跟着内容滚，滚到哪儿都能直接点
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, iosBackground())
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IOS26Button(
                text = "重新解析",
                onClick = onParse,
                modifier = Modifier.weight(1f),
            )
            IOS26OutlinedButton(
                text = "打开原链接",
                onClick = { openLink() },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 详情页的两列小信息：只挑用户真正关心的（几张图 / 几档画质 / 是否已存本地）。
 * 数据来自历史记录里的结果快照，解析不出来就干脆不显示，不留空占位。
 */
private fun historyFacts(item: HistoryItem): List<Pair<String, String>> {
    val facts = mutableListOf<Pair<String, String>>()
    val snapshot = item.resultJson.takeIf { it.isNotBlank() }?.let {
        runCatching {
            HistoryResultJson.decodeFromString<MediaResult>(it)
        }.getOrNull()
    }
    when {
        snapshot?.images?.isNotEmpty() == true ->
            facts += "${snapshot.images.size} 张" to "图片"
        snapshot?.videoQualities?.isNotEmpty() == true ->
            facts += "${snapshot.videoQualities.size} 档" to "画质"
        item.type.isNotBlank() ->
            facts += historyTypeName(item.type) to "类型"
    }
    if (item.downloaded) facts += "已保存" to "本地"
    return facts.take(2)
}

private val HistoryResultJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

