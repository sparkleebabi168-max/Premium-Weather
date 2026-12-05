package com.premium.weather.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.premium.weather.R
import com.premium.weather.WeatherApplication
import com.premium.weather.data.api.DailyData
import com.premium.weather.data.api.HourlyData
import com.premium.weather.data.local.IconPack
import com.premium.weather.data.repository.Resource
import com.premium.weather.databinding.ActivityMainBinding
import com.premium.weather.ui.adapters.*
import com.premium.weather.ui.icons.WeatherIconProvider
import com.premium.weather.worker.WeatherUpdateWorker
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: WeatherViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var hourlyAdapter: HourlyForecastAdapter
    private lateinit var dailyAdapter: DailyForecastAdapter

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fetchDeviceLocation()
        } else {
            Toast.makeText(this, "Izin lokasi ditolak. Menggunakan lokasi tersimpan.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = WeatherApplication.instance
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        viewModel = WeatherViewModel(app.repository, app.preferencesManager)

        setupRecyclerViews()
        setupObservers()
        setupListeners()

        WeatherUpdateWorker.schedulePeriodicUpdate(this)

        lifecycleScope.launch {
            val isAuto = app.preferencesManager.isAutoLocationFlow.first()
            if (isAuto) {
                checkLocationPermissionAndFetch()
            } else {
                app.preferencesManager.savedLocationFlow.collectLatest { (city, coords) ->
                    binding.tvCityName.text = city
                    viewModel.loadWeather(city, coords.first, coords.second)
                }
            }
        }
    }

    private fun setupRecyclerViews() {
        hourlyAdapter = HourlyForecastAdapter()
        binding.rvHourly.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvHourly.adapter = hourlyAdapter

        dailyAdapter = DailyForecastAdapter()
        binding.rvDaily.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.rvDaily.adapter = dailyAdapter
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.iconPack.collectLatest { currentPack ->
                viewModel.cachedWeather.collectLatest { entity ->
                    entity?.let {
                        binding.tvTemperature.text = "${it.tempCurrent.toInt()}°"
                        binding.tvFeelsLike.text = "Terasa seperti ${it.tempFeelsLike.toInt()}°"
                        binding.tvCondition.text = WeatherIconProvider.getWeatherDescription(it.weatherCode)
                        binding.tvHumidity.text = "${it.humidity}%"
                        binding.tvWindSpeed.text = "${it.windSpeed} km/h"
                        binding.tvUVIndex.text = "${it.uvIndex.toInt()}"
                        binding.tvPressure.text = "${it.pressure.toInt()} hPa"
                        binding.tvMinMaxTemp.text = "Maks: ${it.tempMax.toInt()}° | Min: ${it.tempMin.toInt()}°"
                        
                        val iconRes = WeatherIconProvider.getWeatherIcon(it.weatherCode, it.isDay, currentPack)
                        binding.ivWeatherIcon.setImageResource(iconRes)

                        val sdf = SimpleDateFormat("HH:mm, dd MMM yyyy", Locale.getDefault())
                        binding.tvLastUpdated.text = "Diperbarui: ${sdf.format(Date(it.lastUpdated))}"

                        // Parse Hourly Json
                        if (it.hourlyJson.isNotEmpty()) {
                            val hourlyData = moshi.adapter(HourlyData::class.java).fromJson(it.hourlyJson)
                            hourlyData?.let { h ->
                                val items = h.time.take(24).mapIndexed { idx, t ->
                                    val formattedTime = if (t.length >= 16) t.substring(11, 16) else t
                                    HourlyItem(formattedTime, h.temperature.getOrNull(idx) ?: 0.0, h.weatherCode.getOrNull(idx) ?: 0)
                                }
                                hourlyAdapter.updateData(items, currentPack)
                            }
                        }

                        // Parse Daily Json
                        if (it.dailyJson.isNotEmpty()) {
                            val dailyData = moshi.adapter(DailyData::class.java).fromJson(it.dailyJson)
                            dailyData?.let { d ->
                                val items = d.time.take(7).mapIndexed { idx, t ->
                                    DailyItem(t, d.tempMax.getOrNull(idx) ?: 0.0, d.tempMin.getOrNull(idx) ?: 0.0, d.weatherCode.getOrNull(idx) ?: 0)
                                }
                                dailyAdapter.updateData(items, currentPack)
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.weatherState.collectLatest { resource ->
                when (resource) {
                    is Resource.Loading -> binding.progressBar.visibility = View.VISIBLE
                    is Resource.Success -> binding.progressBar.visibility = View.GONE
                    is Resource.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@MainActivity, resource.message ?: "Koneksi Offline. Menampilkan Cache.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            lifecycleScope.launch {
                val (_, coords) = WeatherApplication.instance.preferencesManager.savedLocationFlow.first()
                viewModel.loadWeather(binding.tvCityName.text.toString(), coords.first, coords.second)
                binding.swipeRefresh.isRefreshing = false
            }
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnSearchCity.setOnClickListener {
            startActivity(Intent(this, CitySearchActivity::class.java))
        }
    }

    private fun checkLocationPermissionAndFetch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fetchDeviceLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun fetchDeviceLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    val cityName = try {
                        val gcd = Geocoder(this, Locale.getDefault())
                        val addresses = gcd.getFromLocation(loc.latitude, loc.longitude, 1)
                        addresses?.firstOrNull()?.locality ?: "Lokasi Saya"
                    } catch (e: Exception) {
                        "Lokasi Saya"
                    }
                    binding.tvCityName.text = cityName
                    viewModel.loadWeather(cityName, loc.latitude, loc.longitude)
                }
            }
        }
    }
}
