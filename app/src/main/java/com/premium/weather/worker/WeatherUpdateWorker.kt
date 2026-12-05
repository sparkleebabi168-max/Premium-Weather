package com.premium.weather.worker

import android.content.Context
import androidx.work.*
import com.premium.weather.WeatherApplication
import com.premium.weather.widget.*
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class WeatherUpdateWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val app = WeatherApplication.instance
        val repository = app.repository
        val prefManager = app.preferencesManager

        return try {
            val (cityName, coords) = prefManager.savedLocationFlow.first()
            val result = repository.fetchWeather(cityName, coords.first, coords.second)
            
            if (result is com.premium.weather.data.repository.Resource.Success) {
                MinimalWidgetProvider.updateAllWidgets(context)
                ModernWidgetProvider.updateAllWidgets(context)
                DetailedWidgetProvider.updateAllWidgets(context)
                ForecastWidgetProvider.updateAllWidgets(context)
                GlassWidgetProvider.updateAllWidgets(context)
                CompactWidgetProvider.updateAllWidgets(context)
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        private const val WORK_NAME = "periodic_weather_update_work_v2"

        fun schedulePeriodicUpdate(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<WeatherUpdateWorker>(1, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
