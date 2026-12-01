package com.linkgrab.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import kotlin.math.roundToInt
import kotlin.math.pow
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.positionInRoot
import com.linkgrab.app.ui.glass.GlassBlurBand
import com.linkgrab.app.ui.glass.LinkGrabGlass
import com.linkgrab.app.ui.glass.GlassSize
import com.linkgrab.app.ui.glass.rememberGlassBlurPx
import com.linkgrab.app.ui.glass.rememberGlassStyle
import com.linkgrab.app.ui.glass.softGlass
import com.linkgrab.app.ui.designsystem.softGlassDockInset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import com.linkgrab.app.ui.theme.IOS26PageHeader
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.haooz.softglass.glass.TokenTone
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.R
import com.linkgrab.app.data.model.MediaResult
import com.linkgrab.app.data.model.MediaType
import com.linkgrab.app.ui.glass.MenuIcon
import com.linkgrab.app.ui.glass.NexioMenu
import com.linkgrab.app.ui.glass.IosChevronLeft
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.iconbutton.IconButton
import com.linkgrab.app.ui.theme.IOS26BlurHeader
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.Info
import com.haooz.nexioui.icon.extended.Photos
import com.haooz.nexioui.icon.extended.Play
import com.linkgrab.app.ui.theme.LocalTopBarMaterialAlpha
import com.linkgrab.app.ui.theme.IOS26Button
import com.linkgrab.app.ui.theme.pageHeaderHeight
import com.linkgrab.app.ui.theme.pageHeaderScrollThresholdPx
import com.linkgrab.app.ui.theme.IOS26IconCapsule
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.IOS26OutlinedButton
import com.linkgrab.app.ui.theme.IOS26Choice
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS27CircularProgressIndicator
import com.linkgrab.app.ui.theme.IOSCornerSmall
import com.linkgrab.app.ui.theme.iosBackground
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosGroupedBackground
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.iosTertiaryBackground
import com.linkgrab.app.ui.theme.rememberBackdropLayerActive
import com.linkgrab.app.viewmodel.DownloadState
import com.linkgrab.app.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ResultScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var pendingLiveSave by remember { mutableStateOf<List<Int>?>(null) }
    val downloadState by viewModel.downloadState.collectAsState()
    val result = uiState.result

    var selectedImageIndex by remember { mutableIntStateOf(0) }
    var showPreview by remember { mutableStateOf(false) }
    // 点击的缩略图在窗口里的位置：预览从它展开、关闭时收回原位
    var previewOriginBounds by remember { mutableStateOf(Rect.Zero) }
    // 预览打开时把背后的页面整体糊掉（毛玻璃遮罩：blur + 半透明着色），
    // 关闭时随收回动画解除。直接对真实内容做 blur，而不是靠遮罩层自己猜。
    val previewBlur = remember { Animatable(0f) }
    LaunchedEffect(showPreview) {
        previewBlur.animateTo(
            if (showPreview) 1f else 0f,
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        )
    }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedImages by remember { mutableStateOf(setOf<Int>()) }
    // 右上角菜单（玻璃面板从「更多」按钮位置长出来，位置和动画都交给库算）
    var showMenu by remember { mutableStateOf(false) }
    var menuFraction by remember { mutableFloatStateOf(0f) }
    // 展开态 or 正在收起的动画中：两者都要保持 backdrop 录制层挂载
    val menuVisible = showMenu || menuFraction > 0.01f
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    // 保存清晰度选择（视频）：默认记住上次选的档位（按 label 匹配，比下标
    // 可靠——不同视频的档位数量不一样），没记住过就用最高档。
    // 仅影响下载的文件，不影响预览播放。
    val preferredQuality by viewModel.preferredQuality.collectAsState()
    var selectedQualityIndex by remember(result?.videoUrl, preferredQuality) {
        mutableIntStateOf(
            result?.videoQualities
                ?.indexOfFirst { it.label == preferredQuality }
                ?.takeIf { it >= 0 } ?: 0
        )
    }

    // 系统返回：先处理弹窗/多选，否则暂停播放器再退出
    BackHandler {
        when {
            showPreview -> showPreview = false
            showMenu -> showMenu = false
            selectionMode -> { selectionMode = false; selectedImages = emptySet() }
            else -> { player?.pause(); onBack() }
        }
    }

    // 保存成功：按钮 morph 成「✓ 已保存」，不再弹 Toast（反馈就在按钮上）
    var justSaved by remember { mutableStateOf(false) }
    LaunchedEffect(downloadState) {
        when (val state = downloadState) {
            is DownloadState.Success -> {
                vibrateDevice(context)
                justSaved = true
                viewModel.resetDownloadState()
                kotlinx.coroutines.delay(1400)
                justSaved = false
            }
            is DownloadState.Error -> {
                Toast.makeText(context, "保存失败: ${state.message}", Toast.LENGTH_SHORT).show()
                viewModel.resetDownloadState()
            }
            is DownloadState.Downloading -> justSaved = false
            else -> {}
        }
    }

    // 转场落地后再挂载重内容，避免进场动画掉帧
    var heavyContentReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(240)
        heavyContentReady = true
    }

    val headerBackdrop = rememberLayerBackdrop()
    // 底栏毛玻璃专用的内容采样层。
    // 千万不能用 AppNavigation 那个 liquidBackdrop：它采样的是整个 NavHost，
    // 而结果页（含这条底栏）就在 NavHost 里 —— 底栏去采样它等于采样自己，
    // 形成循环引用，解析完成进入页面时直接崩溃。这里单独建一层，只记录
    // 内容区（Scaffold 的 content slot 不含 bottomBar），因此不会自引用。
    val contentBackdrop = rememberLayerBackdrop()
    val gridState = androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState()
    val videoScrollState = rememberScrollState()
    val scrollThreshold = pageHeaderScrollThresholdPx()
    val headerScrolled by remember(scrollThreshold) {
        derivedStateOf {
            gridState.firstVisibleItemIndex > 0 ||
                gridState.firstVisibleItemScrollOffset >= scrollThreshold ||
                videoScrollState.value >= scrollThreshold
        }
    }
    // 菜单展开时页面通常停在顶部（没滚动过），录制层默认是卸载的 → 玻璃采
    // 样不到任何内容。把菜单可见性并进条件，展开即强制挂载。
    val backdropLayerActive = rememberBackdropLayerActive(headerScrolled || menuVisible)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // 预览毛玻璃：把 Scaffold 整体（内容 + 吸顶栏 + 底栏）实时模糊，
    // 预览层的半透明着色透出来的就是真正被糊掉的页面
    Box(
        Modifier
            .fillMaxSize()
            .then(if (previewBlur.value > 0.01f) Modifier.blur(18.dp * previewBlur.value) else Modifier),
    ) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = iosBackground(),
        bottomBar = {
            result?.let { safeResult ->
                ResultBottomBar(
                    result = safeResult,
                    backdrop = contentBackdrop,
                    selectionMode = selectionMode,
                    selectedImages = selectedImages,
                    downloadState = downloadState,
                    // 这篇之前存过：主按钮变成「再存一份」，避免重复保存没提示
                    alreadyDownloaded = uiState.alreadyDownloaded,
                    justSaved = justSaved,
                    onCopy = { text ->
                        copyToClipboard(context, text)
                        Toast.makeText(context, "链接已复制", Toast.LENGTH_SHORT).show()
                    },
                    onDownloadAll = { indices ->
                        val timestamp = System.currentTimeMillis()
                        when (safeResult.type) {
                            MediaType.IMAGE -> {
                                if (indices.any { safeResult.livePhotoCandidates(it).isNotEmpty() }) {
                                    pendingLiveSave = indices
                                } else viewModel.downloadImageSelection(context, safeResult, indices, false)
                            }
                            MediaType.VIDEO -> {
                                val quality = safeResult.videoQualities.getOrNull(selectedQualityIndex)
                                val url = quality?.url ?: safeResult.videoUrl
                                val suffix = quality?.label?.let { "_$it" }.orEmpty()
                                url?.let { viewModel.downloadVideo(context, it, "LinkGrab_${timestamp}$suffix.mp4") }
                            }
                            else -> {}
                        }
                        if (selectionMode) { selectionMode = false; selectedImages = emptySet() }
                    },
                    selectedQualityLabel = safeResult.videoQualities.getOrNull(selectedQualityIndex)?.label,
                )
            }
        },
    ) { paddingValues ->
        // 底栏专用采样层：整页常驻录制。底栏在 bottomBar slot 里，不在这棵
        // 树内，所以不会自引用。
        Box(Modifier.fillMaxSize().layerBackdrop(contentBackdrop)) {
            // 吸顶栏 / 右上角菜单专用的一层：只录「页面底色 + 内容」。
            // 吸顶栏与菜单都在这层之外，不会自引用；底色必须在层**内部**，
            // 否则菜单盖住的头部空白区在层里是全透明的，糊过去只能糊到空气。
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (backdropLayerActive) Modifier.layerBackdrop(headerBackdrop) else Modifier)
                    .background(iosBackground()),
            ) {
                if (result == null) {
                    if (!uiState.isLoading) {
                        LaunchedEffect(Unit) { onBack() }
                    }
                    Box(modifier = Modifier.fillMaxSize().padding(top = topInset + pageHeaderHeight())) {
                        ResultLoadingSkeleton()
                    }
                } else {
                    when (result.type) {
                        MediaType.IMAGE -> ImageResultBody(
                            result = result,
                            gridState = gridState,
                            heavyContentReady = heavyContentReady,
                            selectionMode = selectionMode,
                            selectedImages = selectedImages,
                            onToggleSelection = { selectionMode = !selectionMode; selectedImages = emptySet() },
                            onImageClick = { index, bounds ->
                                if (selectionMode) {
                                    selectedImages = if (selectedImages.contains(index)) selectedImages - index else selectedImages + index
                                } else {
                                    selectedImageIndex = index
                                    previewOriginBounds = bounds
                                    showPreview = true
                                }
                            },
                            onDownloadLive = { index ->
                                pendingLiveSave = listOf(index)
                            },
                            onDownloadImage = { index, imageUrl ->
                                viewModel.downloadImage(context, imageUrl, "LinkGrab_${System.currentTimeMillis()}_$index.jpg")
                            },
                            bottomPadding = paddingValues.calculateBottomPadding(),
                        )
                        MediaType.VIDEO -> VideoResultBody(
                            result = result,
                            scrollState = videoScrollState,
                            heavyContentReady = heavyContentReady,
                            onPlayerCreated = { player = it },
                            bottomPadding = paddingValues.calculateBottomPadding(),
                            selectedQualityIndex = selectedQualityIndex,
                            onSelectQuality = { index ->
                                selectedQualityIndex = index
                                // 记住这次选的档位，下次解析视频默认用它
                                result.videoQualities.getOrNull(index)?.label
                                    ?.let { viewModel.setPreferredQuality(it) }
                            },
                        )
                        MediaType.UNKNOWN -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("无法识别的内容类型", color = iosSecondaryLabel(), fontSize = 15.sp)
                        }
                    }
                }
            }

            val headerMaterialAlpha by animateFloatAsState(
                targetValue = if (headerScrolled) 1f else 0f,
                animationSpec = tween(com.linkgrab.app.ui.designsystem.LinkGrabUi.MaterialDuration),
                label = "resultHeaderAlpha",
            )
            IOS26BlurHeader(
                title = when {
                    result == null -> "解析结果"
                    selectionMode -> "已选 ${selectedImages.size} 项"
                    else -> "解析结果"
                },
                backdrop = headerBackdrop,
                scrolled = headerScrolled,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = {
                    if (selectionMode) { selectionMode = false; selectedImages = emptySet() }
                    else { player?.pause(); onBack() }
                },
            )
            // 右上角菜单：与历史记录同一个控件（玻璃面板从按钮位置长出来）。
            // 它不在 IOS26BlurHeader 里，得自己把材质可见度推下去，否则页面没滚动时
            // 这颗圆钮会一直顶着玻璃底。
            if (result?.type == MediaType.IMAGE && result.images.size > 1) {
                // 吸顶栏右侧：栏高 52dp、按钮 42dp → 顶边内缩 5dp；右缘与栏内边距 20dp 对齐
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(top = topInset + 5.dp, end = 20.dp),
                    contentAlignment = Alignment.TopEnd,
                ) {
                    NexioMenu(
                        show = showMenu,
                        onDismiss = { showMenu = false },
                        backdrop = headerBackdrop,
                        onFractionChange = { menuFraction = it },
                        fadeTrigger = true,
                        items = buildList {
                            if (selectionMode) {
                                add(
                                    DropdownItem(
                                        text = if (selectedImages.size == result.images.size) "取消全选" else "全选",
                                        icon = { MenuIcon(Icons.Default.SelectAll, iosLabel()) },
                                        onClick = {
                                            selectedImages = if (selectedImages.size == result.images.size) {
                                                emptySet()
                                            } else {
                                                result.images.indices.toSet()
                                            }
                                        },
                                    ),
                                )
                                add(
                                    DropdownItem(
                                        text = "完成",
                                        icon = { MenuIcon(Icons.Default.Check, iosLabel()) },
                                        onClick = {
                                            selectionMode = false
                                            selectedImages = emptySet()
                                        },
                                    ),
                                )
                            } else {
                                add(
                                    DropdownItem(
                                        text = "选择",
                                        icon = { MenuIcon(Icons.Default.Checklist, iosLabel()) },
                                        onClick = {
                                            selectionMode = true
                                            selectedImages = emptySet()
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
                                backdrop = headerBackdrop,
                                containerAlpha = headerMaterialAlpha,
                            )
                        },
                    )
                }
            }
        }
    }
    }

    if (showPreview && result?.type == MediaType.IMAGE) {
        ImagePreviewOverlay(
            images = result.images,
            livePhotos = result.livePhotos,
            initialIndex = selectedImageIndex,
            originBounds = previewOriginBounds,
            onClose = { showPreview = false },
            onDownload = { index ->
                viewModel.downloadImage(context, result.images[index], "LinkGrab_${System.currentTimeMillis()}_$index.jpg")
            },
            onDownloadLive = { index ->
                pendingLiveSave = listOf(index)
            },
        )
    }
    pendingLiveSave?.let { indices ->
        result?.let { media ->
            LivePhotoSaveDialog(
                count = indices.count { media.livePhotoCandidates(it).isNotEmpty() },
                onDismiss = { pendingLiveSave = null },
                onSave = { motion ->
                    viewModel.downloadImageSelection(context, media, indices, motion)
                    pendingLiveSave = null
                },
            )
        }
    }
}

