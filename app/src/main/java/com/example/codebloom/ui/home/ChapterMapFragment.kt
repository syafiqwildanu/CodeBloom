package com.example.codebloom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentChapterMapBinding
import kotlinx.coroutines.launch

class ChapterMapFragment : Fragment() {
    private var _binding: FragmentChapterMapBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChapterMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        val db = AppDatabase.getInstance(requireContext())
        val userId = SessionManager(requireContext()).getActiveUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            val map = db.progressDao().getProgressByUser(userId).associateBy { it.chapterNumber }

            fun bindChapterCard(card: View, statusView: TextView, progressView: TextView, chapterNumber: Int) {
                val progress = map[chapterNumber]
                val unlocked = progress?.isUnlocked == true
                val completed = progress?.isCompleted == true
                val stage = if (completed) 5 else (progress?.highestStage ?: 1).coerceIn(1, 5)

                card.alpha = if (unlocked) 1f else 0.55f
                progressView.text = "Tahap $stage/5"
                statusView.text = when {
                    !unlocked -> "🔒 TERKUNCI"
                    completed -> "SELESAI"
                    chapterNumber == 1 || stage > 1 -> "LANJUTKAN"
                    else -> "MULAI"
                }

                card.setOnClickListener {
                    if (unlocked) {
                        findNavController().navigate(
                            R.id.quizFragment,
                            bundleOf("chapterNumber" to chapterNumber)
                        )
                    } else {
                        Snackbar.make(
                            binding.root,
                            "Selesaikan Bab ${chapterNumber - 1} terlebih dahulu!",
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            bindChapterCard(binding.cardBab1, binding.tvStatusBab1, binding.tvProgressBab1, 1)
            bindChapterCard(binding.cardBab2, binding.tvStatusBab2, binding.tvProgressBab2, 2)
            bindChapterCard(binding.cardBab3, binding.tvStatusBab3, binding.tvProgressBab3, 3)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}