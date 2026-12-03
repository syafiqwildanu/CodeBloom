package com.example.codebloom.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.repository.AuthRepository
import com.example.codebloom.databinding.FragmentPlaceholderBinding

/**
 * Placeholder sementara untuk Screen 06 (Profil Akun).
 * Menyediakan tombol Logout sementara agar Anggota 1 dapat langsung menguji alur Auth & Auto-Login.
 * TODO(Anggota 4): Ganti dengan implementasi lengkap ProfileFragment sesuai PRD Bagian 11.3.
 */
class ProfileFragment : Fragment() {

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
        val authRepository = AuthRepository(requireContext())
        binding.tvPlaceholderTitle.text = "Profil Akun"
        binding.tvPlaceholderSubtitle.text =
            "Halaman Profil, Riwayat Kuis & Toggle Suara akan dikerjakan oleh Anggota 4."
        binding.btnPlaceholderAction.visibility = View.VISIBLE
        binding.btnPlaceholderAction.text = "Keluar dari Akun (Logout)"
        binding.btnPlaceholderAction.setOnClickListener {
            authRepository.logout()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build()
            findNavController().navigate(R.id.loginFragment, null, navOptions)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
