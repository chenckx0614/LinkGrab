package com.linkgrab.app.ui.motion

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect as AndroidRect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.PixelCopy
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.itgsa.animation.sharedview.ViewAnimationConfig
import com.itgsa.animation.sharedview.ViewAnimationManager
import com.itgsa.animation.sharedview.ViewAnimationType
import kotlin.math.roundToInt

/**
 * 金标联盟（ITGSA：小米 / OPPO / vivo / 荣耀）统一「一镜到底」动画桥接层。
 *
 * 1. 通过 `PixelCopy.request(window, windowRect, bitmap, ...)` 从窗口 GPU 合成帧实时截取
 *    被点元素（缩略图 / 历史卡片 / 圆形玻璃设置钮）的真实像素；
 * 2. 若当前机型 ROM 已实现金标联盟系统协议（`isViewAnimationSupported() > 0`），直接把真实
 *    `Bitmap` 与屏幕坐标交给 `ViewAnimationManager.makeViewAnimationOptions` 启动系统级一镜到底；
 * 3. 若当前机型未启用金标联盟系统协议，则把刚刚截好的真实 `ImageBitmap` 交给 `onFallback(snapshot)`，
 *    让应用内 Compose 一镜到底也拥有 1:1 真实源元素快照，展开与收回都毫无割裂感。
 */
object SharedViewBridge {

    private const val TAG = "SharedViewBridge"
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var lastLaunchAttemptMs = 0L

    private val protocolVersion: Int by lazy {
        runCatching { ViewAnimationManager.isViewAnimationSupported() }
            .onSuccess { Log.i(TAG, "ITGSA SharedView protocolVersion=$it") }
            .onFailure { Log.w(TAG, "ITGSA SharedView probe failed: ${it.message}") }
            .getOrDefault(0)
    }

    fun isSupported(): Boolean = protocolVersion > 0

    /**
     * 尝试走金标联盟系统级一镜到底启动 [intent]；若当前 ROM 不支持或启动失败，
     * 回调 [onFallback] 并透传截取到的源元素真实快照 [ImageBitmap] 供 Compose 一镜到底无缝接管。
     */
    fun launch(
        activity: Activity?,
        intent: Intent,
        sourceBoundsInWindow: Rect,
        cornerRadiusPx: Float,
        backgroundColor: Int = Color.TRANSPARENT,
        backAnimType: Int = ViewAnimationType.VIEW_ANIM_DEFAULT,
        captureFallbackSnapshot: Boolean = true,
        onFallback: (snapshot: ImageBitmap?) -> Unit,
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onFallback(null)
            return
        }
        val window = activity.window
        val decor = window?.decorView
        if (window == null || decor == null || decor.width <= 0 || decor.height <= 0) {
            onFallback(null)
            return
        }

        val windowRect = clampToWindow(sourceBoundsInWindow, decor.width, decor.height)
        if (windowRect == null) {
            onFallback(null)
            return
        }

        val supported = isSupported()
        // 不支持金标联盟且调用方不需要快照时（如图片预览自己加载原图），零延迟直接回退
        if (!supported && !captureFallbackSnapshot) {
            onFallback(null)
            return
        }

        // 防止 2ms PixelCopy 期间双击重复触发
        val now = System.currentTimeMillis()
        if (now - lastLaunchAttemptMs < 200L) return
        lastLaunchAttemptMs = now

        val screenRect = toScreenRect(decor, windowRect)
        val bitmap = runCatching {
            Bitmap.createBitmap(windowRect.width(), windowRect.height(), Bitmap.Config.ARGB_8888)
        }.getOrNull()
        if (bitmap == null) {
            onFallback(null)
            return
        }

