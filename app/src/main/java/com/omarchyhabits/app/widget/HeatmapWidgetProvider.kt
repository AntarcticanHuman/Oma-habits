package com.omarchyhabits.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.omarchyhabits.app.R

/**
 * Home screen widget: 22×7 GitHub-style heatmap of habit completions.
 *
 * Updated once daily via updatePeriodMillis, and on-demand when the app
 * marks a habit complete.
 */
class HeatmapWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Widget first added to home screen
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Widget removed from home screen
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        // Launch the heatmap service to populate the GridView
        val intent = Intent(context, HeatmapWidgetService::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        views.setRemoteAdapter(R.id.widget_heatmap, intent)

        // Tap opens the app
        val appIntent = Intent(context, com.omarchyhabits.app.ui.MainActivity::class.java)
        val pendingIntent = android.app.PendingIntent.getActivity(
            context, 0, appIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                android.app.PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
