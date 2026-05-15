// app/src/main/java/com/jalsanchay/tracker/ui/setup/SetupFragment.kt
package com.jalsanchay.tracker.ui.setup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.jalsanchay.tracker.MainActivity
import com.jalsanchay.tracker.R
import com.jalsanchay.tracker.databinding.FragmentSetupBinding
import com.jalsanchay.tracker.viewmodel.MainViewModel

class SetupFragment : Fragment() {

    private var _binding: FragmentSetupBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (requireActivity() as MainActivity).viewModel

        // Populate runoff coefficient dropdown
        val roofTypes = listOf(
            "Concrete/Tile Roof — 0.90",
            "Metal/GI Sheet — 0.85",
            "Clay Tile — 0.75",
            "Asbestos — 0.80",
            "Thatched Roof — 0.60"
        )
        val runoffValues = listOf(0.90, 0.85, 0.75, 0.80, 0.60)

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, roofTypes)
        binding.spinnerRoofType.setAdapter(adapter)
        binding.spinnerRoofType.setText(roofTypes[1], false)

        binding.btnGetStarted.setOnClickListener {
            val roofText = binding.etRoofArea.text.toString().trim()
            val tankText = binding.etTankCapacity.text.toString().trim()

            if (roofText.isEmpty()) {
                binding.tilRoofArea.error = "Please enter your roof area"
                return@setOnClickListener
            }
            if (tankText.isEmpty()) {
                binding.tilTankCapacity.error = "Please enter tank capacity"
                return@setOnClickListener
            }

            val roofArea = roofText.toDoubleOrNull()
            val tankCap = tankText.toDoubleOrNull()

            if (roofArea == null || roofArea <= 0) {
                binding.tilRoofArea.error = "Enter a valid positive number"
                return@setOnClickListener
            }
            if (tankCap == null || tankCap <= 0) {
                binding.tilTankCapacity.error = "Enter a valid positive number"
                return@setOnClickListener
            }

            // Get selected runoff coefficient
            val selectedIndex = roofTypes.indexOf(binding.spinnerRoofType.text.toString())
            val runoff = if (selectedIndex >= 0) runoffValues[selectedIndex] else 0.85

            viewModel.roofAreaSqFt = roofArea
            viewModel.tankCapacityLiters = tankCap
            viewModel.runoffCoefficient = runoff
            viewModel.isSetupDone = true

            findNavController().navigate(R.id.action_setup_to_dashboard)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}