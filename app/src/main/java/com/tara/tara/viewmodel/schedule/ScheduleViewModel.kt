package com.tara.tara.viewmodel.schedule

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.Schedule
import com.tara.tara.data.repository.ScheduleRepository
import com.tara.tara.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "ScheduleViewModel"
    }

    private val repository = ScheduleRepository(getApplication())

    private val _upcomingSchedules = MutableStateFlow<Resource<List<Schedule>>>(Resource.Loading())
    val upcomingSchedules: StateFlow<Resource<List<Schedule>>> = _upcomingSchedules.asStateFlow()

    private val _scheduleHistory = MutableStateFlow<Resource<List<Schedule>>>(Resource.Loading())
    val scheduleHistory: StateFlow<Resource<List<Schedule>>> = _scheduleHistory.asStateFlow()

    init {
        Log.d(TAG, "ViewModel initialized")
        getUpcomingSchedules()
        getScheduleHistory()
    }

    fun getUpcomingSchedules() {
        viewModelScope.launch {
            Log.d(TAG, "getUpcomingSchedules called")
            _upcomingSchedules.value = Resource.Loading()

            try {
                val result = repository.getUpcomingSchedules()
                Log.d(TAG, "Upcoming schedules result: $result")
                _upcomingSchedules.value = result
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Unknown error occurred"
                Log.e(TAG, "Error in getUpcomingSchedules: $errorMsg", e)
                _upcomingSchedules.value = Resource.Error(errorMsg)
            }
        }
    }

    fun getScheduleHistory() {
        viewModelScope.launch {
            Log.d(TAG, "getScheduleHistory called")
            _scheduleHistory.value = Resource.Loading()

            try {
                val result = repository.getScheduleHistory()
                Log.d(TAG, "Schedule history result: $result")
                _scheduleHistory.value = result
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Unknown error occurred"
                Log.e(TAG, "Error in getScheduleHistory: $errorMsg", e)
                _scheduleHistory.value = Resource.Error(errorMsg)
            }
        }
    }

    fun refreshUpcomingSchedules() {
        Log.d(TAG, "refreshUpcomingSchedules called")
        getUpcomingSchedules()
    }

    fun refreshScheduleHistory() {
        Log.d(TAG, "refreshScheduleHistory called")
        getScheduleHistory()
    }
}