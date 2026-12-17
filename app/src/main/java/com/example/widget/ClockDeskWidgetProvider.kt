package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.ui.components.DeskClockStyle
import kotlin.math.roundToInt

class ClockDeskWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetLiveUpdater.ensureRegistered(context.applicationContext)
        updateAllWidgets(context.applicationContext)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetLiveUpdater.stopIfNoWidgets(context.applicationContext)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetLiveUpdater.ensureRegistered(context.applicationContext)
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            ACTION_REFRESH_CLOCK_WIDGET -> {
                updateAllWidgets(context.applicationContext)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_CLOCK_WIDGET = "com.example.widget.ACTION_REFRESH_CLOCK_WIDGET"

        fun hasActiveWidgets(context: Context): Boolean {
            return try {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, ClockDeskWidgetProvider::class.java))
                ids.isNotEmpty()
            } catch (_: Exception) {
                false
            }
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ClockDeskWidgetProvider::class.java))
            if (ids.isEmpty()) {
                WidgetLiveUpdater.stopIfNoWidgets(context.applicationContext)
                return
            }
            WidgetLiveUpdater.ensureRegistered(context.applicationContext)
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val config = ClockWidgetPreferencesManager.getConfig(context)
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val density = context.resources.displayMetrics.density
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 280).coerceAtLeast(180)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, config.widgetHeightDp.roundToInt()).coerceAtLeast(100)

            val widthPx = (minWidthDp * density * config.widgetWidthFraction.coerceIn(0.60f, 1.0f)).toInt()
            val heightPx = (minHeightDp * density).toInt()

            val renderResult = ClockWidgetRenderer.render(
                context = context,
                widthPx = widthPx,
                heightPx = heightPx,
                config = config
            )

            val views = RemoteViews(context.packageName, R.layout.widget_clock_layout)
            views.setImageViewBitmap(R.id.widget_bg_image, renderResult.bitmap)

            if (renderResult.clockStyle == DeskClockStyle.LED_7_SEGMENT) {
                views.setViewVisibility(R.id.widget_clock_container, View.GONE)
                views.setViewVisibility(R.id.widget_text_clock_light, View.GONE)
                views.setViewVisibility(R.id.widget_text_clock_bold, View.GONE)
            } else {
                val timePattern = if (config.showSeconds) "HH:mm:ss" else "HH:mm"
                views.setViewVisibility(R.id.widget_clock_container, View.VISIBLE)
                views.setViewPadding(R.id.widget_clock_container, 0, renderResult.clockTopPx, 0, 0)

                val activeId = if (renderResult.clockStyle == DeskClockStyle.KALIN_DIJITAL) {
                    views.setViewVisibility(R.id.widget_text_clock_light, View.GONE)
                    views.setViewVisibility(R.id.widget_text_clock_bold, View.VISIBLE)
                    R.id.widget_text_clock_bold
                } else {
                    views.setViewVisibility(R.id.widget_text_clock_bold, View.GONE)
                    views.setViewVisibility(R.id.widget_text_clock_light, View.VISIBLE)
                    R.id.widget_text_clock_light
                }
                views.setCharSequence(activeId, "setFormat12Hour", timePattern)
                views.setCharSequence(activeId, "setFormat24Hour", timePattern)
                views.setTextColor(activeId, renderResult.textColorInt)
                views.setTextViewTextSize(activeId, TypedValue.COMPLEX_UNIT_SP, renderResult.clockTextSizeSp)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_today_card", true)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 1000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
