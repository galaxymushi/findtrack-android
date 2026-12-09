package com.findtrack.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.findtrack.app.MainActivity
import com.findtrack.app.R

/**
 * Home screen widget: shows how many devices are nearby and opens FindTrack on
 * a tap. The count is written by the app while it scans; without the app open
 * the widget keeps the last count it saw.
 */
class NearbyWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val PREFS = "nearby_widget"
        private const val KEY_COUNT = "nearby_count"

        /** Called by the app whenever the nearby count changes. */
        fun update(context: Context, nearbyCount: Int) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_COUNT, nearbyCount)
                .apply()
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, NearbyWidgetProvider::class.java)
            )
            ids.forEach { id -> manager.updateAppWidget(id, views(context, nearbyCount)) }
        }

        fun savedCount(context: Context): Int =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_COUNT, 0)

        private fun views(context: Context, nearbyCount: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_nearby)
            views.setTextViewText(
                R.id.widget_count,
                context.getString(R.string.widget_nearby_count, nearbyCount)
            )
            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val count = savedCount(context)
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, views(context, count))
        }
    }
}
