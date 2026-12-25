package com.linkgrab.app

import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.OnBackInvokedDefaultInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.haooz.nexioui.navigationback.LocalNexioPredictiveBackEnabled
import com.haooz.nexioui.overlaydialog.LocalNexioRootDialogStates
import com.haooz.nexioui.overlaydialog.LocalOverlayDialogBackdrop
import com.haooz.nexioui.overlaydialog.NexioDialogEntry
import com.haooz.nexioui.overlaydialog.NexioPopupHost
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.linkgrab.app.ui.navigation.AppNavigation
import com.linkgrab.app.ui.navigation.Screen
import com.linkgrab.app.ui.navigation.isCurrentRouteWebView
import com.linkgrab.app.ui.theme.LinkGrabTheme
import com.linkgrab.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    /**
     * 待处理的外部分享文本。用 State 而不是普通字段：应用已在运行时再分享
     * 进来（onNewIntent）也要能触发解析。解析完立刻置空，保证**只解析一次**
     *（以前 MainActivity 和 HomeScreen 各解析一次，一次分享发两遍请求）。
     */
    private val pendingShareText = mutableStateOf<String?>(null)

    /** 待跳转的路由（桌面快捷方式 / 小组件用 `linkgrab://history` 之类）。 */
    private val pendingRoute = mutableStateOf<String?>(null)

    /** 冷启动 `linkgrab://parse` 时窗口尚未取得焦点，延后到 onWindowFocusChanged 再读剪贴板。 */
    private var pendingClipboardParse = false

    /**
     * 返回事件分发器：nexioui 的弹层（下拉菜单）靠它接系统返回与预测性返回手势。
     *
     * activity 1.9.3 还没实现 [NavigationEventDispatcherOwner]，只能自己搭一份：
     * 33+ 把系统的 OnBackInvokedDispatcher 接进来（这样手势进度能喂给弹层做跟手动画），
     * 没有弹层消费时落到 [onBackPressedDispatcher]，页面里的 BackHandler 照旧生效。
     */
    private val navEventOwner: NavigationEventDispatcherOwner = object : NavigationEventDispatcherOwner {
        override val navigationEventDispatcher: NavigationEventDispatcher =
            NavigationEventDispatcher(OnBackCompletedFallback { onBackPressedDispatcher.onBackPressed() })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 平板/车机也只按竖屏排版；Manifest 里已声明，这里再兜一次，
        // 避免某些启动路径（快捷方式、分享进入）绕过清单的方向设置。
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            navEventOwner.navigationEventDispatcher.addInput(
                OnBackInvokedDefaultInput(window.onBackInvokedDispatcher),
            )
        }
        handleIntent(intent)

        setContent {
            val viewModel: MainViewModel = viewModel()
            val colorMode by viewModel.colorMode.collectAsState()
            val material by viewModel.material.collectAsState()
            val monetColor by viewModel.monetColor.collectAsState()
            val shareText by pendingShareText
            val route by pendingRoute

            LaunchedEffect(shareText) {
                shareText?.takeIf { it.isNotBlank() }?.let { text ->
                    viewModel.parseUrl(text)
                    pendingShareText.value = null
                }
            }

            LinkGrabTheme(colorMode = colorMode, material = material, monetColor = monetColor) {
                CompositionLocalProvider(
                    LocalNavigationEventDispatcherOwner provides navEventOwner,
                    // 13 以下没有预测性返回手势，弹层按普通返回处理
                    LocalNexioPredictiveBackEnabled provides (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU),
                ) {
                // nexioui 的下拉面板不在原地画，而是挂进一个弹层列表，由宿主画在底栏之后。
                // nexioui 的 Scaffold 会提供这个列表；LinkGrab 不用它的 Scaffold，这里自己给一份。
                val popupStates = remember { mutableStateListOf<NexioDialogEntry>() }
                // 传自定义 onDraw 令 contentOnlyCapture = false：录制 0.5× 采样层后
                // 仍走原始 1× drawContent()，消除首帧半分辨率缩放闪烁；
                // 仅在有弹层、非 WebView 页面且开启材质时挂载，按稳定 key 录一帧。
                val dialogOnDraw: ContentDrawScope.() -> Unit = remember { { drawContent() } }
                val dialogBackdrop = rememberLayerBackdrop(recordScale = 0.5f, onDraw = dialogOnDraw)
                val onWebViewRoute = isCurrentRouteWebView()
                val glassEnabled = (material ?: GlassMaterialLevel.SOFT) != GlassMaterialLevel.NONE
                val captureDialogBackdrop = popupStates.isNotEmpty() && !onWebViewRoute && glassEnabled
                val dialogRecordKey = remember(captureDialogBackdrop, popupStates.size, colorMode, material, monetColor) {
                    if (captureDialogBackdrop) listOf(popupStates.size, colorMode, material, monetColor) else null
                }
                val dialogBackdropModifier = if (captureDialogBackdrop) {
                    Modifier.layerBackdrop(
                        backdrop = dialogBackdrop,
                        recordKey = dialogRecordKey,
                    )
                } else {
                    Modifier
                }
                CompositionLocalProvider(
                    LocalNexioRootDialogStates provides popupStates,
                    LocalOverlayDialogBackdrop provides dialogBackdrop,
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxSize().then(dialogBackdropModifier)) {
                            AppNavigation(
                                viewModel = viewModel,
                                initialShareText = shareText,
                                initialRoute = route,
                                onRouteConsumed = { pendingRoute.value = null },
                            )
                        }
                        NexioPopupHost()
                    }
                }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && pendingClipboardParse) {
            pendingClipboardParse = false
            consumeClipboardParse()
        }
    }

    private fun consumeClipboardParse() {
        val text = readClipboard()
        if (text.isNullOrBlank()) {
            // 剪贴板里没有东西：回首页，别停在空白页
            pendingRoute.value = Screen.MainTabs.route
        } else {
            pendingShareText.value = text
        }
    }

    /**
     * 三类入口统一在这里分发：
     * 1. 桌面快捷方式 / 小组件：`linkgrab://parse`（读剪贴板解析）、`linkgrab://history`
     * 2. 其它应用分享文本：ACTION_SEND / ACTION_PROCESS_TEXT
     * 3. 直接用链接打开：ACTION_VIEW
     */
    private fun handleIntent(intent: Intent?) {
        val uri = intent?.data
        if (uri != null && uri.scheme == LINKGRAB_SCHEME) {
            when (uri.host) {
                "parse" -> {
                    // Android 10+ 无窗口焦点时读剪贴板恒为 null，冷启动先挂起等获焦再读
                    if (hasWindowFocus()) {
                        consumeClipboardParse()
                    } else {
                        pendingClipboardParse = true
                    }
                }
                "history" -> pendingRoute.value = Screen.History.route
            }
            return
        }
        getShareText(intent)?.takeIf { it.isNotBlank() }?.let { pendingShareText.value = it }
    }

    private fun readClipboard(): String? {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        return clipboard.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.text
            ?.toString()
    }

    private fun getShareText(intent: Intent?): String? {
        return when (intent?.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            Intent.ACTION_VIEW -> intent.data?.toString()
            else -> null
        }
    }

    private companion object {
        const val LINKGRAB_SCHEME = "linkgrab"
    }
}
