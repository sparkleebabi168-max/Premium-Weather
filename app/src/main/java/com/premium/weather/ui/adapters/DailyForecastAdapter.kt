package com.premium.weather.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.premium.weather.data.local.IconPack
import com.premium.weather.databinding.ItemDailyForecastBinding
import com.premium.weather.ui.icons.WeatherIconProvider

data class DailyItem(
    val dayName: String,
    val tempMax: Double,
    val tempMin: Double,
    val weatherCode: Int
)

class DailyForecastAdapter(
    private var items: List<DailyItem> = emptyList(),
    private var iconPack: IconPack = IconPack.MINIMAL_OUTLINE
) : RecyclerView.Adapter<DailyForecastAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemDailyForecastBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateData(newItems: List<DailyItem>, newIconPack: IconPack) {
        items = newItems
        iconPack = newIconPack
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDailyForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvDay.text = item.dayName
        holder.binding.tvMaxTemp.text = "${item.tempMax.toInt()}°"
        holder.binding.tvMinTemp.text = "${item.tempMin.toInt()}°"
        val iconRes = WeatherIconProvider.getWeatherIcon(item.weatherCode, true, iconPack)
        holder.binding.ivIcon.setImageResource(iconRes)
    }

    override fun getItemCount() = items.size
}
