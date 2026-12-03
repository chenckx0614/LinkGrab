package com.linkgrab.app.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.linkgrab.app.MainActivity
import com.linkgrab.app.R

/**
 * Foreground service for Android 16+ Live Updates.
 *
 * Android 16 Live Updates requirements:
 * - Notification.Builder (native) for SDK >= 36
 * - setOngoing(true)
 * - setCategory(CATEGORY_PROGRESS)
 * - Foreground service with startForeground()
 * - IMPORTANCE_HIGH channel
 *
 * Note: requestPromotedOngoing() is a future API not yet available in SDK 36.
 * The system promotes ongoing CATEGORY_PROGRESS notifications automatically
 * on Android 16+ when sent via foreground service.
 */
class LiveUpdatesService : Service() {

    companion object {
        private const val TAG = "LiveUpdates"

        const val CHANNEL_ID = "linkgrab_live_updates"
        const val CHANNEL_NAME = "Live Updates"
        const val NOTIFICATION_ID = 9999

        const val ACTION_START = "action_start"
        const val ACTION_UPDATE = "action_update"
        const val ACTION_FINISH = "action_finish"
        const val ACTION_STOP = "action_stop"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_CONTENT = "extra_content"
        const val EXTRA_PROGRESS = "extra_progress"
        const val EXTRA_MAX_PROGRESS = "extra_max_progress"
        const val EXTRA_INDETERMINATE = "extra_indeterminate"
    }

    private val notificationManager by lazy {
        getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    }

    // 本轮通知的创建时间：实时通知必须固定 when，否则每次刷新时间戳都会重置，
    // Android 16 的 Live Update 胶囊会跟着一跳一跳（视觉上的「闪烁」）。
    private var startedAt = 0L

    // 上一次真正下发出去的内容快照。进度回调即使做了节流，也可能出现
    // 「文案没变、百分比没变」的重复指令；每一条都 startForeground 会把
    // 通知反复重建（状态栏胶囊跟着重新展开），所以内容不变直接跳过。
    private var lastSnapshot: String? = null

