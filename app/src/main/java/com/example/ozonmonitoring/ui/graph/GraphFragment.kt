package com.example.ozonmonitoring.ui.graph

import android.os.Bundle
import android.view.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.databinding.FragmentGraphBinding
import com.example.ozonmonitoring.utils.DateUtils
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.datepicker.MaterialDatePicker
import java.util.Calendar

class GraphFragment : Fragment() {

    private var _binding: FragmentGraphBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: GraphViewModel
    private var historyData: List<MonitoringData> = emptyList()

    // DITAMBAHKAN KEMBALI: Opsi untuk Turbidity
    private var selectedDataType: DataType = DataType.SUHU
    private enum class DataType { SUHU, PH, DO, TURBIDITY, VOLT }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGraphBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[GraphViewModel::class.java]
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupChart()
        setupButtons()

        viewModel.filteredHistoryData.observe(viewLifecycleOwner) { data ->
            this.historyData = data
            updateChart(selectedDataType)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.history_graph_menu, menu)
        menu.findItem(R.id.action_export).isVisible = false
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter_date -> {
                showDateRangePicker()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupButtons() {
        binding.chipSuhu.isChecked = true
        binding.chipGroupDataType.setOnCheckedChangeListener { _, checkedId ->
            selectedDataType = when (checkedId) {
                R.id.chipSuhu -> DataType.SUHU
                R.id.chipPh -> DataType.PH
                R.id.chipDo -> DataType.DO
                R.id.chipTurbidity -> DataType.TURBIDITY // DITAMBAHKAN KEMBALI
                R.id.chipVolt -> DataType.VOLT
                else -> DataType.SUHU
            }
            updateChart(selectedDataType)
        }
    }

    private fun setupChart() {
        // ... (Kode setupChart Anda tidak perlu diubah)
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            legend.isEnabled = true
            legend.textColor = ContextCompat.getColor(requireContext(), R.color.md_theme_onSurface)
            isAutoScaleMinMaxEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                labelRotationAngle = -45f
                textColor = ContextCompat.getColor(requireContext(), R.color.md_theme_onSurfaceVariant)
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        val index = value.toInt()
                        if (index >= 0 && index < historyData.size) {
                            val timestampLong = historyData[index].timestampRaw as? Long ?: 0L
                            return DateUtils.formatTimestamp(timestampLong, "HH:mm")
                        }
                        return ""
                    }
                }
            }
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = ContextCompat.getColor(requireContext(), R.color.md_theme_surfaceVariant)
                textColor = ContextCompat.getColor(requireContext(), R.color.md_theme_onSurfaceVariant)
            }
            axisRight.isEnabled = false
        }
    }

    private fun updateChart(dataType: DataType) {
        if (historyData.isEmpty()) {
            binding.lineChart.clear()
            binding.lineChart.invalidate()
            updateSummaryCards(dataType)
            return
        }

        val entries = ArrayList<Entry>()
        var label = ""
        var colorRes = 0

        when (dataType) {
            DataType.SUHU -> {
                label = "Suhu (°C)"
                colorRes = R.color.md_theme_error
                binding.textViewGraphTitle.text = "Grafik Data Suhu"
                historyData.forEachIndexed { index, item ->
                    item.suhuValue?.let { entries.add(Entry(index.toFloat(), it)) }
                }
            }
            DataType.PH -> {
                label = "pH"
                colorRes = R.color.md_theme_primary
                binding.textViewGraphTitle.text = "Grafik Data pH"
                historyData.forEachIndexed { index, item ->
                    item.phValue?.let { entries.add(Entry(index.toFloat(), it)) }
                }
            }
            DataType.DO -> {
                label = "DO (mg/L)"
                colorRes = R.color.status_good
                binding.textViewGraphTitle.text = "Grafik Data DO"
                historyData.forEachIndexed { index, item ->
                    item.doValue?.let { entries.add(Entry(index.toFloat(), it)) }
                }
            }
            // DITAMBAHKAN KEMBALI
            DataType.TURBIDITY -> {
                label = "Turbidity (NTU)"
                colorRes = R.color.md_theme_secondary // Anda bisa pilih warna lain
                binding.textViewGraphTitle.text = "Grafik Data Turbidity"
                historyData.forEachIndexed { index, item ->
                    item.ntuValue?.let { entries.add(Entry(index.toFloat(), it)) }
                }
            }
            DataType.VOLT -> {
                label = "Tegangan (V)"
                colorRes = R.color.md_theme_tertiary
                binding.textViewGraphTitle.text = "Grafik Data Tegangan"
                historyData.forEachIndexed { index, item ->
                    item.voltValue?.let { entries.add(Entry(index.toFloat(), it)) }
                }
            }
        }

        val dataSet = LineDataSet(entries, label)
        // ... (sisa kode dataset dan lineData tidak berubah)
        val chartColor = ContextCompat.getColor(requireContext(), colorRes)
        dataSet.color = chartColor
        dataSet.lineWidth = 2.5f
        dataSet.setDrawValues(false)
        dataSet.setDrawCircles(true)
        dataSet.setDrawCircleHole(false)
        dataSet.setCircleColor(chartColor)
        dataSet.circleRadius = 4f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawFilled(true)
        dataSet.fillDrawable = ContextCompat.getDrawable(requireContext(), R.drawable.chart_gradient)

        val lineData = LineData(dataSet)
        binding.lineChart.data = lineData

        val marker = MyMarkerView(requireContext(), R.layout.marker_view, historyData)
        binding.lineChart.marker = marker

        binding.lineChart.setVisibleXRangeMaximum(15f)
        binding.lineChart.moveViewToX(entries.size.toFloat())
        binding.lineChart.invalidate()

        updateSummaryCards(dataType)
    }

    private fun showDateRangePicker() {
        // ... (Kode ini tidak perlu diubah)
        val datePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Pilih Rentang Tanggal")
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
        }
        datePicker.show(childFragmentManager, "DATE_PICKER_GRAPH")
    }

    private fun updateSummaryCards(dataType: DataType) {
        val values = historyData.mapNotNull {
            when (dataType) {
                DataType.SUHU -> it.suhuValue
                DataType.PH -> it.phValue
                DataType.DO -> it.doValue
                DataType.TURBIDITY -> it.ntuValue // DITAMBAHKAN KEMBALI
                DataType.VOLT -> it.voltValue
            }
        }

        val unit = when (dataType) {
            DataType.SUHU -> "°C"
            DataType.PH -> ""
            DataType.DO -> " mg/L"
            DataType.TURBIDITY -> " NTU" // DITAMBAHKAN KEMBALI
            DataType.VOLT -> " V"
        }

        if (values.isNotEmpty()) {
            val average = values.average().toFloat()
            val max = values.maxOrNull() ?: 0f
            val min = values.minOrNull() ?: 0f

            binding.textViewAverage.text = "${"%.2f".format(average)}$unit"
            binding.textViewMaxValue.text = "${"%.2f".format(max)}$unit"
            binding.textViewMinValue.text = "${"%.2f".format(min)}$unit"
        } else {
            binding.textViewAverage.text = "N/A"
            binding.textViewMaxValue.text = "N/A"
            binding.textViewMinValue.text = "N/A"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}