package com.example.codebloom.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.databinding.FragmentVictoryBinding

class VictoryFragment : Fragment() {
    private var _binding: FragmentVictoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVictoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val chapter = requireArguments().getInt("chapterNumber", 1).coerceIn(1, 3)
        val earnedXp = requireArguments().getInt("earnedXp", 500).coerceAtLeast(0)
        val livesLeft = requireArguments().getInt("livesLeft", 3).coerceIn(0, 3)
        val chapterTitle = when (chapter) {
            1 -> "BUNGA MEKAR SEMPURNA!"
            2 -> "ROKET SIAP MELUNCUR!"
            else -> "ROBOT AKTIF SEMPURNA!"
        }

        binding.builderStageView.setStage(chapter, stage = 5)
        binding.cardVictoryHero.setCardBackgroundColor(ContextCompat.getColor(requireContext(), chapterHeroColor(chapter)))
        binding.tvVictoryTitle.text = chapterTitle
        binding.tvVictoryEyebrow.text = "BAB $chapter SELESAI"
        binding.tvBadgePerfect.visibility = if (livesLeft == 3) View.VISIBLE else View.GONE
        binding.tvScoreXp.text = "+$earnedXp XP"
        binding.tvLivesLeft.text = "Nyawa tersisa: $livesLeft/3"

        if (chapter < 3) {
            binding.btnPrimaryAction.text = "Lanjut Bab ${chapter + 1}"
            binding.btnPrimaryAction.setOnClickListener {
                val options = NavOptions.Builder()
                    .setPopUpTo(R.id.quizFragment, true)
                    .build()
                findNavController().navigate(
                    R.id.quizFragment,
                    bundleOf("chapterNumber" to chapter + 1),
                    options
                )
            }
        } else {
            binding.btnPrimaryAction.text = "Kembali ke Peta Materi"
            binding.btnPrimaryAction.setOnClickListener { findNavController().navigate(R.id.chapterMapFragment) }
        }
        binding.btnSecondaryAction.setOnClickListener { findNavController().navigate(R.id.galleryFragment) }
    }

    private fun chapterHeroColor(chapter: Int): Int = when (chapter) {
        1 -> R.color.accent_gold_soft
        2 -> R.color.accent_rocket_soft
        else -> R.color.accent_robot_soft
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
