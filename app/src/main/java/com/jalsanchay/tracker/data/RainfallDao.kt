// app/src/main/java/com/jalsanchay/tracker/data/RainfallDao.kt
package com.jalsanchay.tracker.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface RainfallDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: RainfallEntry): Long

    @Delete
    suspend fun delete(entry: RainfallEntry)

    @Query("SELECT * FROM rainfall_entries ORDER BY date DESC")
    fun getAllEntries(): LiveData<List<RainfallEntry>>

    @Query("SELECT * FROM rainfall_entries ORDER BY date DESC LIMIT 1")
    suspend fun getLatestEntry(): RainfallEntry?

    @Query("SELECT SUM(litersHarvested) FROM rainfall_entries")
    fun getTotalLiters(): LiveData<Double?>

    @Query("""
        SELECT SUM(litersHarvested) FROM rainfall_entries 
        WHERE date LIKE :yearMonth || '%'
    """)
    fun getMonthlyTotal(yearMonth: String): LiveData<Double?>

    @Query("""
        SELECT * FROM rainfall_entries 
        WHERE date LIKE :yearMonth || '%' 
        ORDER BY date ASC
    """)
    fun getEntriesForMonth(yearMonth: String): LiveData<List<RainfallEntry>>

    @Query("""
        SELECT strftime('%Y-%m', date) as month, SUM(litersHarvested) as total
        FROM rainfall_entries
        GROUP BY month
        ORDER BY month DESC
        LIMIT 6
    """)
    fun getMonthlyTotals(): LiveData<List<MonthlyTotal>>

    @Query("SELECT COUNT(*) FROM rainfall_entries")
    fun getEntryCount(): LiveData<Int>
}

data class MonthlyTotal(
    val month: String,
    val total: Double
)