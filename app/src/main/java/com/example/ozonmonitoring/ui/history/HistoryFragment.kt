package com.example.ozonmonitoring.ui.history

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.databinding.FragmentHistoryBinding
import com.example.ozonmonitoring.utils.DateUtils
import com.example.ozonmonitoring.utils.FileExporter
import com.google.android.material.datepicker.MaterialDatePicker
import java.io.IOException
import java.util.Calendar

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HistoryViewModel
    private var historyDataList: List<MonitoringData> = emptyList()

    // DITAMBAHKAN: Variabel untuk menyimpan tipe ekspor yang dipilih
    private var selectedExportType: String = ""

    private val createFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                writeDataToUri(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(HistoryViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val historyAdapter = HistoryAdapter()
        binding.recyclerViewHistory.adapter = historyAdapter

        binding.progressBar.visibility = View.VISIBLE
        viewModel.historyData.observe(viewLifecycleOwner) { data ->
            binding.progressBar.visibility = View.GONE
            val sortedData = data.reversed()
            historyDataList = sortedData
            historyAdapter.submitList(sortedData)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.history_graph_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter_date -> {
                showDateRangePicker()
                true
            }
            R.id.action_export -> {
                showExportOptionsDialog() // Panggil dialog pilihan
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDateRangePicker() {
        val datePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Pilih Rentang Tanggal")
            .setTheme(R.style.ThemeOverlay_App_DatePicker)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selection.first
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            val startTime = calendar.timeInMillis
            calendar.timeInMillis = selection.second
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            val endTime = calendar.timeInMillis
            viewModel.setDateRange(startTime, endTime)
            binding.progressBar.visibility = View.VISIBLE
        }
        datePicker.show(childFragmentManager, "DATE_PICKER_HISTORY")
    }

    // DITAMBAHKAN: Fungsi untuk menampilkan dialog pilihan format
    private fun showExportOptionsDialog() {
        if (historyDataList.isEmpty()) {
            Toast.makeText(context, "Tidak ada data untuk diekspor", Toast.LENGTH_SHORT).show()
            return
        }

        val options = arrayOf("CSV", "Excel (XLSX)", "PDF")
        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Format Ekspor")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> exportToFile("CSV")
                    1 -> exportToFile("XLSX")
                    2 -> exportToFile("PDF")
                }
                dialog.dismiss()
            }
            .show()
    }

    // DITAMBAHKAN: Fungsi terpusat untuk memulai proses ekspor
    private fun exportToFile(type: String) {
        selectedExportType = type
        val fileName: String
        val mimeType: String

        when (type) {
            "XLSX" -> {
                fileName = "histori_monitoring_${System.currentTimeMillis()}.xlsx"
                mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            }
            "PDF" -> {
                fileName = "laporan_monitoring_${System.currentTimeMillis()}.pdf"
                mimeType = "application/pdf"
            }
            else -> { // Default ke CSV
                fileName = "histori_monitoring_${System.currentTimeMillis()}.csv"
                mimeType = "text/csv"
            }
        }

        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            this.type = mimeType
            putExtra(Intent.EXTRA_TITLE, fileName)
        }
        createFileLauncher.launch(intent)
    }

    // DIUBAH: Fungsi ini sekarang memanggil FileExporter
    private fun writeDataToUri(uri: Uri) {
        try {
            when (selectedExportType) {
                "XLSX" -> FileExporter.writeXlsx(requireContext(), historyDataList, uri)
                "PDF" -> FileExporter.writePdf(requireContext(), historyDataList, uri)
                else -> FileExporter.writeCsv(requireContext(), historyDataList, uri)
            }
            Toast.makeText(context, "Data berhasil diekspor!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) { // Tangkap semua jenis exception
            e.printStackTrace()
            Toast.makeText(context, "Gagal mengekspor data: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
