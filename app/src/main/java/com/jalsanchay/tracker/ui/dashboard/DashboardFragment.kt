// app/src/main/java/com/jalsanchay/tracker/ui/dashboard/DashboardFragment.kt
package com.jalsanchay.tracker.ui.dashboard

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.jalsanchay.tracker.MainActivity
import com.jalsanchay.tracker.R
import com.jalsanchay.tracker.databinding.FragmentDashboardBinding
import com.jalsanchay.tracker.viewmodel.MainViewModel

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (requireActivity() as MainActivity).viewModel

        // Total liters observer
        viewModel.totalLiters.observe(viewLifecycleOwner) { total ->
            val liters = total ?: 0.0
            binding.tvTotalSaved.text = viewModel.formatLiters(liters)
            val fillPercent = viewModel.calculateTankFillPercent(liters)
            animateTankFill(fillPercent)
            binding.tvTankPercent.text = "$fillPercent%"

            val days = viewModel.calculateHouseholdDays(liters)
            binding.tvHouseholdDays.text = "%.1f days".format(days)
            binding.tvImpactDetail.text = "Enough for a family of 4 for %.1f days".format(days)
        }

        // Monthly total
        viewModel.getCurrentMonthTotal().observe(viewLifecycleOwner) { monthly ->
            val liters = monthly ?: 0.0
            binding.tvMonthlyTotal.text = viewModel.formatLiters(liters)
        }

        // Entry count
        viewModel.entryCount.observe(viewLifecycleOwner) { count ->
            binding.tvEntryCount.text = "$count sessions logged"
        }

        // Setup info
        binding.tvRoofArea.text = "%.0f sq ft".format(viewModel.roofAreaSqFt)
        binding.tvTankCapacity.text = "%.0f L".format(viewModel.tankCapacityLiters)
        binding.tvRunoffCoeff.text = "%.2f".format(viewModel.runoffCoefficient)

        binding.fabAddEntry.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_entry)
        }

        binding.btnEditSetup.setOnClickListener {
            viewModel.isSetupDone = false
            findNavController().navigate(R.id.action_dashboard_to_setup)
        }
    }

    private fun animateTankFill(targetPercent: Int) {
        val animator = ValueAnimator.ofInt(0, targetPercent)
        animator.duration = 1500
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { anim ->
            val value = anim.animatedValue as Int
            binding.waterTankView.progress = value
            binding.tvTankFillAnim.text = "$value%"
        }
        animator.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}