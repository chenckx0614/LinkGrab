package com.linkgrab.app.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.haooz.nexioui.overlaydialog.LocalNexioRootDialogStates
import com.haooz.nexioui.overlaydialog.LocalOverlayDialogBackdrop
import com.haooz.nexioui.overlaydialog.NexioDialogEntry
import com.haooz.nexioui.overlaydialog.NexioPopupHost
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.linkgrab.app.ui.glass.rememberLastNonNull
import com.linkgrab.app.ui.motion.SharedViewBridge
import com.linkgrab.app.ui.theme.LinkGrabTheme

internal data class PreviewSession(
    val images: List<String>,
    val livePhotos: Map<Int, List<String>>,
    val initialIndex: Int,
    val boundsProvider: (Int) -> Rect?,
    val colorMode: Int,
    val material: GlassMaterialLevel?,
    val monetColor: Boolean,
    val onDownload: (Int) -> Unit,
    val onSaveLive: (index: Int, asMotionPhoto: Boolean) -> Unit,
)

/**
 * 内存会话暂存：供金标联盟（ITGSA）统一动画启动的 [ImagePreviewActivity] 读取当前图片列表、
 * 实时缩略图坐标与下载回调，避免通过 Intent 传递大列表或丢失实时坐标映射。
 */
internal object PreviewSessionStore {
    @Volatile
    var current: PreviewSession? = null
}

/**
 * 轻量图片预览 Activity：仅在支持金标联盟（ITGSA SharedView Kit）统一「一镜到底」协议的
 * 机型（小米 / OPPO / vivo / 荣耀等）上启用。
 *
 * - 进入时由系统级 `ViewAnimationManager.makeViewAnimationOptions` 从缩略图精准展开；
 * - 翻页后关闭时调用 [SharedViewBridge.updateReturnTarget] 将返回目标动态更新为当前页缩略图坐标，
 *   再调用 `finishAfterTransition()`，确保滑到任意一张图都能精准飞回对应缩略图。
 */
class ImagePreviewActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()

        val session = PreviewSessionStore.current
        if (session == null || session.images.isEmpty()) {
            finish()
            return
        }

        setContent {
            val density = LocalDensity.current
            val cornerRadiusPx = remember(density) { with(density) { 12.dp.toPx() } }
            var pendingLiveIndex by remember { mutableStateOf<Int?>(null) }
            var currentPage by remember { mutableIntStateOf(session.initialIndex) }

            val rootView = LocalView.current
            DisposableEffect(Unit) {
                val controller = WindowCompat.getInsetsController(window, rootView)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
                onDispose {}
            }

            // 每次翻页立刻把返回目标同步给系统，确保全面屏侧滑手势返回也精准飞回当前页缩略图
            LaunchedEffect(currentPage) {
                SharedViewBridge.updateReturnTarget(
                    activity = this@ImagePreviewActivity,
                    targetBoundsInWindow = session.boundsProvider(currentPage),
                    cornerRadiusPx = cornerRadiusPx,
                    backgroundColor = AndroidColor.BLACK,
                )
            }

            fun closeWithReturnTarget(page: Int) {
                val targetBounds = session.boundsProvider(page)
                SharedViewBridge.updateReturnTarget(
                    activity = this@ImagePreviewActivity,
                    targetBoundsInWindow = targetBounds,
                    cornerRadiusPx = cornerRadiusPx,
                    backgroundColor = AndroidColor.BLACK,
                )
                finishAfterTransition()
            }

            LinkGrabTheme(
                colorMode = session.colorMode,
                material = session.material,
                monetColor = session.monetColor,
            ) {
                val popupStates = remember { mutableStateListOf<NexioDialogEntry>() }
                val dialogOnDraw: ContentDrawScope.() -> Unit = remember { { drawContent() } }
                val dialogBackdrop = rememberLayerBackdrop(recordScale = 0.5f, onDraw = dialogOnDraw)
                val glassEnabled = (session.material ?: GlassMaterialLevel.SOFT) != GlassMaterialLevel.NONE
                val captureDialogBackdrop = popupStates.isNotEmpty() && glassEnabled
                val dialogRecordKey = remember(captureDialogBackdrop, popupStates.size) {
                    if (captureDialogBackdrop) popupStates.size else null
                }

                CompositionLocalProvider(
                    LocalNexioRootDialogStates provides popupStates,
                    LocalOverlayDialogBackdrop provides dialogBackdrop,
                ) {
                    Box(Modifier.fillMaxSize()) {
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
                            ImagePreviewStage(
                                images = session.images,
                                livePhotos = session.livePhotos,
                                initialIndex = session.initialIndex,
                                backdropProgress = 1f,
                                controlsAlphaFactor = 1f,
                                dismissing = false,
                                onPageChanged = { currentPage = it },
                                onRequestClose = { page, _, _, _, _ ->
                                    closeWithReturnTarget(page)
                                },
                                onDownload = session.onDownload,
                                onDownloadLive = { index -> pendingLiveIndex = index },
                            )
                        }
                        NexioPopupHost()
                    }
                }

                val liveTarget = rememberLastNonNull(pendingLiveIndex)
                liveTarget?.let { index ->
                    LivePhotoSaveDialog(
                        show = pendingLiveIndex != null,
                        count = 1,
                        onDismiss = { pendingLiveIndex = null },
                        onSave = { motion ->
                            session.onSaveLive(index, motion)
                            pendingLiveIndex = null
                        },
                    )
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, ImagePreviewActivity::class.java)
    }
}
