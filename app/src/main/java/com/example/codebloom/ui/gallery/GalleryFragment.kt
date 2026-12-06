package com.example.codebloom.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentGalleryBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!
    private var allItems: List<ChapterProgressEntity> = emptyList()
    private var selectedFilter = FILTER_ALL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvGallery.layoutManager = LinearLayoutManager(requireContext())
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedFilter = when (checkedIds.firstOrNull()) {
                R.id.chipCompleted -> FILTER_COMPLETED
                R.id.chipInProgress -> FILTER_PROGRESS
                R.id.chipLocked -> FILTER_LOCKED
                else -> FILTER_ALL
            }
            renderItems()
        }
        loadCollection()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadCollection()
    }

    private fun loadCollection() {
        val userId = SessionManager(requireContext()).getActiveUserId()
        if (userId < 0) {
            allItems = emptyList()
            renderItems()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            allItems = AppDatabase.getInstance(requireContext()).progressDao().getProgressByUser(userId)
            renderItems()
        }
    }

    private fun renderItems() {
        val currentBinding = _binding ?: return
        val filtered = when (selectedFilter) {
            FILTER_COMPLETED -> allItems.filter { it.isCompleted }
            FILTER_PROGRESS -> allItems.filter { it.isUnlocked && !it.isCompleted }
            FILTER_LOCKED -> allItems.filter { !it.isUnlocked }
            else -> allItems
        }
        val completed = allItems.count { it.isCompleted }
        val perfect = allItems.count { it.isPerfect }
        currentBinding.tvGallerySummary.text = getString(R.string.gallery_summary, completed, perfect)
        currentBinding.tvEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        currentBinding.rvGallery.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
        currentBinding.rvGallery.adapter = GalleryAdapter(filtered) { item -> openItem(item) }
    }

    private fun openItem(item: ChapterProgressEntity) {
        if (item.isUnlocked) {
            findNavController().navigate(
                R.id.quizFragment,
                bundleOf("chapterNumber" to item.chapterNumber)
            )
        } else {
            Snackbar.make(
                binding.root,
                getString(R.string.gallery_locked_message, item.chapterNumber - 1),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val FILTER_ALL = "ALL"
        const val FILTER_COMPLETED = "COMPLETED"
        const val FILTER_PROGRESS = "PROGRESS"
        const val FILTER_LOCKED = "LOCKED"
    }
}
