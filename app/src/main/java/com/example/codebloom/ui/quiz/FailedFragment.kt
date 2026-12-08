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
import com.example.codebloom.data.model.QuestionModel
import com.example.codebloom.databinding.FragmentFailedBinding
import com.google.gson.Gson

class FailedFragment : Fragment() {
    private var _binding: FragmentFailedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFailedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val chapter = requireArguments().getInt("chapterNumber", 1).coerceIn(1, 3)
        val selectedIndex = requireArguments().getInt("selectedIndex", -1)
        val failedTitle = when (chapter) {
            1 -> "Yah, Bungamu Layu!"
            2 -> "Yah, Roket Gagal Meluncur!"
            else -> "Yah, Robot Korslet!"
        }
        binding.builderStageView.setStage(chapter, stage = 1, isFailed = true)
        binding.cardFailedHero.setCardBackgroundColor(ContextCompat.getColor(requireContext(), chapterHeroColor(chapter)))
        binding.tvFailedTitle.text = failedTitle

        val question = arguments?.getString("lastQuestionJson")
            ?.takeIf(String::isNotBlank)
            ?.let { runCatching { Gson().fromJson(it, QuestionModel::class.java) }.getOrNull() }
        if (question != null && question.options.isNotEmpty() && question.correctIndex in question.options.indices) {
            val letters = listOf("A", "B", "C", "D")
            binding.tvQuestion.text = question.question
            binding.tvWrongAnswer.visibility = if (selectedIndex in question.options.indices) View.VISIBLE else View.GONE
            if (selectedIndex in question.options.indices) {
                binding.tvWrongAnswer.text = "${letters.getOrElse(selectedIndex) { "?" }}  ${question.options[selectedIndex]}  ✗ Jawabanmu"
            }
            val correctIndex = question.correctIndex
            binding.tvCorrectAnswer.text = "${letters.getOrElse(correctIndex) { "?" }}  ${question.options[correctIndex]}  ✓ Jawaban benar"
            binding.tvExplanation.text = question.explanation
        } else {
            binding.tvQuestion.text = "Jawaban terakhir belum dapat ditampilkan. Kamu bisa mengulang bab untuk mencoba lagi."
            binding.tvWrongAnswer.visibility = View.GONE
            binding.tvCorrectAnswer.visibility = View.GONE
            binding.tvExplanation.visibility = View.GONE
        }

        binding.btnRetry.setOnClickListener {
            val options = NavOptions.Builder()
                .setPopUpTo(R.id.quizFragment, true)
                .build()
            findNavController().navigate(
                R.id.quizFragment,
                bundleOf("chapterNumber" to chapter),
                options
            )
        }
        binding.btnBackToMap.setOnClickListener {
            findNavController().navigate(R.id.chapterMapFragment)
        }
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
