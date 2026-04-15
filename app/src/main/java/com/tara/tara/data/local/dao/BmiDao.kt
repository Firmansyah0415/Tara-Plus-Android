package com.tara.tara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tara.tara.data.local.BmiHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface BmiDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBmiHistory(history: BmiHistory)

    // Opsional: Untuk mengambil data riwayat nanti
    @Query("SELECT * FROM bmi_history ORDER BY id DESC")
    fun getAllHistory(): Flow<List<BmiHistory>>

    @Delete
    suspend fun deleteHistory(history: BmiHistory)
}