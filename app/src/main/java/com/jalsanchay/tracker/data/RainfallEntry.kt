// app/src/main/java/com/jalsanchay/tracker/data/RainfallEntry.kt
package com.jalsanchay.tracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "rainfall_entries")
data class RainfallEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,           // ISO format: "2024-06-15"
    val rainfallMm: Double,
    val litersHarvested: Double,
    val roofAreaSqFt: Double,
    val runoffCoefficient: Double,
    val notes: String = ""
)