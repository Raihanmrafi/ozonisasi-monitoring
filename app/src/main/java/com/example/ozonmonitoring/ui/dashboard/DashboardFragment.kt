package com.example.ozonmonitoring.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.databinding.FragmentDashboardBinding
import com.example.ozonmonitoring.ui.InfoActivity
import com.example.ozonmonitoring.utils.DateUtils

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: DashboardViewModel
    private var currentData: MonitoringData? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(DashboardViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // DITAMBAHKAN: Meminta data pengguna saat fragment dibuat
        viewModel.fetchUserData()

        observeViewModel()
        setupClickListeners()
    }

    private fun observeViewModel() {
        // Observer untuk data monitoring (sensor)
        viewModel.currentMonitoringData.observe(viewLifecycleOwner) { data ->
            data?.let {
                currentData = it
                updateDashboardUI(it)
            }
        }

        // DITAMBAHKAN: Observer untuk data pengguna (nama)
        viewModel.user.observe(viewLifecycleOwner) { user ->
            val userName = user?.fullName ?: "Pengguna" // Default "Pengguna" jika nama null
            binding.textViewWelcome.text = getString(R.string.welcome_message, userName)
        }
    }

    private fun updateDashboardUI(data: MonitoringData) {
        binding.textViewSuhuValue.text = data.suhuValue?.let { s -> getString(R.string.suhu_value, s) } ?: "N/A"
        binding.textViewPhValue.text = data.phValue?.let { "%.2f".format(it) } ?: "N/A"
        binding.textViewDoValue.text = data.doValue?.let { d -> getString(R.string.do_value, d) } ?: "N/A"
        binding.textViewTurbidityValue.text = data.ntuValue?.let { t -> getString(R.string.turbidity_value, t) } ?: "N/A"
        binding.textViewVoltValue.text = data.voltValue?.let { v -> "%.3f V".format(v) } ?: "N/A"
        val timestampLong = data.timestampRaw as? Long ?: 0L
        binding.textViewCurrentTime.text = "Update Terakhir: ${DateUtils.formatTimestamp(timestampLong, "dd MMM yyyy, HH:mm:ss")}"

        val phValue = data.phValue ?: 0f
        val suhuValue = data.suhuValue ?: 0f
        val doValue = data.doValue ?: 0f
        val ntuValue = data.ntuValue ?: 0f
        if (phValue in 6.5..8.5 && suhuValue in 24.0..30.0 && doValue >= 3000 && ntuValue <= 50) {
            binding.textViewOverallStatus.text = "Baik"
            binding.textViewOverallStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_good))
            binding.layoutStatus.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_status_baik)
        } else {
            binding.textViewOverallStatus.text = "Waspada"
            binding.textViewOverallStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_warning))
            binding.layoutStatus.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_status_waspada)
        }
    }

    private fun setupClickListeners() {
        binding.cardStatus.setOnClickListener {
            val status = binding.textViewOverallStatus.text.toString()
            val reasons = ArrayList<String>()
            if (status == "Waspada") {
                currentData?.let {
                    if ((it.suhuValue ?: 0f) !in 24.0..30.0) reasons.add("• Suhu tidak normal (${it.suhuValue}°C)")
                    if ((it.phValue ?: 0f) !in 6.5..8.5) reasons.add("• pH tidak normal (${it.phValue})")
                    if ((it.doValue ?: 0f) < 3000) reasons.add("• Oksigen terlarut rendah (${it.doValue} mg/L)")
                    if ((it.ntuValue ?: 0f) > 50) reasons.add("• Air terlalu keruh (${it.ntuValue} NTU)")
                }
            }
            openInfoActivity("STATUS", status, reasons)
        }
        binding.cardSuhu.setOnClickListener { openInfoActivity("SUHU", value = currentData?.suhuValue) }
        binding.cardPh.setOnClickListener { openInfoActivity("PH", value = currentData?.phValue) }
        binding.cardDo.setOnClickListener { openInfoActivity("DO", value = currentData?.doValue) }
        binding.cardTurbidity.setOnClickListener { openInfoActivity("TURBIDITY", value = currentData?.ntuValue) }
        binding.cardVolt.setOnClickListener { openInfoActivity("VOLT", value = currentData?.voltValue) }
    }

    private fun openInfoActivity(infoType: String, currentStatus: String? = null, reasons: ArrayList<String>? = null, value: Float? = null) {
        val intent = Intent(requireActivity(), InfoActivity::class.java).apply {
            putExtra("INFO_TYPE", infoType)
            putExtra("CURRENT_STATUS", currentStatus)
            putStringArrayListExtra("CURRENT_VALUES", reasons)
            value?.let { putExtra("CURRENT_VALUE", it) }
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}