        try {
            PixelCopy.request(
                window,
                windowRect,
                bitmap,
                { copyResult ->
                    if (copyResult != PixelCopy.SUCCESS || activity.isFinishing || activity.isDestroyed) {
                        Log.w(TAG, "PixelCopy failed: result=$copyResult, falling back")
                        bitmap.recycle()
                        onFallback(null)
                        return@request
                    }

                    if (!supported) {
                        onFallback(bitmap.asImageBitmap())
                        return@request
                    }

                    val extras = buildConfigBundle(screenRect, cornerRadiusPx, backgroundColor, backAnimType)
                    val options = runCatching {
                        ViewAnimationManager.makeViewAnimationOptions(
                            bitmap,
                            screenRect,
                            cornerRadiusPx.coerceAtLeast(0f),
                            extras,
                            null,
                        )
                    }.onFailure {
                        Log.w(TAG, "makeViewAnimationOptions failed: ${it.message}")
                    }.getOrNull()

                    if (options == null) {
                        onFallback(if (captureFallbackSnapshot) bitmap.asImageBitmap() else { bitmap.recycle(); null })
                        return@request
                    }

                    val started = runCatching {
                        activity.startActivity(intent, options.toBundle())
                        true
                    }.onFailure {
                        Log.w(TAG, "startActivity with SharedView options failed: ${it.message}")
                    }.getOrDefault(false)

                    if (!started) {
                        onFallback(if (captureFallbackSnapshot) bitmap.asImageBitmap() else { bitmap.recycle(); null })
                    }
                },
                mainHandler,
            )
        } catch (t: Throwable) {
            Log.w(TAG, "PixelCopy.request threw: ${t.message}")
            bitmap.recycle()
            onFallback(null)
        }
    }

    /**
     * 动态更新返回时的目标区域（例如图片预览翻到另一张图后，关闭或手势侧滑返回时精准收回当前图原位）。
     */
    fun updateReturnTarget(
        activity: Activity?,
        targetBoundsInWindow: Rect?,
        cornerRadiusPx: Float,
        backgroundColor: Int = Color.TRANSPARENT,
    ) {
        if (!isSupported() || activity == null) return
        val decor = activity.window?.decorView
        val bundle = if (
            decor != null &&
            targetBoundsInWindow != null &&
            targetBoundsInWindow.width > 0f &&
            targetBoundsInWindow.height > 0f
        ) {
            val winRect = clampToWindow(targetBoundsInWindow, decor.width, decor.height)
            if (winRect != null) {
                val screenRect = toScreenRect(decor, winRect)
                buildConfigBundle(
                    screenRect,
                    cornerRadiusPx.coerceAtLeast(0f),
                    backgroundColor,
                    ViewAnimationType.VIEW_ANIM_DEFAULT,
                )
            } else {
                fadeOutBundle(backgroundColor)
            }
        } else {
            fadeOutBundle(backgroundColor)
        }
        runCatching {
            ViewAnimationManager.overrideViewAnimationTransition(activity, bundle)
        }.onFailure {
            Log.w(TAG, "overrideViewAnimationTransition failed: ${it.message}")
        }
    }

    private fun fadeOutBundle(backgroundColor: Int): Bundle =
        ViewAnimationConfig()
            .setColor(backgroundColor)
            .setBackAnimType(ViewAnimationType.VIEW_ANIM_FADE_OUT)
            .toBundle()

    private fun buildConfigBundle(
        rect: AndroidRect,
        cornerRadiusPx: Float,
        backgroundColor: Int,
        backAnimType: Int,
    ): Bundle = ViewAnimationConfig()
        .setColor(backgroundColor)
        .setRadius(cornerRadiusPx.coerceAtLeast(0f))
        .setBounds(rect)
        .setBackAnimType(backAnimType)
        .toBundle()

    private fun clampToWindow(bounds: Rect, winW: Int, winH: Int): AndroidRect? {
        if (winW <= 0 || winH <= 0) return null
        val left = bounds.left.roundToInt().coerceIn(0, winW)
        val top = bounds.top.roundToInt().coerceIn(0, winH)
        val right = bounds.right.roundToInt().coerceIn(0, winW)
        val bottom = bounds.bottom.roundToInt().coerceIn(0, winH)
        if (right - left <= 1 || bottom - top <= 1) return null
        return AndroidRect(left, top, right, bottom)
    }

    private fun toScreenRect(decor: android.view.View, windowRect: AndroidRect): AndroidRect {
        val loc = IntArray(2)
        decor.getLocationOnScreen(loc)
        return AndroidRect(
            windowRect.left + loc[0],
            windowRect.top + loc[1],
            windowRect.right + loc[0],
            windowRect.bottom + loc[1],
        )
    }
}