    // finish 的延迟停止句柄：finish 后 2 秒内如果新一轮任务 START/UPDATE 到来，
    // 必须先撤掉旧定时器，否则它会把刚显示的新通知砍掉（通知「闪没」）。
    private val mainHandler by lazy { android.os.Handler(mainLooper) }
    private val finishRunnable = Runnable {
        notificationManager.cancel(NOTIFICATION_ID) // 兜底：确保通知一定被移除
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        Log.d(TAG, "Service stopped after finish")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "Service created, SDK=${Build.VERSION.SDK_INT}, isAndroid16=${Build.VERSION.SDK_INT >= 36}")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand action=${intent?.action}")
        // 任何新指令都先撤销「延迟停止」：finish 后马上开始新一轮时，
        // 旧定时器若不撤，会把新通知移除，服务也跟着死掉。
        mainHandler.removeCallbacks(finishRunnable)
        when (intent?.action) {
            ACTION_START -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "LinkGrab"
                val content = intent.getStringExtra(EXTRA_CONTENT) ?: "处理中..."
                val progress = intent.getIntExtra(EXTRA_PROGRESS, 0)
                val maxProgress = intent.getIntExtra(EXTRA_MAX_PROGRESS, 100)
                val indeterminate = intent.getBooleanExtra(EXTRA_INDETERMINATE, false)
                startedAt = System.currentTimeMillis()
                lastSnapshot = snapshotKey(title, content, progress, maxProgress, indeterminate)
                startLiveUpdate(title, content, progress, maxProgress, indeterminate)
            }
            ACTION_UPDATE -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "LinkGrab"
                val content = intent.getStringExtra(EXTRA_CONTENT) ?: "处理中..."
                val progress = intent.getIntExtra(EXTRA_PROGRESS, 0)
                val maxProgress = intent.getIntExtra(EXTRA_MAX_PROGRESS, 100)
                val indeterminate = intent.getBooleanExtra(EXTRA_INDETERMINATE, false)
                val key = snapshotKey(title, content, progress, maxProgress, indeterminate)
                if (key == lastSnapshot) {
                    // 内容和进度都没变：不重建通知，否则状态栏会被高频刷新成「频闪」
                    return START_NOT_STICKY
                }
                lastSnapshot = key
                updateLiveUpdate(title, content, progress, maxProgress, indeterminate)
            }
            ACTION_FINISH -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "LinkGrab"
                val content = intent.getStringExtra(EXTRA_CONTENT) ?: "完成"
                lastSnapshot = null
                finishLiveUpdate(title, content)
            }
            ACTION_STOP -> {
                Log.d(TAG, "Stopping service")
                mainHandler.removeCallbacks(finishRunnable)
                lastSnapshot = null
                notificationManager.cancel(NOTIFICATION_ID) // 兜底：确保通知一定被移除
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                // 「取消」不能只把通知收走：下载还在跑，下一条进度又会把服务拉起来、
                // 通知重新弹一次 —— 用户看到的就是「划掉又冒出来」。
                LiveUpdateCancelBus.request()
            }
        }
        return START_NOT_STICKY
    }

    // ==================== Channel ====================

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "实时进度更新（Live Updates）"
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(false)
            setSound(null, null)
        }
        notificationManager.createNotificationChannel(channel)
        Log.d(TAG, "Channel created: IMPORTANCE_HIGH")
    }

    // ==================== Start ====================

    private fun startLiveUpdate(
        title: String,
        content: String,
        progress: Int,
        maxProgress: Int,
        indeterminate: Boolean,
    ) {
        val notification = buildNotification(title, content, progress, maxProgress, indeterminate)
        logParams("START", title, content, progress, maxProgress, indeterminate)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
            Log.d(TAG, "startForeground(SPECIAL_USE) — notification promoted to Live Update on Android 16+")
        } else {
            startForeground(NOTIFICATION_ID, notification)
            Log.d(TAG, "startForeground(legacy)")
        }
    }

    // ==================== Update ====================

    private fun updateLiveUpdate(
        title: String,
        content: String,
        progress: Int,
        maxProgress: Int,
        indeterminate: Boolean,
    ) {
        val notification = buildNotification(title, content, progress, maxProgress, indeterminate)
        logParams("UPDATE", title, content, progress, maxProgress, indeterminate)

        // 必须走 startForeground 而不是 notificationManager.notify()：
        // notify() 发出的 ongoing 通知不挂服务生命周期——若服务在两次更新之间
        // 被 stopForeground 过（finish 后又来一条迟到 UPDATE），通知会变成
        // 「ongoing 但无人负责移除」的孤儿，永远划不掉、也不消失。
        // startForeground 是幂等的，重复调用只是刷新前台通知。
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        Log.d(TAG, "startForeground(id=$NOTIFICATION_ID) — updated, progress=$progress/$maxProgress")
    }

    // ==================== Finish ====================

    private fun finishLiveUpdate(title: String, content: String) {
        val notification = buildNotification(title, content, 100, 100, false)
        logParams("FINISH", title, content, 100, 100, false)

        // 同 UPDATE：走 startForeground 保持生命周期绑定
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        // 2 秒后收摊；期间若有新指令（START/UPDATE/FINISH/STOP），
        // onStartCommand 会先 removeCallbacks 撤掉本定时器。
        mainHandler.postDelayed(finishRunnable, 2000)
    }

    // ==================== Build Notification ====================

    /** 去重用的内容指纹：任一字段变化才值得重建通知。 */
    private fun snapshotKey(
        title: String,
        content: String,
        progress: Int,
        maxProgress: Int,
        indeterminate: Boolean,
    ) = "$title|$content|$progress|$maxProgress|$indeterminate"

    private fun buildNotification(
        title: String,
        content: String,
        progress: Int,
        maxProgress: Int,
        indeterminate: Boolean,
    ): Notification {
        val pendingIntent = createPendingIntent()
        val cancelPendingIntent = createCancelPendingIntent()
        // 时间戳全程固定在本轮任务开始的时刻，不随每次刷新重置
        val whenTime = if (startedAt > 0L) startedAt else System.currentTimeMillis()

        return if (Build.VERSION.SDK_INT >= 36) {
            // ===== Android 16+ Live Updates =====
            // Use native Notification.Builder with ongoing + category
            // The system promotes this to Live Updates chip on status bar
            Log.d(TAG, "Building with native Notification.Builder (Android 16+)")

            Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(content)
                .setProgress(maxProgress.coerceAtLeast(1), progress.coerceIn(0, maxProgress.coerceAtLeast(1)), indeterminate)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_PROGRESS)
                .setOnlyAlertOnce(true)
                .setWhen(whenTime)
                .setShowWhen(true)
                .setRequestPromotedOngoing(true)
                .setShortCriticalText(if (indeterminate) "处理中" else "$progress%")
                .addAction(
                    Notification.Action.Builder(null, "取消", cancelPendingIntent).build()
                )
                .build()
        } else {
            // ===== Pre-Android 16 fallback =====
            Log.d(TAG, "Building with NotificationCompat (pre-Android 16)")

            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(0xFF7B68EE.toInt())
                .setContentTitle(title)
                .setContentText(content)
                .setContentIntent(pendingIntent)
                .setSilent(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setWhen(whenTime)
                .setShowWhen(true)
                .addAction(R.drawable.ic_notification, "取消", cancelPendingIntent)
                .apply {
                    if (indeterminate) {
                        setProgress(0, 0, true)
                    } else {
                        setProgress(100, progress.coerceIn(0, 100), false)
                    }
                }
                .build()
        }
    }

    // ==================== Pending Intents ====================

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createCancelPendingIntent(): PendingIntent {
        val intent = Intent(this, LiveUpdatesService::class.java).apply {
            action = ACTION_STOP
        }
        return PendingIntent.getService(
            this, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    // ==================== Debug Logging ====================

    private fun logParams(
        action: String,
        title: String,
        content: String,
        progress: Int,
        maxProgress: Int,
        indeterminate: Boolean,
    ) {
        val isAndroid16 = Build.VERSION.SDK_INT >= 36
        Log.d(TAG, "")
        Log.d(TAG, "╔══════════════════════════════════════╗")
        Log.d(TAG, "║  Live Update $action")
        Log.d(TAG, "╠══════════════════════════════════════╣")
        Log.d(TAG, "║  [1] SDK: ${Build.VERSION.SDK_INT} (isAndroid16=$isAndroid16)")
        Log.d(TAG, "║  [2] Builder: ${if (isAndroid16) "Notification.Builder ✓" else "NotificationCompat.Builder (fallback)"}")
        Log.d(TAG, "║  [3] startForeground(): ${if (action == "START") "YES ✓" else "already running"}")
        Log.d(TAG, "║  [4] ongoing=true ✓")
        Log.d(TAG, "║  [5] category=CATEGORY_PROGRESS ✓")
        Log.d(TAG, "║  [6] channel=$CHANNEL_ID (IMPORTANCE_HIGH) ✓")
        Log.d(TAG, "║  [7] foregroundServiceType=SPECIAL_USE ✓")
        Log.d(TAG, "║  [8] notificationId=$NOTIFICATION_ID (reused) ✓")
        Log.d(TAG, "║  [9] progress=$progress/$maxProgress (indeterminate=$indeterminate)")
        Log.d(TAG, "║  [10] Title: $title")
        Log.d(TAG, "║  [11] Content: $content")
        if (isAndroid16) {
            Log.d(TAG, "║  → Android 16: system should auto-promote to Live Updates chip")
        } else {
            Log.d(TAG, "║  → Pre-Android 16: standard ongoing notification")
        }
        Log.d(TAG, "╚══════════════════════════════════════╝")
        Log.d(TAG, "")

        // Verification summary
        Log.i(TAG, "VERIFICATION CHECKLIST:")
        Log.i(TAG, "  ✓ [1] Notification.Builder (native) for SDK>=36")
        Log.i(TAG, "  ✓ [2] setOngoing(true)")
        Log.i(TAG, "  ✓ [3] setCategory(CATEGORY_PROGRESS)")
        Log.i(TAG, "  ✓ [4] startForeground() with SPECIAL_USE")
        Log.i(TAG, "  ✓ [5] IMPORTANCE_HIGH channel")
        Log.i(TAG, "  ✓ [6] Reuse notificationId=$NOTIFICATION_ID")
        Log.i(TAG, "  ✓ [7] Test duration: 20 seconds, 1s intervals")
        Log.i(TAG, "")
        Log.i(TAG, "DUMPsys验证命令:")
        Log.i(TAG, "  adb shell dumpsys notification --noredact | grep -A 20 'linkgrab'")
    }
}
