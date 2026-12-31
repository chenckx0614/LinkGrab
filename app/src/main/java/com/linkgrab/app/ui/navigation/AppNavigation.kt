package com.linkgrab.app.ui.navigation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.lang.ref.WeakReference
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import com.linkgrab.app.ui.designsystem.LinkGrabUi
import com.linkgrab.app.ui.designsystem.softGlassDockInset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.Alignment
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.LocalGlassMaterialLevel
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.linkgrab.app.ui.glass.LinkGrabBottomBar
import com.linkgrab.app.ui.glass.glassRecordingActive
import com.linkgrab.app.ui.motion.CircleButtonMorphOverlay
import com.linkgrab.app.ui.motion.NewYearGreeting
import com.linkgrab.app.ui.motion.NewYearGreetingOverlay
import com.linkgrab.app.ui.motion.NewYearTheme
import com.linkgrab.app.ui.motion.SharedViewBridge
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.DisposableEffect
import androidx.navigation.NavController
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import com.linkgrab.app.ui.screens.SettingsActivity
import com.linkgrab.app.ui.screens.SettingsSession
import com.linkgrab.app.ui.screens.SettingsSessionStore
import com.linkgrab.app.ui.screens.AboutScreen
import com.linkgrab.app.ui.screens.BatchResultScreen
import com.linkgrab.app.ui.screens.DonateScreen
import com.linkgrab.app.ui.screens.DownloadsScreen
import com.linkgrab.app.ui.screens.FileTransferScreen
import com.linkgrab.app.ui.screens.GameScreen
import com.linkgrab.app.ui.screens.GuideScreen
import com.linkgrab.app.ui.screens.HistoryScreen
import com.linkgrab.app.ui.screens.HomeScreen
import com.linkgrab.app.ui.screens.ImageConvertScreen
import com.linkgrab.app.ui.screens.MusicScreen
import com.linkgrab.app.ui.screens.PanDirectScreen
import com.linkgrab.app.ui.screens.ResultScreen
import com.linkgrab.app.ui.screens.SettingsScreen
import com.linkgrab.app.ui.screens.ToolboxScreen
import com.linkgrab.app.ui.screens.GameUrl
import com.linkgrab.app.ui.screens.ToolWebScreen
import com.linkgrab.app.ui.screens.UpdateLogScreen
import com.linkgrab.app.ui.screens.UpdateSettingsScreen
import com.linkgrab.app.ui.glass.IOS26UpdateDialog
import com.linkgrab.app.ui.glass.rememberLastNonNull
import com.linkgrab.app.ui.screens.VideoToAudioScreen
import com.linkgrab.app.ui.theme.iosBackground
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.iosError
import com.linkgrab.app.ui.theme.IOSGreen
import com.linkgrab.app.ui.theme.iosGlass
import com.linkgrab.app.ui.theme.iosGlassStroke
import com.linkgrab.app.ui.theme.isInDarkTheme
import com.linkgrab.app.update.UpdateDownloadStatus
import com.linkgrab.app.update.UpdateResult
import com.linkgrab.app.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String) {
    data object Guide : Screen("guide", "引导")
    // 三个主标签页共用一个宿主：HorizontalPager 1:1 跟手滑动 + 弹簧吸附
    //（学习自 Nexio 课程表的主 tab 切换），不再各占一个导航目的地。
    data object MainTabs : Screen("main_tabs", "主页")
    data object Result : Screen("result", "解析结果")
    data object UpdateLog : Screen("update_log", "更新日志")
    data object UpdateSettings : Screen("update_settings", "更新设置")
    data object Downloads : Screen("downloads", "下载管理")
    data object BatchResult : Screen("batch_result", "批量解析")
    data object About : Screen("about", "关于应用")
    data object Donate : Screen("donate", "捐赠支持")
    data object Game : Screen("game", "奶蛙消消乐")
    data object FileTransfer : Screen("file_transfer", "文件传输")
    data object ToolWeb : Screen("tool_web", "工具网页")
    data object History : Screen("history", "历史记录")
    data object VideoToAudio : Screen("video_to_audio", "视频转音频")
    data object ImageConvert : Screen("image_convert", "图片转格式")
    data object Music : Screen("music", "音乐解析下载")
    data object PanDirect : Screen("pan_direct", "网盘直链")
}

// MARK: - Page transitions (iOS 26 push / pop)

/** iOS system deceleration curve — fast start, long smooth tail. */
private val iosEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

/** NexioSchedule 的二级页缓动（AGPL-3.0）：温和起步、后段长减速。 */
private val hyperEnterEasing = androidx.compose.animation.core.Easing { fraction ->
    val t = fraction.coerceIn(0f, 1f)
    val k = 0.48f
    val shaped = if (t <= k) -t * t * t / (k * k) + 2f * t * t / k else t
    1f - (1f - shaped).toDouble().pow(4.5).toFloat()
}
private val hyperExitEasing = CubicBezierEasing(0.36f, 0.18f, 0.3f, 0.85f)

/** 承载 WebView 的页面：不套覆盖式模糊外壳，原因见 [IOSPageSurface]。 */
private val WebViewHostRoutes = setOf(Screen.Game.route, Screen.ToolWeb.route)

