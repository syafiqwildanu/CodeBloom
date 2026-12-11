package com.example.codebloom.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.data.repository.AuthRepository
import com.example.codebloom.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = SessionManager(requireContext())
        val db = AppDatabase.getInstance(requireContext())
        val userId = session.getActiveUserId()

        // Toggle Efek Suara & Getaran (Haptic)
        binding.switchSoundHaptic.isChecked = session.isSoundHapticEnabled()
        binding.switchSoundHaptic.setOnCheckedChangeListener { _, isChecked ->
            session.setSoundHapticEnabled(isChecked)
        }

        // Data profil & Riwayat Kuis Terakhir (offline, tanpa leaderboard)
        viewLifecycleOwner.lifecycleScope.launch {
            val user = db.userDao().findById(userId) ?: return@launch
            val recent = db.historyDao().getRecentHistory(userId).take(5)
            val allHistory = db.historyDao().getAllHistory(userId)

            val totalSolved = allHistory.sumOf { it.correctCount }
            val totalQ = allHistory.sumOf { it.totalQuestions }
            val accuracy = if (totalQ > 0) (totalSolved * 100) / totalQ else 0

            binding.tvAvatar.text = user.fullName.trim().firstOrNull()?.uppercase() ?: "C"
            binding.tvFullName.text = user.fullName
            binding.tvEmail.text = user.email
            binding.tvLevelXp.text = "Level ${1 + user.totalXp / 300} Coder • ${user.totalXp} XP"
            binding.tvStatAccuracy.text = "$accuracy%"
            binding.tvStatSolved.text = "$totalSolved"
            binding.tvStatStreak.text = "${user.streakDays} Hari"

            binding.tvEmptyHistory.visibility = if (recent.isEmpty()) View.VISIBLE else View.GONE
            binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
            binding.rvHistory.adapter = HistoryAdapter(recent)
        }

        // Logout + hapus back stack agar tombol Back tidak kembali ke Beranda
        binding.btnLogout.setOnClickListener {
            AuthRepository(requireContext()).logout()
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