@Composable
private fun ImageResultBody(
    result: MediaResult,
    gridState: androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState,
    heavyContentReady: Boolean,
    selectionMode: Boolean,
    selectedImages: Set<Int>,
    onToggleSelection: () -> Unit,
    onImageClick: (Int, Rect) -> Unit,
    onDownloadLive: (Int) -> Unit,
    onDownloadImage: (Int, String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // 每张图的真实宽高比（加载成功后回填）。加载前按 3:4 竖图占位 —— 网格是
    // 瀑布流而不是等高方块：1:1 会把竖版笔记裁掉四分之一，图还是原样更好看。
    val aspectByUrl = remember { androidx.compose.runtime.mutableStateMapOf<String, Float>() }
    // 页头 + 信息卡也是列表的一行（整宽），跟着一起滚 —— 放在列表外面的话
    // 大标题固定在原地，会被浮上来的吸顶小标题叠住。
    LazyVerticalStaggeredGrid(
        state = gridState,
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = topInset + pageHeaderHeight(),
            bottom = bottomPadding + 16.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalItemSpacing = 10.dp,
        modifier = Modifier.fillMaxSize(),
    ) {
        item(
            key = "resultHeader",
            span = androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan.FullLine,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                IOS26PageHeader("解析结果", topPadding = 0.dp)
                ResultMetaCard(result = result)
            }
        }
        result.images.forEachIndexed { index, imageUrl ->
            item(
                key = imageUrl,
                // 只有一张图时铺满整行：半宽显示长图太小，也没必要留空半列
                span = if (result.images.size == 1) {
                    androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan.FullLine
                } else {
                    androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan.SingleLane
                },
            ) {
                val isLive = result.isLivePhoto(index)
                // 记录缩略图在窗口里的边界，供预览页做「从缩略图展开」转场
                var itemBounds by remember { mutableStateOf(Rect.Zero) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectByUrl[imageUrl] ?: (3f / 4f))
                        .clip(IOSCornerSmall)
                        .background(iosTertiaryBackground())
                        .onGloballyPositioned { itemBounds = it.boundsInRoot() }
                        .clickable { onImageClick(index, itemBounds) },
                ) {
                    if (heavyContentReady) {
                        AsyncImage(
                            // 缩略图只需格子那么大：不设解码尺寸会按原图（常见 1080x1920+）
                            // 解码，二三十张一起就是几百 MB 内存，低端机直接 OOM
                            model = ImageRequest.Builder(context).data(imageUrl)
                                .size(720, 720).crossfade(true).build(),
                            contentDescription = "图片 ${index + 1}",
                            contentScale = ContentScale.Crop,
                            onSuccess = { state ->
                                val s = state.painter.intrinsicSize
                                if (s.width > 1f && s.height > 1f) {
                                    // 极端长图/长横幅收一收，格子里不至于抽出细条
                                    aspectByUrl[imageUrl] = (s.width / s.height).coerceIn(0.62f, 1.6f)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (isLive && !selectionMode) {
                        LiveBadge(modifier = Modifier.align(Alignment.TopStart))
                    }
                    if (selectionMode) {
                        SelectionIndicator(
                            selected = selectedImages.contains(index),
                            order = selectedImages.indexOf(index).takeIf { it >= 0 }?.plus(1),
                            modifier = Modifier.align(Alignment.TopStart),
                        )
                    } else {
                        Row(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isLive) {
                                SmallRoundButton(
                                    onClick = { onDownloadLive(index) },
                                    bg = iosBlue().copy(alpha = 0.9f),
                                    content = {
                                        // 原来是 Text("▶") 文字当图标；改用"实况照片"语义的图标
                                        Icon(
                                            Icons.Default.MotionPhotosOn,
                                            contentDescription = "下载实况照片",
                                            tint = Color.White,
                                            modifier = Modifier.size(IOS26IconSize.Inline),
                                        )
                                    },
                                )
                            }
                            SmallRoundButton(
                                onClick = { onDownloadImage(index, imageUrl) },
                                // 盖在照片上：深色半透明 + 白图标，浅色图和深色图上
                                // 都读得清（原来白底 + 深图标，遇到白背景就糊成一片）
                                bg = Color.Black.copy(alpha = 0.42f),
                                content = {
                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = "下载",
                                        tint = Color.White,
                                        modifier = Modifier.size(IOS26IconSize.Inline),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoResultBody(
    result: MediaResult,
    scrollState: androidx.compose.foundation.ScrollState,
    heavyContentReady: Boolean,
    onPlayerCreated: (ExoPlayer?) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    selectedQualityIndex: Int,
    onSelectQuality: (Int) -> Unit,
) {
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topInset + pageHeaderHeight())
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState),
    ) {
        IOS26PageHeader("解析结果", topPadding = 0.dp)
        ResultMetaCard(result = result)
        Spacer(modifier = Modifier.height(16.dp))

        result.videoUrl?.let { videoUrl ->
            val exoPlayer = remember(heavyContentReady) {
                if (!heavyContentReady) null
                else ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(videoUrl))
                    repeatMode = Player.REPEAT_MODE_ONE
                    prepare()
                }
            }
            DisposableEffect(exoPlayer) {
                onPlayerCreated(exoPlayer)
                onDispose {
                    exoPlayer?.pause()
                    exoPlayer?.release()
                    onPlayerCreated(null)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(IOSCornerSmall)
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                if (exoPlayer != null) {
                    AndroidView(
                        factory = { ctx ->
                            (android.view.LayoutInflater.from(ctx)
                                .inflate(R.layout.player_view_texture, null) as PlayerView).apply {
                                this.player = exoPlayer
                                // 关掉 Media3 自带控制器：外层要接管触摸（点一下切换控件
                                // 显隐），而且它的样式跟整套 iOS 26 语言不一致。
                                this.useController = false
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                    // 自定义控制层：暂停/播放、快退快进 10 秒、可拖动进度条
                    VideoControlsOverlay(player = exoPlayer, modifier = Modifier.matchParentSize())
                } else {
                    result.coverUrl?.let { coverUrl ->
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(coverUrl)
                                .size(720, 1280).crossfade(true).build(),
                            contentDescription = "视频封面",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (!heavyContentReady) {
                        IOS27CircularProgressIndicator(modifier = Modifier, size = 28.dp)
                    } else {
                        PlayOverlay(modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
        } ?: run {
            result.coverUrl?.let { coverUrl ->
                AsyncImage(
                    model = ImageRequest.Builder(context).data(coverUrl)
                        .size(720, 1280).crossfade(true).build(),
                    contentDescription = "视频封面",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .clip(IOSCornerSmall)
                        .background(iosTertiaryBackground()),
                )
            }
        }

        // 保存清晰度选择（仅抖音这类提供多档画质的来源才展示）
        if (result.videoQualities.size > 1) {
            Spacer(modifier = Modifier.height(16.dp))
            IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Text(
                    "保存清晰度",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iosLabel(),
                )
                Text(
                    "预览始终播放最高画质，这里只影响下载保存的文件",
                    fontSize = 13.sp,
                    color = iosSecondaryLabel(),
                    modifier = Modifier.padding(top = 3.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    result.videoQualities.forEachIndexed { index, quality ->
                        IOS26Choice(
                            label = quality.label,
                            selected = index == selectedQualityIndex,
                            onClick = { onSelectQuality(index) },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(bottomPadding + 16.dp))
    }
}

/** 毫秒 → m:ss */
private fun formatMediaTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

/**
 * 视频播放控制层：暂停/播放、快退 10 秒、快进 10 秒、可拖动进度条（带时间）。
 *
 * 为什么自己做一套：原来指望 Media3 PlayerView 的自带控制器，但外层的 Box 挂了
 * `.clickable` 用来「点一下播放/暂停」，把全部触摸都吃掉了 —— 控制器收不到点击
 * 事件，永远不显示，于是看起来就是「没有任何控件」。现在自带控制器关掉，改画
 * 这套与 iOS 26 一致的控件：点画面切换显隐，播放中 3 秒后自动隐藏，暂停时常驻。
 */
@Composable
private fun VideoControlsOverlay(
    player: ExoPlayer,
    modifier: Modifier = Modifier,
) {
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var scrubbing by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    val haptic = LocalHapticFeedback.current

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) controlsVisible = true
            }

            override fun onPlaybackStateChanged(state: Int) {
                durationMs = player.duration.takeIf { it > 0 } ?: 0L
                if (state == Player.STATE_ENDED) {
                    isPlaying = false
                    controlsVisible = true
                }
            }
        }
        player.addListener(listener)
        isPlaying = player.playWhenReady && player.playbackState != Player.STATE_ENDED
        durationMs = player.duration.takeIf { it > 0 } ?: 0L
        positionMs = player.currentPosition.coerceAtLeast(0L)
        onDispose { player.removeListener(listener) }
    }

    // 播放中轮询进度：200ms 一次足够顺滑，且不在组合期高频写状态
    LaunchedEffect(isPlaying, scrubbing) {
        while (isPlaying && !scrubbing) {
            positionMs = player.currentPosition.coerceAtLeast(0L)
            delay(200L)
        }
    }
    // 播放后自动隐藏控件，暂停时保持常驻
    LaunchedEffect(isPlaying, controlsVisible) {
        if (isPlaying && controlsVisible) {
            delay(3000L)
            controlsVisible = false
        }
    }

    fun seekToRatio(ratio: Float) {
        if (durationMs <= 0L) return
        val target = (ratio.coerceIn(0f, 1f) * durationMs).toLong()
        player.seekTo(target)
        positionMs = target
    }

    val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    // 预先算好再进手势 lambda：detectDragGestures 的 lambda 作用域里直接写
    // `durationMs > 0L` 会让编译器报 compareTo 缺 operator（作用域解析问题），
    // 提到外面就正常了。
    val canSeek = durationMs > 0L
    // 暂停时始终显示控件，否则点击画面会「什么都点不出来」
    val showControls = controlsVisible || !isPlaying

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { controlsVisible = !controlsVisible },
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (showControls) {
            // 底部渐变：只负责承托控件，不遮画面主体
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
                        ),
                    ),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                // 进度条 + 时间
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        formatMediaTime(positionMs),
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 11.sp,
                        modifier = Modifier.width(38.dp),
                    )
                    // 进度条：点击跳转 + 拖动擦洗
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                            .pointerInput(durationMs) {
                                detectTapGestures { offset ->
                                    if (durationMs > 0L) {
                                        seekToRatio(offset.x / size.width)
                                        scrubbing = false
                                    }
                                }
                            }
                            .pointerInput(durationMs) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        scrubbing = true
                                        if (canSeek) seekToRatio(offset.x / size.width)
                                    },
                                    onDrag = { change, _ ->
                                        if (canSeek) seekToRatio(change.position.x / size.width)
                                    },
                                    onDragEnd = { scrubbing = false },
                                    onDragCancel = { scrubbing = false },
                                )
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.26f)),
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(progress)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White),
                        )
                        Box(
                            Modifier
                                .offset(x = (progress * 100f).coerceIn(0f, 100f).dp - 6.dp)
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                        )
                    }
                    Text(
                        formatMediaTime(durationMs),
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 11.sp,
                        modifier = Modifier.width(38.dp),
                        textAlign = TextAlign.End,
                    )
                }
                // 控制按钮：快退 10s / 播放暂停 / 快进 10s
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerControlButton(
                        icon = Icons.Default.Replay10,
                        contentDescription = "快退 10 秒",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L))
                            positionMs = player.currentPosition.coerceAtLeast(0L)
                        },
                    )
                    PlayerControlButton(
                        icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "暂停" else "播放",
                        size = 34.dp,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            player.playWhenReady = !player.playWhenReady
                            isPlaying = player.playWhenReady
                        },
                    )
                    PlayerControlButton(
                        icon = Icons.Default.Forward10,
                        contentDescription = "快进 10 秒",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            val d = player.duration.takeIf { it > 0 } ?: 0L
                            player.seekTo((player.currentPosition + 10_000L).coerceAtMost(d))
                            positionMs = player.currentPosition.coerceAtLeast(0L)
                        },
                    )
                }
            }
        }
    }
}

