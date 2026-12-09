package com.glassheart.fragilefocus.monitoring

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.app.AppOpsManager
import android.os.SystemClock
import android.os.PowerManager
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UsageStats轮询器
 * 定期检测当前前台应用
 */
@Singleton
class UsageStatsPoller @Inject constructor(
    private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    
    private val _currentApp = MutableStateFlow<String?>(null)
    val currentApp: StateFlow<String?> = _currentApp.asStateFlow()
    
    private var isPolling = false
    private var lastPollElapsed = 0L
    
    /**
     * 开始轮询
     */
    fun startPolling() {
        if (isPolling) return
        isPolling = true
        
        scope.launch {
            while (isActive && isPolling) {
                val interactive = context.getSystemService(PowerManager::class.java).isInteractive
                _currentApp.value = try {
                    if (interactive && hasPermission()) getForegroundApp() else null
                } catch (_: SecurityException) { null }
                delay(POLL_INTERVAL_MS)
            }
        }
    }
    
    /**
     * 停止轮询
     */
    fun stopPolling() {
        isPolling = false
    }
    
    /**
     * 获取当前前台App包名
     */
    private fun getForegroundApp(): String? {
        val time = System.currentTimeMillis()
        val usageEvents = usageStatsManager.queryEvents(time - TIME_WINDOW_MS, time) ?: return null
        
        // A suspended process may have missed the exit event outside the query window.
        val elapsed = SystemClock.elapsedRealtime()
        var foregroundApp: String? = if (elapsed - lastPollElapsed <= TIME_WINDOW_MS) _currentApp.value else null
        lastPollElapsed = elapsed
        
        while (usageEvents.hasNextEvent()) {
            val event = UsageEvents.Event()
            usageEvents.getNextEvent(event)
            
            // 查找最新的MOVE_TO_FOREGROUND事件
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                foregroundApp = ForegroundObservation.transition(foregroundApp, event.packageName, true)
            } else if (event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND) {
                foregroundApp = ForegroundObservation.transition(foregroundApp, event.packageName, false)
            }
        }
        
        return foregroundApp
    }
    
    /**
     * 检查是否有UsageStats权限
     */
    fun hasPermission(): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java)
        @Suppress("DEPRECATION")
        return ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
    }
    
    companion object {
        private const val POLL_INTERVAL_MS = 3000L  // 3秒轮询一次
        private const val TIME_WINDOW_MS = 10000L   // 查询过去10秒的事件
    }
}
