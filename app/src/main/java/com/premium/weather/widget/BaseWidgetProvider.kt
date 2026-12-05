package com.premium.weather.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.premium.weather.R
import com.premium.weather.WeatherApplication
import com.premium.weather.ui.MainActivity
import com.premium.weather.ui.icons.WeatherIconProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

abstract class BaseWidgetProvider(private val layoutResId: Int) : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, layoutResId)
        }
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, layoutId: Int) {
            val views = RemoteViews(context.packageName, layoutId)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            if (layoutId == R.layout.widget_minimal || layoutId == R.layout.widget_compact) {
                views.setOnClickPendingIntent(R.id.widget_root_compact, pendingIntent)
            } else {
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }

            CoroutineScope(Dispatchers.IO).launch {
                val app = WeatherApplication.instance
                val iconPack = app.preferencesManager.iconPackFlow.first()
                val cached = app.database.weatherDao().getWeatherCache().firstOrNull()

                if (cached != null) {
                    views.setTextViewText(R.id.tv_widget_temp, "${cached.tempCurrent.toInt()}°")
                    views.setTextViewText(R.id.tv_widget_city, cached.cityName)

                    if (layoutId != R.layout.widget_minimal && layoutId != R.layout.widget_compact) {
                        views.setTextViewText(
                            R.id.tv_widget_condition,
                            WeatherIconProvider.getWeatherDescription(cached.weatherCode)
                        )
                        views.setTextViewText(
                            R.id.tv_widget_minmax,
                            "H: ${cached.tempMax.toInt()}° L: ${cached.tempMin.toInt()}°"
                        )
                    }

                    val iconRes = WeatherIconProvider.getWeatherIcon(cached.weatherCode, cached.isDay, iconPack)
                    views.setImageViewResource(R.id.iv_widget_icon, iconRes)
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}

class MinimalWidgetProvider : BaseWidgetProvider(R.layout.widget_minimal) {
    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, MinimalWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id, R.layout.widget_minimal)
        }
    }
}

class ModernWidgetProvider : BaseWidgetProvider(R.layout.widget_modern) {
    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ModernWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id, R.layout.widget_modern)
        }
    }
}

class DetailedWidgetProvider : BaseWidgetProvider(R.layout.widget_detailed) {
    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DetailedWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id, R.layout.widget_detailed)
        }
    }
}

class ForecastWidgetProvider : BaseWidgetProvider(R.layout.widget_forecast) {
    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ForecastWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id, R.layout.widget_forecast)
        }
    }
}

class GlassWidgetProvider : BaseWidgetProvider(R.layout.widget_glass) {
    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GlassWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id, R.layout.widget_glass)
        }
    }
}

class CompactWidgetProvider : BaseWidgetProvider(R.layout.widget_compact) {
    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CompactWidgetProvider::class.java))
            for (id in ids) updateWidget(context, manager, id, R.layout.widget_compact)
        }
    }
}
