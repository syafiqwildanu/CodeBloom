package com.example.codebloom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.codebloom.databinding.FragmentPlaceholderBinding

/**
 * Placeholder sementara untuk Screen 04 (Peta Materi).
 * TODO(Anggota 4): Ganti dengan implementasi lengkap ChapterMapFragment sesuai PRD Bagian 11.3.
 */
class ChapterMapFragment : Fragment() {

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
        binding.tvPlaceholderTitle.text = "Peta Materi"
        binding.tvPlaceholderSubtitle.text =
            "Bottom Navigation disembunyikan di halaman ini.\nAkan dikerjakan lengkap oleh Anggota 4."
        binding.btnPlaceholderAction.visibility = View.VISIBLE
        binding.btnPlaceholderAction.text = "Kembali ke Beranda"
        binding.btnPlaceholderAction.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