/** 播放器上的圆形图标按钮（44dp 触控区，符合无障碍下限） */
@Composable
private fun PlayerControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
private fun ResultMetaCard(result: MediaResult) {
    IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val thumb = result.coverUrl ?: result.images.firstOrNull()
            if (thumb != null) {
                // 有封面就放封面缩略图：一张蓝色的「图片」占位图标看不出解析到了什么，
                // 缩略图和下面的九宫格对应起来，一眼就知道这是哪篇笔记。
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(thumb)
                        .size(168, 168).crossfade(true).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(ContinuousRoundedRectangle(14.dp))
                        .background(iosTertiaryBackground()),
                )
            } else {
                IOS26IconCapsule(
                    icon = when (result.type) {
                        MediaType.IMAGE -> NexioIcons.Photos
                        MediaType.VIDEO -> NexioIcons.Play
                        MediaType.UNKNOWN -> NexioIcons.Info
                    },
                    tint = iosBlue(),
                    size = 56.dp,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.title.ifEmpty { "未命名内容" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iosLabel(),
                    letterSpacing = (-0.3).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = buildMetaSubtitle(result),
                    color = iosSecondaryLabel(),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun buildMetaSubtitle(result: MediaResult): String {
    val parts = mutableListOf<String>()
    if (result.source.isNotBlank()) parts.add(result.source)
    if (result.author.isNotBlank()) parts.add(result.author)
    when (result.type) {
        MediaType.IMAGE -> parts.add("${result.images.size} 张图片" + if (result.hasLivePhotos) " · ${result.livePhotos.size} 实况" else "")
        MediaType.VIDEO -> parts.add("视频")
        else -> {}
    }
    return if (parts.isEmpty()) "解析结果" else parts.joinToString(" · ")
}

@Composable
private fun ResultBottomBar(
    result: MediaResult,
    selectionMode: Boolean,
    selectedImages: Set<Int>,
    downloadState: DownloadState,
    onCopy: (String) -> Unit,
    onDownloadAll: (List<Int>) -> Unit,
    backdrop: GlassBackdrop? = null,
    selectedQualityLabel: String? = null,
    alreadyDownloaded: Boolean = false,
    justSaved: Boolean = false,
) {
    val buttonText: String
    val buttonEnabled: Boolean
    val onPrimaryClick: () -> Unit
    val copyText: String

    when (result.type) {
        MediaType.IMAGE -> {
            val indices = if (selectionMode && selectedImages.isNotEmpty()) selectedImages.toList() else result.images.indices.toList()
            buttonText = when {
                downloadState is DownloadState.Downloading -> {
                    val progress = (downloadState as DownloadState.Downloading).progress
                    "下载中 $progress%"
                }
                selectionMode && selectedImages.isNotEmpty() -> "下载选中(${selectedImages.size})"
                alreadyDownloaded -> "再存一份(${result.images.size})"
                else -> "下载全部(${result.images.size})"
            }
            buttonEnabled = downloadState !is DownloadState.Downloading
            onPrimaryClick = { onDownloadAll(indices) }
            copyText = result.images.joinToString("\n")
        }
        MediaType.VIDEO -> {
            buttonText = if (downloadState is DownloadState.Downloading) {
                "下载中 ${(downloadState as DownloadState.Downloading).progress}%"
            } else if (selectedQualityLabel != null) {
                if (alreadyDownloaded) "再存一份 · $selectedQualityLabel" else "下载视频 · $selectedQualityLabel"
            } else if (alreadyDownloaded) {
                "再存一份"
            } else "下载视频"
            buttonEnabled = downloadState !is DownloadState.Downloading && result.videoUrl != null
            onPrimaryClick = { onDownloadAll(emptyList()) }
            copyText = result.videoUrl ?: ""
        }
        else -> {
            buttonText = "无法下载"
            buttonEnabled = false
            onPrimaryClick = {}
            copyText = ""
        }
    }

    // 底栏材质：一条从下往上升起的渐隐模糊带（见 GlassBlurBand），按钮浮在它上面。
    // 有采样层才有模糊；没有（无材质档）时它是同形的纯色渐变。
    val background = iosBackground()
    val softInset = softGlassDockInset()
    var barHeightPx by remember { mutableIntStateOf(0) }
    val blurHeight = with(LocalDensity.current) { barHeightPx.toDp() } + 32.dp

    Box(Modifier.fillMaxWidth().onSizeChanged { barHeightPx = it.height }) {
    if (backdrop != null && barHeightPx > 0) {
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomCenter) {
            GlassBlurBand(
                backdrop,
                blurHeight,
                background,
                modifier = Modifier.wrapContentHeight(Alignment.Bottom, unbounded = true),
                fromBottom = true,
            )
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = softInset)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IOS26OutlinedButton(
                text = "复制链接",
                onClick = { onCopy(copyText) },
                modifier = Modifier.weight(1f),
                enabled = copyText.isNotBlank(),
            )
            // 保存成功后按钮"变身"成「✓ 已保存」，1.4s 后弹回（见 justSaved）
            androidx.compose.animation.AnimatedContent(
                targetState = justSaved,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) +
                        androidx.compose.animation.scaleIn(
                            initialScale = 0.86f,
                            animationSpec = androidx.compose.animation.core.spring(
                                dampingRatio = 0.55f,
                                stiffness = 700f,
                            ),
                        )) togetherWith androidx.compose.animation.fadeOut(
                        androidx.compose.animation.core.tween(140),
                    )
                },
                modifier = Modifier.weight(1f),
                label = "saveMorph",
            ) { saved ->
                if (saved) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(iosBlue()),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "已保存",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    IOS26Button(
                        text = buttonText,
                        onClick = onPrimaryClick,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = buttonEnabled,
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun LiveBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text("实况", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SelectionIndicator(selected: Boolean, order: Int?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(8.dp)
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) iosBlue() else Color.Black.copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center,
    ) {
        if (selected && order != null) {
            Text("$order", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * 图片网格上的小圆形操作按钮。
 * 视觉圆仍是 34dp，但**触控目标扩到 44dp**（无障碍最小建议值）—— 原来整个
 * IconButton 只有 34dp，在网格里手指很容易点空或点到相邻卡片。
 */
@Composable
private fun SmallRoundButton(
    onClick: () -> Unit,
    bg: Color,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(bg, CircleShape),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

@Composable
private fun PlayOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center,
    ) {
        // 原来是 Text("▶")：文字当图标，字体渲染因设备而异，读屏还会念出"▶"。
        // 这张覆盖层是装饰性的（卡片本身可点并有自己的描述），所以描述设为 null。
        Icon(
            Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(IOS26IconSize.Display),
        )
    }
}

/**
 * 全屏图片预览层（不是 Dialog：直接叠在 ResultScreen 最上层，盖住底栏）。
 * - 转场：打开时从点击的缩略图原位展开到全屏，关闭时收回原位（hero morph）
 * - 背景是整块纯黑遮罩，随转场淡入淡出（用户明确要求纯黑覆盖，不要模糊）
 * - 翻页 HorizontalPager + 双指缩放/双击放大，控件随转场尾部淡入
 */
@Composable
private fun ImagePreviewOverlay(
    images: List<String>,
    livePhotos: Map<Int, List<String>>,
    initialIndex: Int,
    originBounds: Rect,
    onClose: () -> Unit,
    onDownload: (Int) -> Unit,
    onDownloadLive: (Int) -> Unit,
) {
    val context = LocalContext.current
    // 玻璃按钮的采样源：把翻页图片录成 backdrop 层，按钮才能做出
    // 真实的背景模糊 + 折射，而不是画在纯色上的假玻璃
    val previewBackdrop = rememberLayerBackdrop()
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(initialPage = initialIndex) { images.size }
    var playingLive by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    val liveUrl = livePhotos[pagerState.currentPage]?.firstOrNull()

    // 翻页时停掉上一页的实况播放。
    LaunchedEffect(pagerState.currentPage) {
        playingLive = false
    }

    val exoPlayer = remember(pagerState.currentPage, playingLive) {
        if (playingLive && liveUrl != null) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(liveUrl))
                repeatMode = Player.REPEAT_MODE_ONE
                prepare()
                playWhenReady = true
            }
        } else null
    }
    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer?.pause(); exoPlayer?.release() }
    }

    // ---- 转场进度：0 = 缩略图原位，1 = 全屏展开 ----
    val progress = remember { Animatable(0f) }
    var dismissing by remember { mutableStateOf(false) }
    var fadeDismiss by remember { mutableStateOf(false) }
    var screenSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    val hasSource = originBounds.width > 0f && originBounds.height > 0f
    // 当前图的真实宽高比（加载成功后回填），决定全屏态的 Fit 矩形
    var imageAspect by remember { mutableStateOf<Float?>(null) }

    val scope = rememberCoroutineScope()
    fun close() {
        if (dismissing) return
        fadeDismiss = !hasSource || pagerState.currentPage != initialIndex ||
            pagerState.currentPageOffsetFraction != 0f ||
            (previewScaleRegistry[pagerState.currentPage] ?: 1f) > 1f || playingLive
        dismissing = true
        controlsVisible = true
        // 清掉上一轮预览遗留的缩放状态，否则放大过的页
        // 会让下次打开的 Pager 一直处于 userScrollEnabled=false
        if (!fadeDismiss) previewScaleRegistry.clear()
        scope.launch {
            progress.animateTo(
                0f,
                tween(320, easing = Easing { 1f - (1f - it).pow(3) }),
            )
            previewScaleRegistry.clear()
            onClose()
        }
    }
    LaunchedEffect(Unit) {
        progress.animateTo(
            1f,
            tween(540, easing = Easing { 1f - (1f - it).pow(4.5f) }),
        )
    }
    // 后注册的 BackHandler 优先：预览期间系统返回走带转场的 close()
    BackHandler { close() }

    // 预览是深色满屏，系统栏图标必须翻成浅色，否则状态栏的时间/信号在
    // 近黑底上几乎看不见。关闭时按当前主题还原。
    val darkTheme = com.linkgrab.app.ui.theme.isInDarkTheme()
    val rootView = LocalView.current
    DisposableEffect(Unit) {
        val window = (rootView.context as? android.app.Activity)?.window
        val controller = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, rootView) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = !darkTheme
            controller?.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val p = progress.value
    val pagerReady = p >= 1f || fadeDismiss
    // 全屏 Fit 矩形：按图片比例在屏幕内居中；比例未知时先按整屏算
    val targetRect = remember(imageAspect, screenSize) {
        val w = screenSize.width.toFloat()
        val h = screenSize.height.toFloat()
        if (w <= 0f || h <= 0f) Rect.Zero
        else {
            val a = imageAspect ?: w / h
            val iw: Float
            val ih: Float
            if (a >= w / h) {
                iw = w; ih = w / a
            } else {
                ih = h; iw = h * a
            }
            Rect((w - iw) / 2f, (h - ih) / 2f, (w + iw) / 2f, (h + ih) / 2f)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { screenSize = it }
            .onGloballyPositioned { overlayOrigin = it.positionInRoot() }
            // 半透明着色而非纯黑：背后页面已做实时 blur，透出毛玻璃质感；
            // 转场展开时随 p 同步加深。展开完成后这份遮罩交给录制层去画
            // （见下面 pagerReady 分支）—— 玻璃采样区必须是实心像素，
            // 遮罩画在录制层外面的话底栏/返回钮的玻璃会采到全透明，整块消失。
            .then(
                if (pagerReady) Modifier
                else Modifier.drawBehind { drawRect(Color(0xFF1A1A18).copy(alpha = p.coerceIn(0f, 1f))) },
            ),
    ) {
        // ---- hero 转场层：动画期间承载当前图，展开完成后交给 Pager ----
        if (!pagerReady && targetRect != Rect.Zero) {
            val heroRect = if (hasSource) lerp(originBounds.translate(-overlayOrigin), targetRect, p) else targetRect
            AsyncImage(
                model = ImageRequest.Builder(context).data(images[initialIndex])
                    .size(1600, 1600).crossfade(false).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { state ->
                    if (state is AsyncImagePainter.State.Success) {
                        val s = state.painter.intrinsicSize
                        if (s.isSpecified && s.width > 0f && s.height > 0f) {
                            imageAspect = s.width / s.height
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .morphRect(heroRect)
                    .graphicsLayer { if (!hasSource) alpha = p.coerceIn(0f, 1f) }
                    .clip(RoundedCornerShape(12.dp + 10.dp * p))
                    .clipToBounds(),
            )
        }

        // ---- 展开完成后的正式预览层：翻页 + 缩放 + 实况 ----
        if (pagerReady && (!dismissing || fadeDismiss)) {
            // 被录进 backdrop 的内容层：只有图片/视频本体。
            // 玻璃控件本身不放进录制层，避免「玻璃采样玻璃」。
            // 控件隐藏时不录，省一次全屏离屏合成。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { if (fadeDismiss) alpha = p }
                    .then(if (controlsVisible) Modifier.layerBackdrop(previewBackdrop) else Modifier),
            ) {
                // 遮罩画在录制层**里面**：底栏和返回钮的玻璃要从这里采样，
                // 采样区是透明的话整块玻璃会画不出来。
                Box(
                    Modifier
                        .fillMaxSize()
                        .drawBehind { drawRect(Color(0xFF1A1A18).copy(alpha = p.coerceIn(0f, 1f))) },
                )
                // 翻页：HorizontalPager，左右滑动切换（之前只能点箭头）
                androidx.compose.foundation.pager.HorizontalPager(
                    state = pagerState,
                    key = { it },
                    // 放大状态下禁用翻页，把手势让给图片拖动（观察 snapshot map，状态可响应）
                    userScrollEnabled = !dismissing && (previewScaleRegistry[pagerState.currentPage] ?: 1f) <= 1f,
                ) { page ->
                    ZoomablePreviewImage(
                        url = images[page],
                        contentDescription = "预览 ${page + 1}/${images.size}",
                        scaleRegistry = previewScaleRegistry,
                        pageKey = page,
                        onTap = { close() },
                        onImageLoaded = { aspect ->
                            if (page == pagerState.currentPage) imageAspect = aspect
                        },
                    )
                }

                // 实况播放覆盖层：播放时盖住当前页
                if (playingLive && exoPlayer != null) {
                    AndroidView(
                        factory = { ctx ->
                            (android.view.LayoutInflater.from(ctx)
                                .inflate(R.layout.player_view_texture, null) as PlayerView).apply {
                                this.player = exoPlayer
                                this.useController = false
                            }
                        },
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                    )
                }
            }
        }

        // ---- 控件层：转场尾部淡入，收起时随整体淡出 ----
        val controlsAlpha = ((p - 0.85f) / 0.15f).coerceIn(0f, 1f)
        if (controlsAlpha > 0f && controlsVisible) {
            // 必须 fillMaxSize：BottomCenter 对齐的页码/操作栏才有全屏参照，
            // 否则容器只有顶部渐变 132dp 高，底栏会被叠进顶部区域
            Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = controlsAlpha }) {
                // 顶部渐变只负责承托控件，不遮住图片主体。
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(
                            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                            start = 14.dp,
                            end = 14.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { close() },
                        backdrop = previewBackdrop,
                        icon = IosChevronLeft,
                        contentDescription = "返回",
                        // 预览是深色底，箭头固定在白
                        iconTint = Color.White.copy(alpha = 0.92f),
                        // 默认填充是浅色玻璃，落到近黑底上会渲成一块脏灰圆盘；
                        // 换成和底部操作栏同一套深色填充
                        fill = com.linkgrab.app.ui.glass.LinkGrabGlass.DarkFill,
                    )
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("图片预览", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${pagerState.currentPage + 1} / ${images.size}",
                            color = Color.White.copy(alpha = 0.66f),
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(modifier = Modifier.size(42.dp))
                }

                // 底部页码指示：少图用圆点，多图用数字
                if (images.size > 1) {
                    if (images.size <= 6) {
                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 106.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            images.indices.forEach { i ->
                                Box(
                                    modifier = Modifier
                                        .size(if (i == pagerState.currentPage) 8.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (i == pagerState.currentPage) Color.White else Color.White.copy(alpha = 0.35f)),
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "${pagerState.currentPage + 1}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 106.dp),
                        )
                    }
                }

                // 底部浮动操作栏：一整块 Liquid Glass 胶囊（真背景模糊），
                // 操作项在其上做按压「生长」+ 触摸点照亮 —— 对齐 Apple
                // GlassEffectContainer 内多个 glass 按钮合并成一块玻璃的规范。
                // 盖在图片 / 视频上：深色填充，白色文字在任何底图上都读得出来。
                val barStyle = rememberGlassStyle(fill = LinkGrabGlass.DarkFill, tone = TokenTone)
                val barBlurPx = rememberGlassBlurPx(GlassSize.Chrome)
                val barShape: () -> androidx.compose.ui.graphics.Shape =
                    remember { { ContinuousRoundedRectangle(26.dp) } }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 18.dp)
                        .softGlass(
                            backdrop = previewBackdrop,
                            shape = barShape,
                            style = barStyle,
                            fallback = Color(0xE6141414),
                            blur = barBlurPx,
                            // 采样区偶尔会落到透明处（图片没铺满、遮罩又被拆掉），
                            // 玻璃 shader 这时输出全透明，整条胶囊连影子都没有。
                            // 压一层半透明深色兜底，任何底图上都看得见这块操作栏。
                            surface = { drawRect(Color.Black.copy(alpha = 0.30f)) },
                        )
                        // 半像素亮边：深色胶囊在深色照片上靠它立住轮廓
                        .border(
                            0.5.dp,
                            Color.White.copy(alpha = 0.16f),
                            ContinuousRoundedRectangle(26.dp),
                        )
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (liveUrl != null) {
                            PreviewAction(
                                label = if (playingLive) "停止" else "实况",
                                active = playingLive,
                                onClick = { playingLive = !playingLive },
                            )
                            PreviewAction(label = "保存实况", onClick = { onDownloadLive(pagerState.currentPage) })
                        }
                        PreviewAction(
                            label = "保存图片",
                            icon = Icons.Default.Download,
                            onClick = { onDownload(pagerState.currentPage) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 转场布局：把内容测量并放置到指定矩形里（每帧重组驱动，尺寸位置精确对齐
 * 缩略图 → 全屏 Fit 矩形的插值路径）。
 */
private fun Modifier.morphRect(rect: Rect): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val w = rect.width.roundToInt().coerceAtLeast(1)
        val h = rect.height.roundToInt().coerceAtLeast(1)
        val placeable = measurable.measure(Constraints.fixed(w, h))
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.placeRelative(rect.left.roundToInt(), rect.top.roundToInt())
        }
    },
)

@Composable
private fun PreviewAction(
    label: String,
    active: Boolean = false,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val press = remember { Animatable(0f) }
    val touch = remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

    Box(
        modifier = Modifier
            .pointerInput(onClick) {
                detectTapGestures(
                    onPress = { pos ->
                        touch.value = pos
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                        scope.launch { press.animateTo(1f, spring(1f, 1200f, 0.001f)) }
                        val released = try {
                            awaitRelease()
                            true
                        } catch (_: Exception) {
                            false
                        }
                        scope.launch { press.animateTo(0f, spring(0.5f, 320f, 0.001f)) }
                        if (released) onClick()
                    },
                )
            }
            .graphicsLayer {
                // Apple 规范：按压时轻微生长，松手果冻回弹
                val s = 1f + 0.08f * press.value
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(19.dp))
            .background(if (active) iosBlue() else Color.Transparent)
            .drawWithContent {
                drawContent()
                val p = press.value
                if (p > 0.01f) {
                    // 触摸点照亮（illumination from touch point），clip 限制在胶囊内
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.32f * p),
                                Color.Transparent,
                            ),
                            center = touch.value,
                            radius = size.minDimension * 1.2f,
                        ),
                        blendMode = androidx.compose.ui.graphics.BlendMode.Plus,
                    )
                }
            }
            .padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            icon?.let {
                Icon(
                    it,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/**
 * 每页缩放状态登记表（snapshot 状态 map）：翻页容器据此决定是否允许滑动翻页。
 * 只在「放大 ⇄ 复位」切换时写入，避免捏合过程中的每帧都触发重组。
 */
private val previewScaleRegistry = androidx.compose.runtime.mutableStateMapOf<Int, Float>()

/**
 * 单张可缩放预览图：
 * - 双指捏合缩放（1x–5x），放大后可拖动查看细节，拖动范围有边界
 * - 双击在 1x / 2.5x 之间切换，双击放大时以点击位置为中心
 * - 单击切换顶部/底部控制栏显隐
 *
 * 注意：pointerInput 必须放在 graphicsLayer **之前** —— 手势坐标用未变换的
 * 屏幕空间，否则放大后拖动速度会被缩放系数放大、双击定位也会漂移。
 */
@Composable
private fun ZoomablePreviewImage(
    url: String,
    contentDescription: String,
    scaleRegistry: androidx.compose.runtime.snapshots.SnapshotStateMap<Int, Float>,
    pageKey: Int,
    onTap: () -> Unit,
    onImageLoaded: (Float) -> Unit = {},
) {
    var scale by remember(url) { mutableFloatStateOf(1f) }
    var offsetX by remember(url) { mutableFloatStateOf(0f) }
    var offsetY by remember(url) { mutableFloatStateOf(0f) }
    var containerSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }

    // 翻页容器需要知道本页是否处于放大状态；只在状态翻转时写注册表
    LaunchedEffect(scale) {
        val zoomed = scale > 1f
        val registered = scaleRegistry[pageKey] ?: 1f
        if ((registered > 1f) != zoomed) {
            scaleRegistry[pageKey] = if (zoomed) scale else 1f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            // 预览允许放大，给到 1600px 解码上限：比原图省内存，放大两倍内仍清晰
            model = ImageRequest.Builder(LocalContext.current).data(url)
                .size(1600, 1600).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            onState = { state ->
                if (state is AsyncImagePainter.State.Success) {
                    val s = state.painter.intrinsicSize
                    if (s.isSpecified && s.width > 0f && s.height > 0f) {
                        onImageLoaded(s.width / s.height)
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(url) {
                    detectTapGestures(
                        onTap = { onTap() },
                        onDoubleTap = { tap ->
                            if (scale > 1.05f) {
                                scale = 1f; offsetX = 0f; offsetY = 0f
                            } else {
                                val newScale = 2.5f
                                val r = newScale / scale
                                val cx = containerSize.width / 2f
                                val cy = containerSize.height / 2f
                                // graphicsLayer 以中心为支点缩放：保持点击点下的内容
                                // 原位必须以中心换算（之前的公式少了中心项，双击会跳位），
                                // 再夹进可拖范围，避免把图甩出屏幕
                                val maxX = (newScale - 1f) * containerSize.width / 2f
                                val maxY = (newScale - 1f) * containerSize.height / 2f
                                offsetX = ((tap.x - cx) * (1f - r) + offsetX * r).coerceIn(-maxX, maxX)
                                offsetY = ((tap.y - cy) * (1f - r) + offsetY * r).coerceIn(-maxY, maxY)
                                scale = newScale
                            }
                        },
                    )
                }
                .pointerInput(url) {
                    // 不能用 detectTransformGestures：它会把 1x 下的单指拖动也
                    // 消费掉，HorizontalPager 永远收不到横向滑动（预览无法翻页）。
                    // 这里手动处理：只有双指捏合、或已处于放大态时才接管并消费；
                    // 1x 的单指拖动不消费，透给 Pager 翻页。
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var multiTouch = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.count { it.pressed }
                            if (pressed == 0) break
                            if (pressed >= 2) multiTouch = true
                            if (multiTouch || scale > 1f) {
                                val newScale = (scale * event.calculateZoom()).coerceIn(1f, 5f)
                                scale = newScale
                                if (newScale <= 1f) {
                                    offsetX = 0f; offsetY = 0f
                                } else {
                                    // 拖动边界：放大后最大可拖出 (scale-1) * 半屏（近似值，
                                    // ContentScale.Fit 的实际图幅更小，留边无妨）
                                    val maxX = (newScale - 1f) * containerSize.width / 2f
                                    val maxY = (newScale - 1f) * containerSize.height / 2f
                                    val pan = event.calculatePan()
                                    offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                    offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                                }
                                event.changes.forEach { if (it.pressed) it.consume() }
                            }
                        }
                    }
                }
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY,
                )
                .clipToBounds(),
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("LinkGrab", text))
}

private fun vibrateDevice(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    } catch (e: Exception) { /* ignore */ }
}
