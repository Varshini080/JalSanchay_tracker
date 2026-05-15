// app/src/main/java/com/jalsanchay/tracker/ui/entry/DataEntryFragment.kt
package com.jalsanchay.tracker.ui.entry

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.jalsanchay.tracker.MainActivity
import com.jalsanchay.tracker.R
import com.jalsanchay.tracker.databinding.FragmentDataEntryBinding
import com.jalsanchay.tracker.viewmodel.MainViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class DataEntryFragment : Fragment() {

    private var _binding: FragmentDataEntryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel
    private var selectedDate: LocalDate = LocalDate.now()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDataEntryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (requireActivity() as MainActivity).viewModel

        // Date picker
        updateDateDisplay()
        binding.btnPickDate.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Rainfall Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()
            picker.addOnPositiveButtonClickListener { millis ->
                selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                updateDateDisplay()
            }
            picker.show(parentFragmentManager, "datePicker")
        }

        // Live calculation preview
        binding.etRainfallMm.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val text = s?.toString()?.trim()
                val mm = text?.toDoubleOrNull()
                if (mm != null && mm > 0) {
                    val liters = viewModel.calculateLiters(mm)
                    binding.tvPreviewLiters.text = "≈ ${viewModel.formatLiters(liters)} will be harvested"
                    binding.tvPreviewLiters.visibility = View.VISIBLE
                    binding.cardPreview.visibility = View.VISIBLE
                    val days = viewModel.calculateHouseholdDays(liters)
                    binding.tvPreviewDays.text = "≈ %.1f household days".format(days)
                } else {
                    binding.cardPreview.visibility = View.GONE
                }
            }
        })

        binding.btnSave.setOnClickListener {
            saveEntry()
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun updateDateDisplay() {
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
        binding.tvSelectedDate.text = selectedDate.format(formatter)
    }

    private fun saveEntry() {
        val rainfallText = binding.etRainfallMm.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        if (rainfallText.isEmpty()) {
            binding.tilRainfall.error = "Please enter rainfall in mm"
            return
        }

        val rainfallMm = rainfallText.toDoubleOrNull()
        if (rainfallMm == null || rainfallMm < 0) {
            binding.tilRainfall.error = "Please enter a valid positive number"
            return
        }
        if (rainfallMm > 500) {
            binding.tilRainfall.error = "Rainfall seems too high (max 500mm). Please verify."
            return
        }

        binding.tilRainfall.error = null

        viewModel.saveEntry(rainfallMm, selectedDate, notes)

        Snackbar.make(requireView(), "✅ Entry saved successfully!", Snackbar.LENGTH_SHORT).show()

        // Navigate back to dashboard
        findNavController().navigate(R.id.action_entry_to_dashboard)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}