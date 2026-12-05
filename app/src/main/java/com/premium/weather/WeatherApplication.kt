package com.premium.weather

import android.app.Application
import androidx.room.Room
import com.premium.weather.data.local.AppDatabase
import com.premium.weather.data.local.PreferencesManager
import com.premium.weather.data.repository.WeatherRepository

class WeatherApplication : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "weather_db"
        ).fallbackToDestructiveMigration().build()
    }

    val repository: WeatherRepository by lazy {
        WeatherRepository(database.weatherDao())
    }

    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: WeatherApplication
            private set
    }
}
