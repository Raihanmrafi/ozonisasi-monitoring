package com.example.ozonmonitoring.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.databinding.ActivityInfoBinding

class InfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarInfo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarInfo.setNavigationOnClickListener {
            finish()
        }

        val infoType = intent.getStringExtra("INFO_TYPE")
        val currentStatus = intent.getStringExtra("CURRENT_STATUS")
        val reasons = intent.getStringArrayListExtra("CURRENT_VALUES")
        val currentValue = if (intent.hasExtra("CURRENT_VALUE")) intent.getFloatExtra("CURRENT_VALUE", 0f) else null

        updateContent(infoType, currentStatus, reasons, currentValue)
    }

    private fun updateContent(infoType: String?, currentStatus: String?, reasons: ArrayList<String>?, value: Float?) {
        var title = "Informasi"
        var content = "Tidak ada informasi yang tersedia."
        var isNormal = true
        var valueText = ""

        // Sembunyikan kartu nilai terkini secara default, akan ditampilkan jika relevan
        binding.cardCurrentValue.visibility = View.GONE

        when (infoType) {
            "STATUS" -> {
                binding.cardCurrentValue.visibility = View.VISIBLE
                binding.labelCurrentValue.text = "STATUS SAAT INI"
                binding.textViewCurrentStatus.visibility = View.GONE // Sembunyikan chip status kecil

                title = "Penjelasan Status"
                if (currentStatus == "Waspada") {
                    valueText = "Waspada"
                    isNormal = false
                    content = "Status 'Waspada' muncul karena satu atau lebih parameter kualitas air berada di luar rentang ideal.\n\n" +
                            "Parameter yang tidak sesuai saat ini:\n" +
                            (reasons?.joinToString("\n") ?: "Tidak ada data.")
                } else {
                    valueText = "Baik"
                    isNormal = true
                    content = "Status 'Baik' menunjukkan semua parameter kualitas air (Suhu, pH, DO, dan Kekeruhan) berada dalam rentang yang aman untuk budidaya ikan nila."
                }
            }
            "SUHU" -> {
                title = "Informasi Suhu Air"
                content = "Suhu air yang ideal untuk pertumbuhan ikan nila adalah antara 24°C hingga 30°C.\n\n" +
                        "• Suhu di bawah 24°C dapat memperlambat metabolisme dan pertumbuhan ikan.\n" +
                        "• Suhu di atas 30°C dapat menyebabkan stres pada ikan dan mengurangi kadar oksigen terlarut dalam air."
                value?.let {
                    valueText = "%.1f°C".format(it)
                    isNormal = it in 24.0..30.0
                    binding.cardCurrentValue.visibility = View.VISIBLE
                }
            }
            "PH" -> {
                title = "Informasi pH Air"
                content = "Tingkat keasaman (pH) yang optimal untuk ikan nila adalah antara 6.5 hingga 8.5.\n\n" +
                        "• pH di bawah 6.5 (terlalu asam) dapat mengganggu sistem pernapasan ikan.\n" +
                        "• pH di atas 8.5 (terlalu basa) dapat merusak insang dan kulit ikan."
                value?.let {
                    valueText = "%.2f".format(it)
                    isNormal = it in 6.5..8.5
                    binding.cardCurrentValue.visibility = View.VISIBLE
                }
            }
            "DO" -> {
                title = "Informasi Oksigen Terlarut (DO)"
                content = "Kadar oksigen terlarut (Dissolved Oxygen) yang baik untuk ikan nila harus di atas 3 mg/L (atau 3000 dalam skala pembacaan sensor Anda).\n\n" +
                        "Kekurangan oksigen dapat menyebabkan ikan lemas, kesulitan bernapas, dan bahkan kematian."
                value?.let {
                    valueText = "%.1f mg/L".format(it)
                    isNormal = it >= 3000
                    binding.cardCurrentValue.visibility = View.VISIBLE
                }
            }
            "TURBIDITY" -> {
                title = "Informasi Kekeruhan (Turbidity)"
                content = "Tingkat kekeruhan air idealnya dijaga di bawah 50 NTU (Nephelometric Turbidity Units).\n\n" +
                        "Kekeruhan yang terlalu tinggi dapat mengganggu penglihatan ikan dalam mencari makan dan menyumbat insang, yang menyebabkan kesulitan bernapas."
                value?.let {
                    valueText = "%.1f NTU".format(it)
                    isNormal = it <= 50
                    binding.cardCurrentValue.visibility = View.VISIBLE
                }
            }
            "VOLT" -> {
                title = "Informasi Tegangan Sistem"
                content = "Ini adalah nilai tegangan (V_Out) dari Rectifier yang memberi daya pada sistem generator ozon.\n\n" +
                        "Generator ozon berfungsi untuk mensterilkan air dan meningkatkan kualitasnya. Tegangan yang stabil penting untuk memastikan generator bekerja secara optimal."
                value?.let {
                    valueText = "%.3f V".format(it)
                    binding.textViewCurrentStatus.visibility = View.GONE
                    binding.cardCurrentValue.visibility = View.VISIBLE
                }
            }
        }

        // Update UI
        binding.textViewInfoTitle.text = title
        binding.textViewInfoContent.text = content
        binding.textViewCurrentValue.text = valueText

        // Atur warna dan background untuk status
        if (isNormal) {
            binding.textViewCurrentValue.setTextColor(ContextCompat.getColor(this, R.color.status_good))
            binding.layoutCurrentValue.background = ContextCompat.getDrawable(this, R.drawable.bg_status_baik)
            binding.textViewCurrentStatus.text = "Normal"
            binding.textViewCurrentStatus.setTextColor(ContextCompat.getColor(this, R.color.status_good))
            binding.textViewCurrentStatus.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_normal)
        } else {
            binding.textViewCurrentValue.setTextColor(ContextCompat.getColor(this, R.color.status_warning))
            binding.layoutCurrentValue.background = ContextCompat.getDrawable(this, R.drawable.bg_status_waspada)
            binding.textViewCurrentStatus.text = "Waspada"
            binding.textViewCurrentStatus.setTextColor(ContextCompat.getColor(this, R.color.status_warning))
            binding.textViewCurrentStatus.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_waspada)
        }
    }
}
