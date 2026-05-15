// app/src/main/java/com/jalsanchay/tracker/viewmodel/MainViewModel.kt
package com.jalsanchay.tracker.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import com.jalsanchay.tracker.data.AppDatabase
import com.jalsanchay.tracker.data.RainfallDao
import com.jalsanchay.tracker.data.RainfallEntry
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: RainfallDao = AppDatabase.getDatabase(application).rainfallDao()
    private val prefs = application.getSharedPreferences("jal_sanchay_prefs", Context.MODE_PRIVATE)

    // SharedPreferences keys
    companion object {
        const val KEY_ROOF_AREA = "roof_area"
        const val KEY_TANK_CAPACITY = "tank_capacity"
        const val KEY_RUNOFF_COEFF = "runoff_coefficient"
        const val KEY_SETUP_DONE = "setup_done"
        const val LITERS_PER_PERSON_PER_DAY = 135.0  // Indian standard
    }

    // Live data from DB
    val allEntries = dao.getAllEntries()
    val totalLiters = dao.getTotalLiters()
    val monthlyTotals = dao.getMonthlyTotals()
    val entryCount = dao.getEntryCount()

    // Current month
    val currentMonthYear: String
        get() = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

    fun getCurrentMonthTotal() = dao.getMonthlyTotal(currentMonthYear)
    fun getEntriesForCurrentMonth() = dao.getEntriesForMonth(currentMonthYear)

    // Setup prefs
    var roofAreaSqFt: Double
        get() = prefs.getFloat(KEY_ROOF_AREA, 0f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_ROOF_AREA, value.toFloat()).apply()

    var tankCapacityLiters: Double
        get() = prefs.getFloat(KEY_TANK_CAPACITY, 1000f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_TANK_CAPACITY, value.toFloat()).apply()

    var runoffCoefficient: Double
        get() = prefs.getFloat(KEY_RUNOFF_COEFF, 0.85f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_RUNOFF_COEFF, value.toFloat()).apply()

    var isSetupDone: Boolean
        get() = prefs.getBoolean(KEY_SETUP_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_SETUP_DONE, value).apply()

    /**
     * Core formula: Area(sqft) × Rainfall(mm) × 0.0929 × RunoffCoeff
     * 0.0929 converts sqft to sqm, then mm × sqm = liters
     */
    fun calculateLiters(rainfallMm: Double): Double {
        return roofAreaSqFt * rainfallMm * 0.0929 * runoffCoefficient
    }

    fun calculateTankFillPercent(liters: Double): Int {
        if (tankCapacityLiters <= 0) return 0
        return ((liters / tankCapacityLiters) * 100).toInt().coerceIn(0, 100)
    }

    fun calculateHouseholdDays(liters: Double): Double {
        // 4 people per household × 135 L/day
        return liters / (4 * LITERS_PER_PERSON_PER_DAY)
    }

    fun saveEntry(rainfallMm: Double, date: LocalDate = LocalDate.now(), notes: String = "") {
        val liters = calculateLiters(rainfallMm)
        val entry = RainfallEntry(
            date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
            rainfallMm = rainfallMm,
            litersHarvested = liters,
            roofAreaSqFt = roofAreaSqFt,
            runoffCoefficient = runoffCoefficient,
            notes = notes
        )
        viewModelScope.launch {
            dao.insert(entry)
        }
    }

    fun deleteEntry(entry: RainfallEntry) {
        viewModelScope.launch {
            dao.delete(entry)
        }
    }

    fun formatLiters(liters: Double): String = when {
        liters >= 1000 -> "%.2f kL".format(liters / 1000)
        else -> "%.1f L".format(liters)
    }
}