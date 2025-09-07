package com.example.ozonmonitoring.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.data.repository.MonitoringRepository
import java.util.concurrent.TimeUnit

class HistoryViewModel : ViewModel() {
    private val repository = MonitoringRepository

    private val _dateRange = MutableLiveData<Pair<Long, Long>>()

    val historyData: LiveData<List<MonitoringData>> = _dateRange.switchMap { range ->
        repository.getHistoryData(range.first, range.second)
    }

    init {
        setInitialDateRange()
    }

    fun setDateRange(startTime: Long, endTime: Long) {
        _dateRange.value = Pair(startTime, endTime)
    }

    private fun setInitialDateRange() {
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.HOURS.toMillis(2)
        _dateRange.value = Pair(startTime, endTime)
    }
}
