package com.premium.weather.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.premium.weather.data.local.IconPack
import com.premium.weather.databinding.ItemHourlyForecastBinding
import com.premium.weather.ui.icons.WeatherIconProvider

data class HourlyItem(
    val time: String,
    val temp: Double,
    val weatherCode: Int,
    val isDay: Boolean = true
)

class HourlyForecastAdapter(
    private var items: List<HourlyItem> = emptyList(),
    private var iconPack: IconPack = IconPack.MINIMAL_OUTLINE
) : RecyclerView.Adapter<HourlyForecastAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemHourlyForecastBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateData(newItems: List<HourlyItem>, newIconPack: IconPack) {
        items = newItems
        iconPack = newIconPack
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHourlyForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvTime.text = item.time
        holder.binding.tvTemp.text = "${item.temp.toInt()}°"
        val iconRes = WeatherIconProvider.getWeatherIcon(item.weatherCode, item.isDay, iconPack)
        holder.binding.ivIcon.setImageResource(iconRes)
    }

    override fun getItemCount() = items.size
}
