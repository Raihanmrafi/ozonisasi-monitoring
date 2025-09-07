package com.example.ozonmonitoring.ui.dashboard

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.data.model.User
import com.example.ozonmonitoring.data.repository.MonitoringRepository
import com.example.ozonmonitoring.utils.NotificationHelper

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MonitoringRepository
    val currentMonitoringData: LiveData<MonitoringData>

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val anomaliesObserver = Observer<MonitoringData> { data ->
        checkForAnomalies(data)
    }

    private var doNotifSent = false
    private var phNotifSent = false
    private var suhuNotifSent = false

    init {
        currentMonitoringData = repository.getCurrentData()
        currentMonitoringData.observeForever(anomaliesObserver)
    }

    // HANYA ADA SATU FUNGSI fetchUserData()
    fun fetchUserData() {
        repository.getUserData { userData ->
            _user.postValue(userData)
        }
    }

    override fun onCleared() {
        super.onCleared()
        currentMonitoringData.removeObserver(anomaliesObserver)
    }

    private fun checkForAnomalies(data: MonitoringData?) {
        data ?: return
        val context = getApplication<Application>()
        Log.d("NotificationCheck", "Mengecek data untuk notifikasi: $data")

        data.doValue?.let { do_val ->
            if (do_val < 3000 && !doNotifSent) {
                Log.d("NotificationCheck", "Kondisi DO terpenuhi! Mengirim notifikasi.")
                NotificationHelper.showNotification(context, "Peringatan Oksigen Terlarut", "Kadar oksigen terlarut rendah: ${"%.1f".format(do_val)} mg/L.")
                doNotifSent = true
            } else if (do_val >= 3000) {
                doNotifSent = false
            }
        }

        data.phValue?.let { ph ->
            if ((ph < 6.5 || ph > 8.5) && !phNotifSent) {
                Log.d("NotificationCheck", "Kondisi pH terpenuhi! Mengirim notifikasi.")
                NotificationHelper.showNotification(context, "Peringatan pH", "Tingkat pH air di luar batas normal: ${"%.2f".format(ph)}.")
                phNotifSent = true
            } else if (ph in 6.5..8.5) {
                phNotifSent = false
            }
        }

        data.suhuValue?.let { suhu ->
            if ((suhu < 24 || suhu > 30) && !suhuNotifSent) {
                Log.d("NotificationCheck", "Kondisi Suhu terpenuhi! Mengirim notifikasi.")
                NotificationHelper.showNotification(context, "Peringatan Suhu", "Suhu air di luar batas normal: ${"%.1f".format(suhu)}°C.")
                suhuNotifSent = true
            } else if (suhu in 24.0..30.0) {
                suhuNotifSent = false
            }
        }
    }
}