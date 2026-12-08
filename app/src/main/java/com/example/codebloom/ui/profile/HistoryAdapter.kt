package com.example.codebloom.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.codebloom.data.local.entity.QuizHistoryEntity
import com.example.codebloom.databinding.ItemQuizHistoryBinding

class HistoryAdapter(private val items: List<QuizHistoryEntity>) :
    RecyclerView.Adapter<HistoryAdapter.VH>() {

    class VH(val binding: ItemQuizHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemQuizHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvHistoryTitle.text = item.chapterTitle
        holder.binding.tvHistorySub.text =
            if (item.isVictory) "Selesai Sempurna (${item.correctCount}/${item.totalQuestions})"
            else "Gagal • Salah 3x (${item.correctCount}/${item.totalQuestions})"
        holder.binding.tvHistoryXp.text = if (item.earnedXp > 0) "+${item.earnedXp} XP" else "0 XP"
    }

    override fun getItemCount(): Int = items.size
}