/** 当前目的地是否为承载 WebView 的页面（根部弹窗采样层据此跳过录制 WebView）。 */
fun isCurrentRouteWebView(): Boolean = currentRouteState.value in WebViewHostRoutes

/**
 * 页面自身路由：页面据此与「当前目的地」比对，判断自己是否被上层页面覆盖。
 * 被覆盖的页面套上模糊遮罩——iOS push 的核心语言：新页滑入，旧页原地
 * 渐糊渐暗，等新页盖上来。
 */
private val LocalMyRoute = staticCompositionLocalOf<String?> { null }

/**
 * 当前目的地路由（全局快照状态）。由 AppNavigation 里的
 * OnDestinationChangedListener 在导航提交的瞬间写入——与转场开始同步，
 * 被覆盖页由此立刻拿到 target=1 开始套模糊。
 */
private val currentRouteState = mutableStateOf<String?>(null)

/**
 * 退栈里的路由快照（栈底 → 栈顶）。
 *
 * 判断「谁该压暗」只看当前路由是不够的：pop 时正在离场的那一页也不再是当前页，
 * 于是它会把自己压暗——返回过程中上层页越滑越灰，是最扎眼的那个 bug。
 * 这里同时记下上一次的目的地与本次是不是「回退」，让离场页可以被排除在压暗之外。
 */
private val routeStackState = mutableStateOf<List<String>>(emptyList())

/** 上一个目的地路由：pop 时用来认出「正在离场的那一页」。 */
private val previousRouteState = mutableStateOf<String?>(null)

/** 本次导航是不是回退（目标页原本就在栈里）。 */
private val navIsPopState = mutableStateOf(false)

/** 文叔叔：免登录大文件传输。 */
const val WenshushuUrl = "https://www.wenshushu.cn/"

/**
 * 引导结束进入主界面。[GuideScreen] 是盖在 NavHost 上的一层浮层：它缩到 0.8 +
 * 模糊 + 淡出的同时，主界面从 1.36 弹回 1（参照课程表 oobe 收尾）。
 */
private const val MAIN_ENTER_MILLIS = 700
private const val MAIN_FADE_MILLIS = 230
private const val MAIN_FADE_DELAY_MILLIS = 60
private const val MAIN_ENTER_SCALE = 1.36f

/** 主界面弹入的曲线：阻尼 0.65、角频率 10.5 的欠阻尼阶跃响应，过冲一次再收敛。 */
private val MainEnterSpringEasing = Easing { f ->
    if (f <= 0f) {
        0f
    } else if (f >= 1f) {
        1f
    } else {
        val damping = 0.65f
        val omega = 10.5f
        val omegaD = omega * sqrt(1f - damping * damping)
        val envelope = exp((-damping * omega * f).toDouble()).toFloat()
        1f - envelope * (cos(omegaD * f) + damping / sqrt(1f - damping * damping) * sin(omegaD * f))
    }
}

/** 主界面淡入的曲线：正弦缓出。 */
private val MainFadeEasing = Easing { f -> sin(f * PI.toFloat() / 2f) }

/** 引导结束进入主界面：淡入 + 轻微放大，避免从右侧硬推进来。 */
private val guideFinishEnter: EnterTransition =
    fadeIn(tween(340, easing = iosEasing)) +
        scaleIn(initialScale = 0.96f, animationSpec = tween(340, easing = iosEasing))

/**
 * 二级页转场（覆盖式）：
 * - push：新页从右滑入盖住旧页；旧页被推着左移 28% 屏宽，同时套上暗化遮罩
 *   （见 [IOSPageSurface]）——位移给「推进」的层次感。
 * - pop：上层页滑出右侧，下层页从让位处滑回原位、遮罩同步恢复。
 *
 * 转场窗口内底栏的采样层已摘除（见 transitioning），WebView 已延迟挂载（GameScreen）。
 */

/**
 * Nexio 式次级页：新页覆盖、下层让位 24%。
 * 时长与课程表对齐（进 600 / 出 320，见其 AppNavHost 的 NAV_ENTER_DURATION / NAV_EXIT_DURATION），
 * 比上一版（720 / 480）利落一档。
 */
private val hyperPushEnter: EnterTransition = slideInHorizontally(
    animationSpec = tween(600, easing = hyperEnterEasing),
    initialOffsetX = { it },
)
private val hyperPushExit: ExitTransition = slideOutHorizontally(
    animationSpec = tween(600, easing = hyperEnterEasing),
    targetOffsetX = { -(it * 24 / 100) },
)
private val hyperPopEnter: EnterTransition = slideInHorizontally(
    animationSpec = tween(320, easing = hyperExitEasing),
    initialOffsetX = { -(it * 24 / 100) },
)
private val hyperPopExit: ExitTransition = slideOutHorizontally(
    animationSpec = tween(320, easing = hyperExitEasing),
    targetOffsetX = { it },
)

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isFromGuide(): Boolean =
    initialState.destination.route == Screen.Guide.route

