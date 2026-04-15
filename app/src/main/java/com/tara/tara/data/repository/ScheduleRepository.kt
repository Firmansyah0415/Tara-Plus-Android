package com.tara.tara.data.repository

import android.content.Context
import android.util.Log
import com.tara.tara.data.model.Schedule
import com.tara.tara.data.remote.api.ScheduleApiService
import com.tara.tara.util.Resource

class ScheduleRepository(private val context: Context) {

    companion object {
        private const val TAG = "ScheduleRepository"
    }

    private val apiService = ScheduleApiService.create(context)

    suspend fun getUpcomingSchedules(page: Int = 1): Resource<List<Schedule>> {
        return try {
            Log.d(TAG, "Fetching upcoming schedules - page: $page")

            val response = apiService.getUpcomingSchedules(page)

            Log.d(TAG, "Response code: ${response.code()}")
            Log.d(TAG, "Response message: ${response.message()}")

            when (response.code()) {
                200 -> {
                    val body = response.body()
                    Log.d(TAG, "Response body: $body")

                    if (body != null) {
                        Log.d(TAG, "Upcoming schedules count: ${body.data.size}")
                        Resource.Success(body.data)
                    } else {
                        Log.e(TAG, "Response body is null")
                        Resource.Error("Response body is null")
                    }
                }
                401 -> {
                    Log.e(TAG, "Unauthorized - token invalid or expired")
                    Resource.Error("Sesi telah berakhir. Silakan login kembali.")
                }
                403 -> {
                    Log.e(TAG, "Forbidden - insufficient permissions")
                    Resource.Error("Akses ditolak. Anda tidak memiliki izin.")
                }
                404 -> {
                    Log.e(TAG, "Not found - endpoint not available")
                    Resource.Error("Layanan tidak tersedia.")
                }
                500 -> {
                    Log.e(TAG, "Server error")
                    Resource.Error("Terjadi kesalahan pada server.")
                }
                else -> {
                    val errorMsg = "Error: ${response.code()} ${response.message()}"
                    Log.e(TAG, errorMsg)
                    Resource.Error(errorMsg)
                }
            }
        } catch (e: Exception) {
            val errorMsg = e.message ?: "Unknown error occurred"
            Log.e(TAG, "Exception: $errorMsg", e)
            Resource.Error("Terjadi kesalahan: $errorMsg")
        }
    }

    suspend fun getScheduleHistory(page: Int = 1): Resource<List<Schedule>> {
        return try {
            Log.d(TAG, "Fetching schedule history - page: $page")

            val response = apiService.getScheduleHistory(page)

            Log.d(TAG, "Response code: ${response.code()}")
            Log.d(TAG, "Response message: ${response.message()}")

            when (response.code()) {
                200 -> {
                    val body = response.body()
                    Log.d(TAG, "Response body: $body")

                    if (body != null) {
                        Log.d(TAG, "Schedule history count: ${body.data.size}")
                        Resource.Success(body.data)
                    } else {
                        Log.e(TAG, "Response body is null")
                        Resource.Error("Response body is null")
                    }
                }
                401 -> {
                    Log.e(TAG, "Unauthorized - token invalid or expired")
                    Resource.Error("Sesi telah berakhir. Silakan login kembali.")
                }
                403 -> {
                    Log.e(TAG, "Forbidden - insufficient permissions")
                    Resource.Error("Akses ditolak. Anda tidak memiliki izin.")
                }
                404 -> {
                    Log.e(TAG, "Not found - endpoint not available")
                    Resource.Error("Layanan tidak tersedia.")
                }
                500 -> {
                    Log.e(TAG, "Server error")
                    Resource.Error("Terjadi kesalahan pada server.")
                }
                else -> {
                    val errorMsg = "Error: ${response.code()} ${response.message()}"
                    Log.e(TAG, errorMsg)
                    Resource.Error(errorMsg)
                }
            }
        } catch (e: Exception) {
            val errorMsg = e.message ?: "Unknown error occurred"
            Log.e(TAG, "Exception: $errorMsg", e)
            Resource.Error("Terjadi kesalahan: $errorMsg")
        }
    }
}