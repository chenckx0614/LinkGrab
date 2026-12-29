package com.linkgrab.app.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
import com.linkgrab.app.ui.motion.SharedViewBridge
import com.linkgrab.app.ui.theme.LinkGrabTheme
import com.linkgrab.app.ui.theme.iosBackground
import com.linkgrab.app.viewmodel.MainViewModel
import java.lang.ref.WeakReference

internal data class SettingsSession(
    val viewModelRef: WeakReference<MainViewModel>,
    val boundsProvider: () -> Rect?,
)

/**
 * 内存会话暂存：供金标联盟（ITGSA）统一动画启动的 [SettingsActivity] 共享主界面的
 * [MainViewModel]（深色模式、材质档位、莫奈取色、下载任务与主界面实时双向同步）。
 */
internal object SettingsSessionStore {
    @Volatile
    var current: SettingsSession? = null
}

private const val ROUTE_SETTINGS_ROOT = "settings_root"
private const val ROUTE_UPDATE_SETTINGS = "update_settings"
private const val ROUTE_DOWNLOADS = "downloads"
private const val ROUTE_ABOUT = "about"
private const val ROUTE_UPDATE_LOG = "update_log"
private const val ROUTE_DONATE = "donate"

private val SettingsSubEnterEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val SettingsSubExitEasing = CubicBezierEasing(0.36f, 0.18f, 0.3f, 0.85f)

/**
 * 轻量设置二级页 Activity：在支持金标联盟（ITGSA SharedView Kit）的机型上，
 * 点击底栏右侧圆形设置按钮时由系统接管一镜到底展开，返回时精准收回底栏圆钮。
 */
class SettingsActivity : ComponentActivity() {

    private val navEventOwner: NavigationEventDispatcherOwner = object : NavigationEventDispatcherOwner {
        override val navigationEventDispatcher: NavigationEventDispatcher =
            NavigationEventDispatcher(OnBackCompletedFallback { onBackPressedDispatcher.onBackPressed() })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            navEventOwner.navigationEventDispatcher.addInput(
                OnBackInvokedDefaultInput(window.onBackInvokedDispatcher),
            )
        }

        val session = SettingsSessionStore.current
        val viewModel = session?.viewModelRef?.get()
        if (session == null || viewModel == null) {
            finish()
            return
        }

        setContent {
            val colorMode by viewModel.colorMode.collectAsState()
            val material by viewModel.material.collectAsState()
            val monetColor by viewModel.monetColor.collectAsState()
            val density = LocalDensity.current
            val cornerRadiusPx = remember(density) { with(density) { 28.dp.toPx() } }

            LinkGrabTheme(colorMode = colorMode, material = material, monetColor = monetColor) {
                val bgArgb = iosBackground().toArgb()
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val atRoot = backStackEntry?.destination?.route == null ||
                    backStackEntry?.destination?.route == ROUTE_SETTINGS_ROOT

                // 提前同步返回目标边界：确保系统侧滑返回手势触发时 ROM 已知精确的圆钮位置与底色
                LaunchedEffect(atRoot, bgArgb) {
                    if (atRoot) {
                        SharedViewBridge.updateReturnTarget(
                            activity = this@SettingsActivity,
                            targetBoundsInWindow = session.boundsProvider(),
                            cornerRadiusPx = cornerRadiusPx,
                            backgroundColor = bgArgb,
                        )
                    }
                }

                fun closeWithReturnTarget() {
                    SharedViewBridge.updateReturnTarget(
                        activity = this@SettingsActivity,
                        targetBoundsInWindow = session.boundsProvider(),
                        cornerRadiusPx = cornerRadiusPx,
                        backgroundColor = bgArgb,
                    )
                    finishAfterTransition()
                }

                BackHandler(enabled = atRoot) { closeWithReturnTarget() }

                CompositionLocalProvider(
                    LocalNavigationEventDispatcherOwner provides navEventOwner,
                    LocalNexioPredictiveBackEnabled provides (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU),
                ) {
                    val popupStates = remember { mutableStateListOf<NexioDialogEntry>() }
                    val dialogOnDraw: ContentDrawScope.() -> Unit = remember { { drawContent() } }
                    val dialogBackdrop = rememberLayerBackdrop(recordScale = 0.5f, onDraw = dialogOnDraw)
                    val glassEnabled = (material ?: GlassMaterialLevel.SOFT) != GlassMaterialLevel.NONE
                    val captureDialogBackdrop = popupStates.isNotEmpty() && glassEnabled
                    val dialogRecordKey = remember(captureDialogBackdrop, popupStates.size, colorMode, material, monetColor) {
                        if (captureDialogBackdrop) listOf(popupStates.size, colorMode, material, monetColor) else null
                    }

                    CompositionLocalProvider(
                        LocalNexioRootDialogStates provides popupStates,
                        LocalOverlayDialogBackdrop provides dialogBackdrop,
                    ) {
                        Box(Modifier.fillMaxSize().background(iosBackground())) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (captureDialogBackdrop) {
                                            Modifier.layerBackdrop(
                                                backdrop = dialogBackdrop,
                                                recordKey = dialogRecordKey,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_SETTINGS_ROOT,
                                    modifier = Modifier.fillMaxSize(),
                                    enterTransition = {
                                        slideInHorizontally(tween(360, easing = SettingsSubEnterEasing)) { it }
                                    },
                                    exitTransition = {
                                        slideOutHorizontally(tween(360, easing = SettingsSubEnterEasing)) { -(it * 24 / 100) }
                                    },
                                    popEnterTransition = {
                                        slideInHorizontally(tween(280, easing = SettingsSubExitEasing)) { -(it * 24 / 100) }
                                    },
                                    popExitTransition = {
                                        slideOutHorizontally(tween(280, easing = SettingsSubExitEasing)) { it }
                                    },
                                ) {
                                    composable(ROUTE_SETTINGS_ROOT) {
                                        SettingsScreen(
                                            viewModel = viewModel,
                                            onBack = { closeWithReturnTarget() },
                                            onNavigateToUpdateSettings = {
                                                navController.navigate(ROUTE_UPDATE_SETTINGS) { launchSingleTop = true }
                                            },
                                            onNavigateToDownloads = {
                                                navController.navigate(ROUTE_DOWNLOADS) { launchSingleTop = true }
                                            },
                                            onNavigateToAbout = {
                                                navController.navigate(ROUTE_ABOUT) { launchSingleTop = true }
                                            },
                                        )
                                    }
                                    composable(ROUTE_UPDATE_SETTINGS) {
                                        UpdateSettingsScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                        )
                                    }
                                    composable(ROUTE_DOWNLOADS) {
                                        DownloadsScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                        )
                                    }
                                    composable(ROUTE_ABOUT) {
                                        AboutScreen(
                                            onBack = { navController.popBackStack() },
                                            onNavigateToUpdateLog = {
                                                navController.navigate(ROUTE_UPDATE_LOG) { launchSingleTop = true }
                                            },
                                            onNavigateToDonate = {
                                                navController.navigate(ROUTE_DONATE) { launchSingleTop = true }
                                            },
                                        )
                                    }
                                    composable(ROUTE_UPDATE_LOG) {
                                        UpdateLogScreen(onBack = { navController.popBackStack() })
                                    }
                                    composable(ROUTE_DONATE) {
                                        DonateScreen(onBack = { navController.popBackStack() })
                                    }
                                }
                            }
                            NexioPopupHost()
                        }
                    }
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java)
    }
}
