package com.example.ozonmonitoring.data.model

import com.google.firebase.database.Exclude
import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class MonitoringData(
    @get:PropertyName("suhu") @set:PropertyName("suhu") var suhuRaw: Any? = null,
    @get:PropertyName("pH") @set:PropertyName("pH") var phRaw: Any? = null,
    @get:PropertyName("do") @set:PropertyName("do") var doRaw: Any? = null,
    @get:PropertyName("ntu") @set:PropertyName("ntu") var ntuRaw: Any? = null,
    @get:PropertyName("status_kekeruhan") @set:PropertyName("status_kekeruhan") var status_kekeruhan: String? = null,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestampRaw: Any? = null,
    @get:PropertyName("counter") @set:PropertyName("counter") var counter: Int? = null,
    @get:PropertyName("volt") @set:PropertyName("volt") var voltRaw: Any? = null

) {
    @get:Exclude
    val suhuValue: Float?
        get() = (suhuRaw as? Number)?.toFloat()

    @get:Exclude
    val phValue: Float?
        get() = (phRaw as? Number)?.toFloat()

    @get:Exclude
    val doValue: Float?
        // DIUBAH: Nilai mentah dari Firebase langsung dibagi 1000 di sini
        get() = (doRaw as? Number)?.toFloat()?.div(1000)

    @get:Exclude
    val ntuValue: Float?
        get() = (ntuRaw as? Number)?.toFloat()

    @get:Exclude
    val voltValue: Float?
        get() = (voltRaw as? Number)?.toFloat()

    @get:Exclude
    val timestamp: String?
        get() = timestampRaw?.toString()
}