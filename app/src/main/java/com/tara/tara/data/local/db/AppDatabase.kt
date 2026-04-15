package com.tara.tara.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tara.tara.data.local.BmiHistory // Pastikan import entity benar
import com.tara.tara.data.local.dao.BmiDao     // Pastikan import DAO benar

// 1. Daftarkan semua tabel (entity) di sini. Jika nanti ada tabel lain, tambahkan koma.
@Database(entities = [BmiHistory::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // 2. Daftarkan DAO agar bisa diakses
    abstract fun bmiDao(): BmiDao
}