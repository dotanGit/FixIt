package com.example.fixit.fragments.post.postFeed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.fixit.base.PostUtils
import com.example.fixit.databinding.BottomSheetFilterBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FilterBottomSheet : BottomSheetDialogFragment() {

    interface FilterListener {
        fun onFiltersApplied(
            showOnlyMyPosts: Boolean,
            selectedStatus: String?,
            selectedCategory: String?,
            selectedSort: String
        )
    }

    var listener: FilterListener? = null

    // Current state passed in before showing
    var initialShowOnlyMyPosts: Boolean = false
    var initialSelectedStatus: String? = null
    var initialSelectedCategory: String? = null
    var initialSelectedSort: String = "NEWEST"

    private var binding: BottomSheetFilterBinding? = null

    private val showOptions = listOf("All Posts", "My Posts")
    private val statusOptions = listOf("All", "Waiting", "In Progress", "Resolved", "Closed")
    private val statusValues = listOf(null, "WAITING", "IN_PROGRESS", "RESOLVED", "CLOSED")
    private val categoryOptions = listOf("All") + PostUtils.CATEGORY_LABELS
    private val categoryValues = listOf(null) + PostUtils.CATEGORY_VALUES
    private val sortOptions = listOf("Newest", "Oldest", "Most Commented")
    private val sortValues = listOf("NEWEST", "OLDEST", "MOST_COMMENTED")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = BottomSheetFilterBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDropdowns()
        prefillSelections()
        setupButtons()
    }

    private fun setupDropdowns() {
        binding?.showFilterDropdown?.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, showOptions)
        )
        binding?.statusFilterDropdown?.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)
        )
        binding?.categoryFilterDropdown?.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryOptions)
        )
        binding?.sortFilterDropdown?.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, sortOptions)
        )
    }

    private fun prefillSelections() {
        binding?.showFilterDropdown?.setText(
            if (initialShowOnlyMyPosts) "My Posts" else "All Posts", false
        )
        binding?.statusFilterDropdown?.setText(
            statusOptions[statusValues.indexOf(initialSelectedStatus).takeIf { it >= 0 } ?: 0], false
        )
        binding?.categoryFilterDropdown?.setText(
            categoryOptions[categoryValues.indexOf(initialSelectedCategory).takeIf { it >= 0 } ?: 0], false
        )
        binding?.sortFilterDropdown?.setText(
            sortOptions[sortValues.indexOf(initialSelectedSort).takeIf { it >= 0 } ?: 0], false
        )
    }

    private fun setupButtons() {
        binding?.btnReset?.setOnClickListener {
            binding?.showFilterDropdown?.setText("All Posts", false)
            binding?.statusFilterDropdown?.setText("All", false)
            binding?.categoryFilterDropdown?.setText("All", false)
            binding?.sortFilterDropdown?.setText("Newest", false)
        }

        binding?.btnApply?.setOnClickListener {
            val showOnlyMyPosts = binding?.showFilterDropdown?.text?.toString() == "My Posts"
            val statusIndex = statusOptions.indexOf(binding?.statusFilterDropdown?.text?.toString())
            val selectedStatus = if (statusIndex > 0) statusValues[statusIndex] else null
            val categoryIndex = categoryOptions.indexOf(binding?.categoryFilterDropdown?.text?.toString())
            val selectedCategory = if (categoryIndex > 0) categoryValues[categoryIndex] else null
            val sortIndex = sortOptions.indexOf(binding?.sortFilterDropdown?.text?.toString())
            val selectedSort = if (sortIndex >= 0) sortValues[sortIndex] else "NEWEST"

            listener?.onFiltersApplied(showOnlyMyPosts, selectedStatus, selectedCategory, selectedSort)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
