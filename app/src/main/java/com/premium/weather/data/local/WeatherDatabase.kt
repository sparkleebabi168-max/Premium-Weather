package com.premium.weather.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "weather_cache")
data class WeatherEntity(
    @PrimaryKey val id: Int = 1,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val tempCurrent: Double,
    val tempFeelsLike: Double,
    val tempMin: Double,
    val tempMax: Double,
    val humidity: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val pressure: Double,
    val uvIndex: Double,
    val cloudCover: Int,
    val precipitation: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val sunrise: String,
    val sunset: String,
    val lastUpdated: Long,
    val hourlyJson: String,
    val dailyJson: String
)

@Entity(tableName = "favorite_cities")
data class FavoriteCityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cityName: String,
    val adminArea: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false
)

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
    fun getWeatherCache(): Flow<WeatherEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherEntity)

    @Query("DELETE FROM weather_cache")
    suspend fun clearCache()

    @Query("SELECT * FROM favorite_cities ORDER BY isDefault DESC, id ASC")
    fun getFavoriteCities(): Flow<List<FavoriteCityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteCity(city: FavoriteCityEntity)

    @Delete
    suspend fun deleteFavoriteCity(city: FavoriteCityEntity)
}

@Database(entities = [WeatherEntity::class, FavoriteCityEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
}
