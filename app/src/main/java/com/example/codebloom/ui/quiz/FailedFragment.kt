package com.example.codebloom.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.codebloom.databinding.FragmentPlaceholderBinding

/**
 * Placeholder sementara untuk Layar Gagal (B1-X, B2-X, B3-X).
 * TODO(Anggota 5): Ganti dengan implementasi lengkap FailedFragment sesuai PRD Bagian 11.4.
 */
class FailedFragment : Fragment() {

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
        binding.tvPlaceholderTitle.text = "Evaluasi Gagal Bab $chapterNumber"
        binding.tvPlaceholderSubtitle.text =
            "Layar Evaluasi & Pembahasan akan dikerjakan lengkap oleh Anggota 5."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
