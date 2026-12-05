package com.premium.weather.data.repository

import com.premium.weather.data.api.*
import com.premium.weather.data.local.WeatherDao
import com.premium.weather.data.local.WeatherEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

sealed class Resource<T>(val data: T? = null, val message: String? = null) {
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    class Loading<T>(data: T? = null) : Resource<T>(data)
}

class WeatherRepository(private val weatherDao: WeatherDao) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val openMeteoApi: OpenMeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    private val geocodingApi: GeocodingApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeocodingApi::class.java)
    }

    fun getCachedWeather(): Flow<WeatherEntity?> = weatherDao.getWeatherCache()

    suspend fun fetchWeather(cityName: String, lat: Double, lon: Double): Resource<OpenMeteoResponse> {
        return try {
            val response = openMeteoApi.getWeatherForecast(lat, lon)
            response.current?.let { current ->
                val hourlyJson = moshi.adapter(HourlyData::class.java).toJson(response.hourly)
                val dailyJson = moshi.adapter(DailyData::class.java).toJson(response.daily)

                val entity = WeatherEntity(
                    cityName = cityName,
                    latitude = lat,
                    longitude = lon,
                    tempCurrent = current.temperature,
                    tempFeelsLike = current.apparentTemperature,
                    tempMin = response.daily?.tempMin?.firstOrNull() ?: current.temperature,
                    tempMax = response.daily?.tempMax?.firstOrNull() ?: current.temperature,
                    humidity = current.humidity,
                    windSpeed = current.windSpeed,
                    windDirection = current.windDirection,
                    pressure = current.pressure,
                    uvIndex = response.daily?.uvIndexMax?.firstOrNull() ?: 0.0,
                    cloudCover = current.cloudCover,
                    precipitation = current.precipitation,
                    weatherCode = current.weatherCode,
                    isDay = current.isDay == 1,
                    sunrise = response.daily?.sunrise?.firstOrNull() ?: "",
                    sunset = response.daily?.sunset?.firstOrNull() ?: "",
                    lastUpdated = System.currentTimeMillis(),
                    hourlyJson = hourlyJson ?: "",
                    dailyJson = dailyJson ?: ""
                )
                weatherDao.insertWeather(entity)
            }
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Koneksi terputus. Menampilkan data cache.")
        }
    }

    suspend fun searchCity(query: String) = try {
        Resource.Success(geocodingApi.searchCity(query))
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Gagal mencari lokasi.")
    }
}