/**
 * 每个普通页面的外壳：左边缘投影 + **覆盖式模糊遮罩**。
 *
 * 页面通过 [LocalMyRoute] 与 [currentRouteState] 判断自己是不是当前页：
 * - 是当前页 → 清晰（cover=0）；
 * - 不是（被上层页面盖住）→ 目标 cover=1，blur + 暗化随转场同步加深。
 *   位移（30% 视差）由转场参数负责，模糊由本外壳负责，两者叠加成
 *   iOS 式的「退后一层」观感。
 *
 * 用 rememberSaveable 记住上一次的覆盖状态：pop 回到本页时，页面重新
 * 进组合的初值是「曾被覆盖(1)」，随后目标变为 0 —— 于是它从模糊平滑
 * 恢复清晰，而不是瞬间硬切。push 时旧页的模糊动画在页面被移除前就已
 * 把 lastTarget 写成 1，下次回到它时初值正确。
 *
 * 阴影是常驻的（不做动画），开销只是一层 elevation 绘制。
 *
 * 例外：承载 WebView 的页面（[WebViewHostRoutes]）不套这层外壳——WebView 走
 * Chromium 自己的合成，外面包 blur/RenderEffect 容易导致局部灰白、内容只画
 * 一半；这类页面不透明、也不会被盖上，外壳没有收益。
 */
@Composable
private fun IOSPageSurface(content: @Composable () -> Unit) {
    val myRoute = LocalMyRoute.current
    if (myRoute in WebViewHostRoutes) {
        // WebView 是 Chromium 自己的合成表面（functor），外面再包 RenderEffect
        // 模糊 / graphicsLayer 时，画面可能出现整块灰白、内容不重绘、只画一半
        // 的问题（同一页面用系统浏览器打开完全正常）。这类页面本身不透明、
        // 也不会被别的页面盖住（返回即销毁），所以直接原样渲染。
        content()
        return
    }
    // 离场页（pop 时正在滑出去的那一页）不压暗：它不是被盖住，而是在被揭开。
    val leaving = navIsPopState.value &&
        myRoute != null &&
        myRoute == previousRouteState.value &&
        myRoute != currentRouteState.value
    // 其余页面：只要不是当前目的地，就算被上层页盖住。
    val covered = !leaving && myRoute != null && myRoute != currentRouteState.value
    val target = if (covered) 1f else 0f
    var lastTarget by rememberSaveable { mutableFloatStateOf(target) }
    val cover = remember { Animatable(lastTarget) }
    LaunchedEffect(target) {
        lastTarget = target
        if (cover.value != target) {
            val duration = if (target == 1f) 600 else 320
            val easing = if (target == 1f) hyperEnterEasing else hyperExitEasing
            cover.animateTo(target, tween(duration, easing = easing))
        }
    }
    val coverValue = cover.value

    Box(
        Modifier
            .fillMaxSize()
            .shadow(elevation = 8.dp, shape = RectangleShape, clip = false)
            .drawWithContent {
                drawContent()
                if (coverValue > 0.001f) drawRect(Color.Black.copy(alpha = 0.42f * coverValue))
            }
    ) {
        content()
    }
}

/**
 * 统一的页面注册：所有普通页面共用同一套 push/pop 转场，
 * 并自动套上 [IOSPageSurface]。避免在每个 composable 里重复抄四行。
 */
private fun NavGraphBuilder.iosPage(
    route: String,
    content: @Composable () -> Unit,
) = composable(
    route = route,
    enterTransition = { if (isFromGuide()) guideFinishEnter else hyperPushEnter },
    exitTransition = { if (targetState.destination.route == Screen.Guide.route) ExitTransition.None else hyperPushExit },
    popEnterTransition = { if (isFromGuide()) guideFinishEnter else hyperPopEnter },
    popExitTransition = { if (targetState.destination.route == Screen.Guide.route) ExitTransition.None else hyperPopExit },
) {
    CompositionLocalProvider(LocalMyRoute provides route) {
        IOSPageSurface { content() }
    }
}

// MARK: - 主标签页 HorizontalPager（页面切换动画学习自 Nexio 课程表）

/** 点底栏 tab 时的翻页弹簧（相邻页，略偏软）。 */
private val MainTabPagerAnimSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 320f,
)

/** 跨页（首页↔设置，距离 2 页）更缓，避免长距离仍按同刚度显得急。 */
private val MainTabPagerCrossPageAnimSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 240f,
)

/** 动画切到目标主 tab；正常结束后若未精确落页则强制吸附。 */
private suspend fun PagerState.animateMainTabTo(target: Int) {
    val distance = abs(target - currentPage)
    val spec = if (distance > 1) MainTabPagerCrossPageAnimSpec else MainTabPagerAnimSpec
    try {
        animateScrollToPage(target, animationSpec = spec)
    } catch (e: CancellationException) {
        throw e
    }
    if (currentPage != target || abs(currentPageOffsetFraction) > 0.001f) {
        scrollToPage(target)
    }
}

/**
 * 两个主标签页的 pager 宿主（首页 / 工具箱）：页面随手势 1:1 横移，松手按弹簧 settle；
 * 点底栏 tab 走 [animateMainTabTo]。设置已移至底栏右侧圆形按钮，点按一镜到底展开为二级页。
 */
