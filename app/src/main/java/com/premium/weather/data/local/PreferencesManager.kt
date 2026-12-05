package com.premium.weather.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings_v2")

enum class TempUnit { CELSIUS, FAHRENHEIT }
enum class WindUnit { KMH, MS, MPH }
enum class IconPack { MINIMAL_OUTLINE, PREMIUM_FILLED, SOFT_3D, MODERN_COLORFUL }
enum class ThemeMode { LIGHT, DARK, SYSTEM, AMOLED_BLACK }

class PreferencesManager(private val context: Context) {

    private object Keys {
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val AUTO_LOCATION = booleanPreferencesKey("auto_location")

        val WIDGET_BG_COLOR = intPreferencesKey("widget_bg_color")
        val WIDGET_BG_OPACITY = intPreferencesKey("widget_bg_opacity")
        val WIDGET_TEXT_COLOR = intPreferencesKey("widget_text_color")
        val WIDGET_CORNER_RADIUS = intPreferencesKey("widget_corner_radius")
    }

    val tempUnitFlow: Flow<TempUnit> = context.dataStore.data.map { pref ->
        when (pref[Keys.TEMP_UNIT]) {
            "FAHRENHEIT" -> TempUnit.FAHRENHEIT
            else -> TempUnit.CELSIUS
        }
    }

    val windUnitFlow: Flow<WindUnit> = context.dataStore.data.map { pref ->
        when (pref[Keys.WIND_UNIT]) {
            "MS" -> WindUnit.MS
            "MPH" -> WindUnit.MPH
            else -> WindUnit.KMH
        }
    }

    val iconPackFlow: Flow<IconPack> = context.dataStore.data.map { pref ->
        when (pref[Keys.ICON_PACK]) {
            "PREMIUM_FILLED" -> IconPack.PREMIUM_FILLED
            "SOFT_3D" -> IconPack.SOFT_3D
            "MODERN_COLORFUL" -> IconPack.MODERN_COLORFUL
            else -> IconPack.MINIMAL_OUTLINE
        }
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { pref ->
        when (pref[Keys.THEME_MODE]) {
            "LIGHT" -> ThemeMode.LIGHT
            "DARK" -> ThemeMode.DARK
            "AMOLED" -> ThemeMode.AMOLED_BLACK
            else -> ThemeMode.SYSTEM
        }
    }

    val isAutoLocationFlow: Flow<Boolean> = context.dataStore.data.map { pref ->
        pref[Keys.AUTO_LOCATION] ?: false
    }

    val savedLocationFlow: Flow<Pair<String, Pair<Double, Double>>> = context.dataStore.data.map { pref ->
        val name = pref[Keys.SELECTED_CITY] ?: "Surabaya"
        val lat = pref[Keys.LATITUDE] ?: -7.2575
        val lon = pref[Keys.LONGITUDE] ?: 112.7521
        Pair(name, Pair(lat, lon))
    }

    val widgetBgOpacityFlow: Flow<Int> = context.dataStore.data.map { pref ->
        pref[Keys.WIDGET_BG_OPACITY] ?: 80
    }

    suspend fun setTempUnit(unit: TempUnit) {
        context.dataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun setWindUnit(unit: WindUnit) {
        context.dataStore.edit { it[Keys.WIND_UNIT] = unit.name }
    }

    suspend fun setIconPack(pack: IconPack) {
        context.dataStore.edit { it[Keys.ICON_PACK] = pack.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoLocation(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_LOCATION] = enabled }
    }

    suspend fun saveLocation(cityName: String, lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.SELECTED_CITY] = cityName
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
        }
    }

    suspend fun setWidgetBgOpacity(opacity: Int) {
        context.dataStore.edit { it[Keys.WIDGET_BG_OPACITY] = opacity }
    }
}
