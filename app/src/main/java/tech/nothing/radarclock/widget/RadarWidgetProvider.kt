package tech.nothing.radarclock.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import tech.nothing.radarclock.MainActivity
import tech.nothing.radarclock.R
import java.util.Calendar

class RadarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
        scheduleNextMinute(context)
    }

    override fun onEnabled(context: Context) {
        scheduleNextMinute(context)
    }

    override fun onDisabled(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(tickPendingIntent(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TICK) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(
                ComponentName(context, RadarWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
            if (ids.isNotEmpty()) scheduleNextMinute(context)
        }
    }

    private fun updateWidget(context: Context, mgr: AppWidgetManager, id: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_radar)

        for ((i, frameId) in FRAME_IDS.withIndex()) {
            val fraction = i / FRAME_IDS.size.toFloat()
            val bitmap = RadarWidgetRenderer.renderBlips(
                BITMAP_SIZE,
                sweepFraction = fraction,
            )
            views.setImageViewBitmap(frameId, bitmap)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.radar_root, pi)

        mgr.updateAppWidget(id, views)
    }

    private fun scheduleNextMinute(context: Context) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(AlarmManager.RTC, cal.timeInMillis, tickPendingIntent(context))
    }

    private fun tickPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, RadarWidgetProvider::class.java).apply {
            action = ACTION_TICK
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        private const val ACTION_TICK = "tech.nothing.radarclock.action.WIDGET_TICK"
        private const val BITMAP_SIZE = 256

        private val FRAME_IDS = intArrayOf(
            R.id.frame_00, R.id.frame_01, R.id.frame_02, R.id.frame_03,
            R.id.frame_04, R.id.frame_05, R.id.frame_06, R.id.frame_07,
            R.id.frame_08, R.id.frame_09, R.id.frame_10, R.id.frame_11,
        )
    }
}
