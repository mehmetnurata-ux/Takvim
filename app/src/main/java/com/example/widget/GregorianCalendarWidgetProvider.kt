package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import kotlin.math.roundToInt

class GregorianCalendarWidgetProvider : AppWidgetProvider() {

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
            ACTION_REFRESH_GREGORIAN_WIDGET -> {
                updateAllWidgets(context.applicationContext)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_GREGORIAN_WIDGET = "com.example.widget.ACTION_REFRESH_GREGORIAN_WIDGET"

        fun hasActiveWidgets(context: Context): Boolean {
            return try {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, GregorianCalendarWidgetProvider::class.java))
                ids.isNotEmpty()
            } catch (_: Exception) {
                false
            }
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GregorianCalendarWidgetProvider::class.java))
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
            val config = GregorianWidgetPreferencesManager.getConfig(context)
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val density = context.resources.displayMetrics.density
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 290).coerceAtLeast(200)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, config.widgetHeightDp.roundToInt()).coerceAtLeast(100)

            val widthPx = (minWidthDp * density * config.widgetWidthFraction.coerceIn(0.60f, 1.0f)).toInt()
            val heightPx = (minHeightDp * density).toInt()

            val bitmap = GregorianWidgetRenderer.render(
                context = context,
                widthPx = widthPx,
                heightPx = heightPx,
                config = config
            )

            val views = RemoteViews(context.packageName, R.layout.widget_gregorian_layout)
            views.setImageViewBitmap(R.id.gregorian_widget_image, bitmap)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_today_card", true)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 2000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.gregorian_widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
