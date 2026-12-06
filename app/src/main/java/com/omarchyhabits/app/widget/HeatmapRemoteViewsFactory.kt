package com.omarchyhabits.app.widget

import android.content.Context
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.omarchyhabits.app.R

/**
 * RemoteViewsFactory for the 22×7 heatmap grid.
 *
 * Each of the 154 items (22 columns × 7 rows) represents one day,
 * going back ~22 weeks from today. Cell color indicates completion
 * intensity (dark = none, bright green = full).
 *
 * Note: Widget runs in a separate process from the app. Real completion
 * data requires shared storage (SharedPreferences/ContentProvider).
 * Currently shows the heatmap structure with placeholder colors.
 */
class HeatmapRemoteViewsFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    override fun onCreate() {}

    override fun onDataSetChanged() {}

    override fun onDestroy() {}

    override fun getCount(): Int = 22 * 7 // 22 weeks × 7 days

    override fun getViewAt(position: Int): RemoteViews {
        val week = position / 7
        val dayOfWeek = position % 7

        // Placeholder: vary color by position to show the heatmap structure
        val intensity = ((week * 7 + dayOfWeek) % 4).toInt()
        val color = colorForCompletion(intensity)

        val views = RemoteViews(context.packageName, R.layout.widget_heatmap_cell)
        views.setInt(R.id.cell_view, "setBackgroundColor", color)
        views.setContentDescription(R.id.cell_view, "Week $week, Day $dayOfWeek")
        return views
    }

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = true

    override fun getLoadingView(): RemoteViews? = null

    private fun colorForCompletion(intensity: Int): Int {
        return when (intensity) {
            0 -> 0xFF2A2B36.toInt()
            1 -> 0xFF5E815A.toInt()
            2 -> 0xFF8FB37A.toInt()
            else -> 0xFF9ECE6A.toInt()
        }
    }
}
