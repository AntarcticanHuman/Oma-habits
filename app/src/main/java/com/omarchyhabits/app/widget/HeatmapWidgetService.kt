package com.omarchyhabits.app.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViewsService

/**
 * Provides RemoteViews for the widget heatmap GridView.
 * Each cell represents one day, colored by completion intensity.
 */
class HeatmapWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return HeatmapRemoteViewsFactory(applicationContext)
    }
}
