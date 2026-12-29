package com.linkgrab.app.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.lerp as lerpDp
import com.linkgrab.app.ui.motion.SharedViewBridge
import com.linkgrab.app.ui.glass.GlassBlurBand
import com.linkgrab.app.ui.glass.LinkGrabGlass
import com.linkgrab.app.ui.glass.GlassSize
import com.linkgrab.app.ui.glass.rememberGlassBlurPx
import com.linkgrab.app.ui.glass.rememberLastNonNull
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
import androidx.compose.ui.semantics.Role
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
import com.linkgrab.app.ui.glass.IosChevronLeft
import com.haooz.nexioui.interaction.InteractiveHighlight
import com.haooz.nexioui.internal.computeDragTransform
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
    // 所有已布局缩略图在窗口里的实时边界：
    // 无论点开哪张、或者在预览里左右滑到哪张，关闭都能精准飞回当前页缩略图。
    val itemBoundsMap = remember(result?.images) { androidx.compose.runtime.mutableStateMapOf<Int, Rect>() }
    val colorMode by viewModel.colorMode.collectAsState()
    val material by viewModel.material.collectAsState()
    val monetColor by viewModel.monetColor.collectAsState()
    val density = LocalDensity.current
    // 预览展开/收起的进度动画由预览层驱动，这里借来给背后页面做毛玻璃。
    // 用同一根时间轴是关键：收起到 0 的同一帧模糊也归零，不会出现
    // 「预览已经收回去了、背景还糊着一下再突然清晰」那一下闪。
    val previewProgress = remember { Animatable(0f) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedImages by remember { mutableStateOf(setOf<Int>()) }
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
            }
            is DownloadState.Error -> {
                Toast.makeText(context, "保存失败: ${state.message}", Toast.LENGTH_SHORT).show()
                viewModel.resetDownloadState()
            }
            is DownloadState.Downloading -> justSaved = false
            else -> {}
        }
    }
    // 「已保存」的回落必须挂在自己的 key 上：上面那个 effect 被 resetDownloadState()
    // 触发的状态变化重启时会把里面的 delay 一起取消，按钮就永久停在「已保存」。
    LaunchedEffect(justSaved) {
        if (justSaved) {
            kotlinx.coroutines.delay(1400)
            justSaved = false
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
    // 样不到任何内容。无材质档一律不录制。
    val glassOn = com.linkgrab.app.ui.glass.glassRecordingActive()
    val backdropLayerActive = glassOn && rememberBackdropLayerActive(headerScrolled)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // 预览转场毛玻璃：仅在半透明过渡阶段实时模糊背景；全屏不透明后立刻卸载
    // RenderEffect，避免静止预览时白白对不可见的底层页面做全屏 18dp 模糊。
    val previewBlur = previewProgress.value.coerceIn(0f, 1f)
    val applyPreviewBlur = showPreview && previewBlur > 0.002f && previewBlur < 0.995f
    Box(
        Modifier
            .fillMaxSize()
            .then(if (applyPreviewBlur) Modifier.blur(18.dp * previewBlur) else Modifier),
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
        // 底栏专用采样层：仅在开启玻璃材质时常驻录制。底栏在 bottomBar slot 里，不在这棵
        // 树内，所以不会自引用。
        Box(Modifier.fillMaxSize().then(if (glassOn) Modifier.layerBackdrop(contentBackdrop) else Modifier)) {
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
                            onItemBoundsChanged = { idx, bounds ->
                                itemBoundsMap[idx] = bounds
                            },
                            onImageClick = { index, bounds ->
                                if (selectionMode) {
                                    selectedImages = if (selectedImages.contains(index)) selectedImages - index else selectedImages + index
                                } else {
                                    itemBoundsMap[index] = bounds
                                    selectedImageIndex = index
                                    val activity = context as? Activity
                                    val cornerPx = with(density) { 12.dp.toPx() }
                                    if (SharedViewBridge.isSupported() && activity != null) {
                                        PreviewSessionStore.current = PreviewSession(
                                            images = result.images,
                                            livePhotos = result.livePhotos,
                                            initialIndex = index,
                                            boundsProvider = { page -> itemBoundsMap[page] },
                                            colorMode = colorMode,
                                            material = material,
                                            monetColor = monetColor,
                                            onDownload = { page ->
                                                viewModel.downloadImage(
                                                    context,
                                                    result.images[page],
                                                    "LinkGrab_${System.currentTimeMillis()}_$page.jpg",
                                                )
                                            },
                                            onSaveLive = { page, motion ->
                                                viewModel.downloadImageSelection(context, result, listOf(page), motion)
                                            },
                                        )
                                        SharedViewBridge.launch(
                                            activity = activity,
                                            intent = ImagePreviewActivity.createIntent(context),
                                            sourceBoundsInWindow = bounds,
                                            cornerRadiusPx = cornerPx,
                                            backgroundColor = AndroidColor.BLACK,
                                            captureFallbackSnapshot = false,
                                            onFallback = { showPreview = true },
                                        )
                                    } else {
                                        showPreview = true
                                    }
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
            // 多选入口：点一下直接进多选，不再先弹一层「选择」菜单。
            // 多选态下这颗钮变对勾，再点退出。
            if (result?.type == MediaType.IMAGE && result.images.size > 1) {
                // 吸顶栏右侧：栏高 52dp、按钮 42dp → 顶边内缩 5dp；右缘与栏内边距 20dp 对齐
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(top = topInset + 5.dp, end = 20.dp),
                    contentAlignment = Alignment.TopEnd,
                ) {
                    IconButton(
                        icon = if (selectionMode) Icons.Default.Check else Icons.Default.Checklist,
                        contentDescription = if (selectionMode) "完成" else "多选",
                        onClick = {
                            selectionMode = !selectionMode
                            selectedImages = emptySet()
                        },
                        backdrop = headerBackdrop,
                        containerAlpha = headerMaterialAlpha,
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
            boundsProvider = { page -> itemBoundsMap[page] },
            progress = previewProgress,
            onClose = { showPreview = false },
            onDownload = { index ->
                viewModel.downloadImage(context, result.images[index], "LinkGrab_${System.currentTimeMillis()}_$index.jpg")
            },
            onDownloadLive = { index ->
                pendingLiveSave = listOf(index)
            },
        )
    }
    // 弹窗常驻：pendingLiveSave 置 null 后仍要撑住内容把退场动画播完
    val liveSaveIndices = rememberLastNonNull(pendingLiveSave)
    val liveSaveMedia = rememberLastNonNull(result)
    liveSaveIndices?.let { indices ->
        liveSaveMedia?.let { media ->
            LivePhotoSaveDialog(
                show = pendingLiveSave != null,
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
    onItemBoundsChanged: (Int, Rect) -> Unit,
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
                // 记录缩略图在窗口里的实时边界，供金标联盟 / Compose 预览做一镜到底展开与收回
                var itemBounds by remember { mutableStateOf(Rect.Zero) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectByUrl[imageUrl] ?: (3f / 4f))
                        .clip(IOSCornerSmall)
                        .background(iosTertiaryBackground())
                        .onGloballyPositioned {
                            val b = it.boundsInWindow()
                            itemBounds = b
                            onItemBoundsChanged(index, b)
                        }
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
                    var trackWidthPx by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                            .onSizeChanged { trackWidthPx = it.width }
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
                                .offset {
                                    val thumbPx = 12.dp.roundToPx()
                                    val maxX = (trackWidthPx - thumbPx).coerceAtLeast(0)
                                    val x = ((progress * trackWidthPx) - thumbPx / 2f).roundToInt().coerceIn(0, maxX)
                                    IntOffset(x, 0)
                                }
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

private val PreviewOpenSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 340f,
    visibilityThreshold = 0.001f,
)

private val PreviewCloseSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 460f,
    visibilityThreshold = 0.001f,
)

private val PreviewDragResetSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 420f,
    visibilityThreshold = 0.5f,
)

/**
 * 全屏图片预览层（Compose 弹簧一镜到底回退方案，不支持金标联盟统一动画协议的机型使用）：
 * - 打开时从被点缩略图无回弹弹簧展开至全屏，关闭时动态查找当前页缩略图边界飞回原位；
 * - 支持 1:1 跟手下拉关闭（松手把垂直速度交接给关闭/回弹弹簧，无跳变）；
 * - 单击切换控制栏显隐、双击/双指缩放、实况播放、底部玻璃操作条。
 */
@Composable
private fun ImagePreviewOverlay(
    images: List<String>,
    livePhotos: Map<Int, List<String>>,
    initialIndex: Int,
    boundsProvider: (Int) -> Rect?,
    /** 展开进度：0 = 缩略图原位，1 = 全屏。由外层持有，背后的过渡毛玻璃与它同步。 */
    progress: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>,
    onClose: () -> Unit,
    onDownload: (Int) -> Unit,
    onDownloadLive: (Int) -> Unit,
) {
    val context = LocalContext.current
    var dismissing by remember { mutableStateOf(false) }
    var fadeDismiss by remember { mutableStateOf(false) }
    var screenSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    // 当前一镜到底动画的锚点图下标与目标缩略图边界：
    // 打开时为 initialIndex；翻页后关闭时动态切换为当前页缩略图，避免翻页后只能淡出。
    var activeHeroIndex by remember { mutableIntStateOf(initialIndex) }
    var activeAnchorBounds by remember { mutableStateOf(boundsProvider(initialIndex) ?: Rect.Zero) }
    // 下拉关闭接棒：记下松手瞬间图片在屏幕里的实时矩形，关闭弹簧从该矩形无跳变飞向缩略图
    var closeStartRect by remember { mutableStateOf<Rect?>(null) }
    val aspectByPage = remember { androidx.compose.runtime.mutableStateMapOf<Int, Float>() }

    val hasSource = activeAnchorBounds.width > 0f && activeAnchorBounds.height > 0f
    val scope = rememberCoroutineScope()

    fun computeFitRect(page: Int): Rect {
        val w = screenSize.width.toFloat()
        val h = screenSize.height.toFloat()
        if (w <= 0f || h <= 0f) return Rect.Zero
        val a = aspectByPage[page] ?: (w / h)
        val iw: Float
        val ih: Float
        if (a >= w / h) {
            iw = w
            ih = w / a
        } else {
            ih = h
            iw = h * a
        }
        return Rect((w - iw) / 2f, (h - ih) / 2f, (w + iw) / 2f, (h + ih) / 2f)
    }

    fun close(
        currentPage: Int,
        dragX: Float = 0f,
        dragY: Float = 0f,
        dragScale: Float = 1f,
        velocityY: Float = 0f,
        canMorph: Boolean = true,
    ) {
        if (dismissing) return
        val targetBounds = boundsProvider(currentPage)
        val hasTarget = canMorph && targetBounds != null &&
            targetBounds.width > 0f && targetBounds.height > 0f
        activeHeroIndex = currentPage
        activeAnchorBounds = targetBounds ?: Rect.Zero
        fadeDismiss = !hasTarget

        if (hasTarget) {
            val baseRect = computeFitRect(currentPage)
            closeStartRect = if (baseRect != Rect.Zero && (dragX != 0f || dragY != 0f || dragScale < 0.999f)) {
                val cx = baseRect.center.x + dragX
                val cy = baseRect.center.y + dragY
                val hw = baseRect.width * dragScale / 2f
                val hh = baseRect.height * dragScale / 2f
                Rect(cx - hw, cy - hh, cx + hw, cy + hh)
            } else {
                baseRect.takeIf { it != Rect.Zero }
            }
        } else {
            closeStartRect = null
        }

        dismissing = true
        scope.launch {
            if (fadeDismiss) {
                progress.animateTo(0f, tween(220))
            } else {
                // 把手指下滑速度换算成进度速度，无缝接力给无回弹关闭弹簧
                val h = screenSize.height.toFloat().coerceAtLeast(1f)
                val normalizedVelocity = -(abs(velocityY) / h).coerceIn(0f, 6f)
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = PreviewCloseSpring,
                    initialVelocity = normalizedVelocity,
                )
            }
            onClose()
        }
    }

    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(1f, PreviewOpenSpring)
    }

    // 预览是深色满屏，系统栏图标翻成浅色，关闭时按当前主题还原。
    val darkTheme = com.linkgrab.app.ui.theme.isInDarkTheme()
    val rootView = LocalView.current
    DisposableEffect(Unit) {
        val window = (rootView.context as? Activity)?.window
        val controller = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, rootView) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = !darkTheme
            controller?.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val p = progress.value.coerceIn(0f, 1f)
    val pagerReady = (!dismissing && p >= 0.995f) || fadeDismiss
    val targetRect = remember(activeHeroIndex, aspectByPage[activeHeroIndex], screenSize) {
        computeFitRect(activeHeroIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { screenSize = it }
            .onGloballyPositioned { overlayOrigin = it.positionInWindow() }
            .then(
                if (pagerReady) Modifier
                else Modifier.drawBehind { drawRect(Color(0xFF1A1A18).copy(alpha = p)) },
            ),
    ) {
        // ---- hero 转场层：展开/收起期间承载当前图，到位后无缝交给 Pager ----
        if (!pagerReady && targetRect != Rect.Zero) {
            val endRect = if (dismissing && closeStartRect != null) closeStartRect!! else targetRect
            val heroRect = if (hasSource) {
                lerp(activeAnchorBounds.translate(-overlayOrigin), endRect, p)
            } else {
                endRect
            }
            // 圆角从缩略图 12dp 平滑收敛到全屏 0dp（修正旧版反向变圆的问题）
            val heroCorner = lerpDp(12.dp, 0.dp, p)
            AsyncImage(
                model = ImageRequest.Builder(context).data(images[activeHeroIndex])
                    .size(1600, 1600).crossfade(false).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { state ->
                    if (state is AsyncImagePainter.State.Success) {
                        val s = state.painter.intrinsicSize
                        if (s.isSpecified && s.width > 0f && s.height > 0f) {
                            aspectByPage[activeHeroIndex] = s.width / s.height
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .morphRect(heroRect)
                    .graphicsLayer { if (!hasSource) alpha = p }
                    .clip(ContinuousRoundedRectangle(heroCorner))
                    .clipToBounds(),
            )
        }

        // ---- 展开完成后的正式预览层：翻页 + 缩放 + 下拉关闭 + 实况 ----
        if (pagerReady && (!dismissing || fadeDismiss)) {
            ImagePreviewStage(
                images = images,
                livePhotos = livePhotos,
                initialIndex = initialIndex,
                backdropProgress = p,
                controlsAlphaFactor = if (fadeDismiss) p else ((p - 0.85f) / 0.15f).coerceIn(0f, 1f),
                dismissing = dismissing,
                onAspectLoaded = { page, aspect -> aspectByPage[page] = aspect },
                onRequestClose = { page, dragX, dragY, dragScale, vy ->
                    close(
                        currentPage = page,
                        dragX = dragX,
                        dragY = dragY,
                        dragScale = dragScale,
                        velocityY = vy,
                        canMorph = true,
                    )
                },
                onRequestFadeClose = { page ->
                    close(currentPage = page, canMorph = false)
                },
                onDownload = onDownload,
                onDownloadLive = onDownloadLive,
            )
        }
    }
}

/**
 * 可复用的全屏图片预览核心舞台：同时服务于金标联盟 [ImagePreviewActivity] 与
 * Compose 一镜到底 [ImagePreviewOverlay]。
 */
@Composable
internal fun ImagePreviewStage(
    images: List<String>,
    livePhotos: Map<Int, List<String>>,
    initialIndex: Int,
    backdropProgress: Float,
    controlsAlphaFactor: Float,
    dismissing: Boolean,
    onPageChanged: (Int) -> Unit = {},
    onRequestClose: (page: Int, dragX: Float, dragY: Float, dragScale: Float, velocityY: Float) -> Unit,
    onRequestFadeClose: (page: Int) -> Unit = { page -> onRequestClose(page, 0f, 0f, 1f, 0f) },
    onAspectLoaded: (page: Int, aspect: Float) -> Unit = { _, _ -> },
    onDownload: (Int) -> Unit,
    onDownloadLive: (Int) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val previewBackdrop = rememberLayerBackdrop()
    val glassOn = com.linkgrab.app.ui.glass.glassRecordingActive()

    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (images.size - 1).coerceAtLeast(0)),
    ) { images.size }
    // 组件级缩放状态表：离开预览即自动释放，不再使用顶层全局 Map 泄漏状态
    val scaleRegistry = remember { androidx.compose.runtime.mutableStateMapOf<Int, Float>() }

    var playingLive by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    val liveUrl = livePhotos[pagerState.currentPage]?.firstOrNull()

    // 1:1 下拉关闭状态（仅在未放大且未播实况时接管竖向拖拽）
    val dragOffsetX = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }
    var isDraggingDismiss by remember { mutableStateOf(false) }
    var stageHeightPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(pagerState.currentPage) {
        playingLive = false
        onPageChanged(pagerState.currentPage)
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

    fun triggerClose(dragX: Float = 0f, dragY: Float = 0f, dragScale: Float = 1f, velocityY: Float = 0f) {
        val page = pagerState.currentPage
        val canMorph = pagerState.currentPageOffsetFraction == 0f &&
            (scaleRegistry[page] ?: 1f) <= 1f && !playingLive
        if (canMorph) {
            onRequestClose(page, dragX, dragY, dragScale, velocityY)
        } else {
            onRequestFadeClose(page)
        }
    }

    BackHandler { triggerClose() }

    val dragFraction = if (stageHeightPx > 0f) {
        (abs(dragOffsetY.value) / (stageHeightPx * 0.45f)).coerceIn(0f, 1f)
    } else 0f
    val dragScale = (1f - dragFraction * 0.28f).coerceIn(0.68f, 1f)
    val effectiveBackdropAlpha = (backdropProgress * (1f - dragFraction * 0.75f)).coerceIn(0f, 1f)
    val currentZoomed = (scaleRegistry[pagerState.currentPage] ?: 1f) > 1f
    val dismissDistanceThresholdPx = with(density) { 108.dp.toPx() }
    val dismissVelocityThresholdPx = with(density) { 900.dp.toPx() }
    val dismissMinDistanceOnFlingPx = with(density) { 24.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { stageHeightPx = it.height.toFloat() },
    ) {
        // 被录进 backdrop 的内容层：仅在玻璃开启且控制栏显示时录制，避免无谓的离屏合成
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = backdropProgress.coerceIn(0f, 1f) }
                .then(
                    if (glassOn && controlsVisible && !isDraggingDismiss) {
                        Modifier.layerBackdrop(previewBackdrop)
                    } else {
                        Modifier
                    },
                ),
        ) {
            // 遮罩画在录制层内部：底栏和返回钮的玻璃从这里采样
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind { drawRect(Color(0xFF1A1A18).copy(alpha = effectiveBackdropAlpha)) },
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentZoomed, playingLive, dismissing, stageHeightPx) {
                        if (currentZoomed || playingLive || dismissing) return@pointerInput
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var draggingVertical = false
                            var totalDx = 0f
                            var totalDy = 0f
                            val velocityTracker = VelocityTracker()
                            velocityTracker.addPosition(down.uptimeMillis, down.position)

                            while (true) {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount >= 2) {
                                    // 双指进入缩放：立刻让出控制权并复位拖拽偏移
                                    if (draggingVertical) {
                                        draggingVertical = false
                                        isDraggingDismiss = false
                                        scope.launch {
                                            dragOffsetX.animateTo(0f, PreviewDragResetSpring)
                                        }
                                        scope.launch {
                                            dragOffsetY.animateTo(0f, PreviewDragResetSpring)
                                        }
                                    }
                                    break
                                }
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) {
                                    if (draggingVertical) {
                                        val vel = velocityTracker.calculateVelocity()
                                        val curX = dragOffsetX.value
                                        val curY = dragOffsetY.value
                                        val shouldDismiss = abs(curY) > dismissDistanceThresholdPx ||
                                            (abs(vel.y) > dismissVelocityThresholdPx && abs(curY) > dismissMinDistanceOnFlingPx)
                                        isDraggingDismiss = false
                                        if (shouldDismiss) {
                                            val frac = if (stageHeightPx > 0f) {
                                                (abs(curY) / (stageHeightPx * 0.45f)).coerceIn(0f, 1f)
                                            } else 0f
                                            val s = (1f - frac * 0.28f).coerceIn(0.68f, 1f)
                                            triggerClose(curX, curY, s, vel.y)
                                        } else {
                                            scope.launch {
                                                dragOffsetX.animateTo(0f, PreviewDragResetSpring, vel.x)
                                            }
                                            scope.launch {
                                                dragOffsetY.animateTo(0f, PreviewDragResetSpring, vel.y)
                                            }
                                        }
                                    }
                                    break
                                }

                                val delta = change.position - change.previousPosition
                                totalDx += delta.x
                                totalDy += delta.y

                                if (!draggingVertical) {
                                    if (abs(totalDy) > touchSlop && abs(totalDy) > abs(totalDx) * 1.15f) {
                                        draggingVertical = true
                                        isDraggingDismiss = true
                                    } else if (abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                                        // 横向翻页手势，退出监听让 HorizontalPager 处理
                                        break
                                    }
                                }

                                if (draggingVertical) {
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val nextX = dragOffsetX.value + delta.x
                                    val nextY = dragOffsetY.value + delta.y
                                    scope.launch {
                                        dragOffsetX.snapTo(nextX)
                                        dragOffsetY.snapTo(nextY)
                                    }
                                    change.consume()
                                }
                            }
                        }
                    }
                    .graphicsLayer {
                        translationX = dragOffsetX.value
                        translationY = dragOffsetY.value
                        scaleX = dragScale
                        scaleY = dragScale
                    },
            ) {
                androidx.compose.foundation.pager.HorizontalPager(
                    state = pagerState,
                    key = { it },
                    userScrollEnabled = !dismissing && !isDraggingDismiss && !currentZoomed,
                ) { page ->
                    ZoomablePreviewImage(
                        url = images[page],
                        contentDescription = "预览 ${page + 1}/${images.size}",
                        scaleRegistry = scaleRegistry,
                        pageKey = page,
                        // 恢复单击切换控制栏显隐（下拉或点返回关闭）
                        onTap = { controlsVisible = !controlsVisible },
                        onImageLoaded = { aspect -> onAspectLoaded(page, aspect) },
                    )
                }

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

        // ---- 控件层：转场尾部淡入，下拉拖拽时同步渐隐 ----
        val dragControlsFade = (1f - dragFraction * 3f).coerceIn(0f, 1f)
        val controlsAlpha = (controlsAlphaFactor * dragControlsFade).coerceIn(0f, 1f)
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        if (controlsAlpha > 0f && controlsVisible) {
            Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = controlsAlpha }) {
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
                        onClick = { triggerClose() },
                        backdrop = previewBackdrop,
                        icon = IosChevronLeft,
                        contentDescription = "返回",
                        iconTint = Color.White.copy(alpha = 0.92f),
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

                // 底部页码指示：叠加导航栏安全高度，避免三键导航栏下与操作栏重叠
                if (images.size > 1) {
                    if (images.size <= 6) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = navBottom + 86.dp),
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
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = navBottom + 86.dp),
                        )
                    }
                }

                // 底部浮动操作栏：Liquid Glass 胶囊
                val barStyle = rememberGlassStyle(fill = LinkGrabGlass.DarkFill, tone = TokenTone)
                val barBlurPx = rememberGlassBlurPx(GlassSize.Chrome)
                val barShape: () -> androidx.compose.ui.graphics.Shape =
                    remember { { ContinuousRoundedRectangle(26.dp) } }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = navBottom + 18.dp)
                        .softGlass(
                            backdrop = previewBackdrop,
                            shape = barShape,
                            style = barStyle,
                            fallback = Color(0xE6141414),
                            blur = barBlurPx,
                            surface = { drawRect(Color.Black.copy(alpha = 0.30f)) },
                        )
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
    val animationScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    // 和全局按钮同一套按压：轻微生长 + 朝触点压一点，光斑跟随手指
    val highlight = remember(animationScope) { InteractiveHighlight(animationScope) }
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .graphicsLayer {
                clip = false
                val drag = computeDragTransform(
                    width = size.width,
                    height = size.height,
                    fraction = 0f,
                    pressProgress = highlight.pressProgress,
                    offset = highlight.offset,
                    density = this,
                    shapeAspectRatio = 1f,
                )
                scaleX = drag.scaleX
                scaleY = drag.scaleY
                translationX = drag.translationX
                translationY = drag.translationY
            }
            .clip(ContinuousRoundedRectangle(19.dp))
            .background(if (active) iosBlue() else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            }
            .then(highlight.modifier)
            .then(highlight.gestureModifier)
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
