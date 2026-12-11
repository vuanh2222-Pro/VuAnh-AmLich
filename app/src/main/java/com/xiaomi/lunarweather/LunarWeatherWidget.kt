package com.xiaomi.lunarweather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class LunarWeatherWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidgetUI(context, appWidgetManager, id)
        }
        scheduleBackgroundSync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED -> {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, LunarWeatherWidget::class.java))
                onUpdate(context, mgr, ids)
            }
        }
    }

    companion object {
        fun scheduleBackgroundSync(context: Context) {
            val wm = WorkManager.getInstance(context)
            wm.enqueue(OneTimeWorkRequestBuilder<WidgetUpdateWorker>().build())

            val periodic = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(30, TimeUnit.MINUTES).build()
            wm.enqueueUniquePeriodicWork(
                "hyperos_lunar_weather_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                periodic
            )
        }

        fun updateWidgetUI(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val glassOpacity = prefs.getInt("glass_opacity", 35)
            val alphaByte = ((glassOpacity / 100f) * 255).toInt().coerceIn(0, 255)

            val cal = Calendar.getInstance()
            val day = cal.get(Calendar.DAY_OF_MONTH)
            val month = cal.get(Calendar.MONTH) + 1
            val year = cal.get(Calendar.YEAR)

            val dayOfWeekStr = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "Chủ Nhật"
                Calendar.MONDAY -> "Thứ Hai"
                Calendar.TUESDAY -> "Thứ Ba"
                Calendar.WEDNESDAY -> "Thứ Tư"
                Calendar.THURSDAY -> "Thứ Năm"
                Calendar.FRIDAY -> "Thứ Sáu"
                else -> "Thứ Bảy"
            }

            val lunar = VietnameseLunarConverter.convertSolar2Lunar(day, month, year)
            val lunarMonthLabel = if (lunar.isLeap) "${lunar.month} Nhuận" else "${lunar.month}"
            val specialPrefix = when (lunar.day) {
                1 -> "Mùng 1/"
                15 -> "Rằm "
                else -> ""
            }

            val views = RemoteViews(context.packageName, R.layout.widget_lunar_weather).apply {
                setInt(R.id.widget_glass_bg, "setImageAlpha", alphaByte)

                setTextViewText(
                    R.id.tv_solar_date,
                    String.format(Locale.getDefault(), "%s, %02d/%02d/%d", dayOfWeekStr, day, month, year)
                )
                setTextViewText(
                    R.id.tv_lunar_date,
                    String.format(
                        Locale.getDefault(),
                        "Âm lịch: %s%02d/%s • %s",
                        specialPrefix, lunar.day, lunarMonthLabel, lunar.yearCanChi
                    )
                )
                setTextViewText(
                    R.id.tv_can_chi_day,
                    "Ngày ${lunar.dayCanChi} • Tháng ${lunar.monthCanChi}"
                )

                val temp = prefs.getInt("w_temp", 24)
                val minT = prefs.getInt("w_min", 20)
                val maxT = prefs.getInt("w_max", 28)
                val hum = prefs.getInt("w_hum", 70)
                val desc = prefs.getString("w_desc", "Ít mây") ?: "Ít mây"
                val emoji = prefs.getString("w_emoji", "⛅") ?: "⛅"
                val city = prefs.getString("w_city", "Hà Nội") ?: "Hà Nội"

                setTextViewText(R.id.tv_weather_icon, emoji)
                setTextViewText(R.id.tv_temperature, "${temp}°")
                setTextViewText(R.id.tv_weather_desc, desc)
                setTextViewText(R.id.tv_temp_range, "${minT}° / ${maxT}° • Ẩm ${hum}%")
                setTextViewText(R.id.tv_location, "📍 $city")

                val configIntent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context, 0, configIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
