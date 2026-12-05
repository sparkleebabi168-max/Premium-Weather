package com.premium.weather.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.premium.weather.WeatherApplication
import com.premium.weather.data.local.IconPack
import com.premium.weather.data.local.PreferencesManager
import com.premium.weather.databinding.ActivitySettingsBinding
import com.premium.weather.widget.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = WeatherApplication.instance.preferencesManager

        val iconPacks = arrayOf("Minimal Outline", "Premium Filled", "Soft 3D", "Modern Colorful")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, iconPacks)
        binding.spinnerIconPack.adapter = adapter

        lifecycleScope.launch {
            val currentPack = prefManager.iconPackFlow.first()
            binding.spinnerIconPack.setSelection(currentPack.ordinal)
            
            val isAuto = prefManager.isAutoLocationFlow.first()
            binding.switchAutoLocation.isChecked = isAuto
        }

        binding.btnSaveSettings.setOnClickListener {
            lifecycleScope.launch {
                val selectedPack = IconPack.values()[binding.spinnerIconPack.selectedItemPosition]
                prefManager.setIconPack(selectedPack)
                prefManager.setAutoLocation(binding.switchAutoLocation.isChecked)

                // Refresh widgets immediately
                MinimalWidgetProvider.updateAllWidgets(this@SettingsActivity)
                ModernWidgetProvider.updateAllWidgets(this@SettingsActivity)
                DetailedWidgetProvider.updateAllWidgets(this@SettingsActivity)
                ForecastWidgetProvider.updateAllWidgets(this@SettingsActivity)
                GlassWidgetProvider.updateAllWidgets(this@SettingsActivity)
                CompactWidgetProvider.updateAllWidgets(this@SettingsActivity)

                finish()
            }
        }
    }
}
