package com.linkgrab.app.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.haooz.softglass.GlassMaterialLevel
import com.linkgrab.app.data.history.HistoryItem
import com.linkgrab.app.ui.motion.SharedViewBridge
import com.linkgrab.app.ui.theme.LinkGrabTheme
import com.linkgrab.app.ui.theme.iosBackground

internal data class HistoryDetailSession(
    val item: HistoryItem,
    val boundsProvider: () -> Rect?,
    val colorMode: Int,
    val material: GlassMaterialLevel?,
    val monetColor: Boolean,
    val onParseUrl: (String) -> Unit,
)

/**
 * 内存会话暂存：供金标联盟（ITGSA）统一动画启动的 [HistoryDetailActivity] 读取历史记录详情与回调。
 */
internal object HistoryDetailSessionStore {
    @Volatile
    var current: HistoryDetailSession? = null
}

/**
 * 轻量历史详情 Activity：在支持金标联盟（ITGSA SharedView Kit）统一「一镜到底」动画的
 * 机型（小米 / OPPO / vivo / 荣耀等）上，从历史卡片原位由系统接管展开，返回时精准收回原卡片。
 */
class HistoryDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()

        val session = HistoryDetailSessionStore.current
        if (session == null) {
            finish()
            return
        }

        setContent {
            val density = LocalDensity.current
            val cornerRadiusPx = remember(density) { with(density) { 20.dp.toPx() } }

            LinkGrabTheme(
                colorMode = session.colorMode,
                material = session.material,
                monetColor = session.monetColor,
            ) {
                val bgArgb = iosBackground().toArgb()

                // 提前同步返回目标坐标，确保系统全面屏侧滑手势返回也直接飞回原卡片
                LaunchedEffect(bgArgb) {
                    SharedViewBridge.updateReturnTarget(
                        activity = this@HistoryDetailActivity,
                        targetBoundsInWindow = session.boundsProvider(),
                        cornerRadiusPx = cornerRadiusPx,
                        backgroundColor = bgArgb,
                    )
                }

                fun closeWithReturnTarget() {
                    SharedViewBridge.updateReturnTarget(
                        activity = this@HistoryDetailActivity,
                        targetBoundsInWindow = session.boundsProvider(),
                        cornerRadiusPx = cornerRadiusPx,
                        backgroundColor = bgArgb,
                    )
                    finishAfterTransition()
                }

                BackHandler { closeWithReturnTarget() }

                Box(Modifier.fillMaxSize().background(iosBackground())) {
                    HistoryDetailContent(
                        item = session.item,
                        onBack = { closeWithReturnTarget() },
                        onParse = {
                            finish()
                            session.onParseUrl(session.item.url)
                        },
                    )
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent =
            Intent(context, HistoryDetailActivity::class.java)
    }
}
