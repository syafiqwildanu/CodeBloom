package com.example.codebloom.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.codebloom.databinding.FragmentPlaceholderBinding

/**
 * Placeholder sementara untuk Layar Victory (B1-5, B2-5, B3-5).
 * TODO(Anggota 5): Ganti dengan implementasi lengkap VictoryFragment sesuai PRD Bagian 11.4.
 */
class VictoryFragment : Fragment() {

    private var _binding: FragmentPlaceholderBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaceholderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val chapterNumber = arguments?.getInt("chapterNumber", 1) ?: 1
        val earnedXp = arguments?.getInt("earnedXp", 500) ?: 500
        val livesLeft = arguments?.getInt("livesLeft", 3) ?: 3
        binding.tvPlaceholderTitle.text = "Victory Bab $chapterNumber"
        binding.tvPlaceholderSubtitle.text =
            "+$earnedXp XP · Sisa Nyawa: $livesLeft/3\nAkan dikerjakan lengkap oleh Anggota 5."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
