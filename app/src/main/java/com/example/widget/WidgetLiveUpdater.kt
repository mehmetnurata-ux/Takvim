package com.example.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import com.example.ui.components.DeskClockStyle

object WidgetLiveUpdater {

    private var isReceiverRegistered = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var appContextRef: Context? = null

    private val tickRunnable = object : Runnable {
        override fun run() {
            val ctx = appContextRef ?: return
            if (!ClockDeskWidgetProvider.hasActiveWidgets(ctx)) {
                stopSecondTicker()
                return
            }
            val config = ClockWidgetPreferencesManager.getConfig(ctx)
            val is7Seg = DeskClockStyle.fromId(config.clockStyleId) == DeskClockStyle.LED_7_SEGMENT
            if (!is7Seg || !config.showSeconds || !isScreenInteractive(ctx)) {
                stopSecondTicker()
                return
            }
            ClockDeskWidgetProvider.updateAllWidgets(ctx)
            val delayMs = 1000L - (System.currentTimeMillis() % 1000L)
            mainHandler.postDelayed(this, delayMs.coerceIn(150L, 1000L))
        }
    }

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val appCtx = context.applicationContext
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> stopSecondTicker()
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT,
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_DATE_CHANGED -> {
                    if (ClockDeskWidgetProvider.hasActiveWidgets(appCtx)) {
                        ClockDeskWidgetProvider.updateAllWidgets(appCtx)
                        maybeStartSecondTicker(appCtx)
                    }
                    if (GregorianCalendarWidgetProvider.hasActiveWidgets(appCtx)) {
                        GregorianCalendarWidgetProvider.updateAllWidgets(appCtx)
                    }
                }
            }
        }
    }

    fun ensureRegistered(context: Context) {
        val appCtx = context.applicationContext
        appContextRef = appCtx
        val anyWidgets = ClockDeskWidgetProvider.hasActiveWidgets(appCtx) ||
            GregorianCalendarWidgetProvider.hasActiveWidgets(appCtx)
        if (!anyWidgets) {
            stopIfNoWidgets(appCtx)
            return
        }
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    appCtx.registerReceiver(systemReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
                } else {
                    appCtx.registerReceiver(systemReceiver, filter)
                }
                isReceiverRegistered = true
            } catch (_: Exception) {
            }
        }
        maybeStartSecondTicker(appCtx)
    }

    fun stopIfNoWidgets(context: Context) {
        val appCtx = context.applicationContext
        val anyWidgets = ClockDeskWidgetProvider.hasActiveWidgets(appCtx) ||
            GregorianCalendarWidgetProvider.hasActiveWidgets(appCtx)
        if (!anyWidgets) {
            stopSecondTicker()
            if (isReceiverRegistered) {
                try {
                    appCtx.unregisterReceiver(systemReceiver)
                } catch (_: Exception) {
                }
                isReceiverRegistered = false
            }
        }
    }

    private fun maybeStartSecondTicker(context: Context) {
        val config = ClockWidgetPreferencesManager.getConfig(context)
        val is7Seg = DeskClockStyle.fromId(config.clockStyleId) == DeskClockStyle.LED_7_SEGMENT
        if (ClockDeskWidgetProvider.hasActiveWidgets(context) &&
            is7Seg &&
            config.showSeconds &&
            isScreenInteractive(context)
        ) {
            mainHandler.removeCallbacks(tickRunnable)
            val delayMs = 1000L - (System.currentTimeMillis() % 1000L)
            mainHandler.postDelayed(tickRunnable, delayMs.coerceIn(150L, 1000L))
        } else {
            stopSecondTicker()
        }
    }

    private fun stopSecondTicker() {
        mainHandler.removeCallbacks(tickRunnable)
    }

    private fun isScreenInteractive(context: Context): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isInteractive ?: true
        } catch (_: Exception) {
            true
        }
    }
}
