package com.example.ozonmonitoring.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.model.MonitoringData
import com.example.ozonmonitoring.databinding.ItemHistoryBinding
import com.example.ozonmonitoring.utils.DateUtils

class HistoryAdapter : ListAdapter<MonitoringData, HistoryAdapter.HistoryViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val currentItem = getItem(position)
        holder.bind(currentItem)
    }

    class HistoryViewHolder(private val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(data: MonitoringData) {
            val context = binding.root.context

            // Format Timestamp
            val timestampLong = data.timestampRaw as? Long ?: 0L
            binding.textViewTimestamp.text = DateUtils.formatTimestamp(timestampLong)

            // Set nilai-nilai data dengan format
            binding.valueSuhu.text = data.suhuValue?.let { context.getString(R.string.suhu_value, it) } ?: "N/A"
            binding.valuePh.text = data.phValue?.toString() ?: "N/A"
            binding.valueDo.text = data.doValue?.let { context.getString(R.string.do_value, it) } ?: "N/A"
            binding.valueVolt.text = data.voltValue?.let { "%.3f V".format(it) } ?: "N/A"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<MonitoringData>() {
        override fun areItemsTheSame(oldItem: MonitoringData, newItem: MonitoringData): Boolean {
            return oldItem.timestampRaw == newItem.timestampRaw
        }

        override fun areContentsTheSame(oldItem: MonitoringData, newItem: MonitoringData): Boolean {
            return oldItem == newItem
        }
    }
}