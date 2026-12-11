package com.example.codebloom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = AppDatabase.getInstance(requireContext())
        val userId = SessionManager(requireContext()).getActiveUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            val user = db.userDao().findById(userId) ?: return@launch
            val chapters = db.progressDao().getProgressByUser(userId)
            val histories = db.historyDao().getAllHistory(userId)
            if (chapters.isEmpty()) return@launch

            val level = 1 + (user.totalXp / 300)
            val completed = chapters.count { it.isCompleted }
            val totalCorrect = histories.sumOf { it.correctCount }
            val totalQ = histories.sumOf { it.totalQuestions }
            val accuracy = if (totalQ > 0) (totalCorrect * 100) / totalQ else 0
            val activeChapter = chapters.firstOrNull { it.isUnlocked && !it.isCompleted } ?: chapters.last()
            val stage = if (activeChapter.isCompleted) 5 else activeChapter.highestStage.coerceIn(1, 5)

            binding.tvGreeting.text = "Halo, ${user.fullName.substringBefore(" ")}!"
            binding.tvSubGreeting.text = "Level $level Coder • ${user.totalXp} XP"
            binding.tvStreak.text = "${user.streakDays} Hari"
            binding.tvAccuracy.text = "$accuracy%"
            binding.tvTotalXp.text = "${user.totalXp}"
            binding.tvCollectionCount.text = "$completed/3"

            binding.tvActiveChapterTitle.text = when (activeChapter.chapterNumber) {
                1 -> "Dasar Pemrograman Kotlin"
                2 -> "Kondisi & Perulangan"
                else -> "OOP & Dasar Android"
            }
            binding.tvActiveStage.text = "Tahap $stage/5"
            binding.progressActive.progress = stage

            // Status 3 kartu tema cepat
            val byChapter = chapters.associateBy { it.chapterNumber }
            binding.tvThemeBungaStatus.text = themeStatus(byChapter[1], activeChapter.chapterNumber == 1)
            binding.tvThemeRoketStatus.text = themeStatus(byChapter[2], activeChapter.chapterNumber == 2)
            binding.tvThemeRobotStatus.text = themeStatus(byChapter[3], activeChapter.chapterNumber == 3)

            binding.btnContinueQuiz.setOnClickListener {
                findNavController().navigate(
                    R.id.quizFragment,
                    bundleOf("chapterNumber" to activeChapter.chapterNumber)
                )
            }
            binding.btnOpenChapterMap.setOnClickListener {
                findNavController().navigate(R.id.chapterMapFragment)
            }
            // Kartu tema cepat -> Peta Materi (di sana status terkunci/terbuka dicek)
            val openMap = View.OnClickListener { findNavController().navigate(R.id.chapterMapFragment) }
            binding.cardThemeBunga.setOnClickListener(openMap)
            binding.cardThemeRoket.setOnClickListener(openMap)
            binding.cardThemeRobot.setOnClickListener(openMap)
        }
    }

    private fun themeStatus(progress: ChapterProgressEntity?, isActive: Boolean): String = when {
        progress == null || !progress.isUnlocked -> "Terkunci"
        progress.isCompleted -> "Selesai"
        isActive -> "Aktif"
        else -> "Terbuka"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}