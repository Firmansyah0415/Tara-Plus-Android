package com.tara.tara.data.repository

import com.tara.tara.data.local.BmiHistory
import com.tara.tara.data.local.dao.BmiDao
import javax.inject.Inject

// Repository bertugas memerintah DAO
class BmiRepository @Inject constructor(
    private val bmiDao: BmiDao
) {
    suspend fun saveHistory(history: BmiHistory) {
        bmiDao.insertBmiHistory(history)
    }

    suspend fun deleteHistory(history: BmiHistory) {
        bmiDao.deleteHistory(history)
    }

    // Nanti jika butuh load data:
     fun getAllHistory() = bmiDao.getAllHistory()
}