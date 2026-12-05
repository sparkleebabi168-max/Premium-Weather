package com.premium.weather.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.premium.weather.WeatherApplication
import com.premium.weather.data.repository.Resource
import com.premium.weather.databinding.ActivityCitySearchBinding
import kotlinx.coroutines.launch

class CitySearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCitySearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSearch.setOnClickListener {
            val query = binding.etQuery.text.toString().trim()
            if (query.isNotEmpty()) {
                performSearch(query)
            }
        }
    }

    private fun performSearch(query: String) {
        val app = WeatherApplication.instance
        lifecycleScope.launch {
            when (val res = app.repository.searchCity(query)) {
                is Resource.Success -> {
                    val location = res.data?.results?.firstOrNull()
                    if (location != null) {
                        app.preferencesManager.setAutoLocation(false)
                        app.preferencesManager.saveLocation(location.name, location.latitude, location.longitude)
                        Toast.makeText(this@CitySearchActivity, "Lokasi diubah ke ${location.name}", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@CitySearchActivity, "Kota tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this@CitySearchActivity, res.message ?: "Gagal mencari", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
