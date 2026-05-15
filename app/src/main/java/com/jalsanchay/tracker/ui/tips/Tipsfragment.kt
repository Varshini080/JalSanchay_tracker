// app/src/main/java/com/jalsanchay/tracker/ui/tips/TipsFragment.kt
package com.jalsanchay.tracker.ui.tips

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.jalsanchay.tracker.databinding.FragmentTipsBinding
import com.jalsanchay.tracker.databinding.ItemTipBinding

class TipsFragment : Fragment() {

    private var _binding: FragmentTipsBinding? = null
    private val binding get() = _binding!!

    data class Tip(val icon: String, val title: String, val description: String, val category: String)

    private val tips = listOf(
        Tip("🏠", "Maximize Catchment Area",
            "Ensure all roof surfaces are connected to your collection system. Clean gutters monthly to prevent blockages. Every square foot counts — a 1000 sq ft roof can collect 600+ litres per 25mm rain.",
            "Harvesting"),
        Tip("🌿", "First-Flush Diverter",
            "Install a first-flush diverter that discards the initial 10-15mm of rain. This removes bird droppings, dust, and pollutants, resulting in 40-60% cleaner water reaching your tank.",
            "Water Quality"),
        Tip("🔧", "Maintain Your Tank",
            "Cover your storage tank completely to prevent mosquito breeding and algae growth. Clean the tank interior every 6 months. Inspect for cracks after every monsoon season.",
            "Maintenance"),
        Tip("📐", "Know Your Runoff Coefficient",
            "Smooth concrete/tile roofs have 0.90 runoff (most efficient). Rough or corrugated metal: 0.85. Clay tiles: 0.75. A higher coefficient means more water reaches your tank.",
            "Science"),
        Tip("💧", "Groundwater Recharge",
            "If your tank overflows, direct excess water to a recharge pit (4ft deep, filled with gravel and sand). This replenishes your groundwater table and helps your neighbourhood.",
            "Recharge"),
        Tip("🌧️", "Track Every Rainfall Event",
            "Even 5mm of rain is worth logging! Over a monsoon season, these small events add up to thousands of litres. Consistent tracking shows you your true conservation impact.",
            "Tracking"),
        Tip("🚿", "Use Harvested Water Wisely",
            "Prioritize harvested water for garden irrigation, toilet flushing, and floor cleaning — these account for 40-50% of household water use. This extends your potable water supply significantly.",
            "Usage"),
        Tip("🌡️", "Monsoon Preparedness",
            "Before the monsoon, clean all roof surfaces, repair gutter joints, and check tank inlet filters. Being ready on Day 1 of monsoon can add weeks' worth of harvest over the season.",
            "Harvesting"),
        Tip("📊", "Understand Your Data",
            "A 500 sq ft roof with 0.85 runoff needs only 24mm of rain to fill a 500L tank. Knowing this helps you plan when to start using stored water vs. waiting for refills.",
            "Science"),
        Tip("🤝", "Community Impact",
            "If your building has a collective roof of 5,000 sq ft and gets 600mm annual rain, you could collectively harvest 2.37 lakh litres per year — enough for 5 families all year!",
            "Impact")
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTipsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TipsAdapter(tips)
        binding.rvTips.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTips.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class TipsAdapter(private val tips: List<TipsFragment.Tip>) :
    androidx.recyclerview.widget.RecyclerView.Adapter<TipsAdapter.TipViewHolder>() {

    inner class TipViewHolder(val binding: ItemTipBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        val binding = ItemTipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TipViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) {
        val tip = tips[position]
        holder.binding.tvIcon.text = tip.icon
        holder.binding.tvTipTitle.text = tip.title
        holder.binding.tvTipDesc.text = tip.description
        holder.binding.tvCategory.text = tip.category

        // Toggle expand/collapse
        holder.binding.root.setOnClickListener {
            val isExpanded = holder.binding.tvTipDesc.visibility == View.VISIBLE
            holder.binding.tvTipDesc.visibility = if (isExpanded) View.GONE else View.VISIBLE
            holder.binding.ivChevron.rotation = if (isExpanded) 0f else 180f
        }
    }

    override fun getItemCount() = tips.size
}