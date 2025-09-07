package com.example.ozonmonitoring.ui.graph

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.data.repository.MonitoringRepository
import java.util.concurrent.TimeUnit

class GraphViewModel : ViewModel() {
    private val repository = MonitoringRepository

    private val _dateRange = MutableLiveData<Pair<Long, Long>>()

    private val rawHistoryData: LiveData<List<MonitoringData>> = _dateRange.switchMap { range ->
        repository.getHistoryData(range.first, range.second)
    }

    val filteredHistoryData: LiveData<List<MonitoringData>> = rawHistoryData.switchMap { rawData ->
        MutableLiveData(filterDataPerMinute(rawData))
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

    private fun filterDataPerMinute(data: List<MonitoringData>?): List<MonitoringData> {
        if (data.isNullOrEmpty()) {
            return emptyList()
        }
        val filteredMap = linkedMapOf<Long, MonitoringData>()
        for (item in data) {
            val timestamp = item.timestampRaw as? Long ?: continue
            val minuteTimestamp = TimeUnit.MILLISECONDS.toMinutes(timestamp)
            filteredMap[minuteTimestamp] = item
        }
        return filteredMap.values.toList()
    }
}
