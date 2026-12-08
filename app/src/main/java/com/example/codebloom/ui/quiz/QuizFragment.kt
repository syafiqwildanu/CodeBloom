package com.example.codebloom.ui.quiz

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.codebloom.R
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.data.repository.QuizRepository
import com.example.codebloom.databinding.FragmentQuizBinding
import com.example.codebloom.utils.SoundHapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuizFragment : Fragment() {
    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuizViewModel by viewModels()
    private var soundHaptic: SoundHapticHelper? = null
    private var resultNavigationStarted = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        soundHaptic = SoundHapticHelper(requireContext())
        val chapter = requireArguments().getInt("chapterNumber", 1).coerceIn(1, 3)
        if (viewModel.uiState.value.questions.isEmpty()) {
            viewLifecycleOwner.lifecycleScope.launch {
                val questions = withContext(Dispatchers.IO) {
                    runCatching { QuizRepository(requireContext().applicationContext).loadQuestionsByChapter(chapter) }
                        .getOrDefault(emptyList())
                }
                if (_binding != null) viewModel.startChapter(chapter, questions)
            }
        }

        binding.btnBack.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Keluar dari kuis?")
                .setMessage("Sesi ini akan berakhir dan hasilnya tidak disimpan.")
                .setNegativeButton("Lanjut kuis", null)
                .setPositiveButton("Keluar") { _, _ ->
                    findNavController().navigate(
                        R.id.chapterMapFragment,
                        null,
                        androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, false)
                            .build()
                    )
                }
                .show()
        }
        optionButtons().forEachIndexed { index, button ->
            button.setOnClickListener { onOptionClicked(index) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::renderState)
            }
        }
    }

    private fun renderState(state: QuizUiState) {
        val b = _binding ?: return
        val question = state.currentQuestion
        if (question == null) {
            b.tvFeedback.text = "Soal untuk bab ini belum tersedia. Kembali ke peta materi dan coba lagi nanti."
            optionButtons().forEach { it.isEnabled = false }
            return
        }

        val total = state.questions.size
        b.tvHeaderTitle.text = "Bab ${state.chapterNumber} • Soal ${state.currentIndex + 1} / $total"
        b.tvXp.text = "${state.earnedXp} XP"
        b.tvLives.text = "❤️".repeat(state.lives) + "♡".repeat(3 - state.lives)
        b.tvTopicBadge.text = question.topicBadge
        b.tvCodeSnippet.text = question.codeSnippet
        b.tvCodeSnippet.typeface = Typeface.MONOSPACE
        b.tvQuestion.text = question.question
        b.builderStageView.setStage(state.chapterNumber, state.currentStage, isFailed = state.status == QuizStatus.FAILED)
        b.tvStageStatus.text = when {
            state.status == QuizStatus.FAILED -> "Rakitan berhenti di Tahap ${state.currentStage}/5"
            state.isLastCorrect == true -> "✓ Benar! Objek bertambah satu bagian"
            state.isLastCorrect == false -> "Jawaban benar ditandai hijau. Coba soal ini lagi."
            else -> "Tahap ${state.currentStage}/5 • Rakit objek sambil menjawab"
        }
        b.tvStageNext.text = when {
            state.currentStage >= 5 -> "Final: rakitan sempurna!"
            else -> "Berikutnya: Tahap ${state.currentStage + 1}"
        }
        b.tvFooterReminder.text = "Pilih jawaban yang benar untuk merakit bagian berikutnya • Salah 3x = Rusak!"

        val letters = listOf("A", "B", "C", "D")
        optionButtons().forEachIndexed { index, button ->
            button.text = "${letters[index]}   ${question.options.getOrElse(index) { "" }}"
            val color = when {
                state.lastSelectedIndex == index && state.isLastCorrect == true -> R.color.brand_mint_soft
                state.isLastCorrect == false && index == question.correctIndex -> R.color.brand_mint_soft
                state.lastSelectedIndex == index && state.isLastCorrect == false -> R.color.status_danger_soft
                else -> R.color.surface_card
            }
            button.backgroundTintList = ContextCompat.getColorStateList(requireContext(), color)
            button.strokeColor = ContextCompat.getColorStateList(
                requireContext(),
                when (color) {
                    R.color.brand_mint_soft -> R.color.brand_leaf_green
                    R.color.status_danger_soft -> R.color.status_collapse_red
                    else -> R.color.surface_border
                }
            )
            button.isEnabled = !state.isAnswering && state.status == QuizStatus.PLAYING
        }
        b.tvFeedback.text = when {
            state.status == QuizStatus.FAILED -> "Nyawa habis · membuka evaluasi…"
            state.isLastCorrect == true -> "+100 XP"
            state.isLastCorrect == false -> "Nyawa tersisa ${state.lives}/3"
            else -> ""
        }
    }

    private fun optionButtons() = listOf(binding.btnOptionA, binding.btnOptionB, binding.btnOptionC, binding.btnOptionD)

    private fun onOptionClicked(selectedIndex: Int) {
        val isCorrect = viewModel.submitAnswer(selectedIndex) ?: return
        if (isCorrect) soundHaptic?.playCorrect() else {
            soundHaptic?.playWrong()
            binding.builderStageView.playShakeAnimation()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val state = viewModel.uiState.value
            if (isCorrect) {
                delay(750)
                viewModel.proceedAfterCorrect()
                val updated = viewModel.uiState.value
                if (updated.status == QuizStatus.VICTORY) {
                    soundHaptic?.playVictory()
                    saveResultOnce(updated)
                    if (!resultNavigationStarted && _binding != null) {
                        resultNavigationStarted = true
                        findNavController().navigate(
                            R.id.victoryFragment,
                            bundleOf(
                                "chapterNumber" to updated.chapterNumber,
                                "earnedXp" to updated.earnedXp,
                                "livesLeft" to updated.lives
                            )
                        )
                    }
                }
            } else if (state.status == QuizStatus.FAILED) {
                soundHaptic?.playCollapse()
                delay(800)
                saveResultOnce(viewModel.uiState.value)
                val failed = viewModel.uiState.value
                val question = failed.currentQuestion
                if (!resultNavigationStarted && question != null && _binding != null) {
                    resultNavigationStarted = true
                    findNavController().navigate(
                        R.id.failedFragment,
                        bundleOf(
                            "chapterNumber" to failed.chapterNumber,
                            "lastQuestionJson" to com.google.gson.Gson().toJson(question),
                            "selectedIndex" to selectedIndex
                        )
                    )
                }
            } else {
                delay(850)
                viewModel.clearWrongFeedback()
            }
        }
    }

    private suspend fun saveResultOnce(state: QuizUiState) {
        if (!viewModel.markResultSaved()) return
        val userId = SessionManager(requireContext()).getActiveUserId()
        if (userId < 0) return
        runCatching {
            QuizRepository(requireContext().applicationContext).saveSessionResult(
                userId = userId,
                chapterNumber = state.chapterNumber,
                correctCount = state.correctCount,
                totalQuestions = state.questions.size,
                earnedXp = state.earnedXp,
                livesLeft = state.lives,
                isVictory = state.status == QuizStatus.VICTORY
            )
        }.onFailure {
            viewModel.resetResultSaved()
        }
    }

    override fun onDestroyView() {
        soundHaptic?.release()
        soundHaptic = null
        _binding = null
        super.onDestroyView()
    }
}
