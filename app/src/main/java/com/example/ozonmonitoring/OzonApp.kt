package com.example.ozonmonitoring

import android.app.Application
import com.example.ozonmonitoring.utils.NotificationHelper

class OzonApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Membuat channel notifikasi sekali saat aplikasi pertama kali dimulai
        NotificationHelper.createNotificationChannel(this)
    }
}