package com.example.codebloom.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.codebloom.databinding.FragmentPlaceholderBinding

/**
 * Placeholder sementara untuk Screen 05 (Galeri Koleksi).
 * TODO(Anggota 6): Ganti dengan implementasi lengkap GalleryFragment sesuai PRD Bagian 11.5.
 */
class GalleryFragment : Fragment() {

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
        binding.tvPlaceholderTitle.text = "Galeri Koleksi"
        binding.tvPlaceholderSubtitle.text =
            "Halaman Galeri Koleksi & Filter Chip akan dikerjakan oleh Anggota 6."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
