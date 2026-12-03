package com.example.codebloom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentPlaceholderBinding

/**
 * Placeholder sementara untuk Screen 03 (Beranda).
 * TODO(Anggota 4): Ganti dengan implementasi lengkap HomeFragment sesuai PRD Bagian 11.3.
 */
class HomeFragment : Fragment() {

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
        val userId = SessionManager(requireContext()).getActiveUserId()
        binding.tvPlaceholderTitle.text = "Beranda CodeBloom"
        binding.tvPlaceholderSubtitle.text =
            "Login berhasil! (Active User ID: $userId)\nHalaman Beranda lengkap akan dikerjakan Anggota 4."
        binding.btnPlaceholderAction.visibility = View.VISIBLE
        binding.btnPlaceholderAction.text = "Buka Peta Materi"
        binding.btnPlaceholderAction.setOnClickListener {
            findNavController().navigate(R.id.chapterMapFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
