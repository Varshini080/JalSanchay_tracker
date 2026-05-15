// app/src/main/java/com/jalsanchay/tracker/ui/report/MonthlyReportFragment.kt
package com.jalsanchay.tracker.ui.report

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.jalsanchay.tracker.MainActivity
import com.jalsanchay.tracker.R
import com.jalsanchay.tracker.data.MonthlyTotal
import com.jalsanchay.tracker.data.RainfallEntry
import com.jalsanchay.tracker.databinding.FragmentMonthlyReportBinding
import com.jalsanchay.tracker.viewmodel.MainViewModel

class MonthlyReportFragment : Fragment() {

    private var _binding: FragmentMonthlyReportBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel
    private lateinit var entryAdapter: EntryListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMonthlyReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (requireActivity() as MainActivity).viewModel

        setupRecyclerView()
        setupChart()

        // Observe monthly totals for chart
        viewModel.monthlyTotals.observe(viewLifecycleOwner) { totals ->
            updateChart(totals)
        }

        // Current month entries for list
        viewModel.getEntriesForCurrentMonth().observe(viewLifecycleOwner) { entries ->
            entryAdapter.submitList(entries)
            if (entries.isEmpty()) {
                binding.tvNoEntries.visibility = View.VISIBLE
                binding.rvEntries.visibility = View.GONE
            } else {
                binding.tvNoEntries.visibility = View.GONE
                binding.rvEntries.visibility = View.VISIBLE
            }
        }

        // Current month total
        viewModel.getCurrentMonthTotal().observe(viewLifecycleOwner) { total ->
            val liters = total ?: 0.0
            binding.tvCurrentMonthTotal.text = viewModel.formatLiters(liters)
            val days = viewModel.calculateHouseholdDays(liters)
            binding.tvCurrentMonthDays.text = "= %.1f household days this month".format(days)
        }

        // All time total
        viewModel.totalLiters.observe(viewLifecycleOwner) { total ->
            binding.tvAllTimeTotal.text = viewModel.formatLiters(total ?: 0.0)
        }
    }

    private fun setupRecyclerView() {
        entryAdapter = EntryListAdapter(
            onDelete = { entry -> viewModel.deleteEntry(entry) }
        )
        binding.rvEntries.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = entryAdapter
        }
    }

    private fun setupChart() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setScaleEnabled(false)
            setPinchZoom(false)
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = Color.parseColor("#64B5F6")
                granularity = 1f
            }
            axisLeft.apply {
                textColor = Color.parseColor("#64B5F6")
                setDrawGridLines(true)
                gridColor = Color.parseColor("#1A64B5F6")
            }
            axisRight.isEnabled = false
            animateY(1000)
        }
    }

    private fun updateChart(totals: List<MonthlyTotal>) {
        if (totals.isEmpty()) return

        val entries = totals.reversed().mapIndexed { index, monthly ->
            BarEntry(index.toFloat(), monthly.total.toFloat())
        }

        val labels = totals.reversed().map { total ->
            val parts = total.month.split("-")
            if (parts.size == 2) {
                val monthNum = parts[1].toIntOrNull() ?: 1
                val monthNames = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
                monthNames.getOrElse(monthNum - 1) { total.month }
            } else total.month
        }

        val dataSet = BarDataSet(entries, "Monthly Harvest (L)").apply {
            color = Color.parseColor("#2196F3")
            valueTextColor = Color.parseColor("#64B5F6")
            valueTextSize = 10f
        }

        binding.barChart.data = BarData(dataSet)
        binding.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.barChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// ──── Adapter ────

class EntryListAdapter(
    private val onDelete: (RainfallEntry) -> Unit
) : androidx.recyclerview.widget.ListAdapter<RainfallEntry, EntryListAdapter.ViewHolder>(
    object : androidx.recyclerview.widget.DiffUtil.ItemCallback<RainfallEntry>() {
        override fun areItemsTheSame(a: RainfallEntry, b: RainfallEntry) = a.id == b.id
        override fun areContentsTheSame(a: RainfallEntry, b: RainfallEntry) = a == b
    }
) {
    inner class ViewHolder(val binding: com.jalsanchay.tracker.databinding.ItemEntryBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = com.jalsanchay.tracker.databinding.ItemEntryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = getItem(position)
        holder.binding.tvDate.text = entry.date
        holder.binding.tvRainfall.text = "%.1f mm".format(entry.rainfallMm)
        holder.binding.tvLiters.text = "→ %.1f L".format(entry.litersHarvested)
        if (entry.notes.isNotEmpty()) {
            holder.binding.tvNotes.text = entry.notes
            holder.binding.tvNotes.visibility = View.VISIBLE
        } else {
            holder.binding.tvNotes.visibility = View.GONE
        }
        holder.binding.btnDelete.setOnClickListener { onDelete(entry) }
    }
}