@Composable
private fun MainTabs(
    viewModel: MainViewModel,
    pagerState: PagerState,
    initialShareText: String?,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit,
    onNavigateToVideoToAudio: () -> Unit,
    onNavigateToImageConvert: () -> Unit,
    onNavigateToMusic: () -> Unit,
    onNavigateToGame: () -> Unit,
    onNavigateToFileTransfer: () -> Unit,
    onNavigateToPanDirect: () -> Unit = {},
) {
    // 手势切页开关（设置里可关）：关掉后左右滑动不再切页，点底栏 tab 照常动画翻页
    val swipeEnabled by viewModel.swipeSwitchPages.collectAsState()
    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
        userScrollEnabled = swipeEnabled,
    ) { page ->
        // 注意：这里不要再套 IOSPageSurface。它的投影是用来表达「层叠页面」
        // 上下关系的，而 pager 内页面是左右并排的兄弟关系——套上之后，
        // 后面那页的左边缘投影会在横滑时糊到前一页上。
        // 层级阴影由 NavGraphBuilder.iosPage 在整个 MainTabs 目的地上统一施加。
        // 页序与底栏一致：首页 / 工具箱
        when (page) {
            0 -> HomeScreen(
                viewModel = viewModel,
                onNavigateToHistory = onNavigateToHistory,
                initialShareText = initialShareText,
            )
            else -> ToolboxScreen(
                onNavigateToVideoToAudio = onNavigateToVideoToAudio,
                onNavigateToImageConvert = onNavigateToImageConvert,
                onNavigateToMusic = onNavigateToMusic,
                onNavigateToGame = onNavigateToGame,
                onNavigateToFileTransfer = onNavigateToFileTransfer,
                onNavigateToPanDirect = onNavigateToPanDirect,
            )
        }
    }
}

/**
 * 设置二级页的一镜到底回退浮层（不支持金标联盟统一动画接口的机型使用）：
 * 采用 [CircleButtonMorphOverlay] 两段式正圆 → G2 连续圆角矩形形变 + 齿轮轻旋衔接 +
 * 下层主界面同帧纵深微缩与柔焦模糊；通过 [initialOpened] / [onOpenFinished] 记住已展开状态，
 * 进入子页（更新设置 / 下载管理 / 关于应用）返回时直接保持全屏打开，绝不重播开合动画。
 */
@Composable
private fun SettingsMorphOverlay(
    viewModel: MainViewModel,
    sourceBounds: Rect,
    progressAnimatable: Animatable<Float, AnimationVector1D>,
    initialOpened: Boolean,
    backEnabled: Boolean,
    onOpenFinished: () -> Unit,
    onClose: () -> Unit,
    onNavigateToUpdateSettings: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToAbout: () -> Unit,
) {
    val isDark = isInDarkTheme()
    val buttonSurface = if (isDark) Color(0xFF1E2128) else Color(0xFFF6F7FA)
    val iconTint = if (isDark) Color.White.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.85f)
    // 与底栏真实圆形按钮保持 1:1 图标尺寸（非液态 BottomBar 为 28dp，液态圆钮为 24dp），
    // 消除点击展开与收回瞬间的齿轮缩小/跳大感。
    val iconSize = if (LocalGlassMaterialLevel.current == GlassMaterialLevel.LIQUID) 24.dp else 28.dp
    CircleButtonMorphOverlay(
        sourceBoundsInWindow = sourceBounds,
        buttonIcon = Icons.Default.Settings,
        buttonIconTint = iconTint,
        buttonSurfaceColor = buttonSurface,
        targetSurfaceColor = iosBackground(),
        buttonIconSize = iconSize,
        progressAnimatable = progressAnimatable,
        initialOpened = initialOpened,
        backEnabled = backEnabled,
        onOpenFinished = onOpenFinished,
        onDismissFinished = onClose,
    ) { requestClose ->
        SettingsScreen(
            viewModel = viewModel,
            onBack = { requestClose() },
            onNavigateToUpdateSettings = onNavigateToUpdateSettings,
            onNavigateToDownloads = onNavigateToDownloads,
            onNavigateToAbout = onNavigateToAbout,
        )
    }
}

