package com.swarmai.app.assistant

import android.animation.ValueAnimator
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.core.app.NotificationCompat
import com.swarmai.app.R
import com.swarmai.app.SwarmApplication
import com.swarmai.app.assistant.ui.FloatingAssistantScene
import com.swarmai.app.assistant.ui.FloatingAssistantSceneHost
import com.swarmai.app.core.design.theme.SwarmTheme

/**
 * Floating Assistant — bong bóng trợ lý nổi trên toàn màn hình Android.
 *
 * - Hiển thị qua WindowManager với TYPE_APPLICATION_OVERLAY.
 * - Chạy như Foreground Service để duy trì khi ứng dụng đóng.
 * - Dùng chung Core Runtime (AppContainer) với Main App — không có runtime hai.
 */
class FloatingAssistantService : Service(), LifecycleOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var contentWidthPx = 0
    private var positionAnimator: ValueAnimator? = null

    private val host = object : FloatingAssistantSceneHost {
        override fun move(xPx: Int, yPx: Int) {
            overlayParams?.let { params ->
                params.x = xPx
                params.y = yPx
                overlayView?.let { windowManager.updateViewLayout(it, params) }
            }
        }

        override fun currentPosition(): Pair<Int, Int> =
            overlayParams?.let { it.x to it.y } ?: (0 to 0)

        override fun onContentSize(widthPx: Int, heightPx: Int) {
            contentWidthPx = widthPx
        }

        override fun setFocusable(focusable: Boolean) {
            overlayParams?.let { params ->
                params.flags = if (focusable) {
                    params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
                } else {
                    params.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                }
                overlayView?.let { windowManager.updateViewLayout(it, params) }
            }
        }

        override fun snapToNearestEdge() {
            overlayParams?.let { params ->
                val snapped = EdgeSnapper.snapX(
                    x = params.x.toFloat(),
                    screenWidth = resources.displayMetrics.widthPixels,
                    contentWidth = contentWidthPx,
                    margin = (12 * resources.displayMetrics.density).toInt(),
                )
                if (snapped != params.x) animatePositionTo(snapped)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "SERVICE_CREATED")
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        AssistantServiceState.update(AssistantState.STARTING)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "SERVICE_STARTED (api=${Build.VERSION.SDK_INT}, overlay=${Settings.canDrawOverlays(this)})")
        Log.d(TAG, "OVERLAY_PERMISSION_CHECKED")
        if (!Settings.canDrawOverlays(this)) {
            Log.e(TAG, "OVERLAY_ATTACH_FAILED -> permission missing at service start")
            AssistantServiceState.setError("Thiếu quyền hiển thị trên ứng dụng khác.")
            AssistantServiceState.update(AssistantState.ERROR)
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        Log.d(TAG, "FOREGROUND_STARTED")
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        if (overlayView == null) {
            try {
                attachOverlay()
            } catch (e: Exception) {
                Log.e(TAG, "OVERLAY_ATTACH_FAILED -> ${e.message}", e)
                AssistantServiceState.setError("Không tạo được bong bóng: ${e.message}")
                AssistantServiceState.update(AssistantState.ERROR)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        AssistantServiceState.update(AssistantState.RUNNING)
        Log.d(TAG, "ASSISTANT_READY")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d(TAG, "SERVICE_STOPPED -> cleanup")
        positionAnimator?.cancel()
        overlayView?.let {
            Log.d(TAG, "OVERLAY_DETACHED")
            windowManager.removeView(it)
        }
        overlayView = null
        overlayParams = null
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        AssistantServiceState.update(AssistantState.STOPPED)
        super.onDestroy()
    }

    private fun attachOverlay() {
        // Xác minh lại quyền ngay trước khi thêm View — tránh SecurityException.
        if (!Settings.canDrawOverlays(this)) {
            Log.e(TAG, "BUBBLE_ADD_FAILED -> overlay permission revoked before addView")
            throw IllegalStateException("Overlay permission không có ngay trước khi thêm bong bóng")
        }
        Log.d(TAG, "OVERLAY_ATTACH_REQUESTED")
        val density = resources.displayMetrics.density
        val startX = (resources.displayMetrics.widthPixels - 72 * density).toInt()
        val startY = (resources.displayMetrics.heightPixels * 0.28f).toInt()

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingAssistantService)
            setContent {
                SwarmTheme(darkTheme = isSystemInDarkTheme()) {
                    val container = (application as SwarmApplication).container
                    FloatingAssistantScene(host = host, container = container)
                }
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
        }
        windowManager.addView(composeView, params)
        overlayView = composeView
        overlayParams = params
        Log.d(TAG, "OVERLAY_ATTACHED (view added to WindowManager)")
    }

    private fun animatePositionTo(targetX: Int) {
        positionAnimator?.cancel()
        val params = overlayParams ?: return
        positionAnimator = ValueAnimator.ofInt(params.x, targetX).apply {
            duration = 200
            interpolator = DecelerateInterpolator()
            addUpdateListener { a ->
                params.x = a.animatedValue as Int
                overlayView?.let { windowManager.updateViewLayout(it, params) }
            }
            start()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Floating Assistant",
                NotificationManager.IMPORTANCE_LOW,
            )
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SWARM AI")
            .setContentText("Trợ lý nổi đang hoạt động")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    companion object {
        private const val CHANNEL_ID = "floating_assistant"
        private const val NOTIFICATION_ID = 20241205
        private const val TAG = "SwarmAssistant"
    }
}
