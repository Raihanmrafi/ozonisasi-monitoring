package com.example.ozonmonitoring.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    /**
     * Mengubah Long timestamp menjadi String tanggal yang bisa dibaca.
     * @param timestamp Long nilai timestamp.
     * @param pattern Pola format tanggal, default "EEEE, dd MMM yyyy - HH:mm".
     * @return String tanggal yang sudah diformat.
     */
    fun formatTimestamp(timestamp: Long, pattern: String = "EEEE, dd MMM yyyy - HH:mm"): String {
        return try {
            // Menggunakan Locale Indonesia
            val sdf = SimpleDateFormat(pattern, Locale("id", "ID"))
            val netDate = Date(timestamp)
            sdf.format(netDate)
        } catch (e: Exception) {
            timestamp.toString() // Fallback jika ada error
        }
    }
}