@Composable
fun AppNavigation(
    viewModel: MainViewModel,
    initialShareText: String? = null,
    /** 桌面快捷方式 / 小组件带进来的目标路由（一次性）。 */
    initialRoute: String? = null,
    /** 路由已消费，通知外层清掉，避免重组时重复跳转。 */
    onRouteConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // 快捷方式/小组件直达：等 NavHost 起来再跳（首帧 LaunchedEffect 之后）
    LaunchedEffect(initialRoute) {
        val route = initialRoute ?: return@LaunchedEffect
        onRouteConsumed()
        if (route != Screen.MainTabs.route) {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    val onMainTabs = currentDestination?.route == Screen.MainTabs.route
    val context = LocalContext.current
    // 主 tab pager（首页 / 工具箱）：提升到这里是为了让底栏也能驱动翻页。
    val mainPagerState = rememberPagerState(initialPage = 0) { 2 }
    val pagerScope = rememberCoroutineScope()
    // 设置二级页一镜到底浮层状态 & 底栏右侧圆形设置按钮的窗口坐标 / 共享进度动画轴
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var settingsMorphCompleted by rememberSaveable { mutableStateOf(false) }
    var settingsButtonBounds by remember { mutableStateOf(Rect.Zero) }
    val settingsMorphProgress = remember { Animatable(0f) }

    // 「解析成功跳结果页」是一次性事件，不能由持久状态推导。
    // 统一在这里监听，首页和历史页发起的解析都会走到这里。
    LaunchedEffect(Unit) {
        viewModel.navigateToResult.collect {
            navController.navigate(Screen.Result.route) {
                launchSingleTop = true
                restoreState = false
            }
        }
    }
    // 批量解析（多条链接）→ 批量结果页
    LaunchedEffect(Unit) {
        viewModel.navigateToBatch.collect {
            navController.navigate(Screen.BatchResult.route) {
                launchSingleTop = true
            }
        }
    }

    BackHandler(
        enabled = currentDestination?.route != null &&
            currentDestination?.route != Screen.MainTabs.route,
    ) {
        navController.popBackStack()
    }
    val dataLoaded by viewModel.dataLoaded.collectAsState()
    // 首启引导：不再是导航栈里的一页，而是盖在主界面之上的一层浮层——
    // 这样它退场时缩下去，下面已经是活着的主界面（课程表 oobe 就是这么做的）。
    var guideVisible by remember { mutableStateOf(false) }
    var guideDecided by remember { mutableStateOf(false) }
    // 2027 新年祝福浮层（2026-12-31 ~ 2027-01-03 期间每天一次，避让引导与直达分享）
    var newYearVisible by remember { mutableStateOf(false) }
    var newYearDecided by remember { mutableStateOf(false) }
    val newYearCopy = remember { NewYearGreeting.copyFor() }
    // 引导最后一页要选材质，先读一下当前档位当默认选中
    val currentMaterial by viewModel.material.collectAsState()
    // 主界面入场：引导在的时候先缩到 1.36、透明；引导开始退场时弹回 1。
    val mainEnterScale = remember { Animatable(1f) }
    val mainEnterAlpha = remember { Animatable(1f) }
    // 工具箱网页类工具的目标地址（路由不带参数，用状态传递）。
    var toolWebUrl by remember { mutableStateOf<String?>(null) }
    // 网盘直链等需要桌面版网页登录的站点：按入口切换 UA
    var toolWebDesktop by remember { mutableStateOf(false) }
    val navOnDraw: ContentDrawScope.() -> Unit = remember {
        { drawRect(Color.White.copy(alpha = 0.08f)); drawContent() }
    }
    val liquidBackdrop = rememberLayerBackdrop(onDraw = navOnDraw)
    // 无材质档没有东西可采样，底栏的采样层一律不挂
    val glassOn = glassRecordingActive()

    // 转场期间暂停录制底栏的采样层。
    // 整个 NavHost 都被录进 liquidBackdrop（底栏玻璃要采样它做模糊），而转场时
    // 页面每帧都在位移 —— 于是这块**全屏**采样层每帧重录一次，底栏还要再对它做
    // 一次模糊采样，两笔全屏开销叠在一帧里，转场必掉帧。
    // 这里在页面切换期间摘掉录制：层里保留上一帧稳定态的画面，底栏玻璃继续显示
    // （略微滞后于滑动的页面，但那本来就是一团模糊），转场结束再恢复录制。
    var transitioning by remember { mutableStateOf(false) }
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val newRoute = destination.route ?: return@OnDestinationChangedListener
            // 自己记一份访问栈：导航框架的 currentBackStack 在目的地回调那一瞬可能
            // 还没刷新，拿它判「是不是回退」会误判，于是离场页又会把自己压暗。
            val oldStack = routeStackState.value
            val idx = oldStack.indexOfLast { it == newRoute }
            val isPop = idx >= 0 && idx != oldStack.lastIndex
            navIsPopState.value = isPop
            previousRouteState.value = oldStack.lastOrNull()
            currentRouteState.value = newRoute // 覆盖式模糊遮罩依赖这个时点
            routeStackState.value =
                if (isPop) oldStack.subList(0, idx + 1).toList() else oldStack + newRoute
            transitioning = true
        }
        // 监听器可能是在初始目的地已经派发之后才挂上的，先补一次栈底
        if (routeStackState.value.isEmpty()) {
            navController.currentDestination?.route?.let { routeStackState.value = listOf(it) }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    LaunchedEffect(transitioning) {
        if (transitioning) {
            // 取最长的转场时长兜底，宁可多录一帧也别在动画中途反复开关
            delay(640)
            transitioning = false
        }
    }

    LaunchedEffect(dataLoaded) {
        if (!dataLoaded || guideDecided) return@LaunchedEffect
        if (!viewModel.guideShown.value) {
            // 先把自己压到 1.36、透明，再亮出引导层：顺序反过来会闪一帧主界面
            mainEnterScale.snapTo(MAIN_ENTER_SCALE)
            mainEnterAlpha.snapTo(0f)
            guideVisible = true
        }
        guideDecided = true
    }

    LaunchedEffect(dataLoaded, guideDecided, guideVisible, onMainTabs) {
        if (!dataLoaded || !guideDecided || guideVisible || !onMainTabs || newYearDecided) {
            return@LaunchedEffect
        }
        newYearDecided = true
        val activeDay = NewYearGreeting.activeDayKey()
        val quickLaunch = !initialShareText.isNullOrBlank() || !initialRoute.isNullOrBlank()
        if (activeDay != null && !quickLaunch && viewModel.newYearSeenDay.value != activeDay) {
            newYearVisible = true
        }
    }

    // 设置还没读出来、或还没决定要不要显示引导，用一层与应用背景同色的遮挡盖住
    // NavHost。这样首页一帧都不会露出来（以前就是这里闪一下）。
    val coveringSplash = !dataLoaded || !guideDecided

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {},
    ) { _ ->
        // An opaque base layer: during a transition both pages are partially
        // off-screen, and without it the window background (white) shows
        // through as a flash between pages.
        Box(Modifier.fillMaxSize().background(iosBackground())) {
            // 采样层的挂载与录制拆开控制（v3.4.39）：
            // 之前是把 MainTabs 的 modifier 在「空」和 layerBackdrop 之间来回切
            // （recordNavBackdrop = glassOn && !transitioning && onMainTabs）。节点一
            // detach，LayerBackdropNode.onDetach() 就把 backdrop.layerCoordinates 清成
            // null，底栏玻璃 drawBackdrop() 拿不到坐标直接 return —— 那一瞬底栏什么都
            // 不画，就是「切页面 / 莫奈取色重组时底栏丢模糊」的来源。
            // 现在照课程表的做法：除无材质档外**采样层常驻**，转场/详情页期间只停录制，
            // 层里保留上一帧稳定画面（转场时底栏本来也是一团模糊，滞后无感），落定后
            // 由 recordKey 变化补录一帧。
            //
            // 注意 recordKey 必须非 null：库里 recordKey == null 表示「每帧都录」，
            // 只有给了稳定指纹才能跳过录制。mustRecord 用 remember 出的稳定 lambda
            //（内部读 rememberUpdatedState），否则每次重组 equals 失败都会强制重录。
            val canRecordNav by rememberUpdatedState(!transitioning && onMainTabs && !settingsOpen && glassOn)
            val navMustRecord: () -> Boolean = remember { { canRecordNav } }
            val navRecordKey = remember(transitioning, onMainTabs, settingsOpen, glassOn) {
                listOf(transitioning, onMainTabs, settingsOpen, glassOn)
            }
            // 主界面入场层：引导在场时缩到 1.36、透明，引导退场时弹回 1
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = mainEnterScale.value
                        scaleY = mainEnterScale.value
                        alpha = mainEnterAlpha.value
                    },
            ) {
            NavHost(
                navController = navController,
                startDestination = Screen.MainTabs.route,
                modifier = Modifier
                    .fillMaxSize(),
            ) {

            // 三个主标签页共用一个 pager 宿主：随手势 1:1 滑动 + 弹簧吸附；
            // 打开 / 离开详情页仍走 iOS 视差 push/pop（见 iosPage）。
            iosPage(Screen.MainTabs.route) {
                val bgDensity = LocalDensity.current
                val bgBlurMaxPx = remember(bgDensity) { with(bgDensity) { 10.dp.toPx() } }
                Box(Modifier.fillMaxSize()) {
                // 下层主界面 + 底栏：设置展开时同帧纵深微缩至 0.92 + 柔焦模糊，收回时无滞后复原
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val mp = if (settingsOpen && onMainTabs) settingsMorphProgress.value.coerceIn(0f, 1f) else 0f
                            val s = 1f - 0.08f * mp
                            scaleX = s
                            scaleY = s
                            val blurPx = bgBlurMaxPx * mp
                            renderEffect = if (mp > 0.004f && mp < 0.996f && blurPx > 0.3f) {
                                BlurEffect(null, blurPx, blurPx, TileMode.Clamp)
                            } else {
                                null
                            }
                        },
                ) {
                MainTabs(
                    viewModel = viewModel,
                    modifier = if (glassOn) {
                        Modifier.layerBackdrop(
                            backdrop = liquidBackdrop,
                            recordKey = navRecordKey,
                            mustRecord = navMustRecord,
                        )
                    } else Modifier,
                    pagerState = mainPagerState,
                    initialShareText = initialShareText,
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route)
                    },
                    onNavigateToVideoToAudio = {
                        navController.navigate(Screen.VideoToAudio.route)
                    },
                    onNavigateToImageConvert = {
                        navController.navigate(Screen.ImageConvert.route)
                    },
                    onNavigateToMusic = {
                        navController.navigate(Screen.Music.route)
                    },
                    onNavigateToGame = {
                        if (viewModel.toolboxOpenInBrowser.value) {
                            // 「我的」里开了开关：消消乐也交给系统浏览器
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(GameUrl),
                                )
                            )
                        } else {
                            navController.navigate(Screen.Game.route)
                        }
                    },
                    onNavigateToFileTransfer = {
                        navController.navigate(Screen.FileTransfer.route)
                    },
                    onNavigateToPanDirect = {
                        navController.navigate(Screen.PanDirect.route)
                    },
                )
                val dockInset = softGlassDockInset()
                val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                val dockHidden by animateFloatAsState(
                    targetValue = if (keyboardVisible) 1f else 0f,
                    animationSpec = spring(dampingRatio = 1f, stiffness = 580f, visibilityThreshold = 0.001f),
                    label = "Soft glass dock visibility",
                )
                if (dockHidden < 0.999f) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                translationY = size.height * dockHidden
                                alpha = 1f - dockHidden
                            },
                    ) {
                        var tabTarget by remember { mutableIntStateOf(mainPagerState.currentPage) }
                        var tabJob by remember { mutableStateOf<Job?>(null) }
                        val selectedIndex = if (tabJob?.isActive == true) tabTarget else mainPagerState.currentPage
                        val onTabSelected: (Int) -> Unit = { index ->
                            tabTarget = index
                            tabJob = pagerScope.launch { mainPagerState.animateMainTabTo(index) }
                        }
                        val density = LocalDensity.current
                        val pageBgArgb = iosBackground().toArgb()
                        LinkGrabBottomBar(
                            selectedTabIndex = { selectedIndex },
                            onTabSelected = onTabSelected,
                            onOpenSettings = {
                                val activity = context as? Activity
                                if (activity != null && settingsButtonBounds.width > 0f && SharedViewBridge.isSupported()) {
                                    SettingsSessionStore.current = SettingsSession(
                                        viewModelRef = WeakReference(viewModel),
                                        boundsProvider = { settingsButtonBounds },
                                    )
                                    SharedViewBridge.launch(
                                        activity = activity,
                                        intent = SettingsActivity.createIntent(context),
                                        sourceBoundsInWindow = settingsButtonBounds,
                                        cornerRadiusPx = with(density) { 28.dp.toPx() },
                                        backgroundColor = pageBgArgb,
                                        captureFallbackSnapshot = false,
                                        onFallback = {
                                            settingsMorphCompleted = false
                                            settingsOpen = true
                                        },
                                    )
                                } else {
                                    // 非金标联盟机型零延迟直接启动两段式正圆一镜到底
                                    settingsMorphCompleted = false
                                    settingsOpen = true
                                }
                            },
                            onSettingsBoundsChanged = { bounds ->
                                // 仅在未打开设置时记录按钮真实静止坐标，防止背景微缩时覆盖返回锚点
                                if (!settingsOpen && bounds.width > 0f && bounds.height > 0f) {
                                    settingsButtonBounds = bounds
                                }
                            },
                            backdrop = liquidBackdrop,
                            hideSettingsButton = settingsOpen,
                            modifier = Modifier.padding(bottom = dockInset),
                        )
                    }
                }
                } // 下层主界面纵深退让层
                if (settingsOpen) {
                    SettingsMorphOverlay(
                        viewModel = viewModel,
                        sourceBounds = settingsButtonBounds,
                        progressAnimatable = settingsMorphProgress,
                        initialOpened = settingsMorphCompleted,
                        backEnabled = onMainTabs,
                        onOpenFinished = { settingsMorphCompleted = true },
                        onClose = {
                            settingsOpen = false
                            settingsMorphCompleted = false
                        },
                        onNavigateToUpdateSettings = {
                            navController.navigate(Screen.UpdateSettings.route)
                        },
                        onNavigateToDownloads = {
                            navController.navigate(Screen.Downloads.route)
                        },
                        onNavigateToAbout = {
                            navController.navigate(Screen.About.route)
                        },
                    )
                }
            }

            }
            // Detail pages — transitions come from the shared specs above.
            iosPage(Screen.Result.route) {
                ResultScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.UpdateLog.route) {
                UpdateLogScreen(
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.UpdateSettings.route) {
                UpdateSettingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.Downloads.route) {
                DownloadsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.BatchResult.route) {
                BatchResultScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.About.route) {
                AboutScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToUpdateLog = { navController.navigate(Screen.UpdateLog.route) },
                    onNavigateToDonate = { navController.navigate(Screen.Donate.route) },
                )
            }
            iosPage(Screen.Donate.route) {
                DonateScreen(
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.Game.route) {
                GameScreen(
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.FileTransfer.route) {
                FileTransferScreen(
                    onBack = { navController.popBackStack() },
                    onOpenUrl = { url ->
                        if (viewModel.toolboxOpenInBrowser.value) {
                            // 「我的 → 通用」里开了开关：所有中转站都交给系统浏览器
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(url),
                                )
                            )
                        } else {
                            // 默认：应用内 WebView 打开（右上角菜单可随时改浏览器）
                            toolWebUrl = url
                            toolWebDesktop = false
                            navController.navigate(Screen.ToolWeb.route)
                        }
                    },
                )
            }
            iosPage(Screen.ToolWeb.route) {
                ToolWebScreen(
                    url = toolWebUrl ?: WenshushuUrl,
                    // 用户反馈文叔叔用手机页面更正常，不再强制桌面版 UA；网盘登录走桌面版
                    desktop = toolWebDesktop,
                    onBack = { navController.popBackStack() },
                )
            }
            iosPage(Screen.VideoToAudio.route) {
                VideoToAudioScreen(onBack = { navController.popBackStack() })
            }
            iosPage(Screen.ImageConvert.route) {
                ImageConvertScreen(onBack = { navController.popBackStack() })
            }
            iosPage(Screen.Music.route) {
                MusicScreen(onBack = { navController.popBackStack() })
            }
            iosPage(Screen.PanDirect.route) {
                PanDirectScreen(
                    onBack = { navController.popBackStack() },
                    onOpenLogin = { homeUrl ->
                        // 夸克/UC 手机网页都强制引导下载 App，必须用桌面版 UA 才有网页登录
                        toolWebUrl = homeUrl
                        toolWebDesktop = true
                        navController.navigate(Screen.ToolWeb.route)
                    },
                )
            }
            iosPage(Screen.History.route) {
                HistoryScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onParseUrl = { url ->
                        viewModel.parseUrl(url)
                        navController.popBackStack()
                    },
                )
            }
        }
            } // 主界面入场层
            // 遮挡层（见 coveringSplash）：铺在 NavHost 之上，盖住还没轮到出场的内容。
            if (coveringSplash) {
                Box(Modifier.fillMaxSize().background(iosBackground()))
            }
            // 首启引导：盖在主界面之上的一层浮层（不是导航栈里的一页）
            if (guideVisible) {
                GuideScreen(
                    initialMaterial = currentMaterial ?: GlassMaterialLevel.SOFT,
                    onMaterialSelected = { viewModel.setMaterial(it) },
                    onFinishStart = {
                        // 引导缩下去的同时，主界面从 1.36 弹回 1、淡入
                        pagerScope.launch {
                            launch {
                                mainEnterAlpha.animateTo(
                                    1f,
                                    tween(
                                        MAIN_FADE_MILLIS,
                                        delayMillis = MAIN_FADE_DELAY_MILLIS,
                                        easing = MainFadeEasing,
                                    ),
                                )
                            }
                            mainEnterScale.animateTo(
                                1f,
                                tween(MAIN_ENTER_MILLIS, easing = MainEnterSpringEasing),
                            )
                        }
                    },
                    onFinished = {
                        viewModel.markGuideShown()
                        guideVisible = false
                    },
                )
            }
            if (newYearVisible) {
                NewYearGreetingOverlay(
                    theme = NewYearTheme.AURORA,
                    copy = newYearCopy,
                    onDismissFinished = {
                        viewModel.markNewYearSeen(newYearCopy.dayKey)
                        newYearVisible = false
                    },
                )
            }
        }
    }

    val updateResult by viewModel.updateResult.collectAsState()
    val updateDownloadStatus by viewModel.updateDownloadStatus.collectAsState()
    val manualUpdateCheck by viewModel.manualUpdateCheck.collectAsState()
    val updateReminderEnabled by viewModel.updateReminder.collectAsState()
    // 弹窗时机：手动检查始终弹；自动检查发现新版本时只在「更新提醒」开着时弹。
    // 关掉提醒后结果仍会写进更新设置页的面板里，只是不主动打扰。
    //
    // 弹窗改成弹层后是常驻组合、靠 show 播退场：dismiss 会清掉 updateResult，
    // 这里用最后一次满足条件的结果撑住内容，否则面板会一边往下滑一边变空。
    val updateAvailable = updateResult as? UpdateResult.UpdateAvailable
    val updateDialogOpen = updateAvailable != null && (manualUpdateCheck || updateReminderEnabled)
    val updateDialogResult = rememberLastNonNull(
        updateAvailable?.takeIf { updateDialogOpen },
    )
    updateDialogResult?.let { result ->
        // 更新弹窗：样式与信息架构移植自 Nexio 课程表的 UpdateDialog，
        // 用本项目的玻璃弹窗外壳渲染，取代原来的 Material AlertDialog。
        IOS26UpdateDialog(
            show = updateDialogOpen,
            currentVersion = result.currentVersion,
            latestVersion = result.latestVersion,
            releaseNotes = result.releaseNotes,
            downloadStatus = updateDownloadStatus,
            hasDirectDownload = result.apkDownloadUrl.isNotBlank(),
            onPrimaryAction = {
                when (updateDownloadStatus) {
                    is UpdateDownloadStatus.Idle -> {
                        if (result.apkDownloadUrl.isNotBlank()) {
                            viewModel.downloadUpdate(result.apkDownloadUrl, result.latestVersion)
                        } else {
                            // 没有直链时退回浏览器：这属于「离开弹窗」，顺带收起
                            viewModel.openUpdateInBrowser(result.htmlUrl)
                            viewModel.dismissUpdate()
                        }
                    }
                    is UpdateDownloadStatus.Downloaded -> {
                        val uri = (updateDownloadStatus as UpdateDownloadStatus.Downloaded).uri
                        viewModel.installUpdate(uri)
                    }
                    is UpdateDownloadStatus.Error -> {
                        viewModel.resetUpdateDownload()
                        viewModel.downloadUpdate(result.apkDownloadUrl, result.latestVersion)
                    }
                    else -> Unit
                }
            },
            onDismiss = {
                // 与 Nexio 一致：下载中关闭只是收起弹窗，下载继续（后台下载）。
                // 其余状态关闭时顺带清掉下载进度，避免下次打开残留中间态。
                viewModel.dismissUpdate()
                if (updateDownloadStatus !is UpdateDownloadStatus.Downloading) {
                    viewModel.resetUpdateDownload()
                }
            },
        )
    }
}
