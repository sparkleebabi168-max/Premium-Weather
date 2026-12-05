package com.premium.weather.ui.icons

import com.premium.weather.R
import com.premium.weather.data.local.IconPack

object WeatherIconProvider {

    /**
     * Map WMO Weather Codes to distinct Vector Drawables for 4 Icon Packs:
     * 1. MINIMAL_OUTLINE (Sleek outline line-art)
     * 2. PREMIUM_FILLED (Rich filled vector icons)
     * 3. SOFT_3D (Soft depth 3D shaded icons)
     * 4. MODERN_COLORFUL (Vibrant multi-color vector icons)
     *
     * WMO Codes supported:
     * 0: Clear sky
     * 1, 2: Mainly clear, partly cloudy
     * 3: Overcast
     * 45, 48: Fog, depositing rime fog
     * 51, 53, 55: Drizzle (light, moderate, dense)
     * 56, 57: Freezing Drizzle
     * 61, 63: Rain (slight, moderate)
     * 65, 80, 81, 82: Heavy Rain / Showers
     * 66, 67: Freezing Rain
     * 71, 73, 75, 77, 85, 86: Snow & Snow Grains
     * 95, 96, 99: Thunderstorm
     */
    fun getWeatherIcon(code: Int, isDay: Boolean, iconPack: IconPack): Int {
        return when (iconPack) {
            IconPack.MINIMAL_OUTLINE -> getMinimalOutlineIcon(code, isDay)
            IconPack.PREMIUM_FILLED -> getPremiumFilledIcon(code, isDay)
            IconPack.SOFT_3D -> getSoft3DIcon(code, isDay)
            IconPack.MODERN_COLORFUL -> getModernColorfulIcon(code, isDay)
        }
    }

    private fun getMinimalOutlineIcon(code: Int, isDay: Boolean): Int {
        return when (code) {
            0 -> if (isDay) R.drawable.ic_minimal_clear_day else R.drawable.ic_minimal_clear_night
            1, 2 -> if (isDay) R.drawable.ic_minimal_cloudy_day else R.drawable.ic_minimal_cloudy_night
            3 -> R.drawable.ic_minimal_cloudy
            45, 48 -> R.drawable.ic_minimal_fog
            51, 53, 55, 56, 57 -> R.drawable.ic_minimal_drizzle
            61, 63 -> if (isDay) R.drawable.ic_minimal_rain_day else R.drawable.ic_minimal_rain_night
            65, 80, 81, 82 -> R.drawable.ic_minimal_heavy_rain
            66, 67 -> R.drawable.ic_minimal_freezing_rain
            71, 73, 75, 77, 85, 86 -> R.drawable.ic_minimal_snow
            95, 96, 99 -> R.drawable.ic_minimal_thunderstorm
            else -> R.drawable.ic_minimal_cloudy
        }
    }

    private fun getPremiumFilledIcon(code: Int, isDay: Boolean): Int {
        return when (code) {
            0 -> if (isDay) R.drawable.ic_filled_clear_day else R.drawable.ic_filled_clear_night
            1, 2 -> if (isDay) R.drawable.ic_filled_cloudy_day else R.drawable.ic_filled_cloudy_night
            3 -> R.drawable.ic_filled_cloudy
            45, 48 -> R.drawable.ic_filled_fog
            51, 53, 55, 56, 57 -> R.drawable.ic_filled_drizzle
            61, 63 -> R.drawable.ic_filled_rain
            65, 80, 81, 82 -> R.drawable.ic_filled_heavy_rain
            66, 67 -> R.drawable.ic_filled_freezing_rain
            71, 73, 75, 77, 85, 86 -> R.drawable.ic_filled_snow
            95, 96, 99 -> R.drawable.ic_filled_thunderstorm
            else -> R.drawable.ic_filled_cloudy
        }
    }

    private fun getSoft3DIcon(code: Int, isDay: Boolean): Int {
        return when (code) {
            0 -> if (isDay) R.drawable.ic_soft3d_clear_day else R.drawable.ic_soft3d_clear_night
            1, 2, 3 -> R.drawable.ic_soft3d_cloudy
            45, 48 -> R.drawable.ic_soft3d_fog
            51, 53, 55, 61, 63 -> R.drawable.ic_soft3d_rain
            65, 80, 81, 82 -> R.drawable.ic_soft3d_heavy_rain
            71, 73, 75 -> R.drawable.ic_soft3d_snow
            95, 96, 99 -> R.drawable.ic_soft3d_thunderstorm
            else -> R.drawable.ic_soft3d_cloudy
        }
    }

    private fun getModernColorfulIcon(code: Int, isDay: Boolean): Int {
        return when (code) {
            0 -> if (isDay) R.drawable.ic_colorful_clear_day else R.drawable.ic_colorful_clear_night
            1, 2, 3 -> R.drawable.ic_colorful_cloudy
            45, 48 -> R.drawable.ic_colorful_fog
            51, 53, 55, 61, 63 -> R.drawable.ic_colorful_rain
            65, 80, 81, 82 -> R.drawable.ic_colorful_heavy_rain
            71, 73, 75 -> R.drawable.ic_colorful_snow
            95, 96, 99 -> R.drawable.ic_colorful_thunderstorm
            else -> R.drawable.ic_colorful_cloudy
        }
    }

    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Cerah (Clear Sky)"
            1 -> "Dominan Cerah"
            2 -> "Berawan Sebagian"
            3 -> "Mendung (Overcast)"
            45, 48 -> "Kabut Tebal (Fog)"
            51, 53, 55 -> "Gerimis (Drizzle)"
            56, 57 -> "Gerimis Beku"
            61, 63 -> "Hujan Ringan"
            65, 80, 81, 82 -> "Hujan Lebat (Heavy Rain)"
            66, 67 -> "Hujan Beku (Freezing Rain)"
            71, 73, 75, 77, 85, 86 -> "Salju (Snow)"
            95, 96, 99 -> "Badai Petir (Thunderstorm)"
            else -> "Cerah Berawan"
        }
    }
}
