package com.linkgrab.app.notification

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * 通知上的「取消」到下载任务的单向通道。
 *
 * 只把通知收走是不够的：下载协程还在跑，下一条进度又会把前台服务拉起来、
 * 通知重新弹一次，用户看到的就是「划掉又冒出来」。Service 收到 ACTION_STOP
 * 后往这里发一次信号，MainViewModel 收到后中止本批仍在跑的任务。
 */
object LiveUpdateCancelBus {
    private val _requests = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val requests: SharedFlow<Unit> = _requests.asSharedFlow()

    fun request() {
        _requests.tryEmit(Unit)
    }
}

/**
 * Helper for Live Updates notifications.
 * Uses foreground service for Android 16+ status bar island support.
 */
class LiveUpdatesHelper(private val context: Context) {

    /**
     * Start a progress notification (foreground service).
     */
    fun startProgress(
        title: String = "LinkGrab",
        content: String = "处理中...",
        progress: Int = 0,
        maxProgress: Int = 100,
        indeterminate: Boolean = false,
    ) {
        val intent = Intent(context, LiveUpdatesService::class.java).apply {
            action = LiveUpdatesService.ACTION_START
            putExtra(LiveUpdatesService.EXTRA_TITLE, title)
            putExtra(LiveUpdatesService.EXTRA_CONTENT, content)
            putExtra(LiveUpdatesService.EXTRA_PROGRESS, progress)
            putExtra(LiveUpdatesService.EXTRA_MAX_PROGRESS, maxProgress)
            putExtra(LiveUpdatesService.EXTRA_INDETERMINATE, indeterminate)
        }
        runCatching { context.startForegroundService(intent) }
    }

    /**
     * Update progress.
     */
    fun updateProgress(
        title: String = "LinkGrab",
        content: String = "处理中...",
        progress: Int = 0,
        maxProgress: Int = 100,
        indeterminate: Boolean = false,
    ) {
        val intent = Intent(context, LiveUpdatesService::class.java).apply {
            action = LiveUpdatesService.ACTION_UPDATE
            putExtra(LiveUpdatesService.EXTRA_TITLE, title)
            putExtra(LiveUpdatesService.EXTRA_CONTENT, content)
            putExtra(LiveUpdatesService.EXTRA_PROGRESS, progress)
            putExtra(LiveUpdatesService.EXTRA_MAX_PROGRESS, maxProgress)
            putExtra(LiveUpdatesService.EXTRA_INDETERMINATE, indeterminate)
        }
        runCatching { context.startForegroundService(intent) }
    }

    /**
     * Show finish notification and auto-remove.
     */
    fun finish(
        title: String = "LinkGrab",
        content: String = "完成",
    ) {
        val intent = Intent(context, LiveUpdatesService::class.java).apply {
            action = LiveUpdatesService.ACTION_FINISH
            putExtra(LiveUpdatesService.EXTRA_TITLE, title)
            putExtra(LiveUpdatesService.EXTRA_CONTENT, content)
        }
        runCatching { context.startForegroundService(intent) }
    }

    /**
     * Stop the foreground service immediately.
     */
    fun stop() {
        val intent = Intent(context, LiveUpdatesService::class.java).apply {
            action = LiveUpdatesService.ACTION_STOP
        }
        // 应用在后台时后台启动服务会被系统拒绝，这里不能让它把进程带崩
        runCatching { context.startService(intent) }
    }
}
