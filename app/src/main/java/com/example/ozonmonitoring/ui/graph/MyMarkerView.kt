package com.example.ozonmonitoring.ui.graph

import android.content.Context
import android.widget.TextView
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.model.MonitoringData
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.utils.MPPointF
import com.example.ozonmonitoring.utils.DateUtils

class MyMarkerView(
    context: Context,
    layoutResource: Int,
    private val historyData: List<MonitoringData>
) : MarkerView(context, layoutResource) {

    private val tvContent: TextView = findViewById(R.id.tvContent)

    override fun refreshContent(e: Entry?, highlight: Highlight?) {
        val index = e?.x?.toInt() ?: 0
        if (index >= 0 && index < historyData.size) {
            val data = historyData[index]
            val timestamp = data.timestampRaw as? Long ?: 0L
            val formattedTime = DateUtils.formatTimestamp(timestamp, "HH:mm:ss")
            // Menampilkan nilai dan waktu dalam format multiline
            tvContent.text = "Nilai: ${"%.2f".format(e?.y)}\nWaktu: $formattedTime"
        }
        super.refreshContent(e, highlight)
    }

    override fun getOffset(): MPPointF {
        // Mengatur posisi marker agar muncul di atas titik yang disentuh
        return MPPointF(-(width / 2f), -height.toFloat() - 15)
    }
}
